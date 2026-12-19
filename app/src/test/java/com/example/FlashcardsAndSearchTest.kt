package com.example

import com.example.data.curriculum.CurriculumSearchEngine
import com.example.data.curriculum.CurriculumSearchResult
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.FlashcardCategory
import com.example.data.curriculum.FlashcardDeck
import com.example.data.curriculum.FlashcardRating
import com.example.data.curriculum.FlashcardReviewState
import com.example.data.curriculum.FlutterCurriculum
import com.example.data.curriculum.MultiTrackCurriculum
import com.example.data.curriculum.SearchResultType
import com.example.data.curriculum.SpacedRepetitionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FlashcardsAndSearchTest {

    @Test
    fun flashcardDeckHasRichUniqueCardsCoveringAll8TracksCategoriesAndValidLinkedLessons() {
        val cards = FlashcardDeck.allCards
        assertEquals(66, cards.size)
        assertEquals(cards.size, cards.map { it.id }.toSet().size)

        assertTrue(FlashcardDeck.cardsForTrack(DiplomaTrack.DART).size >= 12)
        assertTrue(FlashcardDeck.cardsForTrack(DiplomaTrack.FLUTTER).size >= 14)
        assertEquals(8, FlashcardDeck.cardsForTrack(DiplomaTrack.PYTHON).size)
        assertEquals(8, FlashcardDeck.cardsForTrack(DiplomaTrack.KOTLIN).size)
        assertEquals(5, FlashcardDeck.cardsForTrack(DiplomaTrack.HTML).size)
        assertEquals(5, FlashcardDeck.cardsForTrack(DiplomaTrack.CSS).size)
        assertEquals(5, FlashcardDeck.cardsForTrack(DiplomaTrack.BOOTSTRAP).size)
        assertEquals(5, FlashcardDeck.cardsForTrack(DiplomaTrack.JAVASCRIPT).size)

        DiplomaTrack.entries.forEach { track ->
            assertTrue(
                "Missing flashcards for track ${track.name}",
                FlashcardDeck.cardsForTrack(track).isNotEmpty()
            )
        }

        FlashcardCategory.entries.forEach { category ->
            assertTrue(
                "Missing flashcards for category ${category.name}",
                cards.any { it.category == category }
            )
        }

        val allValidLessonIds = DiplomaTrack.entries
            .flatMap { MultiTrackCurriculum.allLessons(it) }
            .map { it.id }
            .toSet()

        cards.forEach { card ->
            assertTrue(card.frontPromptAr.isNotBlank())
            assertTrue(card.backAnswerAr.isNotBlank())
            card.linkedLessonId?.let { linkedId ->
                assertTrue(
                    "Flashcard ${card.id} references unknown lessonId '$linkedId'",
                    linkedId in allValidLessonIds
                )
            }
        }
    }

    @Test
    fun spacedRepetitionEngineSchedulesIntervalsAndPrioritizesQueueCorrectly() {
        val today = 20_000L

        assertTrue(SpacedRepetitionEngine.isDueToday(null, today))

        // First GOOD -> 1 day interval
        val good1 = SpacedRepetitionEngine.applyRating("fc_d1", null, FlashcardRating.GOOD, today)
        assertEquals(1, good1.intervalDays)
        assertEquals(1, good1.repetitions)
        assertEquals(today + 1, good1.nextReviewEpochDay)
        assertFalse(SpacedRepetitionEngine.isDueToday(good1, today))
        assertTrue(SpacedRepetitionEngine.isDueToday(good1, today + 1))
        assertFalse(good1.isMastered)

        // Second GOOD -> 3 days interval & mastered
        val good2 = SpacedRepetitionEngine.applyRating("fc_d1", good1, FlashcardRating.GOOD, today + 1)
        assertEquals(3, good2.intervalDays)
        assertEquals(2, good2.repetitions)
        assertTrue(good2.isMastered)

        // Third GOOD -> scales by easeFactor
        val good3 = SpacedRepetitionEngine.applyRating("fc_d1", good2, FlashcardRating.GOOD, today + 4)
        assertTrue(good3.intervalDays >= 6)

        // EASY increases easeFactor and jumps ahead faster
        val easy1 = SpacedRepetitionEngine.applyRating("fc_f1", null, FlashcardRating.EASY, today)
        assertEquals(2, easy1.intervalDays)
        assertTrue(easy1.easeFactor > 2.5)
        val easy2 = SpacedRepetitionEngine.applyRating("fc_f1", easy1, FlashcardRating.EASY, today + 2)
        assertEquals(5, easy2.intervalDays)
        assertTrue(easy2.isMastered)

        // AGAIN resets repetitions and keeps card due immediately today
        val again = SpacedRepetitionEngine.applyRating("fc_d1", good2, FlashcardRating.AGAIN, today + 4)
        assertEquals(0, again.intervalDays)
        assertEquals(0, again.repetitions)
        assertEquals(today + 4, again.nextReviewEpochDay)
        assertTrue(SpacedRepetitionEngine.isDueToday(again, today + 4))
        assertTrue(again.easeFactor < good2.easeFactor)

        // Preview labels
        assertEquals("اليوم", SpacedRepetitionEngine.previewNextIntervalLabelAr(null, FlashcardRating.AGAIN, today))
        assertEquals("بعد يوم", SpacedRepetitionEngine.previewNextIntervalLabelAr(null, FlashcardRating.GOOD, today))
        assertEquals("بعد يومين", SpacedRepetitionEngine.previewNextIntervalLabelAr(null, FlashcardRating.EASY, today))

        // Queue priority: AGAIN (due) -> Unseen (due) -> Upcoming (not due)
        val sample = FlashcardDeck.allCards.take(3)
        val reviews = mapOf(
            sample[0].id to FlashcardReviewState(
                cardId = sample[0].id,
                intervalDays = 5,
                repetitions = 2,
                nextReviewEpochDay = today + 5,
                lastRating = FlashcardRating.EASY
            ),
            sample[2].id to FlashcardReviewState(
                cardId = sample[2].id,
                intervalDays = 0,
                repetitions = 0,
                nextReviewEpochDay = today,
                lastRating = FlashcardRating.AGAIN
            )
        )
        val sorted = SpacedRepetitionEngine.sortStudyQueue(sample, reviews, today)
        assertEquals(sample[2].id, sorted[0].id) // AGAIN card first
        assertEquals(sample[1].id, sorted[1].id) // Unseen due card second
        assertEquals(sample[0].id, sorted[2].id) // Future card last
    }

    @Test
    fun curriculumSearchNormalizesArabicAndFindsResultsAcrossAllContentTypes() {
        assertEquals(
            "اداره الحاله",
            CurriculumSearchEngine.normalizeForSearch("إِدَارَةُ الحَالَةِ")
        )
        assertEquals(
            "مبني علي",
            CurriculumSearchEngine.normalizeForSearch("مبني على")
        )

        // Too short query returns empty
        assertTrue(CurriculumSearchEngine.search("a").isEmpty())
        assertTrue(CurriculumSearchEngine.search("   ").isEmpty())

        // English cross-track terms
        val riverpodResults = CurriculumSearchEngine.search("Riverpod")
        assertTrue(riverpodResults.any { it.type == SearchResultType.FLUTTER_LESSON })
        assertTrue(riverpodResults.any { it.type == SearchResultType.INTERVIEW })
        assertTrue(riverpodResults.any { it.type == SearchResultType.FLASHCARD })

        val isolateResults = CurriculumSearchEngine.search("Isolate")
        assertTrue(isolateResults.any { it.type == SearchResultType.DART_LESSON })
        assertTrue(isolateResults.any { it.type == SearchResultType.FLASHCARD })

        // Arabic normalized search without hamza/ta-marbuta
        val arabicResults = CurriculumSearchEngine.search("اداره الحاله")
        assertTrue(arabicResults.isNotEmpty())

        // Type filtering works strictly
        val onlyFlashcards = CurriculumSearchEngine.search(
            query = "Stream",
            filterType = SearchResultType.FLASHCARD
        )
        assertTrue(onlyFlashcards.isNotEmpty())
        assertTrue(onlyFlashcards.all { it is CurriculumSearchResult.FlashcardMatch })

        val onlyInterviews = CurriculumSearchEngine.search(
            query = "BuildContext",
            filterType = SearchResultType.INTERVIEW
        )
        assertTrue(onlyInterviews.isNotEmpty())
        assertTrue(onlyInterviews.all { it is CurriculumSearchResult.InterviewMatch })

        // New multi-track interview & flashcard search coverage (Python, Kotlin, Bootstrap, JS)
        val pythonResults = CurriculumSearchEngine.search("asyncio")
        assertTrue(pythonResults.any { it is CurriculumSearchResult.InterviewMatch && it.question.track == DiplomaTrack.PYTHON })
        assertTrue(pythonResults.any { it is CurriculumSearchResult.FlashcardMatch && it.card.track == DiplomaTrack.PYTHON })
        assertTrue(pythonResults.any { it.badgeAr.contains("Python") })

        val kotlinResults = CurriculumSearchEngine.search("StateFlow")
        assertTrue(kotlinResults.any { it is CurriculumSearchResult.InterviewMatch && it.question.track == DiplomaTrack.KOTLIN })
        assertTrue(kotlinResults.any { it is CurriculumSearchResult.FlashcardMatch && it.card.track == DiplomaTrack.KOTLIN })

        val bootstrapResults = CurriculumSearchEngine.search("Bootstrap 5")
        assertTrue(bootstrapResults.any { it is CurriculumSearchResult.InterviewMatch && it.question.track == DiplomaTrack.BOOTSTRAP })
        assertTrue(bootstrapResults.any { it is CurriculumSearchResult.FlashcardMatch && it.card.track == DiplomaTrack.BOOTSTRAP })
    }
}
