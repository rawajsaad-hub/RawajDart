package com.example.data.curriculum

object PythonCurriculum {

    val lessonsByLevel: Map<LevelId, List<DartLesson>> = mapOf(
        LevelId.BEGINNER to (pythonBeginnerLessonsPart1 + pythonBeginnerLessonsPart2),
        LevelId.INTERMEDIATE to (pythonIntermediateLessonsPart1 + pythonIntermediateLessonsPart2),
        LevelId.ADVANCED to (pythonAdvancedLessonsPart1 + pythonAdvancedLessonsPart2)
    )

    val levelProjects: Map<LevelId, PracticalProjectSpec> = mapOf(
        LevelId.BEGINNER to PracticalProjectSpec(
            id = "py_proj_beginner",
            levelId = LevelId.BEGINNER,
            title = "مشروع المبتدئ: محرك إدارة وتقارير درجات الطلاب بـ Python 3.12",
            summary = "ابنِ برنامج Python منظّم وفق PEP 8 مع Type Hints يقرأ سجلات الطلاب، يصنفها بـ match/case، يحسب التكاليف بدقة Decimal، يعالج المجموعات بـ Comprehensions و set/dict، ويحفظ التقرير بـ pathlib و json(ensure_ascii=False) مع معالجة أخطاء مخصصة.",
            requirements = listOf(
                "تعريف استثناء مخصص InvalidScoreError ودوال بتلميحات أنواع Type Hints ومعاملات افتراضية آمنة (None لا [])",
                "تصنيف النتائج عبر match/case وحساب القيم المالية بدقة Decimal وتنسيق المخرجات بـ f-strings",
                "استخدام enumerate و zip(strict=True) و List/Dict/Set Comprehensions و Generator Expression مع sum()",
                "استخدام عمليات القواميس والدمج | ومجموعات set لاكتشاف الدروس المكتملة والمتبقية بتعقيد O(1)",
                "تسلسل التقرير العربي عبر json.dumps(..., ensure_ascii=False) ومسارات pathlib.Path مع try/except/else"
            ),
            starterCode = "import json\nfrom decimal import Decimal\nfrom pathlib import Path\n\n# ابنِ محرك إدارة وتقارير الطلاب بـ Python هنا\ndef main() -> None:\n    print(\"جاهز لتشغيل محرك التقارير\")\n\nif __name__ == \"__main__\":\n    main()\n",
            expectedOutput = "تقرير طلابي عربي متكامل محفوظ بـ JSON ومعالج باستثناءات مخصصة و Decimal",
            track = DiplomaTrack.PYTHON
        ),
        LevelId.INTERMEDIATE to PracticalProjectSpec(
            id = "py_proj_intermediate",
            levelId = LevelId.INTERMEDIATE,
            title = "مشروع المتوسط: نظام مخزن دورات احترافي (OOP, Dataclasses, Decorators & SQLite)",
            summary = "طوّر وحدة Python متكاملة تجمع @dataclass(frozen=True, slots=True) و StrEnum، وعقد typing.Protocol، ومولّدات كسولة بـ yield و itertools، ومزخرف قياس/إعادة محاولة بـ @functools.wraps، ومدير سياق @contextmanager، ومستودع SQLite محصّن بالاستعلامات المعلمية ?.",
            requirements = listOf(
                "نمذجة الكيانات بـ @dataclass(frozen=True, slots=True) و StrEnum مع التحقق داخل __post_init__",
                "تعريف عقد typing.Protocol للمستودع وتطبيق التركيب بحقن الاعتماديات عبر __init__",
                "بناء مولّد كسول يستخدم yield أو yield from لتدفق السجلات دون تحميلها دفعة واحدة",
                "إنشاء مزخرف يحتفظ بهوية الدالة عبر @functools.wraps ومدير سياق عبر @contextmanager",
                "تنفيذ مستودع sqlite3 بـ row_factory = sqlite3.Row واستعلامات معلمية ? و Regex مع ZoneInfo/UTC"
            ),
            starterCode = "import sqlite3\nfrom dataclasses import dataclass\nfrom typing import Protocol\n\n# ابنِ طبقة النطاق والمزخرفات والمولّد ومستودع SQLite الآمن هنا\n",
            expectedOutput = "نظام مخزن دورات متكامل بـ OOP و SQLite الآمن والمزخرفات والمولّدات",
            track = DiplomaTrack.PYTHON
        ),
        LevelId.ADVANCED to PracticalProjectSpec(
            id = "py_proj_advanced",
            levelId = LevelId.ADVANCED,
            title = "مشروع المتقدم: خدمة تحليل ومعالجة غير متزامنة آمنة (AsyncIO, API, Security & Tests)",
            summary = "هندِس خدمة Python إنتاجية تجمع asyncio.TaskGroup مع asyncio.timeout و Semaphore، والتحقق الصارم من عقود API، وتجزئة كلمات المرور بـ pbkdf2_hmac و compare_digest، وتحليل إحصائي وتجمعات، وقياس الأداء بـ perf_counter، وأداة CLI بـ argparse واختبارات وحدة.",
            requirements = listOf(
                "تنفيذ عمليات I/O متزامنة عبر async def و asyncio.TaskGroup و asyncio.timeout و asyncio.Semaphore",
                "حماية البيانات الحساسة بـ secrets و hashlib.pbkdf2_hmac و hmac.compare_digest دون eval أو pickle",
                "بناء طبقة خدمة نظيفة (Clean Architecture) مع logging.getLogger(__name__) وواجهة CLI عبر argparse",
                "تحليل تجميعي للبيانات بـ statistics أو التوجيه المتجه وقياس الزمن بـ time.perf_counter()",
                "كتابة اختبارات آلية تغطي مسار النجاح وحالات الفشل والمدخلات الحدية (pytest/unittest)"
            ),
            starterCode = "import asyncio\nimport logging\nimport secrets\n\n# ابنِ الخدمة غير المتزامنة الآمنة القابلة للاختبار هنا\n",
            expectedOutput = "خدمة Python إنتاجية متكاملة بـ AsyncIO والأمن والتحليل والاختبارات",
            track = DiplomaTrack.PYTHON
        )
    )

