package com.example.data.curriculum

import java.util.TimeZone

data class LevelQuizQuestion(
    val id: String,
    val questionAr: String,
    val codeSnippet: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanationAr: String,
    val orderInLevel: Int = 0,
    val useCustomPrompt: Boolean = false
)

data class LevelAssessmentQuiz(
    val id: String,
    val levelId: LevelId,
    val titleAr: String,
    val descriptionAr: String,
    val passingScore: Int,
    val xpReward: Int,
    val questions: List<LevelQuizQuestion>,
    val track: DiplomaTrack = DiplomaTrack.DART
)

data class DailyChallenge(
    val id: String,
    val titleAr: String,
    val levelId: LevelId,
    val difficultyAr: String,
    val xpReward: Int,
    val promptAr: String,
    val codeSnippet: String,
    val hintAr: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationAr: String,
    val useCustomPrompt: Boolean = false
)

enum class BadgeCategory {
    FIRST_STEP,
    STREAK,
    BEGINNER_QUIZ,
    INTERMEDIATE_QUIZ,
    ADVANCED_QUIZ,
    PROJECTS,
    CHALLENGES,
    DIPLOMA
}

data class AchievementBadge(
    val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val category: BadgeCategory,
    val requirementAr: String,
    val isUnlocked: Boolean
)

data class GamificationSummary(
    val totalXp: Int,
    val rankTitleAr: String,
    val effectiveStreakDays: Int,
    val storedStreakDays: Int,
    val lastActivityEpochDay: Long,
    val isActiveToday: Boolean,
    val unlockedBadgesCount: Int,
    val totalBadgesCount: Int,
    val badges: List<AchievementBadge>
)

object StreakCalculator {
    private const val MILLIS_PER_DAY = 86_400_000L

    fun localEpochDay(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val offset = timeZone.getOffset(nowMillis).toLong()
        return (nowMillis + offset) / MILLIS_PER_DAY
    }

    fun recordActivity(
        currentStreak: Int,
        lastActivityEpochDay: Long,
        todayEpochDay: Long
    ): Pair<Int, Long> {
        val safeStreak = currentStreak.coerceAtLeast(0)
        return when {
            lastActivityEpochDay <= 0L -> 1 to todayEpochDay
            lastActivityEpochDay == todayEpochDay -> (if (safeStreak == 0) 1 else safeStreak) to todayEpochDay
            lastActivityEpochDay == todayEpochDay - 1L -> (safeStreak + 1) to todayEpochDay
            lastActivityEpochDay > todayEpochDay -> (if (safeStreak == 0) 1 else safeStreak) to lastActivityEpochDay
            else -> 1 to todayEpochDay
        }
    }

    fun effectiveStreak(
        storedStreak: Int,
        lastActivityEpochDay: Long,
        todayEpochDay: Long
    ): Int {
        if (storedStreak <= 0 || lastActivityEpochDay <= 0L) return 0
        val daysSince = todayEpochDay - lastActivityEpochDay
        return if (daysSince <= 1L) storedStreak else 0
    }
}

object GamificationEngine {

    const val XP_PER_LESSON = 25
    const val XP_PER_LEVEL_PROJECT = 75
    const val XP_FOR_CAPSTONE = 150
    const val XP_PER_LEVEL_QUIZ = 100

