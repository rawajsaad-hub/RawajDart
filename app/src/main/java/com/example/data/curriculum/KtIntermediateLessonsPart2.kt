package com.example.data.curriculum

internal val ktIntermediateLessonsPart2: List<DartLesson> = listOf(
    DartLesson(
        id = "kt_i5",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 5,
        title = "تفويض الخصائص وتحميل العوامل والدوال الوسيطية (Delegation & Operators)",
        subtitle = "Delegates.observable/vetoable، بناء Property Delegate مخصص، operator fun، و infix fun",
        durationMinutes = 22,
        coreConcept = "تتيح Kotlin نقل منطق القراءة والكتابة المتكرر (كالتحقق والتسجيل والتخزين) إلى مفوّضات خصائص قابلة لإعادة الاستخدام (by)، وتمنح أصنافك صياغة طبيعية أنيقة عبر تحميل العوامل operator والدوال الوسيطية infix.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "المفوضات القياسية: lazy و observable و vetoable",
                explanation = "تُشعرك Delegates.observable(initial) { _, old, new -> ... } فور تغيّر الخاصية، بينما تتيح Delegates.vetoable(initial) { _, old, new -> condition } رفض القيمة الجديدة وإلغاء التعيين إذا أعادت false!",
                tip = "استخدم Delegates.vetoable لفرض قيود فورية مثل منع تعيين سعر سالب أو عمر غير منطقي."
            ),
            DeepDiveSection(
                title = "كتابة مفوّض خصائص مخصص (ReadWriteProperty)",
                explanation = "بإنشاء صنف ينفّذ getValue و setValue (أو واجهة ReadWriteProperty)، يمكنك تغليف قراءة/كتابة SharedPreferences أو DataStore أو تقليم النصوص تلقائياً بسطر واحد: var name by TrimmedString().",
                tip = "مفوّضات الخصائص هي الأساس الذي تعتمد عليه دالة remember { mutableStateOf(...) } عبر by في Jetpack Compose."
            ),
            DeepDiveSection(
                title = "تحميل العوامل المنضبط (Operator Overloading)",
                explanation = "تُترجم رموز مثل + و - و [] و () و in إلى دوال operator مسماة (plus, minus, get, invoke, contains). وهي رائعة لأنواع رياضية ومالية مثل Money(50) + Money(25) أو استدعاء UseCase مباشرة كدالة عبر operator fun invoke().",
                tip = "استخدم operator fun invoke() في أصناف UseCase (مثل getStudentUseCase(id)) لجعل استدعائها نظيفاً ومباشراً."
            ),
            DeepDiveSection(
                title = "الدوال الوسيطية (infix fun) لقراءة تشبه اللغة الطبيعية",
                explanation = "الدالة الموسومة بـ infix (دالة عضو أو امتداد بمعامل واحد فقط) تُستدعى بدون نقطة وأقواس مثل \"Kotlin\" to 24 أو 10 minutesAgo؛ وهي مثالية للاختبارات وواجهات DSL.",
                tip = "تجنب الإفراط في infix في الحسابات المعقدة لأن أولويتها أقل من العوامل الحسابية (+, *) وقد تربك القارئ."
            )
        ),
        codeExample = """
import kotlin.properties.Delegates

data class Money(val amount: Double, val currency: String = "SAR") {
    operator fun plus(other: Money): Money {
        require(currency == other.currency) { "العملتان غير متطابقتين" }
        return Money(amount + other.amount, currency)
    }
}

infix fun Double.sarWithTax(rate: Double): Money = Money(this * (1 + rate))

class CourseConfig {
    var maxSeats: Int by Delegates.vetoable(30) { _, _, next -> next in 5..500 }
}

fun main() {
    val total = (100.0 sarWithTax 0.15) + Money(50.0)
    val cfg = CourseConfig().apply { maxSeats = 100; maxSeats = -5 }
    println("الإجمالي: ${'$'}{total.amount} ${'$'}{total.currency} | المقاعد: ${'$'}{cfg.maxSeats}")
}
        """.trimIndent(),
        expectedOutput = "الإجمالي: 165.0 SAR | المقاعد: 100",
        quiz = LessonQuiz(
            question = "ما الدالة التي يترجمها المترجم عند استدعاء كائن وكأنه دالة مثل myUseCase(userId)؟",
            options = listOf(
                "operator fun invoke(...)",
                "infix fun call(...)",
                "operator fun execute(...)",
                "fun applyCall(...)"
            ),
            correctIndex = 0,
            explanationAr = "الدالة operator fun invoke() تتيح استدعاء الكائن مباشرة بالأقواس () وهي شائعة جداً في UseCases بأندرويد."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_i6",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 6,
        title = "إدارة الأخطاء الوظيفية بـ Result والاستثناءات (Error Handling)",
        subtitle = "استخدام try/catch كتعبير، نوع Result<T> و runCatching، وفخ CancellationException",
        durationMinutes = 24,
        coreConcept = "لا تفرض Kotlin استثناءات مفحوصة (Checked Exceptions) مزعجة؛ بل تقدم try كتعبير يرجع قيمة ونوع Result<T> الوظيفي لمعالجة النجاح والفشل بسلاسة، مع قاعدة ذهبية صارمة حول CancellationException في Coroutines.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "استخدام try / catch / finally كتعبير يرجع قيمة",
                explanation = "يمكن إسناد ناتج كتلة try مباشرة إلى متغير val count = try { raw.toInt() } catch (e: NumberFormatException) { 0 }. وتُنفّذ finally دائماً لتنظيف الموارد، بينما تغلق الدالة القياسية resource.use { ... } الملفات والاتصالات تلقائياً.",
                tip = "اجعل نطاق try أصغر ما يمكن والتقط نوع الاستثناء المحدد لا Exception العامة كلما أمكن."
            ),
            DeepDiveSection(
                title = "النوع الوظيفي Result<T> و runCatching",
                explanation = "تُغلّف runCatching { riskyCall() } النتيجة في Result<T> فتتمكن من التحويل بـ map {} ومعالجة الفشل بـ recover {} أو getOrElse {} أو تفريع الحالتين بـ fold(onSuccess = ..., onFailure = ...).",
                tip = "إرجاع Result<Unit> أو Result<T> من دوال المستودع (Repository) يجبر ViewModel على التعامل الواعي مع الفشل."
            ),
            DeepDiveSection(
                title = "فخ runCatching القاتل داخل Coroutines!",
                explanation = "تلتقط runCatching كل Throwable بما في ذلك CancellationException! ابتلاع CancellationException يكسر آلية الإلغاء المنظم في Coroutines ويسبب تسرب مهام. داخل دوال suspend أعد رميها دائماً: catch (e: CancellationException) { throw e }.",
                tip = "اكتب دالة مساعدة suspendRunCatching تعيد رمي CancellationException تلقائياً واستخدمها في كل Repository."
            ),
            DeepDiveSection(
                title = "نمذجة أخطاء النطاق بـ sealed interface DomainError",
                explanation = "بدلاً من تمرير رسائل نصية هشة للواجهة، عرّف أخطاءً صريحة مثل NetworkOffline و Unauthorized و InvalidInput داخل sealed interface لترجمة كل خطأ لرسالة عربية مناسبة في طبقة UI.",
                tip = "افصل رسائل الخطأ الموجهة للمستخدم عن تفاصيل الخطأ التقنية المسجلة في Logcat."
            )
        ),
        codeExample = """
import kotlinx.coroutines.CancellationException

inline fun <T> safeSuspendBlock(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (ce: CancellationException) {
    throw ce // قاعدة ذهبية: لا تبتلع الإلغاء أبداً
} catch (e: Exception) {
    Result.failure(e)
}

fun parsePort(raw: String): Result<Int> = safeSuspendBlock {
    val port = raw.toInt()
    require(port in 1..65535) { "رقم المنفذ خارج النطاق" }
    port
}

fun main() {
    val msg = parsePort("8085").fold(
        onSuccess = { "منفذ صالح: ${'$'}it" },
        onFailure = { "خطأ: ${'$'}{it.message}" }
    )
    println(msg)
}
        """.trimIndent(),
        expectedOutput = "منفذ صالح: 8085",
        quiz = LessonQuiz(
            question = "ما الخطر الرئيسي لاستخدام catch (e: Exception) أو runCatching داخل دالة suspend دون استثناء CancellationException؟",
            options = listOf(
                "ابتلاع CancellationException يعطّل الإلغاء التعاوني في Coroutines وقد يسبب تسرباً للمهام في الخلفية",
                "يجعل الدالة تعمل ببطء مضاعف على الخيط الرئيسي",
                "يمنع إرجاع Result.success",
                "يحوّل الخطأ تلقائياً إلى NullPointerException"
            ),
            correctIndex = 0,
            explanationAr = "إعادة رمي CancellationException إلزامية للحفاظ على التزامن المنظم (Structured Concurrency)."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_i7",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 7,
        title = "تسلسل البيانات بـ kotlinx.serialization ومعالجة JSON الاحترافية",
        subtitle = "تهيئة @Serializable و @SerialName، إعدادات Json المرنة، والتسلسل متعدد الأشكال لـ sealed interface",
        durationMinutes = 22,
        coreConcept = "مكتبة kotlinx.serialization هي الحل الرسمي المعتمد من JetBrains لتسلسل JSON في Kotlin؛ فهي تعتمد على توليد الكود وقت الترجمة بدون انعكاس (Reflection) فتكون أسرع وأصغر وأكثر أماناً مع Null Safety و Default Values.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "أساسيات @Serializable و @SerialName والقيم الافتراضية",
                explanation = "بوسم data class بـ @Serializable يولّد المترجم Serializer سريعاً. وبواسطة @SerialName(\"full_name\") تربط حقول JSON ذات الصيغة snake_case بخصائص Kotlin ذات الصيغة camelCase وتبقي الكود نظيفاً حتى مع تفعيل ProGuard/R8.",
                tip = "أضف قيماً افتراضية للخصائص الاختيارية كي لا يفشل فك التشفير إذا أغفل الخادم حقلاً غير إلزامي."
            ),
            DeepDiveSection(
                title = "إعداد محرك Json المرن لبيئات الإنتاج",
                explanation = "أنشئ نسخة وحيدة مشتركة Json { ignoreUnknownKeys = true; coerceInputValues = true; isLenient = true }. خيار ignoreUnknownKeys يمنع انهيار التطبيق القديم عندما يضيف الخادم حقولاً جديدة مستقبلاً!",
                tip = "احتفظ بنسخة Json واحدة مشتركة في التطبيق لأن إنشاءها متكرراً يهدر الذاكرة."
            ),
            DeepDiveSection(
                title = "التسلسل متعدد الأشكال (Polymorphic Serialization) و Navigation",
                explanation = "يدعم kotlinx.serialization تسلسل sealed interface تلقائياً بحقل تمييز (type)؛ كما أنه العمود الفقري للتنقل الآمن للأنواع (Type-Safe Navigation Compose) باستخدام @Serializable data class Route(val id: String).",
                tip = "استخدم @Serializable لمفاتيح الشاشات في Navigation Compose لتمرير المعاملات دون تجميع سلاسل نصية هشة."
            ),
            DeepDiveSection(
                title = "الكتابة الدفاعية ومواءمة DTO مع نماذج النطاق (Domain Models)",
                explanation = "افصل نماذج الشبكة (UserDto بخصائص قابلة للعدم) عن نماذج التطبيق النظيفة (User بخصائص غير قابلة للعدم) عبر دالة امتداد fun UserDto.toDomain(): User لتعزل التطبيق عن تقلبات الـ API.",
                tip = "اختبر فك تشفير JSON حقيقي من الخادم في اختبارات الوحدة للتأكد من تطابق أسماء الحقول والأنواع."
            )
        ),
        codeExample = """
// مثال معماري لنموذج DTO محوّل إلى نموذج نطاق نظيف
data class StudentDto(
    val user_id: String? = null,
    val full_name: String? = null,
    val xp: Int? = null
)

data class StudentDomain(
    val userId: String,
    val fullName: String,
    val xp: Int
)

fun StudentDto.toDomain(): StudentDomain = StudentDomain(
    userId = user_id.orEmpty(),
    fullName = full_name?.trim().takeUnless { it.isNullOrBlank() } ?: "طالب جديد",
    xp = (xp ?: 0).coerceAtLeast(0)
)

fun main() {
    val dto = StudentDto(user_id = "u_7", full_name = "  ريان ", xp = 450)
    println(dto.toDomain())
}
        """.trimIndent(),
        expectedOutput = "StudentDomain(userId=u_7, fullName=ريان, xp=450)",
        quiz = LessonQuiz(
            question = "ما فائدة تفعيل الخيار ignoreUnknownKeys = true عند إعداد محرك Json في kotlinx.serialization؟",
            options = listOf(
                "يمنع فشل فك تشفير JSON إذا أضاف الخادم حقولاً جديدة غير موجودة في كلاس التطبيق",
                "يحذف جميع القيم null قبل الإرسال",
                "يشفّر المفاتيح السرية تلقائياً",
                "يتجاهل الأخطاء النحوية في صيغة JSON"
            ),
            correctIndex = 0,
            explanationAr = "إعداد ignoreUnknownKeys = true يضمن توافقاً خلفياً (Backward Compatibility) عند تطور واجهات الـ API."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_i8",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 8,
        title = "بناء لغات مخصصة داخلية DSL وتقنيات Kotlin النظيفة (Type-Safe Builders)",
        subtitle = "اللامدا ذات المستقبِل Lambda with Receiver، بناء DSL آمن للأنواع، @DslMarker، و measureTime",
        durationMinutes = 24,
        coreConcept = "ميزة Lambda with Receiver هي السر وراء جمال Gradle Kotlin DSL و Jetpack Compose؛ فهي تتيح لك تصميم لغات مصغرة داخلية (DSLs) مقروءة كالنثر العربي أو الإنجليزي مع تحقق كامل من الأنواع وقت الترجمة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "فهم اللامدا ذات المستقبِل (Lambda with Receiver)",
                explanation = "النوع StringBuilder.() -> Unit يعني لامدا يكون فيها this هو كائن StringBuilder! هذا هو نفس المبدأ الذي يتيح buildString { append(\"مرحباً\") } و buildList { add(1) } و LazyColumn { item { ... } } في Compose.",
                tip = "استخدم buildString { ... } الجاهزة في المكتبة القياسية بدلاً من إنشاء StringBuilder يدوياً في الحلقات."
            ),
            DeepDiveSection(
                title = "تصميم Type-Safe Builder لمخططات معقدة",
                explanation = "بتجميع أصناف Builder صغيرة ودوال تستقبل Builder.() -> Unit، يمكنك إنشاء هياكل متداخلة مثل syllabus { module(\"الأساسيات\") { lesson(\"Null Safety\") } } بوضوح مذهل وبأمان أنواع كامل.",
                tip = "اجعل دوال البناء تعيد كائنات غير قابلة للتعديل (Immutable Data Classes) في النهاية بعد اكتمال البناء."
            ),
            DeepDiveSection(
                title = "منع تسرب النطاق الخارجي باستخدام @DslMarker",
                explanation = "في DSL متداخل، يمكن للكتلة الداخلية الوصول بالخطأ لدوال الكتلة الخارجية عبر this الضمني! إنشاء تعليق @DslMarker وتطبيقه على أصناف الـ DSL يمنع المترجم هذا التسرب ويحصر الاستدعاءات في النطاق المباشر فقط.",
                tip = "اعتمد @DslMarker دائماً في أي DSL يحتوي على أكثر من مستوى تداخل واحد."
            ),
            DeepDiveSection(
                title = "إدارة الموارد وقياس الزمن القياسي (use و measureTimedValue)",
                explanation = "تُغلق الدالة use { } أي كائن Closeable تلقائياً حتى لو حدث استثناء، وتقيس kotlin.time.measureTimedValue { ... } زمن تنفيذ أي كتلة كود بدقة عالية وبنوع Duration حديث (500.milliseconds).",
                tip = "استخدم نوع kotlin.time.Duration (مثل 5.seconds) بدلاً من أرقام Long غامضة للفترات الزمنية."
            )
        ),
        codeExample = """
@DslMarker
annotation class CurriculumDsl

@CurriculumDsl
class ModuleBuilder(private val title: String) {
    private val lessons = mutableListOf<String>()
    fun lesson(name: String) { lessons += name }
    fun build(): Pair<String, List<String>> = title to lessons.toList()
}

fun module(title: String, block: ModuleBuilder.() -> Unit) =
    ModuleBuilder(title).apply(block).build()

fun main() {
    val mod = module("احتراف Kotlin") {
        lesson("Null Safety")
        lesson("Coroutines & Flow")
    }
    println("${'$'}{mod.first}: ${'$'}{mod.second.joinToString(" • ")}")
}
        """.trimIndent(),
        expectedOutput = "احتراف Kotlin: Null Safety • Coroutines & Flow",
        quiz = LessonQuiz(
            question = "ما الوظيفة الرئيسية للتعليق التوضيحي @DslMarker عند بناء DSL متداخل في Kotlin؟",
            options = listOf(
                "منع استدعاء دوال المستقبِل الخارجي ضمنياً من داخل كتلة DSL داخلية لتجنب تلوث النطاق",
                "تحويل الكلاس تلقائياً إلى JSON",
                "تسريع تشغيل الحلقات التكرارية",
                "السماح بالوراثة المتعددة للأصناف"
            ),
            correctIndex = 0,
            explanationAr = "يمنع @DslMarker استدعاء دوال الكتلة الأب بالخطأ داخل الكتلة الابن مما يحفظ دقة وصحة بنية الـ DSL."
        ),
        track = DiplomaTrack.KOTLIN
    )
)