    val diplomaCapstone = PracticalProjectSpec(
        id = "py_proj_capstone",
        levelId = null,
        title = "مشروع التخرج: منصة Backend وأتمتة وتحليل بيانات متكاملة بـ Python 3.12 (Clean Architecture)",
        summary = "ادمج جميع مهارات دبلوم Python المكثف (30 درساً): PEP 8 و Type Hints الحديثة، Decimal و match/case، المولّدات والمزخرفات ومديري السياق، OOP و @dataclass(frozen=True, slots=True) و Protocol، قاعدة SQLite المعلمية الآمنة، asyncio.TaskGroup و FastAPI/Pydantic، الأمن التشفيري بـ secrets/PBKDF2، تحليل البيانات، CLI، الاختبارات الآلية والتسجيل الإنتاجي.",
        requirements = listOf(
            "طبقة Domain معزولة: @dataclass(frozen=True, slots=True)، StrEnum، استثناءات نطاق مخصصة، وعقود Protocol",
            "طبقة Data & Security: مستودع SQLite باستعلامات معلمية ?، وتجزئة PBKDF2 + secrets + compare_digest",
            "طبقة Concurrency & API: دوال async مع TaskGroup/timeout/Semaphore، وعقود طلب/استجابة مدققة الأنواع",
            "طبقة Analytics & CLI: تجميع وتحليل إحصائي، أداة argparse مع --dry-run، وقياس الأداء بـ perf_counter",
            "الجودة والإنتاج: logging المنظّم، اختبارات آلية لحالات النجاح والفشل والحدود، وهيكلة جاهزة لـ Docker و CI"
        ),
        starterCode = "\"\"\"مشروع التخرج الشامل لدبلوم Python 3.12 الاحترافي.\"\"\"\nfrom __future__ import annotations\n\nimport asyncio\nimport logging\nfrom dataclasses import dataclass\n\n# ابنِ معمارية المنصة المتكاملة هنا\n",
        expectedOutput = "منصة Python 3.12 إنتاجية نظيفة وآمنة ومختبرة بالكامل",
        track = DiplomaTrack.PYTHON
    )

