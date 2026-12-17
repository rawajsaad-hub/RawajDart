package com.example.ui.student

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.AiChallengeTestCase
import com.example.data.curriculum.AiPersonalizedChallenge
import com.example.data.curriculum.AutomatedTestCaseResult
import com.example.data.curriculum.AutomatedTestSuiteResult
import com.example.data.curriculum.DartPracticeEvaluator
import com.example.data.curriculum.DartSkillTopic
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.StudentWeaknessProfile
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

private const val TAG = "AiChallengeViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val AI_TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val AI_NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val AI_TRANSIENT_PHRASES = listOf(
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

sealed interface ChallengeGeneratorUiState {
    data object Idle : ChallengeGeneratorUiState
    data object Generating : ChallengeGeneratorUiState
    data class Generated(val challenge: AiPersonalizedChallenge) : ChallengeGeneratorUiState
    data class Error(val message: String) : ChallengeGeneratorUiState
}

sealed interface AutoTestUiState {
    data object Idle : AutoTestUiState
    data object Running : AutoTestUiState
    data class Completed(val result: AutomatedTestSuiteResult) : AutoTestUiState
    data class Error(val message: String) : AutoTestUiState
}

class AiChallengeViewModel : ViewModel() {

    private val systemInstruction by lazy {
        content {
            text(
                """
                أنت مهندس مناهج ومصمم تحديات برمجية ومقيّم اختبارات تلقائية للغة Dart في أكاديمية Rawaj Dart.
                مهمتك:
                1. توليد تحديات برمجية عملية وممتعة في لغة Dart (متوافقة مع Dart 3 و Null Safety) مخصصة بدقة لمستوى الطالب ونقطة ضعفه.
                2. تصميم حالات اختبار تلقائية واضحة وقابلة للتحقق (3 إلى 4 حالات اختبار لكل تحدٍ).
                3. عند اختبار حل الطالب، نفّذ محاكاة دقيقة لكل حالة اختبار وتأكد من صحة المنطق وصيغة Dart بدون مجاملة، وقدم تغذية راجعة عربية عملية وموجزة.
                """.trimIndent()
            )
        }
    }

