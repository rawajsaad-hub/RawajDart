package com.example.data.curriculum

internal object ProgrammingSymbolsCatalogPart1 {

    val dartSymbols: List<ProgrammingSymbolEntry> = listOf(
        ProgrammingSymbolEntry(
            id = "sym_dart_1",
            track = DiplomaTrack.DART,
            symbol = "?",
            nameAr = "علامة النوع القابل للفراغ (Nullable)",
            categoryAr = "أمان القيم الفارغة",
            functionAr = "تسمح للمتغير بقبول القيمة null بشكل صريح وآمن ضمن نظام Null Safety في Dart.",
            usageExample = "String? studentNote = null;"
        ),
        ProgrammingSymbolEntry(
            id = "sym_dart_2",
            track = DiplomaTrack.DART,
            symbol = "?.",
            nameAr = "الوصول الآمن للخصائص (Null-Aware Access)",
            categoryAr = "أمان القيم الفارغة",
            functionAr = "تستدعي خاصية أو دالة فقط إذا لم يكن الكائن null، وإلا تُعيد null دون حدوث خطأ.",
            usageExample = "final len = username?.length;"
        ),
        ProgrammingSymbolEntry(
            id = "sym_dart_3",
            track = DiplomaTrack.DART,
            symbol = "??",
            nameAr = "القيمة الافتراضية البديلة (If-Null)",
            categoryAr = "أمان القيم الفارغة",
            functionAr = "تُعيد القيمة اليسرى إن لم تكن null، وإلا تستخدم القيمة البديلة الموجودة على اليمين.",
            usageExample = "final title = inputTitle ?? 'بدون عنوان';"
        ),
        ProgrammingSymbolEntry(
            id = "sym_dart_4",
            track = DiplomaTrack.DART,
            symbol = "??=",
            nameAr = "الإسناد الشرطي عند الفراغ",
            categoryAr = "أمان القيم الفارغة",
            functionAr = "تسند قيمة جديدة للمتغير فقط إذا كانت قيمته الحالية null، وتتركه كما هو إن كان ممتلئاً.",
            usageExample = "cachedName ??= 'طالب جديد';"
        ),
        ProgrammingSymbolEntry(
            id = "sym_dart_5",
            track = DiplomaTrack.DART,
            symbol = "!",
            nameAr = "تأكيد عدم الفراغ / النفي المنطقي",
            categoryAr = "أمان القيم الفارغة",
            functionAr = "بعد المتغير (x!) تؤكد للمترجم أن القيمة ليست null، وقبل الشرط (!isDone) تعكس القيمة المنطقية.",
            usageExample = "final text = nullableText!; // أو if (!isReady)"
        ),
        ProgrammingSymbolEntry(
            id = "sym_dart_6",
            track = DiplomaTrack.DART,
            symbol = "=>",
            nameAr = "دالة السهم المختصرة (Arrow Function)",
            categoryAr = "الدوال",
            functionAr = "تختصر الدوال ذات التعبير الواحد وتُعيد نتيجته مباشرة دون الحاجة لكتابة return وأقواس {}.",
            usageExample = "int square(int n) => n * n;"
        ),
        ProgrammingSymbolEntry(
            id = "sym_dart_7",
            track = DiplomaTrack.DART,
            symbol = "..",
            nameAr = "معامل التتابع (Cascade Operator)",
            categoryAr = "الكائنات",
            functionAr = "يتيح تنفيذ عدة عمليات أو تعديل خصائص متتالية على نفس الكائن دون تكرار اسمه.",
            usageExample = "final list = <int>[]..add(1)..add(2)..sort();"
        ),
        ProgrammingSymbolEntry(
            id = "sym_dart_8",
            track = DiplomaTrack.DART,
            symbol = "...",
            nameAr = "معامل النشر (Spread Operator)",
            categoryAr = "المجموعات",
            functionAr = "يفرد عناصر قائمة أو مجموعة داخل قائمة جديدة؛ ومعه (...?) للنشر الآمن إن كانت null.",
            usageExample = "final all = [0, ...baseItems, ...?extraItems];"
        ),
        ProgrammingSymbolEntry(
            id = "sym_dart_9",
            track = DiplomaTrack.DART,
            symbol = "\${ }",
            nameAr = "تضمين التعبيرات في النصوص",
            categoryAr = "النصوص",
            functionAr = "يدمج قيمة متغير أو تعبير برمجي مباشرة داخل سلسلة نصية دون استخدام الجمع (+).",
            usageExample = "print('الدرجة: \${score + 5}');"
        ),
        ProgrammingSymbolEntry(
            id = "sym_dart_10",
            track = DiplomaTrack.DART,
            symbol = "~/",
            nameAr = "القسمة الصحيحة (Integer Division)",
            categoryAr = "العمليات الحسابية",
            functionAr = "تقسم رقمين وتُعيد الناتج كعدد صحيح int بعد حذف الجزء العشري مباشرة.",
            usageExample = "final pages = 17 ~/ 5; // الناتج 3"
        ),
        ProgrammingSymbolEntry(
            id = "sym_dart_11",
            track = DiplomaTrack.DART,
            symbol = "<T>",
            nameAr = "أقواس الأنواع العامة (Generics)",
            categoryAr = "الأنواع",
            functionAr = "تحدد نوع البيانات المخزّنة في القوائم والخرائط والدوال لضمان أمان الأنواع وقت الترجمة.",
            usageExample = "final Map<String, int> grades = {'Dart': 98};"
        ),
        ProgrammingSymbolEntry(
            id = "sym_dart_12",
            track = DiplomaTrack.DART,
            symbol = "_",
            nameAr = "الشرطة السفلية للخصوصية (Library Private)",
            categoryAr = "التغليف",
            functionAr = "عند وضعها بداية اسم متغير أو دالة أو كلاس تجعله خاصاً داخل الملف/المكتبة فقط.",
            usageExample = "class Account { double _balance = 0; }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_dart_13",
            track = DiplomaTrack.DART,
            symbol = "? :",
            nameAr = "المعامل الشرطي الثلاثي (Ternary)",
            categoryAr = "التحكم بالتدفق",
            functionAr = "يختصر جملة if/else في سطر واحد لإرجاع إحدى قيمتين بناءً على تحقق الشرط.",
            usageExample = "final status = score >= 60 ? 'ناجح' : 'راسب';"
        ),
        ProgrammingSymbolEntry(
            id = "sym_dart_14",
            track = DiplomaTrack.DART,
            symbol = "@",
            nameAr = "رمز التعليق التوضيحي (Annotation)",
            categoryAr = "البيانات الوصفية",
            functionAr = "يضيف بيانات وصفية للكود مثل @override لإعادة تعريف دالة موروثة أو @deprecated.",
            usageExample = "@override\nString toString() => 'Student';"
        ),
        ProgrammingSymbolEntry(
            id = "sym_dart_15",
            track = DiplomaTrack.DART,
            symbol = "{ }",
            nameAr = "أقواس الكتلة / المعاملات المسماة / Map & Set",
            categoryAr = "البنية",
            functionAr = "تُحدد نطاق الدوال والشروط، كما تُستخدم لتعريف المعاملات المسماة (Named Parameters) والخرائط.",
            usageExample = "void greet({required String name}) { print(name); }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_dart_16",
            track = DiplomaTrack.DART,
            symbol = ";",
            nameAr = "الفاصلة المنقوطة (Statement Terminator)",
            categoryAr = "البنية",
            functionAr = "تُنهي كل جملة برمجية تنفيذية في Dart ليعرف المترجم نهاية الأمر البرمجي.",
            usageExample = "final academy = 'رواج';"
        )
    )

