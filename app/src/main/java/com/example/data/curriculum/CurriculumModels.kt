package com.example.data.curriculum

import com.example.data.model.CloudDailyChallenge
import com.example.data.model.CloudLesson
import com.example.data.model.CloudQuizQuestion

enum class DiplomaTrack(
    val id: String,
    val titleAr: String,
    val shortTitleAr: String,
    val subtitleAr: String,
    val cardTitleEn: String,
    val cardSubtitleAr: String
) {
    DART(
        id = "dart",
        titleAr = "دبلوم لغة Dart",
        shortTitleAr = "دبلوم Dart",
        subtitleAr = "المرحلة الأولى • تأسيس لغة البرمجة Dart من الصفر حتى الاحتراف",
        cardTitleEn = "Dart",
        cardSubtitleAr = "دارت"
    ),
    FLUTTER(
        id = "flutter",
        titleAr = "دبلوم تعلم Flutter",
        shortTitleAr = "دبلوم Flutter",
        subtitleAr = "المرحلة الثانية • بناء تطبيقات الموبايل الاحترافية بجميع المستويات",
        cardTitleEn = "Flutter",
        cardSubtitleAr = "فلاتر"
    ),
    HTML(
        id = "html",
        titleAr = "دبلوم لغة HTML5",
        shortTitleAr = "دبلوم HTML",
        subtitleAr = "هيكلة صفحات الويب الحديثة، العناصر الدلالية والنماذج التفاعلية",
        cardTitleEn = "HTML",
        cardSubtitleAr = "إتش تي إم إل"
    ),
    CSS(
        id = "css",
        titleAr = "دبلوم تصميم CSS3",
        shortTitleAr = "دبلوم CSS",
        subtitleAr = "تصميم واجهات الويب المتجاوبة بـ Flexbox و Grid والأنيميشن",
        cardTitleEn = "CSS",
        cardSubtitleAr = "سي إس إس"
    ),
    BOOTSTRAP(
        id = "bootstrap",
        titleAr = "دبلوم إطار Bootstrap 5",
        shortTitleAr = "دبلوم Bootstrap",
        subtitleAr = "تصميم واجهات الويب المتجاوبة السريعة بـ Bootstrap 5 ونظام الشبكة والمكونات التفاعلية و RTL",
        cardTitleEn = "Bootstrap",
        cardSubtitleAr = "بوتستراب 5"
    ),
    JAVASCRIPT(
        id = "javascript",
        titleAr = "دبلوم لغة JavaScript",
        shortTitleAr = "دبلوم JavaScript",
        subtitleAr = "تفاعلية الويب، DOM، ES6+ والبرمجة غير المتزامنة والواجهات البرمجية",
        cardTitleEn = "JavaScript",
        cardSubtitleAr = "جافا سكريبت"
    ),
    KOTLIN(
        id = "kotlin",
        titleAr = "دبلوم لغة Kotlin",
        shortTitleAr = "دبلوم Kotlin",
        subtitleAr = "لغة تطوير أندرويد الرسمية: Null Safety، OOP و Coroutines",
        cardTitleEn = "Kotlin",
        cardSubtitleAr = "كوتلن"
    ),
    PYTHON(
        id = "python",
        titleAr = "دبلوم لغة Python الاحترافي",
        shortTitleAr = "دبلوم Python",
        subtitleAr = "من الأساسيات والهياكل والملفات حتى OOP و AsyncIO و FastAPI وتحليل البيانات والأمن",
        cardTitleEn = "Python",
        cardSubtitleAr = "بايثون"
    )
}

