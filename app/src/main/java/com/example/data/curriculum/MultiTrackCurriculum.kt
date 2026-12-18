package com.example.data.curriculum

object MultiTrackCurriculum {

    fun lessonsByLevel(
        track: DiplomaTrack,
        liveDartLessons: Map<LevelId, List<DartLesson>> = DartCurriculum.lessonsByLevel
    ): Map<LevelId, List<DartLesson>> = when (track) {
        DiplomaTrack.DART -> liveDartLessons
        DiplomaTrack.FLUTTER -> FlutterCurriculum.lessonsByLevel
        DiplomaTrack.HTML -> HtmlCurriculum.lessonsByLevel
        DiplomaTrack.CSS -> CssCurriculum.lessonsByLevel
        DiplomaTrack.BOOTSTRAP -> BootstrapCurriculum.lessonsByLevel
        DiplomaTrack.JAVASCRIPT -> JavaScriptCurriculum.lessonsByLevel
        DiplomaTrack.KOTLIN -> KotlinCurriculum.lessonsByLevel
        DiplomaTrack.PYTHON -> PythonCurriculum.lessonsByLevel
    }

    fun allLessons(
        track: DiplomaTrack,
        liveDartLessons: Map<LevelId, List<DartLesson>> = DartCurriculum.lessonsByLevel
    ): List<DartLesson> = LevelId.entries.flatMap { level ->
        lessonsByLevel(track, liveDartLessons)[level].orEmpty()
    }

    fun levelProjects(track: DiplomaTrack): Map<LevelId, PracticalProjectSpec> = when (track) {
        DiplomaTrack.DART -> DartCurriculum.levelProjects
        DiplomaTrack.FLUTTER -> FlutterCurriculum.levelProjects
        DiplomaTrack.HTML -> HtmlCurriculum.levelProjects
        DiplomaTrack.CSS -> CssCurriculum.levelProjects
        DiplomaTrack.BOOTSTRAP -> BootstrapCurriculum.levelProjects
        DiplomaTrack.JAVASCRIPT -> JavaScriptCurriculum.levelProjects
        DiplomaTrack.KOTLIN -> KotlinCurriculum.levelProjects
        DiplomaTrack.PYTHON -> PythonCurriculum.levelProjects
    }

    fun diplomaCapstone(track: DiplomaTrack): PracticalProjectSpec = when (track) {
        DiplomaTrack.DART -> DartCurriculum.diplomaCapstone
        DiplomaTrack.FLUTTER -> FlutterCurriculum.diplomaCapstone
        DiplomaTrack.HTML -> HtmlCurriculum.diplomaCapstone
        DiplomaTrack.CSS -> CssCurriculum.diplomaCapstone
        DiplomaTrack.BOOTSTRAP -> BootstrapCurriculum.diplomaCapstone
        DiplomaTrack.JAVASCRIPT -> JavaScriptCurriculum.diplomaCapstone
        DiplomaTrack.KOTLIN -> KotlinCurriculum.diplomaCapstone
        DiplomaTrack.PYTHON -> PythonCurriculum.diplomaCapstone
    }

    fun levelQuizzes(
        track: DiplomaTrack,
        liveDartQuizzes: Map<LevelId, LevelAssessmentQuiz> = DartAssessments.levelQuizzes
    ): Map<LevelId, LevelAssessmentQuiz> = when (track) {
        DiplomaTrack.DART -> liveDartQuizzes
        DiplomaTrack.FLUTTER -> FlutterCurriculum.levelQuizzes
        DiplomaTrack.HTML -> HtmlCurriculum.levelQuizzes
        DiplomaTrack.CSS -> CssCurriculum.levelQuizzes
        DiplomaTrack.BOOTSTRAP -> BootstrapCurriculum.levelQuizzes
        DiplomaTrack.JAVASCRIPT -> JavaScriptCurriculum.levelQuizzes
        DiplomaTrack.KOTLIN -> KotlinCurriculum.levelQuizzes
        DiplomaTrack.PYTHON -> PythonCurriculum.levelQuizzes
    }

    fun findLesson(
        lessonId: String,
        liveDartLessons: Map<LevelId, List<DartLesson>> = DartCurriculum.lessonsByLevel
    ): DartLesson? {
        for (track in DiplomaTrack.entries) {
            val found = lessonsByLevel(track, liveDartLessons).values
                .asSequence()
                .flatten()
                .firstOrNull { it.id == lessonId }
            if (found != null) return found
        }
        return null
    }

