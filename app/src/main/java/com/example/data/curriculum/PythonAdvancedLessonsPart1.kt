package com.example.data.curriculum

internal val pythonAdvancedLessonsPart1: List<DartLesson> = listOf(
    DartLesson(
        id = "py_a1",
        levelId = LevelId.ADVANCED,
        orderInLevel = 1,
        title = "البرمجة غير المتزامنة بـ asyncio والتزامن المنظّم (AsyncIO & TaskGroup)",
        subtitle = "حلقة الأحداث Event Loop، async/await، asyncio.gather مقابل TaskGroup (3.11+)، المهلات asyncio.timeout و Semaphore",
        durationMinutes = 35,
        coreConcept = "يمكّنك asyncio من إدارة آلاف اتصالات الشبكة وطلبات قواعد البيانات المتزامنة داخل خيط واحد بكفاءة عالية عبر التعدد التعاوني (Cooperative Multitasking) باستخدام async/await والتزامن المنظّم بـ TaskGroup.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "كيف تعمل حلقة الأحداث (Event Loop) و async/await؟",
                explanation = "عند استدعاء دالة async def تعيد كائن Coroutine لا يعمل حتى تنتظره بـ await أو تجدوله كمهمة. عند الوصول إلى await على عملية I/O (شبكة أو مؤقت)، تتنازل المهمة لحلقة الأحداث فتشغّل مهمة أخرى جاهزة بدلاً من إضاعة الوقت في الانتظار.",
                tip = "لا تستدعِ أبداً دوال حاجبة مثل time.sleep() أو requests.get() داخل دالة async؛ استخدم asyncio.sleep() و httpx.AsyncClient أو asyncio.to_thread()."
            ),
            DeepDiveSection(
                title = "التزامن المنظّم الحديث بـ asyncio.TaskGroup (Python 3.11+)",
                explanation = "بدلاً من asyncio.gather() التي قد تترك مهاماً يتيمة عند الفشل، يضمن async with asyncio.TaskGroup() as tg: إلغاء جميع المهام الشقيقة تلقائياً إذا فشلت إحداها وجمع الأخطاء بوضوح في ExceptionGroup دون تسريب مهام بالخلفية.",
                tip = "احتفظ دائماً بمرجع لكل مهمة تنشئها بـ asyncio.create_task() حتى لا يحذفها جامع القمامة قبل اكتمالها!"
            ),
            DeepDiveSection(
                title = "تحديد المهلات الزمنية الآمنة بـ asyncio.timeout()",
                explanation = "لا تترك طلب شبكة ينتظر إلى الأبد! استخدم async with asyncio.timeout(5.0): لفرض مهلة زمنية صارمة تلغي العمليات العالقة وتطلق TimeoutError يمكنك التقاطه والرد برسالة واضحة.",
                tip = "أعد دائماً تمرير asyncio.CancelledError ولا تبتلعها داخل except Exception حتى يعمل الإلغاء المنظم."
            ),
            DeepDiveSection(
                title = "ضبط معدل الطلبات المتزامنة بـ asyncio.Semaphore و Queue",
                explanation = "إطلاق 10,000 طلب API دفعة واحدة سيُغرق الخادم البعيد؛ استخدم sem = asyncio.Semaphore(10) مع async with sem: لتحديد سقف 10 طلبات نشطة فقط في اللحظة الواحدة، و asyncio.Queue لبناء نمط المنتج والمستهلك.",
                tip = "ادمج Semaphore مع إعادة المحاولة بالتراجع الأسي (Exponential Backoff) عند التعامل مع APIs خارجية."
            ),
            DeepDiveSection(
                title = "متى نختار asyncio ومتى لا يفيد؟",
                explanation = "يتألق asyncio في المهام المقيدة بالإدخال والإخراج (I/O-Bound: خوادم HTTP، WebSockets، قواعد البيانات، البوتات). أما المهام المقيدة بالمعالج (CPU-Bound: ضغط الفيديو، تدريب النماذج) فلا يسرّعها asyncio وتحتاج ProcessPoolExecutor.",
                tip = "استدعِ asyncio.run(main()) مرة واحدة فقط عند نقطة دخول البرنامج."
            )
        ),
        codeExample = """
import asyncio

async def fetch_track_stats(track: str, delay: float) -> tuple[str, int]:
    await asyncio.sleep(delay)
    return track, len(track) * 6

async def main() -> None:
    sem = asyncio.Semaphore(2)

    async def bounded_fetch(track: str, delay: float) -> tuple[str, int]:
        async with sem:
            return await fetch_track_stats(track, delay)

    async with asyncio.timeout(2.0):
        async with asyncio.TaskGroup() as tg:
            t1 = tg.create_task(bounded_fetch("Python", 0.05))
            t2 = tg.create_task(bounded_fetch("Bootstrap", 0.05))
    print("النتائج المتزامنة:", t1.result(), t2.result())

asyncio.run(main())
        """.trimIndent(),
        expectedOutput = "النتائج المتزامنة: ('Python', 36) ('Bootstrap', 54)",
        quiz = LessonQuiz(
            question = "لماذا يُمنع استدعاء time.sleep(5) داخل دالة async def تعمل ضمن asyncio؟",
            options = listOf(
                "لأنها تحجب خيط حلقة الأحداث بالكامل فتتجمّد كل المهام المتزامنة الأخرى لمدة 5 ثوانٍ؛ والبديل الصحيح هو await asyncio.sleep(5)",
                "لأن وحدة time محذوفة في Python 3",
                "لأنها تطلق SyntaxError تلقائياً",
                "لأنها تستهلك كامل مساحة القرص"
            ),
            correctIndex = 0,
            explanationAr = "time.sleep() دالة حاجبة (Blocking) توقف Event Loop، بينما await asyncio.sleep() تتنازل لبقية المهام."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_a2",
        levelId = LevelId.ADVANCED,
        orderInLevel = 2,
        title = "التوازي والخيوط والعمليات وفهم GIL (Threading, Multiprocessing & Futures)",
        subtitle = "قفل المفسّر العام GIL، ThreadPoolExecutor لمهام I/O، ProcessPoolExecutor لمهام CPU، الأقفال Lock ومستقبل Python 3.13+",
        durationMinutes = 30,
        coreConcept = "اختيار نموذج التوازي الصحيح في Python يعتمد على فهم قفل المفسّر العام (GIL) والتمييز بين مهام I/O-Bound (تناسبها asyncio أو الخيوط) ومهام CPU-Bound (تتطلب عمليات متعددة عبر ProcessPoolExecutor لاستغلال كل أنوية المعالج).",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "فهم قفل المفسّر العام (GIL) وتأثيره العملي الحقيقي",
                explanation = "في CPython التقليدي يسمح الـ GIL لخيط واحد فقط بتنفيذ بايت كود Python في اللحظة الواحدة لحماية عدادات المراجع. لكن الخيوط تحرر الـ GIL تلقائياً أثناء عمليات I/O (الشبكة والملفات) وفي مكتبات C مثل NumPy، لذا تبقى الخيوط مفيدة لمهام I/O الحاجبة.",
                tip = "بدأت Python 3.13 تقديم بناء تجريبي خالٍ من الـ GIL (Free-Threaded / PEP 703)، لكن القواعد المعمارية لعزل الحالة تبقى جوهرية."
            ),
            DeepDiveSection(
                title = "الواجهة الموحدة الراقية: concurrent.futures",
                explanation = "بدلاً من إدارة Thread و Process يدوياً، توفر مكتبة concurrent.futures واجهة نظيفة موحدة: ThreadPoolExecutor لمهام I/O و ProcessPoolExecutor لمهام الحسابات الكثيفة، مع executor.map() و executor.submit() و as_completed().",
                tip = "استخدم Executor دائماً داخل مدير سياق with ليضمن انتظار انتهاء المهام وإغلاق المجمع بنظافة."
            ),
            DeepDiveSection(
                title = "حماية الحالة المشتركة من حالات السباق (Race Conditions & Lock)",
                explanation = "حتى عملية بسيطة مثل counter += 1 ليست ذرية على مستوى البايت كود! عند مشاركة بيانات قابلة للتعديل بين خيوط، احمِ المقطع الحرج بـ with lock: (threading.Lock) أو استخدم queue.Queue الآمنة للخيوط لتبادل الرسائل بدلاً من الذاكرة المشتركة.",
                tip = "تجنب الجمود (Deadlock) بعدم الحصول على قفلين بترتيب مختلف في خيطين، واستخدم timeout عند الضرورة."
            ),
            DeepDiveSection(
                title = "قواعد استخدام ProcessPoolExecutor بنجاح",
                explanation = "كل عملية فرعية تملك مفسّرها وذاكرتها المستقلة وتستغل نواة CPU كاملة، لكن البيانات الممرَّرة بين العمليات يجب أن تكون قابلة للتسلسل (Picklable)، ويجب حماية نقطة التشغيل بـ if __name__ == \"__main__\": (خصوصاً على Windows و macOS).",
                tip = "لا تنشئ عمليات فرعية لمهام صغيرة جداً (أقل من بضعة ملي ثانية) لأن تكلفة نسخ البيانات قد تفوق زمن الحساب نفسه."
            ),
            DeepDiveSection(
                title = "مصفوفة القرار السريع لاختيار نموذج التزامن",
                explanation = "آلاف اتصالات الشبكة المتزامنة → asyncio. مكتبات I/O متزامنة قديمة (مثل requests أو SQLite) → ThreadPoolExecutor. حسابات رياضية ومعالجة صور وتشفير ثقيل → ProcessPoolExecutor (أو NumPy المتجهة).",
                tip = "اقسم البيانات الكبيرة إلى دفعات (Chunks) عند استخدام ProcessPoolExecutor لتقليل تكلفة الاتصال بين العمليات."
            )
        ),
        codeExample = """
from concurrent.futures import ThreadPoolExecutor, as_completed
import threading

lock = threading.Lock()
completed_count = 0

def process_item(item_id: int) -> str:
    global completed_count
    result = f"task_{item_id}:ok"
    with lock:
        completed_count += 1
    return result

if __name__ == "__main__":
    with ThreadPoolExecutor(max_workers=4) as pool:
        futures = [pool.submit(process_item, i) for i in range(1, 5)]
        outputs = sorted(f.result() for f in as_completed(futures))
    print("النتائج:", outputs, "| الإجمالي المحمي:", completed_count)
        """.trimIndent(),
        expectedOutput = "النتائج: ['task_1:ok', 'task_2:ok', 'task_3:ok', 'task_4:ok'] | الإجمالي المحمي: 4",
        quiz = LessonQuiz(
            question = "ما الخيار الأنسب لتسريع مهمة حسابية ثقيلة (CPU-Bound) مكتوبة ببايثون النقي عبر 8 أنوية معالج؟",
            options = listOf(
                "ProcessPoolExecutor (عمليات متعددة مستقلة تتجاوز قفل GIL وتستغل جميع الأنوية)",
                "asyncio في خيط واحد",
                "إنشاء 100 خيط Threading فقط",
                "استخدام time.sleep داخل حلقة"
            ),
            correctIndex = 0,
            explanationAr = "العمليات المتعددة في ProcessPoolExecutor تمنح كل عملية مفسراً مستقلاً فتتجاوز الـ GIL وتنفذ بالتوازي الحقيقي."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_a3",
        levelId = LevelId.ADVANCED,
        orderInLevel = 3,
        title = "بناء واستهلاك واجهات REST APIs الحديثة (FastAPI, Pydantic & HTTP)",
        subtitle = "تصميم نقاط نهاية RESTful، التحقق الصارم بـ Pydantic v2، حقن الاعتماديات Depends، ورموز الحالة واستهلاك APIs بأمان",
        durationMinutes = 35,
        coreConcept = "أصبحت FastAPI مع Pydantic v2 المعيار الذهبي لبناء خدمات Backend عالية الأداء بـ Python؛ إذ تحوّل Type Hints نفسها إلى تحقق صارم من المدخلات، وتوثيق OpenAPI تفاعلي تلقائي، ودعم أصيل للبرمجة غير المتزامنة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تصميم عقود API صلبة بنماذج Pydantic v2 (BaseModel)",
                explanation = "تُعرّف نماذج الطلب والاستجابة عبر BaseModel مع قيود Field(min_length=3, ge=0, le=100). يرفض Pydantic أي حقل ناقص أو نوع خاطئ تلقائياً برد 422 واضح، ويفصل نموذج الإدخال (StudentCreate) عن نموذج الإخراج (StudentResponse) لحماية الحقول الحساسة مثل password_hash.",
                tip = "لا تُرجِع نموذج قاعدة البيانات مباشرة في استجابة API؛ مرّره دائماً عبر response_model محدد لمنع تسريب بيانات داخلية."
            ),
            DeepDiveSection(
                title = "حقن الاعتماديات النظيف عبر Depends() في FastAPI",
                explanation = "يتيح نظام Depends() حقن جلسة قاعدة البيانات، والتحقق من رمز المصادقة (JWT/Bearer)، وإعدادات الصفحة (Pagination) بشكل معياري قابل للاستبدال الفوري في الاختبارات عبر app.dependency_overrides.",
                tip = "استخدم مولّد yield داخل دالة Dependency لضمان إغلاق جلسة قاعدة البيانات تلقائياً بعد انتهاء الطلب."
            ),
            DeepDiveSection(
                title = "رموز حالة HTTP القياسية ومعالجة الأخطاء الموحدة",
                explanation = "التزم بدلالات HTTP: الرمز 200 للقراءة/التحديث، 201 للإنشاء، 204 للحذف بلا محتوى، 400/422 لخطأ المدخلات، 401 لغياب المصادقة، 403 لنقص الصلاحية، و 404 لعدم الوجود. وأطلق HTTPException برسائل آمنة لا تكشف تفاصيل داخلية عن الخادم.",
                tip = "أضف pagination إجبارياً (limit و offset/cursor) لأي نقطة نهاية تعيد قوائم لحماية الذاكرة وقاعدة البيانات."
            ),
            DeepDiveSection(
                title = "استهلاك واجهات خارجية بمرونة عبر httpx ومهلات واضحة",
                explanation = "عند استدعاء API خارجي من Python، مرّر دائماً timeout صريحاً (مثلاً timeout=10.0)، وتحقق من حالة الاستجابة عبر response.raise_for_status()، وأعد استخدام جلسة httpx.Client/AsyncClient واحدة للاستفادة من Connection Pooling.",
                tip = "لا تثق ببنية JSON القادمة من خادم خارجي؛ مرّرها عبر Pydantic.model_validate() للتحقق من صحتها قبل استخدامها."
            ),
            DeepDiveSection(
                title = "تشغيل الإنتاج عبر Uvicorn/Gunicorn ومراقبة الصحة",
                explanation = "تُشغَّل تطبيقات ASGI (مثل FastAPI) عبر خادم Uvicorn مع عدة Workers في الإنتاج، مع تضمين نقطة فحص صحة /healthz ومراقبة الأداء والحد من معدل الطلبات (Rate Limiting).",
                tip = "افصل منطق العمل (Services) عن مسارات FastAPI (Routers) ليبقى الكود نظيفاً وقابلاً للاختبار بمعزل عن HTTP."
            )
        ),
        codeExample = """
# مثال معماري لنقطة نهاية FastAPI مع Pydantic v2 والتحقق الصارم
from dataclasses import dataclass
from typing import Literal

@dataclass(frozen=True)
class CourseCreateRequest:
    title: str
    level: Literal["beginner", "intermediate", "advanced"]
    lessons_count: int

def validate_and_create(req: CourseCreateRequest) -> tuple[int, dict[str, object]]:
    if len(req.title.strip()) < 3 or not (1 <= req.lessons_count <= 100):
        return 422, {"detail": "بيانات المسار غير صالحة"}
    return 201, {
        "status": "created",
        "title": req.title.strip(),
        "level": req.level,
        "lessons_count": req.lessons_count,
    }

code, body = validate_and_create(CourseCreateRequest("بايثون المتقدم", "advanced", 30))
print(f"HTTP {code} -> {body}")
        """.trimIndent(),
        expectedOutput = "HTTP 201 -> {'status': 'created', 'title': 'بايثون المتقدم', 'level': 'advanced', 'lessons_count': 30}",
        quiz = LessonQuiz(
            question = "لماذا نحدّد response_model منفصلاً عن نموذج قاعدة البيانات في نقاط نهاية FastAPI؟",
            options = listOf(
                "لتصفية الحقول الحساسة (مثل كلمات المرور) وضمان عقد استجابة ثابت وموثّق تلقائياً في OpenAPI",
                "لأن FastAPI ترفض إرجاع القواميس",
                "لتعطيل التحقق من المدخلات",
                "لزيادة حجم استجابة JSON"
            ),
            correctIndex = 0,
            explanationAr = "فصل response_model يحمي من تسريب حقول داخلية ويضمن تطابق الاستجابة مع التوثيق الرسمي."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_a4",
        levelId = LevelId.ADVANCED,
        orderInLevel = 4,
        title = "الاختبارات الاحترافية بـ pytest و Mocking (Testing & Quality)",
        subtitle = "نمط AAA، الاختبارات المعلمية @pytest.mark.parametrize، Fixtures، فحص الاستثناءات pytest.raises، و Mocking",
        durationMinutes = 30,
        coreConcept = "الاختبارات الآلية هي شبكة الأمان التي تسمح لك بتطوير مشروعك وتحديثه بثقة كاملة؛ وتُعد pytest الإطار المفضل في عالم Python لكتابة اختبارات موجزة، قابلة للتوسع بالمعاملات، ومعزولة عن الشبكة والقرص.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "نمط Arrange-Act-Assert وتأكيدات assert الطبيعية",
                explanation = "تُنظّم كل حالة اختبار في 3 خطوات واضحة: Arrange (تجهيز المدخلات)، Act (استدعاء الدالة)، Assert (التحقق من النتيجة). وتُعيد pytest تفصيلاً ذكياً دقيقاً عند فشل عبارة assert العادية دون الحاجة لدوال assertEqual المطوّلة.",
                tip = "سمِّ الاختبار بما يصف السلوك المتوقع مثل test_parse_score_rejects_negative_values."
            ),
            DeepDiveSection(
                title = "مضاعفة التغطية بـ @pytest.mark.parametrize",
                explanation = "بدلاً من نسخ نفس الاختبار 6 مرات لقيم حدّية مختلفة (0، 60، 100، -1، 101)، يتيح @pytest.mark.parametrize تمرير جدول مدخلات ونتائج متوقعة فتُشغّلها pytest كحالات مستقلة واضحة التقرير.",
                tip = "غطِّ دائماً القيم الحدية (Boundary Values): الصفر، القيمة الفارغة، الحد الأدنى، الحد الأقصى، والمدخلات التالفة."
            ),
            DeepDiveSection(
                title = "تجهيز البيئة وتنظيفها بـ Fixtures و tmp_path و monkeypatch",
                explanation = "توفر Fixtures تهيئة مشتركة نظيفة قابلة للحقن عبر اسم المعامل (مع yield للتنظيف). وتأتي pytest بـ fixtures مدمجة رائعة مثل tmp_path (مجلد مؤقت يُحذف تلقائياً لاختبار الملفات) و monkeypatch لتغيير متغيرات البيئة مؤقتاً.",
                tip = "استخدم tmp_path دائماً عند اختبار دوال قراءة/كتابة الملفات حتى لا تترك ملفات مؤقتة في المشروع."
            ),
            DeepDiveSection(
                title = "التحقق من الأخطاء بـ pytest.raises() واختبار async",
                explanation = "للتأكد أن الكود يرفض المدخلات الخاطئة كما هو مصمم، نكتب with pytest.raises(InvalidScoreError, match=\"خارج النطاق\"): parse_score(\"150\"). ولاختبار دوال async نستخدم إضافة pytest-asyncio مع @pytest.mark.asyncio.",
                tip = "تذكّر اختبار مسار الفشل (Unhappy Path) بنفس اهتمامك بمسار النجاح."
            ),
            DeepDiveSection(
                title = "متى نستخدم Fakes مقابل unittest.mock؟",
                explanation = "أفراطك في Mock للتفاصيل الداخلية يجعل الاختبارات هشة تنكسر مع أي إعادة هيكلة! فضّل حقن Fake بسيط ينفّذ نفس الـ Protocol (أو قاعدة SQLite في :memory:)، واحصر Mock على الحدود الخارجية مثل بوابات الدفع والبريد.",
                tip = "قس تغطية الاختبارات عبر pytest --cov=src لكن ركّز على جودة التأكيدات لا مطاردة نسبة 100% الشكلية."
            )
        ),
        codeExample = """
import unittest

def calculate_discount(price: float, percent: float) -> float:
    if price < 0 or not (0 <= percent <= 100):
        raise ValueError("قيم غير صالحة للخصم")
    return round(price * (1 - percent / 100), 2)

class DiscountTests(unittest.TestCase):
    def test_valid_discounts(self) -> None:
        cases = [(100.0, 20.0, 80.0), (200.0, 0.0, 200.0), (50.0, 100.0, 0.0)]
        for price, pct, expected in cases:
            with self.subTest(price=price, pct=pct):
                self.assertEqual(calculate_discount(price, pct), expected)

    def test_rejects_invalid_percent(self) -> None:
        with self.assertRaises(ValueError):
            calculate_discount(100.0, 120.0)

suite = unittest.defaultTestLoader.loadTestsFromTestCase(DiscountTests)
res = unittest.TextTestRunner(verbosity=0).run(suite)
print("اجتازت جميع الاختبارات:", res.wasSuccessful(), "| العدد:", res.testsRun)
        """.trimIndent(),
        expectedOutput = "اجتازت جميع الاختبارات: True | العدد: 2",
        quiz = LessonQuiz(
            question = "ما الفائدة الرئيسية لاستخدام fixture المدمج tmp_path في اختبارات pytest؟",
            options = listOf(
                "يوفر مسار مجلد مؤقت معزول لكل اختبار ككائن pathlib.Path ويُنظَّف تلقائياً دون تلويث مجلد المشروع",
                "يسرّع استعلامات الإنترنت",
                "يستبدل جميع الاستثناءات بالقيمة None",
                "يخزّن الملفات بشكل دائم في مجلد النظام"
            ),
            correctIndex = 0,
            explanationAr = "tmp_path يعزل اختبارات الملفات تماماً ويمنع تعارض الاختبارات أو بقاء ملفات مؤقتة."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_a5",
        levelId = LevelId.ADVANCED,
        orderInLevel = 5,
        title = "نموذج البيانات العميق والبرمجة الوصفية (Descriptors, __slots__ & Metaclasses)",
        subtitle = "بروتوكول الواصفات __get__/__set__/__set_name__، توفير الذاكرة بـ __slots__، __init_subclass__ ومتى تتجنب Metaclasses",
        durationMinutes = 35,
        coreConcept = "يعمل تحت غطاء Python نظام كائنات مرن للغاية يُعرف بـ Data Model؛ وفهم الواصفات (Descriptors) و __slots__ و __init_subclass__ يكشف لك كيف تعمل @property و @classmethod وإطارات مثل Django ORM و Pydantic داخلياً.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "كيف تعمل الواصفات (Descriptors: __get__, __set__, __set_name__)",
                explanation = "الواصف هو صنف يعرّف __get__ و/أو __set__ ويُخزّن كخاصية على مستوى الصنف. عند قراءة أو كتابة الخاصية على أي كائن، يفوّض المفسّر العملية تلقائياً للواصف! وتتيح __set_name__ للواصف معرفة اسم الحقل تلقائياً لإعادة استخدام منطق التحقق عبر عشرات الحقول.",
                tip = "@property و @classmethod و @staticmethod نفسها مبنية بالكامل فوق بروتوكول Descriptors!"
            ),
            DeepDiveSection(
                title = "توفير الذاكرة وتسريع الوصول عبر __slots__",
                explanation = "افتراضياً يحتفظ كل كائن بقاموس __dict__ ديناميكي يستهلك ذاكرة إضافية كبيرة. تعريف __slots__ = (\"x\", \"y\") يستبدل __dict__ بفتحات ثابتة مدمجة في الذاكرة، مما يوفر 40–60% من الذاكرة عند إنشاء ملايين الكائنات.",
                tip = "احذر في الوراثة: يجب أن يعرّف الصنف الفرعي __slots__ هو الآخر وإلا عاد __dict__ تلقائياً."
            ),
            DeepDiveSection(
                title = "خطاف التسجيل البسيط __init_subclass__ بدلاً من Metaclasses",
                explanation = "في 95% من الحالات التي كان يُلجأ فيها لـ Metaclasses المعقدة (مثل تسجيل جميع الإضافات Plugins أو التحقق من وجود حقل في الأصناف الفرعية)، يكفي تنفيذ دالة __init_subclass__(cls, **kwargs) داخل الصنف الأب بوضوح وبساطة فائقة!",
                tip = "تذكّر حكمة تيم بيترز: «الميتاكلاسات سحر عميق؛ إن تساءلت هل تحتاجها فأنت على الأرجح لا تحتاجها» — ابدأ بـ __init_subclass__ أو Class Decorator."
            ),
            DeepDiveSection(
                title = "التعامل الديناميكي مع الخصائص: __getattr__ مقابل __getattribute__",
                explanation = "تُستدعى __getattribute__ عند الوصول لكل خاصية (سهلة التسبب في تكرار لا نهائي)، بينما تُستدعى __getattr__ فقط عندما لا تُعثر على الخاصية بالطرق المعتادة، وهي الأنسب للوكلاء (Proxies) والتفويض الكسول.",
                tip = "استدعِ super().__getattribute__(name) دائماً إذا اضطررت لتجاوز __getattribute__."
            ),
            DeepDiveSection(
                title = "نظرة متوازنة على Metaclasses و type()",
                explanation = "في Python حتى الأصناف نفسها كائنات من الصنف type! الميتاكلاس (يرث من type) يتحكم في لحظة إنشاء الصنف نفسه (كما يفعل ABCMeta و EnumType). استخدمها فقط عند بناء مكتبات أطر عمل عامة تتطلب ذلك فعلاً.",
                tip = "فضّل البساطة والوضوح دائماً؛ الكود السهل الصيانة لفريقك يتفوق على السحر البرمجي المعقد."
            )
        ),
        codeExample = """
class PositiveInt:
    def __set_name__(self, owner: type, name: str) -> None:
        self.private_name = f"_{name}"

    def __get__(self, obj: object, objtype: type | None = None) -> int:
        return getattr(obj, self.private_name)

    def __set__(self, obj: object, value: int) -> None:
        if not isinstance(value, int) or value <= 0:
            raise ValueError("يجب أن تكون القيمة عدداً صحيحاً موجباً")
        setattr(obj, self.private_name, value)

class CoursePlugin:
    registry: dict[str, type["CoursePlugin"]] = {}

    def __init_subclass__(cls, plugin_name: str, **kwargs) -> None:
        super().__init_subclass__(**kwargs)
        cls.registry[plugin_name] = cls

class PythonTrack(CoursePlugin, plugin_name="python"):
    lessons = PositiveInt()

    def __init__(self, lessons: int) -> None:
        self.lessons = lessons

track = PythonTrack(30)
print("الدروس:", track.lessons, "| المسجّل تلقائياً:", list(CoursePlugin.registry.keys()))
        """.trimIndent(),
        expectedOutput = "الدروس: 30 | المسجّل تلقائياً: ['python']",
        quiz = LessonQuiz(
            question = "ما البديل الأبسط والأكثر توصية من كتابة Metaclass مخصصة لتسجيل الأصناف الفرعية تلقائياً عند تعريفها؟",
            options = listOf(
                "تنفيذ الخطاف __init_subclass__ في الصنف الأب (أو استخدام Class Decorator)",
                "استخدام المتغير العام global داخل __init__",
                "تعطيل الوراثة في Python",
                "كتابة حلقة while في بداية الملف"
            ),
            correctIndex = 0,
            explanationAr = "__init_subclass__ يوفّر خطافاً نظيفاً وبسيطاً يُستدعى تلقائياً كلما ورث صنف جديد دون تعقيد Metaclasses."
        ),
        track = DiplomaTrack.PYTHON
    )
)
