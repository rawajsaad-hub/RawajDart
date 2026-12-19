package com.example.ui.student

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.InterviewAnswerEvaluation
import com.example.data.curriculum.InterviewLevel
import com.example.data.curriculum.InterviewQuestion
import com.example.data.curriculum.MockInterviewFocus
import com.example.data.curriculum.MockInterviewMessage
import com.example.data.curriculum.MockInterviewReport
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "InterviewPrepViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val INTERVIEW_TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val INTERVIEW_NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val INTERVIEW_TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed interface AnswerEvalUiState {
    data object Idle : AnswerEvalUiState
    data object Evaluating : AnswerEvalUiState
    data class Evaluated(val evaluation: InterviewAnswerEvaluation) : AnswerEvalUiState
    data class Error(val message: String) : AnswerEvalUiState
}

sealed interface MockSessionPhase {
    data object Setup : MockSessionPhase
    data object Active : MockSessionPhase
    data object FinishingReport : MockSessionPhase
    data class Finished(val report: MockInterviewReport) : MockSessionPhase
}

data class MockInterviewUiState(
    val level: InterviewLevel = InterviewLevel.JUNIOR,
    val focus: MockInterviewFocus = MockInterviewFocus.BOTH,
    val phase: MockSessionPhase = MockSessionPhase.Setup,
    val messages: List<MockInterviewMessage> = emptyList(),
    val isInterviewerTyping: Boolean = false,
    val candidateTurnsCount: Int = 0,
    val errorMessage: String? = null
)

class InterviewPrepViewModel : ViewModel() {

    private val evaluatorSystemInstruction by lazy {
        content {
            text(
                """
                أنت كبير مهندسي البرمجيات (Staff Software Engineer) ومقيّم مقابلات تقنية في منصة رواج كود (Dart 3، Flutter، Python، Kotlin/Android، وتطوير الويب HTML5/CSS3/Bootstrap 5/JavaScript).
                مهمتك تقييم إجابات المرشحين لأسئلة المقابلات التقنية بدقة وإنصاف باللغة العربية الفصحى الواضحة:
                1. قيّم الإجابة على مقياس من 0 إلى 10 بواقعية (لا تعطِ درجة عالية لإجابة سطحية أو خاطئة).
                2. اذكر نقاط القوة الفعلية في إجابة المرشح، ثم النقاط التقنية الناقصة أو الدقيقة التي يبحث عنها المُقابِل.
                3. قدّم صياغة محسّنة مختصرة وواثقة تصلح كمثال للإجابة داخل مقابلة عمل حقيقية، مع سؤال متابعة واحد ذكي.
                """.trimIndent()
            )
        }
    }

    private val mockInterviewerSystemInstruction by lazy {
        content {
            text(
                """
                أنت قائد فريق هندسي (Senior Tech Lead) في منصة رواج كود، تجري مقابلة عمل تقنية واقعية وودودة باللغة العربية مع مرشح وفق المسار والمستوى المحددين (Dart، Flutter، Python، Kotlin/Android، أو تطوير الويب HTML5/CSS3/Bootstrap 5/JavaScript).
                قواعد المقابلة الصارمة:
                1. اطرح سؤالاً تقنياً واحداً فقط في كل رد، واضحاً ومباشراً ومناسباً لمستوى المرشح ومحور المقابلة المختار حصراً.
                2. بعد إجابة المرشح، قدّم تعليقاً سريعاً وموجزاً (سطر أو سطران) حول دقة إجابته، ثم انتقل إما لسؤال متابعة أعمق أو لسؤال جديد في نفس المحور.
                3. تجنّب الإجابات الطويلة جداً أو كشف كل الإجابة النموذجية أثناء المقابلة؛ حافظ على إيقاع مقابلة عمل حقيقية احترافية.
                4. استخدم المصطلحات التقنية الإنجليزية الدقيقة المناسبة للمسار داخل الشرح العربي.
                """.trimIndent()
            )
        }
    }