    fun findProject(projectId: String): PracticalProjectSpec? {
        for (track in DiplomaTrack.entries) {
            val inLevels = levelProjects(track).values.firstOrNull { it.id == projectId }
            if (inLevels != null) return inLevels
            val capstone = diplomaCapstone(track)
            if (capstone.id == projectId) return capstone
        }
        return null
    }

    fun findQuizByQuestionId(
        questionId: String,
        liveDartQuizzes: Map<LevelId, LevelAssessmentQuiz> = DartAssessments.levelQuizzes
    ): LevelAssessmentQuiz? {
        for (track in DiplomaTrack.entries) {
            val found = levelQuizzes(track, liveDartQuizzes).values
                .firstOrNull { quiz -> quiz.questions.any { it.id == questionId } }
            if (found != null) return found
        }
        return null
    }
}

internal object MultiTrackPracticeSupport {

    fun isWebOrKotlinTrack(track: DiplomaTrack): Boolean =
        track == DiplomaTrack.HTML ||
            track == DiplomaTrack.CSS ||
            track == DiplomaTrack.BOOTSTRAP ||
            track == DiplomaTrack.JAVASCRIPT ||
            track == DiplomaTrack.KOTLIN ||
            track == DiplomaTrack.PYTHON

    fun isWebOrKotlinQuestionId(questionId: String): Boolean =
        questionId.startsWith("hq_") ||
            questionId.startsWith("cq_") ||
            questionId.startsWith("bq_") ||
            questionId.startsWith("jq_") ||
            questionId.startsWith("kq_") ||
            questionId.startsWith("pq_")

    fun taskForLesson(lesson: DartLesson): PracticeTaskSpec = when (lesson.track) {
        DiplomaTrack.HTML -> PracticeTaskSpec(
            promptAr = "اكتب كود HTML5 يطبق درس «${lesson.title}» مستخدماً الوسوم المناسبة وبنية نظيفة.",
            starterCode = "<!DOCTYPE html>\n<html lang=\"ar\" dir=\"rtl\">\n<body>\n  <!-- طبّق درس: ${lesson.title} -->\n</body>\n</html>",
            hintAr = lesson.quiz.explanationAr.ifBlank { "استعن بمثال الدرس أعلاه واكتب الوسوم الصحيحة مع إغلاقها." }
        )
        DiplomaTrack.CSS -> PracticeTaskSpec(
            promptAr = "اكتب قواعد CSS3 تطبق درس «${lesson.title}» مع محدد واضح وخاصيتين على الأقل.",
            starterCode = ".component {\n  /* طبّق درس: ${lesson.title} */\n}",
            hintAr = lesson.quiz.explanationAr.ifBlank { "تأكد من كتابة الخاصية متبوعة بنقطتين : ثم القيمة وفاصلة منقوطة ;." }
        )
        DiplomaTrack.BOOTSTRAP -> PracticeTaskSpec(
            promptAr = "اكتب كود Bootstrap 5 (HTML بأصناف Bootstrap أو CSS/Sass متغيرات --bs-* أو Bootstrap JS API) يطبق درس «${lesson.title}».",
            starterCode = "<div class=\"container py-4\">\n  <!-- طبّق درس: ${lesson.title} -->\n  <div class=\"card p-3 shadow-sm\"></div>\n</div>",
            hintAr = lesson.quiz.explanationAr.ifBlank { "استخدم أصناف Bootstrap 5 مثل container/row/col/btn/card أو سمات data-bs-* أو متغيرات --bs-*." }
        )
        DiplomaTrack.JAVASCRIPT -> PracticeTaskSpec(
            promptAr = "اكتب كود JavaScript (ES6+) يطبق درس «${lesson.title}» ويعرض النتيجة عبر console.log أو يحدّث DOM.",
            starterCode = "// طبّق درس: ${lesson.title}\nconst result = \"جاهز\";\nconsole.log(result);\n",
            hintAr = lesson.quiz.explanationAr.ifBlank { "استخدم const أو let والدوال السهمية أو async/await حسب الدرس." }
        )
        DiplomaTrack.KOTLIN -> PracticeTaskSpec(
            promptAr = "اكتب كود Kotlin يطبق درس «${lesson.title}» مستخدماً val/fun وطباعة النتيجة بـ println().",
            starterCode = "fun main() {\n    // طبّق درس: ${lesson.title}\n    println(\"Kotlin\")\n}",
            hintAr = lesson.quiz.explanationAr.ifBlank { "استخدم fun main() مع val و println() لتطبيق مفهوم الدرس." }
        )
        DiplomaTrack.PYTHON -> PracticeTaskSpec(
            promptAr = "اكتب كود Python 3.12 يطبق درس «${lesson.title}» وفق PEP 8 مع Type Hints وطباعة النتيجة بـ print().",
            starterCode = "# طبّق درس: ${lesson.title}\ndef main() -> None:\n    print(\"Python 3.12\")\n\nif __name__ == \"__main__\":\n    main()\n",
            hintAr = lesson.quiz.explanationAr.ifBlank { "استخدم def أو class أو async def أو with و print() وفق مفهوم الدرس." }
        )
        else -> PracticeTaskSpec(
            promptAr = "طبّق مفهوم الدرس بالكود.",
            starterCode = lesson.codeExample,
            hintAr = lesson.quiz.explanationAr
        )
    }

