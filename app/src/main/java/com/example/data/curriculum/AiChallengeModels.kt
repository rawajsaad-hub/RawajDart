package com.example.data.curriculum

import com.example.data.local.SavedStudentCode
import org.json.JSONArray
import org.json.JSONObject

enum class DartSkillTopic(
    val id: String,
    val titleAr: String,
    val shortLabelAr: String,
    val levelId: LevelId,
    val descriptionAr: String,
    val lessonIds: Set<String>,
    val challengeIds: Set<String>,
    val quizIds: Set<String>,
    val projectIds: Set<String>
) {
    NULL_SAFETY(
        id = "null_safety",
        titleAr = "الأمان من القيم الفارغة (Null Safety)",
        shortLabelAr = "Null Safety",
        levelId = LevelId.BEGINNER,
        descriptionAr = "استخدام String? و ?. و ?? و late final و required بفعالية.",
        lessonIds = setOf("b1", "b2", "b5"),
        challengeIds = setOf("dc_null_chain", "dc_late_final"),
        quizIds = setOf("qb_1", "qb_2", "qb_4", "quiz_beginner"),
        projectIds = emptySet()
    ),
    CONTROL_COLLECTIONS(
        id = "control_collections",
        titleAr = "الشروط والحلقات والمجموعات (List/Map/Set)",
        shortLabelAr = "القوائم والحلقات",
        levelId = LevelId.BEGINNER,
        descriptionAr = "التحكم بالتدفق وتصفية وتحويل البيانات عبر where و map و Map و Set.",
        lessonIds = setOf("b3", "b4"),
        challengeIds = setOf("dc_list_where_map"),
        quizIds = setOf("qb_3", "quiz_beginner"),
        projectIds = setOf("proj_beginner")
    ),
    OOP_ENCAPSULATION(
        id = "oop_encapsulation",
        titleAr = "البرمجة الكائنية (OOP) والتغليف والوراثة",
        shortLabelAr = "OOP والوراثة",
        levelId = LevelId.INTERMEDIATE,
        descriptionAr = "تصميم الأصناف class والخصائص الخاصة _ والوراثة extends و factory و cascade ..",
        lessonIds = setOf("i1", "i2"),
        challengeIds = setOf("dc_cascade_operator"),
        quizIds = setOf("qi_1", "qi_4", "quiz_intermediate"),
        projectIds = emptySet()
    ),
    ABSTRACT_MIXINS_ERRORS(
        id = "abstract_mixins_errors",
        titleAr = "التجريد و Mixins ومعالجة الأخطاء",
        shortLabelAr = "Mixins والأخطاء",
        levelId = LevelId.INTERMEDIATE,
        descriptionAr = "استخدام abstract class و mixin و with و try/on/catch و Generics <T>.",
        lessonIds = setOf("i3", "i4"),
        challengeIds = setOf("dc_mixin_order"),
        quizIds = setOf("qi_2", "qi_3", "quiz_intermediate"),
        projectIds = setOf("proj_intermediate")
    ),
    ASYNC_FUTURES(
        id = "async_futures",
        titleAr = "البرمجة غير المتزامنة (Future & Event Loop)",
        shortLabelAr = "Future و Async",
        levelId = LevelId.ADVANCED,
        descriptionAr = "كتابة دوال async/await وفهم Microtask Queue و Future.wait.",
        lessonIds = setOf("a1"),
        challengeIds = setOf("dc_async_order"),
        quizIds = setOf("qa_1", "qa_2", "quiz_advanced"),
        projectIds = emptySet()
    ),
    STREAMS_ARCHITECTURE(
        id = "streams_architecture",
        titleAr = "التدفقات (Streams) و Isolates والمعمارية",
        shortLabelAr = "Streams والمعمارية",
        levelId = LevelId.ADVANCED,
        descriptionAr = "إنشاء Streams بـ async*/yield واستخدام Isolate.run وحقن الاعتماديات.",
        lessonIds = setOf("a2", "a3", "a4"),
        challengeIds = setOf("dc_stream_filter"),
        quizIds = setOf("qa_3", "qa_4", "quiz_advanced"),
        projectIds = setOf("proj_advanced", "proj_capstone")
    );

    companion object {
        fun fromId(id: String?): DartSkillTopic =
            entries.firstOrNull { it.id == id } ?: NULL_SAFETY
    }
}

data class TopicMasteryReport(
    val topic: DartSkillTopic,
    val masteryPercent: Int,
    val failedAttemptsCount: Int,
    val isWeakPoint: Boolean,
    val reasonAr: String
)

data class StudentWeaknessProfile(
    val activeLevel: LevelId,
    val completedLessonsCount: Int,
    val totalLessonsCount: Int,
    val topicReports: List<TopicMasteryReport>,
    val primaryWeakTopic: DartSkillTopic,
    val weakTopics: List<TopicMasteryReport>,
    val failedDraftTitles: List<String>,
    val diagnosticSummaryAr: String
)

object StudentWeaknessAnalyzer {

