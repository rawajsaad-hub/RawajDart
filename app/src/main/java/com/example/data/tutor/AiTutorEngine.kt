package com.example.data.tutor

import com.example.data.curriculum.DartLesson
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.LevelId

enum class TutorMode(
    val labelAr: String,
    val subtitleAr: String,
    val directiveAr: String
) {
    CONCEPT(
        labelAr = "شرح مفهوم",
        subtitleAr = "شرح مبسط مع مثال Dart/Flutter عملي",
        directiveAr = "اشرح المفهوم بلغة عربية واضحة ومنظمة مع تشبيه واقعي ومثال كود Dart أو Flutter قصير ومباشر."
    ),
    DEBUG_CODE(
        labelAr = "حلل كودي",
        subtitleAr = "اكتشف الأخطاء وأصلح Null Safety والـ Widgets",
        directiveAr = "شخّص الخطأ البرمجي بدقة (سواء في Dart أو Null Safety أو async/await أو Flutter Widget Tree)، ثم اعرض النسخة المصححة مع شرح سبب المشكلة."
    ),
    QUIZ_ME(
        labelAr = "اختبرني سريعاً",
        subtitleAr = "سؤال تفاعلي قصير ثم تقييم فوري لإجابتك",
        directiveAr = "اطرح على الطالب سؤالاً برمجياً قصيراً ومحدداً (أو قيّم إجابته إن أجاب على سؤالك السابق) بدرجة من 10 مع تصحيح لطيف وتشجيع عملي."
    ),
    PROJECT_GUIDE(
        labelAr = "بناء مشروع",
        subtitleAr = "خطوات هندسة التطبيق وتنظيم الملفات والحالة",
        directiveAr = "قدّم خطة عملية خطوة بخطوة لبناء الميزة في Flutter/Dart مع أفضل ممارسات تنظيم الكود وإدارة الحالة."
    )
}

data class TutorLessonContext(
    val lessonId: String,
    val titleAr: String,
    val track: DiplomaTrack,
    val levelTitleAr: String,
    val summaryAr: String,
    val codeExample: String
) {
    companion object {
        fun fromLesson(lesson: DartLesson): TutorLessonContext = TutorLessonContext(
            lessonId = lesson.id,
            titleAr = lesson.title,
            track = lesson.track,
            levelTitleAr = lesson.levelId.titleAr,
            summaryAr = lesson.coreConcept,
            codeExample = lesson.codeExample
        )
    }
}

data class TutorStudentSnapshot(
    val displayName: String = "",
    val specialization: String = "",
    val completedLessonsCount: Int = 0,
    val totalLessonsCount: Int = 0,
    val activeLevel: LevelId = LevelId.BEGINNER,
    val focusTopicAr: String = ""
)

data class TutorQuickPrompt(
    val id: String,
    val labelAr: String,
    val promptAr: String,
    val mode: TutorMode
)

sealed interface TutorContentBlock {
    data class TextBlock(val text: String) : TutorContentBlock
    data class CodeBlock(val language: String, val code: String) : TutorContentBlock
}

object AiTutorEngine {
    const val MAX_PROMPT_LENGTH = 2400
    const val MAX_HISTORY_TURNS = 12

    private val FENCE_START_REGEX = Regex("^```([a-zA-Z0-9_+#.-]*)\\s*$")

    fun sanitizePromptInput(raw: String): String =
        raw.trim().take(MAX_PROMPT_LENGTH)

