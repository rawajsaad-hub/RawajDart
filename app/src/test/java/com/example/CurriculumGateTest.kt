package com.example

import com.example.data.curriculum.CurriculumGate
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.LevelId
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumGateTest {

    @Test
    fun lessonLocking_preventsSkippingLessons() {
        val lessons = DartCurriculum.lessonsByLevel
        val projects = DartCurriculum.levelProjects
        val firstLesson = lessons[LevelId.BEGINNER]!![0]
        val secondLesson = lessons[LevelId.BEGINNER]!![1]

        assertTrue(CurriculumGate.isLessonUnlocked(firstLesson, emptySet(), emptySet(), lessons, projects))
        assertFalse(CurriculumGate.isLessonUnlocked(secondLesson, emptySet(), emptySet(), lessons, projects))
        assertTrue(CurriculumGate.isLessonUnlocked(secondLesson, setOf(firstLesson.id), emptySet(), lessons, projects))
    }

    @Test
    fun introLesson_containsAllRequiredFlutterSetupLinks() {
        val intro = DartCurriculum.findLesson("b0")
        assertTrue(intro != null)
        val urls = intro!!.resourceLinks.map { it.url }
        assertTrue("https://code.visualstudio.com/download" in urls)
        assertTrue("https://developer.android.com/studio" in urls)
        assertTrue("https://flutter.dev" in urls)
        assertTrue("https://docs.flutter.dev/get-started/install" in urls)
        assertTrue("https://dart.dev/get-dart" in urls)
        assertTrue("https://www.oracle.com/java/technologies/downloads" in urls)
        assertTrue("https://git-scm.com/" in urls)
    }

    @Test
    fun levelLocking_requiresAllLessonsAndLevelProjectBeforeNextLevel() {
        val lessons = DartCurriculum.lessonsByLevel
        val projects = DartCurriculum.levelProjects
        val allBeginnerLessons = lessons[LevelId.BEGINNER]!!.map { it.id }.toSet()

        // Lessons complete but project incomplete -> Intermediate still locked
        assertFalse(
            CurriculumGate.isLevelUnlocked(LevelId.INTERMEDIATE, allBeginnerLessons, emptySet(), lessons, projects)
        )
        assertTrue(
            CurriculumGate.isLevelProjectUnlocked(LevelId.BEGINNER, allBeginnerLessons, emptySet(), lessons, projects)
        )

        // Lessons + project complete -> Intermediate unlocks
        assertTrue(
            CurriculumGate.isLevelUnlocked(
                LevelId.INTERMEDIATE,
                allBeginnerLessons,
                setOf("proj_beginner"),
                lessons,
                projects
            )
        )
    }

    @Test
    fun diplomaCompletion_requiresAllLevelsProjectsAndCapstone() {
        val lessons = DartCurriculum.lessonsByLevel
        val projects = DartCurriculum.levelProjects
        val allLessons = DartCurriculum.allLessons.map { it.id }.toSet()
        val levelProjectsOnly = projects.values.map { it.id }.toSet()
        val capstoneId = DartCurriculum.diplomaCapstone.id

        assertFalse(
            CurriculumGate.isDiplomaCompleted(allLessons, levelProjectsOnly, lessons, projects, capstoneId)
        )
        assertTrue(
            CurriculumGate.isDiplomaCompleted(
                allLessons,
                levelProjectsOnly + capstoneId,
                lessons,
                projects,
                capstoneId
            )
        )
    }
}
