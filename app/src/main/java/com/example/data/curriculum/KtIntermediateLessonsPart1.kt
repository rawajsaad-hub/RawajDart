package com.example.data.curriculum

internal val ktIntermediateLessonsPart1: List<DartLesson> = listOf(
    DartLesson(
        id = "kt_i1",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 1,
        title = "Data Classes و Sealed Hierarchies و Value Classes (Domain Modeling)",
        subtitle = "توليد copy/equals تلقائياً، نمذجة حالات الواجهة بـ sealed interface و when الشاملة، و @JvmInline value class",
        durationMinutes = 24,
        coreConcept = "توفّر Kotlin أقوى أدوات نمذجة البيانات والحالات في العالم الحديث: data class للنماذج غير القابلة للتعديل، و sealed interface لحصر جميع الحالات الممكنة وقت الترجمة، و value class لأمان الأنواع دون تكلفة ذاكرة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تشريح data class والتحديث غير القابل للتعديل عبر copy()",
                explanation = "يولّد المترجم لأي data class دوال equals و hashCode و toString و copy و component1..N (للتفكيك val (title, hours) = course) اعتماداً على خصائص المنشئ الأساسي فقط؛ وتُعد copy() أساس تحديث حالة الواجهة في Compose و MVI.",
                tip = "اجعل جميع خصائص data class من نوع val واستخدم قوائم List غير قابلة للتعديل حتى تبقى hashCode ثابتة دائماً."
            ),
            DeepDiveSection(
                title = "حصر الحالات بـ sealed interface و data object",
                explanation = "تُقيّد sealed interface جميع التنفيذات الممكنة داخل نفس الوحدة البرمجية، وتمثل الحالات التي لا تحمل بيانات عبر data object Loading (التي تطبع اسماً نظيفاً في toString وتملك equals متناسقة).",
                tip = "فضّل sealed interface على sealed class إذا لم تكن تحتاج لحالة مشتركة في المنشئ، لأنها تتيح تنفيذ أكثر من واجهة مغلقة."
            ),
            DeepDiveSection(
                title = "الشمولية الإلزامية في when (Exhaustive when)",
                explanation = "عند تمرير متغير من نوع sealed interface إلى when كتعبير، يتحقق المترجم من معالجة كل فرع (Loading و Success و Error) دون الحاجة لفرع else عشوائي؛ وإذا أضفت حالة جديدة لاحقاً ينبهك المترجم في كل شاشة تحتاج تحديثاً!",
                tip = "تجنب كتابة فرع else مع sealed interface حتى لا تُخفي أخطاء نسيان حالة جديدة أضيفت مستقبلاً."
            ),
            DeepDiveSection(
                title = "أصناف القيمة عالية الأداء @JvmInline value class",
                explanation = "بدلاً من تمرير ثلاثة معاملات String قد يخلط المطور ترتيبها (userId, courseId, email)، غلّفها في @JvmInline value class UserId(val value: String) لتحصل على أمان أنواع صارم مع إلغاء الغلاف وقت التشغيل (صفر كائنات إضافية!).",
                tip = "استخدم value class للمعرّفات والوحدات (مثل Milliseconds و Email) لرفع موثوقية الكود دون أي عبء ذاكرة."
            )
        ),
        codeExample = """
@JvmInline
value class CourseId(val raw: String)

data class Course(val id: CourseId, val title: String, val lessons: Int)

sealed interface LoadState {
    data object Loading : LoadState
    data class Ready(val course: Course) : LoadState
    data class Failed(val reason: String) : LoadState
}

fun render(state: LoadState): String = when (state) {
    LoadState.Loading -> "جاري التحميل..."
    is LoadState.Ready -> "${'$'}{state.course.title} (${'$'}{state.course.lessons} درس)"
    is LoadState.Failed -> "تعذر التحميل: ${'$'}{state.reason}"
}

fun main() {
    val c = Course(CourseId("kt_pro"), "دبلوم Kotlin", 24)
    println(render(LoadState.Ready(c.copy(lessons = 24))))
}
        """.trimIndent(),
        expectedOutput = "دبلوم Kotlin (24 درس)",
        quiz = LessonQuiz(
            question = "لماذا يُنصح بعدم إضافة فرع else عند استخدام تعبير when مع sealed interface؟",
            options = listOf(
                "لأن المترجم سيكشف تلقائياً أي حالة جديدة أُضيفت للـ sealed interface ولم تُعالج في when",
                "لأن else يسبب خطأ ترجمة دائماً مع sealed interface",
                "لأن else يحذف فرع Loading تلقائياً",
                "لأن sealed interface لا تدعم أكثر من حالتين"
            ),
            correctIndex = 0,
            explanationAr = "الشمولية وقت الترجمة (Exhaustiveness) هي أعظم فائدة لـ sealed interface، وكتابة else تلغي هذا الفحص الأمني."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_i2",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 2,
        title = "دوال الامتداد ودوال النطاق الاحترافية (Extensions & Scope Functions)",
        subtitle = "توسيع الأصناف دون وراثة بـ Extension Functions، والاختيار الدقيق بين let و apply و also و run و with",
        durationMinutes = 24,
        coreConcept = "تُمكّنك دوال الامتداد من إضافة قدرات جديدة لأي صنف (حتى أصناف أندرويد والنظام) دون تعديله أو وراثته، بينما تمنحك دوال النطاق الخمس صياغة نظيفة للتهيئة والتحويل والتنفيذ الشرطي.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "بناء دوال وخصائص الامتداد (Extension Functions & Properties)",
                explanation = "تُكتب دالة الامتداد بوضع نوع المستقبِل قبل الاسم مثل fun String.toSlug(): String = trim().lowercase().replace(\" \", \"-\"). كما يمكن كتابة امتداد على نوع Nullable مثل fun String?.orUnknown(): String = this ?: \"غير معروف\".",
                tip = "تذكّر أن دوال الامتداد تُحل ساكناً (Static Dispatch) حسب النوع المعلَن للمتغير ولا تستطيع الوصول لأعضاء private."
            ),
            DeepDiveSection(
                title = "جدول اختيار دوال النطاق الخمس بدقة",
                explanation = "تُرجع apply و also الكائن نفسه (apply تستخدم this لتهيئة الخصائص، و also تستخدم it للأثر الجانبي كالتسجيل logging). أما let و run و with فتُرجع نتيجة آخر سطر في اللامدا (let تستخدم it للتحويل و ?.let، و run تستخدم this للحساب والتهيئة معاً، و with تُمرر لها الكائن كوسيط).",
                tip = "قاعدة ذهبية: apply للتهيئة (Configure)، also للتسجيل والفحص الجانبي (Side Effect)، و let للتحويل أو مع ?."
            ),
            DeepDiveSection(
                title = "الاستخدام العملي لـ takeIf و takeUnless",
                explanation = "دالتان قياسيتان بالغتا الفائدة: value.takeIf { it > 0 } تُعيد القيمة نفسها إذا تحقق الشرط وإلا null، و takeUnless تفعل العكس؛ وبدمجهما مع ?: تحصل على سلسلة تصفية أنيقة وخالية من if.",
                tip = "استخدم input.trim().takeIf { it.isNotEmpty() } ?: \"افتراضي\" لتنظيف النصوص في سطر واحد مقروء."
            ),
            DeepDiveSection(
                title = "تجنب التداخل المفرط لدوال النطاق",
                explanation = "تداخل let داخل apply داخل also يجعل القارئ يضيع بين أي this و أي it المقصود! اقتصر على مستوى واحد أو سمِّ معامل اللامدا صراحةً لتبقى القراءة واضحة للجميع.",
                tip = "إذا استغرق فهم سلسلة دوال نطاق أكثر من 3 ثوانٍ، افصلها إلى متغير val باسم واضح."
            )
        ),
        codeExample = """
fun String.toArabicTitleBadge(): String = "★ ${'$'}{trim()} ★"

data class ProfileBuilder(var name: String = "", var track: String = "")

fun main() {
    val profile = ProfileBuilder().apply {
        name = "سارة"
        track = "Kotlin"
    }.also {
        println("تم بناء الملف لـ: ${'$'}{it.name}")
    }

    val rawInput: String? = "  مهندسة أندرويد  "
    val badge = rawInput?.takeIf { it.isNotBlank() }?.toArabicTitleBadge() ?: "غير محدد"
    println("${'$'}{profile.track} -> ${'$'}badge")
}
        """.trimIndent(),
        expectedOutput = "تم بناء الملف لـ: سارة\nKotlin -> ★ مهندسة أندرويد ★",
        quiz = LessonQuiz(
            question = "ما الفرق الجوهري بين apply و also عند استخدامهما على كائن؟",
            options = listOf(
                "كلاهما يرجعان الكائن نفسه، لكن apply تشير إليه بـ this (للتهيئة) بينما also تشير إليه بـ it (للآثار الجانبية كالتسجيل)",
                "apply ترجع نتيجة اللامدا و also ترجع Unit",
                "also تعمل فقط مع القيم null",
                "apply تغيّر نوع الكائن تلقائياً"
            ),
            correctIndex = 0,
            explanationAr = "apply مثالية لضبط خصائص الكائن عبر this، بينما also مثالية لإضافة خطوة فحص أو طباعة log دون تشويش this."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_i3",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 3,
        title = "الكائنات الفردية و Companion Object والتعدادات الغنية (Objects & Enums)",
        subtitle = "Singleton الآمن للخيوط بـ object، دوال المصنع في companion object، و enum class مع entries الحديثة",
        durationMinutes = 20,
        coreConcept = "تلغي Kotlin الحاجة لكتابة كود Singleton المعقد بفضل تصريح object الآمن للخيوط تلقائياً، وتستبدل static في Java بـ companion object القادِر على تنفيذ الواجهات، مع تعدادات enum غنية بالسلوك.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "نمط Singleton الفوري والآمن للخيوط عبر object",
                explanation = "تصريح object AppConfig { ... } ينشئ نسخة وحيدة فقط من الكائن بشكل كسول وآمن للخيوط (Thread-Safe) عند أول وصول. ويمكنه وراثة الأصناف وتنفيذ الواجهات، كما أن data object توفر toString نظيفة.",
                tip = "استخدم object للمكونات عديمة الحالة أو ثوابت التكوين، وتجنب تخزين حالة مستخدم متغيرة عالمياً داخل object."
            ),
            DeepDiveSection(
                title = "companion object ودوال المصنع و const val",
                explanation = "كل ما يتعلق بالصنف نفسه (ثوابت compile-time عبر const val ودوال مصنع مثل User.fromMap(map)) يوضع داخل companion object، ويمكنه تنفيذ واجهة مثل JsonFactory<User> على عكس static في Java.",
                tip = "لا تجعل المنشئ عاماً إذا كانت هناك قواعد تحقق معقدة؛ اجعله private constructor ووفّر دالة مصنع داخل companion object."
            ),
            DeepDiveSection(
                title = "الكائنات المجهولة (Object Expressions)",
                explanation = "لتنفيذ واجهة تحتوي على أكثر من دالة واحدة بشكل مؤقت (مثل مستمع أحداث أو مقارن مخصص)، نكتب object : MyListener { override fun ... }، ويمكنه الوصول للمتغيرات المحلية المحيطة.",
                tip = "للواجهات ذات الدالة الواحدة استخدم fun interface ولامدا، وللواجهات متعددة الدوال استخدم object expression."
            ),
            DeepDiveSection(
                title = "التعدادات الغنية (enum class) وخاصية entries الحديثة",
                explanation = "يمكن لكل عنصر في enum class امتلاك خصائص ودوال مخصصة (مثل labelAr و colorHex)، ومنذ Kotlin 1.9 توفّر خاصية EnumClass.entries قائمة غير قابلة للتعديل مُخزّنة مسبقاً وأسرع من values() التي تنشئ مصفوفة جديدة في كل استدعاء!",
                tip = "استبدل دائماً MyEnum.values() بـ MyEnum.entries، واستخدم entries.firstOrNull { it.id == raw } لفك الترميز بأمان."
            )
        ),
        codeExample = """
enum class DiplomaLevel(val id: String, val titleAr: String, val minXp: Int) {
    BEGINNER("beginner", "مبتدئ", 0),
    INTERMEDIATE("intermediate", "متوسط", 300),
    ADVANCED("advanced", "متقدم", 800);

    companion object {
        fun fromId(raw: String): DiplomaLevel =
            entries.firstOrNull { it.id == raw } ?: BEGINNER
    }
}

object TrackRegistry {
    const val VERSION = "2.4"
    fun summary(): String = "مستويات معتمدة: ${'$'}{DiplomaLevel.entries.size}"
}

fun main() {
    val parsed = DiplomaLevel.fromId("advanced")
    println("${'$'}{TrackRegistry.summary()} | ${'$'}{parsed.titleAr} (XP>=${'$'}{parsed.minXp})")
}
        """.trimIndent(),
        expectedOutput = "مستويات معتمدة: 3 | متقدم (XP>=800)",
        quiz = LessonQuiz(
            question = "لماذا يُفضّل استخدام EnumClass.entries بدلاً من EnumClass.values() في Kotlin الحديثة؟",
            options = listOf(
                "لأن entries تعيد قائمة ثابتة محفوظة مسبقاً دون تخصيص مصفوفة جديدة في الذاكرة مع كل استدعاء",
                "لأن values() لا تدعم اللغة العربية",
                "لأن entries تسمح بإضافة عناصر جديدة وقت التشغيل",
                "لأن entries تعيد أسماء العناصر كنصوص فقط"
            ),
            correctIndex = 0,
            explanationAr = "الخاصية entries (منذ Kotlin 1.9) تعيد EnumEntries غير قابلة للتعديل بدون تكلفة نسخ مصفوفة في كل مرة."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_i4",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 4,
        title = "الأنواع العامة والتباين و Reified (Generics & Variance)",
        subtitle = "بناء أصناف عامة <T>، فهم out (Producer) و in (Consumer)، وتجاوز Type Erasure بـ inline reified",
        durationMinutes = 26,
        coreConcept = "تتيح الأنواع العامة (Generics) كتابة هياكل ومكتبات قابلة لإعادة الاستخدام بأمان أنواع تام؛ ويحل التباين (out / in) وميزة reified أكبر معضلتين تاريخيتين في نظام الأنواع على JVM.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الدوال والأصناف العامة وقيود النوع (Type Constraints)",
                explanation = "يمكن تقييد النوع العام بحد أعلى مثل fun <T : Comparable<T>> maxOfPair(a: T, b: T): T، أو فرض عدة قيود معاً باستخدام جملة where T : CharSequence, T : Comparable<T>.",
                tip = "اجعل الحد الأعلى <T : Any> عندما تريد منع تمرير الأنواع القابلة للعدم Nullable إلى دالتك العامة."
            ),
            DeepDiveSection(
                title = "فهم التباين بسهولة: قاعدة PECS (out للمُنتِج و in للمُستهلِك)",
                explanation = "إذا كان الصنف يُنتج/يُرجع T فقط (مثل List<out T> أو ApiResult<out T>) فنستخدم out T فيصبح ApiResult<Student> نوعاً فرعياً من ApiResult<Any>. أما إذا كان يستهلك/يستقبل T فقط (مثل Comparator<in T>) فنستخدم in T.",
                tip = "تذكّر الاختصار السهل: out = Output (إرجاع فقط)، و in = Input (استقبال فقط)."
            ),
            DeepDiveSection(
                title = "تجاوز مسح الأنواع Type Erasure باستخدام inline reified",
                explanation = "يمسح JVM معلومات النوع العام وقت التشغيل فلا يمكنك كتابة if (x is T) داخل دالة عادية. لكن بإضافة inline fun <reified T> ينسخ المترجم النوع الحقيقي في موقع الاستدعاء فيعمل is T و T::class.simpleName بسلاسة تامة!",
                tip = "دوال مثل filterIsInstance<AdminUser>() في المكتبة القياسية مبنية بالكامل على inline reified."
            ),
            DeepDiveSection(
                title = "تصميم غلاف نتائج عام ApiResult<out T>",
                explanation = "بجمع sealed interface مع out T و Nothing (في حالة الخطأ)، يمكنك إرجاع ApiResult.Error من أي دالة بغض النظر عن نوع النجاح T، وإضافة دالة امتداد map لتعديل القيمة الناجحة بسطر واحد.",
                tip = "وضع ApiResult.Error : ApiResult<Nothing> مع <out T> يجعل حالة الخطأ متوافقة مع كل أنواع ApiResult<T>."
            )
        ),
        codeExample = """
sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(val message: String) : ApiResult<Nothing>
}

inline fun <reified T> List<Any>.onlyOfType(): List<T> =
    filter { it is T }.map { it as T }

fun <T, R> ApiResult<T>.mapSuccess(transform: (T) -> R): ApiResult<R> = when (this) {
    is ApiResult.Success -> ApiResult.Success(transform(data))
    is ApiResult.Error -> this
}

fun main() {
    val mixed: List<Any> = listOf("Kotlin", 42, "Compose", 99)
    val texts = mixed.onlyOfType<String>()
    val res: ApiResult<Int> = ApiResult.Success(texts.size).mapSuccess { it * 10 }
    println("النصوص: ${'$'}texts | النتيجة: ${'$'}res")
}
        """.trimIndent(),
        expectedOutput = "النصوص: [Kotlin, Compose] | النتيجة: Success(data=20)",
        quiz = LessonQuiz(
            question = "ما الشرط اللازم لاستخدام فحص النوع (value is T) على نوع عام T داخل دالة في Kotlin؟",
            options = listOf(
                "أن تكون الدالة inline والنوع العام موسوماً بـ reified مثل inline fun <reified T>",
                "أن يكون النوع العام موسوماً بـ in T فقط",
                "أن تكون الدالة داخل companion object",
                "لا يمكن أبداً فحص نوع عام في Kotlin"
            ),
            correctIndex = 0,
            explanationAr = "الجمع بين inline و reified يحافظ على النوع الفعلي في موقع الاستدعاء ويتجاوز Type Erasure."
        ),
        track = DiplomaTrack.KOTLIN
    )
)
