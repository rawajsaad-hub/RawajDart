package com.example.data.curriculum

internal val pythonBeginnerLessonsPart1: List<DartLesson> = listOf(
    DartLesson(
        id = "py_b1",
        levelId = LevelId.BEGINNER,
        orderInLevel = 1,
        title = "مدخل إلى Python 3.12 وأسلوب الكتابة النظيفة (PEP 8 & Type Hints)",
        subtitle = "بنية المسافات البادئة، المتغيرات الديناميكية، print/input، توثيق Docstrings وتلميحات الأنواع",
        durationMinutes = 25,
        coreConcept = "تعتمد Python فلسفة الوضوح والبساطة (Zen of Python)؛ فهي تستغني عن الأقواس المعقوفة لصالح المسافات البادئة الصارمة (4 مسافات)، وتجمع بين التنميط الديناميكي القوي وتلميحات الأنواع الاختيارية (Type Hints) لبناء برامج مقروءة وقابلة للتوسع.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "المسافات البادئة (Indentation) ودليل PEP 8 القياسي",
                explanation = "في Python تُحدّد المسافات البادئة بنية الكتل البرمجية نفسها؛ خلط علامة Tab مع المسافات يسبب خطأ IndentationError. ينص دليل PEP 8 على استخدام 4 مسافات لكل مستوى، وتسمية المتغيرات والدوال بـ snake_case، والثوابت بـ UPPER_SNAKE_CASE، والأصناف بـ PascalCase.",
                tip = "استخدم أداة Ruff أو Black لتنسيق كود Python تلقائياً وفق معيار PEP 8 دون جهد يدوي."
            ),
            DeepDiveSection(
                title = "المتغيرات كمراجع للكائنات والتنميط الديناميكي القوي",
                explanation = "كل قيمة في Python هي كائن (Object) في الذاكرة، والمتغير مجرد اسم يشير إلى ذلك الكائن. وتُعد Python لغة ذات تنميط ديناميكي قوي (Strongly & Dynamically Typed): يمكن إعادة ربط الاسم بقيمة من نوع آخر، لكنها ترفض جمع نص مع رقم ضمنياً مثل \"5\" + 2 وتطلق TypeError لحمايتك.",
                tip = "تحقّق من النوع وقت التصحيح باستخدام isinstance(value, int) بدلاً من type(value) == int لدعم الوراثة."
            ),
            DeepDiveSection(
                title = "الإخراج الاحترافي بـ print() وقراءة المدخلات بـ input()",
                explanation = "تقبل الدالة print() معاملات مفيدة مثل sep لتغيير الفاصل بين العناصر، و end لتغيير محرف نهاية السطر (الافتراضي \\n)، و flush=True للتفريغ الفوري. أما input() فتعيد دائماً نصاً (str)، لذلك يجب تحويل الرقم صراحةً عبر int() أو float().",
                tip = "نظّف مدخلات المستخدم فور قراءتها عبر input().strip() لإزالة المسافات الزائدة في البداية والنهاية."
            ),
            DeepDiveSection(
                title = "تلميحات الأنواع (Type Hints) منذ البداية",
                explanation = "كتابة student_name: str = \"سارة\" و lessons_count: int = 30 لا تغير سلوك التشغيل لكنها توثق نيتك بوضوح وتُمكّن المحرر وأدوات مثل mypy و Pyright من اكتشاف أخطاء الأنواع قبل تشغيل البرنامج.",
                tip = "ابدأ بكتابة Type Hints في معاملات الدوال وقيم إرجاعها؛ فهذا يرفع جودة كودك فوراً."
            ),
            DeepDiveSection(
                title = "التعليقات الفعالة وتوثيق Docstrings",
                explanation = "تُستخدم علامة # للتعليقات السطرية التي تشرح «لماذا» اتخذت قراراً معيناً لا «ماذا» يفعل السطر الواضح، بينما تُكتب وثائق الدوال والوحدات بين ثلاث علامات اقتباس \"\"\"...\"\"\" لتكون متاحة تلقائياً عبر الدالة help().",
                tip = "اجعل أسماء متغيراتك معبّرة بذاتها مثل total_lessons بدلاً من x لتقلل الحاجة للتعليقات."
            )
        ),
        codeExample = """
\"\"\"برنامج ترحيبي منظّم وفق PEP 8 مع Type Hints.\"\"\"

ACADEMY_NAME: str = "أكاديمية رواج"

def build_welcome(student_name: str, lessons_total: int) -> str:
    clean_name = student_name.strip()
    return f"مرحباً {clean_name} في {ACADEMY_NAME} — دبلوم بايثون ({lessons_total} درساً)"

if __name__ == "__main__":
    message = build_welcome("  أحمد  ", 30)
    print(message, sep=" | ", end="\n✓ جاهز للانطلاق\n")
        """.trimIndent(),
        expectedOutput = "مرحباً أحمد في أكاديمية رواج — دبلوم بايثون (30 درساً)\n✓ جاهز للانطلاق",
        quiz = LessonQuiz(
            question = "ماذا يحدث عند تنفيذ التعبير \"10\" + 5 في Python 3؟",
            options = listOf(
                "يطلق خطأ TypeError لأن Python لغة قوية التنميط لا تجمع نصاً ورقماً ضمنياً",
                "يعيد النص \"105\" تلقائياً",
                "يعيد الرقم 15 تلقائياً",
                "يعيد القيمة None بدون خطأ"
            ),
            correctIndex = 0,
            explanationAr = "Python لا تجري تحويلاً ضمنياً بين str و int عند الجمع، ويجب التحويل الصريح عبر int(\"10\") + 5."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_b2",
        levelId = LevelId.BEGINNER,
        orderInLevel = 2,
        title = "أنواع البيانات العددية والسلاسل النصية المتقدمة (Numbers, Decimal & Strings)",
        subtitle = "الأعداد الصحيحة غير المحدودة، Decimal للماليات، f-strings التنسيقية، التقطيع Slicing وثبات النصوص",
        durationMinutes = 25,
        coreConcept = "تمتاز Python بأعداد صحيحة (int) لا تفيض مهما كبرت، وبسلاسل نصية ثابتة (Immutable) غنية جداً بدوال البحث والتقطيع والتنسيق عبر f-strings، بالإضافة إلى نوع Decimal للحسابات المالية الدقيقة الخالية من أخطاء الفاصلة العائمة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الأعداد الصحيحة int والفاصلة العائمة float والدقة المالية Decimal",
                explanation = "يدعم int أرقاماً ضخمة بلا حد أعلى، ويمكن فصل الخانات بـ _ مثل 1_500_000. لاحظ أن القسمة / تعيد float دائماً بينما // تعيد القسمة الصحيحة (Floor Division) و ** للأس. وبسبب تمثيل IEEE 754 فإن 0.1 + 0.2 يساوي 0.30000000000000004؛ لذا نستخدم decimal.Decimal('0.1') في الأسعار والضرائب.",
                tip = "مرّر دائماً نصاً إلى Decimal مثل Decimal('19.99') وليس رقماً عشرياً float لتجنب نقل خطأ التقريب."
            ),
            DeepDiveSection(
                title = "ثبات السلاسل النصية (Immutability) والفهرسة والتقطيع (Slicing)",
                explanation = "النص في Python غير قابل للتعديل في مكانه؛ كل عملية تنتج نصاً جديداً. يدعم التقطيع الصيغة text[start:stop:step] مع فهارس سالبة من النهاية، مثل text[-4:] لآخر 4 أحرف و text[::-1] لعكس النص في تعبير واحد.",
                tip = "لا تتسبب الفهارس المتجاوزة داخل التقطيع Slicing في IndexError بخلاف الفهرسة المباشرة text[99]."
            ),
            DeepDiveSection(
                title = "تنسيق f-strings الاحترافي (Mini-Language)",
                explanation = "تسمح f-strings بدمج التعبيرات وتنسيق الأرقام بدقة مذهلة: مثل f\"{price:,.2f}\" لإضافة فواصل الآلاف ومنزلتين عشريتين، و f\"{ratio:.1%}\" للنسبة المئوية، و f\"{value=}\" للطباعة التشخيصية السريعة في Python 3.8+.",
                tip = "استخدم f\"{score=}\" أثناء التصحيح لطباعة اسم المتغير وقيمته معاً في لقطة واحدة."
            ),
            DeepDiveSection(
                title = "أهم دوال معالجة النصوص وتنظيفها",
                explanation = "توفّر str ترسانة متكاملة: strip/lstrip/rstrip، lower/casefold (الأدق للمقارنات متعددة اللغات)، split/rsplit، join (الأسرع لدمج قائمة نصوص)، replace، removeprefix/removesuffix (في Python 3.9+)، و startswith/endswith.",
                tip = "لدمج مئات النصوص لا تستخدم += داخل حلقة؛ اجمعها في قائمة ثم استخدم \"\".join(parts) لأداء O(n)."
            ),
            DeepDiveSection(
                title = "النصوص الخام (Raw Strings) والترميز Unicode/UTF-8",
                explanation = "كل نص str في Python 3 هو Unicode أصيل يدعم العربية والرموز بسلاسة. وتُستخدم البادئة r\"...\" (Raw String) للتعابير النمطية ومسارات ويندوز حتى لا تُفسَّر الشرطة المائلة \\ كمحرف هروب.",
                tip = "للتحويل إلى بايتات للشبكة أو التشفير استخدم text.encode(\"utf-8\") وللعكس bytes_val.decode(\"utf-8\")."
            )
        ),
        codeExample = """
from decimal import Decimal

price = Decimal("149.90")
tax_rate = Decimal("0.15")
total = price * (Decimal("1") + tax_rate)

course_code = "PY-2026-AR"
prefix_removed = course_code.removeprefix("PY-")
reversed_code = course_code[::-1]

print(f"السعر النهائي: {total:,.2f} ر.س")
print(f"{prefix_removed=} | {reversed_code=}")
print(" • ".join(["HTML", "CSS", "Bootstrap", "Python"]))
        """.trimIndent(),
        expectedOutput = "السعر النهائي: 172.39 ر.س\nprefix_removed='2026-AR' | reversed_code='RA-6202-YP'\nHTML • CSS • Bootstrap • Python",
        quiz = LessonQuiz(
            question = "لماذا نفضّل Decimal('0.1') + Decimal('0.2') على 0.1 + 0.2 في الأنظمة المالية بـ Python؟",
            options = listOf(
                "لأن Decimal يجري حسابات عشرية دقيقة بدون أخطاء تقريب التمثيل الثنائي للـ float",
                "لأن Python لا تدعم الأعداد العشرية في float",
                "لأن Decimal أسرع 100 مرة في الرسوميات",
                "لأن float لا يقبل عملية الجمع"
            ),
            correctIndex = 0,
            explanationAr = "التمثيل الثنائي في float ينتج أخطاء تقريب صغيرة مثل 0.30000000000000004، بينما Decimal دقيق مالياً."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_b3",
        levelId = LevelId.BEGINNER,
        orderInLevel = 3,
        title = "المنطق الشرطي ومطابقة الأنماط البنيوية (Control Flow & match/case)",
        subtitle = "if/elif/else، المقارنات المتسلسلة، Truthiness، الفرق بين == و is، ومطابقة الأنماط match/case",
        durationMinutes = 25,
        coreConcept = "يمكّنك التحكم بالتدفق في Python من كتابة قرارات منطقية بالغة الوضوح عبر المقارنات المتسلسلة (0 <= score <= 100)، وقواعد القيم الحقيقية (Truthiness)، ومطابقة الأنماط البنيوية الحديثة match/case التي أُضيفت في Python 3.10.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "المقارنات المتسلسلة والعوامل المنطقية (Short-Circuiting)",
                explanation = "تسمح Python بكتابة 80 <= grade <= 100 مباشرة بدلاً من grade >= 80 and grade <= 100. وتعمل العوامل and و or بالتقييم المختصر (Short-Circuiting) وتعيد إحدى قيمتي الطرفين نفسها وليس مجرد True/False.",
                tip = "استخدم عبارة if not items: للتحقق من فراغ قائمة بدلاً من if len(items) == 0: لوضوح أسلوب Python."
            ),
            DeepDiveSection(
                title = "القيم الحقيقية والزائفة (Truthiness & Falsiness)",
                explanation = "تُقيَّم القيم التالية كـ False في السياقات الشرطية: False، None، الأصفار (0, 0.0, Decimal(0))، والحاويات الفارغة (\"\", [], (), {}, set()). وما عداها يُقيَّم كـ True ما لم يعرّف الصنف __bool__ أو __len__.",
                tip = "انتبه! إذا كانت قيمة خصم تساوي 0 (رقم صالح) فلا تفحصها بـ if discount: بل بـ if discount is not None:."
            ),
            DeepDiveSection(
                title = "الفرق الحاسم بين == (تساوي القيمة) و is (تطابق الهوية)",
                explanation = "يقارن المعامل == قيم الكائنين، بينما يفحص المعامل is ما إذا كان الاسمان يشيران إلى نفس الكائن حرفياً في الذاكرة (id). استخدم is و is not دائماً مع None و True و False، واستخدم == مع الأرقام والنصوص والقوائم.",
                tip = "القاعدة الذهبية في PEP 8: اكتب دائماً if user is None: ولا تكتب if user == None:."
            ),
            DeepDiveSection(
                title = "التعبير الشرطي السطري وعامل الفظ := (Walrus Operator)",
                explanation = "يُكتب التعبير الشرطي بصيغة label = \"ناجح\" if score >= 60 else \"راسب\". كما يتيح عامل := (في Python 3.8+) إسناد قيمة وفحصها في التعبير نفسه مثل if (n := len(data)) > 10: لتجنب تكرار الحساب.",
                tip = "لا تتوسع في تداخل التعبيرات الشرطية السطرية؛ عند وجود أكثر من شرطين استخدم if/elif أو match/case."
            ),
            DeepDiveSection(
                title = "مطابقة الأنماط البنيوية match/case (Python 3.10+)",
                explanation = "تتفوق match/case على switch التقليدية بقدرتها على تفكيك القوائم والقواميس والأصناف وإضافة حراس شرطيين (Guards باستخدام if)، مع النمط الافتراضي case _: لالتقاط بقية الحالات.",
                tip = "لاحظ أن match/case لا تحتاج break؛ يتم تنفيذ أول نمط مطابق فقط ثم الخروج تلقائياً."
            )
        ),
        codeExample = """
def classify_event(event: dict[str, object]) -> str:
    match event:
        case {"type": "quiz", "score": int(s)} if 90 <= s <= 100:
            return f"امتياز في الاختبار ({s}%)"
        case {"type": "quiz", "score": int(s)} if s >= 60:
            return f"نجاح في الاختبار ({s}%)"
        case {"type": "project", "status": "approved" | "featured"}:
            return "تم اعتماد المشروع التطبيقي ✓"
        case _:
            return "نشاط قيد المراجعة"

print(classify_event({"type": "quiz", "score": 95}))
print(classify_event({"type": "project", "status": "featured"}))
        """.trimIndent(),
        expectedOutput = "امتياز في الاختبار (95%)\nتم اعتماد المشروع التطبيقي ✓",
        quiz = LessonQuiz(
            question = "ما الطريقة القياسية الصحيحة للتحقق مما إذا كان المتغير result يساوي None في Python؟",
            options = listOf(
                "if result is None:",
                "if result == None:",
                "if result === None:",
                "if not result:"
            ),
            correctIndex = 0,
            explanationAr = "None كائن وحيد (Singleton) في Python، لذا يُفحص دائماً بالهوية عبر is None (وليس not لأن 0 أو [] تعطي True أيضاً)."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_b4",
        levelId = LevelId.BEGINNER,
        orderInLevel = 4,
        title = "الحلقات التكرارية وأدوات التكرار الذكية (Loops, enumerate & zip)",
        subtitle = "حلقات for و while، الدالة الكسولة range، الفهرسة بـ enumerate، الدمج بـ zip(strict=True) و for...else",
        durationMinutes = 25,
        coreConcept = "تُصمَّم الحلقات في Python للتكرار المباشر فوق عناصر المجموعات (For-Each) بدلاً من عدادات الفهارس اليدوية، وتوفر دوال مدمجة عالية الكفاءة مثل range و enumerate و zip و reversed لكتابة كود موجز وخالٍ من أخطاء الفهارس.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "التكرار المباشر مقابل range(len(...))",
                explanation = "بدلاً من كتابة for i in range(len(items)): print(items[i])، كرر مباشرةً عبر for item in items:. وتُنتج range(start, stop, step) الأرقام كسولاً واحداً تلو الآخر باستهلاك ذاكرة ثابت O(1) حتى لو طلبت range(10_000_000).",
                tip = "استخدم _ كاسم متغير عند عدم الحاجة لقيمة العداد، مثل: for _ in range(3): retry()."
            ),
            DeepDiveSection(
                title = "الحصول على الفهرس والقيمة بأناقة عبر enumerate()",
                explanation = "عندما تحتاج ترتيب العنصر مع قيمته معاً، استخدم for idx, lesson in enumerate(lessons, start=1):. المعامل start=1 يبدأ الترقيم من 1 مباشرة للعرض للمستخدم دون الحاجة لكتابة idx + 1.",
                tip = "enumerate() تعمل على أي قابل للتكرار (قائمة، ملف، مولّد) دون تحميله كاملاً في الذاكرة."
            ),
            DeepDiveSection(
                title = "التكرار المتوازي عبر zip(..., strict=True)",
                explanation = "تربط الدالة zip(names, scores) القوائم المتناظرة عنصراً بعنصر. افتراضياً تتوقف zip عند أقصر قائمة بصمت؛ لكن منذ Python 3.10 يمكنك تمرير strict=True لإطلاق ValueError فوراً إذا اختلفت الأطوال ومنع أخطاء البيانات الصامتة.",
                tip = "للمرور على القوائم بترتيب عكسي دون نسخها استخدم reversed(items) بدلاً من items[::-1]."
            ),
            DeepDiveSection(
                title = "حلقات while والشرط الواقي لمنع الحلقات اللانهائية",
                explanation = "تُستخدم while عندما يعتمد التوقف على حالة متغيرة لا عدد خطوات معروف (مثل محاولات الاتصال أو قراءة دفعات). أضف دائماً حداً أقصى للمحاولات max_attempts لحماية برنامجك من التجمّد.",
                tip = "تذكّر أن continue تتخطى الدورة الحالية فقط، بينما break تخرج من الحلقة الداخلية الأقرب."
            ),
            DeepDiveSection(
                title = "الكتلة الفريدة for...else و while...else",
                explanation = "تمتلك حلقات Python كتلة else اختيارية تُنفَّذ فقط إذا اكتملت الحلقة بشكل طبيعي دون تنفيذ break! وهي مثالية لحالات البحث: إذا عثرت على العنصر نفّذ break، وإلا نفّذ الكود البديل داخل else.",
                tip = "فكّر في else التابعة للحلقة بمعنى «إذا لم يحدث break»؛ هكذا تصبح بديهية ومفيدة جداً في البحث."
            )
        ),
        codeExample = """
tracks = ["HTML", "CSS", "Bootstrap", "Python"]
hours = [12, 14, 18, 30]

for rank, (name, hrs) in enumerate(zip(tracks, hours, strict=True), start=1):
    print(f"{rank}. مسار {name} — {hrs} ساعة تدريبية")

target = "Python"
for name in tracks:
    if name == target:
        print(f"تم العثور على {target} ✓")
        break
else:
    print("المسار غير موجود")
        """.trimIndent(),
        expectedOutput = "1. مسار HTML — 12 ساعة تدريبية\n2. مسار CSS — 14 ساعة تدريبية\n3. مسار Bootstrap — 18 ساعة تدريبية\n4. مسار Python — 30 ساعة تدريبية\nتم العثور على Python ✓",
        quiz = LessonQuiz(
            question = "متى تُنفَّذ كتلة else الملحقة بحلقة for في Python؟",
            options = listOf(
                "فقط إذا انتهت الحلقة بالكامل دون الخروج منها عبر عبارة break",
                "دائماً بعد كل دورة في الحلقة",
                "فقط عندما يتم تنفيذ break داخل الحلقة",
                "فقط إذا كانت القائمة فارغة"
            ),
            correctIndex = 0,
            explanationAr = "كتلة else التابعة للحلقة تُنفَّذ حصراً عند اكتمال الحلقة طبيعياً دون مقاطعتها بـ break."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_b5",
        levelId = LevelId.BEGINNER,
        orderInLevel = 5,
        title = "القوائم والصفوف وفك التجميع والفرز (Lists, Tuples & Unpacking)",
        subtitle = "عمليات القوائم، ثبات الصفوف، النسخ السطحي مقابل العميق copy.deepcopy، التفكيك بـ * والفرز بـ key",
        durationMinutes = 25,
        coreConcept = "تمثّل القوائم (list) تسلسلات قابلة للتعديل للبيانات المتجانسة، بينما تمثّل الصفوف (tuple) سجلات ثابتة سريعة وأقل استهلاكاً للذاكرة وتصلح كمفاتيح للقواميس؛ ويجتمع الاثنان مع ميزة فك التجميع (Unpacking) القوية.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "عمليات القائمة list وتعقيدها الزمني",
                explanation = "الإضافة والحذف من نهاية القائمة عبر append() و pop() سريعة جداً O(1)، بينما insert(0, x) و pop(0) بطيئتان O(n) لأنها تزيح كل العناصر. وتضيف extend() عناصر متكرر آخر دفعة واحدة.",
                tip = "إذا احتجت طابوراً سريعاً للحذف من البداية استخدم collections.deque بدلاً من list."
            ),
            DeepDiveSection(
                title = "الصفوف الثابتة (Tuples) ومتى تختارها بدلاً من القائمة",
                explanation = "تُعرّف الصفوف بالأقواس () (مع فاصلة إلزامية للعنصر الواحد مثل (42,)). لأنها ثابتة فهي أسرع إنشاءً وأصغر حجماً في الذاكرة وتمنع التعديل العرضي، كما يمكن وضعها داخل set أو استخدامها كمفتاح في dict (مثل إحداثيات (lat, lng)).",
                tip = "لا تحاول تعديل قائمة أثناء التكرار فوقها مباشرة؛ أنشئ قائمة جديدة أو كرّر فوق نسخة منها."
            ),
            DeepDiveSection(
                title = "فخ المرجع المشترك: النسخ السطحي مقابل copy.deepcopy()",
                explanation = "كتابة b = a لا تنسخ القائمة بل تنشئ اسماً ثانياً لنفس القائمة! وللنسخ السطحي نستخدم a.copy() أو list(a). أما إذا احتوت القائمة على قوائم أو قواميس متداخلة فاستخدم copy.deepcopy(a) لعزل الكائنات الداخلية تماماً.",
                tip = "تجنب تماماً matrix = [[0] * 3] * 3 لأنها تكرر نفس الصف ثلاث مرات؛ استخدم [[0] * 3 for _ in range(3)]."
            ),
            DeepDiveSection(
                title = "فك التجميع الموسّع (Extended Unpacking) بـ *",
                explanation = "تسمح Python بتبديل متغيرين بسطر واحد a, b = b, a، وتفكيك قوائم مجهولة الطول مثل first, *middle, last = scores، مما يجعل استخراج الرأس والذيل والوسط نظيفاً للغاية.",
                tip = "استخدم *_ لتجاهل بقية العناصر غير المطلوبة عند التفكيك: head, *_ = record."
            ),
            DeepDiveSection(
                title = "الفرز المستقر: sorted() مقابل list.sort() والمعامل key",
                explanation = "تُعدّل list.sort() القائمة في مكانها وتعيد None، بينما تعيد sorted(iterable) قائمة جديدة مرتبة دون لمس الأصل. كلاهما يستخدم خوارزمية Timsort المستقرة ويدعم key=lambda x: ... و reverse=True.",
                tip = "يمكن الفرز حسب عدة معايير بإرجاع tuple من key مثل: key=lambda s: (-s[\"score\"], s[\"name\"])."
            )
        ),
        codeExample = """
import copy

students = [
    ("سارة", 96),
    ("خالد", 88),
    ("عمر", 96),
    ("منى", 91),
]

# فرز تنازلي بالدرجة ثم تصاعدي بالاسم
ranked = sorted(students, key=lambda item: (-item[1], item[0]))
top_student, *others, last_student = ranked

nested = [[1, 2], [3, 4]]
safe_clone = copy.deepcopy(nested)
safe_clone[0].append(99)

print("الأول:", top_student, "| البقية:", len(others), "| الأخير:", last_student)
print("الأصل لم يتأثر:", nested, "| النسخة:", safe_clone)
        """.trimIndent(),
        expectedOutput = "الأول: ('سارة', 96) | البقية: 2 | الأخير: ('خالد', 88)\nالأصل لم يتأثر: [[1, 2], [3, 4]] | النسخة: [[1, 2, 99], [3, 4]]",
        quiz = LessonQuiz(
            question = "ما الفرق الجوهري بين list.sort() والدالة المدمجة sorted(items) في Python؟",
            options = listOf(
                "list.sort() ترتب القائمة في مكانها وتعيد None، بينما sorted() تعيد قائمة جديدة مرتبة دون تعديل الأصل",
                "sorted() تعمل فقط على الأرقام بينما sort() للنصوص",
                "list.sort() أبطأ ولا تدعم المعامل key",
                "كلاهما يعدّل القائمة الأصلية ويعيدها"
            ),
            correctIndex = 0,
            explanationAr = "sort() تعديل موضعي (in-place) يعيد None، أما sorted() فتقبل أي iterable وتنتج قائمة جديدة."
        ),
        track = DiplomaTrack.PYTHON
    )
)
