package com.example

import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.FlutterCurriculum
import com.example.data.curriculum.StudyPace
import com.example.data.curriculum.StudyPlannerEngine
import com.example.data.curriculum.StudyPlannerState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyPlannerTest {

    @Test
    fun plannerAdaptsForecastAndSevenDayScheduleByPace() {
        val today = 20_500L
        val lightPlan = StudyPlannerEngine.buildPlan(
            plannerState = StudyPlannerState(pace = StudyPace.LIGHT, todayEpochDay = today, todayFocusMinutes = 10),
            completedLessons = emptySet(),
            todayEpochDay = today
        )
        val intensivePlan = StudyPlannerEngine.buildPlan(
            plannerState = StudyPlannerState(pace = StudyPace.INTENSIVE, todayEpochDay = today, todayFocusMinutes = 90),
            completedLessons = emptySet(),
            todayEpochDay = today
        )

        val totalLessons = DartCurriculum.allLessons.size + FlutterCurriculum.allLessons.size
        assertEquals(totalLessons, lightPlan.remainingLessonsCount)
        assertEquals(totalLessons, intensivePlan.remainingLessonsCount)
        assertTrue(lightPlan.estimatedDaysToGraduate > intensivePlan.estimatedDaysToGraduate)
        assertEquals(7, lightPlan.upcomingWeek.size)
        assertTrue(lightPlan.upcomingWeek.all { it.plannedLessons.isNotEmpty() })
        assertNotNull(lightPlan.nextLessonToFocus)

        // Daily goal progress
        assertEquals(10, lightPlan.todayFocusMinutes)
        assertFalse(lightPlan.isTodayGoalMet)
        assertEquals(10f / 25f, lightPlan.todayGoalProgressRatio, 0.01f)

        assertEquals(90, intensivePlan.todayFocusMinutes)
        assertTrue(intensivePlan.isTodayGoalMet)
        assertEquals(1f, intensivePlan.todayGoalProgressRatio, 0.01f)
    }

    @Test
    fun plannerResetsDailyMinutesOnNewDayAndHandlesCompletedCurriculum() {
        val yesterday = 20_500L
        val today = 20_501L
        val stateFromYesterday = StudyPlannerState(
            pace = StudyPace.BALANCED,
            todayEpochDay = yesterday,
            todayFocusMinutes = 45,
            totalFocusMinutes = 180,
            completedFocusSessions = 7
        )
        assertEquals(0, stateFromYesterday.effectiveTodayMinutes(today))

        val allIds = (DartCurriculum.allLessons + FlutterCurriculum.allLessons).map { it.id }.toSet()
        val donePlan = StudyPlannerEngine.buildPlan(
            plannerState = stateFromYesterday,
            completedLessons = allIds,
            todayEpochDay = today
        )
        assertEquals(0, donePlan.remainingLessonsCount)
        assertEquals(0, donePlan.estimatedDaysToGraduate)
        assertTrue(donePlan.upcomingWeek.isEmpty())
        assertNull(donePlan.nextLessonToFocus)
    }
}
