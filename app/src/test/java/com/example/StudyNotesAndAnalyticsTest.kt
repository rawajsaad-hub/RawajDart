package com.example

import com.example.data.curriculum.CurriculumSearchEngine
import com.example.data.curriculum.CurriculumSearchResult
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.FlashcardDeck
import com.example.data.curriculum.FlashcardRating
import com.example.data.curriculum.FlashcardReviewState
import com.example.data.curriculum.FlutterCurriculum
import com.example.data.curriculum.InterviewQuestionBank
import com.example.data.curriculum.LessonStudyNote
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.SearchResultType
import com.example.data.curriculum.StudyAnalyticsEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyNotesAndAnalyticsTest {

    @Test
    fun analyticsComputesZeroAndFullReadinessAccurately() {
        val today = 20_000L

        // Fresh learner
        val emptySummary = StudyAnalyticsEngine.compute(
            completedLessons = emptySet(),
            completedProjects = emptySet(),
            passedLevelQuizzes = emptySet(),
            todayEpochDay = today
        )
        assertEquals(0, emptySummary.overallReadinessPercent)
        assertEquals(0, emptySummary.estimatedStudyMinutesCompleted)
        assertEquals(DartCurriculum.allLessons.size, emptySummary.dartTotalLessons)
        assertEquals(FlutterCurriculum.allLessons.size, emptySummary.flutterTotalLessons)
        assertEquals(FlashcardDeck.allCards.size, emptySummary.dueFlashcardsCount)
        assertNotNull(emptySummary.nextRecommendedLessonId)
        assertNull(emptySummary.averageInterviewAiScore)

        // Fully graduated learner
        val allLessons = (DartCurriculum.allLessons + FlutterCurriculum.allLessons).map { it.id }.toSet()
        val allProjects = (
            DartCurriculum.levelProjects.values.map { it.id } +
                DartCurriculum.diplomaCapstone.id +
                FlutterCurriculum.levelProjects.values.map { it.id } +
                FlutterCurriculum.diplomaCapstone.id
            ).toSet()
        val allInterviews = InterviewQuestionBank.allQuestions.map { it.id }.toSet()
        val scores = allInterviews.associateWith { 9 }
        val masteredCards = FlashcardDeck.allCards.associate { card ->
            card.id to FlashcardReviewState(
                cardId = card.id,
                intervalDays = 7,
                repetitions = 3,
                nextReviewEpochDay = today + 7,
                lastRating = FlashcardRating.EASY
            )
        }
        val notes = listOf(
            LessonStudyNote(
                lessonId = "fb1",
                track = DiplomaTrack.FLUTTER,
                levelId = LevelId.BEGINNER,
                lessonTitleAr = "معمارية Flutter",
                content = "ملخص الأشجار الثلاث: Widget و Element و RenderObject",
                isPinned = true
            )
        )

        val fullSummary = StudyAnalyticsEngine.compute(
            completedLessons = allLessons,
            completedProjects = allProjects,
            passedLevelQuizzes = emptySet(),
            masteredInterviewIds = allInterviews,
            interviewAiScores = scores,
            flashcardReviews = masteredCards,
            notes = notes,
            bookmarkedCheatSheetIds = setOf("wcs_1", "wcs_5"),
            todayEpochDay = today
        )
        assertEquals(100, fullSummary.overallReadinessPercent)
        assertEquals(0, fullSummary.dueFlashcardsCount)
        assertEquals(FlashcardDeck.allCards.size, fullSummary.masteredFlashcardsCount)
        assertEquals(9.0, fullSummary.averageInterviewAiScore ?: 0.0, 0.01)
        assertEquals(1, fullSummary.notesCount)
        assertEquals(1, fullSummary.pinnedNotesCount)
        assertEquals(2, fullSummary.bookmarkedCheatSheetsCount)
        assertTrue(fullSummary.dartCapstoneDone)
        assertTrue(fullSummary.flutterCapstoneDone)
        assertTrue(fullSummary.estimatedStudyMinutesCompleted > 300)

        val report = StudyAnalyticsEngine.buildPlainTextReport(fullSummary, xp = 2400, streakDays = 14)
        assertTrue(report.contains("100%"))
        assertTrue(report.contains("2400 XP"))
        assertTrue(report.contains("14 يوم Streak"))
    }

    @Test
    fun durationFormattingAndGlobalNoteSearchWorkProperly() {
        assertEquals("0 دقيقة", StudyAnalyticsEngine.formatStudyDurationAr(0))
        assertEquals("45 دقيقة", StudyAnalyticsEngine.formatStudyDurationAr(45))
        assertEquals("2 ساعة", StudyAnalyticsEngine.formatStudyDurationAr(120))
        assertEquals("1 س 30 د", StudyAnalyticsEngine.formatStudyDurationAr(90))

        val notes = listOf(
            LessonStudyNote(
                lessonId = "fi5",
                track = DiplomaTrack.FLUTTER,
                levelId = LevelId.INTERMEDIATE,
                lessonTitleAr = "إدارة الحالة بـ Riverpod",
                content = "تذكر استخدام ref.watch داخل build و ref.read داخل الأزرار",
                isPinned = true
            )
        )
        val noteMatches = CurriculumSearchEngine.search(
            query = "ref.watch",
            studyNotes = notes,
            filterType = SearchResultType.NOTE
        )
        assertEquals(1, noteMatches.size)
        val match = noteMatches.first() as CurriculumSearchResult.NoteMatch
        assertEquals("fi5", match.note.lessonId)
    }
}
