package com.example.data.curriculum

val flutterBeginnerLessonsList = listOf(
    DartLesson(
        id = "fb1",
        levelId = LevelId.BEGINNER,
        orderInLevel = 1,
        title = "معمارية Flutter والأشجار الثلاث (Widget, Element & RenderObject)",
        subtitle = "فهم محرك Flutter والفرق العميق بين StatelessWidget و StatefulWidget ودورة الحياة",
        durationMinutes = 24,
        coreConcept = "في Flutter كل عنصر تراه على الشاشة — من النص والزر وحتى التخطيط واللون — هو Widget غير قابل للتعديل (Immutable). يدير المحرك ثلاث أشجار متزامنة: Widget Tree (المخطط)، Element Tree (الوسيط الحي ودورة الحياة)، و RenderObject Tree (الحساب والرسم الفعلي على الشاشة عبر Impeller/Skia).",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "كيف تعمل الأشجار الثلاث معاً لسرعة 120 إطاراً؟",
                explanation = "عند استدعاء setState() لا يعيد Flutter تدمير عناصر الشاشة بالكامل؛ بل ينشئ Widget جديداً خفيفاً ويقارن نوعه ومفتاحه (runtimeType و Key) مع الـ Element الموجود، فإذا تطابقا يحدّث خصائص RenderObject مباشرة دون إعادة التخصيص من الصفر.",
                tip = "فهم الفرق بين Widget و Element هو المفتاح الذهبي لفهم سبب أهمية const و Key في الأداء."
            ),
            DeepDiveSection(
                title = "تشريح تطبيق Material 3 الأساسي",
                explanation = "تبدأ نقطة الدخول بدالة main() التي تستدعي runApp(const MyApp()). يوفّر MaterialApp نظام التصميم والتوجيه والثيم والترجمة، بينما يبني Scaffold هيكل الشاشة القياسي من AppBar و body و FloatingActionButton و NavigationBar.",
                tip = "أضف debugShowCheckedModeBanner: false داخل MaterialApp وفعّل useMaterial3: true."
            ),
            DeepDiveSection(
                title = "الفرق العملي بين StatelessWidget و StatefulWidget",
                explanation = "يمتلك StatelessWidget حقولاً نهائية (final) فقط ولا يملك حالة داخلية متغيرة. أما StatefulWidget فيرتبط بكائن State<T> منفصل يحتفظ بالمتغيرات المتغيرة عبر عمليات إعادة البناء ويُعلم المحرك بالتغيير عبر setState(() { ... }).",
                tip = "لا تضع العمليات الثقيلة أو استدعاءات الشبكة داخل build() لأنها قد تُستدعى عشرات المرات في الثانية."
            ),
            DeepDiveSection(
                title = "دورة حياة StatefulWidget خطوة بخطوة",
                explanation = "تبدأ بـ createState() ثم initState() (مرة واحدة لتهيئة Controllers)، يليها didChangeDependencies() (عند تغير InheritedWidget مثل Theme)، ثم build() عند كل تحديث، و didUpdateWidget() عند تغير خصائص الأب، وأخيراً dispose() لتحرير الموارد ومنع تسرب الذاكرة.",
                tip = "تذكّر دائماً فحص if (!mounted) return; قبل استدعاء setState بعد أي عملية await."
            ),
            DeepDiveSection(
                title = "أهمية المفاتيح (Keys) و BuildContext",
                explanation = "يمثّل BuildContext موقع الـ Element الحالي في الشجرة ويُستخدم للوصول لأقرب Theme أو Navigator أو MediaQuery. أما ValueKey و ObjectKey فتحفظ حالة العناصر عند إعادة ترتيب أو حذف عناصر من قائمة ديناميكية.",
                tip = "مرر دائماً super.key في منشئ كل Widget مخصص تبنيه لتسهيل مطابقة العناصر والاختبارات."
            )
        ),
        codeExample = """
import 'package:flutter/material.dart';

void main() => runApp(const RawajFlutterApp());

class RawajFlutterApp extends StatelessWidget {
  const RawajFlutterApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      theme: ThemeData(useMaterial3: true, colorSchemeSeed: Colors.deepPurple),
      home: const CounterScreen(),
    );
  }
}

class CounterScreen extends StatefulWidget {
  const CounterScreen({super.key});
  @override
  State<CounterScreen> createState() => _CounterScreenState();
}

class _CounterScreenState extends State<CounterScreen> {
  int _count = 0;

  @override
  void initState() {
    super.initState();
    debugPrint('تمت تهيئة شاشة العداد بنجاح');
  }

  @override
  Widget build(BuildContext context) {
    final textTheme = Theme.of(context).textTheme;
    return Scaffold(
      appBar: AppBar(title: const Text('عداد Flutter التفاعلي')),
      body: Center(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text('العدد الحالي: ${'$'}_count', style: textTheme.headlineMedium),
            const SizedBox(height: 12),
            FilledButton.tonal(
              onPressed: () => setState(() => _count = 0),
              child: const Text('إعادة التصفير'),
            ),
          ],
        ),
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: () => setState(() => _count++),
        child: const Icon(Icons.add),
      ),
    );
  }
}
""".trimIndent(),
        expectedOutput = "شاشة Material 3 تعرض العداد (العدد الحالي: 0) مع زر زيادة وزر إعادة تصفير فوري عبر setState.",
        quiz = LessonQuiz(
            question = "أي دالة نستخدمها داخل StatefulWidget لإخبار Flutter بإعادة رسم الواجهة بعد تعديل متغير؟",
            options = listOf("rebuild()", "setState()", "refreshUI()", "notifyWidget()"),
            correctIndex = 1,
            explanationAr = "استدعاء setState(() { ... }) يُعلم عنصر Element بأن الحالة تغيرت ويجدول إعادة تشغيل build()."
        ),
        resourceLinks = listOf(
            LessonResourceLink(
                title = "وثائق Flutter الرسمية: معمارية الـ Widgets",
                description = "مرجع شامل لشرح الأشجار الثلاث ودورة حياة الـ Widgets",
                url = "https://docs.flutter.dev/ui/widgets-intro",
                category = "مرجع رسمي"
            )
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fb2",
        levelId = LevelId.BEGINNER,
        orderInLevel = 2,
        title = "التخطيطات والتموضع المتقدم (Row, Column, Stack, Wrap & Expanded)",
        subtitle = "إتقان قاعدة القيود في Flutter وتصميم واجهات خالية من أخطاء Overflow",
        durationMinutes = 25,
        coreConcept = "يخضع كل تخطيط في Flutter لقاعدة ذهبية واحدة: «القيود تتجه للأسفل (Constraints go down)، الأحجام تتجه للأعلى (Sizes go up)، والأب يحدد الموضع (Parent sets position)». نجمع بين Column و Row و Wrap و Stack مع Expanded و Flexible لبناء واجهات مرنة على كل المقاسات.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "فهم BoxConstraints ولماذا تظهر أخطاء RenderFlex Overflow",
                explanation = "يمرر الأب قيوداً (minWidth, maxWidth, minHeight, maxHeight) للابن. عندما تضع نصاً طويلاً داخل Row دون تقييد عرضه، يحاول النص التمدد خارج حدود الشاشة فيظهر شريط التحذير الأصفر والأسود.",
                tip = "تغليف النص بـ Expanded مع maxLines و TextOverflow.ellipsis يحل 90% من أخطاء Overflow."
            ),
            DeepDiveSection(
                title = "الفرق الدقيق بين Expanded و Flexible و Spacer",
                explanation = "يُجبر Expanded الابن على شغل كامل المساحة المخصصة له (FlexFit.tight)، بينما يسمح Flexible للابن بأن يكون أصغر من المساحة المتاحة (FlexFit.loose). أما Spacer فهو Expanded(child: SizedBox.shrink()) لدفع العناصر للأطراف.",
                tip = "استخدم معامل flex مثل Expanded(flex: 2, ...) لتقسيم المساحة بنسب مثل 2:1 بين عمودين."
            ),
            DeepDiveSection(
                title = "المحاذاة الذكية في Row و Column و Wrap",
                explanation = "يتحكم mainAxisAlignment بالتوزيع على طول المحور الرئيسي (spaceBetween, spaceEvenly)، و crossAxisAlignment بالمحور المتعامد، بينما يلتف Wrap تلقائياً لسطر جديد عندما يضيق العرض — وهو مثالي لوسوم التصنيف Chips.",
                tip = "اضبط mainAxisSize: MainAxisSize.min داخل Column بداخل Card أو Dialog حتى لا يمتد لملء الشاشة."
            ),
            DeepDiveSection(
                title = "التصميم متعدد الطبقات عبر Stack و PositionedDirectional",
                explanation = "تسمح Stack بتكديس العناصر فوق بعضها (مثل تدرج لوني وشارة خصم فوق صورة منتج). يحدد PositionedDirectional(top: 12, end: 12) الموضع بدقة مع دعم تلقائي للعربية RTL والإنجليزية LTR.",
                tip = "أضف clipBehavior: Clip.antiAlias على Card أو ClipRRect لتقص الطبقات المتراكبة بزوايا ناعمة."
            ),
            DeepDiveSection(
                title = "SafeArea و ConstrainedBox و AspectRatio",
                explanation = "تحمي SafeArea المحتوى من النوتش وشريط الحالة وشريط الإيماءات السفلي، بينما يحافظ AspectRatio(aspectRatio: 16 / 9) على نسب صور الفيديو والبطاقات بشكل متسق عبر كل الهواتف.",
                tip = "استخدم EdgeInsetsDirectional.only(start: 16, end: 16) بدلاً من left/right لضمان اتساق RTL."
            )
        ),
        codeExample = """
import 'package:flutter/material.dart';

class StudentBadgeLayout extends StatelessWidget {
  const StudentBadgeLayout({super.key});

  @override
  Widget build(BuildContext context) {
    return SafeArea(
      child: Padding(
        padding: const EdgeInsetsDirectional.all(16),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              crossAxisAlignment: CrossAxisAlignment.center,
              children: [
                Stack(
                  children: const [
                    CircleAvatar(radius: 28, child: Icon(Icons.person)),
                    PositionedDirectional(
                      bottom: 0,
                      end: 0,
                      child: CircleAvatar(radius: 8, backgroundColor: Colors.green),
                    ),
                  ],
                ),
                const SizedBox(width: 12),
                const Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Text('سارة الأحمد', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
                      Text('مطورة تطبيقات Flutter & Dart', overflow: TextOverflow.ellipsis),
                    ],
                  ),
                ),
              ],
            ),
            const SizedBox(height: 12),
            const Wrap(
              spacing: 8,
              runSpacing: 6,
              children: [
                Chip(label: Text('Material 3')),
                Chip(label: Text('Responsive UI')),
                Chip(label: Text('RTL Ready')),
              ],
            ),
          ],
        ),
      ),
    );
  }
}
""".trimIndent(),
        expectedOutput = "بطاقة ملف شخصي متناسقة بـ Stack لشارة الاتصال، ونص مرن داخل Expanded، ووسوم مهارات ملتفة عبر Wrap دون Overflow.",
        quiz = LessonQuiz(
            question = "أي Widget نستخدمه لعرض مجموعة وسوم (Chips) تلتف تلقائياً لسطر جديد عند امتلاء العرض؟",
            options = listOf("Row", "Wrap", "Stack", "AspectRatio"),
            correctIndex = 1,
            explanationAr = "Wrap يرتب العناصر أفقياً أو عمودياً وينتقل تلقائياً للسطر التالي عند نفاد المساحة."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fb3",
        levelId = LevelId.BEGINNER,
        orderInLevel = 3,
        title = "القوائم الديناميكية والشبكات والنماذج (ListView, GridView & Forms)",
        subtitle = "بناء قوائم عالية الأداء ونماذج إدخال متكاملة مع التحقق الفوري من المدخلات",
        durationMinutes = 26,
        coreConcept = "تُبنى القوائم الطويلة باستخدام ListView.builder و ListView.separated و GridView.builder لأنها تنشئ العناصر المرئية فقط (Lazy Recycling). ولجمع مدخلات المستخدم بأمان نستخدم Form مع GlobalKey<FormState> و TextFormField و FocusNode.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الأداء الكسول في ListView.builder و ListView.separated",
                explanation = "بدلاً من بناء 1000 عنصر دفعة واحدة في الذاكرة كما يفعل Column داخل SingleChildScrollView، ينشئ ListView.builder العناصر الظاهرة في منفذ الرؤية فقط مع هامش تخزين مؤقت (cacheExtent).",
                tip = "حدّد itemExtent أو prototypeItem عندما يكون ارتفاع الصفوف متماثلاً لمضاعفة سلاسة التمرير."
            ),
            DeepDiveSection(
                title = "بناء الشبكات المرنة عبر GridView.builder",
                explanation = "باستخدام SliverGridDelegateWithFixedCrossAxisCount تحدد عدد الأعمدة الثابت، بينما SliverGridDelegateWithMaxCrossAxisExtent يحسب عدد الأعمدة تلقائياً حسب عرض الشاشة (مثالي لبطاقات المنتجات).",
                tip = "اضبط childAspectRatio بعناية أو استخدم mainAxisExtent لتحديد ارتفاع ثابت للبطاقات ومنع Overflow."
            ),
            DeepDiveSection(
                title = "إدارة النماذج والتحقق عبر Form و AutovalidateMode",
                explanation = "نربط GlobalKey<FormState> بالـ Form ونضع دالة validator تعيد رسالة خطأ نصية عند الخلل أو null عند الصحة. ضبط autovalidateMode: AutovalidateMode.onUserInteraction يعطي تغذية راجعة فورية دون إزعاج قبل الكتابة.",
                tip = "تحقق من أمان الإدخال: استخدم keyboardType مثل TextInputType.emailAddress و textInputAction: TextInputAction.next."
            ),
            DeepDiveSection(
                title = "إدارة TextEditingController و FocusNode دون تسرب ذاكرة",
                explanation = "كل TextEditingController أو FocusNode يتم إنشاؤه في State يجب استدعاء dispose() له عند إغلاق الشاشة. يتيح FocusNode نقل المؤشر تلقائياً للحقل التالي عند الضغط على زر الإدخال في لوحة المفاتيح.",
                tip = "مرر keyboardDismissBehavior: ScrollViewKeyboardDismissBehavior.onDrag لإغلاق الكيبورد تلقائياً عند التمرير."
            ),
            DeepDiveSection(
                title = "أنماط أزرار وبطاقات Material 3",
                explanation = "اختر زر الإجراء حسب الأولوية البصرية: FilledButton للإجراء الأساسي الوحيد، FilledButton.tonal للإجراء الثانوي المهم، OutlinedButton للخيارات البديلة، و TextButton للإلغاء.",
                tip = "استخدم ValueKey(task.id) على عناصر القائمة لتجنب خلط الحالة عند حذف عنصر من المنتصف."
            )
        ),
        codeExample = """
import 'package:flutter/material.dart';

class TasksListSection extends StatefulWidget {
  const TasksListSection({super.key});
  @override
  State<TasksListSection> createState() => _TasksListSectionState();
}

class _TasksListSectionState extends State<TasksListSection> {
  final _formKey = GlobalKey<FormState>();
  final _controller = TextEditingController();
  final List<String> _tasks = ['إتقان الأشجار الثلاث', 'بناء ListView.separated'];

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  void _addTask() {
    if (_formKey.currentState!.validate()) {
      setState(() {
        _tasks.insert(0, _controller.text.trim());
        _controller.clear();
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        Form(
          key: _formKey,
          autovalidateMode: AutovalidateMode.onUserInteraction,
          child: Row(
            children: [
              Expanded(
                child: TextFormField(
                  controller: _controller,
                  textInputAction: TextInputAction.done,
                  onFieldSubmitted: (_) => _addTask(),
                  validator: (v) => (v == null || v.trim().length < 3) ? 'أدخل 3 أحرف على الأقل' : null,
                  decoration: const InputDecoration(
                    labelText: 'مهمة Flutter جديدة',
                    border: OutlineInputBorder(),
                  ),
                ),
              ),
              const SizedBox(width: 8),
              FilledButton(onPressed: _addTask, child: const Text('إضافة')),
            ],
          ),
        ),
        const SizedBox(height: 12),
        Expanded(
          child: ListView.separated(
            keyboardDismissBehavior: ScrollViewKeyboardDismissBehavior.onDrag,
            itemCount: _tasks.length,
            separatorBuilder: (_, __) => const SizedBox(height: 8),
            itemBuilder: (_, i) => Card(
              key: ValueKey(_tasks[i]),
              child: ListTile(
                leading: const Icon(Icons.task_alt),
                title: Text(_tasks[i]),
              ),
            ),
          ),
        ),
      ],
    );
  }
}
""".trimIndent(),
        expectedOutput = "نموذج يتحقق فورياً من طول المهمة ويضيفها لأعلى قائمة ListView.separated متباعدة بانتظام.",
        quiz = LessonQuiz(
            question = "ما الميزة الرئيسية لاستخدام ListView.builder مع القوائم الطويلة؟",
            options = listOf(
                "يبني العناصر الظاهرة على الشاشة فقط عند الحاجة (Lazy Building)",
                "يمنع التمرير العمودي",
                "يعمل بدون itemCount",
                "يحذف الحاجة إلى Scaffold"
            ),
            correctIndex = 0,
            explanationAr = "ListView.builder ينشئ العناصر المرئية فقط مما يحفظ الذاكرة ويحافظ على الأداء السلس."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fb4",
        levelId = LevelId.BEGINNER,
        orderInLevel = 4,
        title = "التنقل بين الشاشات ونظام الثيم Material 3 و ThemeExtension",
        subtitle = "إدارة مكدس الصفحات وتمرير النتائج وتصميم نظام ألوان فاتح وداكن قابل للتوسع",
        durationMinutes = 24,
        coreConcept = "يدير Navigator شاشات التطبيق كمكدس (LIFO Stack): ندفع صفحة جديدة عبر Navigator.push ونستقبل منها قيمة عند العودة عبر Navigator.pop(context, result). وفي جانب التصميم، يوفّر ThemeData مع ColorScheme.fromSeed و ThemeExtension هوية بصرية متماسكة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تمرير البيانات واستقبال النتيجة عبر Navigator",
                explanation = "يمكن انتظار نتيجة العودة بأمان هكذا: final saved = await Navigator.push<bool>(context, MaterialPageRoute(builder: (_) => const EditPage())); وعند الإغلاق نمرر Navigator.pop(context, true).",
                tip = "بعد أي await وقبل استخدام context لعرض SnackBar أو التنقل، تحقق دائماً من if (!context.mounted) return;."
            ),
            DeepDiveSection(
                title = "استبدال المسار ومسح المكدس (pushReplacement & pushAndRemoveUntil)",
                explanation = "بعد تسجيل الدخول بنجاح لا نريد عودة المستخدم لشاشة الدخول بزر الرجوع؛ لذلك نستخدم Navigator.pushReplacement أو pushAndRemoveUntil لإزالة الشاشات السابقة من المكدس.",
                tip = "استخدم PopScope(canPop: false, onPopInvokedWithResult: ...) للتنبيه قبل الخروج من نموذج غير محفوظ."
            ),
            DeepDiveSection(
                title = "توليد نظام ألوان متباين بـ ColorScheme.fromSeed",
                explanation = "يولّد ColorScheme.fromSeed أكثر من 30 دوراً لونياً متناسقاً (primary, onPrimary, surfaceContainer, secondaryContainer) تضمن وضوح القراءة تلقائياً في الوضعين الفاتح والداكن.",
                tip = "لا تكتب Colors.black أو Colors.white للنصوص؛ استخدم Theme.of(context).colorScheme.onSurface."
            ),
            DeepDiveSection(
                title = "توسيع الثيم بألوان مخصصة عبر ThemeExtension",
                explanation = "عندما يحتاج تطبيقك ألواناً دلالية إضافية (مثل success و warning و gold) تتغير بين الفاتح والداكن، أنشئ ThemeExtension<AppBrandColors> ومرره داخل extensions في ThemeData.",
                tip = "إنشاء extension على BuildContext مثل context.colors يختصر قراءة Theme.of(context).colorScheme."
            ),
            DeepDiveSection(
                title = "دعم الوضع الداكن واتجاه الواجهة العربية RTL",
                explanation = "اضبط theme و darkTheme و themeMode في MaterialApp، وتأكد أن كل الأيقونات الاتجاهية تستخدم Icons.arrow_back التي تنعكس تلقائياً في بيئة RTL.",
                tip = "اختبر دائماً شاشتك بالوضعين الفاتح والداكن مع تكبير خط النظام 1.3x لضمان عدم انكسار التخطيط."
            )
        ),
        codeExample = """
import 'package:flutter/material.dart';

class HomeRoutePage extends StatefulWidget {
  const HomeRoutePage({super.key});
  @override
  State<HomeRoutePage> createState() => _HomeRoutePageState();
}

class _HomeRoutePageState extends State<HomeRoutePage> {
  String _status = 'لم يتم اختيار مستوى بعد';

  Future<void> _openPreview() async {
    final result = await Navigator.push<String>(
      context,
      MaterialPageRoute(builder: (_) => const LessonPreviewPage(title: 'التنقل في Flutter')),
    );
    if (!mounted || result == null) return;
    setState(() => _status = result);
  }

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    return Scaffold(
      appBar: AppBar(title: const Text('الرئيسية')),
      body: Center(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text(_status, style: Theme.of(context).textTheme.titleMedium),
            const SizedBox(height: 16),
            FilledButton(
              style: FilledButton.styleFrom(backgroundColor: colors.primary),
              onPressed: _openPreview,
              child: const Text('فتح شاشة التفاصيل واستقبال نتيجة'),
            ),
          ],
        ),
      ),
    );
  }
}

class LessonPreviewPage extends StatelessWidget {
  final String title;
  const LessonPreviewPage({super.key, required this.title});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text(title)),
      body: Center(
        child: FilledButton.tonal(
          onPressed: () => Navigator.pop(context, 'تم تأكيد الدرس بنجاح ✓'),
          child: const Text('تأكيد والعودة بنتيجة'),
        ),
      ),
    );
  }
}
""".trimIndent(),
        expectedOutput = "ينتقل لشاشة التفاصيل ثم يعود برسالة «تم تأكيد الدرس بنجاح ✓» ويحدث النص في الشاشة الرئيسية.",
        quiz = LessonQuiz(
            question = "كيف نقرأ نظام الألوان الموحد للتطبيق داخل دالة build؟",
            options = listOf(
                "Theme.of(context).colorScheme",
                "Colors.globalScheme",
                "MaterialApp.colors",
                "Scaffold.theme()"
            ),
            correctIndex = 0,
            explanationAr = "استخدام Theme.of(context).colorScheme يضمن استجابة الواجهة تلقائياً للوضع الفاتح والداكن."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fb5",
        levelId = LevelId.BEGINNER,
        orderInLevel = 5,
        title = "الحوارات واللوحات السفلية والتنبيهات (Dialogs, BottomSheets & SnackBars)",
        subtitle = "تقديم تفاعلات سياقية أنيقة وتأكيدات فورية دون مغادرة الشاشة الحالية",
        durationMinutes = 22,
        coreConcept = "توفر Flutter مكونات تفاعل فوقية جاهزة بـ Material 3: showDialog للحوارات والتأكيدات الحرجة، showModalBottomSheet للوحات السحب السفلية الغنية بالخيارات، و ScaffoldMessenger.of(context).showSnackBar للإشعارات السريعة مع زر تراجع Undo.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "عرض الحوارات واسترجاع قرار المستخدم عبر showDialog",
                explanation = "تُعيد دالة showDialog<bool> قيمة Future يمكن انتظارها لمعرفة هل ضغط المستخدم «تأكيد» أم «إلغاء». نستخدم AlertDialog مع title و content و actions، ويمكن منع الإغلاق بالنقر خارجها عبر barrierDismissible: false.",
                tip = "اجعل زر الإجراء التدميري مثل «حذف» بلون colorScheme.error لتمييزه بوضوح."
            ),
            DeepDiveSection(
                title = "اللوحات السفلية المتكيفة بـ showModalBottomSheet",
                explanation = "تُعد BottomSheet الخيار الأفضل للهواتف لسهولة الوصول بالإبهام. فعّل isScrollControlled: true و showDragHandle: true وأضف padding سفلي بمقدار MediaQuery.viewInsetsOf(context).bottom لترتفع اللوحة بسلاسة فوق لوحة المفاتيح.",
                tip = "استخدم DraggableScrollableSheet عندما تحتوي اللوحة السفلية على قائمة طويلة قابلة للتمدد."
            ),
            DeepDiveSection(
                title = "التنبيهات الفورية عبر ScaffoldMessenger و SnackBarAction",
                explanation = "قبل عرض رسالة جديدة استدعِ clearSnackBars() أو hideCurrentSnackBar() لتجنب تراكم الرسائل في الطابور. وأضف SnackBarAction(label: 'تراجع', onPressed: ...) عند حذف عنصر لمنح المستخدم أماناً وثقة.",
                tip = "اضبط behavior: SnackBarBehavior.floating لتطفو الرسالة بشكل عصري فوق شريط التنقل."
            ),
            DeepDiveSection(
                title = "القوائم الجانبية NavigationDrawer و NavigationBar",
                explanation = "للتنقل الرئيسي بين 3 إلى 5 أقسام نستخدم NavigationBar في bottomNavigationBar داخل Scaffold، بينما نستخدم NavigationDrawer للقوائم الثانوية أو الإعدادات الموسعة.",
                tip = "لا تجمع بين Drawer وزر رجوع في نفس الوقت ما لم تكن في الشاشة الجذرية للتطبيق."
            )
        ),
        codeExample = """
import 'package:flutter/material.dart';

class InteractiveFeedbackScreen extends StatelessWidget {
  const InteractiveFeedbackScreen({super.key});

  Future<void> _confirmDelete(BuildContext context) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('تأكيد الحذف'),
        content: const Text('هل تريد حذف هذه الملاحظة نهائياً؟'),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx, false), child: const Text('إلغاء')),
          FilledButton(onPressed: () => Navigator.pop(ctx, true), child: const Text('حذف')),
        ],
      ),
    );
    if (confirmed == true && context.mounted) {
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(
          SnackBar(
            behavior: SnackBarBehavior.floating,
            content: const Text('تم حذف الملاحظة'),
            action: SnackBarAction(label: 'تراجع', onPressed: () {}),
          ),
        );
    }
  }

  void _openOptionsSheet(BuildContext context) {
    showModalBottomSheet<void>(
      context: context,
      showDragHandle: true,
      builder: (ctx) => Padding(
        padding: const EdgeInsets.all(20),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            ListTile(
              leading: const Icon(Icons.delete_outline),
              title: const Text('حذف العنصر'),
              onTap: () {
                Navigator.pop(ctx);
                _confirmDelete(context);
              },
            ),
          ],
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('الحوارات واللوحات السفلية')),
      body: Center(
        child: FilledButton(
          onPressed: () => _openOptionsSheet(context),
          child: const Text('فتح قائمة الخيارات'),
        ),
      ),
    );
  }
}
""".trimIndent(),
        expectedOutput = "يفتح لوحة سفلية بمقبض سحب، وعند اختيار حذف يعرض حوار تأكيد ثم SnackBar عائماً مع زر تراجع.",
        quiz = LessonQuiz(
            question = "أي خاصية نفعّلها في showModalBottomSheet حتى تتمدد اللوحة بمرونة مع لوحة المفاتيح والمحتوى الطويل؟",
            options = listOf("isScrollControlled: true", "disableScroll: true", "forceStatic: true", "noAnimation: true"),
            correctIndex = 0,
            explanationAr = "isScrollControlled: true يسمح للوحة السفلية بتجاوز نصف ارتفاع الشاشة والتكيف مع لوحة المفاتيح."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fb6",
        levelId = LevelId.BEGINNER,
        orderInLevel = 6,
        title = "الصور والأصول المحلية والخطوط العربية (Assets, Images & Custom Fonts)",
        subtitle = "تنظيم pubspec.yaml وتحميل الصور الشبكية بكفاءة واستخدام الخطوط العربية الاحترافية",
        durationMinutes = 20,
        coreConcept = "تُعرّف كل الصور والأيقونات والخطوط المضمنة داخل ملف pubspec.yaml تحت قسم flutter: assets و fonts. نستخدم Image.asset للملفات المحلية، و Image.network (أو cached_network_image) للصور الشبكية مع معالجة التحميل والخطأ (loadingBuilder و errorBuilder).",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تهيئة الأصول والخطوط بدقة في pubspec.yaml",
                explanation = "تعتمد ملفات YAML على المسافات البادئة (Indentation) بدقة: نضع assets/images/ لتضمين كامل المجلد، ونعرّف الخطوط العربية مثل Cairo أو Tajawal بأوزانها (400, 600, 700) ثم نضبط fontFamily في ThemeData.",
                tip = "استخدم صيغة WebP للصور الفوتوغرافية و SVG للأيقونات والرسوم التوضيحية لتقليص حجم التطبيق للنصف."
            ),
            DeepDiveSection(
                title = "تحميل الصور الشبكية بأمان دون تجميد أو انهيار",
                explanation = "لا تعرض Image.network أبداً بدون errorBuilder (للتعامل مع انقطاع الإنترنت) و loadingBuilder (لعرض مؤشر أو Shimmer أثناء التحميل). اضبط fit: BoxFit.cover مع ClipRRect لقص الصور بنسب أنيقة.",
                tip = "حدّد cacheWidth عند عرض صور شبكية كبيرة داخل قوائم صغيرة لتوفير عشرات الميجابايت من الذاكرة."
            ),
            DeepDiveSection(
                title = "الصور عالية الدقة (2.0x / 3.0x) و Precache",
                explanation = "يدعم Flutter تلقائياً مجلدات 2.0x و 3.0x لاختيار أنسب دقة لكثافة شاشة الجهاز. ويمكن تحميل الصور الأساسية مسبقاً عبر precacheImage داخل didChangeDependencies لمنع الوميض عند فتح الشاشة.",
                tip = "أضف semanticLabel على الصور المهمة لدعم قارئ الشاشة (TalkBack / VoiceOver)."
            ),
            DeepDiveSection(
                title = "تزيين البطاقات بـ BoxDecoration و Gradients",
                explanation = "يوفّر Container مع BoxDecoration تدرجات لونية (LinearGradient) وحدوداً ناعمة وظلالاً خفيفة (BoxShadow) تمنح الواجهة عمقاً احترافياً متوافقاً مع هوية تطبيقك.",
                tip = "إذا احتجت فقط خلفية بلون وزوايا دائرية مع ظل مادي، فـ Material أو Card أخف وأفضل من Container مع BoxShadow."
            )
        ),
        codeExample = """
import 'package:flutter/material.dart';

class CourseCoverCard extends StatelessWidget {
  final String imageUrl;
  final String title;
  const CourseCoverCard({super.key, required this.imageUrl, required this.title});

  @override
  Widget build(BuildContext context) {
    return Card(
      clipBehavior: Clip.antiAlias,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(20)),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          AspectRatio(
            aspectRatio: 16 / 9,
            child: Image.network(
              imageUrl,
              fit: BoxFit.cover,
              semanticLabel: 'غلاف دورة ${'$'}title',
              loadingBuilder: (context, child, progress) {
                if (progress == null) return child;
                return const Center(child: CircularProgressIndicator());
              },
              errorBuilder: (context, error, stack) => const ColoredBox(
                color: Colors.black12,
                child: Icon(Icons.broken_image_outlined, size: 42),
              ),
            ),
          ),
          Padding(
            padding: const EdgeInsets.all(14),
            child: Text(
              title,
              style: Theme.of(context).textTheme.titleMedium?.copyWith(fontFamily: 'Cairo'),
            ),
          ),
        ],
      ),
    );
  }
}
""".trimIndent(),
        expectedOutput = "بطاقة دورة تعرض صورة شبكية بنسبة 16:9 مع مؤشر تحميل وأيقونة بديلة عند انقطاع الشبكة وخط Cairo العربي.",
        quiz = LessonQuiz(
            question = "أي معامل في Image.network يمنع ظهور خطأ أحمر على الشاشة عند فشل تحميل الصورة من الإنترنت؟",
            options = listOf("errorBuilder", "cacheKey", "repeat", "matchTextDirection"),
            correctIndex = 0,
            explanationAr = "errorBuilder يسمح بعرض Widget بديل أنيق عند فشل الاتصال أو تعذر فك تشفير الصورة."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fb7",
        levelId = LevelId.BEGINNER,
        orderInLevel = 7,
        title = "الإيماءات والتفاعل اللمسي وعناصر الإدخال (InkWell, Dismissible & Sliders)",
        subtitle = "بناء تجارب لمسية طبيعية: السحب للحذف، التموج المادي، المفاتيح والمرشحات",
        durationMinutes = 23,
        coreConcept = "الواجهات الاحترافية تستجيب للمس المستخدم بحيوية: نستخدم InkWell للحصول على تأثير التموج المادي (Ripple)، و GestureDetector للإيماءات المخصصة مثل السحب والضغط المطوّل، و Dismissible للسحب لليمين/اليسار لحذف أو أرشفة عناصر القوائم.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الفرق بين InkWell و GestureDetector",
                explanation = "يوفّر InkWell تأثير Ripple مادي متكامل وإمكانية وصول أفضل لكنه يتطلب وجود Material أعلى منه في الشجرة. أما GestureDetector فيلتقط الإيماءات المعقدة (onDoubleTap, onLongPress, onPanUpdate) بدون تأثير بصري.",
                tip = "مرر borderRadius في InkWell ليطابق حواف البطاقة ولا يخرج تأثير التموج عن الزوايا الدائرية."
            ),
            DeepDiveSection(
                title = "السحب للحذف أو الأرشفة عبر Dismissible",
                explanation = "يغلّف Dismissible كل صف في القائمة بمفتاح فريد (Key)، ويسمح بتحديد background (خلفية السحب لليمين) و secondaryBackground (لليسار) مع confirmDismiss لتأكيد العملية قبل إزالة العنصر من القائمة.",
                tip = "تأكد أن العنصر يُحذف فعلياً من القائمة داخل onDismissed وإلا سيعرض Flutter خطأً فورياً."
            ),
            DeepDiveSection(
                title = "عناصر الاختيار التفاعلية في Material 3",
                explanation = "تشمل SwitchListTile للتفعيل/الإيقاف، CheckboxListTile للخيارات المتعددة، SegmentedButton للاختيار الأحادي العصري، و Slider مع divisions لضبط القيم الرقمية كحجم الخط أو السعر.",
                tip = "احرص دائماً على أن لا تقل مساحة اللمس لأي عنصر تفاعلي عن 48x48dp لراحة الإبهام."
            ),
            DeepDiveSection(
                title = "الاستجابة الحسية (HapticFeedback)",
                explanation = "إضافة HapticFeedback.lightImpact() أو selectionClick() عند التبديل أو إكمال مهمة تمنح المستخدم إحساساً ملموساً راقياً بجودة التطبيق.",
                tip = "استخدم الاهتزاز الحسي باعتدال في اللحظات المهمة فقط مثل تأكيد الدفع أو إتمام التحدي."
            )
        ),
        codeExample = """
import 'package:flutter/material.dart';

class SwipeableNotesList extends StatefulWidget {
  const SwipeableNotesList({super.key});
  @override
  State<SwipeableNotesList> createState() => _SwipeableNotesListState();
}

class _SwipeableNotesListState extends State<SwipeableNotesList> {
  final List<String> _notes = ['مراجعة InkWell', 'تجربة Dismissible', 'ضبط Slider'];
  double _fontScale = 16;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('الإيماءات والتفاعل')),
      body: Column(
        children: [
          Slider(
            value: _fontScale,
            min: 14,
            max: 24,
            divisions: 5,
            label: '${'$'}{_fontScale.toInt()}',
            onChanged: (v) => setState(() => _fontScale = v),
          ),
          Expanded(
            child: ListView.builder(
              itemCount: _notes.length,
              itemBuilder: (context, index) {
                final item = _notes[index];
                return Dismissible(
                  key: ValueKey(item),
                  direction: DismissDirection.endToStart,
                  background: Container(
                    color: Colors.red,
                    alignment: AlignmentDirectional.centerEnd,
                    padding: const EdgeInsetsDirectional.only(end: 20),
                    child: const Icon(Icons.delete, color: Colors.white),
                  ),
                  onDismissed: (_) => setState(() => _notes.removeAt(index)),
                  child: InkWell(
                    onTap: () {},
                    child: ListTile(
                      title: Text(item, style: TextStyle(fontSize: _fontScale)),
                    ),
                  ),
                );
              },
            ),
          ),
        ],
      ),
    );
  }
}
""".trimIndent(),
        expectedOutput = "شريط Slider يتحكم بحجم الخط لحظياً وقائمة ملاحظات قابلة للسحب للحذف مع تأثير InkWell اللمسي.",
        quiz = LessonQuiz(
            question = "ما الشرط الأساسي لعمل Dismissible بشكل سليم داخل ListView.builder؟",
            options = listOf(
                "تزويده بمفتاح Key فريد وحذف العنصر من مصدر البيانات داخل onDismissed",
                "وضعه داخل StatelessWidget فقط",
                "تعطيل التمرير العمودي",
                "استخدام Container بدون لون"
            ),
            correctIndex = 0,
            explanationAr = "يحتاج Dismissible مفتاحاً فريداً لتمييز العنصر، ويجب إزالة العنصر من القائمة داخل onDismissed."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fb8",
        levelId = LevelId.BEGINNER,
        orderInLevel = 8,
        title = "التمرير الاحترافي والواجهات المنسقة (CustomScrollView, Slivers & TabBar)",
        subtitle = "دمج شريط علوي متقلص وقوائم وشبكات متعددة داخل مساحة تمرير واحدة انسيابية",
        durationMinutes = 25,
        coreConcept = "عندما تريد شاشة واحدة تجمع بين رأس متقلص (SliverAppBar) وشبكة بطاقات (SliverGrid) وقائمة (SliverList) بدون تمرير متداخل متعارض، نستخدم CustomScrollView مع عائلة Slivers. وللتبديل الأفقي السلس بين التبويبات نستخدم DefaultTabController مع TabBar و TabBarView.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "ما هي الـ Slivers ومتى نستخدم CustomScrollView؟",
                explanation = "الـ Sliver هو جزء من مساحة قابلة للتمرير يتفاعل مباشرة مع موضع التمرير. بدلاً من وضع ListView داخل SingleChildScrollView (الذي يدمّر الأداء الكسول)، يدمج CustomScrollView عدة Slivers بأداء 60/120 إطاراً.",
                tip = "استخدم SliverToBoxAdapter لتضمين أي Widget عادي (مثل عنوان قسم أو بطاقة ترحيب) داخل CustomScrollView."
            ),
            DeepDiveSection(
                title = "رأس الشاشة التفاعلي بـ SliverAppBar",
                explanation = "مع expandedHeight و flexibleSpace: FlexibleSpaceBar(...) و pinned: true يتقلص الغلاف بسلاسة أثناء التمرير ويبقى شريط العنوان مثبتاً في الأعلى، أو floating: true ليظهر فور التمرير للأعلى.",
                tip = "أضف SliverPadding حول SliverList و SliverGrid لتوحيد الهوامش الجانبية."
            ),
            DeepDiveSection(
                title = "التبويبات المتزامنة عبر DefaultTabController و TabBarView",
                explanation = "يربط DefaultTabController(length: 3) بين TabBar في الشريط العلوي و TabBarView في جسم الشاشة، فيتيح التنقل بالنقر أو السحب الأفقي بين الصفحات مع الاحتفاظ بمؤشر متحرك.",
                tip = "استخدم AutomaticKeepAliveClientMixin إذا أردت الحفاظ على موضع التمرير وحالة كل تبويب عند التنقل."
            ),
            DeepDiveSection(
                title = "السحب للتحديث (RefreshIndicator) و ScrollController",
                explanation = "غلف القائمة بـ RefreshIndicator(onRefresh: _reload) لإضافة السحب للتحديث، واستخدم ScrollController لإظهار زر «العودة للأعلى» أو تنفيذ التحميل اللانهائي (Infinite Scroll Pagination) عند الاقتراب من النهاية.",
                tip = "لا تنسَ التخلص من ScrollController داخل dispose()."
            )
        ),
        codeExample = """
import 'package:flutter/material.dart';

class AcademySliverCatalog extends StatelessWidget {
  const AcademySliverCatalog({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: CustomScrollView(
        slivers: [
          const SliverAppBar(
            pinned: true,
            expandedHeight: 160,
            flexibleSpace: FlexibleSpaceBar(
              title: Text('كتالوج مسارات Flutter'),
            ),
          ),
          const SliverToBoxAdapter(
            child: Padding(
              padding: EdgeInsets.all(16),
              child: Text('أبرز الوحدات العملية', style: TextStyle(fontWeight: FontWeight.bold)),
            ),
          ),
          SliverList(
            delegate: SliverChildBuilderDelegate(
              (context, index) => ListTile(
                leading: CircleAvatar(child: Text('${'$'}{index + 1}')),
                title: Text('وحدة تطبيقية رقم ${'$'}{index + 1}'),
              ),
              childCount: 10,
            ),
          ),
        ],
      ),
    );
  }
}
""".trimIndent(),
        expectedOutput = "شاشة تمرير متكاملة بـ SliverAppBar متقلص ومثبت، يليه عنوان عبر SliverToBoxAdapter وقائمة SliverList سلسة.",
        quiz = LessonQuiz(
            question = "أي Widget نستخدمه لوضع عنصر عادي (مثل Padding أو Card) داخل قائمة slivers في CustomScrollView؟",
            options = listOf("SliverToBoxAdapter", "BoxToSliverList", "ExpandedSliver", "ColumnAdapter"),
            correctIndex = 0,
            explanationAr = "SliverToBoxAdapter يحوّل أي Box Widget عادي إلى Sliver يمكن وضعه داخل CustomScrollView."
        ),
        track = DiplomaTrack.FLUTTER
    )
)
