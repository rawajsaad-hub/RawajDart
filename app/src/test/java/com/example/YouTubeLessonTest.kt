package com.example

import com.example.data.curriculum.CurriculumMerger
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.YouTubeLinkHelper
import com.example.data.model.CloudDeepDiveSection
import com.example.data.model.CloudLesson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YouTubeLessonTest {

    @Test
    fun normalizeAndValidate_acceptsOfficialYouTubeFormats() {
        val validInputs = listOf(
            "https://www.youtube.com/watch?v=Ej_Pcr4uC2Q",
            "https://youtube.com/watch?v=Ej_Pcr4uC2Q&t=45s",
            "https://m.youtube.com/watch?v=Ej_Pcr4uC2Q",
            "https://youtu.be/Ej_Pcr4uC2Q",
            "http://youtu.be/Ej_Pcr4uC2Q?si=abc123",
            "https://www.youtube.com/shorts/abc123XYZ",
            "https://www.youtube.com/playlist?list=PL123456"
        )
        validInputs.forEach { url ->
            assertTrue("Expected valid YouTube URL: $url", YouTubeLinkHelper.isValidYouTubeUrl(url))
        }

        assertEquals(
            "https://youtu.be/Ej_Pcr4uC2Q",
            YouTubeLinkHelper.normalizeYouTubeUrl("  youtu.be/Ej_Pcr4uC2Q  ")
        )
        assertEquals(
            "https://www.youtube.com/watch?v=Ej_Pcr4uC2Q",
            YouTubeLinkHelper.normalizeYouTubeUrl("www.youtube.com/watch?v=Ej_Pcr4uC2Q")
        )
        assertEquals("Ej_Pcr4uC2Q", YouTubeLinkHelper.extractVideoId("https://www.youtube.com/watch?v=Ej_Pcr4uC2Q"))
        assertEquals("Ej_Pcr4uC2Q", YouTubeLinkHelper.extractVideoId("https://youtu.be/Ej_Pcr4uC2Q?t=12"))
        assertEquals("abc123XYZ", YouTubeLinkHelper.extractVideoId("https://www.youtube.com/shorts/abc123XYZ"))
        assertEquals("youtu.be/Ej_Pcr4uC2Q", YouTubeLinkHelper.displayLabel("https://www.youtube.com/watch?v=Ej_Pcr4uC2Q"))
    }

    @Test
    fun validate_rejectsNonYouTubeAndUnsafeUrls() {
        val invalidInputs = listOf(
            "",
            "   ",
            "https://evil.example.com/watch?v=Ej_Pcr4uC2Q",
            "https://youtube.com.evil.com/watch?v=123",
            "https://youtube.com@evil.com/watch?v=123",
            "javascript:alert(1)",
            "file:///etc/passwd",
            "intent://youtube.com/watch?v=123",
            "https://youtube.com/",
            "https://youtu.be/abc def",
            "https://youtube.com:8080/watch?v=123",
            "https://youtu.be/" + "a".repeat(300)
        )
        invalidInputs.forEach { url ->
            assertFalse("Expected rejected URL: $url", YouTubeLinkHelper.isValidYouTubeUrl(url))
        }
    }

    @Test
    fun curriculumMerger_preservesValidYouTubeVideoUrlAndDropsInvalid() {
        val validVideoLesson = CloudLesson(
            id = "custom_yt_1",
            sourceType = "custom",
            levelId = "beginner",
            orderInLevel = 10L,
            title = "شرح Dart بالفيديو",
            subtitle = "درس مرئي تطبيقي على يوتيوب",
            durationMinutes = 20L,
            coreConcept = "شاهد الشرح بالفيديو على يوتيوب ثم طبّق الكود.",
            deepDiveSections = listOf(
                CloudDeepDiveSection(title = "ملخص الفيديو", explanation = "نقاط مهمة من الشرح.", tip = "طبّق كل مثال.")
            ),
            codeExample = "void main() { print('Video'); }",
            expectedOutput = "Video",
            quizQuestion = "اطبع كلمة Video داخل دالة main().",
            quizOptions = listOf("تطبيق عملي بالكود", "تقييم برمجي"),
            quizCorrectIndex = 0L,
            quizExplanationAr = "استخدم print('Video').",
            videoUrl = "youtu.be/Ej_Pcr4uC2Q",
            active = true
        )
        val invalidVideoLesson = validVideoLesson.copy(
            id = "custom_yt_bad",
            orderInLevel = 11L,
            videoUrl = "https://evil.example.com/phish"
        )

        val merged = CurriculumMerger.mergeLessons(
            builtinByLevel = DartCurriculum.lessonsByLevel,
            activeCloudLessons = listOf(validVideoLesson, invalidVideoLesson)
        )
        val beginnerLessons = merged[LevelId.BEGINNER].orEmpty()
        assertEquals(
            "https://youtu.be/Ej_Pcr4uC2Q",
            beginnerLessons.first { it.id == "custom_yt_1" }.videoUrl
        )
        assertNull(beginnerLessons.first { it.id == "custom_yt_bad" }.videoUrl)
    }
}
