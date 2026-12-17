package com.example.data.curriculum

import kotlin.math.roundToInt

data class LessonStudyNote(
    val lessonId: String,
    val track: DiplomaTrack,
    val levelId: LevelId,
    val lessonTitleAr: String,
    val content: String,
    val isPinned: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class TrackLevelBreakdown(
    val levelId: LevelId,
    val completedLessons: Int,
    val totalLessons: Int,
    val quizPassed: Boolean,
    val projectCompleted: Boolean
) {
    val progressRatio: Float
        get() = if (totalLessons <= 0) 0f else (completedLessons.toFloat() / totalLessons.toFloat()).coerceIn(0f, 1f)
}

data class StudyAnalyticsSummary(
    val overallReadinessPercent: Int,
    val readinessTierAr: String,
    val estimatedStudyMinutesCompleted: Int,
    val dartCompletedLessons: Int,
    val dartTotalLessons: Int,
    val dartLevels: List<TrackLevelBreakdown>,
    val dartCapstoneDone: Boolean,
    val flutterCompletedLessons: Int,
    val flutterTotalLessons: Int,
    val flutterLevels: List<TrackLevelBreakdown>,
    val flutterCapstoneDone: Boolean,
    val masteredInterviewsCount: Int,
    val totalInterviewsCount: Int,
    val averageInterviewAiScore: Double?,
    val masteredFlashcardsCount: Int,
    val dueFlashcardsCount: Int,
    val totalFlashcardsCount: Int,
    val notesCount: Int,
    val pinnedNotesCount: Int,
    val bookmarkedCheatSheetsCount: Int,
    val nextRecommendedActionAr: String,
    val nextRecommendedLessonId: String?
)

object StudyAnalyticsEngine {

    fun compute(
        completedLessons: Set<String>,
        completedProjects: Set<String>,
        passedLevelQuizzes: Set<String>,
        dartLessonsByLevel: Map<LevelId, List<DartLesson>> = DartCurriculum.lessonsByLevel,
        flutterLessonsByLevel: Map<LevelId, List<DartLesson>> = FlutterCurriculum.lessonsByLevel,
        masteredInterviewIds: Set<String> = emptySet(),
        interviewAiScores: Map<String, Int> = emptyMap(),
        flashcardReviews: Map<String, FlashcardReviewState> = emptyMap(),
        notes: Collection<LessonStudyNote> = emptyList(),
        bookmarkedCheatSheetIds: Set<String> = emptySet(),
        todayEpochDay: Long = StreakCalculator.localEpochDay()
    ): StudyAnalyticsSummary {
        val dartAllLessons = LevelId.entries.flatMap { dartLessonsByLevel[it].orEmpty() }
        val flutterAllLessons = LevelId.entries.flatMap { flutterLessonsByLevel[it].orEmpty() }

        val dartLevels = LevelId.entries.map { level ->
            val lessons = dartLessonsByLevel[level].orEmpty()
            val done = lessons.count { it.id in completedLessons }
            val quizId = DartAssessments.levelQuizzes[level]?.id
            val projectId = DartCurriculum.levelProjects[level]?.id
            TrackLevelBreakdown(
                levelId = level,
                completedLessons = done,
                totalLessons = lessons.size,
                quizPassed = quizId != null && quizId in passedLevelQuizzes,
                projectCompleted = projectId != null && projectId in completedProjects
            )
        }

        val flutterLevels = LevelId.entries.map { level ->
            val lessons = flutterLessonsByLevel[level].orEmpty()
            val done = lessons.count { it.id in completedLessons }
            val quizId = FlutterCurriculum.levelQuizzes[level]?.id
            val projectId = FlutterCurriculum.levelProjects[level]?.id
            TrackLevelBreakdown(
                levelId = level,
                completedLessons = done,
                totalLessons = lessons.size,
                quizPassed = quizId != null && quizId in passedLevelQuizzes,
                projectCompleted = projectId != null && projectId in completedProjects
            )
        }

        val dartDone = dartAllLessons.count { it.id in completedLessons }
        val flutterDone = flutterAllLessons.count { it.id in completedLessons }
        val dartCapstoneDone = DartCurriculum.diplomaCapstone.id in completedProjects
        val flutterCapstoneDone = FlutterCurriculum.diplomaCapstone.id in completedProjects

        val validInterviewIds = InterviewQuestionBank.allQuestions.map { it.id }.toSet()
        val masteredInterviews = masteredInterviewIds.count { it in validInterviewIds }
        val totalInterviews = InterviewQuestionBank.allQuestions.size
        val validScores = interviewAiScores.filterKeys { it in validInterviewIds }.values
        val avgInterviewScore = if (validScores.isEmpty()) null else validScores.average()

        val totalFlashcards = FlashcardDeck.allCards.size
        val masteredFlashcards = FlashcardDeck.allCards.count { card ->
            flashcardReviews[card.id]?.isMastered == true
        }
        val dueFlashcards = FlashcardDeck.allCards.count { card ->
            SpacedRepetitionEngine.isDueToday(flashcardReviews[card.id], todayEpochDay)
        }

        val dartRatio = if (dartAllLessons.isEmpty()) 0.0 else dartDone.toDouble() / dartAllLessons.size
        val flutterRatio = if (flutterAllLessons.isEmpty()) 0.0 else flutterDone.toDouble() / flutterAllLessons.size
        val interviewRatio = if (totalInterviews == 0) 0.0 else masteredInterviews.toDouble() / totalInterviews
        val flashcardRatio = if (totalFlashcards == 0) 0.0 else masteredFlashcards.toDouble() / totalFlashcards

        val weightedReadiness = (
            dartRatio * 35.0 +
                flutterRatio * 40.0 +
                interviewRatio * 15.0 +
                flashcardRatio * 10.0
            ).roundToInt().coerceIn(0, 100)

        val tier = when {
            weightedReadiness >= 85 -> "جاهز لسوق العمل الإنتاجي"
            weightedReadiness >= 60 -> "مطور متقدم وقريب من التخرج"
            weightedReadiness >= 30 -> "تقدم قوي ومستقر في المسار"
            weightedReadiness > 0 -> "بداية واعدة في الدبلوم"
            else -> "ابدأ أول درس للانطلاق"
        }

        val lessonMinutes = (dartAllLessons + flutterAllLessons)
            .filter { it.id in completedLessons }
            .sumOf { it.durationMinutes }
        val projectMinutes = completedProjects.size * 25
        val interviewMinutes = masteredInterviews * 5
        val flashcardMinutes = masteredFlashcards * 2
        val totalMinutes = lessonMinutes + projectMinutes + interviewMinutes + flashcardMinutes

        val nextDartLesson = dartAllLessons.firstOrNull { it.id !in completedLessons }
        val nextFlutterLesson = flutterAllLessons.firstOrNull { it.id !in completedLessons }

        val (nextActionAr, nextLessonId) = when {
            nextDartLesson != null ->
                "أكمل درس Dart التالي: «${nextDartLesson.title}» لفتح مستويات دبلوم Flutter." to nextDartLesson.id
            !dartCapstoneDone ->
                "أنهيت دروس Dart! أنجز مشروع التخرج النهائي لـ Dart لفتح دبلوم Flutter بالكامل." to null
            nextFlutterLesson != null ->
                "واصل دبلوم Flutter مع درس: «${nextFlutterLesson.title}»." to nextFlutterLesson.id
            masteredInterviews < totalInterviews ->
                "استعد للمقابلات التقنية! بقي ${totalInterviews - masteredInterviews} سؤالاً في بنك المقابلات." to null
            else ->
                "إنجاز رائع! راجع البطاقات المستحقة اليوم للحفاظ على الجاهزية القصوى." to null
        }

        return StudyAnalyticsSummary(
            overallReadinessPercent = weightedReadiness,
            readinessTierAr = tier,
            estimatedStudyMinutesCompleted = totalMinutes,
            dartCompletedLessons = dartDone,
            dartTotalLessons = dartAllLessons.size,
            dartLevels = dartLevels,
            dartCapstoneDone = dartCapstoneDone,
            flutterCompletedLessons = flutterDone,
            flutterTotalLessons = flutterAllLessons.size,
            flutterLevels = flutterLevels,
            flutterCapstoneDone = flutterCapstoneDone,
            masteredInterviewsCount = masteredInterviews,
            totalInterviewsCount = totalInterviews,
            averageInterviewAiScore = avgInterviewScore,
            masteredFlashcardsCount = masteredFlashcards,
            dueFlashcardsCount = dueFlashcards,
            totalFlashcardsCount = totalFlashcards,
            notesCount = notes.size,
            pinnedNotesCount = notes.count { it.isPinned },
            bookmarkedCheatSheetsCount = bookmarkedCheatSheetIds.size,
            nextRecommendedActionAr = nextActionAr,
            nextRecommendedLessonId = nextLessonId
        )
    }

    fun formatStudyDurationAr(minutes: Int): String {
        if (minutes <= 0) return "0 دقيقة"
        val hours = minutes / 60
        val rem = minutes % 60
        return when {
            hours == 0 -> "$rem دقيقة"
            rem == 0 -> "$hours ساعة"
            else -> "$hours س $rem د"
        }
    }

    fun buildPlainTextReport(summary: StudyAnalyticsSummary, xp: Int, streakDays: Int): String {
        val avgScoreLine = summary.averageInterviewAiScore?.let {
            "متوسط تقييم AI في المقابلات: ${"%.1f".format(it)} / 10\n"
        } ?: ""
        return buildString {
            appendLine("📊 تقرير التقدم الدراسي — Rawaj Dart & Flutter")
            appendLine("────────────────────────")
            appendLine("• الجاهزية الشاملة: ${summary.overallReadinessPercent}% (${summary.readinessTierAr})")
            appendLine("• وقت التعلم المنجز: ${formatStudyDurationAr(summary.estimatedStudyMinutesCompleted)}")
            appendLine("• النقاط والسلسلة: $xp XP • $streakDays يوم Streak")
            appendLine("• دبلوم Dart 3: ${summary.dartCompletedLessons}/${summary.dartTotalLessons} درس")
            appendLine("• دبلوم Flutter: ${summary.flutterCompletedLessons}/${summary.flutterTotalLessons} درس")
            appendLine("• التحضير للمقابلات: ${summary.masteredInterviewsCount}/${summary.totalInterviewsCount} سؤال متقن")
            if (avgScoreLine.isNotEmpty()) append("• $avgScoreLine")
            appendLine("• بطاقات المراجعة المتقنة: ${summary.masteredFlashcardsCount}/${summary.totalFlashcardsCount}")
            appendLine("• ملاحظاتي الشخصية: ${summary.notesCount} ملاحظة (${summary.pinnedNotesCount} مثبتة)")
            appendLine("• الخطوة الموصى بها: ${summary.nextRecommendedActionAr}")
        }.trim()
    }
}