    fun calculateTotalXp(
        completedLessons: Set<String>,
        completedProjects: Set<String>,
        passedLevelQuizzes: Set<String>,
        completedChallenges: Set<String>,
        lessonsByLevel: Map<LevelId, List<DartLesson>> = DartCurriculum.lessonsByLevel,
        levelQuizzes: Map<LevelId, LevelAssessmentQuiz> = DartAssessments.levelQuizzes,
        dailyChallenges: List<DailyChallenge> = DartAssessments.dailyChallenges,
        aiChallenges: List<AiPersonalizedChallenge> = emptyList()
    ): Int {
        val validLessonIds = lessonsByLevel.values.flatten().map { it.id }.toSet() +
            FlutterCurriculum.allLessons.map { it.id }
        val lessonXp = completedLessons.count { it in validLessonIds } * XP_PER_LESSON

        val levelProjectIds = DartCurriculum.levelProjects.values.map { it.id }.toSet() +
            FlutterCurriculum.levelProjects.values.map { it.id }
        val capstoneIds = setOf(DartCurriculum.diplomaCapstone.id, FlutterCurriculum.diplomaCapstone.id)
        val projectXp = completedProjects.sumOf { id ->
            when {
                id in capstoneIds -> XP_FOR_CAPSTONE
                id in levelProjectIds -> XP_PER_LEVEL_PROJECT
                else -> 0
            }
        }

        val validQuizIds = levelQuizzes.values.map { it.id }.toSet() +
            FlutterCurriculum.levelQuizzes.values.map { it.id }
        val quizXp = passedLevelQuizzes.count { it in validQuizIds } * XP_PER_LEVEL_QUIZ

        val dailyIds = dailyChallenges.map { it.id }.toSet()
        val challengeXp = dailyChallenges
            .filter { it.id in completedChallenges }
            .sumOf { it.xpReward }

        val aiChallengeXp = aiChallenges
            .filter { (it.isSolved || it.id in completedChallenges) && it.id !in dailyIds }
            .sumOf { it.xpReward }

        return lessonXp + projectXp + quizXp + challengeXp + aiChallengeXp
    }

    fun rankTitleForXp(xp: Int): String = when {
        xp >= 1500 -> "معماري Flutter & Dart محترف"
        xp >= 900 -> "معماري Dart محترف"
        xp >= 550 -> "مطور متقدم"
        xp >= 300 -> "مبرمج صاعد"
        xp >= 120 -> "متعلم نشط"
        else -> "مبتدئ طموح"
    }