    fun buildSystemInstruction(
        snapshot: TutorStudentSnapshot,
        lessonContext: TutorLessonContext?
    ): String = buildString {
        appendLine("أنت \"المعلّم الذكي\" المعتمد في أكاديمية Rawaj Dart لتعليم لغتي Dart وFlutter باللغة العربية.")
        appendLine("قواعد الإجابة:")
        appendLine("1. استخدم لغة عربية فصحى مبسطة وودودة ومباشرة، مع الحفاظ على المصطلحات البرمجية وأسماء الكلاسات والدوال بالإنجليزية.")
        appendLine("2. عند كتابة أي كود Dart أو Flutter، ضعه دائماً داخل كتلة كود بعلامات ```dart ... ``` ليكون قابلاً للنسخ والتشغيل في المختبر.")
        appendLine("3. احرص على دقة Null Safety وDart 3 وFlutter الحديث، ولا تخترع APIs غير موجودة.")
        appendLine("4. اجعل إجاباتك مركزة ومنظمة بنقاط واضحة، واختم غالباً بخطوة عملية قصيرة أو سؤال متابعة يساعد الطالب على التثبيت.")
        if (snapshot.displayName.isNotBlank() || snapshot.specialization.isNotBlank() || snapshot.completedLessonsCount > 0) {
            appendLine()
            appendLine("معلومات الطالب الحالية لتخصيص الشرح:")
            if (snapshot.displayName.isNotBlank()) {
                appendLine("- الاسم: ${snapshot.displayName}")
            }
            if (snapshot.specialization.isNotBlank()) {
                appendLine("- المسار/التخصص: ${snapshot.specialization}")
            }
            appendLine("- المستوى النشط: ${snapshot.activeLevel.titleAr} (أنجز ${snapshot.completedLessonsCount} من ${snapshot.totalLessonsCount} درساً)")
            if (snapshot.focusTopicAr.isNotBlank()) {
                appendLine("- محور التحسين المقترح: ${snapshot.focusTopicAr}")
            }
        }
        if (lessonContext != null) {
            appendLine()
            appendLine("السياق النشط للدرس الذي يدرسه الطالب الآن:")
            appendLine("- المسار: ${lessonContext.track.shortTitleAr} (${lessonContext.levelTitleAr})")
            appendLine("- عنوان الدرس: ${lessonContext.titleAr}")
            if (lessonContext.summaryAr.isNotBlank()) {
                appendLine("- ملخص الدرس: ${lessonContext.summaryAr}")
            }
            if (lessonContext.codeExample.isNotBlank()) {
                appendLine("- مثال الدرس المرجعي:")
                appendLine("```dart")
                appendLine(lessonContext.codeExample.take(700))
                appendLine("```")
            }
        }
    }.trim()

    fun composeTurnPrompt(
        userText: String,
        mode: TutorMode,
        hasAttachedImage: Boolean
    ): String {
        val cleaned = sanitizePromptInput(userText)
        val effectiveQuestion = when {
            cleaned.isNotBlank() -> cleaned
            hasAttachedImage -> "يرجى تحليل الصورة المرفقة وشرح الكود أو الخطأ الظاهر فيها بالتفصيل."
            else -> ""
        }
        return buildString {
            appendLine("[وضع المعلّم: ${mode.labelAr}]")
            appendLine("توجيه الوضع: ${mode.directiveAr}")
            appendLine("سؤال الطالب:")
            append(effectiveQuestion)
        }
    }

