package com.example.data.curriculum

/**
 * أسئلة المقابلات التقنية لمسارات Python و Kotlin وتطوير الويب (HTML5 / CSS3 / Bootstrap 5 / JavaScript)
 * موزعة بالتساوي على المستويات الثلاثة (8 Junior + 8 Mid + 8 Senior = 24 سؤالاً إضافياً).
 */
internal object MultiTrackInterviewQuestions {

    val allQuestions: List<InterviewQuestion> = listOf(
        // ==================== PYTHON (6: 2 Junior, 2 Mid, 2 Senior) ====================
        InterviewQuestion(
            id = "iq_py1",
            track = DiplomaTrack.PYTHON,
            level = InterviewLevel.JUNIOR,
            category = InterviewCategory.PYTHON_BACKEND,
            questionAr = "لماذا يُعد استخدام قائمة فارغة كقيمة افتراضية مثل def add(x, items=[]) خطأً شائعاً في Python؟ وكيف تعالجه؟",
            contextHintAr = "فكّر في توقيت تقييم القيم الافتراضية في Python (وقت تعريف الدالة مقابل وقت استدعائها).",
            modelAnswerAr = "في Python تُقيَّم القيم الافتراضية مرة واحدة فقط عند تعريف الدالة (Definition Time) وليس في كل استدعاء. لذلك إذا كانت القيمة الافتراضية كائناً قابلاً للتعديل (Mutable) مثل list أو dict، فإن جميع الاستدعاءات اللاحقة ستتشارك نفس الكائن وتراكم القيم السابقة. الحل القياسي هو استخدام None كقيمة افتراضية وإنشاء قائمة جديدة داخل جسم الدالة.",
            keyPointsAr = listOf(
                "القيمة الافتراضية تُخزَّن في __defaults__ مرة واحدة عند تعريف الدالة.",
                "الكائنات القابلة للتعديل (list, dict, set) تسبب تسرّب حالة غير متوقع بين الاستدعاءات.",
                "النمط الصحيح: items: list[int] | None = None ثم if items is None: items = []."
            ),
            commonMistakeAr = "كتابة if not items: items = [] لأن ذلك يستبدل حتى القائمة الفارغة التي مررها المستدعي عمداً؛ الصحيح فحص items is None.",
            followUpQuestionAr = "ما الفرق بين list و tuple و set من حيث القابلية للتعديل وسرعة البحث (Time Complexity)؟",
            codeExample = """
def add_score(score: int, scores: list[int] | None = None) -> list[int]:
    if scores is None:
        scores = []
    scores.append(score)
    return scores
""".trimIndent()
        ),
        InterviewQuestion(
            id = "iq_py2",
            track = DiplomaTrack.PYTHON,
            level = InterviewLevel.JUNIOR,
            category = InterviewCategory.PYTHON_BACKEND,
            questionAr = "ما الفرق بين المعامل == والمعامل is في Python؟ ومتى نستخدم كلاً منهما؟",
            contextHintAr = "فرّق بين تساوي القيمة (Value Equality) وتطابق الهوية في الذاكرة (Object Identity).",
            modelAnswerAr = "المعامل == يقارن القيم عبر استدعاء الدالة السحرية __eq__، بينما is يقارن هوية الكائنين في الذاكرة (هل يشيران لنفس العنوان عبر id(a) == id(b)). نستخدم == لمقارنة الأرقام والنصوص والقوائم، بينما نستخدم is حصراً مع الكائنات المفردة (Singletons) مثل None و True و False.",
            keyPointsAr = listOf(
                "== يفحص تساوي المحتوى ويمكن تخصيصه في الأصناف عبر __eq__.",
                "is يفحص تطابق المرجع في الذاكرة وهو أسرع وأكثر أماناً عند المقارنة مع None.",
                "قد تعطي a is b نتيجة True مصادفة للأعداد الصغيرة (-5..256) بسبب Integer Caching ولا يجوز الاعتماد عليها."
            ),
            commonMistakeAr = "استخدام is لمقارنة النصوص أو الأعداد الصحيحة الكبيرة، مما ينجح أحياناً ويفشل في الإنتاج.",
            followUpQuestionAr = "ما الفرق بين النسخ السطحي (copy.copy) والنسخ العميق (copy.deepcopy) عند التعامل مع قوائم متداخلة؟",
            codeExample = """
a = [1, 2, 3]
b = [1, 2, 3]
print(a == b)       # True (تساوي القيم)
print(a is b)       # False (كائنان مختلفان في الذاكرة)
print(a is not None) # الأسلوب القياسي وفق PEP 8
""".trimIndent()
        ),
        InterviewQuestion(
            id = "iq_py3",
            track = DiplomaTrack.PYTHON,
            level = InterviewLevel.MID,
            category = InterviewCategory.PYTHON_BACKEND,
            questionAr = "ما فائدة Generators (yield) و Decorators و Context Managers (with) في كتابة كود Python احترافي؟",
            contextHintAr = "اذكر كفاءة الذاكرة (Lazy Evaluation)، إعادة استخدام المنطق المتقاطع، وإدارة الموارد بأمان.",
            modelAnswerAr = "الـ Generator باستخدام yield يولّد العناصر كسولاً (Lazily) عنصراً بعنصر دون تحميل ملايين السجلات في الذاكرة دفعة واحدة. الـ Decorator يغلف دالة لإضافة سلوك مشترك كالتسجيل أو التحقق من الصلاحيات مع استخدام @functools.wraps لحفظ اسم الدالة وتوثيقها. أما Context Manager (with) فيضمن تحرير الموارد كالملفات والاتصالات تلقائياً عبر __enter__ و __exit__ حتى عند حدوث استثناء.",
            keyPointsAr = listOf(
                "yield يوقف تنفيذ الدالة مع حفظ حالتها ويوفر استهلاك الذاكرة O(1) للتيارات الكبيرة.",
                "استخدام @functools.wraps(func) داخل الـ Decorator ضروري لحفظ __name__ و __doc__.",
                "عبارة with أو @contextlib.contextmanager تمنع تسرب مقابض الملفات واتصالات قواعد البيانات."
            ),
            commonMistakeAr = "تحويل Generator ضخم إلى list(gen) دون داعٍ مما يُلغي كامل فائدته في توفير الذاكرة.",
            followUpQuestionAr = "كيف تنشئ Context Manager غير متزامن (async with) لملف أو اتصال شبكة؟",
            codeExample = """
from functools import wraps

def log_call(fn):
    @wraps(fn)
    def wrapper(*args, **kwargs):
        print(f"Calling {fn.__name__}")
        return fn(*args, **kwargs)
    return wrapper
""".trimIndent()
        ),
        InterviewQuestion(
            id = "iq_py4",
            track = DiplomaTrack.PYTHON,
            level = InterviewLevel.MID,
            category = InterviewCategory.PYTHON_BACKEND,
            questionAr = "ما هو الـ GIL في CPython؟ وكيف تختار بين asyncio و threading و multiprocessing؟",
            contextHintAr = "فرّق بوضوح بين المهام المعتمدة على الإدخال/الإخراج (I/O-bound) والمهام الحسابية الثقيلة (CPU-bound).",
            modelAnswerAr = "الـ GIL (Global Interpreter Lock) هو قفل في مفسّر CPython يسمح لخيط واحد فقط بتنفيذ بايت-كود Python في اللحظة الواحدة لحماية عدّادات المراجع. للمهام المعتمدة على الشبكة والملفات (I/O-bound) يتفوق asyncio في التوسع لآلاف الاتصالات المتزامنة بخيط واحد (أو threading للمكتبات المتزامنة). أما للمهام الحسابية الثقيلة (CPU-bound) فنستخدم multiprocessing لتوزيع العمل على أنوية المعالج الحقيقية بذاكرة مستقلة.",
            keyPointsAr = listOf(
                "asyncio: الأفضل لآلاف طلبات I/O المتزامنة بأقل استهلاك للذاكرة (Cooperative Multitasking).",
                "threading: مناسب لمهام I/O مع مكتبات متزامنة قديمة، لكنه محدود بالـ GIL في الحسابات.",
                "multiprocessing: يتجاوز الـ GIL بتشغيل عمليات مستقلة للمهام الحسابية (CPU-bound)."
            ),
            commonMistakeAr = "استخدام requests.get() المتزامنة أو time.sleep() داخل دالة async def مما يجمّد Event Loop بالكامل.",
            followUpQuestionAr = "كيف تشغّل دالة متزامنة ثقيلة داخل تطبيق asyncio دون تجميد حلقة الأحداث؟",
            codeExample = """
import asyncio

async def fetch_all(urls: list[str]):
    # تنفيذ I/O متزامن دون تجميد Event Loop
    return await asyncio.gather(*(fetch_one(u) for u in urls))
""".trimIndent()
        ),
        InterviewQuestion(
            id = "iq_py5",
            track = DiplomaTrack.PYTHON,
            level = InterviewLevel.SENIOR,
            category = InterviewCategory.PYTHON_BACKEND,
            questionAr = "كيف تصمم خدمة API عالية الأداء باستخدام FastAPI و Pydantic؟ وما أثر استخدام async def مقابل def في المسارات؟",
            contextHintAr = "اشرح Dependency Injection والتحقق الصارم بالأنواع، ومتى يستخدم FastAPI الـ Threadpool.",
            modelAnswerAr = "في FastAPI نبني عقود البيانات عبر Pydantic BaseModel للتحقق التلقائي والتوثيق OpenAPI، ونفصل المصادقة وجلسات قاعدة البيانات عبر Depends (Dependency Injection) لتسهيل الاختبار بـ dependency_overrides. نقطة حرجة: المسارات المعرّفة بـ async def تعمل مباشرة على Event Loop لذا يجب أن تكون استدعاءاتها غير متزامنة تماماً (مثل httpx و AsyncSession)، بينما المسارات المعرّفة بـ def العادية يشغّلها FastAPI تلقائياً داخل Threadpool حتى لا تحجب الحلقة.",
            keyPointsAr = listOf(
                "async def + كود I/O متزامن (مثل requests) يحجب الخادم بالكامل؛ استخدم def أو مكتبات async.",
                "فصل طبقة Routers عن Services و Repositories وحقنها عبر Depends().",
                "التحقق الصارم من المدخلات والمخرجات بـ Pydantic لمنع تسريب حقول حساسة مثل password_hash."
            ),
            commonMistakeAr = "وضع كود قاعدة بيانات متزامن داخل مسار async def ظناً أن كلمة async وحدها تسرّع الأداء.",
            followUpQuestionAr = "كيف تتعامل مع المهام الطويلة (مثل توليد PDF أو إرسال البريد) في FastAPI مقارنةً بـ BackgroundTasks و Celery؟"
        ),
        InterviewQuestion(
            id = "iq_py6",
            track = DiplomaTrack.PYTHON,
            level = InterviewLevel.SENIOR,
            category = InterviewCategory.PYTHON_BACKEND,
            questionAr = "كيف تدير Python الذاكرة؟ وما دور Reference Counting و Cyclic GC و __slots__ في تقليل استهلاك الذاكرة؟",
            contextHintAr = "اذكر سبب حاجة Python لجامع قمامة دوري رغم وجود عدّاد المراجع، وفائدة __slots__ مع ملايين الكائنات.",
            modelAnswerAr = "تعتمد CPython أساساً على Reference Counting الذي يحرر الكائن فور وصول عدّاد مراجعِه إلى صفر، وتسانده آلية Generational Cyclic Garbage Collector لاكتشاف الدورات المرجعية (كائنان يشير كل منهما للآخر). وعند إنشاء مئات الآلاف من كائنات البيانات، يؤدي تعريف __slots__ إلى إلغاء قاموس __dict__ الديناميكي لكل نسخة مما يخفض استهلاك الذاكرة بنسبة قد تتجاوز 40-50% ويسرّع الوصول للخصائص.",
            keyPointsAr = listOf(
                "Reference Counting يحرر الذاكرة فوراً لكنه عاجز وحده عن كسر Reference Cycles.",
                "Cyclic GC يعمل على 3 أجيال (Generations 0/1/2) لتحرير الكائنات الدورية.",
                "__slots__ أو @dataclass(slots=True) يقلص حجم الكائن ويمنع إضافة خصائص عشوائية."
            ),
            commonMistakeAr = "الاعتقاد بأن del x يحذف الكائن فوراً من الذاكرة؛ الصحيح أنه ينقص عدّاد المراجع فقط ولا يحرره إن وُجد مرجع آخر.",
            followUpQuestionAr = "كيف تكتشف تسرب الذاكرة (Memory Leak) أو عنق الزجاجة في خدمة Python إنتاجية باستخدام tracemalloc أو cProfile؟"
        ),

        // ==================== KOTLIN (6: 2 Junior, 2 Mid, 2 Senior) ====================
        InterviewQuestion(
            id = "iq_kt1",
            track = DiplomaTrack.KOTLIN,
            level = InterviewLevel.JUNIOR,
            category = InterviewCategory.KOTLIN_ANDROID,
            questionAr = "ما الفرق بين val و var و const val في Kotlin؟ وكيف تعالج القيم الفارغة (Null Safety) بأمان؟",
            contextHintAr = "فرّق بين القراءة فقط وقت التشغيل والثابت وقت الترجمة، وتحدّث عن ?. و ?: و let.",
            modelAnswerAr = "val مرجع للقراءة فقط يُسند مرة واحدة وقت التشغيل (Read-only)، و var قابل لإعادة الإسناد، بينما const val ثابت وقت الترجمة (Compile-time constant) للأنواع الأولية و String على مستوى الملف أو object. في Null Safety يميز المترجم بين String و String?، ونستخدم ?. للاستدعاء الآمن، و ?: (Elvis) للقيمة البديلة، و ?.let للتنفيذ عند عدم كونها null مع تجنب !! إلا في حالات نادرة مضمونة.",
            keyPointsAr = listOf(
                "val يعني مرجعاً ثابتاً وليس بالضرورة كائناً غير قابل للتعديل (مثل mutableListOf).",
                "const val يُضمَّن مباشرة وقت الترجمة دون إنشاء Getter في البايت-كود.",
                "استخدام ?. و ?: و requireNotNull() أفضل وأوضح من !! العشوائية."
            ),
            commonMistakeAr = "الخلط بين val و Immutable، أو استخدام !! في كل مكان مما يعيد NullPointerException.",
            followUpQuestionAr = "ما الفرق بين lateinit var و by lazy ومتى تختار أياً منهما؟",
            codeExample = """
const val MAX_RETRY = 3
val title: String? = loadTitle()
val safeTitle = title?.trim()?.ifEmpty { null } ?: "عنوان افتراضي"
""".trimIndent()
        ),
        InterviewQuestion(
            id = "iq_kt2",
            track = DiplomaTrack.KOTLIN,
            level = InterviewLevel.JUNIOR,
            category = InterviewCategory.KOTLIN_ANDROID,
            questionAr = "ما الفرق بين data class و sealed class / sealed interface في Kotlin؟ ومتى نستخدمهما معاً؟",
            contextHintAr = "فكّر في الدوال المولدة تلقائياً في data class، وفحص الاكتمال (Exhaustive when) في sealed.",
            modelAnswerAr = "data class مخصصة لحمل البيانات وتولّد تلقائياً equals و hashCode و toString و copy و componentN بناءً على معاملات المنشئ الأساسي. أما sealed class / sealed interface فتقيد التسلسل الهرمي للأنواع الفرعية داخل نفس الحزمة والوحدة، مما يمكّن المترجم من ضمان تغطية جميع الحالات داخل تعبير when دون فرع else. جمعهما معاً هو النمط الذهبي لتمثيل UiState (Loading, Success(data), Error(msg)).",
            keyPointsAr = listOf(
                "data class تسهل المقارنة البنيوية والنسخ الآمن عبر copy() في الحالة غير القابلة للتعديل.",
                "sealed interface أخف وزناً وتسمح للكائنات بتطبيق أكثر من عقد مع ضمان Exhaustive when.",
                "استخدام data object للحالات الخالية من البيانات مثل Loading يحسّن toString والأداء."
            ),
            commonMistakeAr = "وضع خصائص مهمة داخل جسم data class بدل المنشئ الأساسي، فتُستثنى تلقائياً من equals و hashCode و copy.",
            followUpQuestionAr = "متى تفضّل enum class على sealed interface؟",
            codeExample = """
sealed interface UiState {
    data object Loading : UiState
    data class Success(val items: List<String>) : UiState
    data class Error(val message: String) : UiState
}
""".trimIndent()
        ),
        InterviewQuestion(
            id = "iq_kt3",
            track = DiplomaTrack.KOTLIN,
            level = InterviewLevel.MID,
            category = InterviewCategory.KOTLIN_ANDROID,
            questionAr = "اشرح مفهوم التزامن المنظّم (Structured Concurrency) في Kotlin Coroutines، وما الفرق بين launch و async و Dispatchers؟",
            contextHintAr = "تحدّث عن CoroutineScope، إلغاء الأب للأبناء، انتشار الاستثناءات، وخطر GlobalScope.",
            modelAnswerAr = "التزامن المنظّم يربط كل Coroutine بنطاق محدد (مثل viewModelScope) بحيث لا ينتهي الأب قبل أبنائه، وإلغاء النطاق يُلغي تلقائياً جميع العمليات الفرعية لمنع تسرب الذاكرة. launch تبدأ عملاً لا يعيد قيمة وتعيد Job، بينما async تعيد Deferred<T> ننتظر نتيجته بـ await(). ونختار Dispatchers.Main للواجهة، Dispatchers.IO للشبكة والملفات، و Dispatchers.Default للحسابات الثقيلة.",
            keyPointsAr = listOf(
                "تجنّب GlobalScope لأنه يعيش طوال عمر التطبيق ولا يُلغى مع الشاشة.",
                "لا تبتلع CancellationException داخل catch(e: Exception)؛ أعد رميها دائماً.",
                "استخدام withContext(Dispatchers.IO) داخل الدوال المعلّقة يجعلها Main-Safe."
            ),
            commonMistakeAr = "كتابة catch (e: Exception) التي تبتلع CancellationException فتفشل عملية إلغاء الـ Coroutine.",
            followUpQuestionAr = "ما الفرق بين coroutineScope و supervisorScope عند فشل أحد الأبناء؟",
            codeExample = """
suspend fun loadProfile(id: String): Profile = withContext(Dispatchers.IO) {
    api.fetchProfile(id)
}
""".trimIndent()
        ),
        InterviewQuestion(
            id = "iq_kt4",
            track = DiplomaTrack.KOTLIN,
            level = InterviewLevel.MID,
            category = InterviewCategory.KOTLIN_ANDROID,
            questionAr = "ما الفرق بين Flow و StateFlow و SharedFlow في أندرويد؟ ولماذا نستخدم collectAsStateWithLifecycle؟",
            contextHintAr = "قارن بين Cold Stream و Hot Stream، حفظ آخر قيمة، وتكرار القيم المتطابقة، ودورة حياة الشاشة.",
            modelAnswerAr = "Flow هو تيار بارد (Cold) لا يبدأ العمل إلا عند وجود جامع (Collector) ويُنشئ تنفيذاً مستقلاً لكل جامع. StateFlow هو تيار ساخن (Hot) يحمل دائماً آخر حالة ويمنع تكرار القيمة المتطابقة (Conflated + Distinct)، لذا هو المثالي لـ UiState. أما SharedFlow فهو ساخن قابل لضبط replay ومناسب للأحداث اللحظية (مثل التنقل أو Snackbar). ونستخدم collectAsStateWithLifecycle() في Compose لإيقاف الجمع تلقائياً عندما يذهب التطبيق للخلفية.",
            keyPointsAr = listOf(
                "Flow (Cold): يبدأ عند collect؛ StateFlow/SharedFlow (Hot): يبثان لعدة مشتركين.",
                "StateFlow يتطلب قيمة ابتدائية ويحفظ آخر قيمة ويعيدها لأي مشترك جديد.",
                "collectAsStateWithLifecycle يوقف الاستهلاك في حالة STOPPED لتوفير البطارية والموارد."
            ),
            commonMistakeAr = "استخدام StateFlow لأحداث لمرة واحدة مثل فتح رسالة خطأ، مما يؤدي لإعادة ظهورها عند تدوير الشاشة إن لم تُصفَّر.",
            followUpQuestionAr = "متى نستخدم SharingStarted.WhileSubscribed(5_000) مع stateIn()؟"
        ),
        InterviewQuestion(
            id = "iq_kt5",
            track = DiplomaTrack.KOTLIN,
            level = InterviewLevel.SENIOR,
            category = InterviewCategory.KOTLIN_ANDROID,
            questionAr = "كيف تعمل الكلمات المفتاحية inline و noinline و crossinline و reified في Kotlin؟ وما أثرها على أداء JVM؟",
            contextHintAr = "اذكر كلفة كائنات Lambda، مسح الأنواع (Type Erasure) في JVM، و Non-local returns.",
            modelAnswerAr = "الدوال ذات المعاملات الـ Lambda تنشئ عادةً كائنات Function في الذاكرة؛ وسم الدالة بـ inline ينسخ جسمها وجسم الـ Lambda مباشرة في مكان الاستدعاء فيلغي تخصيص الكائن. تتيح inline استخدام reified للاحتفاظ بنوع المعامل العام وقت التشغيل وتجاوز Type Erasure (مثل is T أو T::class.java). نستخدم noinline لاستثناء Lambda نريد تخزينها كمتغير، و crossinline لمنع return غير محلي عند تمرير الـ Lambda لسياق تنفيذ آخر.",
            keyPointsAr = listOf(
                "inline تلغي كلفة تخصيص كائنات Function وتسمح بـ Non-local return.",
                "reified تعمل فقط مع inline وتتيح فحص النوع العام وقت التشغيل دون تمرير Class<T>.",
                "تجنّب وضع inline على دوال ضخمة بلا Lambdas لأن ذلك يضخّم حجم البايت-كود."
            ),
            commonMistakeAr = "وضع inline على كل دالة ظناً أنها تسرّع الكود دائماً، مما يزيد حجم DEX دون فائدة إذا لم توجد معاملات دالية.",
            followUpQuestionAr = "كيف تستخدم inline + reified لبناء دالة parseJson<T>() أو startActivity<T>() نظيفة؟",
            codeExample = """
inline fun <reified T> List<*>.filterInstancesOf(): List<T> =
    filter { it is T }.map { it as T }
""".trimIndent()
        ),
        InterviewQuestion(
            id = "iq_kt6",
            track = DiplomaTrack.KOTLIN,
            level = InterviewLevel.SENIOR,
            category = InterviewCategory.KOTLIN_ANDROID,
            questionAr = "كيف تحسّن أداء إعادة التركيب (Recomposition) في Jetpack Compose وتتجنب إعادة البناء غير الضرورية؟",
            contextHintAr = "غطِّ State Hoisting، مفاتيح LazyColumn، قراءة الحالة متأخراً (Deferring Reads)، و derivedStateOf والاستقرار (Stability).",
            modelAnswerAr = "في Compose نحقّق سلاسة الأداء عبر: رفع الحالة للمستوى المناسب (State Hoisting)، استخدام keys مستقرة في LazyColumn، تأجيل قراءة الحالة لأعمق مرحلة ممكنة (مثل تمرير Lambda لـ Modifier.offset { ... } بدلاً من تمرير القيمة مباشرة في مرحلة التركيب)، استخدام derivedStateOf للحالات المشتقة سريعة التغير كحالة التمرير، وضمان استقرار نماذج البيانات (Immutable/data class بحقول val) ليتمكن المترجم من تخطي (Skipping) المكونات التي لم تتغير مدخلاتها.",
            keyPointsAr = listOf(
                "تأجيل قراءة State لمرحلتي Layout/Draw يتجنب إعادة التركيب كلياً.",
                "استخدام derivedStateOf عند الاعتماد على حالة تتغير أسرع من الحاجة الفعلية للواجهة.",
                "تجنّب إنشاء كائنات ثقيلة أو فرز قوائم داخل Composable بدون remember(keys)."
            ),
            commonMistakeAr = "تغيير قائمة MutableList في مكانها دون إنشاء قائمة جديدة، فلا يلاحظ Compose التغيير ولا يعيد الرسم.",
            followUpQuestionAr = "ما الفرق بين remember و rememberSaveable ومتى تفشل rememberSaveable؟"
        ),

        // ==================== WEB: HTML5, CSS3, BOOTSTRAP 5, JAVASCRIPT (12: 4J, 4M, 4S) ====================
        InterviewQuestion(
            id = "iq_web1",
            track = DiplomaTrack.HTML,
            level = InterviewLevel.JUNIOR,
            category = InterviewCategory.WEB_FRONTEND,
            questionAr = "ما أهمية الوسوم الدلالية (Semantic HTML5) مثل <main> و <article> و <nav> و <header> بدلاً من الاعتماد على <div> فقط؟",
            contextHintAr = "تحدّث عن إتاحة الوصول (Accessibility/Screen Readers)، تحسين محركات البحث (SEO)، وسهولة صيانة الكود.",
            modelAnswerAr = "الوسوم الدلالية تعطي معنىً بنيوياً واضحاً لمحتوى الصفحة وليس مجرد مظهر. قارئات الشاشة تعتمد عليها لتنقل ذوي الإعاقة البصرية بسرعة بين <nav> و <main> و <footer>، ومحركات البحث تفهم أولوية المحتوى بوضوح أكبر مما يحسّن الـ SEO، كما يصبح الكود أسهل قراءةً وصيانةً لفرق التطوير.",
            keyPointsAr = listOf(
                "تحسين Accessibility عبر Landmarks تلقائية (main, nav, header, footer, aside).",
                "تعزيز SEO بمساعدة الزواحف على التمييز بين المحتوى الرئيسي والمحتوى الجانبي.",
                "استخدام <button> للإجراءات و <a href> للتنقل لضمان دعم لوحة المفاتيح افتراضياً."
            ),
            commonMistakeAr = "استخدام <div onclick=\"...\"> كزر، مما يفقده دعم مفتاحي Enter/Space والتركيز بلوحة المفاتيح.",
            followUpQuestionAr = "ما الفرق بين <section> و <article>، ومتى نستخدم <div> بشكل مشروع؟"
        ),
        InterviewQuestion(
            id = "iq_web2",
            track = DiplomaTrack.CSS,
            level = InterviewLevel.JUNIOR,
            category = InterviewCategory.WEB_FRONTEND,
            questionAr = "اشرح نموذج الصندوق (CSS Box Model) والفرق بين content-box و border-box، وكيف تُحسب أولوية المحددات (Specificity)؟",
            contextHintAr = "وضّح تأثير padding و border على العرض الكلي، وترتيب قوة ID و Class و Element.",
            modelAnswerAr = "نموذج الصندوق يتكوّن من Content ثم Padding ثم Border ثم Margin. في القيمة الافتراضية content-box يُضاف padding و border فوق width فيكبر العنصر، أما في border-box فيشمل width كلاً من المحتوى و padding و border مما يجعل التخطيطات المتجاوبة متوقعة ودقيقة. وتُحسب Specificity بوزن ثلاثي (IDs, Classes/Attributes/Pseudo-classes, Elements) مع تفوق الأنماط المضمّنة ثم !important.",
            keyPointsAr = listOf(
                "*, *::before, *::after { box-sizing: border-box; } قاعدة أساسية في كل مشروع حديث.",
                "ترتيب Specificity: Inline Style > ID (#id) > Class (.cls) > Element (div).",
                "تجنّب !important قدر الإمكان لأنه يكسر قابلية التوسع في أنماط CSS."
            ),
            commonMistakeAr = "كتابة محددات عميقة جداً مثل #nav ul li a.active مما يصعّب تعديلها لاحقاً ويجبر الفريق على !important.",
            followUpQuestionAr = "ما الفرق بين الوحدات px و em و rem و vh/dvh في التصميم المتجاوب؟",
            codeExample = """
*, *::before, *::after {
  box-sizing: border-box;
}
.card {
  width: 300px;
  padding: 20px; /* يبقى العرض الكلي 300px بالضبط */
}
""".trimIndent()
        ),
        InterviewQuestion(
            id = "iq_web3",
            track = DiplomaTrack.BOOTSTRAP,
            level = InterviewLevel.JUNIOR,
            category = InterviewCategory.WEB_FRONTEND,
            questionAr = "كيف يعمل نظام الشبكة (12-Column Grid) ونقاط التوقف (Breakpoints) بنهج Mobile-First في Bootstrap 5؟",
            contextHintAr = "اذكر العلاقة بين container و row و col-*، ونقاط التوقف sm/md/lg/xl/xxl، وأداة g-* للمسافات.",
            modelAnswerAr = "يعتمد Bootstrap 5 على Flexbox لتقسيم كل صف (.row) إلى 12 عموداً منطقياً داخل .container أو .container-fluid. ويعمل بنهج Mobile-First: الصنف col-12 يطبَّق افتراضياً من أصغر شاشة، ثم col-md-6 يفعَّل من عرض 768px فأكثر، و col-lg-4 من 992px فأكثر. وتُضبط الفراغات (Gutters) بأصناف g-3 أو gy-4 / gx-3 بدلاً من هوامش يدوية.",
            keyPointsAr = listOf(
                "الهيكل الإلزامي: .container > .row > .col-* لأن .row تستخدم هوامش سالبة تعادل padding الأعمدة.",
                "نقاط التوقف الـ 6: xs (<576), sm (576), md (768), lg (992), xl (1200), xxl (1400).",
                "استخدام row-cols-1 row-cols-md-3 يختصر توزيع البطاقات المتساوية تلقائياً."
            ),
            commonMistakeAr = "وضع أعمدة .col-* مباشرة داخل .container بدون .row، أو وضع padding مباشر على .row مما يكسر المحاذاة.",
            followUpQuestionAr = "ما الفروق الجوهرية بين Bootstrap 5 و Bootstrap 4 (مثل jQuery و RTL و Utilities)؟",
            codeExample = """
<div class="container py-4">
  <div class="row g-3">
    <div class="col-12 col-md-6 col-lg-4">بطاقة 1</div>
    <div class="col-12 col-md-6 col-lg-4">بطاقة 2</div>
  </div>
</div>
""".trimIndent()
        ),
        InterviewQuestion(
            id = "iq_web4",
            track = DiplomaTrack.JAVASCRIPT,
            level = InterviewLevel.JUNIOR,
            category = InterviewCategory.WEB_FRONTEND,
            questionAr = "ما الفرق بين var و let و const في JavaScript؟ وما المقصود بـ Hoisting و Temporal Dead Zone (TDZ)؟",
            contextHintAr = "قارن بين Function Scope و Block Scope، وسلوك الوصول للمتغير قبل سطر تعريفه.",
            modelAnswerAr = "var لها نطاق دالة (Function-scoped) وتُرفع (Hoisted) بقيمة مبدئية undefined مما يسبب أخطاء خفية. أما let و const فلهما نطاق كتلة (Block-scoped داخل {}) وتُرفعان دون تهيئة فتدخلان منطقة Temporal Dead Zone (TDZ) التي ترمي ReferenceError عند قراءتهما قبل التعريف. const تمنع إعادة إسناد المرجع وهي الخيار الافتراضي المفضّل إلا عند الحاجة للتغيير فنستخدم let.",
            keyPointsAr = listOf(
                "استخدم const افتراضياً، و let عند الحاجة لإعادة الإسناد، وتجنّب var في الكود الحديث.",
                "TDZ تحمي المبرمج من استخدام متغير قبل سطر تهيئته.",
                "const مع Object/Array تمنع تغيير المرجع لكنها تسمح بتعديل الخصائص الداخلية."
            ),
            commonMistakeAr = "الاعتقاد بأن let و const لا تخضعان للـ Hoisting؛ الصحيح أنهما تُرفعان في النطاق لكن الوصول لهما محظور خلال TDZ.",
            followUpQuestionAr = "لماذا نفضّل المقارنة الصارمة === على == في JavaScript؟"
        ),
        InterviewQuestion(
            id = "iq_web5",
            track = DiplomaTrack.HTML,
            level = InterviewLevel.MID,
            category = InterviewCategory.WEB_FRONTEND,
            questionAr = "ما الفرق بين تحميل السكربتات عبر <script> العادي و <script defer> و <script async> في HTML5؟",
            contextHintAr = "اربط الإجابة بتحليل DOM (HTML Parsing) وترتيب تنفيذ الملفات المعتمدة على بعضها.",
            modelAnswerAr = "الوسم <script> العادي يوقف تحليل HTML فوراً حتى ينزّل الملف وينفذه مما يؤخر رسم الصفحة. أما async فينزّل الملف بالتوازي لكنه يوقف التحليل فور اكتمال التحميل لينفذه بدون ضمان ترتيب بين عدة ملفات، لذا يناسب سكربتات مستقلة كالتحليلات. أما defer فينزّل بالتوازي دون إيقاف HTML وينفّذ السكربتات بالترتيب بعد اكتمال تحليل DOM وقبل DOMContentLoaded، وهو الخيار الأمثل لسكربتات التطبيق.",
            keyPointsAr = listOf(
                "defer يحفظ ترتيب التنفيذ ولا يعطّل تحليل DOM ويعمل فقط مع السكربتات الخارجية.",
                "async لا يضمن ترتيب التنفيذ؛ أي ملف يصل أولاً يُنفَّذ أولاً.",
                "<script type=\"module\"> يعمل بسلوك defer تلقائياً."
            ),
            commonMistakeAr = "وضع عدة ملفات JS ضخمة بدون defer داخل <head> مما يسبب شاشة بيضاء بطيئة للمستخدم.",
            followUpQuestionAr = "كيف توفّر تحققاً مدمجاً وسهل الوصول في نماذج HTML5 (required, pattern, aria-describedby)؟"
        ),
        InterviewQuestion(
            id = "iq_web6",
            track = DiplomaTrack.CSS,
            level = InterviewLevel.MID,
            category = InterviewCategory.WEB_FRONTEND,
            questionAr = "متى تختار Flexbox ومتى تختار CSS Grid؟ وكيف تبني شبكة بطاقات متجاوبة بدون Media Queries؟",
            contextHintAr = "فرّق بين التخطيط أحادي البعد (1D) وثنائي البعد (2D)، واستخدم repeat(auto-fit, minmax(...)).",
            modelAnswerAr = "Flexbox مصمّم للتخطيط أحادي البعد (صف أو عمود) لتوزيع العناصر ومحاذاة المحتوى مثل شريط التنقل والأزرار. بينما CSS Grid مصمّم للتخطيط ثنائي البعد (صفوف وأعمدة معاً) مثل هيكل الصفحة الكامل وشبكات البطاقات. ويمكن بناء شبكة متجاوبة تلقائياً بدون Media Queries عبر grid-template-columns: repeat(auto-fit, minmax(260px, 1fr)) مع gap.",
            keyPointsAr = listOf(
                "Flexbox = Content-first (محور واحد)؛ CSS Grid = Layout-first (صفوف وأعمدة معاً).",
                "repeat(auto-fit, minmax(min(100%, 260px), 1fr)) تمنع التمرير الأفقي حتى على الشاشات الضيقة.",
                "استخدام clamp(1rem, 2vw, 1.5rem) للخطوط السلسة المتجاوبة."
            ),
            commonMistakeAr = "بناء شبكة بطاقات معقدة بحسابات width: calc(33.3% - 16px) في Flexbox بينما سطر واحد في CSS Grid يحلها بنظافة.",
            followUpQuestionAr = "ما الفرق بين auto-fit و auto-fill داخل دالة repeat() في CSS Grid؟",
            codeExample = """
.cards-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 260px), 1fr));
  gap: 1rem;
}
""".trimIndent()
        ),
        InterviewQuestion(
            id = "iq_web7",
            track = DiplomaTrack.BOOTSTRAP,
            level = InterviewLevel.MID,
            category = InterviewCategory.WEB_FRONTEND,
            questionAr = "كيف تدعم اللغة العربية (RTL) بشكل احترافي في Bootstrap 5؟ وما دور الأصناف المنطقية (Logical Properties)؟",
            contextHintAr = "اذكر dir=\"rtl\" وملف bootstrap.rtl.min.css واستبدال left/right بـ start/end.",
            modelAnswerAr = "لدعم العربية في Bootstrap 5 نضبط <html lang=\"ar\" dir=\"rtl\"> ونحمّل ملف bootstrap.rtl.min.css بدلاً من النسخة العادية، ونعتمد على الأصناف المنطقية الجديدة مثل ms-* و me-* (margin start/end) و ps-*/pe-* و text-start/text-end و float-start/float-end بدلاً من ml/mr القديمة التي أُلغيت في Bootstrap 5؛ بهذا ينقلب التخطيط والهوامش والأيقونات تلقائياً بين العربية والإنجليزية دون تكرار CSS.",
            keyPointsAr = listOf(
                "Bootstrap 5 استبدل ml/mr و pl/pr بـ ms/me و ps/pe لدعم RTL و LTR بملف HTML واحد.",
                "استخدام ملف bootstrap.rtl.min.css يعكس الحواف والـ Offcanvas والقوائم المنسدلة تلقائياً.",
                "تجنّب كتابة margin-left أو text-align: left يدوياً واستخدم الخصائص المنطقية margin-inline-start."
            ),
            commonMistakeAr = "استخدام bootstrap.min.css العادية مع dir=\"rtl\" فقط فتبقى بعض القوائم والحواف والأسهم مقلوبة الاتجاه.",
            followUpQuestionAr = "كيف تتحكم بمكوّن Modal أو Offcanvas برمجياً في Bootstrap 5 عبر JavaScript API بدون jQuery؟"
        ),
        InterviewQuestion(
            id = "iq_web8",
            track = DiplomaTrack.JAVASCRIPT,
            level = InterviewLevel.MID,
            category = InterviewCategory.WEB_FRONTEND,
            questionAr = "ما هو الـ Closure في JavaScript؟ وما علاقته بـ Event Delegation عند التعامل مع قوائم DOM كبيرة؟",
            contextHintAr = "اشرح احتفاظ الدالة الداخلية بنطاقها المعجمي (Lexical Scope)، وتمرير الأحداث للأعلى (Event Bubbling).",
            modelAnswerAr = "الـ Closure هو احتفاظ الدالة الداخلية بإمكانية الوصول إلى متغيرات النطاق الخارجي حتى بعد انتهاء تنفيذ الدالة الخارجية، ويُستخدم لإخفاء البيانات (Encapsulation) و Debounce/Throttle. أما Event Delegation فتستفيد من Event Bubbling بوضع مستمع حدث واحد على العنصر الأب بدلاً من مئات المستمعين على العناصر الفرعية، ثم تحديد العنصر المضغوط بـ event.target.closest() مما يخفض استهلاك الذاكرة ويدعم العناصر المضافة ديناميكياً.",
            keyPointsAr = listOf(
                "Closure يحتفظ بالمرجع للمتغيرات الخارجية (وليس نسخة ثابتة) لذا انتبه داخل الحلقات مع var.",
                "Event Delegation يقلل مستمعي DOM من O(n) إلى O(1) ويعمل تلقائياً مع العناصر المضافة لاحقاً.",
                "استخدم event.target.closest('button[data-id]') لالتقاط النقرة حتى لو ضغط المستخدم على أيقونة داخل الزر."
            ),
            commonMistakeAr = "استخدام event.target مباشرة داخل Event Delegation فتفشل النقرة إذا احتوى الزر على <span> أو <svg> داخلي.",
            followUpQuestionAr = "ما الفرق بين event.preventDefault() و event.stopPropagation()؟",
            codeExample = """
listEl.addEventListener('click', (e) => {
  const btn = e.target.closest('[data-delete-id]');
  if (!btn) return;
  deleteItem(btn.dataset.deleteId);
});
""".trimIndent()
        ),
        InterviewQuestion(
            id = "iq_web9",
            track = DiplomaTrack.HTML,
            level = InterviewLevel.SENIOR,
            category = InterviewCategory.WEB_FRONTEND,
            questionAr = "كيف تحسّن مؤشرات الأداء الأساسية للويب (Core Web Vitals: LCP, INP, CLS) على مستوى HTML والموارد؟",
            contextHintAr = "اذكر أبعاد الصور width/height، و fetchpriority=\"high\"، و srcset، وتجنب تحميل صور العرض الأول بـ lazy.",
            modelAnswerAr = "لتحسين LCP (أكبر عنصر مرئي) نستخدم preload أو fetchpriority=\"high\" لصورة الـ Hero مع تنسيقات حديثة (WebP/AVIF) و srcset بدون loading=\"lazy\" عليها. لمنع CLS (تزحزح التخطيط) نحدد width و height أو aspect-ratio لكل صورة وإعلان ونحجز مساحة للخطوط بـ font-display: swap. ولتحسين INP (استجابة التفاعل) نقلل حجم JavaScript على الخيط الرئيسي ونقسّم المهام الطويلة.",
            keyPointsAr = listOf(
                "لا تضع loading=\"lazy\" على الصورة الرئيسية فوق الطيّة (Above-the-fold) لأن ذلك يضر بـ LCP.",
                "تحديد width/height على <img> يحجز النسبة المئوية مسبقاً ويقضي على CLS.",
                "استخدام <picture> و srcset يقدّم الصورة الأنسب لحجم الشاشة بدلاً من تحميل صورة 4K للهاتف."
            ),
            commonMistakeAr = "تطبيق loading=\"lazy\" بشكل أعمى على جميع صور الصفحة بما فيها البانر الرئيسي في الأعلى.",
            followUpQuestionAr = "كيف تضمن التوافق مع معايير WCAG 2.2 لمكوّن نافذة منبثقة (Modal Dialog) مخصّص أو باستخدام <dialog>؟"
        ),
        InterviewQuestion(
            id = "iq_web10",
            track = DiplomaTrack.CSS,
            level = InterviewLevel.SENIOR,
            category = InterviewCategory.WEB_FRONTEND,
            questionAr = "ما هو Stacking Context في CSS؟ وكيف تصمم أنيميشن بـ 60-120 إطاراً في الثانية دون التسبب بـ Layout Thrashing؟",
            contextHintAr = "اذكر الخصائص التي تُنشئ Stacking Context جديداً، والفرق بين تحريك transform/opacity وتحريك top/left/width.",
            modelAnswerAr = "Stacking Context هو طبقة ترتيب ثلاثية الأبعاد مستقلة تُنشأ عند استخدام خصائص مثل position مع z-index، أو opacity < 1، أو transform، أو filter، أو isolation: isolate؛ وأي z-index داخلها يبقى محصوراً ضمنها مهما كبر رقمه. ولأنيميشن سلس نتجنب تحريك الخصائص التي تعيد حساب التخطيط (Layout: width, top, margin) ونقتصر على transform و opacity لأن المتصفح يعالجهما مباشرة على طبقة الـ GPU Compositor.",
            keyPointsAr = listOf(
                "z-index: 9999 لا يتجاوز حدود Stacking Context الأب؛ الحل نقل العنصر أو ضبط isolation.",
                "تحريك transform و opacity يتجنب Layout و Paint ويعمل على GPU بسلاسة.",
                "احترم تفضيل المستخدم عبر @media (prefers-reduced-motion: reduce)."
            ),
            commonMistakeAr = "استخدام will-change: transform على عشرات العناصر باستمرار مما يستنزف ذاكرة GPU ويبطئ الهاتف.",
            followUpQuestionAr = "متى نفضّل Container Queries (@container) على Media Queries (@media) في تصميم المكونات؟"
        ),
        InterviewQuestion(
            id = "iq_web11",
            track = DiplomaTrack.BOOTSTRAP,
            level = InterviewLevel.SENIOR,
            category = InterviewCategory.WEB_FRONTEND,
            questionAr = "كيف تخصّص هوية Bootstrap 5 بالكامل مع الحفاظ على حجم حزمة CSS صغير ودعم الوضع الليلي (Dark Mode)؟",
            contextHintAr = "تحدّث عن استيراد وحدات Sass الانتقائي، تجاوز المتغيرات قبل @import، متغيرات --bs-*، و data-bs-theme.",
            modelAnswerAr = "بدلاً من تحميل كامل bootstrap.min.css والكتابة فوقها بـ !important، نستخدم Sass لتعريف متغيرات الهوية (\$primary, \$font-family-sans-serif, \$border-radius) قبل استيراد Bootstrap، ونستورد فقط المكونات الفعلية (Grid, Buttons, Cards) لتقليص الحزمة إلى أقل من 25KB مضغوطة. وفي وقت التشغيل ندعم Dark Mode وتبديل السمات فورياً عبر سمة data-bs-theme=\"dark\" وتخصيص متغيرات CSS القياسية (--bs-primary, --bs-body-bg).",
            keyPointsAr = listOf(
                "تجاوز متغيرات Sass يسبق استيراد ملفات Bootstrap لأن متغيراتها معرفة بـ !default.",
                "الاستيراد الانتقائي + PurgeCSS/Sass modules يقلص حجم CSS الإنتاجي بشكل كبير.",
                "Bootstrap 5.3 يدعم data-bs-theme على <html> أو على أي مكوّن فرعي مع متغيرات --bs-*."
            ),
            commonMistakeAr = "تعديل ملف node_modules/bootstrap مباشرة أو تحميل كامل المكتبة والكتابة فوق كل صنف بـ !important.",
            followUpQuestionAr = "كيف توظف Bootstrap Utility API لإضافة أصناف مساعدة مخصّصة متجاوبة مثل w-md-50؟"
        ),
        InterviewQuestion(
            id = "iq_web12",
            track = DiplomaTrack.JAVASCRIPT,
            level = InterviewLevel.SENIOR,
            category = InterviewCategory.WEB_FRONTEND,
            questionAr = "اشرح آلية Event Loop في JavaScript (Call Stack, Microtasks, Macrotasks)، وكيف تحمي تطبيقك من XSS؟",
            contextHintAr = "قارن بين أولوية Promise.then و setTimeout، وتحدّث عن textContent مقابل innerHTML و CSP.",
            modelAnswerAr = "JavaScript أحادية الخيط في تنفيذ الكود: يُنفَّذ الـ Call Stack أولاً حتى يفرغ، ثم تُفرَّغ طابور المهام الدقيقة (Microtask Queue: Promise.then, queueMicrotask) بالكامل قبل أخذ مهمة واحدة فقط من طابور المهام الكبرى (Macrotask Queue: setTimeout, UI Events) ثم رسم الإطار. وللحماية من ثغرات XSS نستخدم textContent بدلاً من innerHTML مع مدخلات المستخدم، ونطبّق تعقيماً صارماً و Content-Security-Policy (CSP) مع تفعيل HttpOnly للـ Cookies الحساسة.",
            keyPointsAr = listOf(
                "Microtasks (Promises) تُنفَّذ دائماً قبل Macrotasks (setTimeout(..., 0)).",
                "استخدم Promise.allSettled عند الرغبة في استمرار باقي الطلبات حتى لو فشل أحدها.",
                "تجنّب innerHTML و eval() مع أي بيانات قادمة من المستخدم أو الرابط لمنع XSS."
            ),
            commonMistakeAr = "الظن بأن setTimeout(fn, 0) تُنفَّذ قبل Promise.resolve().then(...)، بينما الصحيح العكس تماماً.",
            followUpQuestionAr = "كيف تستخدم AbortController لإلغاء طلبات fetch السابقة عند بحث المستخدم بسرعة؟",
            codeExample = """
console.log('1');
setTimeout(() => console.log('2-macro'), 0);
Promise.resolve().then(() => console.log('3-micro'));
console.log('4');
// الترتيب: 1 -> 4 -> 3-micro -> 2-macro
""".trimIndent()
        )
    )
}
