package com.example.data.curriculum

object KotlinCurriculum {

    val lessonsByLevel: Map<LevelId, List<DartLesson>> = mapOf(
        LevelId.BEGINNER to (ktBeginnerLessonsPart1 + ktBeginnerLessonsPart2),
        LevelId.INTERMEDIATE to (ktIntermediateLessonsPart1 + ktIntermediateLessonsPart2),
        LevelId.ADVANCED to (ktAdvancedLessonsPart1 + ktAdvancedLessonsPart2)
    )

    val levelProjects: Map<LevelId, PracticalProjectSpec> = mapOf(
        LevelId.BEGINNER to PracticalProjectSpec(
            id = "kt_proj_beginner",
            levelId = LevelId.BEGINNER,
            title = "مشروع المبتدئ: محرك تقييم وتصنيف الطلاب الآمن ضد null بـ Kotlin",
            summary = "ابنِ برنامج Kotlin متكاملاً يعالج سجلات الطلاب باستخدام val و Null Safety (?. و ?:)، وتعبير when والنطاقات، ودوال المجموعات (groupBy/associateBy/sumOf)، وصنف بـ private set و by lazy وتفويض واجهة بـ by.",
            requirements = listOf(
                "تعريف دالة fun main() مع معالجة آمنة للقيم القابلة للعدم String? عبر ?. و ?: و toIntOrNull()",
                "تصنيف الدرجات باستخدام تعبير when مع النطاقات (in 90..100) والتحقق الدفاعي عبر require()",
                "تحليل قائمة طلاب عبر filter و groupBy و associateBy و asSequence() دون تعديل القائمة الأصلية",
                "إنشاء صنف StudentWallet يحمي الرصيد بـ private set ويستخدم by lazy لخاصية مشتقة",
                "تعريف واجهة Logger وتطبيق التركيب بتفويض الواجهة عبر by مع طباعة التقرير بـ println"
            ),
            starterCode = "fun main() {\n    val nickname: String? = null\n    // ابنِ محرك تقييم وتصنيف الطلاب الآمن هنا\n}",
            expectedOutput = "تقرير كامل للطلاب الآمن ضد null مع التقييمات والمجاميع",
            track = DiplomaTrack.KOTLIN
        ),
        LevelId.INTERMEDIATE to PracticalProjectSpec(
            id = "kt_proj_intermediate",
            levelId = LevelId.INTERMEDIATE,
            title = "مشروع المتوسط: محرك حالات ونمذجة نطاق متقدم (Sealed, Generics & DSL)",
            summary = "صمّم طبقة نطاق نظيفة تجمع data class و @JvmInline value class و sealed interface مع when الشاملة، وغلاف عام ApiResult<out T>، ودوال امتداد/نطاق (apply/also/let)، وإدارة أخطاء بـ Result ومُنشئ DSL بـ @DslMarker.",
            requirements = listOf(
                "تعريف @JvmInline value class للمعرّف و data class للبيانات و sealed interface للحالات مع data object",
                "بناء غلاف عام ApiResult<out T> ودالة امتداد inline fun <reified T> أو mapSuccess",
                "كتابة دالة امتداد على String واستخدام دوال النطاق (apply/also/let) و enum class مع entries",
                "تطبيق تحميل عامل operator fun plus أو invoke ومعالجة أخطاء بـ Result<T> و fold()",
                "بناء DSL مصغّر باستخدام Lambda with Receiver و @DslMarker وطباعة الناتج بـ println"
            ),
            starterCode = "data class LessonItem(val title: String, val hours: Int)\n// أضف value class و sealed interface و ApiResult<out T> و DSL هنا\n",
            expectedOutput = "طبقة نطاق Kotlin احترافية شاملة للأنواع والحالات والأخطاء والـ DSL",
            track = DiplomaTrack.KOTLIN
        ),
        LevelId.ADVANCED to PracticalProjectSpec(
            id = "kt_proj_advanced",
            levelId = LevelId.ADVANCED,
            title = "مشروع المتقدم: محرك تزامن وحالة تفاعلية بـ Coroutines و Flow و UDF",
            summary = "ابنِ مستودع بيانات غير متزامن ووحدة تحكم حالة (Controller/ViewModel) تعتمد على suspend و supervisorScope و Flow/combine و StateFlow.update و Mutex مع واجهة Fake جاهزة لاختبارات runTest.",
            requirements = listOf(
                "تعريف واجهة Repository بدوال suspend تستخدم withContext(Dispatchers.IO) وتعيد Result<T> مع إعادة رمي CancellationException",
                "تنفيذ عمليات متوازية آمنة داخل coroutineScope أو supervisorScope مع withTimeoutOrNull و ensureActive()",
                "بناء تدفق بارد Flow مع combine و distinctUntilChanged و catch و flowOn(Dispatchers.IO)",
                "إدارة حالة الواجهة عبر StateFlow بـ sealed interface وتحديث ذري عبر _state.update { } مع Mutex.withLock",
                "توفير FakeRepository محقون عبر المنشئ (Constructor Injection) لتمكين اختبارات وحدة فورية"
            ),
            starterCode = "interface CourseRepository {\n    suspend fun loadCourses(): Result<List<String>>\n}\n// ابنِ محرك Coroutines و Flow و StateFlow والـ Fake هنا\n",
            expectedOutput = "معمارية تزامن وحالة تفاعلية جاهزة لربطها مع Jetpack Compose و runTest",
            track = DiplomaTrack.KOTLIN
        )
    )