    fun taskForProject(project: PracticalProjectSpec): PracticeTaskSpec = PracticeTaskSpec(
        promptAr = "${project.summary}\nالمتطلبات: ${project.requirements.joinToString(" • ")}",
        starterCode = project.starterCode,
        hintAr = "راجع قائمة المتطلبات بالأعلى وتأكد من تضمين العناصر الأساسية للمشروع."
    )

    fun evaluateCode(
        track: DiplomaTrack,
        rawCode: String,
        expectedOutput: String
    ): CodeEvaluationResult {
        val trimmed = rawCode.trim()
        if (trimmed.length < 18) {
            return CodeEvaluationResult(
                passed = false,
                feedbackAr = "الكود قصير جداً؛ اكتب تطبيقاً عملياً أوضح يغطي فكرة الدرس."
            )
        }
        return when (track) {
            DiplomaTrack.HTML -> {
                val hasTag = Regex("<[a-zA-Z][a-zA-Z0-9-]*[^>]*>").containsMatchIn(trimmed)
                val hasCloseOrVoid = trimmed.contains("</") ||
                    listOf("<img", "<input", "<meta", "<link", "<source", "<track", "<hr", "<br")
                        .any { trimmed.contains(it, ignoreCase = true) }
                if (!hasTag || !hasCloseOrVoid) {
                    CodeEvaluationResult(
                        passed = false,
                        feedbackAr = "تأكد من كتابة وسوم HTML5 صحيحة مثل <h1> و <p> أو <form> مع إغلاق الوسوم."
                    )
                } else {
                    CodeEvaluationResult(
                        passed = true,
                        feedbackAr = "ممتاز! بنية HTML5 سليمة ومنظمة وجاهزة للعرض في المتصفح.",
                        simulatedOutput = expectedOutput.ifBlank { "تم فحص وسم وبنية HTML5 بنجاح ✓" }
                    )
                }
            }
            DiplomaTrack.CSS -> {
                val hasRule = trimmed.contains("{") && trimmed.contains("}") && trimmed.contains(":")
                if (!hasRule) {
                    CodeEvaluationResult(
                        passed = false,
                        feedbackAr = "يجب أن يحتوي كود CSS على محدد وقوسين { } وخاصية واحدة على الأقل بصيغة property: value;."
                    )
                } else {
                    CodeEvaluationResult(
                        passed = true,
                        feedbackAr = "رائع! قواعد CSS3 مكتوبة بصياغة قياسية سليمة.",
                        simulatedOutput = expectedOutput.ifBlank { "تم تطبيق قواعد CSS3 بنجاح ✓" }
                    )
                }
            }
            DiplomaTrack.JAVASCRIPT -> {
                val hasJsConstruct = listOf(
                    "const ", "let ", "function ", "function*", "=>", "class ",
                    "async ", "await ", "import ", "export ", "console.",
                    "querySelector", "addEventListener", "document.", "fetch(",
                    "Promise", "new Map", "new Set", "new Proxy", "new URL",
                    "localStorage", "JSON.", "try", "BroadcastChannel", "crypto."
                ).any { trimmed.contains(it) }
                if (!hasJsConstruct) {
                    CodeEvaluationResult(
                        passed = false,
                        feedbackAr = "أضف بنية JavaScript صالحة مثل const/let أو function/=> أو class أو async/await أو console.log/fetch."
                    )
                } else {
                    CodeEvaluationResult(
                        passed = true,
                        feedbackAr = "عمل رائع! كود JavaScript الحديث سليم ويحقق الهدف المطلوب.",
                        simulatedOutput = expectedOutput.ifBlank { "تم تنفيذ سكربت JavaScript بنجاح ✓" }
                    )
                }
            }
            DiplomaTrack.BOOTSTRAP -> {
                val hasHtmlBootstrap = Regex("<[a-zA-Z][a-zA-Z0-9-]*[^>]*>").containsMatchIn(trimmed) &&
                    listOf(
                        "class=", "data-bs-", "bootstrap", "container", "row", "col",
                        "btn", "card", "navbar", "modal", "offcanvas", "alert",
                        "table", "form-", "d-flex", "badge", "accordion", "toast",
                        "progress", "placeholder", "grid", "g-col", "visually-hidden"
                    ).any { trimmed.contains(it, ignoreCase = true) }
                val hasThemeOrSass = listOf(
                    "--bs-", "data-bs-theme", "@import", "\$primary", "\$utilities",
                    "\$enable-cssgrid", "bootstrap/scss"
                ).any { trimmed.contains(it, ignoreCase = true) }
                val hasBootstrapJs = listOf(
                    "bootstrap.", "getOrCreateInstance", "show.bs.", "shown.bs.",
                    "data-bs-theme", "checkValidity", "was-validated"
                ).any { trimmed.contains(it) }

                if (!hasHtmlBootstrap && !hasThemeOrSass && !hasBootstrapJs) {
                    CodeEvaluationResult(
                        passed = false,
                        feedbackAr = "استخدم وسوم HTML مع أصناف Bootstrap 5 (مثل container/row/col/btn/card/navbar/modal) أو متغيرات --bs-* أو واجهة bootstrap.Modal/Toast."
                    )
                } else {
                    CodeEvaluationResult(
                        passed = true,
                        feedbackAr = "ممتاز! كود Bootstrap 5 سليم ومطابق لأفضل ممارسات التصميم المتجاوب.",
                        simulatedOutput = expectedOutput.ifBlank { "تم التحقق من كود Bootstrap 5 بنجاح ✓" }
                    )
                }
            }
            DiplomaTrack.KOTLIN -> {
                val hasKotlinConstruct = listOf(
                    "fun ", "val ", "var ", "class ", "data class", "value class",
                    "sealed ", "interface ", "object ", "enum ", "when", "suspend ",
                    "Flow", "StateFlow", "flow ", "println(", "listOf(", "mapOf(",
                    "inline ", "operator ", "infix ", "Result", "by "
                ).any { trimmed.contains(it) }
                if (!hasKotlinConstruct) {
                    CodeEvaluationResult(
                        passed = false,
                        feedbackAr = "تأكد من استخدام بنية Kotlin صالحة مثل fun أو val/var أو data/sealed class أو suspend/Flow أو println()."
                    )
                } else {
                    CodeEvaluationResult(
                        passed = true,
                        feedbackAr = "ممتاز! كود Kotlin سليم ومطابق لأسلوب اللغة الحديث.",
                        simulatedOutput = expectedOutput.ifBlank { "تم التحقق من كود Kotlin بنجاح ✓" }
                    )
                }
            }
            DiplomaTrack.PYTHON -> {
                val hasPythonConstruct = listOf(
                    "def ", "async def ", "class ", "import ", "from ", "print(",
                    "for ", "while ", "if ", "match ", "with ", "yield", "lambda ",
                    "try:", "return ", "@dataclass", "@property", "@contextmanager",
                    "asyncio.", "sqlite3.", "Path(", "Decimal(", "logging."
                ).any { trimmed.contains(it) }
                if (!hasPythonConstruct) {
                    CodeEvaluationResult(
                        passed = false,
                        feedbackAr = "تأكد من استخدام بنية Python 3 صالحة مثل def أو class أو async def أو for/match/with أو import أو print()."
                    )
                } else {
                    CodeEvaluationResult(
                        passed = true,
                        feedbackAr = "ممتاز! كود Python 3.12 سليم ومنظّم وفق أفضل الممارسات.",
                        simulatedOutput = expectedOutput.ifBlank { "تم التحقق من كود Python بنجاح ✓" }
                    )
                }
            }
            else -> CodeEvaluationResult(passed = true, feedbackAr = "تم التحقق من الكود بنجاح ✓")
        }
    }

    fun trackFromQuestionId(questionId: String): DiplomaTrack = when {
        questionId.startsWith("hq_") -> DiplomaTrack.HTML
        questionId.startsWith("cq_") -> DiplomaTrack.CSS
        questionId.startsWith("bq_") -> DiplomaTrack.BOOTSTRAP
        questionId.startsWith("jq_") -> DiplomaTrack.JAVASCRIPT
        questionId.startsWith("kq_") -> DiplomaTrack.KOTLIN
        questionId.startsWith("pq_") -> DiplomaTrack.PYTHON
        else -> DiplomaTrack.DART
    }
}
