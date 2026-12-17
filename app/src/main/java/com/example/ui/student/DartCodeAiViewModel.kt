package com.example.ui.student

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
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

private const val TAG = "DartCodeAiViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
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

enum class DartAiMode(val labelAr: String, val instructionAr: String) {
    DEBUG(
        labelAr = "فحص وتصحيح الأخطاء",
        instructionAr = "افحص كود Dart التالي واكتشف أي أخطاء تركيبية أو منطقية أو مشاكل في Null Safety أو async/await، ثم اذكر التصحيح مع شرح مبسط."
    ),
    EXPLAIN(
        labelAr = "شرح الكود بالتفصيل",
        instructionAr = "اشرح كود Dart التالي سطراً بسطر بلغة عربية واضحة، مع توضيح المفاهيم البرمجية المستخدمة والمخرج المتوقع."
    ),
    OPTIMIZE(
        labelAr = "تحسينات احترافية",
        instructionAr = "اقترح تحسينات عملية لجعل كود Dart التالي أكثر نظافة وكفاءة واتباعاً لأفضل ممارسات Dart الحديثة."
    )
}

sealed interface DartAiUiState {
    data object Idle : DartAiUiState
    data object Loading : DartAiUiState
    data class Streaming(val text: String) : DartAiUiState
    data class Success(val text: String) : DartAiUiState
    data class Error(val message: String) : DartAiUiState
}

sealed interface PracticeGradeUiState {
    data object Idle : PracticeGradeUiState
    data object Evaluating : PracticeGradeUiState
    data class Result(
        val passed: Boolean,
        val feedbackAr: String,
        val simulatedOutput: String
    ) : PracticeGradeUiState
    data class Error(val message: String) : PracticeGradeUiState
}

class DartCodeAiViewModel : ViewModel() {