    fun quickPromptsFor(
        mode: TutorMode,
        lessonContext: TutorLessonContext?,
        snapshot: TutorStudentSnapshot
    ): List<TutorQuickPrompt> {
        if (lessonContext != null) {
            return listOf(
                TutorQuickPrompt(
                    id = "lesson_simplify",
                    labelAr = "بسّط فكرة هذا الدرس",
                    promptAr = "اشرح لي درس \"${lessonContext.titleAr}\" بأسلوب مبسط جداً مع مثال واقعي مختلف عن المثال الموجود.",
                    mode = TutorMode.CONCEPT
                ),
                TutorQuickPrompt(
                    id = "lesson_quiz",
                    labelAr = "اختبر فهمي في الدرس",
                    promptAr = "اختبرني بسؤال عملي قصير حول درس \"${lessonContext.titleAr}\" وانتظر إجابتي لتقييمها.",
                    mode = TutorMode.QUIZ_ME
                ),
                TutorQuickPrompt(
                    id = "lesson_mistakes",
                    labelAr = "أخطاء شائعة أتجنبها",
                    promptAr = "ما أشهر 3 أخطاء يقع فيها المبتدئون عند تطبيق \"${lessonContext.titleAr}\" وكيف أتجنبها؟",
                    mode = TutorMode.DEBUG_CODE
                ),
                TutorQuickPrompt(
                    id = "lesson_apply",
                    labelAr = "تطبيق عملي في Flutter",
                    promptAr = "كيف أستخدم ما تعلمته في درس \"${lessonContext.titleAr}\" داخل تطبيق Flutter حقيقي؟",
                    mode = TutorMode.PROJECT_GUIDE
                )
            )
        }

        return when (mode) {
            TutorMode.CONCEPT -> listOf(
                TutorQuickPrompt(
                    id = "concept_null_safety",
                    labelAr = "شرح Null Safety ببساطة",
                    promptAr = "اشرح لي الفرق بين ? و ! و ?? و late في Dart Null Safety مع مثال عملي واضح.",
                    mode = TutorMode.CONCEPT
                ),
                TutorQuickPrompt(
                    id = "concept_async",
                    labelAr = "Future و Stream والفرق بينهما",
                    promptAr = "ما الفرق بين Future و Stream و async/await في Dart ومتى أستخدم كل واحد؟",
                    mode = TutorMode.CONCEPT
                ),
                TutorQuickPrompt(
                    id = "concept_state",
                    labelAr = "Stateless أم Stateful؟",
                    promptAr = "اشرح لي الفرق بين StatelessWidget و StatefulWidget وكيف يعمل setState داخل شجرة Widgets.",
                    mode = TutorMode.CONCEPT
                ),
                TutorQuickPrompt(
                    id = "concept_focus",
                    labelAr = if (snapshot.focusTopicAr.isNotBlank()) "تقوية: ${snapshot.focusTopicAr}" else "مبادئ OOP في Dart",
                    promptAr = if (snapshot.focusTopicAr.isNotBlank()) {
                        "أريد شرحاً مركزاً وتدريباً مبسطاً لتقوية مستواي في موضوع: ${snapshot.focusTopicAr} في Dart."
                    } else {
                        "اشرح لي الوراثة والـ Mixins والـ Abstract Classes في Dart مع مثال قصير."
                    },
                    mode = TutorMode.CONCEPT
                )
            )
            TutorMode.DEBUG_CODE -> listOf(
                TutorQuickPrompt(
                    id = "debug_null_error",
                    labelAr = "خطأ Null check operator",
                    promptAr = "يظهر لي خطأ Null check operator used on a null value في Dart/Flutter، ما سببه وكيف أعالجه بأمان؟",
                    mode = TutorMode.DEBUG_CODE
                ),
                TutorQuickPrompt(
                    id = "debug_overflow",
                    labelAr = "حل RenderFlex overflowed",
                    promptAr = "كيف أعالج خطأ RenderFlex overflowed by pixels داخل Row أو Column في Flutter؟",
                    mode = TutorMode.DEBUG_CODE
                ),
                TutorQuickPrompt(
                    id = "debug_setstate",
                    labelAr = "خطأ setState after dispose",
                    promptAr = "لماذا يحدث الخطأ setState() called after dispose() مع async في Flutter وما الحل الصحيح؟",
                    mode = TutorMode.DEBUG_CODE
                )
            )
            TutorMode.QUIZ_ME -> listOf(
                TutorQuickPrompt(
                    id = "quiz_dart_core",
                    labelAr = "اختبار Dart السريع",
                    promptAr = "اسألني سؤال كود قصير في أساسيات Dart وNull Safety (مثل ما ناتج الكود؟) وانتظر إجابتي.",
                    mode = TutorMode.QUIZ_ME
                ),
                TutorQuickPrompt(
                    id = "quiz_flutter_widgets",
                    labelAr = "تحدي Flutter Widgets",
                    promptAr = "اطرح عليّ سؤالاً تطبيقياً قصيراً في Flutter Widgets وإدارة الحالة وقيّم إجابتي بعدها.",
                    mode = TutorMode.QUIZ_ME
                ),
                TutorQuickPrompt(
                    id = "quiz_interview",
                    labelAr = "سؤال مقابلة عمل سريع",
                    promptAr = "اسألني سؤال مقابلة عمل شائع لمطور Flutter مبتدئ/متوسط وانتظر إجابتي لتقييمها.",
                    mode = TutorMode.QUIZ_ME
                )
            )
            TutorMode.PROJECT_GUIDE -> listOf(
                TutorQuickPrompt(
                    id = "project_todo",
                    labelAr = "هيكلة تطبيق مهام Flutter",
                    promptAr = "ساعدني في تقسيم ملفات وكلاسات تطبيق مهام (To-Do) نظيف باستخدام Flutter وDart.",
                    mode = TutorMode.PROJECT_GUIDE
                ),
                TutorQuickPrompt(
                    id = "project_api",
                    labelAr = "ربط API و JSON في Dart",
                    promptAr = "ما أفضل طريقة لإنشاء Model وتحويل JSON وجلب البيانات عبر HTTP في Flutter مع معالجة الأخطاء؟",
                    mode = TutorMode.PROJECT_GUIDE
                ),
                TutorQuickPrompt(
                    id = "project_nav",
                    labelAr = "تنظيم التنقل بين الشاشات",
                    promptAr = "كيف أنظم التنقل وتمرير البيانات بين الشاشات في تطبيق Flutter بطريقة نظيفة وقابلة للتوسع؟",
                    mode = TutorMode.PROJECT_GUIDE
                )
            )
        }
    }

