package com.example.data.curriculum

internal val ktBeginnerLessonsPart2: List<DartLesson> = listOf(
    DartLesson(
        id = "kt_b5",
        levelId = LevelId.BEGINNER,
        orderInLevel = 5,
        title = "المجموعات في Kotlin: القوائم والمجموعات والخرائط (Collections Mastery)",
        subtitle = "الفصل بين Read-Only و Mutable، دوال map/filter/groupBy/associateBy، وبناة buildList",
        durationMinutes = 24,
        coreConcept = "تفصل Kotlin بوضوح على مستوى الواجهات بين المجموعات للقراءة فقط (List, Set, Map) والقابلة للتعديل (MutableList, MutableSet, MutableMap)، مع مكتبة قياسية غنية جداً لتحويل البيانات بسطور قليلة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "القراءة فقط (Read-Only) مقابل القابلة للتعديل (Mutable)",
                explanation = "تُرجع listOf() و setOf() و mapOf() واجهات للقراءة فقط تحمي بياناتك من التعديل العرضي في الشاشات الأخرى. وعند الحاجة لتجميع عناصر داخلياً ثم إرجاعها غير قابلة للتعديل، استخدم buildList { add(...) } أو buildMap { put(...) }.",
                tip = "عرّف الحقول المكشوفة في ViewModel و UI State دائماً كـ List<T> وليس MutableList<T> لضمان استقرار Compose."
            ),
            DeepDiveSection(
                title = "دوال التصفية والتحويل الآمنة ضد null",
                explanation = "بجانب filter و map و flatMap، توفر Kotlin دوال ذهبية مثل filterNotNull() و mapNotNull { it.toIntOrNull() } التي تحوّل العناصر وتستبعد القيم null في خطوة واحدة نظيفة.",
                tip = "تجنب التعديل على MutableList أثناء المرور عليها داخل حلقة؛ استخدم filter أو removeAll { condition }."
            ),
            DeepDiveSection(
                title = "التصنيف والفهرسة السريعة (groupBy, associateBy, partition)",
                explanation = "تُجمّع groupBy { it.level } العناصر في Map<Level, List<Item>>، وتحوّل associateBy { it.id } القائمة إلى خريطة بحث فوري O(1) بالمعرّف، بينما تقسم partition { it.passed } القائمة إلى زوجين (ناجحون، راسبون) في تمريرة واحدة.",
                tip = "عند البحث المتكرر بالمعرّف داخل قائمة كبيرة، حوّلها مرة واحدة بـ associateBy { it.id } بدلاً من تكرار firstOrNull."
            ),
            DeepDiveSection(
                title = "الاختزال والبحث والفرز (fold, sumOf, sortedByDescending, firstOrNull)",
                explanation = "استخدم firstOrNull() بدلاً من first() لتفادي NoSuchElementException مع القوائم الفارغة. واستخدم sumOf { it.hours } للحسابات المباشرة، و fold(initial) { acc, item -> ... } للتجميع الآمن حتى مع القوائم الفارغة.",
                tip = "تذكّر أن sortedBy تعيد قائمة جديدة ولا تعدّل القائمة الأصلية، على عكس sortBy على MutableList."
            )
        ),
        codeExample = """
data class CourseItem(val id: String, val track: String, val hours: Int)

fun main() {
    val catalog = listOf(
        CourseItem("k1", "Kotlin", 12),
        CourseItem("k2", "Kotlin", 18),
        CourseItem("c1", "Compose", 20)
    )

    val byTrack = catalog.groupBy { it.track }
    val byId = catalog.associateBy { it.id }
    val totalKotlinHours = byTrack["Kotlin"].orEmpty().sumOf { it.hours }
    val topCourse = catalog.maxByOrNull { it.hours }

    println("ساعات Kotlin: ${'$'}totalKotlinHours | الأطول: ${'$'}{topCourse?.id} | بحث k2: ${'$'}{byId["k2"]?.hours}")
}
        """.trimIndent(),
        expectedOutput = "ساعات Kotlin: 30 | الأطول: c1 | بحث k2: 18",
        quiz = LessonQuiz(
            question = "أي دالة تحوّل List<Student> إلى Map<String, Student> للبحث الفوري بمعرّف الطالب student.id؟",
            options = listOf(
                "students.associateBy { it.id }",
                "students.groupBy { it.id }",
                "students.partition { it.id }",
                "students.filterNotNull()"
            ),
            correctIndex = 0,
            explanationAr = "associateBy تنشئ Map يربط كل مفتاح بالعنصر المقابل مباشرة، بينما groupBy تربط المفتاح بقائمة List من العناصر."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_b6",
        levelId = LevelId.BEGINNER,
        orderInLevel = 6,
        title = "البرمجة الوظيفية والتعابير اللامدا والتسلسلات (Lambdas, Inline & Sequence)",
        subtitle = "صياغة اللامدا و Trailing Lambda، الدوال السطرية inline، والمعالجة الكسولة عبر Sequence",
        durationMinutes = 24,
        coreConcept = "الدوال في Kotlin مواطنون من الدرجة الأولى؛ ومع صياغة Trailing Lambda والدوال السطرية inline والتسلسلات الكسولة Sequence يمكنك كتابة كود وظيفي شديد التعبير دون أي تضحية بالأداء أو الذاكرة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "صياغة اللامدا و it و Trailing Lambda Syntax",
                explanation = "عندما يكون آخر معامل للدالة دالةً أخرى، يمكن إخراج اللامدا خارج القوسين مثل items.filter { it.active } — وهو نفس الأسلوب الذي تقوم عليه واجهات Jetpack Compose (Column { Text(...) }). وإذا كان للامدا معامل واحد يُسمى تلقائياً it.",
                tip = "عند تداخل أكثر من لامدا، سمِّ المعاملات صراحةً مثل { student -> ... } بدلاً من الاعتماد على it المربك."
            ),
            DeepDiveSection(
                title = "الدوال ذات الترتيب الأعلى ومراجع الدوال (::)",
                explanation = "يمكن تمرير دالة كمعامل بنوع صريح مثل onResult: (Int) -> Unit أو استخدام مرجع دالة جاهزة عبر :: مثل words.map(String::trim). كما تدعم Kotlin استخدام _ لتجاهل معامل غير مستخدم داخل اللامدا.",
                tip = "لتمرير ردود نداء اختيارية اجعل النوع ((String) -> Unit)? واستدعه بأمان عبر callback?.invoke(msg)."
            ),
            DeepDiveSection(
                title = "الدوال السطرية inline و noinline و crossinline",
                explanation = "تمرير لامدا عادية ينشئ كائن Function في الذاكرة؛ لكن إضافة inline قبل fun تجعل المترجم ينسخ جسم الدالة واللامدا مباشرة في موقع الاستدعاء فتختفي التكلفة تماماً! وتُستخدم noinline إذا أردت تخزين إحدى اللامدات في متغير.",
                tip = "لا تجعل دالة ضخمة inline إلا إذا كانت تستقبل معاملات دالة (Function Parameters) أو نوعاً reified."
            ),
            DeepDiveSection(
                title = "التسلسلات الكسولة Sequence للعمليات المتسلسلة الضخمة",
                explanation = "عمليات List مثل filter ثم map ثم take(5) تنشئ قائمة وسيطة جديدة بعد كل خطوة (Eager). أما تحويلها بـ asSequence() فينفّذ الخطوات عنصراً بعنصر ويتوقف فور الحصول على 5 عناصر فقط (Lazy)!",
                tip = "استخدم List للقوائم الصغيرة (< 1000 عنصر)، واستخدم asSequence() للسلاسل المتعددة على مجموعات كبيرة."
            )
        ),
        codeExample = """
inline fun measureStep(label: String, block: () -> Unit) {
    println("▶ بدء: ${'$'}label")
    block()
    println("✓ انتهاء: ${'$'}label")
}

fun main() {
    measureStep("تحليل كسول بـ Sequence") {
        val firstThree = (1..100_000)
            .asSequence()
            .filter { it % 7 == 0 }
            .map { it * it }
            .take(3)
            .toList()
        println(firstThree)
    }
}
        """.trimIndent(),
        expectedOutput = "▶ بدء: تحليل كسول بـ Sequence\n[49, 196, 441]\n✓ انتهاء: تحليل كسول بـ Sequence",
        quiz = LessonQuiz(
            question = "لماذا يكون استخدام asSequence() أسرع وأقل استهلاكاً للذاكرة عند تنفيذ filter ثم map ثم take(3) على 100 ألف عنصر؟",
            options = listOf(
                "لأنه يعالج العناصر بشكل كسول عنصراً بعنصر ويتوقف فور إيجاد 3 نتائج دون إنشاء قوائم وسيطة",
                "لأنه يشغل الحلقة تلقائياً على 8 خيوط متوازية",
                "لأنه يحذف العناصر غير المطابقة من القائمة الأصلية",
                "لأنه يحول الأرقام إلى نصوص مضغوطة"
            ),
            correctIndex = 0,
            explanationAr = "الـ Sequence يطبق التقييم الكسول (Lazy Evaluation) فلا يعالج العناصر الباقية بعد تحقق take(3)."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_b7",
        levelId = LevelId.BEGINNER,
        orderInLevel = 7,
        title = "الأصناف والخصائص والتغليف والتهيئة المتأخرة (Classes & Properties)",
        subtitle = "Primary Constructor و init، خصائص get/set و private set، معدلات الوصول، و lazy مقابل lateinit",
        durationMinutes = 24,
        coreConcept = "تصمم Kotlin الأصناف بأقل قدر من الكود المكرر عبر المنشئ الأساسي والخصائص المدمجة (Properties) مع تحكم دقيق بالتغليف عبر private set وتهيئة متأخرة آمنة بـ by lazy.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "المنشئ الأساسي Primary Constructor وكتلة init",
                explanation = "تُعرّف خصائص الصنف مباشرة في سطر الرأس class Student(val name: String, var xp: Int = 0). وتُنفّذ كتلة init فور الإنشاء للتحقق عبر require() أو تهيئة الحقول المشتقة بترتيب ظهورها في الصنف.",
                tip = "نادراً ما تحتاج منشئات ثانوية في Kotlin؛ استبدلها غالباً بالمعاملات الافتراضية في المنشئ الأساسي."
            ),
            DeepDiveSection(
                title = "الخصائص المخصصة (get/set و field) وحماية التعديل بـ private set",
                explanation = "تتيح var points: Int = 0 ثم private set قراءة الخاصية من أي مكان بينما يُحصر تعديلها داخل الصنف فقط! وعند كتابة setter مخصص نستخدم المعرّف المحجوز field للإشارة إلى الحقل الخلفي دون استدعاء ذاتي لا نهائي.",
                tip = "استخدم خاصية محسوبة val isPassed: Boolean get() = score >= 60 بدلاً من تخزين قيمة مكررة قد تفقد تزامنها."
            ),
            DeepDiveSection(
                title = "معدلات الوصول الأربعة ودور internal في المشاريع متعددة الوحدات",
                explanation = "الأصناف والدوال public افتراضياً؛ و private يحصرها في الصنف أو الملف؛ و protected للأبناء؛ أما internal فيحصر الرؤية داخل نفس وحدة Gradle (Module) فقط — وهو مثالي لإخفاء تفاصيل التنفيذ في المكتبات.",
                tip = "اجعل تفاصيل التنفيذ internal أو private لتظل الواجهة العامة للوحدة صغيرة ونظيفة."
            ),
            DeepDiveSection(
                title = "التهيئة المتأخرة: by lazy مقابل lateinit var",
                explanation = "تُستخدم val parser by lazy { ... } لإنشاء كائن ثقيل عند أول قراءة فقط وتعمل مع val وتضمن أمان الخيوط افتراضياً. أما lateinit var فتُستخدم لحقول var غير القابلة للعدم وغير البدائية التي تُحقن لاحقاً (مثل أطر الاختبار أو DI) ويمكن فحصها بـ ::prop.isInitialized.",
                tip = "فضّل val مع by lazy أو التمرير عبر المنشئ على lateinit var كلما أمكن لتفادي UninitializedPropertyAccessException."
            )
        ),
        codeExample = """
class StudentWallet(val owner: String, initialXp: Int = 0) {
    var xp: Int = initialXp
        private set

    val level: Int
        get() = (xp / 100) + 1

    val badgeTitle: String by lazy { "بطل مسار ${'$'}owner" }

    init {
        require(initialXp >= 0) { "النقاط لا يمكن أن تكون سالبة" }
    }

    fun award(points: Int) {
        require(points > 0) { "يجب إضافة نقاط موجبة" }
        xp += points
    }
}

fun main() {
    val w = StudentWallet("أحمد", 120)
    w.award(130)
    println("${'$'}{w.badgeTitle} | XP=${'$'}{w.xp} | المستوى=${'$'}{w.level}")
}
        """.trimIndent(),
        expectedOutput = "بطل مسار أحمد | XP=250 | المستوى=3",
        quiz = LessonQuiz(
            question = "ما الفرق الرئيسي بين by lazy و lateinit var في Kotlin؟",
            options = listOf(
                "by lazy تعمل مع val وتُهيئ القيمة تلقائياً عند أول قراءة، بينما lateinit تعمل مع var غير بدائية تُسند يدوياً لاحقاً",
                "by lazy لا تعمل مع النصوص بينما lateinit تعمل مع Int",
                "lateinit أسرع لأنها لا تحتاج إسناداً أبداً",
                "كلاهما يمنعان استخدام الخاصية داخل الصنف"
            ),
            correctIndex = 0,
            explanationAr = "by lazy توفر تهيئة كسولة وآمنة لـ val، أما lateinit var فتؤجل إسناد var غير بدائية وتلقي استثناءً إن قُرئت قبل إسنادها."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_b8",
        levelId = LevelId.BEGINNER,
        orderInLevel = 8,
        title = "الوراثة والواجهات والتركيب بالتفويض (Interfaces & Class Delegation)",
        subtitle = "الأصناف المغلقة final مقابل open، الواجهات ذات التنفيذ الافتراضي، تفويض by، و fun interface",
        durationMinutes = 22,
        coreConcept = "تتبنى Kotlin مبدأ (صمّم للوراثة وإلا امنعها)؛ فكل الأصناف مغلقة final افتراضياً لتشجيع التصميم بالواجهات والتركيب، وتدعم اللغة تفويض الواجهات تلقائياً بكلمة by بسطر واحد!",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الأصناف المغلقة افتراضياً (final) و open و abstract",
                explanation = "لا يمكن وراثة أي صنف أو إعادة تعريف دالة في Kotlin ما لم تُوسم بـ open أو abstract، كما يجب كتابة override صراحةً في الابن لتجنب الإخفاء العرضي للدوال عند تطور الصنف الأب.",
                tip = "استخدم abstract class فقط عندما توجد حالة مشتركة (Fields) بين الأبناء، وإلا فضّل interface دائماً."
            ),
            DeepDiveSection(
                title = "قوة الواجهات (Interfaces) مع التنفيذ الافتراضي",
                explanation = "يمكن للواجهة في Kotlin احتواء دوال ذات تنفيذ افتراضي وخصائص مجردة (دون حقول خلفية)، ويمكن للصنف تنفيذ عدة واجهات معاً؛ وعند تضارب اسم دالة بين واجهتين نحدد المطلوبة عبر super<InterfaceName>.fn().",
                tip = "تصميم واجهات صغيرة متخصصة (Interface Segregation) يسهّل اختبار الكود وتبديل التنفيذ لاحقاً."
            ),
            DeepDiveSection(
                title = "التركيب وتفويض الواجهات التلقائي بكلمة by",
                explanation = "بدلاً من الوراثة الهشة أو كتابة عشرات دوال التمرير اليدوية، يولّد السطر class CachedRepo(private val remote: Repo) : Repo by remote كل دوال الواجهة تلقائياً ويتيح لك إعادة تعريف دالة واحدة فقط!",
                tip = "تفويض الواجهات بـ by هو التطبيق الأمثل لنمط Decorator والتركيب في Kotlin دون كود مكرر."
            ),
            DeepDiveSection(
                title = "الواجهات الوظيفية SAM (fun interface)",
                explanation = "إضافة fun قبل interface لواجهة تحتوي على دالة مجردة واحدة فقط تتيح إنشاءها فوراً بلامدا مختصرة مثل val validator = InputValidator { it.length >= 4 } دون كتابة object : InputValidator.",
                tip = "استخدم fun interface للسياسات القابلة للاستبدال مثل الفلاتر والمدققات ومحولات البيانات."
            )
        ),
        codeExample = """
interface Logger {
    fun log(message: String)
}

class ConsoleLogger : Logger {
    override fun log(message: String) = println("[LOG] ${'$'}message")
}

class PrefixedLogger(
    private val prefix: String,
    private val delegate: Logger
) : Logger by delegate {
    override fun log(message: String) = delegate.log("${'$'}prefix: ${'$'}message")
}

fun interface ScoreFilter {
    fun accept(score: Int): Boolean
}

fun main() {
    val logger = PrefixedLogger("Kotlin", ConsoleLogger())
    val passing = ScoreFilter { it >= 60 }
    logger.log("ناجح؟ ${'$'}{passing.accept(85)}")
}
        """.trimIndent(),
        expectedOutput = "[LOG] Kotlin: ناجح؟ true",
        quiz = LessonQuiz(
            question = "ماذا يفعل التعبير class SecureRepo(val base: Repo) : Repo by base في Kotlin؟",
            options = listOf(
                "يفوّض تلقائياً جميع دوال واجهة Repo إلى الكائن base مع إمكانية إعادة تعريف ما نحتاج فقط",
                "يجعل الصنف base يرث من SecureRepo",
                "يحذف جميع دوال واجهة Repo",
                "ينشئ نسخة ثابتة Singleton من Repo"
            ),
            correctIndex = 0,
            explanationAr = "ميزة Class Delegation عبر by تطبق مبدأ التركيب (Composition) وتولّد دوال التمرير آلياً وقت الترجمة."
        ),
        track = DiplomaTrack.KOTLIN
    )
)
