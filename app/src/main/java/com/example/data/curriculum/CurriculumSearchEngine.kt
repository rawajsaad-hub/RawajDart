package com.example.data.curriculum

enum class SearchResultType(val id: String, val labelAr: String) {
    DART_LESSON("dart_lesson", "درس Dart"),
    FLUTTER_LESSON("flutter_lesson", "درس Flutter"),
    INTERVIEW("interview", "سؤال مقابلة"),
    FLASHCARD("flashcard", "بطاقة مراجعة"),
    CHEAT_SHEET("cheat_sheet", "مرجع Widget"),
    NOTE("note", "ملاحظاتي")
}

sealed interface CurriculumSearchResult {
    val resultId: String
    val type: SearchResultType
    val titleAr: String
    val subtitleAr: String
    val badgeAr: String
    val matchSnippetAr: String
    val relevanceScore: Int

    data class LessonMatch(
        val lesson: DartLesson,
        override val matchSnippetAr: String,
        override val relevanceScore: Int
    ) : CurriculumSearchResult {
        override val resultId: String = "lesson_${lesson.id}"
        override val type: SearchResultType = if (lesson.track == DiplomaTrack.FLUTTER) {
            SearchResultType.FLUTTER_LESSON
        } else {
            SearchResultType.DART_LESSON
        }
        override val titleAr: String = lesson.title
        override val subtitleAr: String = lesson.subtitle
        override val badgeAr: String = "${if (lesson.track == DiplomaTrack.FLUTTER) "Flutter" else "Dart"} • ${lesson.levelId.titleAr}"
    }

    data class InterviewMatch(
        val question: InterviewQuestion,
        override val matchSnippetAr: String,
        override val relevanceScore: Int
    ) : CurriculumSearchResult {
        override val resultId: String = "interview_${question.id}"
        override val type: SearchResultType = SearchResultType.INTERVIEW
        override val titleAr: String = question.questionAr
        override val subtitleAr: String = question.category.labelAr
        override val badgeAr: String = "مقابلة • ${question.level.labelAr}"
    }

    data class FlashcardMatch(
        val card: StudyFlashcard,
        override val matchSnippetAr: String,
        override val relevanceScore: Int
    ) : CurriculumSearchResult {
        override val resultId: String = "flashcard_${card.id}"
        override val type: SearchResultType = SearchResultType.FLASHCARD
        override val titleAr: String = card.frontPromptAr
        override val subtitleAr: String = card.category.labelAr
        override val badgeAr: String = "بطاقة • ${if (card.track == DiplomaTrack.FLUTTER) "Flutter" else "Dart"}"
    }

    data class CheatSheetMatch(
        val item: FlutterWidgetCheatItem,
        override val matchSnippetAr: String,
        override val relevanceScore: Int
    ) : CurriculumSearchResult {
        override val resultId: String = "cheatsheet_${item.id}"
        override val type: SearchResultType = SearchResultType.CHEAT_SHEET
        override val titleAr: String = item.name
        override val subtitleAr: String = item.category.labelAr
        override val badgeAr: String = "مرجع Flutter • ${item.category.labelAr}"
    }

    data class NoteMatch(
        val note: LessonStudyNote,
        override val matchSnippetAr: String,
        override val relevanceScore: Int
    ) : CurriculumSearchResult {
        override val resultId: String = "note_${note.lessonId}"
        override val type: SearchResultType = SearchResultType.NOTE
        override val titleAr: String = note.lessonTitleAr
        override val subtitleAr: String = if (note.isPinned) "ملاحظة مثبتة" else "ملاحظة شخصية"
        override val badgeAr: String = "ملاحظتي • ${if (note.track == DiplomaTrack.FLUTTER) "Flutter" else "Dart"}"
    }
}

object CurriculumSearchEngine {

    private val arabicDiacriticsRegex = Regex("[\\u064B-\\u065F\\u0670]")

