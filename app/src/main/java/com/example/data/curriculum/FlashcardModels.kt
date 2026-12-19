package com.example.data.curriculum

import kotlin.math.roundToInt

enum class FlashcardCategory(val id: String, val labelAr: String) {
    SYNTAX_TYPES("syntax_types", "القواعد والأنواع"),
    ASYNC_CONCURRENCY("async_concurrency", "التزامن والـ Streams"),
    WIDGETS_LAYOUT("widgets_layout", "الـ Widgets والتخطيط"),
    STATE_ARCH("state_arch", "الحالة والمعمارية"),
    PERF_RELEASE("perf_release", "الأداء والنشر"),
    WEB_UI("web_ui", "HTML5 و CSS3 و Bootstrap"),
    JS_DOM("js_dom", "JavaScript و DOM"),
    KOTLIN_COROUTINES("kotlin_coroutines", "Kotlin و Coroutines"),
    PYTHON_CORE("python_core", "Python وهياكل البيانات")
}

enum class FlashcardRating(val id: String, val labelAr: String) {
    AGAIN("again", "أعدها قريباً"),
    GOOD("good", "جيدة"),
    EASY("easy", "سهلة ✓");

    companion object {
        fun fromId(raw: String?): FlashcardRating? =
            entries.firstOrNull { it.id == raw }
    }
}

data class StudyFlashcard(
    val id: String,
    val track: DiplomaTrack,
    val levelId: LevelId,
    val category: FlashcardCategory,
    val frontPromptAr: String,
    val backAnswerAr: String,
    val codeHint: String? = null,
    val linkedLessonId: String? = null
)

data class FlashcardReviewState(
    val cardId: String,
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
    val repetitions: Int = 0,
    val nextReviewEpochDay: Long = 0L,
    val lastRating: FlashcardRating? = null
) {
    val isMastered: Boolean get() = repetitions >= 2 || intervalDays >= 3
}

object SpacedRepetitionEngine {

    fun isDueToday(state: FlashcardReviewState?, todayEpochDay: Long): Boolean {
        if (state == null) return true
        return state.nextReviewEpochDay <= todayEpochDay
    }

    fun applyRating(
        cardId: String,
        current: FlashcardReviewState?,
        rating: FlashcardRating,
        todayEpochDay: Long
    ): FlashcardReviewState {
        val base = current ?: FlashcardReviewState(cardId = cardId)
        return when (rating) {
            FlashcardRating.AGAIN -> base.copy(
                intervalDays = 0,
                easeFactor = (base.easeFactor - 0.2).coerceAtLeast(1.3),
                repetitions = 0,
                nextReviewEpochDay = todayEpochDay,
                lastRating = rating
            )
            FlashcardRating.GOOD -> {
                val nextReps = base.repetitions + 1
                val nextInterval = when (nextReps) {
                    1 -> 1
                    2 -> 3
                    else -> (base.intervalDays.coerceAtLeast(3) * base.easeFactor).roundToInt().coerceAtLeast(4)
                }
                base.copy(
                    intervalDays = nextInterval,
                    easeFactor = base.easeFactor.coerceIn(1.3, 3.0),
                    repetitions = nextReps,
                    nextReviewEpochDay = todayEpochDay + nextInterval,
                    lastRating = rating
                )
            }
            FlashcardRating.EASY -> {
                val nextReps = base.repetitions + 1
                val nextEase = (base.easeFactor + 0.15).coerceAtMost(3.0)
                val nextInterval = when (nextReps) {
                    1 -> 2
                    2 -> 5
                    else -> (base.intervalDays.coerceAtLeast(4) * nextEase * 1.25).roundToInt().coerceAtLeast(6)
                }
                base.copy(
                    intervalDays = nextInterval,
                    easeFactor = nextEase,
                    repetitions = nextReps,
                    nextReviewEpochDay = todayEpochDay + nextInterval,
                    lastRating = rating
                )
            }
        }
    }

    fun previewNextIntervalLabelAr(
        current: FlashcardReviewState?,
        rating: FlashcardRating,
        todayEpochDay: Long
    ): String {
        val preview = applyRating("preview", current, rating, todayEpochDay)
        return when (preview.intervalDays) {
            0 -> "اليوم"
            1 -> "بعد يوم"
            2 -> "بعد يومين"
            in 3..10 -> "بعد ${preview.intervalDays} أيام"
            else -> "بعد ${preview.intervalDays} يوماً"
        }
    }

    fun sortStudyQueue(
        cards: List<StudyFlashcard>,
        reviews: Map<String, FlashcardReviewState>,
        todayEpochDay: Long
    ): List<StudyFlashcard> {
        return cards.sortedWith(
            compareBy<StudyFlashcard>(
                // 1. Due cards first (0), upcoming cards later (1)
                { if (isDueToday(reviews[it.id], todayEpochDay)) 0 else 1 },
                // 2. Cards rated AGAIN come first, then unseen cards, then earliest scheduled
                {
                    val state = reviews[it.id]
                    when {
                        state?.lastRating == FlashcardRating.AGAIN -> 0
                        state == null -> 1
                        else -> 2
                    }
                },
                { reviews[it.id]?.nextReviewEpochDay ?: 0L },
                { it.levelId.order }
            )
        )
    }
}