    fun evaluateSummary(
        completedLessons: Set<String>,
        completedProjects: Set<String>,
        passedLevelQuizzes: Set<String>,
        completedChallenges: Set<String>,
        storedStreakDays: Int,
        lastActivityEpochDay: Long,
        todayEpochDay: Long = StreakCalculator.localEpochDay(),
        lessonsByLevel: Map<LevelId, List<DartLesson>> = DartCurriculum.lessonsByLevel,
        levelQuizzes: Map<LevelId, LevelAssessmentQuiz> = DartAssessments.levelQuizzes,
        dailyChallenges: List<DailyChallenge> = DartAssessments.dailyChallenges,
        aiChallenges: List<AiPersonalizedChallenge> = emptyList()
    ): GamificationSummary {
        val totalXp = calculateTotalXp(
            completedLessons = completedLessons,
            completedProjects = completedProjects,
            passedLevelQuizzes = passedLevelQuizzes,
            completedChallenges = completedChallenges,
            lessonsByLevel = lessonsByLevel,
            levelQuizzes = levelQuizzes,
            dailyChallenges = dailyChallenges,
            aiChallenges = aiChallenges
        )
        val activeStreak = StreakCalculator.effectiveStreak(
            storedStreak = storedStreakDays,
            lastActivityEpochDay = lastActivityEpochDay,
            todayEpochDay = todayEpochDay
        )
        val isDiplomaDone = CurriculumGate.isDiplomaCompleted(
            completedLessons = completedLessons,
            completedProjects = completedProjects,
            lessonsByLevel = lessonsByLevel,
            levelProjects = DartCurriculum.levelProjects,
            capstoneId = DartCurriculum.diplomaCapstone.id
        )
        val isFlutterDiplomaDone = CurriculumGate.isDiplomaCompleted(
            completedLessons = completedLessons,
            completedProjects = completedProjects,
            lessonsByLevel = FlutterCurriculum.lessonsByLevel,
            levelProjects = FlutterCurriculum.levelProjects,
            capstoneId = FlutterCurriculum.diplomaCapstone.id,
            prerequisiteUnlocked = isDiplomaDone
        )
        val hasStartedFlutter = FlutterCurriculum.allLessons.any { it.id in completedLessons }

        val beginnerQuizId = levelQuizzes[LevelId.BEGINNER]?.id.orEmpty()
        val intermediateQuizId = levelQuizzes[LevelId.INTERMEDIATE]?.id.orEmpty()
        val advancedQuizId = levelQuizzes[LevelId.ADVANCED]?.id.orEmpty()

        val badges = listOf(
            AchievementBadge(
                id = "badge_first_step",
                titleAr = "الانطلاقة الأولى",
                descriptionAr = "أتممت أول درس تفاعلي في منهج Rawaj Dart.",
                category = BadgeCategory.FIRST_STEP,
                requirementAr = "إتمام درس واحد على الأقل",
                isUnlocked = completedLessons.isNotEmpty()
            ),
            AchievementBadge(
                id = "badge_streak_3",
                titleAr = "شعلة المثابرة",
                descriptionAr = "حافظت على سلسلة تعلم مستمرة لمدة 3 أيام متتالية.",
                category = BadgeCategory.STREAK,
                requirementAr = "سلسلة نشاط 3 أيام",
                isUnlocked = activeStreak >= 3 || storedStreakDays >= 3
            ),
            AchievementBadge(
                id = "badge_beginner_master",
                titleAr = "متقن الأساسيات",
                descriptionAr = "اجتزت الاختبار التقييمي الشامل للمستوى المبتدئ بنجاح.",
                category = BadgeCategory.BEGINNER_QUIZ,
                requirementAr = "اجتياز اختبار المستوى المبتدئ",
                isUnlocked = beginnerQuizId in passedLevelQuizzes
            ),
            AchievementBadge(
                id = "badge_intermediate_master",
                titleAr = "مهندس الـ OOP",
                descriptionAr = "اجتزت الاختبار التقييمي للمستوى المتوسط في البرمجة الكائنية.",
                category = BadgeCategory.INTERMEDIATE_QUIZ,
                requirementAr = "اجتياز اختبار المستوى المتوسط",
                isUnlocked = intermediateQuizId in passedLevelQuizzes
            ),
            AchievementBadge(
                id = "badge_advanced_master",
                titleAr = "خبير التدفقات",
                descriptionAr = "اجتزت الاختبار التقييمي للمستوى المتقدم في Async و Streams.",
                category = BadgeCategory.ADVANCED_QUIZ,
                requirementAr = "اجتياز اختبار المستوى المتقدم",
                isUnlocked = advancedQuizId in passedLevelQuizzes
            ),
            AchievementBadge(
                id = "badge_project_builder",
                titleAr = "صانع المشاريع",
                descriptionAr = "أنجزت مشروعين عمليين على الأقل من مشاريع الدبلوم.",
                category = BadgeCategory.PROJECTS,
                requirementAr = "إنجاز مشروعين عمليين",
                isUnlocked = completedProjects.size >= 2
            ),
            AchievementBadge(
                id = "badge_daily_challenger",
                titleAr = "بطل التحديات",
                descriptionAr = "نجحت في حل 3 تحديات برمجية يومية في لغة Dart.",
                category = BadgeCategory.CHALLENGES,
                requirementAr = "حل 3 تحديات يومية",
                isUnlocked = completedChallenges.size >= 3
            ),
            AchievementBadge(
                id = "badge_diploma_graduate",
                titleAr = "خريج دبلوم Rawaj Dart",
                descriptionAr = "أتممت جميع المستويات الثلاثة والمشروع النهائي لدبلوم Dart وفتحت مسار Flutter.",
                category = BadgeCategory.DIPLOMA,
                requirementAr = "إتمام كامل دبلوم Dart",
                isUnlocked = isDiplomaDone
            ),
            AchievementBadge(
                id = "badge_flutter_pioneer",
                titleAr = "رائد واجهات Flutter",
                descriptionAr = "بدأت رحلة دبلوم Flutter وأتممت أول درس عملي بعد التخرج من Dart.",
                category = BadgeCategory.FIRST_STEP,
                requirementAr = "إتمام أول درس في دبلوم Flutter",
                isUnlocked = isDiplomaDone && hasStartedFlutter
            ),
            AchievementBadge(
                id = "badge_flutter_graduate",
                titleAr = "خريج دبلوم Flutter المتكامل",
                descriptionAr = "أتممت جميع مستويات دبلوم Flutter ومشاريعه العملية ومشروع المتجر النهائي.",
                category = BadgeCategory.DIPLOMA,
                requirementAr = "إتمام كامل دبلوم Flutter بجميع المستويات",
                isUnlocked = isFlutterDiplomaDone
            )
        )

        return GamificationSummary(
            totalXp = totalXp,
            rankTitleAr = rankTitleForXp(totalXp),
            effectiveStreakDays = activeStreak,
            storedStreakDays = storedStreakDays,
            lastActivityEpochDay = lastActivityEpochDay,
            isActiveToday = lastActivityEpochDay == todayEpochDay && lastActivityEpochDay > 0L,
            unlockedBadgesCount = badges.count { it.isUnlocked },
            totalBadgesCount = badges.size,
            badges = badges
        )
    }
}