enum class LevelId(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val badgeLabel: String,
    val order: Int,
    val flutterSubtitleAr: String,
    val flutterBadgeLabel: String
) {
    BEGINNER(
        id = "beginner",
        titleAr = "المستوى المبتدئ",
        subtitleAr = "أساسيات Dart وبناء المنطق البرمجي السليم",
        badgeLabel = "الأساسيات",
        order = 1,
        flutterSubtitleAr = "شجرة الـ Widgets، التخطيطات، القوائم والتنقل بـ Material 3",
        flutterBadgeLabel = "واجهات Flutter"
    ),
    INTERMEDIATE(
        id = "intermediate",
        titleAr = "المستوى المتوسط",
        subtitleAr = "البرمجة كائنية التوجه OOP وهيكلة البيانات",
        badgeLabel = "الهيكلة والـ OOP",
        order = 2,
        flutterSubtitleAr = "إدارة الحالة، REST APIs، التخزين المحلي والواجهات المتجاوبة",
        flutterBadgeLabel = "الحالة والبيانات"
    ),
    ADVANCED(
        id = "advanced",
        titleAr = "المستوى المتقدم",
        subtitleAr = "البرمجة غير المتزامنة والتدفقات والمعمارية النظيفة",
        badgeLabel = "الاحتراف",
        order = 3,
        flutterSubtitleAr = "BLoC والمعمارية النظيفة، الأنيميشن، الأداء والاختبارات والنشر",
        flutterBadgeLabel = "الاحتراف والإنتاج"
    );

    fun subtitleForTrack(track: DiplomaTrack): String = when (track) {
        DiplomaTrack.DART -> subtitleAr
        DiplomaTrack.FLUTTER -> flutterSubtitleAr
        DiplomaTrack.HTML -> when (this) {
            BEGINNER -> "هيكل مستند HTML5، العناوين، الروابط، الصور والقوائم"
            INTERMEDIATE -> "النماذج التفاعلية، الجداول، والتحقق من المدخلات"
            ADVANCED -> "الوسوم الدلالية Semantic HTML، الوسائط، SEO وإمكانية الوصول"
        }
        DiplomaTrack.CSS -> when (this) {
            BEGINNER -> "المحددات، الألوان، الخطوط ونموذج الصندوق Box Model"
            INTERMEDIATE -> "التخطيط المرن Flexbox، الشبكة Grid والتصميم المتجاوب"
            ADVANCED -> "المتغيرات CSS Variables، التحويلات، الأنيميشن والمعمارية"
        }
        DiplomaTrack.BOOTSTRAP -> when (this) {
            BEGINNER -> "تثبيت RTL، الحاويات، نظام الشبكة 12 عموداً، التباعد، الجداول والبطاقات"
            INTERMEDIATE -> "شريط التنقل Navbar، النماذج والتحقق، Flexbox، Modals، Offcanvas والتبويبات"
            ADVANCED -> "تخصيص Sass ومتغيرات CSS، الوضع الليلي، JS API، CSS Grid ولوحات التحكم والأداء"
        }
        DiplomaTrack.JAVASCRIPT -> when (this) {
            BEGINNER -> "المتغيرات، الدوال، المصفوفات والتحكم بالتدفق في ES6+"
            INTERMEDIATE -> "التعامل مع DOM، الأحداث Events، والتخزين المحلي JSON"
            ADVANCED -> "Promises، Async/Await، Fetch API وبناء التطبيقات الحديثة"
        }
        DiplomaTrack.KOTLIN -> when (this) {
            BEGINNER -> "بنية Kotlin، المتغيرات val/var، الأمان ضد null والدوال"
            INTERMEDIATE -> "الأصناف Data Classes، Sealed Classes، المجموعات واللامبدا"
            ADVANCED -> "Coroutines، Flow، الدوال الامتدادية وتجهيز تطبيقات أندرويد"
        }
        DiplomaTrack.PYTHON -> when (this) {
            BEGINNER -> "PEP 8، أنواع البيانات، match/case، الحلقات، القوائم، القواميس، الدوال، الملفات والاستثناءات"
            INTERMEDIATE -> "OOP، الوراثة و Protocol، Dataclasses، المولّدات، المزخرفات، Type Hints، Regex و SQLite"
            ADVANCED -> "AsyncIO، التوازي و GIL، واجهات FastAPI، اختبارات pytest، تحليل البيانات، الأمن والأداء"
        }
    }

    fun badgeForTrack(track: DiplomaTrack): String = when (track) {
        DiplomaTrack.DART -> badgeLabel
        DiplomaTrack.FLUTTER -> flutterBadgeLabel
        DiplomaTrack.HTML -> when (this) {
            BEGINNER -> "الهيكلة والوسوم"
            INTERMEDIATE -> "النماذج والجداول"
            ADVANCED -> "الدلالية و SEO"
        }
        DiplomaTrack.CSS -> when (this) {
            BEGINNER -> "التنسيق والصندوق"
            INTERMEDIATE -> "Flexbox & Grid"
            ADVANCED -> "الأنيميشن والتجاوب"
        }
        DiplomaTrack.BOOTSTRAP -> when (this) {
            BEGINNER -> "الشبكة و RTL"
            INTERMEDIATE -> "المكونات والنماذج"
            ADVANCED -> "Sass والثيمات و JS API"
        }
        DiplomaTrack.JAVASCRIPT -> when (this) {
            BEGINNER -> "أساسيات ES6+"
            INTERMEDIATE -> "DOM والأحداث"
            ADVANCED -> "Async و APIs"
        }
        DiplomaTrack.KOTLIN -> when (this) {
            BEGINNER -> "الأساسيات و Null Safety"
            INTERMEDIATE -> "OOP و Data Classes"
            ADVANCED -> "Coroutines و Flow"
        }
        DiplomaTrack.PYTHON -> when (this) {
            BEGINNER -> "الأساسيات والهياكل"
            INTERMEDIATE -> "OOP والمولّدات و SQLite"
            ADVANCED -> "AsyncIO و APIs والبيانات"
        }
    }
}

