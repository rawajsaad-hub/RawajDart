package com.example

import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.InterviewAnswerEvaluation
import com.example.data.curriculum.InterviewCategory
import com.example.data.curriculum.InterviewLevel
import com.example.data.curriculum.InterviewQuestionBank
import com.example.data.curriculum.MockInterviewFocus
import com.example.data.curriculum.MockInterviewReport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InterviewPrepTest {

    @Test
    fun interviewQuestionBank_has48CuratedQuestionsAcrossAll8TracksLevelsAndCategories() {
        val all = InterviewQuestionBank.allQuestions
        assertEquals(48, all.size)
        assertEquals(48, all.map { it.id }.toSet().size)

        assertEquals(16, InterviewQuestionBank.questionsForLevel(InterviewLevel.JUNIOR).size)
        assertEquals(16, InterviewQuestionBank.questionsForLevel(InterviewLevel.MID).size)
        assertEquals(16, InterviewQuestionBank.questionsForLevel(InterviewLevel.SENIOR).size)

        DiplomaTrack.entries.forEach { track ->
            assertTrue(
                "Track $track should have interview questions",
                InterviewQuestionBank.questionsForTrack(track).isNotEmpty()
            )
        }
        assertEquals(6, InterviewQuestionBank.questionsForTrack(DiplomaTrack.PYTHON).size)
        assertEquals(6, InterviewQuestionBank.questionsForTrack(DiplomaTrack.KOTLIN).size)
        assertEquals(3, InterviewQuestionBank.questionsForTrack(DiplomaTrack.HTML).size)
        assertEquals(3, InterviewQuestionBank.questionsForTrack(DiplomaTrack.CSS).size)
        assertEquals(3, InterviewQuestionBank.questionsForTrack(DiplomaTrack.BOOTSTRAP).size)
        assertEquals(3, InterviewQuestionBank.questionsForTrack(DiplomaTrack.JAVASCRIPT).size)

        InterviewCategory.entries.forEach { cat ->
            assertTrue("Category $cat should have questions", all.any { it.category == cat })
        }

        assertTrue(MockInterviewFocus.entries.containsAll(listOf(
            MockInterviewFocus.BOTH,
            MockInterviewFocus.PYTHON,
            MockInterviewFocus.KOTLIN,
            MockInterviewFocus.WEB,
            MockInterviewFocus.ALL_TRACKS
        )))

        all.forEach { q ->
            assertTrue(q.questionAr.isNotBlank())
            assertTrue(q.contextHintAr.isNotBlank())
            assertTrue(q.modelAnswerAr.isNotBlank())
            assertTrue("Question ${q.id} needs >= 3 key points", q.keyPointsAr.size >= 3)
            assertTrue(q.commonMistakeAr.isNotBlank())
            assertTrue(q.followUpQuestionAr.isNotBlank())
        }
        assertNotNull(InterviewQuestionBank.findById("iq_j1"))
        assertNotNull(InterviewQuestionBank.findById("iq_s8"))
        assertNotNull(InterviewQuestionBank.findById("iq_py1"))
        assertNotNull(InterviewQuestionBank.findById("iq_kt3"))
        assertNotNull(InterviewQuestionBank.findById("iq_web7"))
        assertNotNull(InterviewQuestionBank.findById("iq_web12"))
    }

    @Test
    fun interviewLevelsAndEvaluationPassThresholds_workAccurately() {
        assertEquals(InterviewLevel.JUNIOR, InterviewLevel.fromId("junior"))
        assertEquals(InterviewLevel.MID, InterviewLevel.fromId("mid"))
        assertEquals(InterviewLevel.SENIOR, InterviewLevel.fromId("senior"))
        assertEquals(InterviewLevel.JUNIOR, InterviewLevel.fromId("unknown"))

        val strongEval = InterviewAnswerEvaluation(
            scoreOutOf10 = 8,
            verdictAr = "إجابة ممتازة ومكتملة تقنياً",
            strengthsAr = listOf("شرح دقيق لـ const", "ربط صحيح بأداء Flutter"),
            missingPointsAr = listOf("ذكر Canonicalization"),
            improvedAnswerAr = "const ثابت وقت الترجمة...",
            followUpQuestionAr = "ما الفرق مع static final؟"
        )
        assertTrue(strongEval.isStrongPass)

        val borderEval = strongEval.copy(scoreOutOf10 = 7)
        assertTrue(borderEval.isStrongPass)

        val weakEval = strongEval.copy(scoreOutOf10 = 6)
        assertFalse(weakEval.isStrongPass)

        val report = MockInterviewReport(
            overallScore = 84,
            readinessLabelAr = "جاهز لمقابلات Mid-Level",
            summaryAr = "أداء قوي في إدارة الحالة والأداء.",
            strongAreasAr = listOf("BLoC", "Dart 3 sealed classes"),
            improvementAreasAr = listOf("Platform Channels"),
            actionPlanAr = listOf("مراجعة MethodChannel و Pigeon")
        )
        assertEquals(84, report.overallScore)
        assertEquals(2, report.strongAreasAr.size)
        assertEquals(1, report.improvementAreasAr.size)
        assertEquals(1, report.actionPlanAr.size)
    }
}
