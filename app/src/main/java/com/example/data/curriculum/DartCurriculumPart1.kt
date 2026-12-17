package com.example.data.curriculum

val beginnerLessonsList = listOf(
    DartLesson(
        id = "b0",
        levelId = LevelId.BEGINNER,
        orderInLevel = 1,
        title = "الدرس التعريفي للدبلوم وتجهيز بيئة عمل Flutter",
        subtitle = "خطة الدبلوم الشاملة وروابط تحميل جميع أدوات تطوير تطبيقات فلاتر ودارت",
        durationMinutes = 15,
        coreConcept = "أهلاً بك في دبلوم Rawaj Dart لصناعة تطبيقات الهواتف! يبدأ هذا المسار التفاعلي بإتقان لغة Dart لأنها الأساس البرمجي الكامل لإطار العمل Flutter، ويمر عبر ثلاث مراحل متدرجة (المبتدئ، المتوسط OOP، والمتقدم للبرمجة غير المتزامنة)، مع مشاريع عملية واختبارات وشهادة تخرج رقمية. قبل كتابة أول سطر كود على جهازك، ستتعرف هنا على جميع الأدوات الرسمية المطلوبة وتثبيتها بالترتيب الصحيح.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "خارطة طريق الدبلوم والشهادة المعتمدة",
                explanation = "يتكون الدبلوم من ثلاثة مستويات متسلسلة: الأساسيات (المتغيرات، الشروط، الحلقات، الدوال و Null Safety)، ثم المتوسط (البرمجة الكائنية OOP والتغليف والوراثة والاستثناءات)، ثم المتقدم (Future و Streams و Isolates والمعمارية النظيفة). بعد إتمام دروس كل مستوى ومشروعه العملي ومشروع التخرج النهائي، تحصل على شهادتك المعتمدة عبر بوابة الدبلوم.",
                tip = "احرص على تطبيق الأمثلة داخل مختبر الكود التفاعلي في كل درس واستخدم المراجع الذكي لفهم أي سطر غير واضح."
            ),
            DeepDiveSection(
                title = "أدوات بيئة عمل Flutter ولماذا نحتاج كل أداة؟",
                explanation = "لتصميم وبناء تطبيقات احترافية عبر Flutter، يعمل إطار العمل مع حزمة Dart SDK كمحرك بناء الواجهات والمنطق، بينما يوفر Android Studio حزم Android SDK ومحاكي الأجهزة، وتدعم حزمة Java JDK نظام البناء Gradle لأندرويد، ويدير Git تنزيل وتحديث حزمة Flutter، بينما يمنحك Visual Studio Code محرر أكواد سريعاً ومريحاً لكتابة التطبيقات.",
                tip = "حزمة Flutter SDK تتضمن لغة Dart مدمجة بداخلها، لكن يمكنك أيضاً تثبيت Dart SDK بشكل مستقل لتجربة برامج الطرفية."
            ),
            DeepDiveSection(
                title = "الترتيب الذهبي للتثبيت وفحص الجاهزية (flutter doctor)",
                explanation = "1) ثبّت Git ثم Java JDK. 2) ثبّت Android Studio وأكمل معالج تحميل Android SDK وأدوات سطر الأوامر. 3) فك ضغط حزمة Flutter SDK وأضف مجلد flutter/bin إلى متغير المسار PATH. 4) ثبّت Visual Studio Code وأضف إضافتي Flutter و Dart من سوق الإضافات. 5) افتح الطرفية ونفذ الأمر: flutter doctor للتأكد من ظهور علامات الصح الخضراء.",
                tip = "تجد في البطاقات التفاعلية بالأسفل الروابط الرسمية المباشرة لجميع الأدوات السبعة — اضغط «فتح الرابط» أو انسخ الرابط بضغطة واحدة."
            )
        ),
        codeExample = """
void main() {
  final tools = [
    'Git',
    'Java JDK',
    'Android Studio & SDK',
    'Flutter SDK',
    'Dart SDK',
    'Visual Studio Code',
  ];

  print('=== فحص جاهزية بيئة عمل دبلوم Rawaj Flutter ===');
  for (var i = 0; i < tools.length; i++) {
    print('[✓] ${'$'}{i + 1}. ${'$'}{tools[i]} جاهز للانطلاق');
  }
  print('نفذ الأمر flutter doctor للتحقق النهائي!');
}
""".trimIndent(),
        expectedOutput = "=== فحص جاهزية بيئة عمل دبلوم Rawaj Flutter ===\n[✓] 1. Git جاهز للانطلاق\n[✓] 2. Java JDK جاهز للانطلاق\n[✓] 3. Android Studio & SDK جاهز للانطلاق\n[✓] 4. Flutter SDK جاهز للانطلاق\n[✓] 5. Dart SDK جاهز للانطلاق\n[✓] 6. Visual Studio Code جاهز للانطلاق\nنفذ الأمر flutter doctor للتحقق النهائي!",
        quiz = LessonQuiz(
            question = "ما الأمر الرسمي الذي يُكتب في موجه الأوامر (Terminal) لفحص اكتمال تثبيت Flutter و Android Studio والأدوات المساعدة؟",
            options = listOf("flutter build", "flutter doctor", "dart create", "git status"),
            correctIndex = 1,
            explanationAr = "الأمر flutter doctor يفحص البيئة بالكامل ويعرض حالة Flutter و Dart و Android Studio و VS Code والأجهزة المتصلة."
        ),
        resourceLinks = listOf(
            LessonResourceLink(
                title = "برنامج استوديو كود (VS Code)",
                description = "محرر أكواد خفيف وسريع من مايكروسوفت يدعم إضافات Flutter و Dart والتشغيل الفوري (Hot Reload).",
                url = "https://code.visualstudio.com/download",
                category = "محرر الأكواد"
            ),
            LessonResourceLink(
                title = "برنامج أندرويد استوديو (Android Studio)",
                description = "البيئة الرسمية لتوفير Android SDK ومحاكي الهواتف الذكية وتوقيع وبناء تطبيقات أندرويد.",
                url = "https://developer.android.com/studio",
                category = "بيئة أندرويد"
            ),
            LessonResourceLink(
                title = "برنامج لغة وإطار عمل فلاتر (Flutter)",
                description = "الموقع الرسمي لإطار عمل Flutter لبناء تطبيقات Android و iOS والويب من كود واحد.",
                url = "https://flutter.dev",
                category = "إطار العمل"
            ),
            LessonResourceLink(
                title = "دليل تثبيت فلاتر خطوة بخطوة",
                description = "صفحة التثبيت الرسمية على أنظمة Windows و macOS و Linux مع شرح إعداد PATH وفحص البيئة.",
                url = "https://docs.flutter.dev/get-started/install",
                category = "دليل التثبيت"
            ),
            LessonResourceLink(
                title = "لغة دارت (Dart SDK)",
                description = "الموقع الرسمي لتنزيل حزمة لغة Dart المستقلة لبناء الخوادم وتجربة سكريبتات Dart مباشرة.",
                url = "https://dart.dev/get-dart",
                category = "لغة البرمجة"
            ),
            LessonResourceLink(
                title = "برنامج جافا (Java JDK)",
                description = "حزمة التطوير Java JDK المطلوبة لتشغيل محرك البناء Gradle وتجميع مشاريع Flutter لأندرويد.",
                url = "https://www.oracle.com/java/technologies/downloads",
                category = "متطلب البناء"
            ),
            LessonResourceLink(
                title = "برنامج جي تي (Git)",
                description = "نظام إدارة النسخ البرمجية، وهو متطلب أساسي لتثبيت وتحديث Flutter SDK ومشاركة مشاريعك.",
                url = "https://git-scm.com/",
                category = "إدارة الإصدارات"
            )
        )
    ),
    DartLesson(
        id = "b1",
        levelId = LevelId.BEGINNER,
        orderInLevel = 2,
        title = "مقدمة إلى Dart ونقطة الانطلاق main()",
        subtitle = "هيكل البرنامج الأول والطباعة والتعليقات",
        durationMinutes = 10,
        coreConcept = "لغة Dart هي لغة برمجة حديثة سريعة ومكتوبة بقوة (Strongly Typed) مطورة من قِبل Google، وتُعد الأساس الذي يُبنى عليه إطار العمل Flutter. يبدأ أي برنامج Dart تنفيذه من الدالة الرئيسية void main().",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "كيف يبدأ المترجم قراءة الكود؟",
                explanation = "عند تشغيل أي ملف Dart، يبحث نظام التشغيل الافتراضي (Dart VM) مباشرة عن الدالة main(). بدون هذه الدالة لا يعرف التطبيق من أين يبدأ التنفيذ. يمكنك كتابة الأوامر داخل القوسين { } وتنتهي كل تعليمة برمجية بفاصلة منقوطة (;).",
                tip = "تذكّر دائماً وضع الفاصلة المنقوطة ; في نهاية كل سطر أمري في Dart، وإلا سيظهر خطأ قبل التشغيل."
            ),
            DeepDiveSection(
                title = "دالة print() وتنسيق النصوص",
                explanation = "تُستخدم دالة print() لعرض النتائج في وحدة التحكم (Console). يمكنك طباعة نصوص محصورة بين علامتي تنصيص مفردة ' ' أو مزدوجة \" \"، أو دمج المتغيرات داخل النص باستخدام الرمز $ (String Interpolation).",
                tip = "يفضّل مبرمجو Dart استخدام علامات التنصيص المفردة 'نص' لنظافة الكود واتباع دليل Dart الرسمي."
            ),
            DeepDiveSection(
                title = "التعليقات التوضيحية (Comments)",
                explanation = "التعليقات لا تُنفذ برمجياً، لكنها تشرح للمطورين هدف الكود. نستخدم // للتعليق على سطر واحد، و /* ... */ للتعليق متعدد الأسطر، و /// لتوثيق الدوال والأصناف.",
                tip = "اكتب تعليقات تشرح «لماذا» كتبت هذا المنطق، وليس فقط «ماذا» يفعل السطر."
            )
        ),
        codeExample = """
// نقطة البداية لأي برنامج بلغة Dart
void main() {
  String academy = 'Rawaj Dart';
  int year = 2026;

  print('مرحباً بك في أكاديمية ${'$'}academy!');
  print('رحلتك نحو احتراف Flutter تبدأ الآن - ${'$'}year');
}
""".trimIndent(),
        expectedOutput = "مرحباً بك في أكاديمية Rawaj Dart!\nرحلتك نحو احتراف Flutter تبدأ الآن - 2026",
        quiz = LessonQuiz(
            question = "ما هي الدالة الإلزامية التي يبدأ منها تنفيذ أي برنامج بلغة Dart؟",
            options = listOf("start()", "main()", "runApp()", "init()"),
            correctIndex = 1,
            explanationAr = "الدالة main() هي نقطة الدخول الوحيدة التي يبدأ عندها تنفيذ برامج Dart."
        )
    ),
    DartLesson(
        id = "b2",
        levelId = LevelId.BEGINNER,
        orderInLevel = 3,
        title = "المتغيرات والثوابت والأنواع الأساسية",
        subtitle = "الفرق بين var و final و const والأنواع int/double/String/bool",
        durationMinutes = 14,
        coreConcept = "تُخزَّن البيانات في الذاكرة عبر المتغيرات. توفر Dart أنواعاً واضحة مثل int للأعداد الصحيحة، double للكسور، String للنصوص، وbool للقيم المنطقية، إلى جانب الكلمات المفتاحية var و final و const.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الفرق الجوهري بين var و dynamic",
                explanation = "عند استخدام var، يستنتج المترجم نوع المتغير من أول قيمة تسندها إليه ويمنع تغييره لاحقاً لنوع آخر (Type Inference). أما dynamic فتسمح بتغيير النوع أثناء التشغيل لكنها تفقدك فحص الأخطاء المبكر.",
                tip = "استخدم var أو النوع الصريح دائماً وتجنب dynamic إلا عند التعامل مع بيانات JSON غير محددة الشكل."
            ),
            DeepDiveSection(
                title = "الثوابت: متى نختار final ومتى نختار const؟",
                explanation = "كلاهما يمنع إعادة تعيين المتغير بعد إسناد قيمته، لكن const يُحدَّد وقت الترجمة (Compile-time) مثل القيم الثابتة كـ pi = 3.14، بينما final يُحدَّد وقت التشغيل (Runtime) مثل DateTime.now().",
                tip = "في Flutter، استخدام const مع الواجهات يحسن الأداء بشكل كبير لأن النظام يعيد استخدام الكائن نفسه دون إعادة بنائه."
            ),
            DeepDiveSection(
                title = "العمليات الحسابية والمنطقية",
                explanation = "تدعم Dart العمليات +, -, *, /, كما توفر ~/ للقسمة الصحيحة بدون باقٍ و % لحساب باقي القسمة. أما bool فتقبل true أو false فقط.",
                tip = "استخدم num إذا أردت أن يقبل المتغير كلاً من int و double معاً."
            )
        ),
        codeExample = """
void main() {
  const double taxRate = 0.15;
  final String studentName = 'سارة';
  int lessonsDone = 5;
  double price = 200.0;
  bool isEnrolled = true;

  double total = price + (price * taxRate);
  print('الطالبة: ${'$'}studentName | مسجلة: ${'$'}isEnrolled');
  print('الإجمالي بعد الضريبة: ${'$'}total | الدروس: ${'$'}lessonsDone');
}
""".trimIndent(),
        expectedOutput = "الطالبة: سارة | مسجلة: true\nالإجمالي بعد الضريبة: 230.0 | الدروس: 5",
        quiz = LessonQuiz(
            question = "أي كلمة مفتاحية تُستخدم لقيمة ثابتة لا تتغير وتُعرف وقت الترجمة (Compile-time)؟",
            options = listOf("var", "dynamic", "const", "late"),
            correctIndex = 2,
            explanationAr = "const تُستخدم للثوابت المعروفة وقت الترجمة، بينما final للثوابت التي تُحسب وقت التشغيل."
        )
    ),
    DartLesson(
        id = "b3",
        levelId = LevelId.BEGINNER,
        orderInLevel = 4,
        title = "الجمل الشرطية والتحكم بالمسار",
        subtitle = "if / else و switch الحديثة والمعامل الثلاثي ? :",
        durationMinutes = 12,
        coreConcept = "تسمح جمل التحكم للبرنامج باتخاذ قرارات ذكية بناءً على الشروط. تدعم Dart جمل if/else التقليدية، المعامل الثلاثي المختصر، وجمل switch المتطورة في Dart 3.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "المعاملات المنطقية المركبة",
                explanation = "لربط أكثر من شرط نستخدم && (و: يجب تحقق الشرطين)، و || (أو: يكفي تحقق شرط واحد)، و ! (النفي لعكس القيمة المنطقية).",
                tip = "ضع الشرط الأسهل فحصاً أولاً في && لأن Dart تتوقف عن فحص الباقي إذا كان الأول false (Short-circuit)."
            ),
            DeepDiveSection(
                title = "تعبير switch في Dart 3 (Switch Expressions)",
                explanation = "في Dart الحديثة يمكنك إرجاع قيمة مباشرة من switch دون كتابة break في كل حالة، بل ودمجها مع شروط مقارنة نظيفة وسريعة القراءة.",
                tip = "تحقق دائماً من وجود حالة default أو _ لتغطية أي قيمة غير متوقعة."
            ),
            DeepDiveSection(
                title = "المعامل الثلاثي المختصر (Ternary Operator)",
                explanation = "يُكتب بالشكل: الشرط ? القيمة_إذا_صح : القيمة_إذا_خطأ. مثالي لتعيين قيمة نصية أو لونية في سطر واحد داخل واجهات Flutter.",
                tip = "لا تتداخل بأكثر من معامل ثلاثي في سطر واحد حتى لا يصعب قراءة الكود."
            )
        ),
        codeExample = """
void main() {
  int score = 88;
  String status = score >= 60 ? 'ناجح' : 'يحتاج مراجعة';

  String grade = switch (score) {
    >= 90 => 'ممتاز',
    >= 80 => 'جيد جداً',
    >= 60 => 'جيد',
    _ => 'راسب',
  };

  print('النتيجة: ${'$'}status - التقدير: ${'$'}grade');
}
""".trimIndent(),
        expectedOutput = "النتيجة: ناجح - التقدير: جيد جداً",
        quiz = LessonQuiz(
            question = "ماذا يطبع التعبير: int x = 75; print(x >= 80 ? 'A' : 'B'); ؟",
            options = listOf("A", "B", "75", "خطأ برمجي"),
            correctIndex = 1,
            explanationAr = "الشرط 75 >= 80 نتيجته false، لذا ينفذ المعامل الثلاثي القيمة الثانية وهي 'B'."
        )
    ),
    DartLesson(
        id = "b4",
        levelId = LevelId.BEGINNER,
        orderInLevel = 5,
        title = "الحلقات التكرارية والمجموعات (List & Map)",
        subtitle = "التكرار بـ for/while وإدارة القوائم والخرائط",
        durationMinutes = 16,
        coreConcept = "للتعامل مع مجموعات البيانات بدلاً من تعريف عشرات المتغيرات، توفر Dart القوائم المرتبة List، والمجموعات الفريدة Set، والخرائط Map (مفتاح وقيمة)، مع حلقات تكرار مرنة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "List و Set: الترتيب مقابل التفرد",
                explanation = "تسمح List بتكرار العناصر والوصول إليها عبر الفهرس الذي يبدأ من 0. أما Set فتمنع التكرار تلقائياً وتُعد أسرع في البحث عن وجود عنصر.",
                tip = "استخدم دوال القوائم مثل map() و where() و fold() لكتابة معالجة بيانات نظيفة دون حلقات معقدة."
            ),
            DeepDiveSection(
                title = "خرائط Map<K, V>",
                explanation = "تخزن Map البيانات على هيئة أزواج (مفتاح -> قيمة)، وهو الشكل نفسه المستخدم لتمثيل بيانات JSON في التطبيقات وقواعد البيانات السحابية.",
                tip = "عند قراءة مفتاح من Map قد لا يكون موجوداً، يرجع null؛ لذا تعامل معه بحذر."
            ),
            DeepDiveSection(
                title = "حلقات for-in و while",
                explanation = "تُعد حلقة for (var item in list) الأكثر أماناً وسلاسة للمرور على كل عناصر القائمة دون أخطاء الفهرس، بينما تُستخدم while عندما لا نعرف عدد التكرارات مسبقاً.",
                tip = "تأكد دوماً من وجود شرط إيقاف واضح في while لتفادي الحلقة اللانهائية."
            )
        ),
        codeExample = """
void main() {
  List<String> topics = ['المتغيرات', 'الشروط', 'الدوال'];
  Map<String, int> scores = {'أحمد': 95, 'ليلى': 98};

  for (var topic in topics) {
    print('تمت دراسة: ${'$'}topic');
  }

  scores.forEach((name, mark) {
    print('${'$'}name حقق ${'$'}mark%');
  });
}
""".trimIndent(),
        expectedOutput = "تمت دراسة: المتغيرات\nتمت دراسة: الشروط\nتمت دراسة: الدوال\nأحمد حقق 95%\nليلى حقق 98%",
        quiz = LessonQuiz(
            question = "أي بنية بيانات في Dart تمنع تكرار العناصر تلقائياً؟",
            options = listOf("List", "Set", "Map", "Array"),
            correctIndex = 1,
            explanationAr = "المجموعة Set تخزن قيماً فريدة فقط وتحذف أي قيمة مكررة تلقائياً."
        )
    ),
    DartLesson(
        id = "b5",
        levelId = LevelId.BEGINNER,
        orderInLevel = 6,
        title = "الدوال ومعالجة القيم الفارغة (Null Safety)",
        subtitle = "المعاملات المسماة والاختيارية وحماية الكود من null",
        durationMinutes = 18,
        coreConcept = "الدوال تنظم الكود وتمنع التكرار. وتتميز Dart بنظام Sound Null Safety الصارم الذي يمنع أخطاء القيم الفارغة وقت الترجمة باستخدام ? و ?? و required.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "المعاملات المسماة (Named Parameters)",
                explanation = "بتغليف المعاملات بأقواس معقوفة { } تصبح واضحة عند الاستدعاء، مثل register(name: 'علي', age: 22). استخدم required للمعاملات الإلزامية.",
                tip = "كل Widgets في Flutter تعتمد على المعاملات المسماة، فإتقانها هنا يسهّل عليك Flutter تماماً."
            ),
            DeepDiveSection(
                title = "مفاتيح الأمان: ? و ?? و !.",
                explanation = "العلامة ? بعد النوع مثل String? تعني أن المتغير قد يحمل null. والمعامل ?? يعطي قيمة بديلة في حال كان المتغير فارغاً، مثل name ?? 'زائر'.",
                tip = "تجنب استخدام علامة التعجب ! (Null Assertion) إلا عندما تكون متأكداً 100% أن القيمة ليست null."
            ),
            DeepDiveSection(
                title = "الدوال السهمية (Arrow Functions)",
                explanation = "إذا احتوت الدالة على تعبير واحد فقط يمكن اختصارها بـ => مثل: int square(int n) => n * n;",
                tip = "الدوال القصيرة ذات المسؤولية الواحدة تجعل اختبار تطبيقك أسهل بمراحل."
            )
        ),
        codeExample = """
String greetStudent({required String name, String? track}) {
  final safeTrack = track ?? 'مسار Dart الشامل';
  return 'أهلاً ${'$'}name في ${'$'}safeTrack';
}

int bonusPoints(int base) => base + 10;

void main() {
  print(greetStudent(name: 'ريم'));
  print('النقاط: ${'$'}{bonusPoints(85)}');
}
""".trimIndent(),
        expectedOutput = "أهلاً ريم في مسار Dart الشامل\nالنقاط: 95",
        quiz = LessonQuiz(
            question = "ما فائدة المعامل ?? في عبارة: final title = input ?? 'بدون عنوان'; ؟",
            options = listOf(
                "يحذف المتغير input",
                "يعطي القيمة 'بدون عنوان' فقط إذا كانت input تساوي null",
                "يحول النص إلى أحرف كبيرة",
                "يرمي استثناءً إذا كانت القيمة فارغة"
            ),
            correctIndex = 1,
            explanationAr = "المعامل ?? (If-null operator) يُرجع الطرف الأيمن كقيمة بديلة عندما يكون الطرف الأيسر null."
        )
    )
)