data class DeepDiveSection(
    val title: String,
    val explanation: String,
    val tip: String
)

data class LessonQuiz(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationAr: String
)

data class LessonResourceLink(
    val title: String,
    val description: String,
    val url: String,
    val category: String = "أداة أساسية"
)

data class DartLesson(
    val id: String,
    val levelId: LevelId,
    val orderInLevel: Int,
    val title: String,
    val subtitle: String,
    val durationMinutes: Int,
    val coreConcept: String,
    val deepDiveSections: List<DeepDiveSection>,
    val codeExample: String,
    val expectedOutput: String,
    val quiz: LessonQuiz,
    val resourceLinks: List<LessonResourceLink> = emptyList(),
    val videoUrl: String? = null,
    val track: DiplomaTrack = DiplomaTrack.DART
)

data class PracticalProjectSpec(
    val id: String,
    val levelId: LevelId?, // null indicates Final Integrated Diploma Capstone
    val title: String,
    val summary: String,
    val requirements: List<String>,
    val starterCode: String,
    val expectedOutput: String,
    val track: DiplomaTrack = DiplomaTrack.DART
)

object CurriculumGate {
    fun isLevelUnlocked(
        level: LevelId,
        completedLessons: Set<String>,
        completedProjects: Set<String>,
        lessonsByLevel: Map<LevelId, List<DartLesson>>,
        levelProjects: Map<LevelId, PracticalProjectSpec>,
        prerequisiteUnlocked: Boolean = true,
        adminBypass: Boolean = false
    ): Boolean {
        if (adminBypass) return true
        if (!prerequisiteUnlocked) return false
        return when (level) {
            LevelId.BEGINNER -> true
            LevelId.INTERMEDIATE -> {
                val prevLessonsDone = lessonsByLevel[LevelId.BEGINNER].orEmpty().all { it.id in completedLessons }
                val prevProjectId = levelProjects[LevelId.BEGINNER]?.id
                prevLessonsDone && (prevProjectId == null || prevProjectId in completedProjects)
            }
            LevelId.ADVANCED -> {
                val prevLessonsDone = lessonsByLevel[LevelId.INTERMEDIATE].orEmpty().all { it.id in completedLessons }
                val prevProjectId = levelProjects[LevelId.INTERMEDIATE]?.id
                isLevelUnlocked(
                    LevelId.INTERMEDIATE,
                    completedLessons,
                    completedProjects,
                    lessonsByLevel,
                    levelProjects,
                    prerequisiteUnlocked = true
                ) && prevLessonsDone && (prevProjectId == null || prevProjectId in completedProjects)
            }
        }
    }