enum class LeaderboardSortMode(val labelAr: String) {
    XP("الأعلى نقاطاً"),
    STREAK("أطول سلسلة"),
    CHEERS("الأكثر تشجيعاً"),
    BADGES("الأكثر شارات")
}

data class RankedLeaderboardRow(
    val rank: Int,
    val entry: com.example.data.model.LeaderboardEntry
)

data class MyLeaderboardPosition(
    val rank: Int,
    val totalParticipants: Int,
    val xpToNextRank: Int,
    val nextCompetitorName: String?,
    val motivationMessageAr: String
)

object LeaderboardRankingEngine {
    fun sortAndRank(
        entries: List<com.example.data.model.LeaderboardEntry>,
        sortMode: LeaderboardSortMode = LeaderboardSortMode.XP
    ): List<RankedLeaderboardRow> {
        val comparator = when (sortMode) {
            LeaderboardSortMode.XP -> compareByDescending<com.example.data.model.LeaderboardEntry> { it.totalXp }
                .thenByDescending { it.streakDays }
                .thenByDescending { it.cheersCount }
                .thenBy { it.displayName }
            LeaderboardSortMode.STREAK -> compareByDescending<com.example.data.model.LeaderboardEntry> { it.streakDays }
                .thenByDescending { it.totalXp }
                .thenByDescending { it.cheersCount }
                .thenBy { it.displayName }
            LeaderboardSortMode.CHEERS -> compareByDescending<com.example.data.model.LeaderboardEntry> { it.cheersCount }
                .thenByDescending { it.totalXp }
                .thenByDescending { it.streakDays }
                .thenBy { it.displayName }
            LeaderboardSortMode.BADGES -> compareByDescending<com.example.data.model.LeaderboardEntry> { it.unlockedBadgesCount }
                .thenByDescending { it.completedLessonsCount }
                .thenByDescending { it.totalXp }
                .thenBy { it.displayName }
        }
        return entries.sortedWith(comparator).mapIndexed { idx, entry ->
            RankedLeaderboardRow(rank = idx + 1, entry = entry)
        }
    }

    fun evaluateMyPosition(
        xpRankedRows: List<RankedLeaderboardRow>,
        currentUserId: String
    ): MyLeaderboardPosition? {
        if (currentUserId.isBlank() || xpRankedRows.isEmpty()) return null
        val myIndex = xpRankedRows.indexOfFirst { it.entry.userId == currentUserId }
        if (myIndex < 0) return null
        val myRow = xpRankedRows[myIndex]
        if (myIndex == 0) {
            return MyLeaderboardPosition(
                rank = 1,
                totalParticipants = xpRankedRows.size,
                xpToNextRank = 0,
                nextCompetitorName = null,
                motivationMessageAr = "أنت في صدارة طلاب الدبلوم! حافظ على إيقاعك اليومي وشجّع زملاءك."
            )
        }
        val ahead = xpRankedRows[myIndex - 1]
        val diff = (ahead.entry.totalXp - myRow.entry.totalXp).toInt()
        val gap = if (diff <= 0) 1 else diff + 1
        val message = if (diff <= 0) {
            "تتعادل في النقاط مع ${ahead.entry.displayName}! أكمل درساً أو تحدياً للتقدم للمركز #${ahead.rank}."
        } else {
            "تبقى لك +$gap XP لتتجاوز ${ahead.entry.displayName} وتصل إلى المركز #${ahead.rank}!"
        }
        return MyLeaderboardPosition(
            rank = myRow.rank,
            totalParticipants = xpRankedRows.size,
            xpToNextRank = gap,
            nextCompetitorName = ahead.entry.displayName,
            motivationMessageAr = message
        )
    }
}

object DartAssessments {

