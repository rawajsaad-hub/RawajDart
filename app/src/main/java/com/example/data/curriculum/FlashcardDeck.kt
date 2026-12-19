package com.example.data.curriculum

object FlashcardDeck {

    val allCards: List<StudyFlashcard> = listOf(
        // ==================== DART 3 (14 CARDS) ====================
        StudyFlashcard(
            id = "fc_d1",
            track = DiplomaTrack.DART,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.SYNTAX_TYPES,
            frontPromptAr = "متى نستخدم final ومتى نستخدم const في Dart؟",
            backAnswerAr = "final تُحدد قيمتها مرة واحدة وقت التشغيل (Runtime) كـ DateTime.now()، بينما const ثابت وقت الترجمة (Compile-time) ومجمّد في الذاكرة ويعيد Flutter استخدامه بدون إعادة بناء.",
            codeHint = "final now = DateTime.now();\nconst maxItems = 50;",
            linkedLessonId = "b1"
        ),
        StudyFlashcard(
            id = "fc_d2",
            track = DiplomaTrack.DART,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.SYNTAX_TYPES,
            frontPromptAr = "ما وظيفة معاملات Null Safety: ?. و ?? و ??= ؟",
            backAnswerAr = "?. يصل للخاصية بأمان إذا لم يكن الكائن null، و ?? يعيد قيمة بديلة عند null، و ??= يُسند القيمة للمتغير فقط إذا كانت قيمته الحالية null.",
            codeHint = "final name = user?.name ?? 'ضيف';\ncache ??= loadDefault();",
            linkedLessonId = "b2"
        ),
        StudyFlashcard(
            id = "fc_d3",
            track = DiplomaTrack.DART,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.SYNTAX_TYPES,
            frontPromptAr = "متى تختار Set بدلاً من List في Dart؟",
            backAnswerAr = "عندما تحتاج منع التكرار تلقائياً وإجراء فحص وجود العنصر contains() بسرعة ثابتة O(1) بدلاً من البحث الخطي O(n) في List.",
            codeHint = "final completed = <String>{'b1', 'b2'};\ncompleted.contains('b1'); // O(1)",
            linkedLessonId = "b3"
        ),
        StudyFlashcard(
            id = "fc_d4",
            track = DiplomaTrack.DART,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.SYNTAX_TYPES,
            frontPromptAr = "ما الفرق بين المعاملات الموضعية الاختيارية [...] والمعاملات المسماة {...} في الدوال؟",
            backAnswerAr = "المعاملات الموضعية [...] تُمرر حسب الترتيب، بينما المعاملات المسماة {...} تُمرر بالاسم لوضوح أعلى وتدعم required لإلزام المبرمج بتمريرها.",
            codeHint = "void enroll({required String id, bool notify = true}) {}",
            linkedLessonId = "b4"
        ),
        StudyFlashcard(
            id = "fc_d5",
            track = DiplomaTrack.DART,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.SYNTAX_TYPES,
            frontPromptAr = "ما فائدة Records و Switch Expression في Dart 3؟",
            backAnswerAr = "Records تسمح بإرجاع أكثر من قيمة بأمان الأنواع دون إنشاء class مؤقت، و Switch Expression تعيد قيمة مباشرة مع فحص شمولية جميع الحالات.",
            codeHint = "(bool ok, String msg) check() => (true, 'تم');",
            linkedLessonId = "b5"
        ),
        StudyFlashcard(
            id = "fc_d6",
            track = DiplomaTrack.DART,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.STATE_ARCH,
            frontPromptAr = "كيف يعمل التغليف (Encapsulation) في Dart بدون كلمات public/private؟",
            backAnswerAr = "أي معرّف يبدأ بشرطة سفلية (_) مثل _balance يكون خاصاً على مستوى المكتبة/الملف (Library-private)، وتُتاح القراءة أو التعديل المنضبط عبر getter/setter.",
            codeHint = "class Wallet {\n  double _balance = 0;\n  double get balance => _balance;\n}",
            linkedLessonId = "i2"
        ),
        StudyFlashcard(
            id = "fc_d7",
            track = DiplomaTrack.DART,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.STATE_ARCH,
            frontPromptAr = "ما الفرق بين extends و implements و with (Mixin)؟",
            backAnswerAr = "extends وراثة وحيدة للتنفيذ والواجهة، implements التزام بالعقد فقط وإعادة تنفيذ كل الدوال، و with (Mixin) تشارك سلوكاً قابلاً لإعادة الاستخدام بين عدة أصناف.",
            codeHint = "class Eagle extends Bird with Flyable implements Tracker {}",
            linkedLessonId = "i3"
        ),
        StudyFlashcard(
            id = "fc_d8",
            track = DiplomaTrack.DART,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.SYNTAX_TYPES,
            frontPromptAr = "ما الفرق بين منشئ factory والمنشئ العادي في Dart؟",
            backAnswerAr = "منشئ factory لا يضطر لإنشاء كائن جديد دائماً؛ يمكنه إرجاع نسخة مخزنة (Singleton/Cache)، أو نوع فرعي، أو تحويل Map في fromJson بعد التحقق.",
            codeHint = "factory User.fromJson(Map<String, dynamic> j) => User(j['name'] ?? '');",
            linkedLessonId = "i1"
        ),
        StudyFlashcard(
            id = "fc_d9",
            track = DiplomaTrack.DART,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.SYNTAX_TYPES,
            frontPromptAr = "ما الفرق بين on FormatException و catch (e, s) في معالجة الأخطاء؟",
            backAnswerAr = "on تلتقط نوع استثناء محدد بدقة لمعالجته، بينما catch (e, s) توفر كائن الخطأ e وتتبع المكدس StackTrace s، وتُستخدم rethrow لإعادة تمرير الخطأ دون فقدان المكدس.",
            codeHint = "try { int.parse(v); } on FormatException catch (e) { ... }",
            linkedLessonId = "i4"
        ),
        StudyFlashcard(
            id = "fc_d10",
            track = DiplomaTrack.DART,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.SYNTAX_TYPES,
            frontPromptAr = "ما دور Generics (<T extends ...>) و Extension Methods في Dart؟",
            backAnswerAr = "Generics توفر كوداً قابلاً لإعادة الاستخدام مع أمان الأنواع وقت الترجمة، بينما Extension Methods تضيف دوال مساعدة لأنواع موجودة مثل String أو BuildContext دون وراثتها.",
            codeHint = "extension ContextThemeX on BuildContext {\n  ColorScheme get colors => Theme.of(this).colorScheme;\n}",
            linkedLessonId = "i4"
        ),
        StudyFlashcard(
            id = "fc_d11",
            track = DiplomaTrack.DART,
            levelId = LevelId.ADVANCED,
            category = FlashcardCategory.ASYNC_CONCURRENCY,
            frontPromptAr = "ما ترتيب التنفيذ في Event Loop في Dart بين الكود المتزامن و Microtask و Event Queue؟",
            backAnswerAr = "ينفّذ الكود المتزامن أولاً، ثم يُفرّغ كامل Microtask Queue (scheduleMicrotask)، ثم يسحب مهمة واحدة من Event Queue (Future / Timer / I/O) وهكذا.",
            codeHint = "Sync -> Microtask Queue (all) -> Event Queue (one)",
            linkedLessonId = "a3"
        ),
        StudyFlashcard(
            id = "fc_d12",
            track = DiplomaTrack.DART,
            levelId = LevelId.ADVANCED,
            category = FlashcardCategory.ASYNC_CONCURRENCY,
            frontPromptAr = "ما الفرق بين Future.wait و await المتتالي عند جلب بيانات مستقلة؟",
            backAnswerAr = "await المتتالي ينتظر انتهاء كل طلب قبل بدء التالي (أبطأ)، بينما Future.wait ينفذ الطلبات المستقلة بالتوازي فيقلل زمن الانتظار الإجمالي إلى زمن أبطأ طلب فقط.",
            codeHint = "final (profile, courses) = await (fetchProfile(), fetchCourses()).wait;",
            linkedLessonId = "a1"
        ),
        StudyFlashcard(
            id = "fc_d13",
            track = DiplomaTrack.DART,
            levelId = LevelId.ADVANCED,
            category = FlashcardCategory.ASYNC_CONCURRENCY,
            frontPromptAr = "ما الفرق بين Single-Subscription Stream و Broadcast Stream؟",
            backAnswerAr = "Single-Subscription يقبل مستمعاً واحداً فقط (مناسب لقراءة ملف أو HTTP)، بينما Broadcast Stream يسمح بعدة مستمعين متزامنين (مناسب لبث أحداث الواجهة والحالة).",
            codeHint = "final ctrl = StreamController<int>.broadcast();",
            linkedLessonId = "a2"
        ),
        StudyFlashcard(
            id = "fc_d14",
            track = DiplomaTrack.DART,
            levelId = LevelId.ADVANCED,
            category = FlashcardCategory.ASYNC_CONCURRENCY,
            frontPromptAr = "متى نلجأ إلى Isolate.run() في Dart ولماذا؟",
            backAnswerAr = "للمهام الثقيلة على المعالج (CPU-bound) مثل تحليل JSON ضخم أو التشفير أو معالجة الصور، لنقلها لمعزل مستقل بذاكرة منفصلة ومنع تجمّد الإطارات في الواجهة.",
            codeHint = "final parsed = await Isolate.run(() => jsonDecode(bigJson));",
            linkedLessonId = "a3"
        ),

        // ==================== FLUTTER (16 CARDS) ====================
        StudyFlashcard(
            id = "fc_f1",
            track = DiplomaTrack.FLUTTER,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.WIDGETS_LAYOUT,
            frontPromptAr = "ما الأشجار الثلاث التي يديرها محرك Flutter؟",
            backAnswerAr = "Widget Tree (المخطط غير القابل للتعديل)، Element Tree (الوسيط الحي الذي يحتفظ بـ State ودورة الحياة)، و RenderObject Tree (حساب القيود والرسم الفعلي عبر Impeller/Skia).",
            linkedLessonId = "fb1"
        ),
        StudyFlashcard(
            id = "fc_f2",
            track = DiplomaTrack.FLUTTER,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.WIDGETS_LAYOUT,
            frontPromptAr = "ما القاعدة الذهبية لنظام القيود والتخطيط (Layout Constraints) في Flutter؟",
            backAnswerAr = "Constraints go down (الأب يمرر القيود للابن)، Sizes go up (الابن يختار حجمه ويعيده للأب)، Parent sets position (الأب يحدد موقع الابن).",
            linkedLessonId = "fb2"
        ),
        StudyFlashcard(
            id = "fc_f3",
            track = DiplomaTrack.FLUTTER,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.WIDGETS_LAYOUT,
            frontPromptAr = "ما الفرق بين ListView العادي و ListView.builder؟",
            backAnswerAr = "ListView العادي يبني جميع عناصره في الذاكرة دفعة واحدة، بينما ListView.builder يبني العناصر الظاهرة فقط بشكل كسول (Lazy) ويعيد تدويرها أثناء التمرير.",
            codeHint = "ListView.builder(itemCount: items.length, itemBuilder: (_, i) => ...)",
            linkedLessonId = "fb3"
        ),
        StudyFlashcard(
            id = "fc_f4",
            track = DiplomaTrack.FLUTTER,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.WIDGETS_LAYOUT,
            frontPromptAr = "ما فائدة ThemeExtension في Material 3؟",
            backAnswerAr = "تتيح إضافة ألوان ومقاسات مخصصة لهوية تطبيقك (مثل ألوان النجاح والشارات) داخل ThemeData وتدعم التحويل السلس تلقائياً عبر lerp عند التبديل بين الفاتح والداكن.",
            linkedLessonId = "fb4"
        ),
        StudyFlashcard(
            id = "fc_f5",
            track = DiplomaTrack.FLUTTER,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.WIDGETS_LAYOUT,
            frontPromptAr = "متى نستخدم Dialog مقابل ModalBottomSheet مقابل SnackBar؟",
            backAnswerAr = "Dialog للقرارات الحساسة التي تتطلب تأكيداً فورياً، ModalBottomSheet للقوائم والفلاتر والنماذج القصيرة قريبة الإبهام، و SnackBar للتأكيد السريع غير المعطّل مع خيار تراجع Undo.",
            linkedLessonId = "fb5"
        ),
        StudyFlashcard(
            id = "fc_f6",
            track = DiplomaTrack.FLUTTER,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.WIDGETS_LAYOUT,
            frontPromptAr = "كيف تدمج شريط عنوان متقلص (SliverAppBar) وقائمة طويلة وشبكة في تمرير واحد سلس؟",
            backAnswerAr = "باستخدام CustomScrollView وتمرير SliverAppBar و SliverList و SliverGrid داخل قائمة slivers، مع تجنّب shrinkWrap: true المكلف.",
            codeHint = "CustomScrollView(slivers: [SliverAppBar(pinned: true), SliverList.builder(...)])",
            linkedLessonId = "fb8"
        ),
        StudyFlashcard(
            id = "fc_f7",
            track = DiplomaTrack.FLUTTER,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.STATE_ARCH,
            frontPromptAr = "كيف تقلل إعادة البناء الزائدة عند استخدام Provider و ChangeNotifier؟",
            backAnswerAr = "باستخدام Selector أو context.select لمراقبة الحقل المطلوب فقط، واستخدام context.read داخل onPressed بدلاً من watch، وتقسيم الشجرة لأجزاء صغيرة.",
            codeHint = "final count = context.select<CartStore, int>((c) => c.items.length);",
            linkedLessonId = "fi1"
        ),
        StudyFlashcard(
            id = "fc_f8",
            track = DiplomaTrack.FLUTTER,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.ASYNC_CONCURRENCY,
            frontPromptAr = "لماذا يجب عدم استدعاء دالة الشبكة مباشرة داخل خاصية future في FutureBuilder داخل build()؟",
            backAnswerAr = "لأن أي setState() يعيد تشغيل build() فينشئ Future جديداً ويعيد إرسال طلب الشبكة في كل مرة؛ الصحيح حفظ الـ Future في initState() أو داخل Controller/Notifier.",
            linkedLessonId = "fi2"
        ),
        StudyFlashcard(
            id = "fc_f9",
            track = DiplomaTrack.FLUTTER,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.PERF_RELEASE,
            frontPromptAr = "أين تخزّن الإعدادات البسيطة مقابل الرموز الحساسة مقابل البيانات العلائقية محلياً؟",
            backAnswerAr = "SharedPreferences للإعدادات البسيطة (الثيم/اللغة)، FlutterSecureStorage لرموز الجلسة Tokens المشفرة، و SQLite/Drift للبيانات الضخمة والاستعلامات المعقدة.",
            linkedLessonId = "fi3"
        ),
        StudyFlashcard(
            id = "fc_f10",
            track = DiplomaTrack.FLUTTER,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.WIDGETS_LAYOUT,
            frontPromptAr = "لماذا يُفضَّل LayoutBuilder على MediaQuery.of(context).size للتجاوب داخل المكونات؟",
            backAnswerAr = "LayoutBuilder يعطي القيود الفعلية المتاحة للمكون نفسه (دقيق في الشاشة المقسمة والنوافذ)، ولا يعيد بناء المكون عند فتح لوحة المفاتيح بعكس MediaQuery.of(context).",
            linkedLessonId = "fi4"
        ),
        StudyFlashcard(
            id = "fc_f11",
            track = DiplomaTrack.FLUTTER,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.STATE_ARCH,
            frontPromptAr = "ما ميزة AsyncValue في Riverpod مقارنةً بمتغيرات isLoading و error اليدوية؟",
            backAnswerAr = "AsyncValue توحّد الحالات الثلاث (loading, error, data) في نوع واحد آمن مع دالة when() وتمنع التضارب وتحتفظ بالبيانات السابقة أثناء التحديث.",
            codeHint = "asyncCourses.when(data: ..., loading: ..., error: (e, _) => ...)",
            linkedLessonId = "fi5"
        ),
        StudyFlashcard(
            id = "fc_f12",
            track = DiplomaTrack.FLUTTER,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.WIDGETS_LAYOUT,
            frontPromptAr = "كيف تضمن أن الواجهة تنعكس تلقائياً بشكل سليم بين العربية (RTL) والإنجليزية (LTR)؟",
            backAnswerAr = "باستخدام EdgeInsetsDirectional (start/end) و AlignmentDirectional و PositionedDirectional و Icons.AutoMirrored بدلاً من left/right الثابتة.",
            codeHint = "Padding(padding: EdgeInsetsDirectional.only(start: 16))",
            linkedLessonId = "fi6"
        ),
        StudyFlashcard(
            id = "fc_f13",
            track = DiplomaTrack.FLUTTER,
            levelId = LevelId.ADVANCED,
            category = FlashcardCategory.STATE_ARCH,
            frontPromptAr = "ما الفرق بين BlocBuilder و BlocListener و BlocConsumer؟",
            backAnswerAr = "BlocBuilder لإعادة بناء الواجهة، BlocListener للتأثيرات الجانبية مرة واحدة كـ SnackBar والتنقل، و BlocConsumer يجمع بينهما في عنصر واحد.",
            linkedLessonId = "fa1"
        ),
        StudyFlashcard(
            id = "fc_f14",
            track = DiplomaTrack.FLUTTER,
            levelId = LevelId.ADVANCED,
            category = FlashcardCategory.PERF_RELEASE,
            frontPromptAr = "كيف تحقّق حركة 120fps سلسة في AnimationController و CustomPainter؟",
            backAnswerAr = "مرّر العناصر الثابتة في معامل child داخل AnimatedBuilder، ومرّر الـ Animation إلى super(repaint: anim) في CustomPainter، واعزل العنصر المتحرك داخل RepaintBoundary.",
            linkedLessonId = "fa5"
        ),
        StudyFlashcard(
            id = "fc_f15",
            track = DiplomaTrack.FLUTTER,
            levelId = LevelId.ADVANCED,
            category = FlashcardCategory.PERF_RELEASE,
            frontPromptAr = "متى نستخدم MethodChannel مقابل EventChannel في Flutter؟",
            backAnswerAr = "MethodChannel للطلبات الفردية (طلب/استجابة مثل قراءة مستوى البطارية)، بينما EventChannel لتدفق الأحداث المستمر (Stream مثل تغيرات الحساسات وحالة الاتصال).",
            linkedLessonId = "fa6"
        ),
        StudyFlashcard(
            id = "fc_f16",
            track = DiplomaTrack.FLUTTER,
            levelId = LevelId.ADVANCED,
            category = FlashcardCategory.PERF_RELEASE,
            frontPromptAr = "ما أهم خيارات بناء إصدار الإنتاج الآمن في Flutter؟",
            backAnswerAr = "استخدام --release مع --obfuscate و --split-debug-info لحفظ خرائط الأعطال، وحقن إعدادات البيئة عبر --dart-define-from-file دون تضمين أسرار الخادم في التطبيق.",
            codeHint = "flutter build appbundle --release --obfuscate --split-debug-info=build/symbols",
            linkedLessonId = "fa8"
        )
    ) + MultiTrackFlashcards.allCards

    fun cardsForTrack(track: DiplomaTrack): List<StudyFlashcard> =
        allCards.filter { it.track == track }

    fun findById(id: String): StudyFlashcard? = allCards.firstOrNull { it.id == id }
}