    fun isLessonUnlocked(
        lesson: DartLesson,
        completedLessons: Set<String>,
        completedProjects: Set<String>,
        lessonsByLevel: Map<LevelId, List<DartLesson>>,
        levelProjects: Map<LevelId, PracticalProjectSpec>,
        prerequisiteUnlocked: Boolean = true,
        adminBypass: Boolean = false
    ): Boolean {
        if (adminBypass) return true
        if (!isLevelUnlocked(
                level = lesson.levelId,
                completedLessons = completedLessons,
                completedProjects = completedProjects,
                lessonsByLevel = lessonsByLevel,
                levelProjects = levelProjects,
                prerequisiteUnlocked = prerequisiteUnlocked
            )
        ) {
            return false
        }
        val levelLessons = lessonsByLevel[lesson.levelId].orEmpty().sortedBy { it.orderInLevel }
        val index = levelLessons.indexOfFirst { it.id == lesson.id }
        if (index <= 0) return true
        val prevLesson = levelLessons[index - 1]
        return prevLesson.id in completedLessons
    }

    fun isLevelProjectUnlocked(
        level: LevelId,
        completedLessons: Set<String>,
        completedProjects: Set<String>,
        lessonsByLevel: Map<LevelId, List<DartLesson>>,
        levelProjects: Map<LevelId, PracticalProjectSpec>,
        prerequisiteUnlocked: Boolean = true,
        adminBypass: Boolean = false
    ): Boolean {
        if (adminBypass) return true
        if (!isLevelUnlocked(
                level = level,
                completedLessons = completedLessons,
                completedProjects = completedProjects,
                lessonsByLevel = lessonsByLevel,
                levelProjects = levelProjects,
                prerequisiteUnlocked = prerequisiteUnlocked
            )
        ) {
            return false
        }
        return lessonsByLevel[level].orEmpty().all { it.id in completedLessons }
    }

    fun isCapstoneUnlocked(
        completedLessons: Set<String>,
        completedProjects: Set<String>,
        lessonsByLevel: Map<LevelId, List<DartLesson>>,
        levelProjects: Map<LevelId, PracticalProjectSpec>,
        prerequisiteUnlocked: Boolean = true,
        adminBypass: Boolean = false
    ): Boolean {
        if (adminBypass) return true
        if (!prerequisiteUnlocked) return false
        val advLessonsDone = lessonsByLevel[LevelId.ADVANCED].orEmpty().all { it.id in completedLessons }
        val advProjectId = levelProjects[LevelId.ADVANCED]?.id
        return isLevelUnlocked(
            LevelId.ADVANCED,
            completedLessons,
            completedProjects,
            lessonsByLevel,
            levelProjects,
            prerequisiteUnlocked = true
        ) && advLessonsDone && (advProjectId == null || advProjectId in completedProjects)
    }

    fun isDiplomaCompleted(
        completedLessons: Set<String>,
        completedProjects: Set<String>,
        lessonsByLevel: Map<LevelId, List<DartLesson>>,
        levelProjects: Map<LevelId, PracticalProjectSpec>,
        capstoneId: String,
        prerequisiteUnlocked: Boolean = true
    ): Boolean {
        return isCapstoneUnlocked(
            completedLessons = completedLessons,
            completedProjects = completedProjects,
            lessonsByLevel = lessonsByLevel,
            levelProjects = levelProjects,
            prerequisiteUnlocked = prerequisiteUnlocked
        ) && capstoneId in completedProjects
    }

    fun isFlutterDiplomaUnlocked(
        completedLessons: Set<String>,
        completedProjects: Set<String>,
        dartLessonsByLevel: Map<LevelId, List<DartLesson>> = DartCurriculum.lessonsByLevel,
        dartLevelProjects: Map<LevelId, PracticalProjectSpec> = DartCurriculum.levelProjects,
        dartCapstoneId: String = DartCurriculum.diplomaCapstone.id
    ): Boolean {
        return isDiplomaCompleted(
            completedLessons = completedLessons,
            completedProjects = completedProjects,
            lessonsByLevel = dartLessonsByLevel,
            levelProjects = dartLevelProjects,
            capstoneId = dartCapstoneId
        )
    }
}