    fun analyze(
        completedLessons: Set<String>,
        completedProjects: Set<String>,
        passedLevelQuizzes: Set<String>,
        completedChallenges: Set<String>,
        savedCodes: Map<String, SavedStudentCode>,
        lessonsByLevel: Map<LevelId, List<DartLesson>> = DartCurriculum.lessonsByLevel
    ): StudentWeaknessProfile {
        val unlockedLevels = DartCurriculum.levels.filter { level ->
            CurriculumGate.isLevelUnlocked(
                level = level,
                completedLessons = completedLessons,
                completedProjects = completedProjects,
                lessonsByLevel = lessonsByLevel,
                levelProjects = DartCurriculum.levelProjects
            )
        }
        val activeLevel = unlockedLevels.lastOrNull() ?: LevelId.BEGINNER

        val failedCodes = savedCodes.values.filter { !it.passed }
        val failedTargetIds = failedCodes.map { it.targetId }.toSet()

        val reports = DartSkillTopic.entries.map { topic ->
            val allTargets = topic.lessonIds + topic.challengeIds + topic.projectIds
            val completedTargetsCount = topic.lessonIds.count { it in completedLessons } +
                topic.challengeIds.count { it in completedChallenges } +
                topic.projectIds.count { it in completedProjects }

            val quizBonus = if (topic.quizIds.any { it in passedLevelQuizzes }) 1 else 0
            val denominator = (allTargets.size + 1).coerceAtLeast(1)
            val rawMastery = ((completedTargetsCount + quizBonus) * 100) / denominator

            val failedCount = failedCodes.count { entry ->
                entry.targetId in topic.lessonIds ||
                    entry.targetId in topic.challengeIds ||
                    entry.targetId in topic.quizIds ||
                    entry.targetId in topic.projectIds
            }

            // Penalize mastery slightly when student has unresolved failed drafts on this topic
            val adjustedMastery = (rawMastery - failedCount * 15).coerceIn(0, 100)
            val inCurrentOrEarlierLevel = topic.levelId.order <= activeLevel.order
            val isWeak = failedCount > 0 || (inCurrentOrEarlierLevel && adjustedMastery < 70)

            val reasonAr = when {
                failedCount > 0 -> "لديك $failedCount محاولة غير مجتازة في هذا المحور وتحتاج لتدريب مركز."
                inCurrentOrEarlierLevel && adjustedMastery == 0 -> "لم تبدأ التطبيق العملي لهذا المحور في ${topic.levelId.titleAr} بعد."
                inCurrentOrEarlierLevel && adjustedMastery < 70 -> "نسبة الإتقان ($adjustedMastery%) تشير إلى حاجة لتحديات إضافية لترسيخ الفهم."
                !inCurrentOrEarlierLevel -> "محور مستقبلي في ${topic.levelId.titleAr} (جاهز للاستكشاف المتقدم)."
                else -> "مستوى إتقان جيد ($adjustedMastery%) — يمكنك التحدي بمستوى أصعب."
            }

            TopicMasteryReport(
                topic = topic,
                masteryPercent = adjustedMastery,
                failedAttemptsCount = failedCount,
                isWeakPoint = isWeak,
                reasonAr = reasonAr
            )
        }

        // Prioritize topics in active/earlier levels with failed drafts first, then lowest mastery
        val prioritized = reports.sortedWith(
            compareByDescending<TopicMasteryReport> { it.topic.levelId.order <= activeLevel.order }
                .thenByDescending { it.failedAttemptsCount }
                .thenBy { it.masteryPercent }
                .thenBy { it.topic.levelId.order }
        )

        val weakTopics = prioritized.filter { it.isWeakPoint }.ifEmpty { prioritized.take(2) }
        val primaryWeak = weakTopics.first().topic

        val totalLessons = lessonsByLevel.values.sumOf { it.size }
        val activeLessonIds = lessonsByLevel.values.flatten().map { it.id }.toSet()
        val doneLessons = completedLessons.count { it in activeLessonIds }

        val summaryAr = when {
            failedTargetIds.isNotEmpty() -> {
                "تم رصد ${failedCodes.size} محاولة برمجية تحتاج لتعزيز، وأهم نقطة للتركيز الآن هي «${primaryWeak.titleAr}» ضمن ${activeLevel.titleAr}."
            }
            doneLessons == 0 -> {
                "أنت في بداية ${activeLevel.titleAr}؛ سنبدأ بتحديات تأسيسية مخصصة في «${primaryWeak.titleAr}» لبناء ثقتك في Dart."
            }
            else -> {
                "مستواك النشط هو ${activeLevel.titleAr} ($doneLessons/$totalLessons درساً). المحور الأنسب لتقويته الآن هو «${primaryWeak.titleAr}»."
            }
        }

        return StudentWeaknessProfile(
            activeLevel = activeLevel,
            completedLessonsCount = doneLessons,
            totalLessonsCount = totalLessons,
            topicReports = reports,
            primaryWeakTopic = primaryWeak,
            weakTopics = weakTopics,
            failedDraftTitles = failedCodes.take(5).map { it.titleAr },
            diagnosticSummaryAr = summaryAr
        )
    }
}

