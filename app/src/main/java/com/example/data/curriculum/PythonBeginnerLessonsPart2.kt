package com.example.data.curriculum

internal val pythonBeginnerLessonsPart2: List<DartLesson> = listOf(
    DartLesson(
        id = "py_b6",
        levelId = LevelId.BEGINNER,
        orderInLevel = 6,
        title = "القواميس والمجموعات وخوارزميات التجزئة (Dicts & Sets)",
        subtitle = "الوصول الآمن بـ get/setdefault، دمج القواميس | و |=، عمليات المجموعات الرياضية، وتعقيد البحث O(1)",
        durationMinutes = 25,
        coreConcept = "تُبنى القواميس (dict) والمجموعات (set) في Python على جداول التجزئة (Hash Tables)، مما يمنحك بحثاً وإضافةً وحذفاً بمتوسط تعقيد ثابت O(1) مهما بلغت ملايين العناصر، مع حفظ ترتيب الإدخال في القواميس منذ Python 3.7.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "القراءة الآمنة وتحديث القواميس دون KeyError",
                explanation = "الوصول المباشر data[\"key\"] يطلق KeyError إذا غاب المفتاح؛ لذا نستخدم data.get(\"key\", default) للقراءة الآمنة، و data.setdefault(\"tags\", []).append(\"py\") لتهيئة قيمة افتراضية عند غياب المفتاح، و data.pop(\"key\", None) للحذف الآمن.",
                tip = "استخدم data.items() للتكرار على المفاتيح والقيم معاً بكفاءة: for k, v in data.items():."
            ),
            DeepDiveSection(
                title = "دمج القواميس الحديث بالمعامل | و |= (Python 3.9+)",
                explanation = "يمكن دمج قاموسين في قاموس جديد بنظافة عبر merged = defaults | user_overrides (حيث تغلب قيم القاموس الأيمن عند تكرار المفتاح)، أو التحديث الموضعي عبر defaults |= user_overrides بدلاً من فك التجميع {**a, **b}.",
                tip = "مفاتيح القاموس يجب أن تكون قابلة للتجزئة (Hashable/Immutable) مثل str و int و tuple."
            ),
            DeepDiveSection(
                title = "المجموعات (Set) وإزالة التكرار والعمليات الرياضية",
                explanation = "تُخزّن set عناصر فريدة غير مكررة وتدعم عمليات المجموعات الرياضية مباشرة: الاتحاد a | b، التقاطع a & b، الفرق a - b، والفرق المتماثل a ^ b. ولإنشاء مجموعة فارغة نكتب set() لأن {} تنشئ قاموساً فارغاً!",
                tip = "استخدم frozenset عند الحاجة لمجموعة ثابتة تصلح كمفتاح قاموس أو عنصر داخل مجموعة أخرى."
            ),
            DeepDiveSection(
                title = "لماذا البحث في set أسرع بآلاف المرات من list؟",
                explanation = "فحص item in my_list يمر على العناصر واحداً تلو الآخر بتعقيد O(n)، بينما item in my_set يحسب hash(item) ويصل للنتيجة مباشرة بتعقيد O(1). تحويل قائمة مرجعية إلى set قبل حلقة بحث يختصر وقت التنفيذ من دقائق إلى ملي ثانية!",
                tip = "عند مقارنة قائمتين كبيرتين للبحث عن المشتركين أو المفقودين، حوّل إحداهما إلى set أولاً."
            ),
            DeepDiveSection(
                title = "القواميس المنظمة بـ collections.defaultdict و Counter",
                explanation = "عند تجميع البيانات أو عدّ التكرارات توفر المكتبة القياسية أدوات مبنية فوق dict: مثل Counter(words).most_common(3) للعد الفوري، و defaultdict(list) للتجميع التلقائي دون فحص وجود المفتاح.",
                tip = "تذكّر أن القواميس تحافظ على ترتيب الإدخال، لذا لإزالة التكرار من قائمة مع حفظ ترتيبها استخدم list(dict.fromkeys(items))."
            )
        ),
        codeExample = """
base_config = {"theme": "light", "lang": "ar", "retries": 3}
user_config = {"theme": "dark", "timeout": 15}
final_config = base_config | user_config

completed = {"py_b1", "py_b2", "py_b3", "py_b4"}
required = {"py_b1", "py_b2", "py_b5"}

missing = required - completed
common = required & completed

print("الإعداد النهائي:", final_config.get("theme"), "| المحاولات:", final_config.get("retries"))
print("المكتمل المشترك:", sorted(common), "| المتبقي:", sorted(missing))
        """.trimIndent(),
        expectedOutput = "الإعداد النهائي: dark | المحاولات: 3\nالمكتمل المشترك: ['py_b1', 'py_b2'] | المتبقي: ['py_b5']",
        quiz = LessonQuiz(
            question = "ما الناتج الصحيح لإنشاء {} مقارنة بـ set() في Python؟",
            options = listOf(
                "{} تنشئ قاموساً فارغاً (dict)، بينما set() تنشئ مجموعة فارغة (set)",
                "كلاهما ينشئ مجموعة فارغة",
                "{} تنشئ قائمة فارغة",
                "set() تنشئ قاموساً فارغاً"
            ),
            correctIndex = 0,
            explanationAr = "الأقواس المعقوفة الفارغة {} محجوزة لـ dict في Python، لذا نستخدم set() للمجموعة الفارغة."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_b7",
        levelId = LevelId.BEGINNER,
        orderInLevel = 7,
        title = "الدوال الاحترافية والنطاقات (Functions, *args, **kwargs & LEGB)",
        subtitle = "المعاملات الموضعية والمسماة (/ و *)، فخ القيمة الافتراضية القابلة للتعديل، lambda وقاعدة LEGB",
        durationMinutes = 30,
        coreConcept = "الدوال في Python كائنات من الدرجة الأولى (First-Class Citizens) يمكن تمريرها كمعاملات وإرجاعها من دوال أخرى؛ وإتقان تصميم توقيعاتها (*args, **kwargs, Keyword-Only) وفهم النطاقات (LEGB) يحميك من أشهر أخطاء بايثون.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "فخ المعامل الافتراضي القابل للتعديل (Mutable Default Pitfall)",
                explanation = "تُقيَّم القيم الافتراضية لمعاملات الدالة مرة واحدة فقط وقت تعريف الدالة (def) لا عند كل استدعاء! لذلك كتابة def add_item(x, items=[]): تجعل كل الاستدعاءات تشترك في نفس القائمة. الحل القياسي دائماً: items: list[str] | None = None ثم if items is None: items = [].",
                tip = "لا تستخدم أبداً [] أو {} أو set() كقيمة افتراضية في توقيع دالة؛ استخدم None دائماً."
            ),
            DeepDiveSection(
                title = "المعاملات المتغيرة *args و **kwargs وفكها عند الاستدعاء",
                explanation = "يجمع *args المعاملات الموضعية الإضافية في tuple، ويجمع **kwargs المعاملات المسماة الإضافية في dict. وعند الاستدعاء، يفك *list و **dict عناصرهما كمعاملات منفصلة، وهو أساس بناء المغلّفات والمزخرفات.",
                tip = "استخدم معاملات مسماة إجبارية بعد * مثل def export(data, *, fmt=\"json\", indent=2): لزيادة وضوح الاستدعاء."
            ),
            DeepDiveSection(
                title = "معاملات موضعية فقط (/) ومسماة فقط (*)",
                explanation = "تحدد العلامة / أن كل ما قبلها يُمرَّر موضعياً فقط (Positional-Only)، وتحدد * أن كل ما بعدها يُمرَّر بالاسم فقط (Keyword-Only). هذا يمنع أخطاء تبديل معاملات متشابهة مثل (True, False).",
                tip = "فرض الأسماء على المعاملات المنطقية (bool) عبر * يجعل استدعاء الدالة مقروءاً كجملة طبيعية."
            ),
            DeepDiveSection(
                title = "قاعدة حل النطاقات LEGB مع nonlocal و global",
                explanation = "تبحث Python عن أي متغير بالترتيب: Local (داخل الدالة) ثم Enclosing (الدالة المغلّفة) ثم Global (الوحدة) ثم Built-in (الدوال المدمجة). لتعديل متغير في النطاق المغلّف نستخدم nonlocal، ونتجنب global قدر الإمكان لمنع الترابط الخفي.",
                tip = "تجنب تسمية متغيراتك بأسماء مدمجة مثل list أو dict أو id أو sum حتى لا تُخفي الدوال الأصلية."
            ),
            DeepDiveSection(
                title = "دوال lambda والدوال عالية الرتبة (Higher-Order Functions)",
                explanation = "تُكتب الدوال المجهولة المختصرة بسطر واحد عبر lambda x: x * 2 وتُستخدم مع sorted و min و max. أما للعمليات المعقدة فاستخدم def دائماً لإمكانية التوثيق وإظهار الاسم في تتبع الأخطاء (Traceback).",
                tip = "فصّل الدوال الكبيرة إلى دوال صغيرة نقية (Pure Functions) تعيد قيماً دون آثار جانبية لسهولة اختبارها."
            )
        ),
        codeExample = """
def register_score(
    student: str,
    *scores: int,
    bonus: int = 0,
    history: list[int] | None = None,
) -> dict[str, object]:
    if history is None:
        history = []
    history.extend(scores)
    total = sum(history) + bonus
    return {"student": student, "count": len(history), "total": total}

result = register_score("ليلى", 90, 95, 100, bonus=5)
print(result)
        """.trimIndent(),
        expectedOutput = "{'student': 'ليلى', 'count': 3, 'total': 290}",
        quiz = LessonQuiz(
            question = "لماذا يُعد تعريف def append_log(msg, logs=[]): خطأً شائعاً خطيراً في Python؟",
            options = listOf(
                "لأن القائمة الافتراضية [] تُنشأ مرة واحدة وقت تعريف الدالة وتُشارك بين جميع الاستدعاءات اللاحقة",
                "لأن Python لا تسمح بقوائم كمعاملات للدوال",
                "لأنها تطلق خطأ SyntaxError فوراً",
                "لأنها تحذف جميع العناصر عند كل استدعاء"
            ),
            correctIndex = 0,
            explanationAr = "القيم الافتراضية تُقيَّم مرة واحدة عند def، لذا يجب استخدام None ثم إنشاء قائمة جديدة داخل الدالة."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_b8",
        levelId = LevelId.BEGINNER,
        orderInLevel = 8,
        title = "التعبيرات المختصرة والمولّدات السطرية (Comprehensions & Generators)",
        subtitle = "List/Dict/Set Comprehensions، التصفية والتحويل، Generator Expressions، والدوال any()/all()",
        durationMinutes = 25,
        coreConcept = "تُعد التعبيرات المختصرة (Comprehensions) من أجمل ميزات Python؛ فهي تختصر حلقات التحويل والتصفية في سطر معبّر وسريع، بينما توفر Generator Expressions المعالجة الكسولة لملايين العناصر دون استهلاك الذاكرة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "List Comprehension للتحويل والتصفية بوضوح وسرعة",
                explanation = "تُكتب بصيغة [transform(x) for x in items if condition(x)]. وهي أسرع من حلقة for التقليدية مع append() لأنها تُنفّذ بتعليمة بايت كود محسّنة داخل CPython وتقرأ بشكل طبيعي ومباشر.",
                tip = "إذا تجاوز التعبير سطرين أو احتوى أكثر من حلقتين متداخلتين، ارجع لحلقة for عادية حفاظاً على قابلية القراءة."
            ),
            DeepDiveSection(
                title = "بناء القواميس والمجموعات عبر Dict و Set Comprehension",
                explanation = "تُنشئ {k: v for k, v in pairs} قاموساً فورياً (مثلاً عكس القاموس أو فهرسة الطلاب بمعرّفهم)، وتُنشئ {word.lower() for word in words} مجموعة فريدة منظّفة في خطوة واحدة.",
                tip = "استخدم Dict Comprehension لبناء جداول بحث سريعة مثل by_id = {u[\"id\"]: u for u in users}."
            ),
            DeepDiveSection(
                title = "التفريق بين شرط التصفية (if في النهاية) والشرط التحويلي (if/else في البداية)",
                explanation = "وضع if بعد for يقوم بالتصفية (استبعاد العناصر غير المطابقة): [x for x in nums if x > 0]. أما وضع if...else قبل for فيقوم بتحويل كل عنصر إلى إحدى قيمتين: [\"ناجح\" if x >= 60 else \"راسب\" for x in nums].",
                tip = "تذكّر القاعدة: التصفية في الذيل، والتحويل الشرطي في الصدر."
            ),
            DeepDiveSection(
                title = "تعبيرات المولّدات (Generator Expressions) وكفاءة الذاكرة O(1)",
                explanation = "باستبدال الأقواس المربعة [] بالأقواس الدائرية () مثل total = sum(x * x for x in range(1_000_000)) لا تُنشأ قائمة بمليون عنصر في الذاكرة أبداً؛ بل يُحسَب كل عنصر عند الطلب ثم يُجمع ويُحرَّر فوراً.",
                tip = "مرّر Generator Expression مباشرةً لدوال sum() و max() و min() و any() و all() دون أقواس مزدوجة."
            ),
            DeepDiveSection(
                title = "القرار السريع بـ any() و all() مع التقييم المختصر",
                explanation = "تعيد any(cond(x) for x in items) القيمة True فور مصادفة أول عنصر مطابق وتتوقف عن فحص البقية، وتعيد all(...) القيمة False فور أول عنصر مخالف. هذا يمنحك أداءً ممتازاً وشفرة تقرأ كاللغة البشرية.",
                tip = "تنبيه: all([]) تعيد True (الحقيقة الخالية)، بينما any([]) تعيد False."
            )
        ),
        codeExample = """
scores = [95, 72, 58, 88, 95, 100]

passed = [s for s in scores if s >= 60]
unique_high = {s for s in scores if s >= 90}
labels = {f"s{i}": ("ممتاز" if s >= 90 else "جيد") for i, s in enumerate(passed, start=1)}

# تعبير مولّد بدون إنشاء قائمة وسيطة في الذاكرة
sum_of_squares = sum(x * x for x in range(1, 101))
has_perfect = any(s == 100 for s in scores)
all_positive = all(s > 0 for s in scores)

print(f"الناجحون: {passed} | المتميزون الفريدون: {sorted(unique_high)}")
print(f"مجموع المربعات={sum_of_squares} | علامة كاملة={has_perfect} | الكل موجب={all_positive}")
print("التصنيفات:", labels)
        """.trimIndent(),
        expectedOutput = "الناجحون: [95, 72, 88, 95, 100] | المتميزون الفريدون: [95, 100]\nمجموع المربعات=338350 | علامة كاملة=True | الكل موجب=True\nالتصنيفات: {'s1': 'ممتاز', 's2': 'جيد', 's3': 'جيد', 's4': 'ممتاز', 's5': 'ممتاز'}",
        quiz = LessonQuiz(
            question = "ما الميزة الرئيسية لاستخدام sum(x * x for x in range(10_000_000)) بدلاً من sum([x * x for x in range(10_000_000)])؟",
            options = listOf(
                "تعبير المولّد يعالج الأرقام واحداً تلو الآخر بذاكرة ثابتة O(1) دون بناء قائمة ضخمة في الذاكرة",
                "تعبير المولّد يعيد قائمة مرتبة تلقائياً",
                "الأقواس المربعة لا تعمل مع الدالة sum()",
                "لا يوجد أي فرق في استهلاك الذاكرة"
            ),
            correctIndex = 0,
            explanationAr = "Generator Expression ينتج العناصر كسولاً دون تخزينها في الذاكرة، بخلاف List Comprehension الذي يبني القائمة كاملة أولاً."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_b9",
        levelId = LevelId.BEGINNER,
        orderInLevel = 9,
        title = "التعامل الآمن مع الملفات والمسارات و JSON/CSV (pathlib & Files)",
        subtitle = "مكتبة pathlib.Path، مدير السياق with open()، ترميز UTF-8 للعربية، وقراءة/كتابة JSON و CSV",
        durationMinutes = 25,
        coreConcept = "توفّر Python الحديثة مكتبة pathlib الكائنية لإدارة المسارات عبر كل أنظمة التشغيل، وتلزم بفتح الملفات عبر مدير السياق with لضمان الإغلاق التلقائي حتى عند حدوث خطأ، مع وحدات مدمجة متينة لمعالجة JSON و CSV.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "مسارات نظيفة عابرة للأنظمة عبر pathlib.Path",
                explanation = "تخلَّ عن لصق المسارات بالنصوص مثل \"data/\" + name؛ استخدم Path(\"data\") / \"students.json\" فتتولى Python الفواصل المناسبة لـ Linux و macOS و Windows، مع دوال غنية مثل exists() و mkdir(parents=True, exist_ok=True) و glob(\"*.py\").",
                tip = "توفّر Path طرقاً مختصرة ممتازة للملفات الصغيرة مثل path.read_text(encoding=\"utf-8\") و path.write_text(...)."
            ),
            DeepDiveSection(
                title = "مدير السياق with open() وتحديد ترميز UTF-8 دائماً",
                explanation = "فتح الملف عبر with open(path, \"r\", encoding=\"utf-8\") as f: يضمن إغلاق الملف وتحرير المورد تلقائياً بمجرد مغادرة الكتلة حتى لو وقع استثناء. وتحديد encoding=\"utf-8\" ضروري للنصوص العربية حتى لا تتلف الأحرف على أنظمة ويندوز.",
                tip = "لقراءة ملف ضخم بحجم جيجابايت لا تستخدم f.read()؛ كرّر سطراً بسطر عبر for line in f: باستهلاك ذاكرة ضئيل."
            ),
            DeepDiveSection(
                title = "التسلسل النصي بـ json مع الحفاظ على الحروف العربية",
                explanation = "تحوّل json.dumps/loads بين كائنات Python ونص JSON، بينما تقرأ وتكتب json.dump/load مباشرة مع الملفات. مرّر ensure_ascii=False و indent=2 عند حفظ بيانات عربية لتظهر الأحرف العربية مقروءة بدلاً من رموز \\u0623.",
                tip = "لا تستخدم pickle لتحميل ملفات خارجية غير موثوقة لأنها قد تنفذ كوداً خبيثاً؛ اعتمد JSON للبيانات المتبادلة."
            ),
            DeepDiveSection(
                title = "معالجة جداول البيانات بـ csv.DictReader و DictWriter",
                explanation = "بدلاً من تقطيع أسطر CSV يدوياً بـ split(\",\") (الذي يفشل مع الفواصل داخل علامات الاقتباس)، استخدم وحدة csv المدمجة مع newline=\"\" عند فتح الملف و DictReader للوصول لكل عمود باسمه مباشرة.",
                tip = "استخدم encoding=\"utf-8-sig\" عند تصدير ملف CSV عربي سيُفتح في برنامج Excel ليظهر النص العربي بلا رموز مشوّهة."
            ),
            DeepDiveSection(
                title = "الكتابة الذرية الآمنة ومنع تلف الملفات",
                explanation = "عند تحديث ملف إعدادات مهم، اكتب البيانات أولاً في ملف مؤقت مجاور ثم استبدله ذرياً عبر tmp_path.replace(target_path) حتى لا يتلف الملف الأصلي إذا انقطع التشغيل أثناء الكتابة.",
                tip = "تحقق من أذونات وصلاحية أسماء الملفات القادمة من المستخدم لمنع هجمات Path Traversal (مثل ../../)."
            )
        ),
        codeExample = """
import json
from pathlib import Path

student_record = {
    "id": "RW-2026-101",
    "name": "نورة السالم",
    "track": "Python",
    "completed_lessons": 12,
}

# تحويل إلى JSON عربي مقروء ومنسّق ثم إعادة تحليله
serialized = json.dumps(student_record, ensure_ascii=False, indent=2)
restored = json.loads(serialized)

sample_path = Path("exports") / "students" / "record.json"
print("المسار القياسي:", sample_path.as_posix())
print("البيانات المستعادة:", restored["name"], "—", restored["track"])
        """.trimIndent(),
        expectedOutput = "المسار القياسي: exports/students/record.json\nالبيانات المستعادة: نورة السالم — Python",
        quiz = LessonQuiz(
            question = "ما فائدة تمرير المعامل ensure_ascii=False إلى الدالة json.dumps() عند تصدير بيانات عربية؟",
            options = listOf(
                "يحفظ الحروف العربية بشكلها الطبيعي المقروء بدلاً من تحويلها إلى تسلسلات هروب مثل \\u0627",
                "يزيل جميع الحروف العربية من الملف",
                "يضغط ملف JSON إلى صيغة ثنائية",
                "يمنع قراءة الملف في JavaScript"
            ),
            correctIndex = 0,
            explanationAr = "ensure_ascii=False يبقي نصوص UTF-8 العربية مقروءة بوضوح داخل JSON."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_b10",
        levelId = LevelId.BEGINNER,
        orderInLevel = 10,
        title = "إدارة الأخطاء والاستثناءات والتصحيح (Exceptions & Debugging)",
        subtitle = "هرمية الاستثناءات، try/except/else/finally، الاستثناءات المخصصة، raise from، وفلسفة EAFP",
        durationMinutes = 25,
        coreConcept = "تعتمد Python فلسفة EAFP (طلب المغفرة أسهل من طلب الإذن)؛ وتمنحك معالجة الاستثناءات بنية دقيقة لالتقاط الأخطاء المتوقعة بأمان، وتنظيف الموارد، وإطلاق استثناءات نطاق واضحة دون إخفاء العلل الحقيقية.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تشريح try / except / else / finally الكامل",
                explanation = "يُوضع الكود المعرّض للخطأ داخل try، وتلتقط except أنواع الأخطاء المحددة مثل (ValueError, KeyError)، وتُنفَّذ else فقط عند عدم وقوع أي خطأ (لإبقاء كتلة try ضيقة ومركّزة)، بينما تُنفَّذ finally دائماً سواء نجحت العملية أم فشلت.",
                tip = "اجعل كتلة try أصغر ما يمكن (السطر الذي قد يفشل فقط) حتى لا تلتقط أخطاءً غير مقصودة من أسطر أخرى."
            ),
            DeepDiveSection(
                title = "لماذا يُعد except: العاري أسوأ عادة برمجية في Python؟",
                explanation = "كتابة except: بدون نوع تلتقط حتى KeyboardInterrupt (Ctrl+C) و SystemExit و MemoryError وتبتلع أخطاءك بصمت! التقط دائماً استثناءً محدداً مثل except ValueError as exc: أو على الأقل Exception مع تسجيل الخطأ.",
                tip = "لا تكتب أبداً except Exception: pass دون سبب صريح وموثّق؛ الأخطاء الصامتة أصعب ما يُصحَّح."
            ),
            DeepDiveSection(
                title = "بناء استثناءات النطاق المخصصة وسلسلة الأسباب (raise ... from)",
                explanation = "توريث صنف خطأ خاص بك من Exception مثل class InvalidScoreError(ValueError): يجعل كود المستدعي قادراً على التعامل معه بدقة. وعند ترجمة خطأ تقني إلى خطأ نطاق استخدم raise DomainError(...) from exc للحفاظ على تتبع السبب الأصلي.",
                tip = "ادمج رسالة الخطأ بقيمة المدخل المسبب للمشكلة لتسهيل التشخيص الفوري في السجلات."
            ),
            DeepDiveSection(
                title = "مجموعات الاستثناءات (ExceptionGroup & except*) في Python 3.11+",
                explanation = "عند تشغيل عدة مهام متزامنة قد تفشل أكثر من مهمة في آن واحد؛ قدّمت Python 3.11 الصنف ExceptionGroup والصيغة except* ValueError as eg: لمعالجة عدة استثناءات متجمعة بطريقة منظمة خصوصاً مع asyncio.TaskGroup.",
                tip = "أضف ملاحظات تشخيصية للاستثناء أثناء مروره بالطبقات عبر exc.add_note(\"...\") في Python 3.11+."
            ),
            DeepDiveSection(
                title = "منهجية LBYL مقابل EAFP واستخدام breakpoint()",
                explanation = "في LBYL تفحص كل شرط قبل التنفيذ (قد يسبب Race Condition مع الملفات)، أما في EAFP فتنفّذ داخل try وتتعامل مع FileNotFoundError مباشرة. وللتصحيح التفاعلي السريع ضع breakpoint() لتشغيل مصحح pdb المدمج.",
                tip = "تذكّر أن assert مخصصة للتحققات الداخلية أثناء التطوير فقط وقد تُعطَّل بالعلم -O؛ لا تستخدمها للتحقق من مدخلات المستخدم."
            )
        ),
        codeExample = """
class InvalidScoreError(ValueError):
    \"\"\"يُطلق عندما تكون درجة الطالب خارج النطاق 0..100.\"\"\"

def parse_score(raw: str) -> int:
    try:
        value = int(raw.strip())
    except ValueError as exc:
        raise InvalidScoreError(f"قيمة غير رقمية: {raw!r}") from exc
    else:
        if not 0 <= value <= 100:
            raise InvalidScoreError(f"الدرجة {value} خارج النطاق المسموح (0-100)")
        return value

for sample in ("92", "120", "abc"):
    try:
        print("درجة مقبولة:", parse_score(sample))
    except InvalidScoreError as err:
        print("تنبيه:", err)
        """.trimIndent(),
        expectedOutput = "درجة مقبولة: 92\nتنبيه: الدرجة 120 خارج النطاق المسموح (0-100)\nتنبيه: قيمة غير رقمية: 'abc'",
        quiz = LessonQuiz(
            question = "ما فائدة استخدام العبارة raise CustomError(\"...\") from exc داخل كتلة except؟",
            options = listOf(
                "تربط الاستثناء الجديد بالاستثناء الأصلي (Exception Chaining) للحفاظ على كامل سياق وتتبّع السبب",
                "تتجاهل الخطأ وتكمل تنفيذ البرنامج",
                "تعيد تشغيل الدالة تلقائياً",
                "تحذف Traceback من السجلات"
            ),
            correctIndex = 0,
            explanationAr = "raise ... from exc تحفظ السبب الجذري في __cause__ وتظهر سلسلة الأخطاء واضحة أثناء التصحيح."
        ),
        track = DiplomaTrack.PYTHON
    )
)