    val flutterSymbols: List<ProgrammingSymbolEntry> = listOf(
        ProgrammingSymbolEntry(
            id = "sym_fl_1",
            track = DiplomaTrack.FLUTTER,
            symbol = "const",
            nameAr = "ثابت وقت الترجمة للـ Widgets",
            categoryAr = "الأداء",
            functionAr = "يُخبر Flutter بإعادة استخدام نسخة الـ Widget نفسها دون إعادة بنائها في كل refresh لتحسين الأداء.",
            usageExample = "const SizedBox(height: 16),"
        ),
        ProgrammingSymbolEntry(
            id = "sym_fl_2",
            track = DiplomaTrack.FLUTTER,
            symbol = "children: [ ]",
            nameAr = "أقواس قائمة العناصر الفرعية",
            categoryAr = "التخطيط",
            functionAr = "تضم قائمة من الـ Widgets المرتّبة داخل عناصر التخطيط مثل Column و Row و Stack.",
            usageExample = "Column(children: [Text('أهلاً'), Icon(Icons.star)])"
        ),
        ProgrammingSymbolEntry(
            id = "sym_fl_3",
            track = DiplomaTrack.FLUTTER,
            symbol = "() { }",
            nameAr = "دالة الاستجابة للأحداث (Callback)",
            categoryAr = "التفاعل",
            functionAr = "تُمرَّر لخصائص مثل onPressed و onTap لتحديد الإجراء الذي يُنفَّذ عند نقر المستخدم.",
            usageExample = "ElevatedButton(onPressed: () { save(); }, child: Text('حفظ'))"
        ),
        ProgrammingSymbolEntry(
            id = "sym_fl_4",
            track = DiplomaTrack.FLUTTER,
            symbol = "=>",
            nameAr = "اختصار بناء الواجهة أو الحدث",
            categoryAr = "التفاعل",
            functionAr = "يختصر دوال البناء البسيطة أو أحداث النقر في سطر واحد أنيق ومقروء.",
            usageExample = "onPressed: () => Navigator.pop(context),"
        ),
        ProgrammingSymbolEntry(
            id = "sym_fl_5",
            track = DiplomaTrack.FLUTTER,
            symbol = "if (cond)",
            nameAr = "الـ Collection-If داخل الشجرة",
            categoryAr = "العرض الشرطي",
            functionAr = "يُدرج Widget داخل قائمة children فقط عند تحقق شرط معيّن دون الحاجة لكتابة كود منفصل.",
            usageExample = "Column(children: [if (isLoading) CircularProgressIndicator()])"
        ),
        ProgrammingSymbolEntry(
            id = "sym_fl_6",
            track = DiplomaTrack.FLUTTER,
            symbol = "...",
            nameAr = "نشر قوائم Widgets داخل الشجرة",
            categoryAr = "التخطيط",
            functionAr = "يدمج قائمة من الـ Widgets المُولّدة ديناميكياً مباشرة داخل children في Column أو ListView.",
            usageExample = "Column(children: [...items.map((e) => Text(e))])"
        ),
        ProgrammingSymbolEntry(
            id = "sym_fl_7",
            track = DiplomaTrack.FLUTTER,
            symbol = "@override",
            nameAr = "إعادة تعريف دوال دورة الحياة",
            categoryAr = "دورة الحياة",
            functionAr = "تُستخدم فوق build و initState و dispose لتأكيد تجاوز الدوال الأساسية في Widget و State.",
            usageExample = "@override\nWidget build(BuildContext context) => Scaffold();"
        ),
        ProgrammingSymbolEntry(
            id = "sym_fl_8",
            track = DiplomaTrack.FLUTTER,
            symbol = "{super.key}",
            nameAr = "تمرير المفتاح للـ Widget الأب",
            categoryAr = "هوية العناصر",
            functionAr = "يمرر المفتاح Key لـ Flutter ليتتبع حالة العناصر بكفاءة عند إعادة ترتيب القوائم.",
            usageExample = "const CourseCard({super.key, required this.title});"
        ),
        ProgrammingSymbolEntry(
            id = "sym_fl_9",
            track = DiplomaTrack.FLUTTER,
            symbol = "<T>",
            nameAr = "تحديد نوع الحالة في البُناة (Builders)",
            categoryAr = "إدارة الحالة",
            functionAr = "يحدد نوع البيانات في FutureBuilder<T> و StreamBuilder<T> و BlocBuilder لضمان سلامة النوع.",
            usageExample = "FutureBuilder<List<Course>>(future: load(), builder: ...)"
        ),
        ProgrammingSymbolEntry(
            id = "sym_fl_10",
            track = DiplomaTrack.FLUTTER,
            symbol = "_NameState",
            nameAr = "الشرطة السفلية لحالة StatefulWidget",
            categoryAr = "إدارة الحالة",
            functionAr = "تجعل كلاس الحالة State خاصاً بالملف حتى لا يتم التلاعب بالحالة الداخلية من الخارج.",
            usageExample = "class _CounterPageState extends State<CounterPage> { }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_fl_11",
            track = DiplomaTrack.FLUTTER,
            symbol = ",",
            nameAr = "الفاصلة الختامية (Trailing Comma)",
            categoryAr = "التنسيق",
            functionAr = "تُجبر منسّق Dart Format على ترتيب شجرة الـ Widgets عمودياً بشكل هرمي واضح وسهل القراءة.",
            usageExample = "Padding(padding: EdgeInsets.all(16), child: Text('رواج'),)"
        ),
        ProgrammingSymbolEntry(
            id = "sym_fl_12",
            track = DiplomaTrack.FLUTTER,
            symbol = "?. / ??",
            nameAr = "حماية خصائص الثيم والبيانات",
            categoryAr = "أمان الواجهة",
            functionAr = "تمنع انهيار الواجهة عند قراءة نص اختياري أو سمة قد تكون null وتوفر قيمة احتياطية فورية.",
            usageExample = "Text(user?.name ?? 'زائر')"
        ),
        ProgrammingSymbolEntry(
            id = "sym_fl_13",
            track = DiplomaTrack.FLUTTER,
            symbol = "0xFF",
            nameAr = "بادئة الألوان السداسية في Color",
            categoryAr = "التصميم",
            functionAr = "تمثّل درجة الشفافية (FF = 100% معتم) متبوعة بقيم RGB لتعريف الألوان في Flutter.",
            usageExample = "const Color(0xFF551465)"
        ),
        ProgrammingSymbolEntry(
            id = "sym_fl_14",
            track = DiplomaTrack.FLUTTER,
            symbol = "///",
            nameAr = "تعليق توثيق المكوّنات (Dartdoc)",
            categoryAr = "التوثيق",
            functionAr = "يوثّق الـ Widgets والخصائص بحيث يظهر الشرح تلقائياً عند التمرير داخل بيئة التطوير.",
            usageExample = "/// بطاقة عرض تقدم الطالب في الدبلوم."
        )
    )

