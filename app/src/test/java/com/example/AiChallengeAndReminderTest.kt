package com.example

import com.example.data.curriculum.AiChallengeTestCase
import com.example.data.curriculum.AiPersonalizedChallenge
import com.example.data.curriculum.DartPracticeEvaluator
import com.example.data.curriculum.DartSkillTopic
import com.example.data.curriculum.GamificationEngine
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.StudentWeaknessAnalyzer
import com.example.data.local.SavedStudentCode
import com.example.notifications.DailyReminderScheduler
import com.example.notifications.DailyReminderSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class AiChallengeAndReminderTest {

    @Test
    fun weaknessAnalyzer_prioritizesTopicWithFailedDrafts() {
        val failedDraft = SavedStudentCode(
            entryId = "lesson_b3",
            category = "lesson",
            targetId = "b3",
            titleAr = "الحلقات والشروط",
            code = "void main() { }",
            passed = false,
            lastOutput = "error",
            updatedAtMillis = 1000L
        )
        val profile = StudentWeaknessAnalyzer.analyze(
            completedLessons = setOf("b0", "b1", "b2", "b5"),
            completedProjects = emptySet(),
            passedLevelQuizzes = emptySet(),
            completedChallenges = emptySet(),
            savedCodes = mapOf(failedDraft.entryId to failedDraft)
        )

        assertEquals(LevelId.BEGINNER, profile.activeLevel)
        assertEquals(DartSkillTopic.CONTROL_COLLECTIONS, profile.primaryWeakTopic)
        assertTrue(profile.failedDraftTitles.contains("الحلقات والشروط"))
    }

    @Test
    fun aiChallengeLocalSuite_passesWhenAllRequiredTokensAndPrintsMatch() {
        val challenge = AiPersonalizedChallenge(
            id = "ai_ch_test_1",
            titleAr = "معالجة القيم الفارغة",
            levelId = LevelId.BEGINNER,
            difficultyAr = "سهل",
            weaknessTopicId = DartSkillTopic.NULL_SAFETY.id,
            weaknessTopicAr = DartSkillTopic.NULL_SAFETY.shortLabelAr,
            whyForYouAr = "لتقوية Null Safety",
            promptAr = "اكتب دالة تستخدم ?? وتطبع النتيجة.",
            starterCode = "void main() {}",
            hintAr = "استخدم ??",
            xpReward = 70,
            testCases = listOf(
                AiChallengeTestCase(
                    nameAr = "فحص عامل الدمج ??",
                    inputDescriptionAr = "String? name = null",
                    expectedOutput = "ضيف",
                    requiredTokens = listOf("??", "print(")
                ),
                AiChallengeTestCase(
                    nameAr = "فحص وجود main",
                    inputDescriptionAr = "تشغيل البرنامج",
                    expectedOutput = "OK",
                    requiredTokens = listOf("main(")
                )
            ),
            createdAtMillis = 10_000L
        )

        val validCode = """
            void main() {
              String? name;
              final display = name ?? 'ضيف';
              print(display);
              print('OK');
            }
        """.trimIndent()

        val syntax = DartPracticeEvaluator.evaluateAiChallengeSyntax(validCode)
        assertTrue(syntax.passed)

        val suite = DartPracticeEvaluator.evaluateAiChallengeLocalSuite(challenge, validCode)
        assertTrue(suite.allPassed)
        assertEquals(100, suite.scorePercent)
        assertEquals(2, suite.passedCount)

        val incompleteSuite = DartPracticeEvaluator.evaluateAiChallengeLocalSuite(
            challenge,
            "void main() { print('hello'); }"
        )
        assertFalse(incompleteSuite.allPassed)
        assertTrue(incompleteSuite.scorePercent < 100)
    }

    @Test
    fun gamificationEngine_awardsXpForSolvedAiChallenges() {
        val aiChallenge = AiPersonalizedChallenge(
            id = "ai_ch_xp_1",
            titleAr = "تحدي مخصص",
            levelId = LevelId.INTERMEDIATE,
            difficultyAr = "متوسط",
            weaknessTopicId = DartSkillTopic.OOP_ENCAPSULATION.id,
            weaknessTopicAr = DartSkillTopic.OOP_ENCAPSULATION.shortLabelAr,
            whyForYouAr = "تقوية OOP",
            promptAr = "أنشئ كلاس",
            starterCode = "void main() {}",
            hintAr = "استخدم class",
            xpReward = 85,
            testCases = emptyList(),
            createdAtMillis = 1000L,
            isSolved = true,
            lastScorePercent = 100
        )

        val baseSummary = GamificationEngine.evaluateSummary(
            completedLessons = emptySet(),
            completedProjects = emptySet(),
            passedLevelQuizzes = emptySet(),
            completedChallenges = emptySet(),
            storedStreakDays = 0,
            lastActivityEpochDay = 0L
        )
        val withAiSummary = GamificationEngine.evaluateSummary(
            completedLessons = emptySet(),
            completedProjects = emptySet(),
            passedLevelQuizzes = emptySet(),
            completedChallenges = setOf(aiChallenge.id),
            storedStreakDays = 1,
            lastActivityEpochDay = 100L,
            aiChallenges = listOf(aiChallenge)
        )

        assertEquals(baseSummary.totalXp + 85, withAiSummary.totalXp)
    }

    @Test
    fun dailyReminderScheduler_computesNextTriggerSameDayAndNextDay() {
        val tz = TimeZone.getTimeZone("UTC")
        val nowCal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.MAY, 10, 14, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val sameDayTrigger = DailyReminderScheduler.computeNextTriggerMillis(
            hour = 20,
            minute = 0,
            nowMillis = nowCal.timeInMillis,
            timeZone = tz
        )
        val sameDayCal = Calendar.getInstance(tz).apply { timeInMillis = sameDayTrigger }
        assertEquals(10, sameDayCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(20, sameDayCal.get(Calendar.HOUR_OF_DAY))

        val nextDayTrigger = DailyReminderScheduler.computeNextTriggerMillis(
            hour = 10,
            minute = 30,
            nowMillis = nowCal.timeInMillis,
            timeZone = tz
        )
        val nextDayCal = Calendar.getInstance(tz).apply { timeInMillis = nextDayTrigger }
        assertEquals(11, nextDayCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(10, nextDayCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, nextDayCal.get(Calendar.MINUTE))
    }

    @Test
    fun dailyReminderScheduler_buildsContextualCopyAndSuppressesRescueWhenActiveToday() {
        val activeStreakCopy = DailyReminderScheduler.buildNotificationContent(
            effectiveStreakDays = 5,
            isActiveToday = false,
            isTodayChallengeSolved = false,
            isRescueReminder = false
        )
        assertNotNull(activeStreakCopy)
        assertTrue(activeStreakCopy!!.titleAr.contains("5"))

        val rescueWhenActive = DailyReminderScheduler.buildNotificationContent(
            effectiveStreakDays = 5,
            isActiveToday = true,
            isTodayChallengeSolved = true,
            isRescueReminder = true
        )
        assertNull(rescueWhenActive)

        val rescueWhenInactive = DailyReminderScheduler.buildNotificationContent(
            effectiveStreakDays = 4,
            isActiveToday = false,
            isTodayChallengeSolved = false,
            isRescueReminder = true
        )
        assertNotNull(rescueWhenInactive)
        assertTrue(rescueWhenInactive!!.titleAr.contains("4"))

        assertEquals("8:00 مساءً", DailyReminderSettings(enabled = true, hour = 20, minute = 0).formattedTimeAr)
    }
}