    val diplomaCapstone = PracticalProjectSpec(
        id = "kt_proj_capstone",
        levelId = null,
        title = "مشروع التخرج: معمارية تطبيق أندرويد إنتاجية متكاملة بـ Kotlin 2.x (UDF + Flow + KMP-Ready)",
        summary = "ادمج جميع مهارات دبلوم Kotlin المكثف (24 درساً): Null Safety و value class، نمذجة النطاق بـ data/sealed و enum.entries، دوال الامتداد و DSL، تحويل DTO بـ kotlinx.serialization، التزامن المنظم بـ Coroutines و supervisorScope، تدفقات Flow/StateFlow/Mutex، ومعمارية MVVM/UDF قابلة للاختبار بـ Fakes و runTest.",
        requirements = listOf(
            "طبقة Domain خالية من android.*: value class و data class و sealed interface (UiState/Action) و DomainError",
            "طبقة Data: تحويل DTO إلى Domain مع Result<T> وإعادة رمي CancellationException ومستودع بحقن اعتماديات",
            "طبقة التزامن: suspend + async/supervisorScope + Flow (combine/flatMapLatest/flowOn) + StateFlow.update + Mutex",
            "أداء وجودة: تجنب !! و GlobalScope، استخدام IntArray/Sequence عند الحاجة، و @JvmOverloads/DSL نظيف",
            "قابلية الاختبار: FakeRepository محقون بالمنشئ وتغطية حالات التحميل والنجاح والفشل والمدخلات الحدية"
        ),
        starterCode = "// مشروع التخرج الشامل لدبلوم Kotlin 2.x الحديث\ndata class Student(val id: String, val name: String, val track: String)\n// ابنِ معمارية النطاق والمستودع و Flow و StateFlow والاختبار هنا\n",
        expectedOutput = "نموذج معماري إنتاجي نظيف بـ Kotlin 2.x جاهز لـ Jetpack Compose و KMP",
        track = DiplomaTrack.KOTLIN
    )