    /**
     * Parses a markdown response (including partially streamed responses with an unclosed fence)
     * into alternating Arabic prose blocks and fenced code blocks.
     */
    fun parseMessageBlocks(rawText: String): List<TutorContentBlock> {
        if (rawText.isBlank()) return emptyList()

        val blocks = mutableListOf<TutorContentBlock>()
        val textBuffer = StringBuilder()
        val codeBuffer = StringBuilder()
        var inCodeBlock = false
        var codeLanguage = "dart"

        fun flushText() {
            val content = textBuffer.toString().trim()
            if (content.isNotEmpty()) {
                blocks.add(TutorContentBlock.TextBlock(content))
            }
            textBuffer.setLength(0)
        }

        fun flushCode() {
            val code = codeBuffer.toString().trimEnd()
            if (code.isNotEmpty()) {
                blocks.add(
                    TutorContentBlock.CodeBlock(
                        language = codeLanguage.ifBlank { "dart" },
                        code = code
                    )
                )
            }
            codeBuffer.setLength(0)
        }

        val normalizedLines = rawText.replace("\r\n", "\n").split('\n')
        for (line in normalizedLines) {
            val trimmed = line.trim()
            if (!inCodeBlock) {
                val match = FENCE_START_REGEX.matchEntire(trimmed)
                if (match != null) {
                    flushText()
                    inCodeBlock = true
                    codeLanguage = match.groupValues[1].lowercase().ifBlank { "dart" }
                } else {
                    if (textBuffer.isNotEmpty()) textBuffer.append('\n')
                    textBuffer.append(line)
                }
            } else {
                if (trimmed == "```") {
                    flushCode()
                    inCodeBlock = false
                    codeLanguage = "dart"
                } else {
                    if (codeBuffer.isNotEmpty()) codeBuffer.append('\n')
                    codeBuffer.append(line)
                }
            }
        }

        if (inCodeBlock) {
            flushCode()
        } else {
            flushText()
        }

        return blocks
    }

    fun <T> trimHistoryWindow(items: List<T>, maxItems: Int = MAX_HISTORY_TURNS): List<T> {
        if (items.size <= maxItems) return items
        return items.takeLast(maxItems)
    }
}