    val kotlinSymbols: List<ProgrammingSymbolEntry> = listOf(
        ProgrammingSymbolEntry(
            id = "sym_kt_1",
            track = DiplomaTrack.KOTLIN,
            symbol = "?",
            nameAr = "إعلان النوع القابل للـ null",
            categoryAr = "أمان القيم الفارغة",
            functionAr = "يسمح للمتغير بحمل قيمة null صراحةً، لأن الأنواع في Kotlin غير قابلة للفراغ افتراضياً.",
            usageExample = "var nickname: String? = null"
        ),
        ProgrammingSymbolEntry(
            id = "sym_kt_2",
            track = DiplomaTrack.KOTLIN,
            symbol = "?.",
            nameAr = "الاستدعاء الآمن (Safe Call)",
            categoryAr = "أمان القيم الفارغة",
            functionAr = "ينفذ الاستدعاء فقط إذا كان الكائن غير فارغ، وإلا يُعيد null دون رمي NullPointerException.",
            usageExample = "val length = student?.name?.length"
        ),
        ProgrammingSymbolEntry(
            id = "sym_kt_3",
            track = DiplomaTrack.KOTLIN,
            symbol = "?:",
            nameAr = "معامل إلفيس (Elvis Operator)",
            categoryAr = "أمان القيم الفارغة",
            functionAr = "يعيد القيمة على اليسار إن لم تكن null، وإلا يعيد القيمة البديلة أو ينفذ return/throw على اليمين.",
            usageExample = "val display = nickname ?: \"متعلم رواج\""
        ),
        ProgrammingSymbolEntry(
            id = "sym_kt_4",
            track = DiplomaTrack.KOTLIN,
            symbol = "!!",
            nameAr = "تأكيد عدم الفراغ القسري (Not-Null Assertion)",
            categoryAr = "أمان القيم الفارغة",
            functionAr = "يحول النوع القابل للفراغ إلى غير فارغ بالقوة، ويرمي استثناءً فوراً إذا كانت القيمة null.",
            usageExample = "val id = guaranteedId!!"
        ),
        ProgrammingSymbolEntry(
            id = "sym_kt_5",
            track = DiplomaTrack.KOTLIN,
            symbol = "->",
            nameAr = "سهم اللامبدا وتفرعات when",
            categoryAr = "الدوال والتحكم",
            functionAr = "يفصل معاملات الدالة المجهولة (Lambda) عن جسمها، ويفصل الشرط عن النتيجة داخل تعبير when.",
            usageExample = "when (grade) { in 90..100 -> \"ممتاز\"; else -> \"جيد\" }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_kt_6",
            track = DiplomaTrack.KOTLIN,
            symbol = "::",
            nameAr = "مرجع الدالة أو الكلاس (Callable Reference)",
            categoryAr = "البرمجة الدالية",
            functionAr = "يمرر دالة جاهزة أو خاصية أو مرجع كلاس (KClass) كمعامل دون الحاجة لكتابة لامبدا.",
            usageExample = "val lengths = names.map(String::length)"
        ),
        ProgrammingSymbolEntry(
            id = "sym_kt_7",
            track = DiplomaTrack.KOTLIN,
            symbol = ".. / ..<",
            nameAr = "معاملات النطاقات (Ranges)",
            categoryAr = "الحلقات والنطاقات",
            functionAr = "النطاق (1..5) يشمل النهاية 5، بينما (1..<5) مفتوح النهاية ويتوقف عند 4 بأمان مع الفهارس.",
            usageExample = "for (i in 0..<items.size) println(items[i])"
        ),
        ProgrammingSymbolEntry(
            id = "sym_kt_8",
            track = DiplomaTrack.KOTLIN,
            symbol = "\$ / \${}",
            nameAr = "قوالب النصوص (String Templates)",
            categoryAr = "النصوص",
            functionAr = "تدمج المتغيرات (\$name) أو التعبيرات (\${items.size}) مباشرة داخل النصوص بسلاسة.",
            usageExample = "println(\"عدد الدروس: \${lessons.size}\")"
        ),
        ProgrammingSymbolEntry(
            id = "sym_kt_9",
            track = DiplomaTrack.KOTLIN,
            symbol = "=== / !==",
            nameAr = "المساواة المرجعية (Referential Equality)",
            categoryAr = "المقارنة",
            functionAr = "تفحص هل المتغيران يشيران إلى نفس الكائن في الذاكرة تماماً، بخلاف == التي تفحص تساوي المحتوى.",
            usageExample = "val sameRef = objA === objB"
        ),
        ProgrammingSymbolEntry(
            id = "sym_kt_10",
            track = DiplomaTrack.KOTLIN,
            symbol = "as?",
            nameAr = "التحويل الآمن للنوع (Safe Cast)",
            categoryAr = "الأنواع",
            functionAr = "تحاول تحويل كائن إلى نوع آخر وتُعيد null بأمان عند الفشل بدلاً من رمي ClassCastException.",
            usageExample = "val num: Int? = rawValue as? Int"
        ),
        ProgrammingSymbolEntry(
            id = "sym_kt_11",
            track = DiplomaTrack.KOTLIN,
            symbol = "*",
            nameAr = "معامل النشر (Spread) والضرب",
            categoryAr = "المعاملات",
            functionAr = "عند وضعه قبل مصفوفة (*arr) يفرد عناصرها لتمريرها إلى دالة تقبل vararg.",
            usageExample = "val all = listOf(*arrayOf(\"A\", \"B\"), \"C\")"
        ),
        ProgrammingSymbolEntry(
            id = "sym_kt_12",
            track = DiplomaTrack.KOTLIN,
            symbol = "@",
            nameAr = "التعليقات التوضيحية والتسميات (Annotations & Labels)",
            categoryAr = "البيانات الوصفية",
            functionAr = "تُستخدم للخصائص الوصفية مثل @Composable و @Serializable، وكذلك للتسميات مثل return@forEach.",
            usageExample = "@Composable fun Badge() { /* ... */ }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_kt_13",
            track = DiplomaTrack.KOTLIN,
            symbol = "_",
            nameAr = "معامل غير مستخدم / فاصل أرقام",
            categoryAr = "القراءة والوضوح",
            functionAr = "يُخفي معاملات اللامبدا غير المستخدمة، ويُستخدم كفاصل بصري في الأرقام الكبيرة مثل 1_000_000.",
            usageExample = "map.forEach { (_, value) -> println(value) }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_kt_14",
            track = DiplomaTrack.KOTLIN,
            symbol = "{ }",
            nameAr = "اللامبدا اللاحقة (Trailing Lambda)",
            categoryAr = "البرمجة الدالية",
            functionAr = "عندما يكون آخر معامل للدالة هو دالة أخرى يمكن كتابة أقواس { } خارج أقواس الاستدعاء (مثل Compose).",
            usageExample = "Button(onClick = { save() }) { Text(\"حفظ\") }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_kt_15",
            track = DiplomaTrack.KOTLIN,
            symbol = "is / !is",
            nameAr = "فحص النوع مع التحويل الذكي (Smart Cast)",
            categoryAr = "الأنواع",
            functionAr = "يتحقق من نوع الكائن ويحوّله المترجم تلقائياً داخل الكتلة دون الحاجة لتحويل يدوي.",
            usageExample = "if (state is UiState.Success) println(state.data)"
        ),
        ProgrammingSymbolEntry(
            id = "sym_kt_16",
            track = DiplomaTrack.KOTLIN,
            symbol = "in / !in",
            nameAr = "عضوية النطاق أو المجموعة",
            categoryAr = "المجموعات",
            functionAr = "يتحقق من وجود عنصر داخل قائمة أو نطاق أو نص، ويُستخدم أيضاً للتكرار داخل حلقات for.",
            usageExample = "if (score in 80..100) println(\"متفوق\")"
        )
    )