    val levelQuizzes: Map<LevelId, LevelAssessmentQuiz> = mapOf(
        LevelId.BEGINNER to LevelAssessmentQuiz(
            id = "quiz_kt_beginner",
            levelId = LevelId.BEGINNER,
            titleAr = "اختبار مستوى Kotlin المبتدئ",
            descriptionAr = "اختبار شامل لـ Null Safety والأنواع و when والنطاقات والدوال والمجموعات واللامدا والأصناف والواجهات",
            xpReward = 180,
            passingScore = 4,
            questions = listOf(
                LevelQuizQuestion(
                    id = "kq_b1",
                    questionAr = "اكتب دالة fun main() تعرّف متغيراً قابلاً للعدم String? وتستخدم ?. و ?: مع println.",
                    codeSnippet = "fun main() { val x: String? = null; println(x?.trim() ?: \"Kotlin\") }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الجمع بين الاستدعاء الآمن ?. ومعامل إلفيس ?: يحمي التطبيق من NullPointerException.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "kq_b2",
                    questionAr = "اكتب دالة تستخدم toIntOrNull() وتعبير when مع النطاقات (in 90..100) والنصوص الخام أو القوالب النصية.",
                    codeSnippet = "fun grade(raw: String) = when (raw.toIntOrNull() ?: -1) { in 90..100 -> \"امتياز\" else -> \"مقبول\" }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "toIntOrNull() تمنع استثناءات التحويل و when كتعبير تعيد النتيجة مباشرة بوضوح.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "kq_b3",
                    questionAr = "عرّف دالة بمعاملات افتراضية واستدعها بالمعاملات المسماة (Named Arguments) مع التحقق الدفاعي عبر require().",
                    codeSnippet = "fun price(base: Double, tax: Double = 0.15): Double { require(base >= 0); return base * (1 + tax) }\nfun main() { println(price(base = 100.0)) }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "المعاملات الافتراضية والمسماة مع require() تختصر الـ Overloads وتحمي عقود الدالة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "kq_b4",
                    questionAr = "عالج قائمة عناصر باستخدام filter و map و groupBy أو associateBy واطبع النتيجة بـ println.",
                    codeSnippet = "fun main() { val nums = listOf(1, 2, 3, 4); println(nums.filter { it % 2 == 0 }.map { it * 10 }) }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "عمليات المجموعات الوظيفية في Kotlin تصريحية ونقية وتحافظ على القائمة الأصلية سليمة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "kq_b5",
                    questionAr = "اكتب دالة inline تستقبل لامدا أو استخدم asSequence() لتصفية وتحويل نطاق أرقام وأخذ أول 3 نتائج.",
                    codeSnippet = "fun main() { val top = (1..1000).asSequence().filter { it % 5 == 0 }.take(3).toList(); println(top) }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "asSequence() تنفّذ السلسلة كسولاً دون إنشاء قوائم وسيطة وتتوقف فور تحقق take(3).",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "kq_b6",
                    questionAr = "أنشئ صنفاً يستخدم private set و by lazy، أو واجهة Interface مع تفويضها تلقائياً بكلمة by.",
                    codeSnippet = "interface Log { fun say(m: String) }\nclass StdLog : Log { override fun say(m: String) = println(m) }\nclass Wrap(l: Log) : Log by l",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "التغليف بـ private set وتفويض الواجهات بـ by من أبرز ركائز التصميم النظيف في Kotlin.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.KOTLIN
        ),
        LevelId.INTERMEDIATE to LevelAssessmentQuiz(
            id = "quiz_kt_intermediate",
            levelId = LevelId.INTERMEDIATE,
            titleAr = "اختبار مستوى Kotlin المتوسط",
            descriptionAr = "اختبار مكثف لـ Data/Sealed/Value Classes ودوال الامتداد والنطاق والـ Generics والتفويض و Result و DSL",
            xpReward = 220,
            passingScore = 4,
            questions = listOf(
                LevelQuizQuestion(
                    id = "kq_i1",
                    questionAr = "عرّف data class و sealed interface مع data object ودالة تستخدم تعبير when الشامل (بدون else).",
                    codeSnippet = "data class User(val name: String)\nsealed interface Ui { data object Loading : Ui; data class Ready(val u: User) : Ui }\nfun show(s: Ui) = when (s) { Ui.Loading -> \"...\" is Ui.Ready -> s.u.name }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الجمع بين data class و sealed interface و when الشاملة يمنع نسيان حالات الواجهة وقت الترجمة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "kq_i2",
                    questionAr = "اكتب دالة امتداد (Extension Function) على String واستخدم دالتي نطاق مثل apply و also أو ?.let.",
                    codeSnippet = "fun String.badge() = \"[${'$'}{trim()}]\"\nfun main() { val s: String? = \" Kotlin \"; s?.let { println(it.badge()) } }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "دوال الامتداد توسّع الأصناف دون وراثة، ودوال النطاق تنظّم التهيئة والتحويل الآمن.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "kq_i3",
                    questionAr = "أنشئ enum class يحتوي على خصائص و companion object يستخدم entries.firstOrNull للبحث الآمن.",
                    codeSnippet = "enum class Level(val id: String) { B(\"b\"), A(\"a\"); companion object { fun of(id: String) = entries.firstOrNull { it.id == id } ?: B } }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "استخدام entries.firstOrNull هو الأسلوب الحديث والآمن والأسرع للبحث في التعدادات.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "kq_i4",
                    questionAr = "عرّف واجهة عامة متباينة sealed interface ApiResult<out T> أو دالة inline fun <reified T> تفحص is T.",
                    codeSnippet = "sealed interface ApiResult<out T> { data class Ok<T>(val v: T) : ApiResult<T>; data object Err : ApiResult<Nothing> }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "استخدام out T مع Nothing يجعل نوع الخطأ متوافقاً مع أي نوع نتيجة ApiResult<T>.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "kq_i5",
                    questionAr = "طبّق تحميل عامل operator fun plus (أو invoke) ودالة وسيطية infix fun، واطبع النتيجة.",
                    codeSnippet = "data class Pt(val x: Int) { operator fun plus(o: Pt) = Pt(x + o.x) }\nfun main() { println(Pt(3) + Pt(4)) }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "تحميل العوامل المنضبط يمنح الكائنات الرياضية والمالية صياغة واضحة وطبيعية.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "kq_i6",
                    questionAr = "اكتب دالة تعيد Result<Int> مع fold()، أو دالة DSL تستقبل Lambda with Receiver مثل Builder.() -> Unit.",
                    codeSnippet = "fun parse(s: String): Result<Int> = runCatching { s.toInt() }\nfun main() { println(parse(\"42\").fold({ it }, { 0 })) }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "النوع Result<T> مع fold و Lambda with Receiver يبنيان كود Kotlin وظيفياً وأنيقاً.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.KOTLIN
        ),
        LevelId.ADVANCED to LevelAssessmentQuiz(
            id = "quiz_kt_advanced",
            levelId = LevelId.ADVANCED,
            titleAr = "اختبار مستوى Kotlin المتقدم",
            descriptionAr = "اختبار متعمق لـ Coroutines والتزامن المنظم والإلغاء و Flow و StateFlow و UDF والأداء والاختبارات",
            xpReward = 260,
            passingScore = 4,
            questions = listOf(
                LevelQuizQuestion(
                    id = "kq_a1",
                    questionAr = "اكتب دالة suspend تستخدم withContext(Dispatchers.IO) أو coroutineScope مع async/await لجلب نتيجتين بالتوازي.",
                    codeSnippet = "suspend fun fetch() = withContext(Dispatchers.IO) { \"OK\" }\nfun main() { println(\"Coroutines\") }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "جعل دوال suspend آمنة عبر withContext(Dispatchers.IO) مع async بالتوازي يضاعف الأداء.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "kq_a2",
                    questionAr = "اكتب كتلة داخل supervisorScope تستخدم withTimeoutOrNull وتعيد رمي CancellationException داخل catch.",
                    codeSnippet = "suspend fun safeRun(block: suspend () -> String): Result<String> = try { Result.success(block()) } catch (c: CancellationException) { throw c } catch (e: Exception) { Result.failure(e) }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "إعادة رمي CancellationException واستخدام supervisorScope يحفظان استقرار التزامن المنظم.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "kq_a3",
                    questionAr = "ابنِ تدفقاً بارداً flow { emit(...) } يطبق map و catch و flowOn(Dispatchers.IO) أو combine بين تدفقين.",
                    codeSnippet = "fun stream() = flow { emit(\"Kotlin\") }.map { it.uppercase() }.catch { emit(\"\") }.flowOn(Dispatchers.IO)",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "تغيير السياق بـ flowOn ومعالجة الأخطاء بـ catch هما النمط القياسي في Kotlin Flow.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "kq_a4",
                    questionAr = "عرّف MutableStateFlow خاصاً و StateFlow عاماً عبر asStateFlow()، وحدّث حالته ذرياً باستخدام .update { it.copy(...) }.",
                    codeSnippet = "data class S(val n: Int = 0)\nclass VM { private val _s = MutableStateFlow(S()); val s = _s.asStateFlow(); fun inc() = _s.update { it.copy(n = it.n + 1) } }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "التحديث الذري عبر update { } يمنع سباقات البيانات عند تعديل StateFlow من عدة كوروتينات.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "kq_a5",
                    questionAr = "صمّم نموذج UDF بـ sealed interface UiState و sealed interface UiAction ودالة reducer نقية تعيد الحالة الجديدة.",
                    codeSnippet = "sealed interface UiState { data object Loading : UiState; data class Data(val v: Int) : UiState }\nfun next(s: UiState) = UiState.Data(1)",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "التدفق أحادي الاتجاه UDF يجعل تغيّر حالة الشاشة حتمياً وسهل الاختبار والتتبع.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "kq_a6",
                    questionAr = "اكتب واجهة مستودع Repository وتنفيذاً مزيفاً FakeRepository محقوناً في المنشئ لتمكين اختبارات وحدة سريعة بدون شبكة.",
                    codeSnippet = "interface Repo { suspend fun load(): Int }\nclass FakeRepo(val v: Int) : Repo { override suspend fun load() = v }\nclass Service(private val r: Repo) { suspend fun run() = r.load() }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "حقن الاعتماديات عبر المنشئ مع Fake يتيح اختبار المنطق والكوروتينات في ملي ثوانٍ.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.KOTLIN
        )
    )
}