    val levelQuizzes: Map<LevelId, LevelAssessmentQuiz> = mapOf(
        LevelId.BEGINNER to LevelAssessmentQuiz(
            id = "quiz_py_beginner",
            levelId = LevelId.BEGINNER,
            titleAr = "اختبار مستوى Python المبتدئ",
            descriptionAr = "اختبار تطبيقي على PEP 8 و Decimal و match/case والحلقات والقوائم والقواميس والدوال و Comprehensions والملفات والاستثناءات",
            xpReward = 200,
            passingScore = 4,
            questions = listOf(
                LevelQuizQuestion(
                    id = "pq_b1",
                    questionAr = "اكتب دالة Python بتلميحات أنواع Type Hints تستخدم Decimal لحساب السعر مع ضريبة 15% وتطبعه بتنسيق f-string بمنزلتين.",
                    codeSnippet = "from decimal import Decimal\ndef with_tax(price: Decimal) -> Decimal:\n    return price * Decimal('1.15')\nprint(f'{with_tax(Decimal(\"100\")):.2f}')",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "Decimal يمنع أخطاء التقريب في الحسابات المالية و f-strings تنسّق المخرجات بدقة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "pq_b2",
                    questionAr = "اكتب دالة تستخدم مطابقة الأنماط match/case مع حارس شرطي if لتصنيف درجة طالب أو حدث.",
                    codeSnippet = "def grade(score: int) -> str:\n    match score:\n        case s if s >= 90: return 'امتياز'\n        case s if s >= 60: return 'ناجح'\n        case _: return 'راسب'\nprint(grade(94))",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "match/case مع حراس if توفّر تصنيفاً واضحاً وقابلاً للقراءة منذ Python 3.10.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "pq_b3",
                    questionAr = "اكتب حلقة تستخدم enumerate(..., start=1) و zip(..., strict=True) لطباعة قائمة مرقمة من الأسماء والدرجات.",
                    codeSnippet = "names = ['سارة', 'عمر']\nscores = [95, 88]\nfor idx, (n, s) in enumerate(zip(names, scores, strict=True), start=1):\n    print(f'{idx}. {n}: {s}')",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "دمج enumerate و zip(strict=True) يمنع أخطاء الفهارس ويكشف اختلاف أطوال القوائم فوراً.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "pq_b4",
                    questionAr = "ادمج قاموسين باستخدام المعامل | واحسب الفرق بين مجموعتين (set) ثم اطبع النتيجة.",
                    codeSnippet = "cfg = {'theme': 'light'} | {'theme': 'dark', 'lang': 'ar'}\nmissing = {'a', 'b', 'c'} - {'a'}\nprint(cfg, sorted(missing))",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "المعامل | يدمج القواميس بنظافة والمجموعات تحسب الفرق بتعقيد O(1) لكل عنصر.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "pq_b5",
                    questionAr = "اكتب دالة بمعامل افتراضي آمن (list[int] | None = None) و List Comprehension أو Generator Expression مع sum().",
                    codeSnippet = "def add_even(nums: list[int], acc: list[int] | None = None) -> int:\n    acc = [] if acc is None else acc\n    acc.extend(x for x in nums if x % 2 == 0)\n    return sum(acc)\nprint(add_even([1, 2, 3, 4]))",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "استخدام None كافتراضي يمنع مشاركة القائمة بين الاستدعاءات و Generator Expression توفّر الذاكرة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "pq_b6",
                    questionAr = "اكتب دالة تحوّل نصاً إلى رقم داخل try/except ValueError مع raise لاستثناء مخصص باستخدام from، أو تسلسل JSON عربي بـ ensure_ascii=False.",
                    codeSnippet = "import json\ndef parse_id(raw: str) -> int:\n    try:\n        return int(raw)\n    except ValueError as exc:\n        raise ValueError('رقم غير صالح') from exc\nprint(json.dumps({'ok': parse_id('42')}, ensure_ascii=False))",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "ربط الاستثناءات بـ raise ... from exc و ensure_ascii=False معياران أساسيان في بايثون العربية.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.PYTHON
        ),
        LevelId.INTERMEDIATE to LevelAssessmentQuiz(
            id = "quiz_py_intermediate",
            levelId = LevelId.INTERMEDIATE,
            titleAr = "اختبار مستوى Python المتوسط",
            descriptionAr = "اختبار تطبيقي على OOP و @property و Protocol و @dataclass والمولّدات والمزخرفات ومديري السياق و Type Hints و SQLite",
            xpReward = 240,
            passingScore = 4,
            questions = listOf(
                LevelQuizQuestion(
                    id = "pq_i1",
                    questionAr = "عرّف صنفاً يستخدم @property و setter للتحقق من عدم قبول قيمة سالبة مع @classmethod مصنعية.",
                    codeSnippet = "class Wallet:\n    def __init__(self, xp: int = 0) -> None:\n        self.xp = xp\n    @property\n    def xp(self) -> int: return self._xp\n    @xp.setter\n    def xp(self, v: int) -> None:\n        if v < 0: raise ValueError('سالب')\n        self._xp = v",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "@property تحمي ثوابت الصنف مع إبقاء واجهة الوصول بسيطة وطبيعية.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "pq_i2",
                    questionAr = "عرّف @dataclass(frozen=True, slots=True) مع StrEnum وتحقق داخل __post_init__.",
                    codeSnippet = "from dataclasses import dataclass\nfrom enum import StrEnum\nclass Level(StrEnum): BEG = 'beginner'\n@dataclass(frozen=True, slots=True)\nclass Lesson:\n    title: str\n    level: Level\nprint(Lesson('OOP', Level.BEG))",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "دمج frozen=True و slots=True مع StrEnum يبني نماذج بيانات ثابتة وخفيفة الذاكرة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "pq_i3",
                    questionAr = "اكتب دالة مولّد (Generator) تستخدم yield أو yield from وخذ منها أول 3 عناصر بـ itertools.islice.",
                    codeSnippet = "from itertools import islice\ndef counter(start: int = 1):\n    while True:\n        yield start\n        start += 1\nprint(list(islice(counter(), 3)))",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "yield و islice يعالجان التدفقات اللانهائية دون استهلاك الذاكرة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "pq_i4",
                    questionAr = "اكتب مزخرفاً (Decorator) يستخدم @functools.wraps(func) أو @functools.lru_cache فوق دالة.",
                    codeSnippet = "import functools\ndef log_call(fn):\n    @functools.wraps(fn)\n    def wrapper(*args, **kwargs):\n        return fn(*args, **kwargs)\n    return wrapper",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "@functools.wraps يحفظ اسم الدالة الأصلية ووثائقها داخل المزخرف.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "pq_i5",
                    questionAr = "اكتب مدير سياق باستخدام @contextlib.contextmanager مع try...finally حول yield.",
                    codeSnippet = "from contextlib import contextmanager\n@contextmanager\ndef managed():\n    try:\n        yield 'ready'\n    finally:\n        print('cleanup')\nwith managed() as s: print(s)",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "try...finally حول yield تضمن تحرير المورد دائماً حتى عند حدوث استثناء.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "pq_i6",
                    questionAr = "اكتب استعلام sqlite3 آمن باستخدام معاملات ? و sqlite3.Row في قاعدة :memory:.",
                    codeSnippet = "import sqlite3\nconn = sqlite3.connect(':memory:')\nconn.row_factory = sqlite3.Row\nconn.execute('CREATE TABLE t (name TEXT)')\nconn.execute('INSERT INTO t VALUES (?)', ('Python',))\nprint(conn.execute('SELECT name FROM t WHERE name = ?', ('Python',)).fetchone()['name'])",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الاستعلامات المعلمية ? تحمي قاعدة البيانات تماماً من ثغرة SQL Injection.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.PYTHON
        ),
        LevelId.ADVANCED to LevelAssessmentQuiz(
            id = "quiz_py_advanced",
            levelId = LevelId.ADVANCED,
            titleAr = "اختبار مستوى Python المتقدم",
            descriptionAr = "اختبار تطبيقي على AsyncIO و التوازي و APIs و pytest و Descriptors وتحليل البيانات والأمن والأداء والمعمارية النظيفة",
            xpReward = 280,
            passingScore = 4,
            questions = listOf(
                LevelQuizQuestion(
                    id = "pq_a1",
                    questionAr = "اكتب دالة async def تستخدم asyncio.TaskGroup و asyncio.timeout لتنفيذ مهمتين غير متزامنتين بأمان.",
                    codeSnippet = "import asyncio\nasync def job(x: int) -> int:\n    await asyncio.sleep(0.01)\n    return x * 2\nasync def main() -> None:\n    async with asyncio.timeout(1.0):\n        async with asyncio.TaskGroup() as tg:\n            t = tg.create_task(job(21))\n    print(t.result())\nasyncio.run(main())",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "TaskGroup مع timeout يوفران تزامناً منظماً يمنع تسريب المهام والتعليق اللانهائي.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "pq_a2",
                    questionAr = "اكتب كوداً يستخدم ThreadPoolExecutor أو ProcessPoolExecutor داخل with مع threading.Lock لحماية عداد مشترك.",
                    codeSnippet = "from concurrent.futures import ThreadPoolExecutor\nwith ThreadPoolExecutor(max_workers=2) as pool:\n    print(list(pool.map(lambda x: x * x, [2, 3, 4])))",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "concurrent.futures توفّر واجهة نظيفة وموحدة للتوازي مع إغلاق تلقائي للمجمع.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "pq_a3",
                    questionAr = "اكتب دالة تجزئة وتحقق من كلمة مرور باستخدام secrets.token_bytes و hashlib.pbkdf2_hmac و hmac.compare_digest.",
                    codeSnippet = "import hashlib, hmac, secrets\nsalt = secrets.token_bytes(16)\nh = hashlib.pbkdf2_hmac('sha256', b'secret', salt, 100_000)\nprint(hmac.compare_digest(h, h))",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الجمع بين ملح عشوائي من secrets و pbkdf2_hmac و compare_digest يطبّق أفضل ممارسات الأمن.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "pq_a4",
                    questionAr = "اكتب اختبار وحدة باستخدام unittest.TestCase أو pytest يتحقق من حالة نجاح وحالة رفع استثناء ValueError.",
                    codeSnippet = "import unittest\nclass T(unittest.TestCase):\n    def test_err(self):\n        with self.assertRaises(ValueError):\n            int('bad')",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "اختبار حالات النجاح والفشل معاً يضمن صمود الدوال ضد المدخلات الخاطئة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "pq_a5",
                    questionAr = "اكتب خطاف __init_subclass__ أو واصف Descriptor (__get__/__set__) أو أداة CLI بـ argparse.",
                    codeSnippet = "import argparse\np = argparse.ArgumentParser()\np.add_argument('--track', default='python')\nprint(p.parse_args(['--track', 'python']).track)",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الواجهات القياسية مثل argparse و __init_subclass__ تبني أدوات ومعماريات قابلة للتوسع.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "pq_a6",
                    questionAr = "اكتب كود قياس أداء بـ time.perf_counter() مع بحث O(1) بـ set أو خدمة منظّمة بـ logging.getLogger(__name__).",
                    codeSnippet = "import logging, time\nlogger = logging.getLogger(__name__)\nt0 = time.perf_counter()\ns = set(range(1000))\nlogger.info('found=%s in %.4fs', 999 in s, time.perf_counter() - t0)",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "القياس بـ perf_counter والتسجيل بـ logging مع هياكل O(1) أعمدة الأنظمة الإنتاجية.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.PYTHON
        )
    )
}