    private val sharedSystemInstruction by lazy {
        content {
            text(
                """
                أنت مرشد برمجي خبير في لغة Dart ومدرب معتمد في أكاديمية Rawaj Dart.
                قدّم مراجعات واضحة وموجزة ومنظمة باللغة العربية الفصحى المبسطة، مع إبقاء أسماء الدوال والكلمات المفتاحية لـ Dart بالإنجليزية داخل علامات كود واضحة.
                ركّز على دقة Null Safety، هيكلة الدوال والكائنات، ومعالجة الأخطاء، ولا تخترع مخرجات غير صحيحة.
                """.trimIndent()
            )
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = sharedSystemInstruction
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val practiceGradeSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "passed" to Schema.boolean(description = "Whether the student's Dart code is valid and fulfills the lesson task"),
                "feedbackAr" to Schema.string(description = "Concise constructive feedback in Arabic explaining what is right or needs fixing"),
                "simulatedOutput" to Schema.string(description = "Expected console output if the Dart code runs, or brief note if syntax error prevents running")
            )
        )
    }

    private fun createGradingModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
                responseMimeType = "application/json"
                responseSchema = practiceGradeSchema
                maxOutputTokens = 4096
            },
            systemInstruction = sharedSystemInstruction
        )

    private val primaryGradingModel by lazy {
        createGradingModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackGradingModel by lazy {
        createGradingModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val _uiState = MutableStateFlow<DartAiUiState>(DartAiUiState.Idle)
    val uiState: StateFlow<DartAiUiState> = _uiState.asStateFlow()

    private val _practiceGradeState = MutableStateFlow<PracticeGradeUiState>(PracticeGradeUiState.Idle)
    val practiceGradeState: StateFlow<PracticeGradeUiState> = _practiceGradeState.asStateFlow()

    private var activeJob: Job? = null
    private var activeGradeJob: Job? = null

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryModel,
        fallback: GenerativeModel = fallbackModel,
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
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun analyzeCode(
        code: String,
        contextTitle: String,
        mode: DartAiMode,
        customQuestion: String = ""
    ) {
        val cleanCode = code.trim()
        if (cleanCode.isEmpty()) {
            _uiState.value = DartAiUiState.Error("يرجى إدخال كود Dart للمراجعة أولاً.")
            return
        }

        activeJob?.cancel()
        activeJob = viewModelScope.launch {
            _uiState.value = DartAiUiState.Loading
            val prompt = buildString {
                appendLine("السياق التعليمي: $contextTitle")
                appendLine("المطلوب: ${mode.instructionAr}")
                if (customQuestion.isNotBlank()) {
                    appendLine("سؤال الطالب الإضافي: ${customQuestion.trim()}")
                }
                appendLine()
                appendLine("```dart")
                appendLine(cleanCode)
                appendLine("```")
            }

            try {
                val fullText = runWithFallback { model ->
                    val accumulated = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            _uiState.value = DartAiUiState.Streaming(accumulated.toString())
                        }
                    }
                    accumulated.toString()
                }
                if (fullText.isNotBlank()) {
                    _uiState.value = DartAiUiState.Success(fullText)
                } else {
                    _uiState.value = DartAiUiState.Error("لم يتم إرجاع رد من المساعد الذكي. حاول مرة أخرى.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI code review timed out after fallback attempt", e)
                _uiState.value = DartAiUiState.Error("انتهت مهلة الاتصال بالمساعد الذكي. يرجى المحاولة مرة أخرى.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI code review failed", e)
                _uiState.value = DartAiUiState.Error(
                    e.localizedMessage ?: "تعذر تحليل الكود عبر المساعد الذكي."
                )
            }
        }
    }

    fun gradePracticeCode(
        lessonTitle: String,
        taskPrompt: String,
        studentCode: String,
        onPassed: () -> Unit,
        onEvaluated: (passed: Boolean, simulatedOutput: String) -> Unit = { _, _ -> }
    ) {
        val cleanCode = studentCode.trim()
        if (cleanCode.isEmpty()) {
            _practiceGradeState.value = PracticeGradeUiState.Error("اكتب كود Dart بيدك أولاً قبل التقييم.")
            return
        }

        activeGradeJob?.cancel()
        activeGradeJob = viewModelScope.launch {
            _practiceGradeState.value = PracticeGradeUiState.Evaluating
            val prompt = buildString {
                appendLine("أنت مقيّم أكواد Dart في دبلوم Rawaj Dart.")
                appendLine("عنوان الدرس: $lessonTitle")
                appendLine("المهمة المطلوبة من الطالب: $taskPrompt")
                appendLine("قيّم الكود التالي: هل يلتزم بصيغة Dart الصحيحة ويحقق المطلوب فعلاً (وليس مجرد تعليقات أو كود ناقص)؟")
                appendLine("أرجع JSON فقط مطابقاً للمخطط المحدد.")
                appendLine()
                appendLine("```dart")
                appendLine(cleanCode)
                appendLine("```")
            }

            try {
                val rawJson = runWithFallback(
                    primary = primaryGradingModel,
                    fallback = fallbackGradingModel
                ) { model ->
                    val accumulated = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                        }
                    }
                    accumulated.toString()
                }
                if (rawJson.isBlank()) {
                    _practiceGradeState.value = PracticeGradeUiState.Error("لم يتم إرجاع نتيجة تقييم من المساعد الذكي.")
                    return@launch
                }
                val parsed = JSONObject(rawJson)
                val passed = parsed.optBoolean("passed", false)
                val feedbackAr = parsed.optString("feedbackAr").ifBlank {
                    if (passed) "أحسنت! الكود صحيح ويحقق متطلبات الدرس." else "الكود يحتاج إلى إكمال أو تصحيح."
                }
                val simulatedOutput = parsed.optString("simulatedOutput")
                _practiceGradeState.value = PracticeGradeUiState.Result(
                    passed = passed,
                    feedbackAr = feedbackAr,
                    simulatedOutput = simulatedOutput
                )
                onEvaluated(passed, simulatedOutput)
                if (passed) {
                    onPassed()
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI grading timed out after fallback attempt", e)
                _practiceGradeState.value = PracticeGradeUiState.Error("انتهت مهلة الاتصال بالمساعد الذكي. استخدم الفحص الفوري أو حاول مجدداً.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI code grading failed", e)
                _practiceGradeState.value = PracticeGradeUiState.Error(
                    e.localizedMessage ?: "تعذر تقييم الكود عبر المساعد الذكي."
                )
            }
        }
    }

    fun resetPracticeGrade() {
        activeGradeJob?.cancel()
        _practiceGradeState.value = PracticeGradeUiState.Idle
    }

    fun resetState() {
        activeJob?.cancel()
        activeGradeJob?.cancel()
        _uiState.value = DartAiUiState.Idle
        _practiceGradeState.value = PracticeGradeUiState.Idle
    }
}