val intermediateLessonsList = listOf(
    DartLesson(
        id = "i1",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 1,
        title = "الأصناف والكائنات والمنشئات (Classes & Constructors)",
        subtitle = "تصميم القوالب البرمجية والمنشئات المسماة",
        durationMinutes = 18,
        coreConcept = "البرمجة كائنية التوجه (OOP) تحوّل البيانات والسلوك إلى وحدات مترابطة. الصنف (Class) هو المخطط الهندسي، والكائن (Object) هو النسخة الفعلية المنشأة منه.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "المنشئ الافتراضي والمسماة (Named Constructors)",
                explanation = "تسمح Dart بوجود منشئ رئيسي مختصر Student(this.name, this.age) بالإضافة لمنشئات مسماة مثل Student.guest() أو Student.fromJson(map) لإنشاء الكائن بطرق متعددة.",
                tip = "استخدام fromJson كمنشئ مسمى أو factory constructor هو النمط القياسي في تطبيقات Flutter الحقيقية."
            ),
            DeepDiveSection(
                title = "الكلمة المفتاحية this و late",
                explanation = "تشير this إلى الكائن الحالي للتمييز بين خصائص الصنف ومعاملات الدالة. وتُستخدم late عندما نضمن تهيئة الخاصية غير القابلة للـ null قبل أول قراءة لها.",
                tip = "اجعل خصائص الصنف final متى ما أمكن لبناء كائنات غير قابلة للتعديل (Immutable) وأقل عرضة للأخطاء."
            ),
            DeepDiveSection(
                title = "الدوال داخل الصنف (Methods)",
                explanation = "تعبر الدوال عن الأفعال التي يقوم بها الكائن، وتتفاعل مباشرة مع خصائصه دون الحاجة لتمريرها في كل مرة.",
                tip = "أعد تعريف دالة toString() لطباعة تفاصيل الكائن بشكل مقروء أثناء التصحيح."
            )
        ),
        codeExample = """
class Course {
  final String title;
  final int hours;

  const Course({required this.title, required this.hours});

  factory Course.freeIntro() => const Course(title: 'مقدمة Dart', hours: 2);

  String summary() => 'دورة ${'$'}title (${'$'}hours ساعات)';
}

void main() {
  final intro = Course.freeIntro();
  final oop = Course(title: 'البرمجة الكائنية', hours: 8);
  print(intro.summary());
  print(oop.summary());
}
""".trimIndent(),
        expectedOutput = "دورة مقدمة Dart (2 ساعات)\nدورة البرمجة الكائنية (8 ساعات)",
        quiz = LessonQuiz(
            question = "لماذا نستخدم Named Constructors في Dart؟",
            options = listOf(
                "لمنع إنشاء أي كائن من الصنف",
                "لتوفير أكثر من طريقة واضحة لإنشاء الكائن مثل fromJson",
                "لتسريع العمليات الحسابية فقط",
                "لحذف الكائن من الذاكرة"
            ),
            correctIndex = 1,
            explanationAr = "المنشئات المسماة تتيح عدة طرق واضحة وذات دلالة لتهيئة كائنات الصنف."
        )
    ),
    DartLesson(
        id = "i2",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 2,
        title = "التغليف والوراثة وتعدد الأشكال",
        subtitle = "الحماية بالـ private _ والوراثة extends و override",
        durationMinutes = 20,
        coreConcept = "تحمي مبادئ OOP البيانات الحساسة وتسمح ببناء أصناف متخصصة ترث سلوكاً مشتركاً من صنف أب وتخصصه حسب حاجتها.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "التغليف والخصوصية في Dart (_)",
                explanation = "لا توجد كلمات public أو private في Dart؛ بدلاً من ذلك، أي متغير أو دالة تبدأ بشرطة سفلية _ مثل _balance تصبح خاصة بمكتبة الملف فقط، وتُقرأ وتُعدّل عبر Getters و Setters.",
                tip = "استخدم set للتحقق من صحة البيانات (مثل منع رصيد سالب) قبل تعديل المتغير الخاص."
            ),
            DeepDiveSection(
                title = "الوراثة باستخدام extends و super",
                explanation = "الصنف الفرعي يرث خصائص ودوال الصنف الأب عبر extends، ويمرر قيم الأب عبر super. كما يمكنه إعادة تعريف سلوك دالة باستخدام @override.",
                tip = "استخدم @override دائماً حتى ينبهك المترجم إن أخطأت في اسم الدالة الموروثة."
            ),
            DeepDiveSection(
                title = "تعدد الأشكال (Polymorphism)",
                explanation = "يمكن وضع كائنات من أصناف فرعية مختلفة داخل قائمة من نوع الصنف الأب، واستدعاء نفس الدالة لتعمل كل نسخة بأسلوبها الخاص.",
                tip = "تعدد الأشكال يقلل الجمل الشرطية الطويلة if/else في المشاريع الكبيرة."
            )
        ),
        codeExample = """
class Account {
  double _balance = 0;
  double get balance => _balance;

  void deposit(double amount) {
    if (amount > 0) _balance += amount;
  }
}

class VipAccount extends Account {
  @override
  void deposit(double amount) {
    super.deposit(amount + 5); // مكافأة إضافية
  }
}

void main() {
  final vip = VipAccount();
  vip.deposit(100);
  print('رصيد الحساب المميز: ${'$'}{vip.balance}');
}
""".trimIndent(),
        expectedOutput = "رصيد الحساب المميز: 105.0",
        quiz = LessonQuiz(
            question = "كيف يتم جعل متغير أو خاصية خاصة (Private) على مستوى الملف في Dart؟",
            options = listOf(
                "بكتابة كلمة private قبل الاسم",
                "ببدء اسم المتغير بشرطة سفلية _",
                "بوضع المتغير داخل دالة main",
                "باستخدام كلمة static"
            ),
            correctIndex = 1,
            explanationAr = "في Dart تبدأ المعرفات الخاصة بالشرطة السفلية _ وتكون محصورة ضمن المكتبة/الملف نفسه."
        )
    ),
    DartLesson(
        id = "i3",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 3,
        title = "الأصناف المجردة والواجهات والمزيج (Abstract & Mixins)",
        subtitle = "عقود البرمجة وإعادة استخدام السلوك بـ mixin و extension",
        durationMinutes = 18,
        coreConcept = "عندما تريد تحديد «عقد عمل» تلتزم به عدة أصناف مختلفة، تستخدم abstract class أو interface. ولإضافة قدرات مشتركة دون وراثة معقدة، توفر Dart ميزة Mixins و Extensions.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "abstract class مقابل implements",
                explanation = "الصنف المجرد abstract لا يمكن إنشاء كائن مباشر منه، وقد يحتوي دوالاً بدون جسم برمجي يُجبر الوارث على تنفيذها. وعند استخدام implements يلتزم الصنف بتطبيق جميع دوال الواجهة.",
                tip = "اعتمد على الواجهات المجردة لفصل طبقة البيانات (Repositories) عن واجهة المستخدم."
            ),
            DeepDiveSection(
                title = "المزيج (Mixins) بالكلمة with",
                explanation = "المزيج يسمح بمشاركة مجموعة دوال بين أصناف لا تربطها علاقة وراثة مباشرة، مثل إضافة ميزة Logger أو Serializable عبر with.",
                tip = "تجنب الإفراط في Mixins إذا كانت العلاقة تعبر عن «هو نوع من» (استخدم extends حينها)."
            ),
            DeepDiveSection(
                title = "توسيع الأنواع الجاهزة (Extensions)",
                explanation = "تسمح extension بإضافة دوال جديدة لأنواع جاهزة مثل String أو int دون تعديل مصدرها، مثل 'text'.isValidEmail.",
                tip = "التوسيعات ممتازة لتنسيق التواريخ والعملات العربية في التطبيقات."
            )
        ),
        codeExample = """
mixin Printable {
  void logAction(String msg) => print('[LOG]: ${'$'}msg');
}

abstract class Notifier {
  void send(String message);
}

class WhatsAppNotifier extends Notifier with Printable {
  @override
  void send(String message) {
    logAction('إرسال عبر واتساب -> ${'$'}message');
  }
}

void main() {
  WhatsAppNotifier().send('تم تفعيل حسابك بنجاح');
}
""".trimIndent(),
        expectedOutput = "[LOG]: إرسال عبر واتساب -> تم تفعيل حسابك بنجاح",
        quiz = LessonQuiz(
            question = "أي كلمة مفتاحية تُستخدم لدمج Mixin داخل صنف في Dart؟",
            options = listOf("extends", "with", "implements", "import"),
            correctIndex = 1,
            explanationAr = "الكلمة المفتاحية with تُستخدم لربط وتضمين Mixin داخل الصنف."
        )
    ),
    DartLesson(
        id = "i4",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 4,
        title = "معالجة الأخطاء والأنواع العامة (Exceptions & Generics)",
        subtitle = "حماية التطبيق بـ try/catch وبناء هياكل مرنة بـ <T>",
        durationMinutes = 17,
        coreConcept = "التطبيقات الاحترافية لا تنهار عند حدوث خطأ غير متوقع، بل تلتقط الاستثناءات وتعالجها بأناقة. كما تتيح Generics <T> كتابة أصناف ودوال تعمل بأمان مع أي نوع بيانات.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الفرق بين on و catch و finally",
                explanation = "نستخدم on للتقاط نوع خطأ محدد (مثل FormatException)، و catch (e) للحصول على تفاصيل الخطأ نفسه، بينما يُنفذ finally في كل الأحوال لإغلاق الموارد.",
                tip = "يمكنك تعريف استثناءات مخصصة implements Exception لإيصال رسائل واضحة للمستخدم."
            ),
            DeepDiveSection(
                title = "الأنواع العامة Generics <T>",
                explanation = "تسمح <T> لصنف واحد مثل ApiResponse<T> بأن يغلف أي نوع بيانات (طالب، مشروع، فاتورة) مع احتفاظ المترجم بفحص الأنواع بدقة.",
                tip = "List<String> و Map<String, int> هي أمثلة يومية تستخدمها من الـ Generics."
            ),
            DeepDiveSection(
                title = "نمط Result الآمن",
                explanation = "بدلاً من رمي الأخطاء في كل مكان، يمكنك إرجاع كائن Result<T> يحمل إما النجاح مع البيانات أو الفشل مع رسالة الخطأ.",
                tip = "هذا النمط شائع جداً في معمارية Flutter النظيفة (Clean Architecture)."
            )
        ),
        codeExample = """
class Box<T> {
  final T value;
  Box(this.value);
}

void main() {
  try {
    final score = int.parse('95');
    final result = Box<int>(score);
    print('تم التحويل بنجاح: ${'$'}{result.value}');
  } on FormatException {
    print('خطأ: النص المدخل ليس رقماً صحيحاً');
  } finally {
    print('انتهى فحص الإدخال');
  }
}
""".trimIndent(),
        expectedOutput = "تم التحويل بنجاح: 95\nانتهى فحص الإدخال",
        quiz = LessonQuiz(
            question = "أي كتلة برمجية تُنفذ دائماً سواء حدث خطأ داخل try أم لم يحدث؟",
            options = listOf("on", "catch", "finally", "throw"),
            correctIndex = 2,
            explanationAr = "كتلة finally تُنفذ حتمياً في حالتي النجاح أو حدوث استثناء."
        )
    )
)
