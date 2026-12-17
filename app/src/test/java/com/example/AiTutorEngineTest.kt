package com.example

import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.LevelId
import com.example.data.tutor.AiTutorEngine
import com.example.data.tutor.TutorContentBlock
import com.example.data.tutor.TutorLessonContext
import com.example.data.tutor.TutorMode
import com.example.data.tutor.TutorStudentSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiTutorEngineTest {

    @Test
    fun parseMessageBlocks_splitsArabicProseAndDartCodeBlocksCleanly() {
        val response = """
            مرحباً! إليك مثال واضح على Null Safety في Dart:

            ```dart
            void main() {
              String? name;
              print(name ?? 'زائر');
            }
            ```

            لاحظ كيف استخدمنا المعامل ?? لتوفير قيمة افتراضية آمنة.
        """.trimIndent()

        val blocks = AiTutorEngine.parseMessageBlocks(response)

        assertEquals(3, blocks.size)
        assertTrue(blocks[0] is TutorContentBlock.TextBlock)
        assertTrue(blocks[1] is TutorContentBlock.CodeBlock)
        assertTrue(blocks[2] is TutorContentBlock.TextBlock)

        val codeBlock = blocks[1] as TutorContentBlock.CodeBlock
        assertEquals("dart", codeBlock.language)
        assertTrue(codeBlock.code.contains("name ?? 'زائر'"))
    }

    @Test
    fun parseMessageBlocks_handlesUnclosedStreamingCodeFence() {
        val partialStream = "إليك الحل:\n```dart\nvoid main() {\n  print('Streaming');"

        val blocks = AiTutorEngine.parseMessageBlocks(partialStream)

        assertEquals(2, blocks.size)
        val codeBlock = blocks[1] as TutorContentBlock.CodeBlock
        assertEquals("dart", codeBlock.language)
        assertTrue(codeBlock.code.contains("print('Streaming');"))
    }

    @Test
    fun buildSystemInstruction_includesStudentSnapshotAndActiveLessonContext() {
        val snapshot = TutorStudentSnapshot(
            displayName = "سعد رواج",
            specialization = "Flutter",
            completedLessonsCount = 6,
            totalLessonsCount = 24,
            activeLevel = LevelId.INTERMEDIATE,
            focusTopicAr = "Null Safety"
        )
        val lesson = TutorLessonContext(
            lessonId = "dart_l2_null",
            titleAr = "الأمان ضد القيم الفارغة Null Safety",
            track = DiplomaTrack.DART,
            levelTitleAr = "المستوى المتوسط",
            summaryAr = "التعامل الآمن مع المتغيرات القابلة للفراغ.",
            codeExample = "String? title;"
        )

        val prompt = AiTutorEngine.buildSystemInstruction(snapshot, lesson)

        assertTrue(prompt.contains("سعد رواج"))
        assertTrue(prompt.contains("Flutter"))
        assertTrue(prompt.contains("Null Safety"))
        assertTrue(prompt.contains("الأمان ضد القيم الفارغة"))
        assertTrue(prompt.contains("String? title;"))
    }

    @Test
    fun quickPromptsFor_prioritizesLessonPromptsWhenLessonContextExists() {
        val lesson = TutorLessonContext(
            lessonId = "fl_l1_widgets",
            titleAr = "شجرة Widgets",
            track = DiplomaTrack.FLUTTER,
            levelTitleAr = "المستوى التأسيسي",
            summaryAr = "بناء الواجهات في Flutter.",
            codeExample = "Text('Hi')"
        )

        val prompts = AiTutorEngine.quickPromptsFor(
            mode = TutorMode.CONCEPT,
            lessonContext = lesson,
            snapshot = TutorStudentSnapshot()
        )

        assertEquals(4, prompts.size)
        assertTrue(prompts.all { it.promptAr.contains("شجرة Widgets") })
    }

    @Test
    fun composeTurnPrompt_fallsBackToImageAnalysisWhenTextIsBlankAndImageAttached() {
        val composed = AiTutorEngine.composeTurnPrompt(
            userText = "   ",
            mode = TutorMode.DEBUG_CODE,
            hasAttachedImage = true
        )

        assertTrue(composed.contains("حلل كودي"))
        assertTrue(composed.contains("الصورة المرفقة"))
    }

    @Test
    fun trimHistoryWindow_keepsMostRecentItemsOnly() {
        val list = (1..20).toList()
        val trimmed = AiTutorEngine.trimHistoryWindow(list, maxItems = 6)

        assertEquals(listOf(15, 16, 17, 18, 19, 20), trimmed)
    }
}