object CurriculumMerger {
    fun toDartLesson(
        cloud: CloudLesson,
        builtinResourceLinks: List<LessonResourceLink> = emptyList()
    ): DartLesson {
        val level = LevelId.entries.firstOrNull { it.id == cloud.levelId } ?: LevelId.BEGINNER
        val sections = cloud.deepDiveSections
            .filter { it.title.isNotBlank() && it.explanation.isNotBlank() }
            .map { DeepDiveSection(title = it.title, explanation = it.explanation, tip = it.tip) }
            .ifEmpty {
                listOf(
                    DeepDiveSection(
                        title = "شرح تفصيلي",
                        explanation = cloud.coreConcept.ifBlank { cloud.subtitle },
                        tip = "تدرّب على كتابة الكود وتجربته في مختبر Dart."
                    )
                )
            }
        val options = cloud.quizOptions.filter { it.isNotBlank() }.ifEmpty {
            listOf("الإجابة الصحيحة", "خيار آخر")
        }
        val correctIdx = cloud.quizCorrectIndex.toInt().coerceIn(0, options.lastIndex)
        return DartLesson(
            id = cloud.id,
            levelId = level,
            orderInLevel = cloud.orderInLevel.toInt().coerceIn(1, 100),
            title = cloud.title,
            subtitle = cloud.subtitle,
            durationMinutes = cloud.durationMinutes.toInt().coerceIn(1, 240),
            coreConcept = cloud.coreConcept,
            deepDiveSections = sections,
            codeExample = cloud.codeExample,
            expectedOutput = cloud.expectedOutput,
            quiz = LessonQuiz(
                question = cloud.quizQuestion,
                options = options,
                correctIndex = correctIdx,
                explanationAr = cloud.quizExplanationAr
            ),
            resourceLinks = builtinResourceLinks,
            videoUrl = cloud.videoUrl
                ?.let { YouTubeLinkHelper.normalizeYouTubeUrl(it) }
                ?.takeIf { YouTubeLinkHelper.isValidYouTubeUrl(it) }
        )
    }

    fun mergeLessons(
        builtinByLevel: Map<LevelId, List<DartLesson>>,
        activeCloudLessons: List<CloudLesson>
    ): Map<LevelId, List<DartLesson>> {
        if (activeCloudLessons.isEmpty()) {
            return builtinByLevel.mapValues { (_, list) -> list.sortedBy { it.orderInLevel } }
        }
        val builtinFlat = builtinByLevel.values.flatten()
        val builtinIds = builtinFlat.map { it.id }.toSet()
        val cloudById = activeCloudLessons.associateBy { it.id }

        val mergedList = mutableListOf<DartLesson>()
        builtinFlat.forEach { base ->
            val override = cloudById[base.id]
            mergedList.add(if (override != null) toDartLesson(override, base.resourceLinks) else base)
        }
        activeCloudLessons
            .filter { it.id !in builtinIds }
            .forEach { custom ->
                mergedList.add(toDartLesson(custom))
            }

        return LevelId.entries.associateWith { level ->
            mergedList
                .filter { it.levelId == level }
                .sortedWith(compareBy<DartLesson> { it.orderInLevel }.thenBy { it.id })
        }
    }

    fun toDailyChallenge(cloud: CloudDailyChallenge): DailyChallenge {
        val level = LevelId.entries.firstOrNull { it.id == cloud.levelId } ?: LevelId.BEGINNER
        val difficulty = cloud.difficultyAr.takeIf { it in listOf("سهل", "متوسط", "متقدم") } ?: "متوسط"
        return DailyChallenge(
            id = cloud.id,
            titleAr = cloud.titleAr,
            levelId = level,
            difficultyAr = difficulty,
            xpReward = cloud.xpReward.toInt().coerceIn(10, 300),
            promptAr = cloud.promptAr,
            codeSnippet = cloud.codeSnippet,
            hintAr = cloud.hintAr,
            options = listOf("تطبيق عملي بالكود"),
            correctIndex = 0,
            explanationAr = cloud.explanationAr.ifBlank { cloud.hintAr },
            useCustomPrompt = true
        )
    }