    val levelQuizzes: Map<LevelId, LevelAssessmentQuiz> = mapOf(
        LevelId.BEGINNER to LevelAssessmentQuiz(
            id = "quiz_beginner",
            levelId = LevelId.BEGINNER,
            titleAr = "الاختبار التقييمي للمستوى المبتدئ",
            descriptionAr = "قيّم فهمك للمتغيرات و Null Safety وهياكل البيانات والدوال في Dart.",
            passingScore = 3,
            xpReward = GamificationEngine.XP_PER_LEVEL_QUIZ,
            questions = listOf(
                LevelQuizQuestion(
                    id = "qb_1",
                    questionAr = "ما الفرق الأساسي بين final و const عند تعريف متغير في Dart؟",
                    codeSnippet = "final now = DateTime.now();\nconst pi = 3.14;",
                    options = listOf(
                        "const يُحسب وقت الترجمة Compile-time، بينما final يُحدد وقت التشغيل Runtime",
                        "final يسمح بتغيير القيمة لاحقاً و const لا يسمح",
                        "const يُستخدم للنصوص فقط",
                        "لا يوجد أي فرق بينهما"
                    ),
                    correctIndex = 0,
                    explanationAr = "قيمة const يجب أن تكون معروفة تماماً أثناء الترجمة، أما final فتثبت بعد أول إسناد لها وقت التشغيل."
                ),
                LevelQuizQuestion(
                    id = "qb_2",
                    questionAr = "ما ناتج تنفيذ الكود التالي مع Null Safety؟",
                    codeSnippet = "String? nickname;\nprint(nickname ?? 'طالب رواج');",
                    options = listOf(
                        "يحدث خطأ وقت التشغيل NullPointerException",
                        "يطبع null",
                        "يطبع طالب رواج",
                        "لا يقبل المترجم هذا الكود"
                    ),
                    correctIndex = 2,
                    explanationAr = "المعامل ?? يرجع القيمة البديلة على اليمين لأن nickname قيمته null."
                ),
                LevelQuizQuestion(
                    id = "qb_3",
                    questionAr = "أي بنية بيانات تضمن عدم تكرار العناصر وتسرّع فحص الانتماء؟",
                    options = listOf("List<String>", "Set<String>", "StringBuffer", "Queue"),
                    correctIndex = 1,
                    explanationAr = "المجموعة Set تخزن قيماً فريدة وتمنع التكرار تلقائياً."
                ),
                LevelQuizQuestion(
                    id = "qb_4",
                    questionAr = "كيف نجعل المعامل المسمى (Named Parameter) إجبارياً عند استدعاء الدالة؟",
                    codeSnippet = "void createUser({??? String username}) {}",
                    options = listOf(
                        "بإضافة كلمة mandatory",
                        "بإضافة كلمة required قبل النوع",
                        "بوضعه بين قوسين مربعين []",
                        "بجعله static"
                    ),
                    correctIndex = 1,
                    explanationAr = "الكلمة المفتاحية required تلزم المستدعي بتمرير المعامل المسمى دون السماح بتركه."
                )
            )
        ),
        LevelId.INTERMEDIATE to LevelAssessmentQuiz(
            id = "quiz_intermediate",
            levelId = LevelId.INTERMEDIATE,
            titleAr = "الاختبار التقييمي للمستوى المتوسط",
            descriptionAr = "اختبر إتقانك للبرمجة كائنية التوجه OOP والوراثة والـ Mixins ومعالجة الأخطاء.",
            passingScore = 3,
            xpReward = GamificationEngine.XP_PER_LEVEL_QUIZ,
            questions = listOf(
                LevelQuizQuestion(
                    id = "qi_1",
                    questionAr = "كيف نعرّف خاصية خاصة (Private) داخل ملف Dart؟",
                    options = listOf(
                        "بكتابة كلمة private قبل الاسم",
                        "ببدء اسم الخاصية بشرطة سفلية _ مثل _balance",
                        "بوضعها داخل const",
                        "باستخدام الرمز # قبل الاسم"
                    ),
                    correctIndex = 1,
                    explanationAr = "الخصوصية في Dart تكون على مستوى المكتبة/الملف وتُحدد ببدء المعرّف بشرطة سفلية _."
                ),
                LevelQuizQuestion(
                    id = "qi_2",
                    questionAr = "ما فائدة استخدام الكلمة المفتاحية on عند تعريف Mixin؟",
                    codeSnippet = "mixin Flyable on Bird {\n  void fly() => print('يحلق');\n}",
                    options = listOf(
                        "لتقييد استخدام الـ Mixin على الأصناف التي ترث من Bird فقط",
                        "لتحويل الـ Mixin إلى دالة main",
                        "لإنشاء كائن جديد من الـ Mixin مباشرة",
                        "لحذف الدوال الموروثة"
                    ),
                    correctIndex = 0,
                    explanationAr = "العبارة on Bird تضمن أن الأصناف التي تستخدم Flyable ترث من Bird وتستفيد من خصائصه."
                ),
                LevelQuizQuestion(
                    id = "qi_3",
                    questionAr = "متى يفضل استخدام on ExceptionType بدلاً من catch فقط؟",
                    options = listOf(
                        "عندما نريد التقاط نوع استثناء محدد ومعالجته بطريقة مخصصة",
                        "عندما نريد إيقاف البرنامج فوراً",
                        "لأن catch لا تعمل مع الدوال",
                        "لإلغاء الحاجة إلى try"
                    ),
                    correctIndex = 0,
                    explanationAr = "الكلمة on تحدد نوع الاستثناء بدقة مثل on FormatException لتقديم معالجة مناسبة."
                ),
                LevelQuizQuestion(
                    id = "qi_4",
                    questionAr = "ماذا يتيح الـ Factory Constructor في Dart؟",
                    options = listOf(
                        "إرجاع كائن مخزن مسبقاً (Cache) أو صنف فرعي بدلاً من إنشاء كائن جديد دائماً",
                        "تنفيذ الكود بدون main()",
                        "تغيير نوع المتغير أثناء التشغيل",
                        "منع إنشاء أي دوال داخل الصنف"
                    ),
                    correctIndex = 0,
                    explanationAr = "منشئ factory يتيح مرونة إرجاع نسخة جاهزة (Singleton/Cache) أو صنف فرعي مطابق للواجهة."
                )
            )
        ),
        LevelId.ADVANCED to LevelAssessmentQuiz(
            id = "quiz_advanced",
            levelId = LevelId.ADVANCED,
            titleAr = "الاختبار التقييمي للمستوى المتقدم",
            descriptionAr = "اختبر مهارتك في Futures و Streams و Isolates والمعمارية النظيفة.",
            passingScore = 3,
            xpReward = GamificationEngine.XP_PER_LEVEL_QUIZ,
            questions = listOf(
                LevelQuizQuestion(
                    id = "qa_1",
                    questionAr = "ماذا يرجع التعبير التالي في Dart؟",
                    codeSnippet = "Future<int> load() async => 42;",
                    options = listOf(
                        "يرجع int مباشر بدون تغليف",
                        "يرجع Future<int> تكتمل قيمته بـ 42",
                        "يرجع Stream<int>",
                        "يتسبب في خطأ ترجمة"
                    ),
                    correctIndex = 1,
                    explanationAr = "أي دالة موسومة بـ async تغلف القيمة المرجعة تلقائياً داخل Future من نفس النوع."
                ),
                LevelQuizQuestion(
                    id = "qa_2",
                    questionAr = "في أي طابور تُنفذ المهام المُجدولة عبر scheduleMicrotask قبل غيرها؟",
                    options = listOf(
                        "بعد تفريغ Event Queue بالكامل",
                        "في Microtask Queue الذي يُفرغ قبل معالجة أي حدث جديد من Event Queue",
                        "في Isolate منفصل تلقائياً",
                        "لا تُنفذ إلا عند إغلاق التطبيق"
                    ),
                    correctIndex = 1,
                    explanationAr = "حلقة الأحداث تعطي الأولوية لتفريغ Microtask Queue بالكامل قبل سحب الحدث التالي من Event Queue."
                ),
                LevelQuizQuestion(
                    id = "qa_3",
                    questionAr = "كيف ننشئ Stream يطلق قيماً متتالية بطريقة مبسطة داخل دالة؟",
                    options = listOf(
                        "باستخدام async* مع yield",
                        "باستخدام sync مع return فقط",
                        "باستخدام Future.wait",
                        "باستخدام late final"
                    ),
                    correctIndex = 0,
                    explanationAr = "المولد غير المتزامن async* يسمح بإطلاق سلسلة قيم متتابعة عبر yield."
                ),
                LevelQuizQuestion(
                    id = "qa_4",
                    questionAr = "لماذا نستخدم Isolate.run() عند فك تشفير ملف JSON ضخم جداً؟",
                    options = listOf(
                        "لتنفيذ المعالجة الثقيلة في ذاكرة معزولة دون تجميد واجهة المستخدم",
                        "لتقليل استهلاك البيانات عبر الإنترنت",
                        "لتخزين JSON في ملفات XML",
                        "لأن dart:convert لا يعمل إلا داخل Isolate"
                    ),
                    correctIndex = 0,
                    explanationAr = "نقل العمليات الثقيلة على المعالج إلى Isolate منفصل يحافظ على سلاسة 60/120 إطاراً في الواجهة."
                )
            )
        )
    )