    private val challengeGeneratorSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "titleAr" to Schema.string(description = "Arabic title of the Dart coding challenge (4 to 60 chars)"),
                "difficultyAr" to Schema.enumeration(
                    values = listOf("سهل", "متوسط", "متقدم"),
                    description = "Arabic difficulty level"
                ),
                "whyForYouAr" to Schema.string(description = "One concise Arabic sentence explaining how this challenge addresses the student's weak spot"),
                "promptAr" to Schema.string(description = "Clear Arabic problem statement specifying exact Dart function/class/output requirements"),
                "starterCode" to Schema.string(description = "Starter Dart code template containing main() and brief Arabic TODO comments"),
                "hintAr" to Schema.string(description = "Helpful Arabic hint without giving away the full solution"),
                "xpReward" to Schema.integer(description = "XP reward between 50 and 100 based on difficulty"),
                "testCases" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "nameAr" to Schema.string(description = "Short Arabic name of the test case"),
                            "inputDescriptionAr" to Schema.string(description = "What scenario or input this test case checks"),
                            "expectedOutput" to Schema.string(description = "Expected console output or behavior"),
                            "requiredTokens" to Schema.array(
                                items = Schema.string(),
                                description = "1 to 3 short Dart syntax tokens expected in a valid solution (e.g. '??', 'class ', 'async')"
                            )
                        )
                    ),
                    description = "3 to 4 automated test cases for verifying the student's Dart solution"
                )
            )
        )
    }

    private val automatedTestSuiteSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "allPassed" to Schema.boolean(description = "True only if the Dart code is syntactically valid and passes ALL test cases"),
                "scorePercent" to Schema.integer(description = "Percentage score from 0 to 100 based on passed test cases"),
                "simulatedConsoleOutput" to Schema.string(description = "Simulated console output from running the student's main() function"),
                "summaryFeedbackAr" to Schema.string(description = "Concise constructive Arabic summary of the automated test run and next improvement step"),
                "caseResults" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "nameAr" to Schema.string(description = "Test case name in Arabic"),
                            "passed" to Schema.boolean(description = "Whether this specific test case passed"),
                            "expectedOutput" to Schema.string(description = "Expected output or behavior for this test case"),
                            "actualOutput" to Schema.string(description = "Actual behavior or output produced by student code"),
                            "reasonAr" to Schema.string(description = "Short Arabic explanation of why this test case passed or failed")
                        )
                    ),
                    description = "Evaluation result for every test case in order"
                )
            )
        )
    }

    private fun createStructuredModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema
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
        systemInstruction = systemInstruction
    )

    private val primaryGeneratorModel by lazy {
        createStructuredModel("gemini-4-hydrogen", ThinkingLevel.LOW, challengeGeneratorSchema)
    }

    private val fallbackGeneratorModel by lazy {
        createStructuredModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, challengeGeneratorSchema)
    }

    private val primaryAutoTestModel by lazy {
        createStructuredModel("gemini-4-hydrogen", ThinkingLevel.LOW, automatedTestSuiteSchema)
    }

    private val fallbackAutoTestModel by lazy {
        createStructuredModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, automatedTestSuiteSchema)
    }

    private val _generatorState = MutableStateFlow<ChallengeGeneratorUiState>(ChallengeGeneratorUiState.Idle)
    val generatorState: StateFlow<ChallengeGeneratorUiState> = _generatorState.asStateFlow()

    private val _autoTestState = MutableStateFlow<AutoTestUiState>(AutoTestUiState.Idle)
    val autoTestState: StateFlow<AutoTestUiState> = _autoTestState.asStateFlow()

    private var generateJob: Job? = null
    private var testJob: Job? = null

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || AI_NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return AI_TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                AI_TRANSIENT_PHRASES.any { it in msg }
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
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun generatePersonalizedChallenge(
        profile: StudentWeaknessProfile,
        chosenTopic: DartSkillTopic? = null,
        chosenDifficultyAr: String? = null,
        previousTitles: List<String> = emptyList(),
        onChallengeReady: (AiPersonalizedChallenge) -> Unit
    ) {
        val targetTopic = chosenTopic ?: profile.primaryWeakTopic
        val targetLevel = chosenTopic?.levelId ?: profile.activeLevel
        val targetDifficulty = chosenDifficultyAr ?: when (targetLevel) {
            LevelId.BEGINNER -> "سهل"
            LevelId.INTERMEDIATE -> "متوسط"
            LevelId.ADVANCED -> "متقدم"
        }

        generateJob?.cancel()
        generateJob = viewModelScope.launch {
            _generatorState.value = ChallengeGeneratorUiState.Generating
            val topicReport = profile.topicReports.firstOrNull { it.topic == targetTopic }

            val prompt = buildString {
                appendLine("صمّم تحدياً برمجياً إضافياً جديداً ومخصصاً لطالب في دبلوم Rawaj Dart.")
                appendLine("بيانات الطالب التشخيصية:")
                appendLine("- المستوى المستهدف: ${targetLevel.titleAr} (${targetLevel.id})")
                appendLine("- درجة الصعوبة المطلوبة: $targetDifficulty")
                appendLine("- نقطة الضعف/المحور المستهدف: ${targetTopic.titleAr} — ${targetTopic.descriptionAr}")
                if (topicReport != null) {
                    appendLine("- نسبة الإتقان الحالية في هذا المحور: ${topicReport.masteryPercent}% (محاولات غير مجتازة: ${topicReport.failedAttemptsCount})")
                }
                if (profile.failedDraftTitles.isNotEmpty()) {
                    appendLine("- موضوعات واجه فيها الطالب صعوبة مؤخراً: ${profile.failedDraftTitles.joinToString("، ")}")
                }
                if (previousTitles.isNotEmpty()) {
                    appendLine("- تجنّب تكرار هذه التحديات السابقة: ${previousTitles.take(8).joinToString("، ")}")
                }
                appendLine()
                appendLine("شروط التحدي:")
                appendLine("1. يجب أن يكون الكود المطلوب قابلاً للكتابة والتشغيل داخل ملف Dart واحد يحتوي على main() ويستخدم print().")
                appendLine("2. أدرج 3 إلى 4 حالات اختبار تلقائية دقيقة في testCases، ولكل حالة اختبار حدد requiredTokens (عناصر Dart متوقعة في الحل الصحيح).")
                appendLine("3. اجعل starterCode جاهزاً للبداية بدون كتابة الحل الكامل فيه.")
                appendLine("4. أرجع JSON فقط مطابقاً للمخطط المحدد.")
            }

            try {
                val rawJson = runWithFallback(
                    primary = primaryGeneratorModel,
                    fallback = fallbackGeneratorModel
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
                    _generatorState.value = ChallengeGeneratorUiState.Error(
                        "لم يُرجع الذكاء الاصطناعي بيانات للتحدي. يرجى المحاولة مجدداً."
                    )
                    return@launch
                }

                val parsed = JSONObject(rawJson)
                val testCasesJson = parsed.optJSONArray("testCases")
                val testCases = if (testCasesJson != null) {
                    (0 until testCasesJson.length()).mapNotNull { i ->
                        testCasesJson.optJSONObject(i)?.let { AiChallengeTestCase.fromJson(it) }
                    }
                } else {
                    emptyList()
                }.ifEmpty {
                    listOf(
                        AiChallengeTestCase(
                            nameAr = "سلامة صيغة Dart وتشغيل main()",
                            inputDescriptionAr = "التحقق من وجود main() وطباعة الناتج المطلوب عبر print()",
                            expectedOutput = "طباعة النتيجة الصحيحة بدون أخطاء",
                            requiredTokens = listOf("main(", "print(")
                        )
                    )
                }

                val now = System.currentTimeMillis()
                val challenge = AiPersonalizedChallenge(
                    id = "ai_ch_$now",
                    titleAr = parsed.optString("titleAr").ifBlank { "تحدي مخصص: ${targetTopic.shortLabelAr}" },
                    levelId = targetLevel,
                    difficultyAr = parsed.optString("difficultyAr").takeIf {
                        it in listOf("سهل", "متوسط", "متقدم")
                    } ?: targetDifficulty,
                    weaknessTopicId = targetTopic.id,
                    weaknessTopicAr = targetTopic.shortLabelAr,
                    whyForYouAr = parsed.optString("whyForYouAr").ifBlank {
                        "صُمم هذا التحدي لتقوية مهارتك في ${targetTopic.titleAr} ضمن ${targetLevel.titleAr}."
                    },
                    promptAr = parsed.optString("promptAr").ifBlank {
                        "اكتب برنامج Dart يطبق ${targetTopic.titleAr} ويطبع النتيجة عبر print()."
                    },
                    starterCode = parsed.optString("starterCode").ifBlank {
                        "void main() {\n  // اكتب حلك المخصص هنا\n  \n}"
                    },
                    hintAr = parsed.optString("hintAr").ifBlank {
                        "تأكد من تطبيق جميع حالات الاختبار وطباعة النتيجة بوضوح عبر print()."
                    },
                    xpReward = parsed.optInt("xpReward", when (targetLevel) {
                        LevelId.BEGINNER -> 60
                        LevelId.INTERMEDIATE -> 75
                        LevelId.ADVANCED -> 90
                    }).coerceIn(40, 120),
                    testCases = testCases,
                    createdAtMillis = now,
                    isSolved = false,
                    lastScorePercent = 0
                )

                _generatorState.value = ChallengeGeneratorUiState.Generated(challenge)
                _autoTestState.value = AutoTestUiState.Idle
                onChallengeReady(challenge)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI challenge generation timed out", e)
                _generatorState.value = ChallengeGeneratorUiState.Error(
                    "انتهت مهلة الاتصال بالذكاء الاصطناعي. تحقق من الشبكة وحاول مرة أخرى."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate personalized AI challenge", e)
                _generatorState.value = ChallengeGeneratorUiState.Error(
                    e.localizedMessage ?: "تعذر توليد التحدي المخصص حالياً."
                )
            }
        }
    }

    fun runAutomatedSolutionTests(
        challenge: AiPersonalizedChallenge,
        studentCode: String,
        onEvaluated: (AutomatedTestSuiteResult) -> Unit
    ) {
        val cleanCode = studentCode.trim()
        val preCheck = DartPracticeEvaluator.evaluateAiChallengeSyntax(cleanCode)
        if (!preCheck.passed) {
            val failedSuite = AutomatedTestSuiteResult(
                allPassed = false,
                scorePercent = 0,
                passedCount = 0,
                totalCount = challenge.testCases.size.coerceAtLeast(1),
                simulatedConsoleOutput = "",
                summaryFeedbackAr = preCheck.feedbackAr,
                caseResults = listOf(
                    AutomatedTestCaseResult(
                        nameAr = "فحص الصيغة الأساسية لـ Dart",
                        passed = false,
                        expectedOutput = "برنامج Dart سليم يحتوي على main() وأقواس متوازنة و print()",
                        actualOutput = "خطأ تركيبي قبل تشغيل الاختبارات",
                        reasonAr = preCheck.feedbackAr
                    )
                )
            )
            _autoTestState.value = AutoTestUiState.Completed(failedSuite)
            onEvaluated(failedSuite)
            return
        }

        testJob?.cancel()
        testJob = viewModelScope.launch {
            _autoTestState.value = AutoTestUiState.Running
            val testCasesText = challenge.testCases.mapIndexed { index, tc ->
                val tokens = if (tc.requiredTokens.isEmpty()) "" else " | عناصر متوقعة: ${tc.requiredTokens.joinToString(", ")}"
                "${index + 1}. ${tc.nameAr} — السيناريو: ${tc.inputDescriptionAr} | المتوقع: ${tc.expectedOutput}$tokens"
            }.joinToString("\n")

            val prompt = buildString {
                appendLine("قم بتشغيل اختبار تلقائي شامل (Automated Test Suite) لحل الطالب في التحدي البرمجي التالي:")
                appendLine("عنوان التحدي: ${challenge.titleAr}")
                appendLine("المستوى: ${challenge.levelId.titleAr} • المحور: ${challenge.weaknessTopicAr}")
                appendLine("المطلوب: ${challenge.promptAr}")
                appendLine()
                appendLine("حالات الاختبار الواجب فحصها بدقة:")
                appendLine(testCasesText)
                appendLine()
                appendLine("كود الطالب:")
                appendLine("```dart")
                appendLine(cleanCode)
                appendLine("```")
                appendLine()
                appendLine("قيّم كل حالة اختبار على حدة بصدق ودقة (لا تنجح كوداً ناقصاً أو به خطأ منطقي/تركيبي في Dart)، واحسب scorePercent وأرجع JSON فقط.")
            }

            try {
                val rawJson = runWithFallback(
                    primary = primaryAutoTestModel,
                    fallback = fallbackAutoTestModel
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
                    _autoTestState.value = AutoTestUiState.Error(
                        "لم يُرجع محرك الاختبار التلقائي نتيجة. حاول مجدداً."
                    )
                    return@launch
                }

                val parsed = JSONObject(rawJson)
                val casesArr = parsed.optJSONArray("caseResults")
                val parsedCases = if (casesArr != null) {
                    (0 until casesArr.length()).mapNotNull { i ->
                        casesArr.optJSONObject(i)?.let { item ->
                            AutomatedTestCaseResult(
                                nameAr = item.optString("nameAr", "اختبار #${i + 1}"),
                                passed = item.optBoolean("passed", false),
                                expectedOutput = item.optString("expectedOutput", ""),
                                actualOutput = item.optString("actualOutput", ""),
                                reasonAr = item.optString("reasonAr", "")
                            )
                        }
                    }
                } else {
                    emptyList()
                }

                val totalCount = parsedCases.size.coerceAtLeast(challenge.testCases.size).coerceAtLeast(1)
                val passedCount = parsedCases.count { it.passed }
                val allPassed = parsed.optBoolean("allPassed", false) &&
                    (parsedCases.isEmpty() || parsedCases.all { it.passed })
                val computedScore = if (parsedCases.isNotEmpty()) {
                    (passedCount * 100) / parsedCases.size
                } else {
                    parsed.optInt("scorePercent", if (allPassed) 100 else 0)
                }.coerceIn(0, 100)

                val suite = AutomatedTestSuiteResult(
                    allPassed = allPassed,
                    scorePercent = computedScore,
                    passedCount = passedCount,
                    totalCount = totalCount,
                    simulatedConsoleOutput = parsed.optString("simulatedConsoleOutput"),
                    summaryFeedbackAr = parsed.optString("summaryFeedbackAr").ifBlank {
                        if (allPassed) {
                            "رائع! اجتاز كودك جميع حالات الاختبار التلقائي بنجاح."
                        } else {
                            "اجتزت $passedCount من $totalCount اختبارات. راجع الحالات غير المجتازة وعدّل الحل."
                        }
                    },
                    caseResults = parsedCases
                )

                _autoTestState.value = AutoTestUiState.Completed(suite)
                onEvaluated(suite)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Automated test run timed out", e)
                _autoTestState.value = AutoTestUiState.Error(
                    "انتهت مهلة الاختبار التلقائي بالذكاء الاصطناعي. حاول مجدداً."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Automated test run failed", e)
                _autoTestState.value = AutoTestUiState.Error(
                    e.localizedMessage ?: "تعذر تشغيل الاختبار التلقائي حالياً."
                )
            }
        }
    }

    fun resetAutoTest() {
        testJob?.cancel()
        _autoTestState.value = AutoTestUiState.Idle
    }

    fun resetGeneratorError() {
        if (_generatorState.value is ChallengeGeneratorUiState.Error) {
            _generatorState.value = ChallengeGeneratorUiState.Idle
        }
    }
}
