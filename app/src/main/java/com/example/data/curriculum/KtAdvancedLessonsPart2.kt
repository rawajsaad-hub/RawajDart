package com.example.data.curriculum

internal val ktAdvancedLessonsPart2: List<DartLesson> = listOf(
    DartLesson(
        id = "kt_a5",
        levelId = LevelId.ADVANCED,
        orderInLevel = 5,
        title = "معمارية أندرويد النظيفة بـ Kotlin و Jetpack Compose (MVVM / UDF)",
        subtitle = "التدفق أحادي الاتجاه UDF، تصميم UiState موحد، طبقة Repository (SSOT)، و collectAsStateWithLifecycle",
        durationMinutes = 26,
        coreConcept = "تُبنى تطبيقات أندرويد الحديثة على معمارية MVVM والتدفق أحادي الاتجاه (Unidirectional Data Flow): تتدفق الحالة غير القابلة للتعديل من ViewModel إلى Compose، وتصعد الأحداث من Compose إلى ViewModel فقط.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "التدفق أحادي الاتجاه (UDF) و State Hoisting",
                explanation = "تُفصل الشاشات إلى شاشة متصلة بـ ViewModel (Stateful Route) وشاشة عرض نقية (Stateless Screen) تستقبل (state: UiState, onAction: (UiAction) -> Unit)، مما يجعل الشاشة سهلة المعاينة والاختبار وإعادة الاستخدام.",
                tip = "لا تمرر كائن ViewModel داخل المكونات الفرعية الصغيرة؛ مرّر فقط البيانات والدوال اللامدا التي تحتاجها."
            ),
            DeepDiveSection(
                title = "تصميم UiState موحّد وغير قابل للتعديل",
                explanation = "بدلاً من تشتيت 5 متغيرات StateFlow منفصلة قد تتناقض (مثل isLoading = true و error != null معاً!)، اجمعها في data class أو sealed interface واحدة غير قابلة للتعديل تمثّل حالات الشاشة الصالحة فقط.",
                tip = "قاعدة معمارية: اجعل الحالات المستحيلة غير قابلة للتمثيل أصلاً في نظام الأنواع (Make illegal states unrepresentable)."
            ),
            DeepDiveSection(
                title = "طبقة المستودع Repository ومصدر الحقيقة الوحيد (SSOT)",
                explanation = "تعزل طبقة Repository تفاصيل الشبكة (Retrofit/Firestore) والقاعدة المحلية (Room) عن ViewModel؛ ويُحقن المستودع عبر المنشئ (Constructor Injection) بواجهة مجردة لسهولة الاستبدال والاختبار.",
                tip = "يجب ألا تحتوي طبقة Repository أو Domain على أي استيراد لمكتبات واجهة Compose أو Context للشاشة."
            ),
            DeepDiveSection(
                title = "الجمع الواعي بدورة الحياة collectAsStateWithLifecycle()",
                explanation = "في Jetpack Compose استخدم دائما uiState.collectAsStateWithLifecycle() بدلاً من collectAsState() لإيقاف تجميع التدفق تلقائياً عندما يذهب التطبيق للخلفية، مما يوفر البطارية والبيانات.",
                tip = "تجنب إطلاق عمليات شبكة مباشرة داخل جسم دالة @Composable؛ أطلقها من ViewModel init أو LaunchedEffect(key)."
            )
        ),
        codeExample = """
sealed interface DiplomaUiState {
    data object Loading : DiplomaUiState
    data class Content(val tracks: List<String>, val selected: String) : DiplomaUiState
    data class Error(val messageAr: String) : DiplomaUiState
}

sealed interface DiplomaAction {
    data class SelectTrack(val trackId: String) : DiplomaAction
    data object Retry : DiplomaAction
}

interface DiplomaRepository {
    suspend fun loadTracks(): Result<List<String>>
}

fun reduceSelection(state: DiplomaUiState, action: DiplomaAction): DiplomaUiState =
    when {
        state is DiplomaUiState.Content && action is DiplomaAction.SelectTrack ->
            state.copy(selected = action.trackId)
        else -> state
    }
        """.trimIndent(),
        expectedOutput = "نموذج معماري نظيف بتدفق أحادي الاتجاه UDF وحالات sealed interface",
        quiz = LessonQuiz(
            question = "لماذا نفضّل collectAsStateWithLifecycle() على collectAsState() عند قراءة StateFlow في Jetpack Compose؟",
            options = listOf(
                "لأنها توقف تجميع التدفق تلقائياً عند توقف الشاشة في الخلفية فتوفّر البطارية والموارد",
                "لأنها تحفظ الحالة تلقائياً في Firestore",
                "لأن collectAsState() لا تعمل مع data class",
                "لأنها تلغي الحاجة لـ ViewModel"
            ),
            correctIndex = 0,
            explanationAr = "collectAsStateWithLifecycle تحترم دورة حياة Android Lifecycle وتوقف الاستماع عند الانتقال للخلفية."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_a6",
        levelId = LevelId.ADVANCED,
        orderInLevel = 6,
        title = "تحسين أداء Kotlin والذاكرة ووقت التشغيل (Performance & Memory)",
        subtitle = "تجنب Boxing بـ IntArray و value class، كفاءة Sequence، استقرار Compose بـ @Immutable و derivedStateOf",
        durationMinutes = 24,
        coreConcept = "فهم ما يولّده مترجم Kotlin على مستوى JVM/ART يمكّنك من تفادي التخصيصات الخفية في الذاكرة (Boxing والكائنات المؤقتة) وتقليل إعادة التراكب (Recomposition) في أندرويد لتحقيق 60-120 إطاراً بسلاسة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تجنب تغليف الأرقام (Boxing) باستخدام المصفوفات البدائية",
                explanation = "النوع Array<Int> أو List<Int> يغلّف كل رقم في كائن Integer في الذاكرة، بينما IntArray و LongArray و FloatArray تخزّن الأرقام البدائية مباشرة بشكل متلاصق (مثل int[] في Java) فتقلل الذاكرة وتسرّع الحسابات الرقمية والرسومية.",
                tip = "استخدم IntArray/FloatArray في معالجة الصوت والرسوميات و Canvas، واستخدم List<Int> في واجهات الأعمال العادية."
            ),
            DeepDiveSection(
                title = "تحسين سلاسل المعالجة وتقليل الكائنات المؤقتة",
                explanation = "تجنب إنشاء Regex(...) أو SimpleDateFormat داخل الحلقات أو دوال التصفية المتكررة؛ عرّفها كـ private val في مستوى الملف أو companion object. وللسلاسل الطويلة (أكثر من عمليتين) على قوائم ضخمة استخدم asSequence().",
                tip = "في الحلقات عالية التردد، تجنب تحويل القوائم المتكرر واستخدم indices أو مجموعات مهيأة بسعة أولية ArrayList(size)."
            ),
            DeepDiveSection(
                title = "استقرار النماذج في Jetpack Compose (@Immutable و derivedStateOf)",
                explanation = "يعيد Compose تخطي رسم المكون (Skippable) فقط إذا كانت مدخلاته مستقرة (Stable) مثل val مع أنواع بدائية أو @Immutable data class. وعند اشتقاق حالة من حالة سريعة التغير (مثل موضع التمرير) استخدم remember { derivedStateOf { ... } }.",
                tip = "لا تمرر MutableList أو كائنات خارجية غير مستقرة مباشرة إلى Composable يعاد رسمه بكثرة."
            ),
            DeepDiveSection(
                title = "تجنب تسريبات الذاكرة في أندرويد",
                explanation = "لا تخزّن أبداً مرجع Activity أو View أو Context شاشة داخل ViewModel أو object Singleton؛ استخدم Application Context فقط عند الضرورة، وأغلق المستمعات والمؤقتات داخل onCleared() أو awaitClose.",
                tip = "التزامن المنظم بـ viewModelScope + البيانات غير القابلة للتعديل يقضيان على 90% من تسريبات الذاكرة."
            )
        ),
        codeExample = """
private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}${'$'}")

fun sumSquaresPrimitive(values: IntArray): Long {
    var total = 0L
    for (v in values) {
        total += v.toLong() * v
    }
    return total
}

fun main() {
    val nums = intArrayOf(2, 4, 6, 8)
    println("المجموع: ${'$'}{sumSquaresPrimitive(nums)} | بريد صالح: ${'$'}{EMAIL_REGEX.matches("dev@rawaj.edu")}")
}
        """.trimIndent(),
        expectedOutput = "المجموع: 120 | بريد صالح: true",
        quiz = LessonQuiz(
            question = "لماذا تكون IntArray أكثر كفاءة في الذاكرة من Array<Int> عند معالجة عشرات الآلاف من الأرقام؟",
            options = listOf(
                "لأن IntArray تخزّن قيماً بدائية مباشرة دون تغليف (Boxing) كل رقم في كائن Integer مستقل",
                "لأن IntArray تعمل على القرص الصلب بدلاً من الذاكرة",
                "لأن Array<Int> لا تدعم الأرقام السالبة",
                "لأن IntArray قابلة لتغيير الطول ديناميكياً مثل MutableList"
            ),
            correctIndex = 0,
            explanationAr = "المصفوفات البدائية (IntArray, FloatArray, LongArray) تتجنب عبء Boxing وتوفر استهلاكاً أقل بكثير للذاكرة."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_a7",
        levelId = LevelId.ADVANCED,
        orderInLevel = 7,
        title = "اختبارات الوحدة والكوروتين المتقدمة (Testing Coroutines & Flows)",
        subtitle = "حقن الاعتماديات والـ Fakes، اختبار suspend بـ runTest و TestDispatcher، واختبار StateFlow",
        durationMinutes = 26,
        coreConcept = "اختبارات الوحدة السريعة على JVM هي شبكة الأمان الحقيقية لتطبيقات Kotlin؛ وبفضل حقن الاعتماديات (Fakes) ومكتبة kotlinx-coroutines-test يمكنك اختبار الزمن الافتراضي والكوروتينات والتدفقات في أجزاء من الثانية دون محاكي.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تفضيل الكائنات المزيفة (Fakes) وحقن الاعتماديات عبر المنشئ",
                explanation = "عندما يعتمد ViewModel أو UseCase على واجهة CourseRepository محقونة في المنشئ، يمكنك في الاختبار تمرير FakeCourseRepository بسيط يعمل في الذاكرة ويتحكم بحالات النجاح والفشل بوضوح كامل دون تعقيد أطر الـ Mocking الثقيلة.",
                tip = "اجعل كلاس الـ Fake يطبّق نفس الواجهة الحقيقية مع متغير shouldFail: Boolean لاختبار مسارات الخطأ بسهولة."
            ),
            DeepDiveSection(
                title = "اختبار دوال suspend والزمن الافتراضي عبر runTest",
                explanation = "تُشغّل runTest { ... } الكود داخل TestScope يتخطى delay(10_000) تلقائياً بالزمن الافتراضي! فلا ينتظر الاختبار 10 ثوانٍ حقيقية بل ينتهي في 2 ملي ثانية وبنتائج حتمية 100%.",
                tip = "احقن CoroutineDispatcher واستبدله في الاختبار بـ StandardTestDispatcher(testScheduler) مع advanceUntilIdle()."
            ),
            DeepDiveSection(
                title = "اختبار انبعاثات Flow و StateFlow بدقة",
                explanation = "يمكن اختبار التدفقات الباردة مباشرة بـ flow.toList() أو first()، ولاختبار StateFlow داخل ViewModel اجمع القيم في backgroundScope.launch { vm.uiState.toList(emissions) } ثم استدعِ الإجراء وتحقق من تسلسل Loading -> Content.",
                tip = "استخدام backgroundScope داخل runTest يُلغي تجميع StateFlow تلقائياً في نهاية الاختبار كي لا يعلق الاختبار للأبد."
            ),
            DeepDiveSection(
                title = "تغطية حالات الحافة (Edge Cases) والاختبار السريع",
                explanation = "اختبر دائماً القوائم الفارغة، القيم الحدية (0 وسالب وأقصى قيمة)، النصوص العربية ذات المسافات، فشل الشبكة، وإلغاء الكوروتين في منتصف التنفيذ — باتباع نمط Given / When / Then الواضح.",
                tip = "سمِّ دوال الاختبار بأسماء وصفية واضحة تشرح السلوك المتوقع مثل `when score is negative then throws IllegalArgumentException`."
            )
        ),
        codeExample = """
interface ScoreSource {
    suspend fun fetchScore(userId: String): Int
}

class FakeScoreSource(private val stubScore: Int) : ScoreSource {
    override suspend fun fetchScore(userId: String): Int = stubScore
}

class ScoreEvaluator(private val source: ScoreSource) {
    suspend fun isPassed(userId: String): Boolean = source.fetchScore(userId) >= 60
}

fun main() {
    val fake = FakeScoreSource(stubScore = 88)
    println("Fake جاهز للاختبار السريع بدون شبكة: ${'$'}{fake::class.simpleName}")
}
        """.trimIndent(),
        expectedOutput = "Fake جاهز للاختبار السريع بدون شبكة: FakeScoreSource",
        quiz = LessonQuiz(
            question = "لماذا نستخدم backgroundScope.launch عند تجميع StateFlow لا نهائي داخل اختبار runTest؟",
            options = listOf(
                "لأن backgroundScope يُلغي الكوروتين تلقائياً فور انتهاء جسم الاختبار فلا يعلق الاختبار منتظراً إغلاق StateFlow",
                "لأنه يشغل الاختبار على جهاز أندرويد حقيقي",
                "لأنه يمنع StateFlow من إرسال أي تحديثات",
                "لأنه يحوّل StateFlow إلى قائمة ثابتة قبل التشغيل"
            ),
            correctIndex = 0,
            explanationAr = "بما أن StateFlow لا يكتمل أبداً تلقائياً، فإن جمعه في backgroundScope يمنع تعليق runTest عند انتهاء الاختبار."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_a8",
        levelId = LevelId.ADVANCED,
        orderInLevel = 8,
        title = "ميزات Kotlin 2.x الحديثة والـ Multiplatform ومعايير الإنتاج",
        subtitle = "مترجم K2 وتحسينات Smart Casts، معمارية Kotlin Multiplatform (KMP)، توافقية Java، وتدقيق الإنتاج",
        durationMinutes = 24,
        coreConcept = "مع إطلاق Kotlin 2.x ومترجم K2، أصبحت Kotlin لغة متعددة المنصات بامتياز (Android و iOS والويب والخوادم) بترجمة أسرع بمرتين وتحليل تدفق أذكى للأنواع وأدوات جودة إنتاجية ناضجة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "مترجم K2 الحديث وتحسينات Smart Casts",
                explanation = "يُسرّع مترجم K2 في Kotlin 2.x زمن البناء بشكل ملحوظ ويقدّم Smart Casts أذكى بكثير (مثل تذكّر فحص النوع في متغيرات محلية منطقية val isReady = state is Ready، وتحسين فحص العقود والـ inline lambdas).",
                tip = "استفد من الميزات الحديثة المدمجة: Enum.entries، نطاق ..<، data object، و HexFormat القياسية."
            ),
            DeepDiveSection(
                title = "مشاركة الكود عبر المنصات بـ Kotlin Multiplatform (KMP)",
                explanation = "تتيح KMP كتابة طبقة النطاق والمستودعات و Ktor و kotlinx.serialization و Coroutines مرة واحدة في وحدة shared ثم مشاركتها بين Android و iOS و Desktop و Web، مع ربط قدرات النظام الخاصة عبر كلمتي expect و actual.",
                tip = "الحفاظ على طبقة Domain/Data خالية من مكتبات android.* اليوم يجعل تطبيقك جاهزاً لـ KMP مستقبلاً دون إعادة كتابة."
            ),
            DeepDiveSection(
                title = "التوافقية الاحترافية مع Java (@JvmOverloads, @JvmStatic, @JvmField)",
                explanation = "عند استدعاء كود Kotlin من Java: يُولّد @JvmOverloads نسخ دوال للمعاملات الافتراضية، ويكشف @JvmStatic دوال companion object كدوال static حقيقية، ويصرح @Throws بالاستثناءات المتوقعة لمترجم Java.",
                tip = "انتبه عند استدعاء دوال Java من Kotlin لما يسمى Platform Types (مثل String!)؛ حدد نوعها الصريح String? فوراً عند حدود الاستدعاء."
            ),
            DeepDiveSection(
                title = "قائمة تدقيق الإنتاج (Quality & Release Checklist)",
                explanation = "قبل شحن أي تطبيق Kotlin للإنتاج: فعّل التحليل الساكن (ktlint / Detekt)، أزل جميع استخدامات !! و GlobalScope، تحقق من إعادة رمي CancellationException، حافظ على R8/ProGuard مع @Keep أو @Serializable، وتأكد من نجاح جميع اختبارات الوحدة.",
                tip = "التزم ببساطة الكود ووضوحه؛ أفضل كود Kotlin هو الكود الذي يفهمه زميلك من القراءة الأولى دون تعقيد مصطنع."
            )
        ),
        codeExample = """
sealed interface PlatformInfo {
    data object Android : PlatformInfo
    data object MultiplatformShared : PlatformInfo
}

class ReleaseAudit @JvmOverloads constructor(
    val appName: String,
    val strictNullSafety: Boolean = true,
    val k2Enabled: Boolean = true
) {
    fun report(platform: PlatformInfo): String {
        val ready = strictNullSafety && k2Enabled
        val target = when (platform) {
            PlatformInfo.Android -> "Android ART"
            PlatformInfo.MultiplatformShared -> "KMP Shared"
        }
        return "${'$'}appName [${'$'}target] -> جاهز للإنتاج: ${'$'}ready"
    }
}

fun main() {
    println(ReleaseAudit("Rawaj Academy").report(PlatformInfo.MultiplatformShared))
}
        """.trimIndent(),
        expectedOutput = "Rawaj Academy [KMP Shared] -> جاهز للإنتاج: true",
        quiz = LessonQuiz(
            question = "ما الكلمتان المفتاحيتان في Kotlin Multiplatform لتعريف واجهة مشتركة ثم تنفيذها بشكل خاص بكل نظام (Android/iOS)؟",
            options = listOf(
                "expect في الكود المشترك و actual في تنفيذ كل منصة",
                "abstract و platform",
                "shared و nativeImpl",
                "open و target"
            ),
            correctIndex = 0,
            explanationAr = "تستخدم KMP آلية expect / actual لتعريف الإعلان في commonMain وتوفير التنفيذ الخاص بكل منصة في androidMain و iosMain."
        ),
        track = DiplomaTrack.KOTLIN
    )
)
