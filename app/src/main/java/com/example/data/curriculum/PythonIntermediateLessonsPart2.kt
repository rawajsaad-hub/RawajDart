package com.example.data.curriculum

internal val pythonIntermediateLessonsPart2: List<DartLesson> = listOf(
    DartLesson(
        id = "py_i6",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 6,
        title = "الإغلاقات والمزخرفات الاحترافية (Closures, Decorators & functools)",
        subtitle = "الدوال المغلّفة، حفظ الهوية بـ @functools.wraps، مزخرفات بمعاملات، التخزين المؤقت @lru_cache و partial",
        durationMinutes = 30,
        coreConcept = "تتيح المزخرفات (Decorators) إضافة سلوكيات متقاطعة مثل قياس الزمن، التحقق من الصلاحيات، إعادة المحاولة، والتخزين المؤقت فوق أي دالة أو صنف بشكل تصريحي نظيف دون تكرار الكود داخل الدوال نفسها.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الإغلاقات (Closures) وتذكر الحالة دون صنف كامل",
                explanation = "ينشأ الإغلاق عندما تعيد دالة خارجية دالة داخلية تحتفظ بمرجع لمتغيرات النطاق الخارجي حتى بعد انتهاء الدالة الخارجية. هذا هو الأساس الذي تعمل عليه جميع المزخرفات ومصانع الدوال في Python.",
                tip = "تذكّر فخ الربط المتأخر (Late Binding) داخل الحلقات: اربط المتغير كمعامل افتراضي lambda x, i=i: x + i."
            ),
            DeepDiveSection(
                title = "أهمية @functools.wraps(func) في كل مزخرف تكتبه",
                explanation = "عند تغليف دالة داخل wrapper تفقد الدالة الأصلية اسمها (__name__) وتوثيقها (__doc__) وتوقيعها! وضع @functools.wraps(func) فوق wrapper ينسخ كل البيانات الوصفية للأصل فتبقى أدوات التوثيق والاختبار والتسجيل دقيقة.",
                tip = "اجعل @functools.wraps(func) قاعدة إلزامية غير قابلة للاستثناء في أي مزخرف إنتاجي."
            ),
            DeepDiveSection(
                title = "بناء مزخرف بمعاملات (Parameterized Decorator Factory)",
                explanation = "عندما تريد كتابة @retry(max_attempts=3) نحتاج 3 طبقات: دالة مصنعية تستقبل المعاملات → تعيد المزخرف الذي يستقبل func → الذي يعيد wrapper الذي ينفذ المنطق حول func(*args, **kwargs).",
                tip = "استخدم ParamSpec و TypeVar في typing للحفاظ على دقة Type Hints للمزخرفات في المشاريع الكبيرة."
            ),
            DeepDiveSection(
                title = "التخزين المؤقت الفوري بـ @functools.lru_cache و @cache",
                explanation = "للدوال النقية المكلفة حسابياً (مثل البرمجة الديناميكية أو حساب الإعدادات)، يخزّن @lru_cache(maxsize=128) نتائج الاستدعاءات السابقة وفق معاملاتها القابلة للتجزئة، ويوفر cache_info() و cache_clear() للمراقبة.",
                tip = "احذر من وضع @lru_cache مباشرة على طرق الكائن (self) لأن الكاش قد يحتفظ بمرجع self ويمنع تحرير الكائن من الذاكرة!"
            ),
            DeepDiveSection(
                title = "ترتيب تطبيق عدة مزخرفات واستخدام functools.partial",
                explanation = "عند تكديس مزخرفين @A ثم @B فوق دالة f فإن ذلك يكافئ f = A(B(f))؛ أي يُطبّق B أولاً ثم A. وتساعد functools.partial على تثبيت بعض معاملات دالة لتوليد دالة متخصصة بسرعة.",
                tip = "حافظ على كل مزخرف مسؤولاً عن مهمة واحدة محددة (تسجيل، قياس زمن، أو إعادة محاولة) لسهولة تركيبه."
            )
        ),
        codeExample = """
import functools
import time
from typing import Callable, TypeVar

T = TypeVar("T")

def retry(attempts: int = 3) -> Callable[[Callable[..., T]], Callable[..., T]]:
    def decorator(func: Callable[..., T]) -> Callable[..., T]:
        @functools.wraps(func)
        def wrapper(*args, **kwargs) -> T:
            last_error: Exception | None = None
            for _ in range(attempts):
                try:
                    return func(*args, **kwargs)
                except Exception as exc:
                    last_error = exc
            raise RuntimeError(f"فشلت {func.__name__} بعد {attempts} محاولات") from last_error
        return wrapper
    return decorator

@functools.lru_cache(maxsize=64)
def fib(n: int) -> int:
    return n if n < 2 else fib(n - 1) + fib(n - 2)

print("fib(30) =", fib(30), "| إحصاء الكاش:", fib.cache_info().hits > 0)
        """.trimIndent(),
        expectedOutput = "fib(30) = 832040 | إحصاء الكاش: True",
        quiz = LessonQuiz(
            question = "لماذا نضع @functools.wraps(func) فوق الدالة الداخلية wrapper داخل المزخرف؟",
            options = listOf(
                "للحفاظ على اسم الدالة الأصلية __name__ ووثائقها __doc__ وتوقيعها بدلاً من استبدالها بـ wrapper",
                "لتسريع استدعاء الدالة بمقدار 50%",
                "لمنع تمرير معاملات **kwargs",
                "لتحويل الدالة إلى async تلقائياً"
            ),
            correctIndex = 0,
            explanationAr = "wraps(func) ينسخ البيانات الوصفية للدالة الأصلية إلى الدالة المغلّفة لتعمل أدوات التصحيح والتوثيق بدقة."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_i7",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 7,
        title = "مديرو السياق المتقدمون وإدارة الموارد (Context Managers & contextlib)",
        subtitle = "بروتوكول __enter__/__exit__، مزخرف @contextmanager، suppress، ExitStack، ومديرو السياق غير المتزامنين",
        durationMinutes = 25,
        coreConcept = "يمثّل مدير السياق (with) الآلية القياسية في Python لإدارة دورة حياة الموارد (ملفات، اتصالات قواعد بيانات، أقفال خيوط، مؤقتات قياس) مع ضمان التنظيف الحتمي عند الخروج حتى في حالة وقوع استثناء.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "بروتوكول الصنف: __enter__ و __exit__",
                explanation = "عند دخول كتلة with تُستدعى __enter__(self) وتُربط قيمتها بمتغير as. وعند المغادرة تُستدعى __exit__(self, exc_type, exc_val, exc_tb) دائماً؛ إذا أعادت True فإنها تكبت الاستثناء (تستخدم بحذر شديد)، وإذا أعادت False/None يواصل الاستثناء انتشاره طبيعياً.",
                tip = "لا تُعِد True من __exit__ إلا إذا كنت قاصداً كبت نوع خطأ محدد وموثّق."
            ),
            DeepDiveSection(
                title = "الطريقة الموجزة بـ @contextlib.contextmanager",
                explanation = "بدلاً من كتابة صنف كامل، حوّل دالة مولّد بسيطة إلى مدير سياق بوضع كود الإعداد قبل yield، وتغليف yield داخل try...finally لوضع كود التنظيف داخل finally بحيث يُنفَّذ حتماً حتى لو رمى جسم with خطأً!",
                tip = "تذكّر دائماً وضع كود التحرير داخل finally بعد yield في @contextmanager وإلا لن يُنفَّذ عند حدوث استثناء."
            ),
            DeepDiveSection(
                title = "أدوات contextlib الجاهزة: suppress و redirect_stdout و closing",
                explanation = "تُغنيك with contextlib.suppress(FileNotFoundError): path.unlink() عن كتابة try/except/pass المملة. وتتيح redirect_stdout التقاط المخرجات في الاختبارات.",
                tip = "استخدم suppress فقط مع استثناء محدد متوقّع مثل FileNotFoundError وليس Exception العام."
            ),
            DeepDiveSection(
                title = "إدارة عدد ديناميكي من الموارد عبر contextlib.ExitStack",
                explanation = "عندما تحتاج لفتح قائمة متغيرة الطول من الملفات أو الاتصالات في آن واحد ولا يمكنك تكديس جمل with ثابتة، استخدم ExitStack() واستدعِ stack.enter_context(open(p)) في حلقة ليغلقها جميعاً بترتيب عكسي آمن.",
                tip = "يدعم Python 3.10+ فتح عدة مديري سياق بأقواس أنيقة متعددة الأسطر: with (open(a) as f1, open(b) as f2):."
            ),
            DeepDiveSection(
                title = "مديرو السياق غير المتزامنين (async with و @asynccontextmanager)",
                explanation = "في تطبيقات asyncio (مثل جلسات httpx أو تجمّعات اتصالات قواعد البيانات) ننفّذ __aenter__/__aexit__ أو نستخدم @contextlib.asynccontextmanager لفتح وإغلاق الاتصالات الشبكية دون حجب حلقة الأحداث.",
                tip = "استخدم مدير سياق لقياس زمن تنفيذ مقطع كود (Timer) أو لتطبيق المعاملات (Transaction Commit/Rollback)."
            )
        ),
        codeExample = """
from contextlib import contextmanager, suppress
import time

@contextmanager
def measure_block(label: str):
    start = time.perf_counter()
    try:
        yield
    finally:
        elapsed_ms = (time.perf_counter() - start) * 1000
        print(f"[{label}] اكتمل في {elapsed_ms:.2f}ms")

with measure_block("حساب المجموع"):
    total = sum(range(10_000))
    print("المجموع:", total)

with suppress(ZeroDivisionError):
    _ = 10 / 0
print("استمر البرنامج بسلاسة بعد suppress ✓")
        """.trimIndent(),
        expectedOutput = "المجموع: 49995000\n[حساب المجموع] اكتمل في 0.25ms\nاستمر البرنامج بسلاسة بعد suppress ✓",
        quiz = LessonQuiz(
            question = "لماذا يجب تغليف عبارة yield بكتلة try...finally داخل دالة مزخرفة بـ @contextlib.contextmanager؟",
            options = listOf(
                "لضمان تنفيذ كود التنظيف وإغلاق المورد في finally حتى لو حدث استثناء داخل جسم كتلة with",
                "لجعل الدالة تعيد قائمة بدلاً من مولّد",
                "لأن Python ترفض yield بدون finally خطأً نحوياً",
                "لتعطيل طباعة رسائل الخطأ"
            ),
            correctIndex = 0,
            explanationAr = "عند وقوع استثناء داخل كتلة with يُحقن الاستثناء عند نقطة yield؛ لذا تضمن finally تنفيذ التنظيف دائماً."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_i8",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 8,
        title = "التنميط الساكن الحديث (Modern Type Hints, Generics & TypedDict)",
        subtitle = "الصياغة الحديثة X | Y و list[T]، الأنواع العامة Generic[T] (Python 3.12)، TypedDict، Literal، و mypy/pyright",
        durationMinutes = 30,
        coreConcept = "تحوّلت Type Hints في Python الحديثة إلى نظام أنواع متكامل يضاهي TypeScript؛ حيث تكتشف أدوات الفحص الساكن (mypy و pyright) أخطاء القيم الفارغة (None) والحقول المفقودة والأنواع الخاطئة قبل تشغيل سطر واحد في الإنتاج.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الصياغة الحديثة في Python 3.10–3.12 بدون استيرادات قديمة",
                explanation = "استخدم list[str] و dict[str, int] و tuple[int, ...] مباشرةً بدلاً من List و Dict القديمة، واكتب str | None بدلاً من Optional[str] و int | float بدلاً من Union[int, float]. كما قدّمت Python 3.12 صيغة type UserId = str و def first[T](items: list[T]) -> T:.",
                tip = "اقبل أنواعاً عامة في المعاملات مثل Sequence[str] أو Iterable[int] وأعد أنواعاً محددة مثل list[str]."
            ),
            DeepDiveSection(
                title = "وصف القواميس المهيكلة بـ TypedDict مع Required و NotRequired",
                explanation = "عند التعامل مع استجابات JSON منظّمة دون تحويلها لكائنات كاملة، يُحدّد TypedDict أسماء المفاتيح الدقيقة ونوع كل قيمة (مع إمكانية تعليم حقول اختيارية بـ NotRequired)، فيرصد المدقق أي خطأ إملائي في اسم مفتاح فوراً.",
                tip = "استخدم TypedDict للبيانات القاموسية الخفيفة، و dataclass أو Pydantic عند الحاجة للتحقق وقت التشغيل."
            ),
            DeepDiveSection(
                title = "تضييق القيم بـ Literal و Final و NewType",
                explanation = "يُقيّد Literal[\"light\", \"dark\"] القيمة بمجموعة ثابتة محددة، و Final يمنع إعادة إسناد الثابت، و NewType(\"StudentId\", str) يمنع خلط معرّف الطالب بمعرّف الدرس رغم أن كليهما نصان في وقت التشغيل!",
                tip = "الجمع بين Literal و match/case مع typing.assert_never() يضمن تغطية كل الحالات الممكنة."
            ),
            DeepDiveSection(
                title = "الأنواع العامة (Generics) و Callable للدوال الممرّرة",
                explanation = "تُعرّف الصياغة Callable[[int, str], bool] توقيع أي دالة تُمرَّر كمعامل. أما الأصناف العامة مثل class Result[T]: فتسمح ببناء حاويات وخدمات قابلة لإعادة الاستخدام مع الحفاظ على دقة النوع الداخلي.",
                tip = "تذكّر أن تلميحات الأنواع لا تُفرض تلقائياً وقت التشغيل في Python إلا باستخدام مكتبات مثل Pydantic."
            ),
            DeepDiveSection(
                title = "تضييق النوع (Type Narrowing) وأدوات الفحص mypy و Pyright",
                explanation = "يفهم مدقق الأنواع فحوصات if value is not None: و if isinstance(x, str): فيضيّق النوع تلقائياً داخل الكتلة. دمج mypy --strict أو pyright في مسار CI يرفع موثوقية المشاريع الضخمة بشكل جذري.",
                tip = "تجنب الإفراط في استخدام Any لأنها تعطل فحص الأنواع؛ استخدم object عندما تقبل أي قيمة وتنوي فحصها."
            )
        ),
        codeExample = """
from typing import Literal, NewType, TypedDict

StudentId = NewType("StudentId", str)
TrackMode = Literal["restricted", "unrestricted"]

class ProgressPayload(TypedDict):
    student_id: StudentId
    lessons_done: int
    mode: TrackMode

def first_item[T](items: list[T]) -> T | None:
    return items[0] if items else None

payload: ProgressPayload = {
    "student_id": StudentId("STD-104"),
    "lessons_done": 18,
    "mode": "restricted",
}
print(payload["student_id"], "| أول درس:", first_item(["py_b1", "py_b2"]))
        """.trimIndent(),
        expectedOutput = "STD-104 | أول درس: py_b1",
        quiz = LessonQuiz(
            question = "ما فائدة استخدام NewType(\"StudentId\", str) مقارنةً بتعريف alias عادي مثل StudentId = str؟",
            options = listOf(
                "يجعل مدقق الأنواع يعامل StudentId كنوع مميز يمنع خلطه عن طريق الخطأ مع أي نص عادي دون تكلفة وقت التشغيل",
                "يحوّل النص إلى رقم صحيح تلقائياً",
                "يمنع طباعة القيمة عبر print()",
                "يُشفّر النص في الذاكرة"
            ),
            correctIndex = 0,
            explanationAr = "NewType ينشئ نوعاً فرعياً منطقياً لدى مدقق الأنواع الساكن بدون أي عبء أداء في وقت التشغيل."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_i9",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 9,
        title = "التعابير النمطية والتواريخ والمكتبة القياسية (re, datetime & collections)",
        subtitle = "تجميع الأنماط re.compile والمجموعات المسماة، datetime مع ZoneInfo/UTC، و collections (Counter, deque, defaultdict)",
        durationMinutes = 30,
        coreConcept = "تُعرف Python بشعار «البطاريات مرفقة» (Batteries Included)؛ وإتقان ثلاثي المكتبة القياسية — التعابير النمطية re، والتواريخ الواعية بالمناطق الزمنية datetime + zoneinfo، وهياكل collections — يغنيك عن تثبيت عشرات الحزم الخارجية.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "التعابير النمطية الآمنة مع re.compile والمجموعات المسماة",
                explanation = "استخدم النصوص الخام r\"...\" دائماً مع re، وجمّع النمط مرة واحدة عبر re.compile() إذا كنت ستطبقه داخل حلقة. وتجعل المجموعات المسماة (?P<year>\\d{4}) استخراج البيانات بـ match.group(\"year\") مقروءاً ومحصّناً ضد تعديل الترتيب.",
                tip = "فرّق بين re.match (تفحص بداية النص فقط)، re.search (تبحث في أي موضع)، و re.fullmatch (تطابق النص بأكمله للتحقق)."
            ),
            DeepDiveSection(
                title = "تجنب كوارث المناطق الزمنية: Aware datetime مع UTC و ZoneInfo",
                explanation = "لا تستخدم datetime.utcnow() المهملة ولا تخلط بين تواريخ ساذجة (Naive) وأخرى واعية بالمنطقة الزمنية (Aware)! خزّن التواريخ دائماً بتوقيت UTC عبر datetime.now(timezone.utc) ثم حوّلها للعرض فقط عبر .astimezone(ZoneInfo(\"Asia/Riyadh\")).",
                tip = "استخدم الصيغة القياسية ISO 8601 عبر dt.isoformat() و datetime.fromisoformat() لتبادل التواريخ في APIs."
            ),
            DeepDiveSection(
                title = "التحليل الفوري بالتكرارات عبر collections.Counter",
                explanation = "يحسب Counter(iterable) تكرارات الكلمات أو الدروس أو الأخطاء في سطر واحد، ويدعم most_common(n) والجمع والطرح الرياضي بين العدادات.",
                tip = "استخدم Counter لحل مسائل الترددات والجناس الناقص (Anagrams) بتعقيد خطي O(n)."
            ),
            DeepDiveSection(
                title = "الطوابير عالية السرعة عبر collections.deque",
                explanation = "على عكس list، يوفر deque إضافةً وحذفاً من كلا الطرفين (append/appendleft/pop/popleft) بتعقيد O(1). كما يمنحك المعامل maxlen=100 نافذة منزلقة تلقائية تحتفظ بآخر 100 سجل فقط دون إدارة يدوية!",
                tip = "deque(maxlen=N) مثالية لتخزين آخر N رسالة أو متوسط متحرك (Sliding Window)."
            ),
            DeepDiveSection(
                title = "التجميع التلقائي بـ defaultdict والربط بـ ChainMap",
                explanation = "يُسهّل defaultdict(list) تجميع السجلات حسب المسار أو المدينة دون كتابة if key not in groups:. بينما يربط ChainMap عدة قواميس إعدادات (سطر الأوامر ← متغيرات البيئة ← الافتراضي) دون نسخها.",
                tip = "احذر عند قراءة مفتاح غير موجود في defaultdict أنه ينشئه؛ استخدم .get() عند القراءة فقط."
            )
        ),
        codeExample = """
import re
from collections import Counter, deque
from datetime import datetime, timezone
from zoneinfo import ZoneInfo

CODE_RE = re.compile(r"^(?P<track>[A-Z]{2})-(?P<year>\\d{4})-(?P<seq>\\d{3})$")
m = CODE_RE.fullmatch("PY-2026-042")

now_utc = datetime.now(timezone.utc)
riyadh_time = now_utc.astimezone(ZoneInfo("Asia/Riyadh"))

top_skills = Counter(["python", "sql", "python", "fastapi", "python"]).most_common(2)
recent_log = deque(["init", "load", "run", "done"], maxlen=3)

print("المطابقة:", m.groupdict() if m else None)
print("أكثر المهارات:", top_skills, "| آخر 3 أحداث:", list(recent_log))
print("التوقيت (ISO):", riyadh_time.strftime("%Y-%m-%d %H:%M %Z"))
        """.trimIndent(),
        expectedOutput = "المطابقة: {'track': 'PY', 'year': '2026', 'seq': '042'}\nأكثر المهارات: [('python', 3), ('sql', 1)] | آخر 3 أحداث: ['load', 'run', 'done']\nالتوقيت (ISO): 2026-12-18 14:25 +03",
        quiz = LessonQuiz(
            question = "ما الممارسة القياسية الصحيحة للتعامل مع الوقت والمناطق الزمنية في تطبيقات Python الحديثة؟",
            options = listOf(
                "تخزين الأوقات بتوقيت UTC واعٍ (datetime.now(timezone.utc)) وتحويلها للعرض عبر ZoneInfo",
                "استخدام datetime.now() الساذج بدون منطقة زمنية وتخزينه كنص محلي",
                "جمع 3 ساعات يدوياً على كل تاريخ",
                "تجاهل المنطقة الزمنية تماماً في قواعد البيانات"
            ),
            correctIndex = 0,
            explanationAr = "الاعتماد على UTC Aware للتخزين و ZoneInfo للعرض يمنع أخطاء التوقيت الصيفي وفوارق الخوادم."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_i10",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 10,
        title = "قواعد البيانات العلائقية بـ sqlite3 والاستعلامات الآمنة (SQLite & SQL Safety)",
        subtitle = "الاتصال والمعاملات الذرية، الاستعلامات المعلمية ? ضد SQL Injection، sqlite3.Row، والفهارس",
        durationMinutes = 30,
        coreConcept = "تأتي Python مزوّدة بمحرك قواعد البيانات العلائقية SQLite مدمجاً (sqlite3) بلا خادم خارجي؛ ومع الالتزام بالاستعلامات المعلمية (Parameterized Queries) والمعاملات الذرية يمكنك بناء طبقة تخزين موثوقة ومحصّنة ضد SQL Injection.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "القاعدة الأمنية الأولى: الاستعلامات المعلمية ? ضد SQL Injection",
                explanation = "لا تلصق أبداً مدخلات المستخدم داخل نص SQL عبر f-strings أو + (مثل f\"WHERE email = '{email}'\")! مرّر المعاملات دائماً في tuple أو dict منفصل: cursor.execute(\"SELECT * FROM students WHERE email = ?\", (email,)) ليفصل المحرك الكود عن البيانات تماماً.",
                tip = "تذكّر الفاصلة في الصف أحادي العنصر (email,) وإلا عاملته Python كنص وقسّمته إلى أحرف!"
            ),
            DeepDiveSection(
                title = "المعاملات الذرية (Transactions): Commit و Rollback التلقائي",
                explanation = "استخدام with conn: حول عمليات الإدراج والتحديث ينفّذ commit() تلقائياً عند النجاح و rollback() فور حدوث أي استثناء (مهم جداً في تحويلات الأرصدة أو تسجيل الفواتير). وتذكّر أن with conn لا يغلق الاتصال بل يدير المعاملة، لذا استدعِ conn.close() أو contextlib.closing(conn).",
                tip = "فعّل قيود المفاتيح الأجنبية في SQLite صراحةً عند فتح الاتصال عبر PRAGMA foreign_keys = ON;."
            ),
            DeepDiveSection(
                title = "الوصول للأعمدة بالاسم عبر sqlite3.Row",
                explanation = "افتراضياً تعيد fetchall() صفوفاً رقمية (tuple) يصعب قراءتها (row[2]). تعيين conn.row_factory = sqlite3.Row يجعل كل صف يدعم الوصول بالاسم row[\"full_name\"] والتحويل السريع إلى dict(row).",
                tip = "للإدراج الجماعي السريع استخدم cursor.executemany(sql, rows) داخل معاملة واحدة بدلاً من commit بعد كل صف."
            ),
            DeepDiveSection(
                title = "تحسين الأداء والتزامن عبر الفهارس ووضع WAL",
                explanation = "إنشاء فهرس CREATE INDEX idx_students_track ON students(track) يحوّل البحث من مسح كامل للجدول إلى بحث لوغاريتمي سريع. كما يتيح تفعيل PRAGMA journal_mode = WAL القراءة المتزامنة مع الكتابة بكفاءة عالية.",
                tip = "افحص خطة تنفيذ استعلاماتك البطيئة باستخدام EXPLAIN QUERY PLAN للتأكد من استخدام الفهارس."
            ),
            DeepDiveSection(
                title = "فصل طبقة المستودع (Repository Pattern) والاختبار بـ :memory:",
                explanation = "اعزل استعلامات SQL داخل صنف Repository يعتمد على اتصال محقون؛ هكذا يمكنك تشغيل مئات اختبارات الوحدة الحقيقية خلال أجزاء من الثانية بتمرير sqlite3.connect(\":memory:\") دون إنشاء ملفات على القرص!",
                tip = "أغلق الاتصالات في finally أو عبر contextlib.closing() لتجنب قفل ملف قاعدة البيانات."
            )
        ),
        codeExample = """
import sqlite3
from contextlib import closing

with closing(sqlite3.connect(":memory:")) as conn:
    conn.row_factory = sqlite3.Row
    with conn:
        conn.execute("CREATE TABLE students (id INTEGER PRIMARY KEY, name TEXT NOT NULL, score INTEGER)")
        conn.executemany(
            "INSERT INTO students (name, score) VALUES (?, ?)",
            [("ماجد", 94), ("هدى", 98), ("يوسف", 86)],
        )

    min_score = 90
    rows = conn.execute(
        "SELECT name, score FROM students WHERE score >= ? ORDER BY score DESC",
        (min_score,),
    ).fetchall()

    for row in rows:
        print(f"{row['name']}: {row['score']}%")
        """.trimIndent(),
        expectedOutput = "هدى: 98%\nماجد: 94%",
        quiz = LessonQuiz(
            question = "ما الطريقة الوحيدة الآمنة لتمرير مدخلات المستخدم إلى استعلام SQL في مكتبة sqlite3 لمنع ثغرة SQL Injection؟",
            options = listOf(
                "استخدام المعاملات البديلة ? (أو :name) وتمرير القيم في tuple/dict كمعامل ثانٍ للدالة execute()",
                "دمج المتغيرات داخل الاستعلام عبر f-string مع strip()",
                "استخدام replace(\"'\", \"\") يدوياً على النص",
                "تحويل الاستعلام إلى أحرف كبيرة"
            ),
            correctIndex = 0,
            explanationAr = "الاستعلامات المعلمية تفصل بنية SQL عن القيم تماماً، فتمنع تنفيذ أي أوامر محقونة."
        ),
        track = DiplomaTrack.PYTHON
    )
)