    fun normalizeForSearch(input: String): String {
        return input
            .lowercase()
            .replace(arabicDiacriticsRegex, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .trim()
    }

    fun search(
        query: String,
        dartLessons: List<DartLesson> = DartCurriculum.allLessons,
        flutterLessons: List<DartLesson> = FlutterCurriculum.allLessons,
        interviewQuestions: List<InterviewQuestion> = InterviewQuestionBank.allQuestions,
        flashcards: List<StudyFlashcard> = FlashcardDeck.allCards,
        cheatSheetItems: List<FlutterWidgetCheatItem> = FlutterCheatSheetCatalog.allItems,
        studyNotes: Collection<LessonStudyNote> = emptyList(),
        filterType: SearchResultType? = null
    ): List<CurriculumSearchResult> {
        val normQuery = normalizeForSearch(query)
        if (normQuery.length < 2) return emptyList()
        val tokens = normQuery.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (tokens.isEmpty()) return emptyList()

        val results = mutableListOf<CurriculumSearchResult>()

        fun scoreLesson(lesson: DartLesson) {
            val titleNorm = normalizeForSearch(lesson.title)
            val subNorm = normalizeForSearch(lesson.subtitle)
            val coreNorm = normalizeForSearch(lesson.coreConcept)
            val sectionsNorm = normalizeForSearch(
                lesson.deepDiveSections.joinToString(" ") { "${it.title} ${it.explanation}" }
            )
            val codeNorm = normalizeForSearch(lesson.codeExample)
            val combined = "$titleNorm $subNorm $coreNorm $sectionsNorm $codeNorm"
            if (!tokens.all { it in combined }) return

            var score = 0
            if (normQuery in titleNorm) score += 100
            if (normQuery in subNorm) score += 60
            if (tokens.all { it in titleNorm || it in subNorm }) score += 50
            if (normQuery in coreNorm) score += 35
            if (normQuery in sectionsNorm) score += 25
            if (normQuery in codeNorm) score += 20

            val snippet = when {
                tokens.any { it in coreNorm } -> lesson.coreConcept.take(120)
                else -> lesson.deepDiveSections.firstOrNull { sec ->
                    val sNorm = normalizeForSearch("${sec.title} ${sec.explanation}")
                    tokens.any { it in sNorm }
                }?.let { "${it.title}: ${it.explanation.take(90)}" } ?: lesson.subtitle
            }

            results += CurriculumSearchResult.LessonMatch(
                lesson = lesson,
                matchSnippetAr = snippet,
                relevanceScore = score.coerceAtLeast(10)
            )
        }

        if (filterType == null || filterType == SearchResultType.DART_LESSON) {
            dartLessons.forEach(::scoreLesson)
        }
        if (filterType == null || filterType == SearchResultType.FLUTTER_LESSON) {
            flutterLessons.forEach(::scoreLesson)
        }

        if (filterType == null || filterType == SearchResultType.INTERVIEW) {
            interviewQuestions.forEach { q ->
                val qNorm = normalizeForSearch(q.questionAr)
                val ansNorm = normalizeForSearch(q.modelAnswerAr)
                val ptsNorm = normalizeForSearch(q.keyPointsAr.joinToString(" "))
                val catNorm = normalizeForSearch("${q.category.labelAr} ${q.level.labelAr}")
                val codeNorm = normalizeForSearch(q.codeExample.orEmpty())
                val combined = "$qNorm $ansNorm $ptsNorm $catNorm $codeNorm"
                if (!tokens.all { it in combined }) return@forEach

                var score = 0
                if (normQuery in qNorm) score += 90
                if (normQuery in ansNorm) score += 45
                if (normQuery in ptsNorm) score += 30
                if (normQuery in codeNorm) score += 20

                results += CurriculumSearchResult.InterviewMatch(
                    question = q,
                    matchSnippetAr = q.modelAnswerAr.take(120),
                    relevanceScore = score.coerceAtLeast(10)
                )
            }
        }

        if (filterType == null || filterType == SearchResultType.FLASHCARD) {
            flashcards.forEach { card ->
                val frontNorm = normalizeForSearch(card.frontPromptAr)
                val backNorm = normalizeForSearch(card.backAnswerAr)
                val codeNorm = normalizeForSearch(card.codeHint.orEmpty())
                val catNorm = normalizeForSearch(card.category.labelAr)
                val combined = "$frontNorm $backNorm $codeNorm $catNorm"
                if (!tokens.all { it in combined }) return@forEach

                var score = 0
                if (normQuery in frontNorm) score += 85
                if (normQuery in backNorm) score += 40
                if (normQuery in codeNorm) score += 20

                results += CurriculumSearchResult.FlashcardMatch(
                    card = card,
                    matchSnippetAr = card.backAnswerAr.take(120),
                    relevanceScore = score.coerceAtLeast(10)
                )
            }
        }

        if (filterType == null || filterType == SearchResultType.CHEAT_SHEET) {
            cheatSheetItems.forEach { item ->
                val nameNorm = normalizeForSearch(item.name)
                val sumNorm = normalizeForSearch(item.summaryAr)
                val whenNorm = normalizeForSearch("${item.whenToUseAr} ${item.proTipAr}")
                val propsNorm = normalizeForSearch(item.keyProperties.joinToString(" "))
                val codeNorm = normalizeForSearch(item.codeSnippet)
                val catNorm = normalizeForSearch(item.category.labelAr)
                val combined = "$nameNorm $sumNorm $whenNorm $propsNorm $codeNorm $catNorm"
                if (!tokens.all { it in combined }) return@forEach

                var score = 0
                if (normQuery in nameNorm) score += 95
                if (normQuery in propsNorm) score += 55
                if (normQuery in sumNorm) score += 45
                if (normQuery in whenNorm) score += 30
                if (normQuery in codeNorm) score += 20

                results += CurriculumSearchResult.CheatSheetMatch(
                    item = item,
                    matchSnippetAr = item.summaryAr.take(120),
                    relevanceScore = score.coerceAtLeast(10)
                )
            }
        }

        if (filterType == null || filterType == SearchResultType.NOTE) {
            studyNotes.forEach { note ->
                val titleNorm = normalizeForSearch(note.lessonTitleAr)
                val bodyNorm = normalizeForSearch(note.content)
                val combined = "$titleNorm $bodyNorm"
                if (!tokens.all { it in combined }) return@forEach

                var score = if (note.isPinned) 15 else 0
                if (normQuery in titleNorm) score += 75
                if (normQuery in bodyNorm) score += 80

                results += CurriculumSearchResult.NoteMatch(
                    note = note,
                    matchSnippetAr = note.content.take(120),
                    relevanceScore = score.coerceAtLeast(10)
                )
            }
        }

        return results.sortedByDescending { it.relevanceScore }
    }
}
