package com.example

import com.example.data.curriculum.CurriculumMerger
import com.example.data.curriculum.DartAssessments
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.GamificationEngine
import com.example.data.curriculum.LeaderboardRankingEngine
import com.example.data.curriculum.LeaderboardSortMode
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.StreakCalculator
import com.example.data.model.CloudDailyChallenge
import com.example.data.model.LeaderboardEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GamificationEngineTest {

    @Test
    fun streakCalculator_handlesFirstDaySameDayConsecutiveAndBrokenStreaks() {
        // First ever activity
        val (s1, d1) = StreakCalculator.recordActivity(0, 0L, 20_000L)
        assertEquals(1, s1)
        assertEquals(20_000L, d1)

        // Same day repeat keeps streak at 1
        val (s2, d2) = StreakCalculator.recordActivity(s1, d1, 20_000L)
        assertEquals(1, s2)
        assertEquals(20_000L, d2)

        // Next day increments streak to 2
        val (s3, d3) = StreakCalculator.recordActivity(s2, d2, 20_001L)
        assertEquals(2, s3)
        assertEquals(20_001L, d3)

        // Effective streak stays active on same day and next day, breaks after gap > 1 day
        assertEquals(2, StreakCalculator.effectiveStreak(s3, d3, 20_001L))
        assertEquals(2, StreakCalculator.effectiveStreak(s3, d3, 20_002L))
        assertEquals(0, StreakCalculator.effectiveStreak(s3, d3, 20_003L))

        // Activity after gap resets to 1
        val (s4, d4) = StreakCalculator.recordActivity(s3, d3, 20_003L)
        assertEquals(1, s4)
        assertEquals(20_003L, d4)
    }

    @Test
    fun xpAndBadges_unlockAccuratelyBasedOnAchievements() {
        val allLessons = DartCurriculum.allLessons.map { it.id }.toSet()
        val allProjects = DartCurriculum.levelProjects.values.map { it.id }.toSet() + DartCurriculum.diplomaCapstone.id
        val quizzes = setOf(
            DartAssessments.levelQuizzes[LevelId.BEGINNER]!!.id,
            DartAssessments.levelQuizzes[LevelId.INTERMEDIATE]!!.id
        )
        val challenges = DartAssessments.dailyChallenges.take(3).map { it.id }.toSet()

        val summary = GamificationEngine.evaluateSummary(
            completedLessons = allLessons,
            completedProjects = allProjects,
            passedLevelQuizzes = quizzes,
            completedChallenges = challenges,
            storedStreakDays = 3,
            lastActivityEpochDay = 20_000L,
            todayEpochDay = 20_000L
        )

        assertTrue(summary.totalXp > 500)
        assertTrue(summary.isActiveToday)
        assertEquals(3, summary.effectiveStreakDays)

        val badgeMap = summary.badges.associateBy { it.id }
        assertTrue(badgeMap["badge_first_step"]!!.isUnlocked)
        assertTrue(badgeMap["badge_streak_3"]!!.isUnlocked)
        assertTrue(badgeMap["badge_beginner_master"]!!.isUnlocked)
        assertTrue(badgeMap["badge_intermediate_master"]!!.isUnlocked)
        assertFalse(badgeMap["badge_advanced_master"]!!.isUnlocked)
        assertTrue(badgeMap["badge_project_builder"]!!.isUnlocked)
        assertTrue(badgeMap["badge_daily_challenger"]!!.isUnlocked)
        assertTrue(badgeMap["badge_diploma_graduate"]!!.isUnlocked)
    }

    @Test
    fun dailyChallengeSelector_returnsDeterministicChallengeForDay() {
        val c1 = DartAssessments.challengeForDay(100L)
        val c2 = DartAssessments.challengeForDay(100L + DartAssessments.dailyChallenges.size)
        assertEquals(c1.id, c2.id)
    }

    @Test
    fun evaluateSummary_includesCustomDailyChallengeXp() {
        val customChallenge = CloudDailyChallenge(
            id = "dc_cloud_bonus",
            titleAr = "تحدي سحابي إضافي",
            levelId = "beginner",
            difficultyAr = "سهل",
            xpReward = 120L,
            promptAr = "اطبع رسالة ترحيب.",
            codeSnippet = "void main() {}",
            hintAr = "استخدم print",
            explanationAr = "دالة الطباعة",
            sourceType = "custom",
            active = true
        )
        val mergedChallenges = CurriculumMerger.mergeDailyChallenges(
            builtin = DartAssessments.dailyChallenges,
            activeCloud = listOf(customChallenge)
        )
        val summary = GamificationEngine.evaluateSummary(
            completedLessons = emptySet(),
            completedProjects = emptySet(),
            passedLevelQuizzes = emptySet(),
            completedChallenges = setOf("dc_cloud_bonus"),
            storedStreakDays = 1,
            lastActivityEpochDay = 20_000L,
            todayEpochDay = 20_000L,
            dailyChallenges = mergedChallenges
        )
        assertEquals(120, summary.totalXp)
    }

    @Test
    fun leaderboardRankingEngine_sortsByAllModesAndComputesNextRankGap() {
        val u1 = LeaderboardEntry(
            userId = "u1",
            displayName = "سارة",
            totalXp = 500L,
            streakDays = 3L,
            cheersCount = 2L,
            unlockedBadgesCount = 4L
        )
        val u2 = LeaderboardEntry(
            userId = "u2",
            displayName = "خالد",
            totalXp = 420L,
            streakDays = 9L,
            cheersCount = 8L,
            unlockedBadgesCount = 3L
        )
        val u3 = LeaderboardEntry(
            userId = "u3",
            displayName = "منى",
            totalXp = 300L,
            streakDays = 5L,
            cheersCount = 12L,
            unlockedBadgesCount = 6L
        )
        val entries = listOf(u3, u1, u2)

        val byXp = LeaderboardRankingEngine.sortAndRank(entries, LeaderboardSortMode.XP)
        assertEquals(listOf("u1", "u2", "u3"), byXp.map { it.entry.userId })
        assertEquals(listOf(1, 2, 3), byXp.map { it.rank })

        val byStreak = LeaderboardRankingEngine.sortAndRank(entries, LeaderboardSortMode.STREAK)
        assertEquals(listOf("u2", "u3", "u1"), byStreak.map { it.entry.userId })

        val byCheers = LeaderboardRankingEngine.sortAndRank(entries, LeaderboardSortMode.CHEERS)
        assertEquals(listOf("u3", "u2", "u1"), byCheers.map { it.entry.userId })

        val byBadges = LeaderboardRankingEngine.sortAndRank(entries, LeaderboardSortMode.BADGES)
        assertEquals(listOf("u3", "u1", "u2"), byBadges.map { it.entry.userId })

        val u2Pos = LeaderboardRankingEngine.evaluateMyPosition(byXp, "u2")
        assertNotNull(u2Pos)
        assertEquals(2, u2Pos!!.rank)
        assertEquals(81, u2Pos.xpToNextRank) // 500 - 420 + 1
        assertEquals("سارة", u2Pos.nextCompetitorName)

        val u1Pos = LeaderboardRankingEngine.evaluateMyPosition(byXp, "u1")
        assertNotNull(u1Pos)
        assertEquals(1, u1Pos!!.rank)
        assertEquals(0, u1Pos.xpToNextRank)
    }
}