    fun mergeDailyChallenges(
        builtin: List<DailyChallenge>,
        activeCloud: List<CloudDailyChallenge>
    ): List<DailyChallenge> {
        if (activeCloud.isEmpty()) return builtin
        val builtinIds = builtin.map { it.id }.toSet()
        val cloudById = activeCloud.associateBy { it.id }

        val merged = mutableListOf<DailyChallenge>()
        builtin.forEach { base ->
            val override = cloudById[base.id]
            merged.add(if (override != null) toDailyChallenge(override) else base)
        }
        activeCloud
            .filter { it.id !in builtinIds }
            .sortedWith(compareBy<CloudDailyChallenge> { it.createdAt?.seconds ?: Long.MAX_VALUE }.thenBy { it.id })
            .forEach { custom ->
                merged.add(toDailyChallenge(custom))
            }
        return merged
    }

    fun toLevelQuizQuestion(cloud: CloudQuizQuestion): LevelQuizQuestion {
        return LevelQuizQuestion(
            id = cloud.id,
            questionAr = cloud.questionAr,
            codeSnippet = cloud.codeSnippet,
            options = listOf("تطبيق عملي بالكود"),
            correctIndex = 0,
            explanationAr = cloud.explanationAr,
            orderInLevel = cloud.orderInLevel.toInt().coerceIn(1, 50),
            useCustomPrompt = true
        )
    }

    fun mergeLevelQuizzes(
        builtinQuizzes: Map<LevelId, LevelAssessmentQuiz>,
        activeCloudQuestions: List<CloudQuizQuestion>
    ): Map<LevelId, LevelAssessmentQuiz> {
        if (activeCloudQuestions.isEmpty()) return builtinQuizzes
        val cloudById = activeCloudQuestions.associateBy { it.id }
        val builtinQuestionIds = builtinQuizzes.values.flatMap { it.questions }.map { it.id }.toSet()

        return builtinQuizzes.mapValues { (level, baseQuiz) ->
            val levelCustomClouds = activeCloudQuestions.filter {
                it.id !in builtinQuestionIds && it.levelId == level.id
            }
            val mergedQuestions = mutableListOf<Pair<Int, LevelQuizQuestion>>()

            baseQuiz.questions.forEachIndexed { idx, baseQ ->
                val defaultOrder = idx + 1
                val override = cloudById[baseQ.id]
                if (override != null) {
                    val overrideLevel = LevelId.entries.firstOrNull { it.id == override.levelId } ?: level
                    if (overrideLevel == level) {
                        val mapped = toLevelQuizQuestion(override)
                        mergedQuestions.add(mapped.orderInLevel to mapped)
                    }
                } else {
                    mergedQuestions.add(defaultOrder to baseQ.copy(orderInLevel = defaultOrder))
                }
            }

            // Also include any overridden builtin questions moved into this level
            activeCloudQuestions
                .filter { it.id in builtinQuestionIds && it.levelId == level.id }
                .filter { cloudQ -> baseQuiz.questions.none { it.id == cloudQ.id } }
                .forEach { movedOverride ->
                    val mapped = toLevelQuizQuestion(movedOverride)
                    mergedQuestions.add(mapped.orderInLevel to mapped)
                }

            levelCustomClouds.forEach { custom ->
                val mapped = toLevelQuizQuestion(custom)
                mergedQuestions.add(mapped.orderInLevel to mapped)
            }

            val sortedQuestions = mergedQuestions
                .sortedWith(compareBy<Pair<Int, LevelQuizQuestion>> { it.first }.thenBy { it.second.id })
                .map { it.second }
                .ifEmpty { baseQuiz.questions }

            baseQuiz.copy(
                questions = sortedQuestions,
                passingScore = baseQuiz.passingScore.coerceAtMost(sortedQuestions.size).coerceAtLeast(1)
            )
        }
    }
}
