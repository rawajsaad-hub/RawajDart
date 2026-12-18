package com.example.data.curriculum

internal val ktAdvancedLessonsPart1: List<DartLesson> = listOf(
    DartLesson(
        id = "kt_a1",
        levelId = LevelId.ADVANCED,
        orderInLevel = 1,
        title = "أساسيات Kotlin Coroutines والتزامن المنظم (Structured Concurrency)",
        subtitle = "آلية suspend بدون حجب الخيط، الفرق بين launch و async/await، الموزعات Dispatchers، و coroutineScope",
        durationMinutes = 26,
        coreConcept = "تُتيح Kotlin Coroutines تشغيل آلاف المهام المتزامنة بخفة فائقة عبر دوال suspend التي توقف التنفيذ دون حجب الخيط، مع التزامن المنظم (Structured Concurrency) الذي يضمن إلغاء كل مهمة فرعية تلقائياً مع نطاقها الأب.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "كيف تعمل دالة suspend دون تجميد الخيط الرئيسي؟",
                explanation = "على عكس Thread.sleep() التي تحجز الخيط وتجمد الواجهة، يحوّل المترجم دالة suspend إلى آلة حالات (Continuation) تحرّر الخيط أثناء انتظار الشبكة أو delay() ثم تستأنف من نفس السطر فور جاهزية النتيجة.",
                tip = "اجعل دوال suspend آمنة الاستدعاء من الخيط الرئيسي (Main-Safe) بنقل العمل الثقيل داخلها عبر withContext."
            ),
            DeepDiveSection(
                title = "بناة الكوروتين: launch مقابل async و await",
                explanation = "يُستخدم launch لإطلاق مهمة لا تُعيد نتيجة (Fire-and-forget) ويُرجع Job للتحكم بإلغائها؛ بينما يُستخدم async لحساب نتيجة بالتوازي ويُرجع Deferred<T> تُقرأ نتيجته عبر await() أو awaitAll().",
                tip = "لجلب مصدرين مستقلين بالتوازي، افتح coroutineScope وابدأهما معاً بـ async قبل استدعاء await() لكل منهما."
            ),
            DeepDiveSection(
                title = "الموزعات Dispatchers وتبديل السياق بـ withContext",
                explanation = "يُشغّل Dispatchers.Main تحديثات واجهة المستخدم، ويُشغّل Dispatchers.IO عمليات الشبكة والملفات وقواعد البيانات، بينما يُشغّل Dispatchers.Default الحسابات الكثيفة للمعالج (فرز، JSON ضخم). وتبدّل withContext(Dispatchers.IO) السياق بأمان وتعيد النتيجة.",
                tip = "احقن الـ Dispatchers عبر المنشئ (Constructor Injection) بدلاً من كتابة Dispatchers.IO صلبة كي يسهل اختبار الكود."
            ),
            DeepDiveSection(
                title = "التزامن المنظم (Structured Concurrency) وتجنب GlobalScope",
                explanation = "كل كوروتين يجب أن يعيش داخل CoroutineScope مرتبط بدورة حياة واضحة (مثل viewModelScope أو coroutineScope). تجنب GlobalScope تماماً لأنها تسبب تسرب مهام تستمر بالعمل حتى بعد إغلاق الشاشة!",
                tip = "كتلة coroutineScope { ... } لا تعود إلا بعد اكتمال جميع الكوروتينات الفرعية بداخلها."
            )
        ),
        codeExample = """
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

suspend fun fetchProfile(id: String): String = withContext(Dispatchers.IO) {
    delay(50)
    "ملف الطالب #${'$'}id"
}

suspend fun fetchProgress(id: String): Int = withContext(Dispatchers.IO) {
    delay(50)
    85
}

suspend fun loadStudentSummary(id: String): String = coroutineScope {
    val profileDeferred = async { fetchProfile(id) }
    val progressDeferred = async { fetchProgress(id) }
    "${'$'}{profileDeferred.await()} — التقدم: ${'$'}{progressDeferred.await()}%"
}
        """.trimIndent(),
        expectedOutput = "ملف الطالب #101 — التقدم: 85%",
        quiz = LessonQuiz(
            question = "ما الموزّع (Dispatcher) الأنسب لتنفيذ عملية فرز معقدة أو ضغط صورة كثيفة الاستهلاك للمعالج CPU؟",
            options = listOf(
                "Dispatchers.Default",
                "Dispatchers.Main",
                "Dispatchers.Unconfined",
                "GlobalScope.Main"
            ),
            correctIndex = 0,
            explanationAr = "Dispatchers.Default مضبوط بعدد أنوية المعالج للعمليات الحسابية الثقيلة، بينما Dispatchers.IO لعمليات الإدخال والإخراج والشبكة."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_a2",
        levelId = LevelId.ADVANCED,
        orderInLevel = 2,
        title = "الإلغاء الآمن ومعالجة استثناءات الكوروتين (Cancellation & Supervision)",
        subtitle = "الإلغاء التعاوني ensureActive()، الفرق بين coroutineScope و supervisorScope، و NonCancellable",
        durationMinutes = 26,
        coreConcept = "الإلغاء في Kotlin Coroutines تعاوني ومنظم؛ وإتقان الفرق بين coroutineScope و supervisorScope وحماية عمليات التنظيف بـ NonCancellable يمنع الأعطال المتسلسلة وتسرب الموارد في التطبيقات الحقيقية.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الإلغاء التعاوني (Cooperative Cancellation)",
                explanation = "دوال المكتبة مثل delay() و withContext تفحص الإلغاء تلقائياً. أما الحلقات الحسابية المكثفة فلا تتوقف عند job.cancel() إلا إذا تعاونت عبر استدعاء ensureActive() أو yield() أو فحص while (isActive).",
                tip = "أضف ensureActive() في بداية كل دورة من أي حلقة ثقيلة داخل دالة suspend للاستجابة الفورية للإلغاء."
            ),
            DeepDiveSection(
                title = "coroutineScope مقابل supervisorScope عند فشل الأبناء",
                explanation = "في coroutineScope يؤدي فشل ابن واحد إلى إلغاء جميع الإخوة والأب فوراً (ممتاز للمهام المترابطة). أما في supervisorScope (و SupervisorJob) ففشل ابن واحد لا يُلغي بقية الأبناء المستقلين — مثل أقسام شاشة رئيسية مستقلة.",
                tip = "يستخدم viewModelScope داخلياً SupervisorJob حتى لا يوقف فشل عملية واحدة بقية عمليات نفس ViewModel."
            ),
            DeepDiveSection(
                title = "المهلات الزمنية الآمنة (withTimeoutOrNull)",
                explanation = "تُحدد withTimeout(5_000) مهلة زمنية وترمي TimeoutCancellationException عند انتهائها، بينما تُعيد withTimeoutOrNull(5_000) القيمة null بأمان دون استثناء لتتمكن من تقديم قيمة بديلة عبر ?:.",
                tip = "فضّل withTimeoutOrNull مع ?: على withTimeout لتجنب أخطاء الإلغاء غير المتوقعة في السلاسل المتداخلة."
            ),
            DeepDiveSection(
                title = "التنظيف الحرج عبر withContext(NonCancellable)",
                explanation = "داخل كتلة finally لكوروتين مُلغى، أي استدعاء suspend عادي سيفشل فوراً بإلغاء! لذلك نُغلف خطوة التنظيف الحرجة (مثل مسح جلسة أو إغلاق اتصال أو signOut) داخل withContext(NonCancellable) { ... }.",
                tip = "استخدم NonCancellable فقط لخطوات التنظيف القصيرة داخل finally أو تسجيل الخروج، لا للمهام الطويلة."
            )
        ),
        codeExample = """
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

suspend fun safeBatchProcess(items: List<String>, onCleanup: suspend () -> Unit): List<String> =
    supervisorScope {
        try {
            items.mapNotNull { item ->
                ensureActive()
                withTimeoutOrNull(1_000) { "تمت معالجة: ${'$'}item" }
            }
        } catch (ce: CancellationException) {
            throw ce
        } finally {
            withContext(NonCancellable) { onCleanup() }
        }
    }
        """.trimIndent(),
        expectedOutput = "معالجة آمنة مع إلغاء تعاوني ومهلة زمنية وتنظيف مضمون بـ NonCancellable",
        quiz = LessonQuiz(
            question = "لماذا نستخدم supervisorScope بدلاً من coroutineScope عند تحميل قسمين مستقلين في الشاشة الرئيسية؟",
            options = listOf(
                "لأن فشل أحد القسمين في supervisorScope لا يُلغي تحميل القسم الآخر المستقل",
                "لأن supervisorScope يشغل الكود على الخيط الرئيسي دائماً",
                "لأن coroutineScope لا يدعم async و await",
                "لأن supervisorScope يمنع حدوث أي استثناءات تماماً"
            ),
            correctIndex = 0,
            explanationAr = "في supervisorScope يقتصر الفشل على الابن المعطوب فقط ولا ينتقل لإلغاء باقي الأبناء."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_a3",
        levelId = LevelId.ADVANCED,
        orderInLevel = 3,
        title = "التدفقات الباردة وعوامل التحويل (Kotlin Cold Flows & Operators)",
        subtitle = "بناء flow {} و flowOn، عوامل debounce و flatMapLatest للبحث، دمج combine، و callbackFlow",
        durationMinutes = 28,
        coreConcept = "التدفق (Flow<T>) هو تيار غير متزامن من القيم المتتالية يُبث بشكل بارد (Cold) عند وجود مستهلك فقط، ويوفّر ترسانة من العوامل التفاعلية التي تجعل معالجة البحث الحي وبيانات Firestore/Room في غاية الأناقة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "طبيعة Cold Flow وضبط سياق التنفيذ بـ flowOn",
                explanation = "لا يبدأ كود flow { emit(...) } بالتنفيذ حتى يستدعي أحد collect {}. ويُغيّر العامل flowOn(Dispatchers.IO) خيط التنفيذ لكل ما فوقه (Upstream) فقط، مع بقاء المستهلك على سياقه الآمن (مثل Main).",
                tip = "لا تستخدم أبداً withContext لتغيير السياق حول emit() داخل flow {}؛ استخدم flowOn() خارج الباني."
            ),
            DeepDiveSection(
                title = "سلسلة البحث الاحترافية: debounce و distinctUntilChanged و flatMapLatest",
                explanation = "للبحث الفوري في أندرويد نجمع: queryFlow.debounce(300).distinctUntilChanged().flatMapLatest { q -> repo.search(q) }. حيث يلغي flatMapLatest تلقائياً طلب البحث القديم فور كتابة حرف جديد فيمنع سباقات البيانات!",
                tip = "تذكّر الفرق: flatMapConcat متسلسل، flatMapMerge متوازٍ، و flatMapLatest يُبقي أحدث طلب فقط."
            ),
            DeepDiveSection(
                title = "دمج عدة مصادر بيانات عبر combine و zip و catch",
                explanation = "يُصدر combine(lessonsFlow, filterFlow) { lessons, filter -> ... } قيمة جديدة كلما تغيّر أي من التدفقين (أساسي لبناء UiState موحّد). ويعالج العامل .catch { e -> emit(Error(e)) } أخطاء المنبع بأمان دون كسر التجميع.",
                tip = "العامل catch يلتقط أخطاء ما قبله (Upstream) فقط ولا يلتقط CancellationException."
            ),
            DeepDiveSection(
                title = "تحويل المستمعات التقليدية إلى Flow عبر callbackFlow و awaitClose",
                explanation = "لربط مستمع لحظي (مثل Firestore addSnapshotListener أو مستشعر) بـ Flow نستخدم callbackFlow { ... trySend(data); awaitClose { listener.remove() } } لضمان إغلاق المستمع تلقائياً فور إلغاء التجميع.",
                tip = "لا تنسَ أبداً كتلة awaitClose داخل callbackFlow وإلا سيتوقف التدفق فوراً أو يتسرب المستمع."
            )
        ),
        codeExample = """
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

fun observeCourseNames(): Flow<List<String>> = flow {
    emit(listOf("Kotlin Basics", "Coroutines", "Jetpack Compose"))
}.flowOn(Dispatchers.IO)

fun filteredCourses(queryFlow: Flow<String>): Flow<List<String>> =
    combine(observeCourseNames(), queryFlow.distinctUntilChanged()) { items, query ->
        if (query.isBlank()) items else items.filter { it.contains(query, ignoreCase = true) }
    }.map { it.sorted() }
     .catch { emit(emptyList()) }
        """.trimIndent(),
        expectedOutput = "تدفق بارد يدمج قائمة الدورات مع نص البحث ويصفّيها لحظياً بأمان",
        quiz = LessonQuiz(
            question = "أي عامل تحويل في Kotlin Flow يُلغي الطلب السابق تلقائياً عند وصول قيمة بحث جديدة؟",
            options = listOf("flatMapLatest", "flatMapConcat", "zip", "onEach"),
            correctIndex = 0,
            explanationAr = "flatMapLatest يلغي التدفق الفرعي السابق بمجرد انبعاث قيمة جديدة من المصدر، وهو المعيار للبحث الفوري."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_a4",
        levelId = LevelId.ADVANCED,
        orderInLevel = 4,
        title = "التدفقات الساخنة StateFlow و SharedFlow والقنوات (Hot Streams & Mutex)",
        subtitle = "التحديث الذري بـ StateFlow.update، الأحداث العابرة بـ SharedFlow، التحويل بـ stateIn، و Mutex",
        durationMinutes = 26,
        coreConcept = "بينما تُستخدم التدفقات الباردة في طبقة البيانات، تُعد StateFlow و SharedFlow الركيزة الأساسية لإدارة حالة الواجهة والأحداث العابرة في ViewModel، مع حماية الحالة المشتركة بـ update الذري و Mutex.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "StateFlow لإدارة حالة الواجهة والتحديث الذري .update { }",
                explanation = "يمتلك StateFlow دائماً قيمة حالية (.value) ويُبلّغ المشتركين الجدد بآخر حالة فوراً ويتجاهل القيم المكررة المتساوية. لتحديثه بأمان مع تعدد الكوروتينات استخدم _uiState.update { it.copy(loading = false) } بدلاً من _uiState.value = ...",
                tip = "اكشف للواجهة StateFlow للقراءة فقط عبر val uiState = _uiState.asStateFlow() لتمنع تعديله من خارج ViewModel."
            ),
            DeepDiveSection(
                title = "SharedFlow للأحداث العابرة (One-Off Events)",
                explanation = "الرسائل العابرة (مثل Snackbar أو أمر التنقل) لا ينبغي إعادة عرضها عند تدوير الشاشة! يوفّر MutableSharedFlow(replay = 0, extraBufferCapacity = 1) بثاً فورياً للمشتركين النشطين دون تخزين دائم.",
                tip = "استخدم tryEmit() مع SharedFlow عندما يكون له extraBufferCapacity لتجنب تعليق الكوروتين."
            ),
            DeepDiveSection(
                title = "تحويل Cold Flow إلى StateFlow بذكاء عبر stateIn و WhileSubscribed(5_000)",
                explanation = "تحوّل الدالة flow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading) أي تدفق بارد إلى StateFlow ساخن يوقف الاستماع للخلفية بعد 5 ثوانٍ من خروج التطبيق للخلفية، ويبقيه حياً أثناء تدوير الشاشة!",
                tip = "مهلة 5_000ms في WhileSubscribed هي التوصية الرسمية من فريق أندرويد لتوفير البطارية وتجنب إعادة الجلب عند التدوير."
            ),
            DeepDiveSection(
                title = "مزامنة البيانات المتزامنة عبر Mutex و Channel",
                explanation = "على عكس synchronized التي تحجب الخيط، تُعلّق Mutex.withLock { ... } الكوروتين فقط دون حجب الخيط. وتُستخدم Channel للتواصل المباشر بين منتج ومستهلك (1-to-1) مع تسليم مضمون لكل عنصر مرة واحدة.",
                tip = "لأغلب حالات الواجهة يكفي StateFlow.update؛ واحتفظ بـ Mutex للعمليات غير المتزامنة المركبة على مورد مشترك."
            )
        ),
        codeExample = """
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class CounterUiState(val count: Int = 0, val syncing: Boolean = false)

class CounterController {
    private val _state = MutableStateFlow(CounterUiState())
    val state: StateFlow<CounterUiState> = _state.asStateFlow()
    private val mutex = Mutex()

    suspend fun incrementSafely(delta: Int) = mutex.withLock {
        _state.update { it.copy(count = it.count + delta, syncing = false) }
    }
}
        """.trimIndent(),
        expectedOutput = "تحديث ذري آمن لحالة StateFlow مع قفل غير حاجب Mutex",
        quiz = LessonQuiz(
            question = "لماذا يُفضّل استخدام _uiState.update { it.copy(...) } بدلاً من _uiState.value = _uiState.value.copy(...)؟",
            options = listOf(
                "لأن update() تنفّذ عملية ذرية آمنة للخيوط (Compare-And-Set) تمنع ضياع التحديثات المتزامنة",
                "لأن update() تعمل فقط على الخيط الرئيسي",
                "لأن value = لا تبلّغ واجهة Compose بالتغيير",
                "لأن update() تحفظ الحالة في القرص تلقائياً"
            ),
            correctIndex = 0,
            explanationAr = "الدالة update() تستخدم حلقة CAS ذرية تضمن عدم طمس تحديث كوروتين آخر حدث في نفس اللحظة."
        ),
        track = DiplomaTrack.KOTLIN
    )
)
