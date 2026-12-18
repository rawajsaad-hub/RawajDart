package com.example

import com.example.data.curriculum.CurriculumGate
import com.example.data.curriculum.DartPracticeEvaluator
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.MultiTrackCurriculum
import com.example.data.curriculum.ProgrammingSymbolsCatalog
import com.example.ui.components.AppImagePaths
import com.example.ui.components.assetImagePath
import com.example.ui.student.HomeGridSlot
import com.example.ui.student.PrimaryHomeDiplomaTracks
import com.example.ui.student.WebProgrammingTracks
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MultiTrackCurriculumTest {

    @Test
    fun allEightDiplomasHaveCompleteLessonsProjectsCapstonesAndQuizzes() {
        assertEquals(8, DiplomaTrack.entries.size)
        for (track in DiplomaTrack.entries) {
            val lessonsByLevel = MultiTrackCurriculum.lessonsByLevel(track)
            val allLessons = MultiTrackCurriculum.allLessons(track)
            val projects = MultiTrackCurriculum.levelProjects(track)
            val capstone = MultiTrackCurriculum.diplomaCapstone(track)
            val quizzes = MultiTrackCurriculum.levelQuizzes(track)

            assertTrue("Track ${track.id} must have lessons", allLessons.isNotEmpty())
            assertTrue("All lessons in ${track.id} must match track", allLessons.all { it.track == track })

            for (level in LevelId.entries) {
                assertTrue(
                    "Track ${track.id} level ${level.id} must have at least 1 lesson",
                    lessonsByLevel[level].orEmpty().isNotEmpty()
                )
                assertNotNull("Track ${track.id} level ${level.id} must have project", projects[level])
                assertNotNull("Track ${track.id} level ${level.id} must have quiz", quizzes[level])
            }
            assertEquals(track, capstone.track)
        }
    }

    @Test
    fun findHelpersLocateWebAndKotlinContentById() {
        assertEquals(DiplomaTrack.HTML, MultiTrackCurriculum.findLesson("html_b1")?.track)
        assertEquals(DiplomaTrack.CSS, MultiTrackCurriculum.findLesson("css_i1")?.track)
        assertEquals(DiplomaTrack.BOOTSTRAP, MultiTrackCurriculum.findLesson("bs_b1")?.track)
        assertEquals(DiplomaTrack.JAVASCRIPT, MultiTrackCurriculum.findLesson("js_a1")?.track)
        assertEquals(DiplomaTrack.KOTLIN, MultiTrackCurriculum.findLesson("kt_b1")?.track)
        assertEquals(DiplomaTrack.PYTHON, MultiTrackCurriculum.findLesson("py_b1")?.track)

        assertEquals(DiplomaTrack.HTML, MultiTrackCurriculum.findProject("html_proj_capstone")?.track)
        assertEquals(DiplomaTrack.BOOTSTRAP, MultiTrackCurriculum.findProject("bs_proj_capstone")?.track)
        assertEquals(DiplomaTrack.KOTLIN, MultiTrackCurriculum.findProject("kt_proj_beginner")?.track)
        assertEquals(DiplomaTrack.PYTHON, MultiTrackCurriculum.findProject("py_proj_capstone")?.track)

        assertEquals(DiplomaTrack.CSS, MultiTrackCurriculum.findQuizByQuestionId("cq_b1")?.track)
        assertEquals(DiplomaTrack.BOOTSTRAP, MultiTrackCurriculum.findQuizByQuestionId("bq_i1")?.track)
        assertEquals(DiplomaTrack.JAVASCRIPT, MultiTrackCurriculum.findQuizByQuestionId("jq_a1")?.track)
        assertEquals(DiplomaTrack.PYTHON, MultiTrackCurriculum.findQuizByQuestionId("pq_a1")?.track)
    }

    @Test
    fun evaluatorAcceptsValidWebAndKotlinCodeAndRejectsTooShortInput() {
        val htmlLesson = MultiTrackCurriculum.findLesson("html_b1")!!
        val htmlPass = DartPracticeEvaluator.evaluateCode(
            htmlLesson,
            "<!DOCTYPE html><html lang=\"ar\" dir=\"rtl\"><body><h1>أهلاً</h1><p>نص</p></body></html>"
        )
        assertTrue(htmlPass.passed)

        val htmlFail = DartPracticeEvaluator.evaluateCode(htmlLesson, "hello")
        assertFalse(htmlFail.passed)

        val cssLesson = MultiTrackCurriculum.findLesson("css_b1")!!
        val cssPass = DartPracticeEvaluator.evaluateCode(
            cssLesson,
            ".card { padding: 16px; border-radius: 16px; color: #551465; }"
        )
        assertTrue(cssPass.passed)

        val jsLesson = MultiTrackCurriculum.findLesson("js_b1")!!
        val jsPass = DartPracticeEvaluator.evaluateCode(
            jsLesson,
            "const name = 'Rawaj'; const greet = () => console.log(name); greet();"
        )
        assertTrue(jsPass.passed)

        val ktLesson = MultiTrackCurriculum.findLesson("kt_b1")!!
        val ktPass = DartPracticeEvaluator.evaluateCode(
            ktLesson,
            "fun main() { val name: String? = null; println(name ?: \"Rawaj\") }"
        )
        assertTrue(ktPass.passed)
    }

    @Test
    fun dedicatedImagesFolderContainsAllRegisteredLogoAndTrackAssets() {
        val assetsRoot = listOf(
            File("src/main/assets"),
            File("app/src/main/assets")
        ).firstOrNull { it.isDirectory }
        assertNotNull("Expected src/main/assets directory to exist", assetsRoot)

        for (relativePath in AppImagePaths.allRequiredAssets) {
            val file = File(assetsRoot!!, relativePath)
            assertTrue("Missing asset file: ${file.path}", file.isFile)
            assertTrue("Asset file is empty: ${file.path}", file.length() > 0L)
        }

        for (track in DiplomaTrack.entries) {
            val trackPath = track.assetImagePath()
            assertTrue(
                "Track ${track.id} image path $trackPath must be registered",
                AppImagePaths.allRequiredAssets.contains(trackPath)
            )
            val file = File(assetsRoot!!, trackPath)
            assertTrue("Missing track image file: ${file.path}", file.isFile)
        }
    }

    @Test
    fun adminBypassUnlocksEntireTrackAndClosingRestoresRestrictions() {
        val lessonsByLevel = MultiTrackCurriculum.lessonsByLevel(DiplomaTrack.DART)
        val levelProjects = MultiTrackCurriculum.levelProjects(DiplomaTrack.DART)
        val advLesson = lessonsByLevel[LevelId.ADVANCED]!!.last()

        // Default restricted mode: advanced level, last advanced lesson, project, and capstone are locked
        assertFalse(
            CurriculumGate.isLevelUnlocked(LevelId.ADVANCED, emptySet(), emptySet(), lessonsByLevel, levelProjects)
        )
        assertFalse(
            CurriculumGate.isLessonUnlocked(advLesson, emptySet(), emptySet(), lessonsByLevel, levelProjects)
        )
        assertFalse(
            CurriculumGate.isLevelProjectUnlocked(LevelId.ADVANCED, emptySet(), emptySet(), lessonsByLevel, levelProjects)
        )
        assertFalse(
            CurriculumGate.isCapstoneUnlocked(emptySet(), emptySet(), lessonsByLevel, levelProjects)
        )

        // Admin unrestricted mode: everything opens immediately without restrictions
        assertTrue(
            CurriculumGate.isLevelUnlocked(
                LevelId.ADVANCED, emptySet(), emptySet(), lessonsByLevel, levelProjects, adminBypass = true
            )
        )
        assertTrue(
            CurriculumGate.isLessonUnlocked(
                advLesson, emptySet(), emptySet(), lessonsByLevel, levelProjects, adminBypass = true
            )
        )
        assertTrue(
            CurriculumGate.isLevelProjectUnlocked(
                LevelId.ADVANCED, emptySet(), emptySet(), lessonsByLevel, levelProjects, adminBypass = true
            )
        )
        assertTrue(
            CurriculumGate.isCapstoneUnlocked(
                emptySet(), emptySet(), lessonsByLevel, levelProjects, adminBypass = true
            )
        )
    }

    @Test
    fun htmlDiplomaIsExpandedWithSixDeepLessonsPerLevelAndRichQuizzes() {
        val htmlByLevel = MultiTrackCurriculum.lessonsByLevel(DiplomaTrack.HTML)
        val allHtml = MultiTrackCurriculum.allLessons(DiplomaTrack.HTML)
        val htmlQuizzes = MultiTrackCurriculum.levelQuizzes(DiplomaTrack.HTML)

        assertEquals(18, allHtml.size)
        assertEquals(18, allHtml.map { it.id }.toSet().size)

        for (level in LevelId.entries) {
            val levelLessons = htmlByLevel[level].orEmpty()
            assertEquals("HTML ${level.id} must have 6 lessons", 6, levelLessons.size)
            assertEquals(listOf(1, 2, 3, 4, 5, 6), levelLessons.map { it.orderInLevel })
            assertTrue(
                "Every HTML lesson in ${level.id} must have at least 3 deep-dive sections",
                levelLessons.all { it.deepDiveSections.size >= 3 && it.codeExample.length >= 40 }
            )
            val quiz = htmlQuizzes[level]
            assertNotNull(quiz)
            assertEquals("HTML ${level.id} quiz must have 4 questions", 4, quiz!!.questions.size)
        }
    }

    @Test
    fun cssDiplomaIsExpandedWithSixDeepLessonsPerLevelAndRichQuizzes() {
        val cssByLevel = MultiTrackCurriculum.lessonsByLevel(DiplomaTrack.CSS)
        val allCss = MultiTrackCurriculum.allLessons(DiplomaTrack.CSS)
        val cssQuizzes = MultiTrackCurriculum.levelQuizzes(DiplomaTrack.CSS)

        assertEquals(18, allCss.size)
        assertEquals(18, allCss.map { it.id }.toSet().size)

        for (level in LevelId.entries) {
            val levelLessons = cssByLevel[level].orEmpty()
            assertEquals("CSS ${level.id} must have 6 lessons", 6, levelLessons.size)
            assertEquals(listOf(1, 2, 3, 4, 5, 6), levelLessons.map { it.orderInLevel })
            assertTrue(
                "Every CSS lesson in ${level.id} must have at least 3 deep-dive sections",
                levelLessons.all { it.deepDiveSections.size >= 3 && it.codeExample.length >= 40 }
            )
            val quiz = cssQuizzes[level]
            assertNotNull(quiz)
            assertEquals("CSS ${level.id} quiz must have 4 questions", 4, quiz!!.questions.size)
        }
    }

    @Test
    fun javascriptDiplomaIsExpandedWithEightDeepLessonsPerLevelAndRichQuizzes() {
        val jsByLevel = MultiTrackCurriculum.lessonsByLevel(DiplomaTrack.JAVASCRIPT)
        val allJs = MultiTrackCurriculum.allLessons(DiplomaTrack.JAVASCRIPT)
        val jsQuizzes = MultiTrackCurriculum.levelQuizzes(DiplomaTrack.JAVASCRIPT)

        assertEquals(24, allJs.size)
        assertEquals(24, allJs.map { it.id }.toSet().size)

        for (level in LevelId.entries) {
            val levelLessons = jsByLevel[level].orEmpty()
            assertEquals("JS ${level.id} must have 8 lessons", 8, levelLessons.size)
            assertEquals(listOf(1, 2, 3, 4, 5, 6, 7, 8), levelLessons.map { it.orderInLevel })
            assertTrue(
                "Every JS lesson in ${level.id} must have at least 4 deep-dive sections and rich code example",
                levelLessons.all { it.deepDiveSections.size >= 4 && it.codeExample.length >= 60 }
            )
            val quiz = jsQuizzes[level]
            assertNotNull(quiz)
            assertEquals("JS ${level.id} quiz must have 6 questions", 6, quiz!!.questions.size)
        }

        val generatorLesson = MultiTrackCurriculum.findLesson("js_a3")!!
        assertTrue(
            DartPracticeEvaluator.evaluateCode(
                generatorLesson,
                "function* ids() { yield 'JS-1'; } const g = ids(); console.log(g.next().value);"
            ).passed
        )
        val classLesson = MultiTrackCurriculum.findLesson("js_i5")!!
        assertTrue(
            DartPracticeEvaluator.evaluateCode(
                classLesson,
                "class User { #id = 1; get id() { return this.#id; } }"
            ).passed
        )
    }

    @Test
    fun kotlinDiplomaIsExpandedWithEightDeepLessonsPerLevelAndRichQuizzes() {
        val ktByLevel = MultiTrackCurriculum.lessonsByLevel(DiplomaTrack.KOTLIN)
        val allKt = MultiTrackCurriculum.allLessons(DiplomaTrack.KOTLIN)
        val ktQuizzes = MultiTrackCurriculum.levelQuizzes(DiplomaTrack.KOTLIN)

        assertEquals(24, allKt.size)
        assertEquals(24, allKt.map { it.id }.toSet().size)

        for (level in LevelId.entries) {
            val levelLessons = ktByLevel[level].orEmpty()
            assertEquals("Kotlin ${level.id} must have 8 lessons", 8, levelLessons.size)
            assertEquals(listOf(1, 2, 3, 4, 5, 6, 7, 8), levelLessons.map { it.orderInLevel })
            assertTrue(
                "Every Kotlin lesson in ${level.id} must have at least 4 deep-dive sections and rich code example",
                levelLessons.all { it.deepDiveSections.size >= 4 && it.codeExample.length >= 60 }
            )
            val quiz = ktQuizzes[level]
            assertNotNull(quiz)
            assertEquals("Kotlin ${level.id} quiz must have 6 questions", 6, quiz!!.questions.size)
        }

        val flowLesson = MultiTrackCurriculum.findLesson("kt_a3")!!
        assertTrue(
            DartPracticeEvaluator.evaluateCode(
                flowLesson,
                "fun stream() = flow { emit(\"Kotlin\") }.flowOn(Dispatchers.IO)"
            ).passed
        )
        val enumLesson = MultiTrackCurriculum.findLesson("kt_i3")!!
        assertTrue(
            DartPracticeEvaluator.evaluateCode(
                enumLesson,
                "enum class Track(val id: String) { KT(\"kotlin\") }"
            ).passed
        )
    }

    @Test
    fun webProgrammingCabinContainsHtmlCssBootstrapJsAndPrimaryHomeExcludesThem() {
        assertEquals(
            listOf(DiplomaTrack.HTML, DiplomaTrack.CSS, DiplomaTrack.BOOTSTRAP, DiplomaTrack.JAVASCRIPT),
            WebProgrammingTracks
        )
        assertEquals(
            listOf(DiplomaTrack.DART, DiplomaTrack.FLUTTER, DiplomaTrack.KOTLIN, DiplomaTrack.PYTHON),
            PrimaryHomeDiplomaTracks
        )
        assertEquals(
            "Python cabin must be strictly at position #5 (index 4) on the Home screen",
            HomeGridSlot.PYTHON,
            HomeGridSlot.entries[4]
        )
        assertTrue(
            "Web cabin tracks and primary home tracks must not overlap",
            WebProgrammingTracks.intersect(PrimaryHomeDiplomaTracks.toSet()).isEmpty()
        )
        assertEquals(
            DiplomaTrack.entries.toSet(),
            (WebProgrammingTracks + PrimaryHomeDiplomaTracks).toSet()
        )
        val totalWebLessons = WebProgrammingTracks.sumOf { MultiTrackCurriculum.allLessons(it).size }
        assertEquals(84, totalWebLessons)
    }

    @Test
    fun bootstrapDiplomaIsExpandedWithEightDeepLessonsPerLevelAndRichQuizzes() {
        val bsByLevel = MultiTrackCurriculum.lessonsByLevel(DiplomaTrack.BOOTSTRAP)
        val allBs = MultiTrackCurriculum.allLessons(DiplomaTrack.BOOTSTRAP)
        val bsQuizzes = MultiTrackCurriculum.levelQuizzes(DiplomaTrack.BOOTSTRAP)

        assertEquals(24, allBs.size)
        assertEquals(24, allBs.map { it.id }.toSet().size)

        for (level in LevelId.entries) {
            val levelLessons = bsByLevel[level].orEmpty()
            assertEquals("Bootstrap ${level.id} must have 8 lessons", 8, levelLessons.size)
            assertEquals(listOf(1, 2, 3, 4, 5, 6, 7, 8), levelLessons.map { it.orderInLevel })
            assertTrue(
                "Every Bootstrap lesson in ${level.id} must have at least 4 deep-dive sections and rich code example",
                levelLessons.all { it.deepDiveSections.size >= 4 && it.codeExample.length >= 60 }
            )
            val quiz = bsQuizzes[level]
            assertNotNull(quiz)
            assertEquals("Bootstrap ${level.id} quiz must have 6 questions", 6, quiz!!.questions.size)
        }

        val gridLesson = MultiTrackCurriculum.findLesson("bs_b3")!!
        assertTrue(
            DartPracticeEvaluator.evaluateCode(
                gridLesson,
                "<div class=\"container\"><div class=\"row g-4\"><div class=\"col-md-6\">بطاقة</div></div></div>"
            ).passed
        )
        val themeLesson = MultiTrackCurriculum.findLesson("bs_a1")!!
        assertTrue(
            DartPracticeEvaluator.evaluateCode(
                themeLesson,
                ":root { --bs-primary: #551465; --bs-primary-rgb: 85, 20, 101; }"
            ).passed
        )
        val jsApiLesson = MultiTrackCurriculum.findLesson("bs_a3")!!
        assertTrue(
            DartPracticeEvaluator.evaluateCode(
                jsApiLesson,
                "const m = bootstrap.Modal.getOrCreateInstance(document.getElementById('x')); m.show();"
            ).passed
        )
    }

    @Test
    fun pythonDiplomaIsExpandedWithTenDeepLessonsPerLevelAndRichQuizzes() {
        val pyByLevel = MultiTrackCurriculum.lessonsByLevel(DiplomaTrack.PYTHON)
        val allPy = MultiTrackCurriculum.allLessons(DiplomaTrack.PYTHON)
        val pyQuizzes = MultiTrackCurriculum.levelQuizzes(DiplomaTrack.PYTHON)

        assertEquals(30, allPy.size)
        assertEquals(30, allPy.map { it.id }.toSet().size)

        for (level in LevelId.entries) {
            val levelLessons = pyByLevel[level].orEmpty()
            assertEquals("Python ${level.id} must have 10 lessons", 10, levelLessons.size)
            assertEquals((1..10).toList(), levelLessons.map { it.orderInLevel })
            assertTrue(
                "Every Python lesson in ${level.id} must have at least 5 deep-dive sections and rich code example",
                levelLessons.all { it.deepDiveSections.size >= 5 && it.codeExample.length >= 60 }
            )
            val quiz = pyQuizzes[level]
            assertNotNull(quiz)
            assertEquals("Python ${level.id} quiz must have 6 questions", 6, quiz!!.questions.size)
        }

        val pyIntro = MultiTrackCurriculum.findLesson("py_b1")!!
        assertTrue(
            DartPracticeEvaluator.evaluateCode(
                pyIntro,
                "name: str = \"رواج\"\nprint(f\"مرحباً {name}\")"
            ).passed
        )
        assertFalse(DartPracticeEvaluator.evaluateCode(pyIntro, "hi").passed)

        val pyAsync = MultiTrackCurriculum.findLesson("py_a3")!!
        assertTrue(
            DartPracticeEvaluator.evaluateCode(
                pyAsync,
                "import asyncio\nasync def fetch():\n    await asyncio.sleep(0.1)\n    return 1\nasync def main():\n    return await asyncio.gather(fetch())"
            ).passed
        )

        val pyDataclass = MultiTrackCurriculum.findLesson("py_i2")!!
        assertTrue(
            DartPracticeEvaluator.evaluateCode(
                pyDataclass,
                "from dataclasses import dataclass\n@dataclass(frozen=True, slots=True)\nclass Student:\n    name: str\n    score: int"
            ).passed
        )
    }

    @Test
    fun programmingSymbolsCabinCoversEveryDiplomaWithFunctionsAndSearch() {
        val sections = ProgrammingSymbolsCatalog.sections
        assertEquals(DiplomaTrack.entries.toSet(), sections.map { it.track }.toSet())
        assertEquals(DiplomaTrack.entries.size, sections.size)

        val allSymbols = ProgrammingSymbolsCatalog.allSymbols
        assertTrue("Expected at least 110 total programming symbols", allSymbols.size >= 110)
        assertEquals("Symbol IDs must be unique", allSymbols.size, allSymbols.map { it.id }.toSet().size)

        for (section in sections) {
            assertTrue(
                "Diploma ${section.track.id} must have at least 14 symbols",
                section.symbols.size >= 14
            )
            assertTrue(section.sectionTitleAr.isNotBlank() && section.subtitleAr.isNotBlank())
            for (entry in section.symbols) {
                assertEquals(section.track, entry.track)
                assertTrue(entry.symbol.isNotBlank())
                assertTrue(entry.nameAr.isNotBlank())
                assertTrue(entry.categoryAr.isNotBlank())
                assertTrue(entry.functionAr.length >= 20)
                assertTrue(entry.usageExample.isNotBlank())
            }
        }

        val walrusResults = ProgrammingSymbolsCatalog.filterSections(selectedTrack = null, query = ":=")
        assertEquals(listOf(DiplomaTrack.PYTHON), walrusResults.map { it.track })

        val bsResults = ProgrammingSymbolsCatalog.filterSections(selectedTrack = DiplomaTrack.BOOTSTRAP, query = "data-bs")
        assertEquals(1, bsResults.size)
        assertTrue(bsResults.first().symbols.size >= 3)

        assertTrue(HomeGridSlot.SYMBOLS_CABIN in HomeGridSlot.entries)
        assertEquals(HomeGridSlot.PYTHON, HomeGridSlot.entries[4])
    }
}