data class AiChallengeTestCase(
    val nameAr: String,
    val inputDescriptionAr: String,
    val expectedOutput: String,
    val requiredTokens: List<String> = emptyList()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("nameAr", nameAr)
        put("inputDescriptionAr", inputDescriptionAr)
        put("expectedOutput", expectedOutput)
        put("requiredTokens", JSONArray(requiredTokens))
    }

    companion object {
        fun fromJson(obj: JSONObject): AiChallengeTestCase {
            val tokensArr = obj.optJSONArray("requiredTokens")
            val tokens = if (tokensArr != null) {
                (0 until tokensArr.length())
                    .mapNotNull { tokensArr.optString(it).takeIf { t -> t.isNotBlank() } }
            } else {
                emptyList()
            }
            return AiChallengeTestCase(
                nameAr = obj.optString("nameAr", "اختبار أساسي"),
                inputDescriptionAr = obj.optString("inputDescriptionAr", ""),
                expectedOutput = obj.optString("expectedOutput", ""),
                requiredTokens = tokens
            )
        }
    }
}

data class AiPersonalizedChallenge(
    val id: String,
    val titleAr: String,
    val levelId: LevelId,
    val difficultyAr: String,
    val weaknessTopicId: String,
    val weaknessTopicAr: String,
    val whyForYouAr: String,
    val promptAr: String,
    val starterCode: String,
    val hintAr: String,
    val xpReward: Int,
    val testCases: List<AiChallengeTestCase>,
    val createdAtMillis: Long,
    val isSolved: Boolean = false,
    val lastScorePercent: Int = 0
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("titleAr", titleAr)
        put("levelId", levelId.id)
        put("difficultyAr", difficultyAr)
        put("weaknessTopicId", weaknessTopicId)
        put("weaknessTopicAr", weaknessTopicAr)
        put("whyForYouAr", whyForYouAr)
        put("promptAr", promptAr)
        put("starterCode", starterCode)
        put("hintAr", hintAr)
        put("xpReward", xpReward)
        put("testCases", JSONArray().apply { testCases.forEach { put(it.toJson()) } })
        put("createdAtMillis", createdAtMillis)
        put("isSolved", isSolved)
        put("lastScorePercent", lastScorePercent)
    }

    companion object {
        fun fromJson(obj: JSONObject): AiPersonalizedChallenge? {
            val id = obj.optString("id").trim()
            val title = obj.optString("titleAr").trim()
            val prompt = obj.optString("promptAr").trim()
            if (id.isBlank() || title.isBlank() || prompt.isBlank()) return null

            val level = LevelId.entries.firstOrNull { it.id == obj.optString("levelId") }
                ?: LevelId.BEGINNER
            val difficulty = obj.optString("difficultyAr").takeIf {
                it in listOf("سهل", "متوسط", "متقدم")
            } ?: when (level) {
                LevelId.BEGINNER -> "سهل"
                LevelId.INTERMEDIATE -> "متوسط"
                LevelId.ADVANCED -> "متقدم"
            }
            val tcArr = obj.optJSONArray("testCases")
            val testCases = if (tcArr != null) {
                (0 until tcArr.length()).mapNotNull { idx ->
                    tcArr.optJSONObject(idx)?.let { AiChallengeTestCase.fromJson(it) }
                }
            } else {
                emptyList()
            }
            return AiPersonalizedChallenge(
                id = id,
                titleAr = title,
                levelId = level,
                difficultyAr = difficulty,
                weaknessTopicId = obj.optString("weaknessTopicId", DartSkillTopic.NULL_SAFETY.id),
                weaknessTopicAr = obj.optString("weaknessTopicAr", DartSkillTopic.NULL_SAFETY.shortLabelAr),
                whyForYouAr = obj.optString("whyForYouAr", ""),
                promptAr = prompt,
                starterCode = obj.optString("starterCode").ifBlank {
                    "void main() {\n  // اكتب حلك البرمجي هنا\n  \n}"
                },
                hintAr = obj.optString("hintAr", "راجع متطلبات التحدي وحالات الاختبار."),
                xpReward = obj.optInt("xpReward", 65).coerceIn(30, 150),
                testCases = testCases,
                createdAtMillis = obj.optLong("createdAtMillis", 0L),
                isSolved = obj.optBoolean("isSolved", false),
                lastScorePercent = obj.optInt("lastScorePercent", 0).coerceIn(0, 100)
            )
        }
    }
}

data class AutomatedTestCaseResult(
    val nameAr: String,
    val passed: Boolean,
    val expectedOutput: String,
    val actualOutput: String,
    val reasonAr: String
)

data class AutomatedTestSuiteResult(
    val allPassed: Boolean,
    val scorePercent: Int,
    val passedCount: Int,
    val totalCount: Int,
    val simulatedConsoleOutput: String,
    val summaryFeedbackAr: String,
    val caseResults: List<AutomatedTestCaseResult>
)