    val pythonSymbols: List<ProgrammingSymbolEntry> = listOf(
        ProgrammingSymbolEntry(
            id = "sym_py_1",
            track = DiplomaTrack.PYTHON,
            symbol = ":",
            nameAr = "النقطتان لبداية الكتلة وتحديد الأنواع",
            categoryAr = "البنية الأساسية",
            functionAr = "تفتح كتلة برمجية بعد def و if و for و class، وتُستخدم أيضاً لتعريف تلميحات الأنواع والقواميس.",
            usageExample = "def greet(name: str) -> str:\n    return f\"أهلاً {name}\""
        ),
        ProgrammingSymbolEntry(
            id = "sym_py_2",
            track = DiplomaTrack.PYTHON,
            symbol = "->",
            nameAr = "سهم نوع الإرجاع (Return Annotation)",
            categoryAr = "تلميحات الأنواع",
            functionAr = "يوضح نوع القيمة التي تُعيدها الدالة لتعزيز التوثيق والفحص الساكن عبر mypy و IDE.",
            usageExample = "def total(prices: list[float]) -> float:\n    return sum(prices)"
        ),
        ProgrammingSymbolEntry(
            id = "sym_py_3",
            track = DiplomaTrack.PYTHON,
            symbol = ":=",
            nameAr = "معامل الفظ (Walrus Operator)",
            categoryAr = "الإسناد التعبيري",
            functionAr = "يُسند قيمة لمتغير ويُعيدها في نفس اللحظة داخل شرط if أو حلقة while لتقليل التكرار.",
            usageExample = "if (n := len(items)) > 10:\n    print(f\"عدد كبير: {n}\")"
        ),
        ProgrammingSymbolEntry(
            id = "sym_py_4",
            track = DiplomaTrack.PYTHON,
            symbol = "*",
            nameAr = "النجمة لتفكيك القوائم و *args",
            categoryAr = "المعاملات والتفكيك",
            functionAr = "تجمع عدداً غير محدد من المعاملات الموضعية في *args، وتفكك القوائم وتُكرر النصوص وتضرب الأرقام.",
            usageExample = "first, *middle, last = [10, 20, 30, 40]"
        ),
        ProgrammingSymbolEntry(
            id = "sym_py_5",
            track = DiplomaTrack.PYTHON,
            symbol = "**",
            nameAr = "النجمتان للأسّ وتفكيك القواميس (**kwargs)",
            categoryAr = "المعاملات والحساب",
            functionAr = "تحسب القوة الأسّية (2 ** 8)، وتجمع أو تفكك المعاملات المسماة على شكل قاموس dict.",
            usageExample = "merged = {**defaults, **custom_config}"
        ),
        ProgrammingSymbolEntry(
            id = "sym_py_6",
            track = DiplomaTrack.PYTHON,
            symbol = "//",
            nameAr = "القسمة الصحيحة الأرضية (Floor Division)",
            categoryAr = "العمليات الحسابية",
            functionAr = "تقسم رقمين وتقرّب الناتج للأسفل إلى أقرب عدد صحيح دون باقٍ عشري.",
            usageExample = "batches = 25 // 4  # الناتج 6"
        ),
        ProgrammingSymbolEntry(
            id = "sym_py_7",
            track = DiplomaTrack.PYTHON,
            symbol = "@",
            nameAr = "رمز المزخرف (Decorator) وضرب المصفوفات",
            categoryAr = "البرمجة المتقدمة",
            functionAr = "يُغلّف الدوال أو الكلاسات بسلوك إضافي مثل @dataclass و @lru_cache، ويمثل ضرب المصفوفات في NumPy.",
            usageExample = "@dataclass(frozen=True)\nclass Lesson:\n    title: str"
        ),
        ProgrammingSymbolEntry(
            id = "sym_py_8",
            track = DiplomaTrack.PYTHON,
            symbol = "f\"{ }\"",
            nameAr = "السلاسل المنسّقة (f-Strings)",
            categoryAr = "النصوص",
            functionAr = "تُقيّم المتغيرات والتعبيرات وتنسّق الأرقام مباشرة داخل النص بسرعة وأناقة عالية.",
            usageExample = "print(f\"المعدل: {avg:.2f}%\")"
        ),
        ProgrammingSymbolEntry(
            id = "sym_py_9",
            track = DiplomaTrack.PYTHON,
            symbol = "[a:b:c]",
            nameAr = "التقطيع (Slicing)",
            categoryAr = "المجموعات والنصوص",
            functionAr = "يستخرج جزءاً من قائمة أو نص بالبداية والنهاية والخطوة؛ مثل [::-1] لعكس التسلسل.",
            usageExample = "top_three = scores[:3]\nreversed_word = word[::-1]"
        ),
        ProgrammingSymbolEntry(
            id = "sym_py_10",
            track = DiplomaTrack.PYTHON,
            symbol = "|",
            nameAr = "اتحاد الأنواع ودمج القواميس (Union / Merge)",
            categoryAr = "الأنواع والمجموعات",
            functionAr = "يحدد اتحاد نوعين في Python 3.10+ مثل (int | None)، ويدمج قاموسين أو مجموعتين sets.",
            usageExample = "def find(uid: str) -> dict | None:\n    return db.get(uid)"
        ),
        ProgrammingSymbolEntry(
            id = "sym_py_11",
            track = DiplomaTrack.PYTHON,
            symbol = "_",
            nameAr = "البديل العام (Wildcard) والمتغير المهمل",
            categoryAr = "مطابقة الأنماط",
            functionAr = "يمثل الحالة الافتراضية في match/case، ويُستخدم لتجاهل قيم غير مهمة عند التفكيك أو الحلقات.",
            usageExample = "match status:\n    case 200: print('OK')\n    case _: print('Other')"
        ),
        ProgrammingSymbolEntry(
            id = "sym_py_12",
            track = DiplomaTrack.PYTHON,
            symbol = "#",
            nameAr = "رمز التعليق السطري",
            categoryAr = "التوثيق",
            functionAr = "يبدأ تعليقاً يتجاهله مفسّر بايثون لشرح منطق الكود وتوضيحه للمطورين.",
            usageExample = "# حساب الخصم للطلاب المسجلين"
        ),
        ProgrammingSymbolEntry(
            id = "sym_py_13",
            track = DiplomaTrack.PYTHON,
            symbol = "\"\"\" \"\"\"",
            nameAr = "سلسلة التوثيق والنص متعدد الأسطر (Docstring)",
            categoryAr = "التوثيق",
            functionAr = "توثّق الوحدات والدوال والكلاسات وتخزّنها في الخاصية __doc__، كما تكتب نصوصاً متعددة الأسطر.",
            usageExample = "def load():\n    \"\"\"تقرأ بيانات الطلاب من الملف.\"\"\""
        ),
        ProgrammingSymbolEntry(
            id = "sym_py_14",
            track = DiplomaTrack.PYTHON,
            symbol = "[ ] / ( ) / { }",
            nameAr = "أقواس القائمة والصف والقاموس/المجموعة",
            categoryAr = "هياكل البيانات",
            functionAr = "[ ] للقوائم القابلة للتعديل، ( ) للصفوف الثابتة Tuples، و { } للقواميس Dict والمجموعات Set.",
            usageExample = "nums = [1, 2]; coords = (10, 20); user = {'name': 'سعد'}"
        ),
        ProgrammingSymbolEntry(
            id = "sym_py_15",
            track = DiplomaTrack.PYTHON,
            symbol = "%",
            nameAr = "معامل باقي القسمة (Modulo)",
            categoryAr = "العمليات الحسابية",
            functionAr = "يُعيد الباقي من قسمة عددين؛ أساسي لاختبار الأعداد الزوجية والفردية وتكرار الدورات.",
            usageExample = "is_even = (num % 2 == 0)"
        ),
        ProgrammingSymbolEntry(
            id = "sym_py_16",
            track = DiplomaTrack.PYTHON,
            symbol = "...",
            nameAr = "كائن الحذف المؤقت (Ellipsis)",
            categoryAr = "التطوير والأنواع",
            functionAr = "يُستخدم كبديل مؤقت لجسم دالة لم يُكتب بعد (مثل pass) أو في تعريفات Protocol و NumPy.",
            usageExample = "class Repository(Protocol):\n    def save(self, item: dict) -> None: ..."
        )
    )
}