    val dailyChallenges: List<DailyChallenge> = listOf(
        DailyChallenge(
            id = "dc_null_chain",
            titleAr = "تحدي سلسلة Null Safety",
            levelId = LevelId.BEGINNER,
            difficultyAr = "سهل",
            xpReward = 50,
            promptAr = "ما المخرج الدقيق عند تشغيل برنامج Dart التالي؟",
            codeSnippet = """
void main() {
  String? city;
  final label = city?.toUpperCase() ?? 'صنعاء';
  print('${'$'}label - ${'$'}{city?.length ?? 0}');
}
""".trimIndent(),
            hintAr = "المعامل ?. يرجع null إذا كان المتغير null ولا يستدعي الدالة التي تليه.",
            options = listOf(
                "صنعاء - 0",
                "null - 0",
                "صنعاء - 5",
                "خطأ وقت التشغيل"
            ),
            correctIndex = 0,
            explanationAr = "بما أن city تساوي null، يرجع التعبير الأول 'صنعاء'، ويرجع city?.length القيمة null التي تتحول عبر ?? إلى 0."
        ),
        DailyChallenge(
            id = "dc_list_where_map",
            titleAr = "تحدي تصفية وتحويل القوائم",
            levelId = LevelId.BEGINNER,
            difficultyAr = "سهل",
            xpReward = 50,
            promptAr = "ما القيمة النهائية التي يطبعها الكود التالي؟",
            codeSnippet = """
void main() {
  final scores = [40, 85, 92, 55];
  final passed = scores.where((s) => s >= 60).map((s) => s + 5).toList();
  print(passed);
}
""".trimIndent(),
            hintAr = "الدالة where تصفي العناصر أولاً ثم تقوم map بإضافة 5 لكل عنصر مقبول.",
            options = listOf(
                "[45, 90, 97, 60]",
                "[90, 97]",
                "[85, 92]",
                "[60, 90, 97]"
            ),
            correctIndex = 1,
            explanationAr = "الأرقام >= 60 هي 85 و 92 فقط، وبعد إضافة 5 تصبح النتيجة [90, 97]."
        ),
        DailyChallenge(
            id = "dc_cascade_operator",
            titleAr = "تحدي معامل التتابع (Cascade ..)",
            levelId = LevelId.INTERMEDIATE,
            difficultyAr = "متوسط",
            xpReward = 60,
            promptAr = "ماذا سيطبع البرنامج عند استخدام معامل التتابع (..)؟",
            codeSnippet = """
class Builder {
  String text = '';
  void add(String part) => text += part;
}

void main() {
  final b = Builder()
    ..add('Dart ')
    ..add('Pro');
  print(b.text);
}
""".trimIndent(),
            hintAr = "المعامل .. ينفذ الدالة ثم يرجع نفس الكائن الأصلي Builder لمتابعة السلسلة.",
            options = listOf(
                "Pro",
                "Dart Pro",
                "null",
                "خطأ لأن add ترجع void"
            ),
            correctIndex = 1,
            explanationAr = "معامل التتابع .. يسمح باستدعاء عدة دوال متتابعة على نفس الكائن حتى لو كان إرجاعها void."
        ),
        DailyChallenge(
            id = "dc_mixin_order",
            titleAr = "تحدي أولوية الـ Mixins",
            levelId = LevelId.INTERMEDIATE,
            difficultyAr = "متوسط",
            xpReward = 65,
            promptAr = "عند تطبيق أكثر من Mixin بنفس اسم الدالة، أي نسخة تُنفذ؟",
            codeSnippet = """
mixin A { String tag() => 'A'; }
mixin B { String tag() => 'B'; }
class Service with A, B {}

void main() {
  print(Service().tag());
}
""".trimIndent(),
            hintAr = "تُطبق الـ Mixins بالترتيب من اليسار إلى اليمين، والأخير يغلب في حال التطابق.",
            options = listOf("A", "B", "AB", "خطأ تعارض أسماء"),
            correctIndex = 1,
            explanationAr = "في Dart آخر Mixin في القائمة (B) يتجاوز الدوال المطابقة في الـ Mixins السابقة له."
        ),
        DailyChallenge(
            id = "dc_async_order",
            titleAr = "تحدي ترتيب تنفيذ Event Loop",
            levelId = LevelId.ADVANCED,
            difficultyAr = "متقدم",
            xpReward = 75,
            promptAr = "ما الترتيب الصحيح للطباعة في الكود التالي؟",
            codeSnippet = """
import 'dart:async';

void main() {
  print('1');
  Future(() => print('2'));
  scheduleMicrotask(() => print('3'));
  print('4');
}
""".trimIndent(),
            hintAr = "تذكر: المتزامن أولاً، ثم Microtask، ثم Event Queue (Future).",
            options = listOf(
                "1, 2, 3, 4",
                "1, 4, 2, 3",
                "1, 4, 3, 2",
                "3, 1, 4, 2"
            ),
            correctIndex = 2,
            explanationAr = "يُطبع المتزامن (1 ثم 4)، ثم يُفرغ Microtask Queue (3)، وأخيراً Event Queue (2)."
        ),
        DailyChallenge(
            id = "dc_stream_filter",
            titleAr = "تحدي تحويل التدفقات (Streams)",
            levelId = LevelId.ADVANCED,
            difficultyAr = "متقدم",
            xpReward = 75,
            promptAr = "ما مجموع القيم التي يطبعها التدفق التالي؟",
            codeSnippet = """
Stream<int> nums() async* {
  for (var i = 1; i <= 4; i++) {
    yield i;
  }
}

Future<void> main() async {
  final evens = await nums().where((n) => n.isEven).toList();
  print(evens);
}
""".trimIndent(),
            hintAr = "isEven تكون صحيحة للأرقام الزوجية فقط بين 1 و 4.",
            options = listOf("[1, 3]", "[2, 4]", "[1, 2, 3, 4]", "[4]"),
            correctIndex = 1,
            explanationAr = "التدفق يصفي القيم الزوجية 2 و 4 ثم يجمعها في قائمة عبر toList()."
        ),
        DailyChallenge(
            id = "dc_late_final",
            titleAr = "تحدي تهيئة المتغيرات (late final)",
            levelId = LevelId.BEGINNER,
            difficultyAr = "متوسط",
            xpReward = 55,
            promptAr = "ماذا يحدث عند إسناد قيمة جديدة لمتغير late final بعد تهيئته؟",
            codeSnippet = """
void main() {
  late final String course;
  course = 'Rawaj Dart';
  course = 'Flutter';
  print(course);
}
""".trimIndent(),
            hintAr = "الكلمة late تؤجل التهيئة فقط، لكن final تظل تمنع إعادة الإسناد.",
            options = listOf(
                "يطبع Flutter",
                "يطبع Rawaj Dart",
                "لا يقبل المترجم إعادة الإسناد للمتغير final",
                "يطبع null"
            ),
            correctIndex = 2,
            explanationAr = "المتغير late final يُسند مرة واحدة فقط، ومحاولة إسناده مرة ثانية تسبب خطأ ترجمة أو وقت تشغيل."
        )
    )

    fun challengeForDay(
        epochDay: Long = StreakCalculator.localEpochDay(),
        challenges: List<DailyChallenge> = dailyChallenges
    ): DailyChallenge {
        val pool = challenges.ifEmpty { dailyChallenges }
        val size = pool.size
        val index = ((epochDay % size) + size).toInt() % size
        return pool[index]
    }
}
