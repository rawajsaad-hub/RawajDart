package com.example.data.curriculum

enum class CheatSheetCategory(val id: String, val labelAr: String) {
    LAYOUT("layout", "التخطيط والترتيب"),
    MATERIAL_UI("material_ui", "واجهات Material 3"),
    LISTS_SCROLL("lists_scroll", "القوائم والتمرير"),
    STATE_ASYNC("state_async", "الحالة والتزامن"),
    ANIMATION_NAV("animation_nav", "الحركة والتنقل"),
    PERF_PATTERNS("perf_patterns", "الأداء وأنماط سريعة")
}

data class FlutterWidgetCheatItem(
    val id: String,
    val name: String,
    val category: CheatSheetCategory,
    val summaryAr: String,
    val whenToUseAr: String,
    val proTipAr: String,
    val keyProperties: List<String>,
    val codeSnippet: String,
    val linkedLessonId: String? = null
)

object FlutterCheatSheetCatalog {

    val allItems: List<FlutterWidgetCheatItem> = listOf(
        // ==================== 1. LAYOUT (5 ITEMS) ====================
        FlutterWidgetCheatItem(
            id = "wcs_1",
            name = "Row & Column",
            category = CheatSheetCategory.LAYOUT,
            summaryAr = "ترتيب العناصر أفقياً (Row) أو عمودياً (Column) مع تحكم كامل بالمحاذاة والمسافات.",
            whenToUseAr = "العمود الفقري لمعظم شاشات Flutter عند صف عناصر متجاورة أو متراصة عمودياً.",
            proTipAr = "تجنب وضع ListView مباشرة داخل Column بدون Expanded لأن Column يمنح قيوداً غير محدودة فيؤدي لخطأ Overflow.",
            keyProperties = listOf("mainAxisAlignment", "crossAxisAlignment", "mainAxisSize", "spacing"),
            codeSnippet = """
Column(
  mainAxisSize: MainAxisSize.min,
  crossAxisAlignment: CrossAxisAlignment.stretch,
  spacing: 12,
  children: const [
    Text('عنوان البطاقة'),
    Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      children: [Text('السعر'), Text('120 ر.س')],
    ),
  ],
)
            """.trimIndent(),
            linkedLessonId = "fb2"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_2",
            name = "Expanded & Flexible",
            category = CheatSheetCategory.LAYOUT,
            summaryAr = "تقسيم المساحة المتبقية داخل Row أو Column بنسبة مرنة (flex) لمنع تجاوز الشاشة.",
            whenToUseAr = "عندما تريد أن يتمدد نص طويل أو زر ليملأ المساحة المتاحة دون حدوث Overflow.",
            proTipAr = "Expanded = Flexible(fit: FlexFit.tight)؛ يجبر الابن على ملء كامل الحصة، بينما Flexible(fit: FlexFit.loose) يسمح له أن يكون أصغر.",
            keyProperties = listOf("flex", "fit (FlexFit.loose / tight)", "child"),
            codeSnippet = """
Row(
  children: [
    const Icon(Icons.book),
    const SizedBox(width: 8),
    Expanded(
      flex: 2,
      child: Text(
        'عنوان درس طويل جداً يتقلص تلقائياً',
        overflow: TextOverflow.ellipsis,
      ),
    ),
  ],
)
            """.trimIndent(),
            linkedLessonId = "fb2"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_3",
            name = "Stack & Positioned",
            category = CheatSheetCategory.LAYOUT,
            summaryAr = "تراكب عدة Widgets فوق بعضها البعض مع تثبيت العناصر بدقة عند الزوايا أو الحواف.",
            whenToUseAr = "وضع شارة إشعارات فوق أيقونة، نص فوق صورة بخلفية متدرجة، أو زر عائم مخصص.",
            proTipAr = "استخدم PositionedDirectional (start / end) بدلاً من left / right ليدعم تطبيقك اللغة العربية RTL تلقائياً.",
            keyProperties = listOf("alignment", "fit", "clipBehavior", "PositionedDirectional"),
            codeSnippet = """
Stack(
  clipBehavior: Clip.none,
  children: [
    const CircleAvatar(radius: 28, child: Icon(Icons.person)),
    PositionedDirectional(
      end: -2,
      top: -2,
      child: Badge.count(count: 3),
    ),
  ],
)
            """.trimIndent(),
            linkedLessonId = "fb2"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_4",
            name = "Wrap & LayoutBuilder",
            category = CheatSheetCategory.LAYOUT,
            summaryAr = "Wrap يلتف تلقائياً لسطر جديد عند امتلاء العرض، و LayoutBuilder يقرأ أبعاد الحاوية للتجاوب.",
            whenToUseAr = "عرض وسوم (Chips) متعددة بدون Overflow، أو تبديل التصميم بين الهاتف والتابلت حسب المساحة المتاحة.",
            proTipAr = "فضّل LayoutBuilder على MediaQuery.sizeOf عند بناء مكونات قابلة لإعادة الاستخدام داخل نوافذ مقسمة.",
            keyProperties = listOf("spacing", "runSpacing", "constraints.maxWidth"),
            codeSnippet = """
LayoutBuilder(
  builder: (context, constraints) {
    final isWide = constraints.maxWidth >= 600;
    return Wrap(
      spacing: 8,
      runSpacing: 8,
      children: tags.map((t) => Chip(label: Text(t))).toList(),
    );
  },
)
            """.trimIndent(),
            linkedLessonId = "fi4"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_5",
            name = "CustomScrollView & Slivers",
            category = CheatSheetCategory.LAYOUT,
            summaryAr = "دمج شريط علوي متقلص وقوائم وشبكات متعددة داخل مساحة تمرير واحدة فائقة السلاسة.",
            whenToUseAr = "شاشات المتاجر، ملفات المستخدمين، أو الصفحات التي تجمع SliverAppBar مع قائمة وشبكة.",
            proTipAr = "استخدم SliverToBoxAdapter لتغليف أي Widget عادي، و SliverList.builder للأداء الكسول.",
            keyProperties = listOf("slivers", "SliverAppBar", "SliverList.builder", "SliverGrid"),
            codeSnippet = """
CustomScrollView(
  slivers: [
    const SliverAppBar(
      pinned: true,
      expandedHeight: 180,
      flexibleSpace: FlexibleSpaceBar(title: Text('الدبلوم')),
    ),
    SliverList.builder(
      itemCount: items.length,
      itemBuilder: (context, i) => ListTile(title: Text(items[i])),
    ),
  ],
)
            """.trimIndent(),
            linkedLessonId = "fb8"
        ),

        // ==================== 2. MATERIAL 3 UI (5 ITEMS) ====================
        FlutterWidgetCheatItem(
            id = "wcs_6",
            name = "Scaffold & NavigationBar",
            category = CheatSheetCategory.MATERIAL_UI,
            summaryAr = "الهيكل القياسي لشاشات Material 3 يجمع TopBar والتنقل السفلي والزر العائم والـ SnackBar.",
            whenToUseAr = "كل شاشة رئيسية تحتوي على تنقل بين 3 إلى 5 أقسام رئيسية.",
            proTipAr = "على الشاشات العريضة (>= 600dp) استبدل NavigationBar بـ NavigationRail لتجربة تابلت أصلية.",
            keyProperties = listOf("appBar", "body", "bottomNavigationBar", "floatingActionButton"),
            codeSnippet = """
Scaffold(
  appBar: AppBar(title: const Text('الأكاديمية')),
  body: SafeArea(child: pages[index]),
  bottomNavigationBar: NavigationBar(
    selectedIndex: index,
    onDestinationSelected: (i) => setState(() => index = i),
    destinations: const [
      NavigationDestination(icon: Icon(Icons.school), label: 'الدروس'),
      NavigationDestination(icon: Icon(Icons.person), label: 'حسابي'),
    ],
  ),
)
            """.trimIndent(),
            linkedLessonId = "fb4"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_7",
            name = "FilledButton / OutlinedButton / Card",
            category = CheatSheetCategory.MATERIAL_UI,
            summaryAr = "تدرج واضح للأزرار والبطاقات وفق نظام Material 3: زر أساسي ممتلئ، ثانوي محدد، وبطاقات منظمة.",
            whenToUseAr = "إبراز الإجراء الأساسي الوحيد في الشاشة بـ FilledButton والأزرار المساندة بـ FilledButton.tonal أو OutlinedButton.",
            proTipAr = "احرص ألا يقل حجم أي زر أو أيقونة تفاعلية عن 48x48dp لضمان سهولة اللمس وإمكانية الوصول.",
            keyProperties = listOf("FilledButton.icon", "FilledButton.tonal", "Card.outlined", "styleFrom"),
            codeSnippet = """
Card.outlined(
  child: Padding(
    padding: const EdgeInsets.all(16),
    child: Column(
      children: [
        FilledButton.icon(
          onPressed: onStart,
          icon: const Icon(Icons.play_arrow),
          label: const Text('ابدأ الدرس'),
        ),
      ],
    ),
  ),
)
            """.trimIndent(),
            linkedLessonId = "fb4"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_8",
            name = "TextFormField & Form Validation",
            category = CheatSheetCategory.MATERIAL_UI,
            summaryAr = "حقول إدخال مدمجة مع التحقق الفوري من المدخلات ورسائل الخطأ وأيقونات التوضيح.",
            whenToUseAr = "نماذج التسجيل، تسجيل الدخول، البحث، وإرسال البيانات.",
            proTipAr = "تذكر دائماً استدعاء controller.dispose() داخل دالة dispose() في State لمنع تسرب الذاكرة.",
            keyProperties = listOf("controller", "validator", "autovalidateMode", "InputDecoration"),
            codeSnippet = """
Form(
  key: _formKey,
  child: TextFormField(
    controller: _emailCtrl,
    keyboardType: TextInputType.emailAddress,
    decoration: const InputDecoration(
      labelText: 'البريد الإلكتروني',
      border: OutlineInputBorder(),
    ),
    validator: (v) => (v == null || !v.contains('@')) ? 'بريد غير صالح' : null,
  ),
)
            """.trimIndent(),
            linkedLessonId = "fb5"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_9",
            name = "showModalBottomSheet & AlertDialog",
            category = CheatSheetCategory.MATERIAL_UI,
            summaryAr = "عرض خيارات سريعة أو نوافذ تأكيد أنيقة فوق الشاشة الحالية دون فقدان السياق.",
            whenToUseAr = "مرشحات البحث، قوائم الإجراءات السريعة (BottomSheet)، وتأكيد الحذف أو الخروج (AlertDialog).",
            proTipAr = "مرر isScrollControlled: true و showDragHandle: true في showModalBottomSheet ليتكيف مع لوحة المفاتيح بأناقة.",
            keyProperties = listOf("isScrollControlled", "showDragHandle", "useSafeArea", "Navigator.pop"),
            codeSnippet = """
showModalBottomSheet<void>(
  context: context,
  isScrollControlled: true,
  showDragHandle: true,
  useSafeArea: true,
  builder: (ctx) => Padding(
    padding: const EdgeInsets.all(20),
    child: FilledButton(
      onPressed: () => Navigator.pop(ctx),
      child: const Text('تطبيق الفلتر'),
    ),
  ),
);
            """.trimIndent(),
            linkedLessonId = "fb5"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_10",
            name = "ThemeData & ColorScheme.fromSeed",
            category = CheatSheetCategory.MATERIAL_UI,
            summaryAr = "توليد نظام ألوان Material 3 متناغم للوضعين الفاتح والداكن من لون أساسي واحد مع ThemeExtension.",
            whenToUseAr = "توحيد الهوية البصرية في كامل التطبيق وتجنب تكرار ألوان Hex داخل الـ Widgets.",
            proTipAr = "اقرأ الألوان دائماً عبر Theme.of(context).colorScheme بدلاً من ألوان ثابتة ليعمل الوضع الداكن تلقائياً.",
            keyProperties = listOf("colorScheme", "useMaterial3", "extensions", "Theme.of(context)"),
            codeSnippet = """
ThemeData(
  useMaterial3: true,
  colorScheme: ColorScheme.fromSeed(
    seedColor: const Color(0xFF5B1B6E),
    brightness: Brightness.light,
  ),
)
            """.trimIndent(),
            linkedLessonId = "fb4"
        ),

        // ==================== 3. LISTS & SCROLL (4 ITEMS) ====================
        FlutterWidgetCheatItem(
            id = "wcs_11",
            name = "ListView.builder & separated",
            category = CheatSheetCategory.LISTS_SCROLL,
            summaryAr = "بناء قوائم طويلة بشكل كسول (Lazy) يستهلك ذاكرة ثابتة ويعرض فقط العناصر المرئية.",
            whenToUseAr = "أي قائمة ديناميكية تحتوي على أكثر من 10 عناصر أو قادمة من API / قاعدة بيانات.",
            proTipAr = "أضف itemExtent إذا كان ارتفاع العناصر ثابتاً لتسريع حساب التمرير والقفز (jumpTo) بشكل كبير.",
            keyProperties = listOf("itemCount", "itemBuilder", "separatorBuilder", "padding"),
            codeSnippet = """
ListView.separated(
  padding: const EdgeInsets.all(16),
  itemCount: lessons.length,
  separatorBuilder: (_, __) => const SizedBox(height: 10),
  itemBuilder: (context, index) {
    final lesson = lessons[index];
    return ListTile(title: Text(lesson.title));
  },
)
            """.trimIndent(),
            linkedLessonId = "fb3"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_12",
            name = "GridView.builder",
            category = CheatSheetCategory.LISTS_SCROLL,
            summaryAr = "عرض العناصر في شبكة متعددة الأعمدة بكفاءة عالية وتكيف تلقائي مع عرض الشاشة.",
            whenToUseAr = "معارض المنتجات، بطاقات الدورات، والشبكات البصرية للصور.",
            proTipAr = "استخدم SliverGridDelegateWithMaxCrossAxisExtent ليتغير عدد الأعمدة تلقائياً بين الهاتف والتابلت.",
            keyProperties = listOf("gridDelegate", "maxCrossAxisExtent", "childAspectRatio", "crossAxisSpacing"),
            codeSnippet = """
GridView.builder(
  gridDelegate: const SliverGridDelegateWithMaxCrossAxisExtent(
    maxCrossAxisExtent: 220,
    mainAxisSpacing: 12,
    crossAxisSpacing: 12,
    childAspectRatio: 0.85,
  ),
  itemCount: products.length,
  itemBuilder: (_, i) => ProductCard(products[i]),
)
            """.trimIndent(),
            linkedLessonId = "fb3"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_13",
            name = "RefreshIndicator & ScrollController",
            category = CheatSheetCategory.LISTS_SCROLL,
            summaryAr = "دعم السحب للتحديث (Pull-to-Refresh) ومراقبة موضع التمرير للتحميل التدريجي (Pagination).",
            whenToUseAr = "تحديث خلاصات البيانات من السيرفر وتحميل الصفحة التالية تلقائياً قرب نهاية القائمة.",
            proTipAr = "تأكد أن دالة onRefresh تعيد Future<void> وتخلص من ScrollController في dispose().",
            keyProperties = listOf("onRefresh", "controller.position.pixels", "maxScrollExtent"),
            codeSnippet = """
RefreshIndicator(
  onRefresh: () async => await fetchLatest(),
  child: ListView.builder(
    controller: _scrollController,
    physics: const AlwaysScrollableScrollPhysics(),
    itemCount: items.length,
    itemBuilder: (_, i) => Text(items[i]),
  ),
)
            """.trimIndent(),
            linkedLessonId = "fi2"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_14",
            name = "InkWell & Dismissible",
            category = CheatSheetCategory.LISTS_SCROLL,
            summaryAr = "InkWell يضيف تأثير التموج المادي عند اللمس، و Dismissible يتيح السحب للحذف أو الأرشفة.",
            whenToUseAr = "بطاقات قابلة للنقر مع استجابة بصرية، وقوائم مهام أو إشعارات تدعم السحب للإزالة.",
            proTipAr = "مرر ValueKey فريد لكل عنصر في Dismissible وضع borderRadius داخل InkWell ليتطابق التموج مع حواف البطاقة.",
            keyProperties = listOf("onTap", "borderRadius", "key (ValueKey)", "onDismissed"),
            codeSnippet = """
Dismissible(
  key: ValueKey(task.id),
  direction: DismissDirection.endToStart,
  onDismissed: (_) => onDelete(task.id),
  background: Container(color: Colors.red),
  child: InkWell(
    borderRadius: BorderRadius.circular(12),
    onTap: () => onOpen(task),
    child: ListTile(title: Text(task.title)),
  ),
)
            """.trimIndent(),
            linkedLessonId = "fb7"
        ),

        // ==================== 4. STATE & ASYNC (4 ITEMS) ====================
        FlutterWidgetCheatItem(
            id = "wcs_15",
            name = "ValueListenableBuilder",
            category = CheatSheetCategory.STATE_ASYNC,
            summaryAr = "إعادة بناء جزء صغير محدد فقط من الشجرة عند تغير ValueNotifier دون استدعاء setState للشاشة كاملة.",
            whenToUseAr = "حالات محلية بسيطة مثل عداد، حالة تحميل زر، أو شريط تقدم يتحدث بكثرة.",
            proTipAr = "مرر الجزء الثابت داخل معامل child حتى لا يُعاد بناؤه عند كل تغير في القيمة.",
            keyProperties = listOf("valueListenable", "builder(ctx, value, child)", "child"),
            codeSnippet = """
final counter = ValueNotifier<int>(0);

ValueListenableBuilder<int>(
  valueListenable: counter,
  builder: (context, value, child) {
    return Text('العدد: ${'$'}value');
  },
)
            """.trimIndent(),
            linkedLessonId = "fi1"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_16",
            name = "FutureBuilder & StreamBuilder",
            category = CheatSheetCategory.STATE_ASYNC,
            summaryAr = "بناء واجهة تفاعلية تلقائياً حسب حالة Future (تحميل/بيانات/خطأ) أو تدفق Stream مستمر.",
            whenToUseAr = "عرض استجابة طلب شبكة واحد (FutureBuilder) أو استماع لحظي لتغييرات Firestore/WebSocket (StreamBuilder).",
            proTipAr = "لا تنشئ الـ Future أو الـ Stream داخل build() مباشرة حتى لا يعاد تنفيذ الطلب عند كل إعادة بناء؛ احفظه في initState أو Provider.",
            keyProperties = listOf("future / stream", "snapshot.connectionState", "snapshot.hasError", "snapshot.data"),
            codeSnippet = """
StreamBuilder<int>(
  stream: liveCountStream,
  builder: (context, snapshot) {
    if (snapshot.hasError) return const Text('حدث خطأ');
    if (!snapshot.hasData) return const CircularProgressIndicator();
    return Text('المتصلون الآن: ${'$'}{snapshot.data}');
  },
)
            """.trimIndent(),
            linkedLessonId = "fi2"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_17",
            name = "Riverpod (ConsumerWidget & ref)",
            category = CheatSheetCategory.STATE_ASYNC,
            summaryAr = "إدارة حالة حديثة آمنة وقت الترجمة بدون الاعتماد على BuildContext مع معالجة سلسة لـ AsyncValue.",
            whenToUseAr = "تطبيقات متوسطة وكبيرة تحتاج حقن اعتماديات نظيف وحالة غير متزامنة قابلة للاختبار.",
            proTipAr = "استخدم ref.watch داخل build، و ref.read داخل onPressed، و ref.listen لإظهار SnackBar أو التنقل.",
            keyProperties = listOf("ref.watch", "ref.read", "ref.listen", "AsyncValue.when"),
            codeSnippet = """
class ProfileView extends ConsumerWidget {
  const ProfileView({super.key});
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final asyncUser = ref.watch(userProvider);
    return asyncUser.when(
      data: (u) => Text(u.name),
      loading: () => const CircularProgressIndicator(),
      error: (e, _) => Text('خطأ: ${'$'}e'),
    );
  }
}
            """.trimIndent(),
            linkedLessonId = "fi5"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_18",
            name = "BLoC / Cubit (BlocConsumer)",
            category = CheatSheetCategory.STATE_ASYNC,
            summaryAr = "فصل صارم لمنطق الأعمال عبر Cubit/BLoC وحالات sealed مع بناء الواجهة والاستماع للتأثيرات الجانبية.",
            whenToUseAr = "الفرق الكبيرة والتطبيقات المؤسسية التي تتطلب تتبعاً واضحاً لكل انتقال حالة واختبارات وحدة دقيقة.",
            proTipAr = "استخدم buildWhen و listenWhen لتقليل عمليات إعادة البناء غير الضرورية عند تحديث حقول غير مرتبطة بالواجهة.",
            keyProperties = listOf("BlocBuilder", "BlocListener", "BlocConsumer", "buildWhen"),
            codeSnippet = """
BlocConsumer<AuthCubit, AuthState>(
  listener: (context, state) {
    if (state is AuthError) {
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(state.msg)));
    }
  },
  builder: (context, state) => switch (state) {
    AuthLoading() => const CircularProgressIndicator(),
    AuthSignedIn(:final user) => Text('مرحباً ${'$'}{user.name}'),
    _ => const Text('سجّل الدخول'),
  },
)
            """.trimIndent(),
            linkedLessonId = "fa1"
        ),

        // ==================== 5. ANIMATION & NAVIGATION (3 ITEMS) ====================
        FlutterWidgetCheatItem(
            id = "wcs_19",
            name = "AnimatedContainer & AnimatedSwitcher",
            category = CheatSheetCategory.ANIMATION_NAV,
            summaryAr = "حركات ضمنية (Implicit Animations) فورية بمجرد تغيير القيم أو تبديل الـ Widget بدون Controller.",
            whenToUseAr = "تغيير لون أو حجم بطاقة، أو التبديل الناعم بين حالة تحميل ومحتوى أو رقم عداد.",
            proTipAr = "في AnimatedSwitcher يجب إعطاء كل حالة جديدة ValueKey مختلف حتى يدرك Flutter وجود عنصر جديد ويحركه.",
            keyProperties = listOf("duration", "curve", "transitionBuilder", "ValueKey"),
            codeSnippet = """
AnimatedSwitcher(
  duration: const Duration(milliseconds: 280),
  child: Text(
    '${'$'}count',
    key: ValueKey<int>(count),
    style: Theme.of(context).textTheme.headlineMedium,
  ),
)
            """.trimIndent(),
            linkedLessonId = "fa2"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_20",
            name = "Hero & AnimationController",
            category = CheatSheetCategory.ANIMATION_NAV,
            summaryAr = "Hero يحلق بعنصر مشترك بين شاشتين بسلاسة، و AnimationController يمنح تحكماً كاملاً بالتوقيت والتكرار.",
            whenToUseAr = "الانتقال من بطاقة منتج/درس إلى صفحة التفاصيل (Hero)، أو حركات مخصصة ومتسلسلة.",
            proTipAr = "استخدم SingleTickerProviderStateMixin مع AnimationController واستدعِ controller.dispose() دائماً.",
            keyProperties = listOf("tag", "vsync", "CurvedAnimation", "AnimatedBuilder"),
            codeSnippet = """
Hero(
  tag: 'course_${'$'}{course.id}',
  child: ClipRRect(
    borderRadius: BorderRadius.circular(16),
    child: Image.network(course.coverUrl, fit: BoxFit.cover),
  ),
)
            """.trimIndent(),
            linkedLessonId = "fa2"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_21",
            name = "GoRouter (Declarative Routing)",
            category = CheatSheetCategory.ANIMATION_NAV,
            summaryAr = "نظام تنقل تصريحي يدعم الروابط العميقة (Deep Links)، مسارات الويب، وإعادة التوجيه المحمية (redirect).",
            whenToUseAr = "أي تطبيق متعدد الشاشات يحتاج حماية مسارات تسجيل الدخول أو فتح روابط خارجية مباشرة.",
            proTipAr = "استخدم context.go('/path') للاستبدال الكامل للمسار، و context.push('/details/5') لإضافة شاشة فوق المكدس.",
            keyProperties = listOf("routes", "redirect", "pathParameters", "context.go / push"),
            codeSnippet = """
final router = GoRouter(
  routes: [
    GoRoute(
      path: '/lesson/:id',
      builder: (context, state) {
        final id = state.pathParameters['id']!;
        return LessonPage(lessonId: id);
      },
    ),
  ],
);
            """.trimIndent(),
            linkedLessonId = "fi4"
        ),

        // ==================== 6. PERF & PATTERNS (3 ITEMS) ====================
        FlutterWidgetCheatItem(
            id = "wcs_22",
            name = "const & RepaintBoundary",
            category = CheatSheetCategory.PERF_PATTERNS,
            summaryAr = "const يمنع إعادة بناء العناصر الثابتة، و RepaintBoundary يعزل طبقة الرسم الثقيلة لرفع الإطارات إلى 120fps.",
            whenToUseAr = "الـ Widgets الثابتة دائماً (const)، والرسوم المتحركة المستمرة أو الخرائط أو CustomPainter (RepaintBoundary).",
            proTipAr = "تجنب الإفراط في RepaintBoundary لأن كل طبقة معزولة تستهلك ذاكرة GPU إضافية؛ قِس أولاً عبر Flutter DevTools.",
            keyProperties = listOf("const constructor", "RepaintBoundary", "child"),
            codeSnippet = """
RepaintBoundary(
  child: CustomPaint(
    painter: LiveChartPainter(points),
    child: const SizedBox(height: 180, width: double.infinity),
  ),
)
            """.trimIndent(),
            linkedLessonId = "fa3"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_23",
            name = "CustomPainter & Canvas",
            category = CheatSheetCategory.PERF_PATTERNS,
            summaryAr = "رسم أشكال هندسية ومخططات بيانية ومنحنيات مخصصة مباشرة على Canvas بأعلى أداء.",
            whenToUseAr = "مخططات التقدم الدائرية، الرسوم البيانية، الخلفيات المتموجة، أو لوحات التوقيع.",
            proTipAr = "اجعل shouldRepaint يعيد true فقط عند تغير البيانات المؤثرة فعلياً في الرسم لتفادي إعادة الرسم في كل إطار.",
            keyProperties = listOf("paint(Canvas, Size)", "shouldRepaint", "Paint", "Path"),
            codeSnippet = """
class RingPainter extends CustomPainter {
  const RingPainter(this.progress);
  final double progress;

  @override
  void paint(Canvas canvas, Size size) {
    final paint = Paint()
      ..color = const Color(0xFF00B4D8)
      ..strokeWidth = 8
      ..style = PaintingStyle.stroke;
    canvas.drawArc(Offset.zero & size, -1.57, 6.28 * progress, false, paint);
  }

  @override
  bool shouldRepaint(RingPainter old) => old.progress != progress;
}
            """.trimIndent(),
            linkedLessonId = "fa5"
        ),
        FlutterWidgetCheatItem(
            id = "wcs_24",
            name = "RTL, Semantics & EdgeInsetsDirectional",
            category = CheatSheetCategory.PERF_PATTERNS,
            summaryAr = "بناء واجهات عربية أصلية تدعم الانعكاس التلقائي RTL وقارئات الشاشة (TalkBack / VoiceOver).",
            whenToUseAr = "كل تطبيق يستهدف المستخدم العربي أو متعدد اللغات مع الالتزام بمعايير الوصول العالمية.",
            proTipAr = "استبدل EdgeInsets.only(left/right) بـ EdgeInsetsDirectional.only(start/end) و AlignmentDirectional.",
            keyProperties = listOf("EdgeInsetsDirectional", "AlignmentDirectional", "Semantics", "Directionality"),
            codeSnippet = """
Semantics(
  button: true,
  label: 'بدء المراجعة اليومية',
  child: Padding(
    padding: const EdgeInsetsDirectional.only(start: 16, end: 12),
    child: const Icon(Icons.play_circle),
  ),
)
            """.trimIndent(),
            linkedLessonId = "fi6"
        )
    )

    fun findById(id: String): FlutterWidgetCheatItem? =
        allItems.firstOrNull { it.id == id }

    fun filter(
        query: String,
        category: CheatSheetCategory? = null,
        onlyBookmarked: Boolean = false,
        bookmarkedIds: Set<String> = emptySet()
    ): List<FlutterWidgetCheatItem> {
        val normQuery = CurriculumSearchEngine.normalizeForSearch(query)
        val tokens = if (normQuery.isBlank()) emptyList() else normQuery.split(Regex("\\s+")).filter { it.isNotBlank() }

        return allItems.filter { item ->
            val matchesCat = category == null || item.category == category
            val matchesBookmark = !onlyBookmarked || item.id in bookmarkedIds
            if (!matchesCat || !matchesBookmark) return@filter false
            if (tokens.isEmpty()) return@filter true

            val haystack = CurriculumSearchEngine.normalizeForSearch(
                "${item.name} ${item.category.labelAr} ${item.summaryAr} ${item.whenToUseAr} ${item.proTipAr} ${item.keyProperties.joinToString(" ")} ${item.codeSnippet}"
            )
            tokens.all { it in haystack }
        }
    }
}
