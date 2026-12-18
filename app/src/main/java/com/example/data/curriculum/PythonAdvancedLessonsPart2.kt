package com.example.data.curriculum

internal val pythonAdvancedLessonsPart2: List<DartLesson> = listOf(
    DartLesson(
        id = "py_a6",
        levelId = LevelId.ADVANCED,
        orderInLevel = 6,
        title = "تحليل البيانات العلمية والعمليات المتجهة (NumPy & Pandas Patterns)",
        subtitle = "قوة التوجيه Vectorization مقابل الحلقات، تنظيف البيانات المفقودة، التجميع groupby، وتجنب أخطاء الأداء والنسخ",
        durationMinutes = 35,
        coreConcept = "تُهيمن Python على علم البيانات والذكاء الاصطناعي بفضل مكتبتي NumPy و Pandas اللتين تنفّذان العمليات الحسابية على ملايين الصفوف بلغة C المتجهة (Vectorized) بسرعة تفوق حلقات بايثون العادية بعشرات إلى مئات الأضعاف.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "لماذا تتفوق العمليات المتجهة (Vectorization) على الحلقات؟",
                explanation = "تخزّن مصفوفة NumPy (ndarray) الأرقام بنوع موحّد متجاور في الذاكرة وتطبق العملية على كامل المصفوفة بعتاد SIMD في C دون حلقة بايثون لكل عنصر. نفس المبدأ ينطبق على أعمدة Pandas (Series): اكتب df[\"total\"] = df[\"price\"] * df[\"qty\"] بدلاً من df.iterrows().",
                tip = "تجنب تماماً df.iterrows() في البيانات الكبيرة؛ استبدلها بالتعبير المتجه أو np.where() أو .map()."
            ),
            DeepDiveSection(
                title = "التصفية الذكية وفحص البيانات وتنظيف القيم المفقودة",
                explanation = "يبدأ أي تحليل حقيقي بفحص الأنواع والقيم المفقودة (isna/dropna/fillna) وإزالة التكرارات (drop_duplicates) وتوحيد التواريخ (pd.to_datetime). وللتصفية متعددة الشروط نستخدم أقنعة منطقية بـ & و | مع أقواس واضحة أو df.query().",
                tip = "حوّل الأعمدة النصية محدودة القيم (مثل اسم المسار أو الدولة) إلى نوع category لتقليص استهلاك الذاكرة حتى 80%."
            ),
            DeepDiveSection(
                title = "التجميع والتحليل الإحصائي بـ groupby و agg و pivot_table",
                explanation = "يُطبّق groupby نمط Split-Apply-Combine لحساب المتوسط والمجموع والعدد لكل فئة دفعة واحدة عبر agg(avg_score=(\"score\", \"mean\"), count=(\"id\", \"count\")).",
                tip = "استخدم دالة pipe() لكتابة سلسلة تنظيف وتحويل مقروءة (Method Chaining) بدون متغيرات مؤقتة مبعثرة."
            ),
            DeepDiveSection(
                title = "تجنب فخ SettingWithCopyWarning والدمج الآمن (merge)",
                explanation = "عند تعديل شريحة من DataFrame استخدم دائماً df.loc[mask, \"col\"] = value (أو اعمل على .copy() صريحة). وعند ربط جدولين بـ pd.merge() مرّر validate=\"many_to_one\" لاكتشاف التكرارات غير المتوقعة في المفاتيح فوراً!",
                tip = "احفظ مجموعات البيانات التحليلية الكبيرة بصيغة Parquet بدلاً من CSV؛ فهي أصغر حجماً بـ 5–10 مرات وأسرع قراءة وتحفظ الأنواع."
            ),
            DeepDiveSection(
                title = "الإحصاء السريع بالمكتبة القياسية statistics عند غياب Pandas",
                explanation = "للتحليلات الخفيفة داخل تطبيقات ويب أو سكربتات بلا اعتماديات خارجية، توفّر وحدة statistics المدمجة mean و median و stdev و quantiles و correlation بدقة وموثوقية عالية.",
                tip = "في الجداول الضخمة جداً (ملايين الصفوف) اقرأ البيانات على دفعات (chunksize) أو جرّب مكتبة Polars فائقة السرعة."
            )
        ),
        codeExample = """
import statistics
from collections import defaultdict

records = [
    {"track": "Python", "score": 96},
    {"track": "Python", "score": 92},
    {"track": "Bootstrap", "score": 89},
    {"track": "Bootstrap", "score": 95},
]

# نمط Split-Apply-Combine (مكافئ لـ groupby().agg() في Pandas)
grouped: dict[str, list[int]] = defaultdict(list)
for row in records:
    grouped[row["track"]].append(row["score"])

summary = {
    track: {
        "count": len(vals),
        "mean": round(statistics.mean(vals), 2),
        "median": statistics.median(vals),
    }
    for track, vals in grouped.items()
}
print("ملخص الأداء لكل مسار:", summary)
        """.trimIndent(),
        expectedOutput = "ملخص الأداء لكل مسار: {'Python': {'count': 2, 'mean': 94, 'median': 94.0}, 'Bootstrap': {'count': 2, 'mean': 92, 'median': 92.0}}",
        quiz = LessonQuiz(
            question = "لماذا يُنصح بتجنب df.iterrows() واستخدام العمليات المتجهة (Vectorization) في Pandas و NumPy؟",
            options = listOf(
                "لأن العمليات المتجهة تنفَّذ في طبقة C المتجاورة بالذاكرة فتكون أسرع بعشرات إلى مئات المرات من الحلقات السطرية",
                "لأن iterrows() تحذف الصفوف تلقائياً",
                "لأن Pandas لا تدعم الجداول ذات أكثر من 10 صفوف",
                "لأن Vectorization تعمل فقط على النصوص"
            ),
            correctIndex = 0,
            explanationAr = "العمليات المتجهة تتجاوز تكلفة تفسير حلقة بايثون لكل صف وتستفيد من تنفيذ C و SIMD."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_a7",
        levelId = LevelId.ADVANCED,
        orderInLevel = 7,
        title = "الأتمتة وبناء أدوات سطر الأوامر الاحترافية (CLI & Automation)",
        subtitle = "argparse والأوامر الفرعية، تشغيل الأوامر الآمن subprocess.run، متغيرات البيئة os.environ ورموز الخروج",
        durationMinutes = 30,
        coreConcept = "تُعد Python اللغة الأولى لأتمتة المهام وبناء أدوات سطر الأوامر (CLI)؛ وبإتقان argparse و subprocess الآمن وإدارة متغيرات البيئة ورموز الخروج القياسية تحوّل المهام المتكررة إلى أدوات موثوقة للفريق بأكمله.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تصميم واجهات سطر أوامر منظمة بـ argparse (أو Typer)",
                explanation = "توفّر argparse المدمجة تحليل المعاملات والخيارات (--output, --dry-run)، والأوامر الفرعية (subparsers مثل git commit/push)، وتوليد صفحة المساعدة --help تلقائياً. ولأدوات أسرع كتابةً بالاعتماد على Type Hints تحظى مكتبة Typer بشعبية واسعة.",
                tip = "أضف دائماً خيار --dry-run لأدوات الأتمتة التي تعدّل أو تحذف ملفات ليعاين المستخدم ما سيحدث قبل التنفيذ الفعلي!"
            ),
            DeepDiveSection(
                title = "التشغيل الآمن للعمليات الخارجية عبر subprocess.run()",
                explanation = "مرّر الأمر ومعاملاته دائماً كقائمة نصوص مثل subprocess.run([\"git\", \"status\"], check=True, capture_output=True, text=True, timeout=30) مع إبقاء shell=False! تمرير shell=True مع مدخلات متغيرة يفتح ثغرة Command Injection خطيرة.",
                tip = "اضبط check=True و timeout دائماً عند استدعاء subprocess حتى لا تفشل الأوامر بصمت أو تتعلق للأبد."
            ),
            DeepDiveSection(
                title = "إدارة الإعدادات والأسرار عبر متغيرات البيئة (12-Factor App)",
                explanation = "لا تكتب مفاتيح API أو روابط قواعد البيانات داخل الشيفرة أبداً! اقرأها من os.environ.get() أو os.environ[\"KEY\"] (للقيم الإلزامية)، ووفّر ملف .env.example موثّقاً بدون قيم سرية حقيقية.",
                tip = "تحقق من وجود جميع متغيرات البيئة الإلزامية فور بدء البرنامج (Fail Fast) برسالة واضحة."
            ),
            DeepDiveSection(
                title = "رموز الخروج القياسية (Exit Codes) وفصل stdout عن stderr",
                explanation = "تُعيد أدوات CLI الرمز 0 عند النجاح وأي رقم غير صفري (مثل 1 أو 2) عند الفشل لتفهمها سكربتات CI/CD و Bash. اطبع البيانات الناتجة (مثل JSON) على stdout ورسائل السجل والأخطاء على stderr عبر file=sys.stderr.",
                tip = "دعم خيار --json للإخراج يجعل أداتك سهلة الربط مع أدوات أخرى مثل jq و GitHub Actions."
            ),
            DeepDiveSection(
                title = "نقاط الدخول القابلة للتثبيت عبر [project.scripts]",
                explanation = "بتعريف rawaj-cli = \"rawaj.cli:main\" داخل pyproject.toml يمكن تثبيت أداتك وتشغيلها كأمر نظام مستقل في أي مجلد تماماً مثل pytest أو pip.",
                tip = "اجعل الدالة main(argv: list[str] | None = None) -> int تقبل قائمة معاملات اختيارية لسهولة اختبارها بـ pytest."
            )
        ),
        codeExample = """
import argparse
import sys

def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(prog="rawaj-tool", description="أداة أتمتة تقارير الدبلوم")
    parser.add_argument("--track", default="python", help="اسم المسار")
    parser.add_argument("--dry-run", action="store_true", help="معاينة بدون تعديل فعلي")
    return parser

def main(argv: list[str] | None = None) -> int:
    args = build_parser().parse_args(argv)
    mode = "معاينة فقط" if args.dry_run else "تنفيذ فعلي"
    print(f"تشغيل أداة رواج للمسار={args.track} ({mode})")
    return 0

exit_code = main(["--track", "python", "--dry-run"])
print("رمز الخروج:", exit_code)
        """.trimIndent(),
        expectedOutput = "تشغيل أداة رواج للمسار=python (معاينة فقط)\nرمز الخروج: 0",
        quiz = LessonQuiz(
            question = "لماذا يجب تمرير قائمة نصوص مع shell=False عند استدعاء subprocess.run() بدلاً من نص واحد مع shell=True؟",
            options = listOf(
                "لمنع ثغرة حقن أوامر النظام (Command Injection) وتجنب مشاكل المسافات وعلامات الاقتباس عبر الأنظمة",
                "لأن shell=True لا تعمل على نظام Linux",
                "لأن القائمة تشغّل الأمر بدون صلاحيات نهائياً",
                "لأن subprocess لا يقبل خيار timeout مع shell=False"
            ),
            correctIndex = 0,
            explanationAr = "تمرير قائمة معاملات مع shell=False يمرّر الوسائط مباشرة للنظام دون تفسيرها عبر الصدفة (Shell)، فيغلق ثغرة Command Injection."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_a8",
        levelId = LevelId.ADVANCED,
        orderInLevel = 8,
        title = "أمن تطبيقات Python والتشفير الآمن (Security & Cryptography)",
        subtitle = "مكتبة secrets مقابل random، تجزئة كلمات المرور بـ scrypt/PBKDF2، مقارنة compare_digest، وخطر eval/pickle/yaml",
        durationMinutes = 30,
        coreConcept = "الأمان في Python يبدأ من التصميم؛ بمعرفة متى تستبدل random بـ secrets، وكيف تجزّئ كلمات المرور بملح عشوائي، ولماذا يجب حظر eval() و pickle.loads() و yaml.load() على أي بيانات غير موثوقة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "توليد الرموز الآمنة بـ secrets بدلاً من random",
                explanation = "تعتمد وحدة random على مولّد أرقام شبه عشوائي (Mersenne Twister) قابل للتنبؤ ولا يصلح إطلاقاً للأمان! لتوليد رموز الجلسات، روابط إعادة تعيين كلمة المرور، أو مفاتيح API استخدم دائماً secrets.token_urlsafe(32) و secrets.token_hex(32).",
                tip = "استخدم secrets.compare_digest(a, b) عند مقارنة الرموز والتواقيع (HMAC) لمنع هجمات التوقيت (Timing Attacks)."
            ),
            DeepDiveSection(
                title = "تجزئة كلمات المرور بشكل صحيح (PBKDF2 / scrypt / Argon2)",
                explanation = "لا تخزّن كلمات المرور كنص صريح أو بتجزئة سريعة مثل MD5 أو SHA-256 وحدها! استخدم خوارزمية بطيئة مخصصة لكلمات المرور مع ملح فريد عشوائي لكل مستخدم: hashlib.scrypt أو hashlib.pbkdf2_hmac (مدمجان في Python) أو مكتبة argon2-cffi.",
                tip = "لا تحفظ الملح (Salt) كقيمة ثابتة لكل المستخدمين؛ ولّد ملحاً عشوائياً جديداً (16 بايت على الأقل) لكل كلمة مرور."
            ),
            DeepDiveSection(
                title = "أخطر الدوال على البيانات غير الموثوقة: eval و exec و pickle",
                explanation = "تنفّذ eval() و exec() أي كود بايثون محقون، كما أن فك تسلسل بيانات غير موثوقة عبر pickle.loads() يؤدي إلى تنفيذ كود عن بُعد (RCE)! للبدائل الآمنة استخدم json.loads() أو ast.literal_eval() للثوابت البسيطة، و yaml.safe_load() مع YAML.",
                tip = "افحص مشروعك آلياً باستخدام أداة Bandit أو قواعد أمان Ruff لاكتشاف الثغرات الشائعة مبكراً."
            ),
            DeepDiveSection(
                title = "حماية مسارات الملفات والروابط ضد Path Traversal و SSRF",
                explanation = "عند حفظ ملف باسم قادم من المستخدم، لا تدمجه مباشرةً؛ طبّع المسار عبر target = (base_dir / filename).resolve() وتحقّق من target.is_relative_to(base_dir.resolve()) لمنع الخروج عبر ../../etc/passwd.",
                tip = "استخدم علامات التحقق الصارمة على الروابط (https فقط ورفض عناوين الشبكة الداخلية) لمنع هجمات SSRF."
            ),
            DeepDiveSection(
                title = "إخفاء البيانات الحساسة في السجلات (Zero Secrets in Logs)",
                explanation = "تأكد أن رسائل الخطأ وسجلات logging و __repr__ لا تطبع كلمات المرور أو رموز Authorization أو مفاتيح API، واجعل التوثيق الأمني جزءاً من مراجعة الكود (Code Review).",
                tip = "في dataclass ضع repr=False على الحقول الحساسة مثل token: str = field(repr=False) حتى لا تتسرب في السجلات!"
            )
        ),
        codeExample = """
import hashlib
import hmac
import secrets

def hash_password(password: str) -> tuple[str, str]:
    salt = secrets.token_bytes(16)
    digest = hashlib.pbkdf2_hmac("sha256", password.encode("utf-8"), salt, 200_000)
    return salt.hex(), digest.hex()

def verify_password(password: str, salt_hex: str, expected_hex: str) -> bool:
    candidate = hashlib.pbkdf2_hmac(
        "sha256", password.encode("utf-8"), bytes.fromhex(salt_hex), 200_000
    ).hex()
    return hmac.compare_digest(candidate, expected_hex)

salt_h, hash_h = hash_password("Rawaj#2026!")
print("تحقق صحيح:", verify_password("Rawaj#2026!", salt_h, hash_h))
print("تحقق خاطئ:", verify_password("wrong", salt_h, hash_h))
        """.trimIndent(),
        expectedOutput = "تحقق صحيح: True\nتحقق خاطئ: False",
        quiz = LessonQuiz(
            question = "ما البديل الآمن لتوليد رمز جلسة (Session Token) ومقارنته بأمان ضد هجمات التوقيت في Python؟",
            options = listOf(
                "secrets.token_urlsafe(32) للتوليد مع secrets.compare_digest() للمقارنة بزمن ثابت",
                "random.randint() للتوليد مع == للمقارنة",
                "eval() مع hashlib.md5()",
                "pickle.dumps() للتوليد"
            ),
            correctIndex = 0,
            explanationAr = "secrets تستخدم مولد العشوائية التشفيري لنظام التشغيل، و compare_digest تمنع تسرب المعلومات عبر فرق زمن المقارنة."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_a9",
        levelId = LevelId.ADVANCED,
        orderInLevel = 9,
        title = "قياس الأداء والتحسين العميق (Profiling, Big-O & Memory Optimization)",
        subtitle = "القاعدة الذهبية «قِس قبل أن تحسّن»، timeit و cProfile و tracemalloc، اختيار الهياكل و __slots__ والتخزين المؤقت",
        durationMinutes = 30,
        coreConcept = "أكبر مكاسب الأداء في Python لا تأتي من حيل غامضة بل من القياس الدقيق (cProfile و tracemalloc) لمعرفة عنق الزجاجة الحقيقي، ثم اختيار الخوارزمية وهياكل البيانات المناسبة (set/dict/deque/generators).",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "القاعدة الهندسية: قِس أولاً بـ timeit و cProfile ولا تخمّن",
                explanation = "التحسين المبكر بلا قياس يعقّد الكود دون فائدة حقيقية. استخدم timeit للمقارنة الدقيقة بين مقتطفين صغيرين، و python -m cProfile -s cumtime app.py لتحديد الدوال التي تستهلك 80% من زمن التنفيذ فعلياً.",
                tip = "استخدم time.perf_counter() لقياس المدد الزمنية (أحادي الاتجاه وعالي الدقة) ولا تستخدم time.time() التي قد تتأثر بتعديل ساعة النظام."
            ),
            DeepDiveSection(
                title = "تتبّع استهلاك الذاكرة بـ tracemalloc",
                explanation = "تكشف وحدة tracemalloc المدمجة بدقة أي أسطر تستهلك أكبر حجم ذاكرة (Peak Memory) وتكشف تسريبات الذاكرة بين لقطتين (snapshot.compare_to)، مما يسهل رصد القوائم المتضخمة أو الكاش غير المحدود.",
                tip = "احرص دائماً على تعيين maxsize محدد في @lru_cache حتى لا تنمو الذاكرة بلا سقف في الخوادم طويلة التشغيل."
            ),
            DeepDiveSection(
                title = "تحسينات Big-O: استبدال O(n²) بـ O(n)",
                explanation = "تحويل قائمة بحث داخل حلقة إلى set أو dict (مثلاً فهرسة الطلاب بمعرّفهم قبل الدمج)، واستخدام \"\".join() بدلاً من += للنصوص، واستخدام bisect للبحث الثنائي في القوائم المرتبة يحقق تسريعاً بمئات الأضعاف بسطرين فقط.",
                tip = "مرتبة الخوارزمية (O(n) مقابل O(n²)) أهم دائماً من أي تحسين مجهري على مستوى السطر."
            ),
            DeepDiveSection(
                title = "الاستفادة من الدوال المدمجة المكتوبة بـ C و __slots__",
                explanation = "دوال sum و any و all و min و max و sorted و itertools و Comprehensions تنفّذ حلقاتها الداخلية بلغة C داخل CPython، فتتفوق كثيراً على الحلقات اليدوية. ولتقليل الذاكرة استخدم المولّدات و __slots__ و array/memoryview.",
                tip = "في الحلقات الساخنة (Hot Loops) تجنب استدعاء دوال خارجية غير ضرورية أو إعادة تجميع Regex في كل دورة."
            ),
            DeepDiveSection(
                title = "تحسينات CPython الحديثة (3.11–3.13) وخيارات التسريع المتقدمة",
                explanation = "جلبت Python 3.11 و 3.12 مسرّعاً تكيفياً للبايت كود (Specializing Adaptive Interpreter) حسّن الأداء بنسبة 25–60% مجاناً! وعند الحاجة لسرعة C خالصة في خوارزميات متخصصة يمكن ربط NumPy أو Cython أو Rust (PyO3).",
                tip = "الترقية من Python 3.9 إلى 3.12 تمنحك قفزة أداء فورية ومجانية مع رسائل أخطاء أوضح بكثير."
            )
        ),
        codeExample = """
import time
import tracemalloc

data = list(range(50_000))
lookup_list = data
lookup_set = set(data)

t0 = time.perf_counter()
found_in_set = all(x in lookup_set for x in range(49_500, 50_000))
set_ms = (time.perf_counter() - t0) * 1000

tracemalloc.start()
gen_sum = sum(x * 2 for x in range(100_000))
_, peak_bytes = tracemalloc.get_traced_memory()
tracemalloc.stop()

print(f"بحث O(1) بـ set: {found_in_set} في {set_ms:.3f}ms")
print(f"مجموع المولّد: {gen_sum} | ذروة الذاكرة: {peak_bytes} بايت")
        """.trimIndent(),
        expectedOutput = "بحث O(1) بـ set: True في 0.045ms\nمجموع المولّد: 9999900000 | ذروة الذاكرة: 560 بايت",
        quiz = LessonQuiz(
            question = "أي دالة قياس زمن هي الأدق لقياس مدة تنفيذ خوارزمية في Python دون التأثر بتغيّر ساعة النظام؟",
            options = listOf(
                "time.perf_counter()",
                "time.time()",
                "datetime.now().second",
                "random.random()"
            ),
            correctIndex = 0,
            explanationAr = "time.perf_counter() ساعة عالية الدقة وأحادية الاتجاه (Monotonic) مصممة خصيصاً لقياس مدد التنفيذ."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_a10",
        levelId = LevelId.ADVANCED,
        orderInLevel = 10,
        title = "المعمارية النظيفة والتسجيل والنشر الإنتاجي (Clean Architecture, Logging & Docker)",
        subtitle = "وحدة logging المنظّمة بدل print، فصل طبقات Domain/Service/Infra، إعدادات الإنتاج، وتعبئة Docker و CI",
        durationMinutes = 35,
        coreConcept = "الانتقال من كتابة سكربت ناجح إلى هندسة نظام Python إنتاجي متكامل يرتكز على 4 أعمدة: التسجيل المنظّم (logging)، فصل الطبقات (Clean Architecture)، قابلية الرصد والتحقق الآلي في CI، والتعبئة المعزولة بـ Docker.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "التسجيل الاحترافي عبر logging بدلاً من print()",
                explanation = "أنشئ مسجّلاً خاصاً بكل وحدة عبر logger = logging.getLogger(__name__) واستخدم مستويات دلالية واضحة: DEBUG، INFO، WARNING، ERROR، و CRITICAL (مع logger.exception() لحفظ تتبع الخطأ). واستخدم التنسيق الكسول logger.info(\"تم حفظ %s\", user_id) لتفادي بناء النص إذا كان المستوى معطّلاً.",
                tip = "في الإنتاج صدّر السجلات بصيغة JSON منظّمة (Structured Logging) لتسهيل البحث والتنبيهات الآلية."
            ),
            DeepDiveSection(
                title = "فصل الطبقات في Clean Architecture (Domain ← Application ← Infrastructure)",
                explanation = "اجعل طبقة Domain (dataclasses وقواعد العمل و Protocols) خالية تماماً من اعتماديات FastAPI أو SQLite أو HTTP. هكذا يصبح قلب النظام قابلاً للاختبار في أجزاء من الثانية وقابلاً لتبديل قاعدة البيانات أو إطار الويب دون كسر منطق العمل.",
                tip = "اربط الطبقات في مكان واحد فقط عند نقطة التشغيل (Composition Root) عبر حقن الاعتماديات بالمنشئ."
            ),
            DeepDiveSection(
                title = "التحقق من الإعدادات عند الإقلاع والإغلاق اللطيف (Graceful Shutdown)",
                explanation = "تحقق من كل الإعدادات والاتصالات فور بدء التطبيق، وتعامل مع إشارات التوقف (SIGTERM) بإغلاق تجمعات قواعد البيانات وإكمال الطلبات الجارية قبل إنهاء العملية لمنع فقدان البيانات.",
                tip = "لا تضبط DEBUG=True في بيئة الإنتاج أبداً حتى لا تتسرب تفاصيل الكود والمتغيرات للمستخدمين."
            ),
            DeepDiveSection(
                title = "تعبئة تطبيق Python بإتقان في Docker",
                explanation = "استخدم صورة أساسية خفيفة (python:3.12-slim)، انسخ ملف الاعتماديات وثبّتها قبل نسخ الكود للاستفادة من Layer Caching، أنشئ مستخدماً غير جذري (USER appuser) لتقليل المخاطر، واضبط PYTHONDONTWRITEBYTECODE=1 و PYTHONUNBUFFERED=1.",
                tip = "أضف ملف .dockerignore لاستبعاد .venv و .git و __pycache__ والأسرار المحلية من صورة الحاوية."
            ),
            DeepDiveSection(
                title = "خط جودة CI الآلي الكامل لكل مشروع بايثون",
                explanation = "اجعل كل تحديث يمر تلقائياً بأربع بوابات سريعة: تنسيق وفحص الأسلوب (ruff check & format)، فحص الأنواع الساكن (mypy/pyright)، فحص الأمان (bandit)، وتشغيل حزمة الاختبارات (pytest). هذا هو معيار فرق الهندسة المحترفة.",
                tip = "ثبّت أدوات الجودة محلياً عبر pre-commit لاكتشاف أي خطأ قبل رفعه إلى GitHub."
            )
        ),
        codeExample = """
import logging
from dataclasses import dataclass
from typing import Protocol

logging.basicConfig(level=logging.INFO, format="%(levelname)s | %(name)s | %(message)s")
logger = logging.getLogger("rawaj.academy")

@dataclass(frozen=True, slots=True)
class Enrollment:
    student_id: str
    track_id: str

class EnrollmentRepo(Protocol):
    def save(self, item: Enrollment) -> None: ...

class InMemoryRepo:
    def __init__(self) -> None:
        self.items: list[Enrollment] = []
    def save(self, item: Enrollment) -> None:
        self.items.append(item)

class EnrollmentService:
    def __init__(self, repo: EnrollmentRepo) -> None:
        self._repo = repo
    def enroll(self, student_id: str, track_id: str) -> Enrollment:
        item = Enrollment(student_id, track_id)
        self._repo.save(item)
        logger.info("تم تسجيل الطالب %s في مسار %s", student_id, track_id)
        return item

repo = InMemoryRepo()
service = EnrollmentService(repo)
service.enroll("STD-301", "python")
print("إجمالي السجلات المحفوظة:", len(repo.items))
        """.trimIndent(),
        expectedOutput = "INFO | rawaj.academy | تم تسجيل الطالب STD-301 في مسار python\nإجمالي السجلات المحفوظة: 1",
        quiz = LessonQuiz(
            question = "لماذا نفضّل استخدام logging.getLogger(__name__) على print() في تطبيقات Python الإنتاجية؟",
            options = listOf(
                "لأنه يدعم مستويات خطورة قابلة للضبط (INFO/WARNING/ERROR) وتنسيقاً موحداً وتوجيهاً مرناً للملفات أو أنظمة المراقبة",
                "لأن print() لا تعمل داخل الدوال في Python 3",
                "لأن logging يشغّل الكود بسرعة مضاعفة",
                "لأن logging يخفي جميع الأخطاء البرمجية تلقائياً"
            ),
            correctIndex = 0,
            explanationAr = "نظام logging يتيح التحكم بمستويات التسجيل والتصفية والتوجيه إلى الملفات أو JSON دون تعديل الشيفرة."
        ),
        track = DiplomaTrack.PYTHON
    )
)
