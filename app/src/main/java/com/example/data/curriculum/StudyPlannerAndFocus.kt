package com.example.data.curriculum

import kotlin.math.ceil

enum class StudyPace(
    val id: String,
    val labelAr: String,
    val dailyTargetMinutes: Int,
    val descriptionAr: String
) {
    LIGHT(
        id = "light",
        labelAr = "هادئ",
        dailyTargetMinutes = 25,
        descriptionAr = "25 دقيقة يومياً • مناسب مع العمل أو الدراسة"
    ),
    BALANCED(
        id = "balanced",
        labelAr = "متوازن",
        dailyTargetMinutes = 45,
        descriptionAr = "45 دقيقة يومياً • أفضل توازن للتثبيت السريع"
    ),
    INTENSIVE(
        id = "intensive",
        labelAr = "مكثف",
        dailyTargetMinutes = 90,
        descriptionAr = "90 دقيقة يومياً • أسرع طريق للجاهزية الإنتاجية"
    );

    companion object {
        fun fromId(raw: String?): StudyPace =
            entries.firstOrNull { it.id == raw } ?: BALANCED
    }
}

enum class FocusSessionPreset(
    val id: String,
    val labelAr: String,
    val focusMinutes: Int,
    val breakMinutes: Int
) {
    QUICK_15("quick_15", "سريعة 15 د", 15, 3),
    CLASSIC_25("classic_25", "بومودورو 25 د", 25, 5),
    DEEP_45("deep_45", "عميق 45 د", 45, 10)
}

enum class FocusPhase(val labelAr: String) {
    FOCUS("جلسة تركيز"),
    BREAK("استراحة قصيرة")
}

data class StudyPlannerState(
    val pace: StudyPace = StudyPace.BALANCED,
    val todayEpochDay: Long = 0L,
    val todayFocusMinutes: Int = 0,
    val totalFocusMinutes: Int = 0,
    val completedFocusSessions: Int = 0
) {
    fun effectiveTodayMinutes(currentEpochDay: Long = StreakCalculator.localEpochDay()): Int =
        if (todayEpochDay == currentEpochDay) todayFocusMinutes else 0
}

data class PlannedDaySchedule(
    val dayNumber: Int,
    val dayLabelAr: String,
    val plannedLessons: List<DartLesson>,
    val estimatedMinutes: Int,
    val reviewTipAr: String
)

data class SmartStudyPlan(
    val pace: StudyPace,
    val remainingLessonsCount: Int,
    val remainingMinutes: Int,
    val estimatedDaysToGraduate: Int,
    val upcomingWeek: List<PlannedDaySchedule>,
    val nextLessonToFocus: DartLesson?,
    val todayFocusMinutes: Int,
    val todayGoalProgressRatio: Float,
    val isTodayGoalMet: Boolean
)

object StudyPlannerEngine {

    private val reviewHintsAr = listOf(
        "أنهِ الجلسة بمراجعة 5 بطاقات Flashcards لتثبيت المفهوم.",
        "جرّب حل سؤال مقابلة تقنية واحد مرتبط بموضوع اليوم.",
        "دوّن سطرين كملخص شخصي في دفتر ملاحظات الدرس.",
        "طبّق مثال الدرس في مختبر Dart أو راجع مرجع Flutter السريع.",
        "اختبر نفسك في التحدي اليومي لحماية سلسلتك (Streak).",
        "راجع البطاقات المستحقة اليوم بنظام التكرار المتباعد.",
        "مراجعة أسبوعية شاملة لملاحظاتك المثبتة والمفاهيم الصعبة."
    )

    fun buildPlan(
        plannerState: StudyPlannerState,
        completedLessons: Set<String>,
        dartLessonsByLevel: Map<LevelId, List<DartLesson>> = DartCurriculum.lessonsByLevel,
        flutterLessonsByLevel: Map<LevelId, List<DartLesson>> = FlutterCurriculum.lessonsByLevel,
        todayEpochDay: Long = StreakCalculator.localEpochDay()
    ): SmartStudyPlan {
        val pace = plannerState.pace
        val orderedLessons = LevelId.entries.flatMap { dartLessonsByLevel[it].orEmpty() } +
            LevelId.entries.flatMap { flutterLessonsByLevel[it].orEmpty() }

        val remaining = orderedLessons.filter { it.id !in completedLessons }
        val remainingMinutes = remaining.sumOf { it.durationMinutes.coerceAtLeast(10) }
        val estimatedDays = if (remaining.isEmpty()) {
            0
        } else {
            ceil(remainingMinutes.toDouble() / pace.dailyTargetMinutes.toDouble())
                .toInt()
                .coerceAtLeast(1)
        }

        val upcomingDays = mutableListOf<PlannedDaySchedule>()
        var cursor = 0
        for (day in 1..7) {
            if (cursor >= remaining.size) break
            val dayLessons = mutableListOf<DartLesson>()
            var accumulatedMinutes = 0
            while (cursor < remaining.size) {
                val candidate = remaining[cursor]
                val candidateMin = candidate.durationMinutes.coerceAtLeast(10)
                if (dayLessons.isNotEmpty() && accumulatedMinutes + candidateMin > pace.dailyTargetMinutes) {
                    break
                }
                dayLessons += candidate
                accumulatedMinutes += candidateMin
                cursor++
                if (accumulatedMinutes >= pace.dailyTargetMinutes) break
            }
            val label = when (day) {
                1 -> "اليوم 1 (اليوم)"
                2 -> "اليوم 2 (غداً)"
                else -> "اليوم $day"
            }
            upcomingDays += PlannedDaySchedule(
                dayNumber = day,
                dayLabelAr = label,
                plannedLessons = dayLessons,
                estimatedMinutes = accumulatedMinutes,
                reviewTipAr = reviewHintsAr[(day - 1) % reviewHintsAr.size]
            )
        }

        val todayMinutes = plannerState.effectiveTodayMinutes(todayEpochDay)
        val ratio = (todayMinutes.toFloat() / pace.dailyTargetMinutes.toFloat()).coerceIn(0f, 1f)

        return SmartStudyPlan(
            pace = pace,
            remainingLessonsCount = remaining.size,
            remainingMinutes = remainingMinutes,
            estimatedDaysToGraduate = estimatedDays,
            upcomingWeek = upcomingDays,
            nextLessonToFocus = remaining.firstOrNull(),
            todayFocusMinutes = todayMinutes,
            todayGoalProgressRatio = ratio,
            isTodayGoalMet = todayMinutes >= pace.dailyTargetMinutes
        )
    }
}