    private val answerEvaluationSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "scoreOutOf10" to Schema.integer(description = "Realistic interview score from 0 to 10"),
                "verdictAr" to Schema.string(description = "One concise Arabic verdict sentence summarizing the candidate's answer quality"),
                "strengthsAr" to Schema.array(
                    items = Schema.string(),
                    description = "1 to 3 concrete technical strengths found in the candidate's answer"
                ),
                "missingPointsAr" to Schema.array(
                    items = Schema.string(),
                    description = "1 to 3 important technical points missing or inaccurate in the answer"
                ),
                "improvedAnswerAr" to Schema.string(description = "Polished, concise interview-ready Arabic answer (3 to 5 sentences)"),
                "followUpQuestionAr" to Schema.string(description = "One realistic technical follow-up question an interviewer would ask next")
            )
        )
    }

    private val mockReportSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "overallScore" to Schema.integer(description = "Overall hiring readiness score from 0 to 100"),
                "readinessLabelAr" to Schema.string(description = "Short Arabic readiness verdict such as 'جاهز لمقابلات العمل' or 'يحتاج مزيداً من التعمق'"),
                "summaryAr" to Schema.string(description = "Concise 2-3 sentence Arabic executive summary of the candidate's mock interview performance"),
                "strongAreasAr" to Schema.array(
                    items = Schema.string(),
                    description = "2 to 3 technical topics where the candidate performed well"
                ),
                "improvementAreasAr" to Schema.array(
                    items = Schema.string(),
                    description = "2 to 3 specific technical gaps or weak areas to work on"
                ),
                "actionPlanAr" to Schema.array(
                    items = Schema.string(),
                    description = "2 to 3 actionable study steps in the interviewed track before the real interview"
                )
            )
        )
    }

    private fun createStructuredModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        instruction: Content
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = 4096
        },
        systemInstruction = instruction
    )

    private fun createChatModel(
        modelName: String,
        level: ThinkingLevel
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = mockInterviewerSystemInstruction
    )

    private val primaryEvaluatorModel by lazy {
        createStructuredModel("gemini-4-hydrogen", ThinkingLevel.LOW, answerEvaluationSchema, evaluatorSystemInstruction)
    }
    private val fallbackEvaluatorModel by lazy {
        createStructuredModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, answerEvaluationSchema, evaluatorSystemInstruction)
    }

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }
    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val primaryReportModel by lazy {
        createStructuredModel("gemini-4-hydrogen", ThinkingLevel.LOW, mockReportSchema, evaluatorSystemInstruction)
    }
    private val fallbackReportModel by lazy {
        createStructuredModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, mockReportSchema, evaluatorSystemInstruction)
    }

    private val _answerEvalState = MutableStateFlow<AnswerEvalUiState>(AnswerEvalUiState.Idle)
    val answerEvalState: StateFlow<AnswerEvalUiState> = _answerEvalState.asStateFlow()

    private val _mockState = MutableStateFlow(MockInterviewUiState())
    val mockState: StateFlow<MockInterviewUiState> = _mockState.asStateFlow()

    private val chatHistory = mutableListOf<Content>()
    private var evalJob: Job? = null
    private var mockJob: Job? = null
    private var messageCounter = 0

    private fun nextMsgId(): String = "m_${++messageCounter}_${System.currentTimeMillis()}"

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || INTERVIEW_NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return INTERVIEW_TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                INTERVIEW_TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun evaluateQuestionAnswer(
        question: InterviewQuestion,
        candidateAnswer: String,
        onEvaluated: (InterviewAnswerEvaluation) -> Unit
    ) {
        val cleanAnswer = candidateAnswer.trim()
        if (cleanAnswer.length < 12) {
            _answerEvalState.value = AnswerEvalUiState.Error(
                "اكتب إجابة أوضح (جملة تقنية كاملة على الأقل) ليتمكن المقيّم من تحليلها بدقة."
            )
            return
        }

        evalJob?.cancel()
        evalJob = viewModelScope.launch {
            _answerEvalState.value = AnswerEvalUiState.Evaluating
            val prompt = buildString {
                appendLine("قيّم إجابة المرشح التالية لسؤال مقابلة عمل في مسار ${question.track.cardTitleEn}:")
                appendLine("المستوى: ${question.level.labelAr} • المحور: ${question.category.labelAr}")
                appendLine("السؤال: ${question.questionAr}")
                appendLine("النقاط المرجعية الأساسية التي يبحث عنها المُقابِل:")
                question.keyPointsAr.forEachIndexed { idx, point ->
                    appendLine("${idx + 1}. $point")
                }
                appendLine()
                appendLine("إجابة المرشح:")
                appendLine(cleanAnswer)
                appendLine()
                appendLine("أرجع JSON فقط مطابقاً للمخطط المحدد.")
            }

            try {
                val rawJson = runWithFallback(
                    primary = primaryEvaluatorModel,
                    fallback = fallbackEvaluatorModel
                ) { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                        }
                    }
                    buffer.toString()
                }
                if (rawJson.isBlank()) {
                    _answerEvalState.value = AnswerEvalUiState.Error(
                        "لم يُرجع الذكاء الاصطناعي تقييماً. حاول مرة أخرى."
                    )
                    return@launch
                }
                val evaluation = InterviewAnswerEvaluation.fromJson(JSONObject(rawJson))
                _answerEvalState.value = AnswerEvalUiState.Evaluated(evaluation)
                onEvaluated(evaluation)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Interview answer evaluation timed out", e)
                _answerEvalState.value = AnswerEvalUiState.Error(
                    "انتهت مهلة التقييم. تحقق من الاتصال بالإنترنت وحاول مرة أخرى."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to evaluate interview answer", e)
                _answerEvalState.value = AnswerEvalUiState.Error(
                    e.localizedMessage ?: "تعذر تقييم الإجابة حالياً."
                )
            }
        }
    }

    fun resetAnswerEvaluation() {
        evalJob?.cancel()
        _answerEvalState.value = AnswerEvalUiState.Idle
    }

    fun updateMockLevel(level: InterviewLevel) {
        _mockState.value = _mockState.value.copy(level = level, errorMessage = null)
    }

    fun updateMockFocus(focus: MockInterviewFocus) {
        _mockState.value = _mockState.value.copy(focus = focus, errorMessage = null)
    }

    fun startMockInterview() {
        val level = _mockState.value.level
        val focus = _mockState.value.focus
        mockJob?.cancel()
        chatHistory.clear()

        val openingPrompt = buildString {
            append("ابدأ الآن مقابلة عمل تقنية لوظيفة مطوّر بمستوى ${level.labelAr} ")
            append("في محور: ${focus.labelAr}. ")
            append("رحّب بالمرشح بجملة قصيرة واحدة واطرح السؤال التقني الأول مباشرة.")
        }

        val streamingMsgId = nextMsgId()
        _mockState.value = _mockState.value.copy(
            phase = MockSessionPhase.Active,
            messages = emptyList(),
            isInterviewerTyping = true,
            candidateTurnsCount = 0,
            errorMessage = null
        )

        mockJob = viewModelScope.launch {
            try {
                val replyText = runWithFallback(
                    primary = primaryChatModel,
                    fallback = fallbackChatModel
                ) { model ->
                    val chat = model.startChat(history = emptyList())
                    val buffer = StringBuilder()
                    chat.sendMessageStream(openingPrompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            upsertStreamingMessage(streamingMsgId, buffer.toString(), isStreaming = true)
                        }
                    }
                    buffer.toString()
                }
                if (replyText.isBlank()) {
                    _mockState.value = _mockState.value.copy(
                        phase = MockSessionPhase.Setup,
                        isInterviewerTyping = false,
                        errorMessage = "لم تصل استجابة من المُقابِل الذكي. حاول مجدداً."
                    )
                    return@launch
                }
                chatHistory.add(content("user") { text(openingPrompt) })
                chatHistory.add(content("model") { text(replyText) })
                upsertStreamingMessage(streamingMsgId, replyText, isStreaming = false)
                _mockState.value = _mockState.value.copy(isInterviewerTyping = false)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Mock interview start timed out", e)
                _mockState.value = _mockState.value.copy(
                    phase = MockSessionPhase.Setup,
                    isInterviewerTyping = false,
                    errorMessage = "انتهت مهلة بدء المقابلة. تحقق من الشبكة وأعد المحاولة."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start mock interview", e)
                _mockState.value = _mockState.value.copy(
                    phase = MockSessionPhase.Setup,
                    isInterviewerTyping = false,
                    errorMessage = e.localizedMessage ?: "تعذر بدء المقابلة حالياً."
                )
            }
        }
    }

    fun sendMockReply(candidateText: String) {
        val trimmed = candidateText.trim()
        if (trimmed.isEmpty() || _mockState.value.isInterviewerTyping) return

        val userMsg = MockInterviewMessage(
            id = nextMsgId(),
            isInterviewer = false,
            text = trimmed
        )
        val streamingMsgId = nextMsgId()
        _mockState.value = _mockState.value.copy(
            messages = _mockState.value.messages + userMsg,
            candidateTurnsCount = _mockState.value.candidateTurnsCount + 1,
            isInterviewerTyping = true,
            errorMessage = null
        )

        mockJob?.cancel()
        mockJob = viewModelScope.launch {
            try {
                val replyText = runWithFallback(
                    primary = primaryChatModel,
                    fallback = fallbackChatModel
                ) { model ->
                    val chat = model.startChat(history = chatHistory.toList())
                    val buffer = StringBuilder()
                    chat.sendMessageStream(trimmed).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            upsertStreamingMessage(streamingMsgId, buffer.toString(), isStreaming = true)
                        }
                    }
                    buffer.toString()
                }
                if (replyText.isBlank()) {
                    _mockState.value = _mockState.value.copy(
                        isInterviewerTyping = false,
                        errorMessage = "لم يصل رد من المُقابِل. يمكنك إعادة الإرسال."
                    )
                    return@launch
                }
                chatHistory.add(content("user") { text(trimmed) })
                chatHistory.add(content("model") { text(replyText) })
                upsertStreamingMessage(streamingMsgId, replyText, isStreaming = false)
                _mockState.value = _mockState.value.copy(isInterviewerTyping = false)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Mock interview reply timed out", e)
                removeMessageIfEmpty(streamingMsgId)
                _mockState.value = _mockState.value.copy(
                    isInterviewerTyping = false,
                    errorMessage = "انتهت مهلة الرد. يرجى المحاولة مجدداً."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to send mock interview reply", e)
                removeMessageIfEmpty(streamingMsgId)
                _mockState.value = _mockState.value.copy(
                    isInterviewerTyping = false,
                    errorMessage = e.localizedMessage ?: "تعذر إرسال الإجابة حالياً."
                )
            }
        }
    }

    fun finishMockInterview() {
        val current = _mockState.value
        if (current.candidateTurnsCount == 0) {
            _mockState.value = current.copy(
                errorMessage = "أجب عن سؤال واحد على الأقل قبل إنهاء المقابلة وتوليد التقرير."
            )
            return
        }

        mockJob?.cancel()
        _mockState.value = current.copy(
            phase = MockSessionPhase.FinishingReport,
            isInterviewerTyping = false,
            errorMessage = null
        )

        val transcript = current.messages.joinToString("\n\n") { msg ->
            val role = if (msg.isInterviewer) "المُقابِل" else "المرشح"
            "$role: ${msg.text}"
        }

        val reportPrompt = buildString {
            appendLine("أنت مقيّم توظيف تقني في منصة رواج كود. حلّل نص المقابلة التجريبية التالية وأصدر تقرير الجاهزية النهائي:")
            appendLine("مستوى الوظيفة المستهدف: ${current.level.labelAr}")
            appendLine("محور المقابلة: ${current.focus.labelAr}")
            appendLine()
            appendLine("نص المقابلة:")
            appendLine(transcript)
            appendLine()
            appendLine("أرجع JSON فقط مطابقاً للمخطط المحدد بتقييم موضوعي ونصائح عملية قابلة للتنفيذ.")
        }

        mockJob = viewModelScope.launch {
            try {
                val rawJson = runWithFallback(
                    primary = primaryReportModel,
                    fallback = fallbackReportModel
                ) { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(reportPrompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                        }
                    }
                    buffer.toString()
                }
                if (rawJson.isBlank()) {
                    _mockState.value = _mockState.value.copy(
                        phase = MockSessionPhase.Active,
                        errorMessage = "لم يُرجع التقرير النهائي بيانات. حاول مرة أخرى."
                    )
                    return@launch
                }
                val report = MockInterviewReport.fromJson(JSONObject(rawJson))
                _mockState.value = _mockState.value.copy(
                    phase = MockSessionPhase.Finished(report),
                    errorMessage = null
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Mock interview report timed out", e)
                _mockState.value = _mockState.value.copy(
                    phase = MockSessionPhase.Active,
                    errorMessage = "انتهت مهلة إعداد تقرير المقابلة. حاول مجدداً."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate mock interview report", e)
                _mockState.value = _mockState.value.copy(
                    phase = MockSessionPhase.Active,
                    errorMessage = e.localizedMessage ?: "تعذر إنشاء التقرير النهائي حالياً."
                )
            }
        }
    }

    fun resetMockSession() {
        mockJob?.cancel()
        chatHistory.clear()
        _mockState.value = MockInterviewUiState(
            level = _mockState.value.level,
            focus = _mockState.value.focus,
            phase = MockSessionPhase.Setup
        )
    }

    private fun upsertStreamingMessage(msgId: String, text: String, isStreaming: Boolean) {
        val currentList = _mockState.value.messages
        val existingIdx = currentList.indexOfFirst { it.id == msgId }
        val updatedList = if (existingIdx >= 0) {
            currentList.toMutableList().apply {
                this[existingIdx] = this[existingIdx].copy(text = text, isStreaming = isStreaming)
            }
        } else {
            currentList + MockInterviewMessage(
                id = msgId,
                isInterviewer = true,
                text = text,
                isStreaming = isStreaming
            )
        }
        _mockState.value = _mockState.value.copy(messages = updatedList)
    }

    private fun removeMessageIfEmpty(msgId: String) {
        _mockState.value = _mockState.value.copy(
            messages = _mockState.value.messages.filterNot { it.id == msgId && it.text.isBlank() }
        )
    }
}
