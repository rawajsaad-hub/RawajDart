package com.example.data.curriculum

object FlutterCurriculum {
    val levels: List<LevelId> = LevelId.entries.sortedBy { it.order }

    val allLessons: List<DartLesson> =
        flutterBeginnerLessonsList + flutterIntermediateLessonsList + flutterAdvancedLessonsList

    val lessonsByLevel: Map<LevelId, List<DartLesson>> = mapOf(
        LevelId.BEGINNER to flutterBeginnerLessonsList,
        LevelId.INTERMEDIATE to flutterIntermediateLessonsList,
        LevelId.ADVANCED to flutterAdvancedLessonsList
    )

    val levelProjects: Map<LevelId, PracticalProjectSpec> = mapOf(
        LevelId.BEGINNER to PracticalProjectSpec(
            id = "flutter_proj_beginner",
            levelId = LevelId.BEGINNER,
            title = "مشروع مبتدئ Flutter: تطبيق بطاقة الطالب وقائمة المهام",
            summary = "ابنِ تطبيق Flutter متكامل بـ Material 3 يجمع بين StatefulWidget، التخطيطات (Row/Column)، النموذج (Form)، وقائمة ListView.builder لإدارة مهامك الدراسية.",
            requirements = listOf(
                "إنشاء التطبيق باستخدام MaterialApp مع ThemeData(useMaterial3: true).",
                "بناء شاشة StatefulWidget تستخدم Scaffold و AppBar و ListView.builder.",
                "إضافة حقل نصي مع زر لإضافة مهمة جديدة وتحديث القائمة عبر setState().",
                "استخدام Row أو Column مع Padding و Card لتنسيق بطاقة كل مهمة."
            ),
            starterCode = """
import 'package:flutter/material.dart';

void main() => runApp(const StudentTasksApp());

class StudentTasksApp extends StatelessWidget {
  const StudentTasksApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      theme: ThemeData(useMaterial3: true, colorSchemeSeed: Colors.indigo),
      home: const StudentTasksPage(),
    );
  }
}

class StudentTasksPage extends StatefulWidget {
  const StudentTasksPage({super.key});
  @override
  State<StudentTasksPage> createState() => _StudentTasksPageState();
}

class _StudentTasksPageState extends State<StudentTasksPage> {
  final _tasks = <String>['مراجعة StatelessWidget', 'بناء ListView.builder'];

  void _addSampleTask() {
    setState(() => _tasks.add('مهمة Flutter #${'$'}{_tasks.length + 1}'));
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('مهام دبلوم Flutter')),
      body: ListView.builder(
        padding: const EdgeInsets.all(16),
        itemCount: _tasks.length,
        itemBuilder: (_, index) => Card(
          child: ListTile(
            leading: const Icon(Icons.check_circle_outline),
            title: Text(_tasks[index]),
          ),
        ),
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: _addSampleTask,
        child: const Icon(Icons.add),
      ),
    );
  }
}
""".trimIndent(),
            expectedOutput = "تطبيق Material 3 يعرض قائمة المهام ويضيف مهمة جديدة فورياً مع كل نقرة على الزر العائم.",
            track = DiplomaTrack.FLUTTER
        ),
        LevelId.INTERMEDIATE to PracticalProjectSpec(
            id = "flutter_proj_intermediate",
            levelId = LevelId.INTERMEDIATE,
            title = "مشروع متوسط Flutter: تطبيق الأخبار والدورات المتصل بـ API",
            summary = "صمم شاشة ذكية تفصل الحالة عبر ChangeNotifier وتجلب البيانات غير المتزامنة عبر FutureBuilder مع نموذج fromJson وتخطيط متجاوب بـ LayoutBuilder.",
            requirements = listOf(
                "تعريف نموذج بيانات (Model) مع factory fromJson لتحويل JSON بأمان.",
                "فصل الحالة عبر ChangeNotifier واستدعاء notifyListeners() عند التحديث.",
                "استخدام FutureBuilder للتعامل مع حالات التحميل والخطأ والنجاح.",
                "استخدام LayoutBuilder لتكييف العرض بين الهاتف والتابلت."
            ),
            starterCode = """
import 'package:flutter/material.dart';

class ArticleItem {
  final String title;
  final String category;
  const ArticleItem({required this.title, required this.category});

  factory ArticleItem.fromJson(Map<String, dynamic> json) => ArticleItem(
        title: json['title'] as String? ?? '',
        category: json['category'] as String? ?? 'Flutter',
      );
}

class FeedController extends ChangeNotifier {
  final List<ArticleItem> _items = [];
  List<ArticleItem> get items => List.unmodifiable(_items);

  Future<List<ArticleItem>> fetchFeed() async {
    await Future.delayed(const Duration(milliseconds: 120));
    _items
      ..clear()
      ..add(ArticleItem.fromJson({'title': 'إدارة الحالة في Flutter', 'category': 'متوسط'}));
    notifyListeners();
    return _items;
  }
}

class ResponsiveFeedPage extends StatelessWidget {
  final FeedController controller;
  const ResponsiveFeedPage({super.key, required this.controller});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('موجز Flutter')),
      body: LayoutBuilder(
        builder: (context, constraints) => FutureBuilder<List<ArticleItem>>(
          future: controller.fetchFeed(),
          builder: (context, snapshot) {
            if (snapshot.connectionState == ConnectionState.waiting) {
              return const Center(child: CircularProgressIndicator());
            }
            final articles = snapshot.data ?? const [];
            return ListView.builder(
              itemCount: articles.length,
              itemBuilder: (_, i) => ListTile(
                title: Text(articles[i].title),
                subtitle: Text('${'$'}{articles[i].category} • عرض ${'$'}{constraints.maxWidth.toInt()}dp'),
              ),
            );
          },
        ),
      ),
    );
  }
}
""".trimIndent(),
            expectedOutput = "شاشة متجاوبة تعرض مؤشر التحميل ثم قائمة المقالات المحولة من JSON عبر FeedController.",
            track = DiplomaTrack.FLUTTER
        ),
        LevelId.ADVANCED to PracticalProjectSpec(
            id = "flutter_proj_advanced",
            levelId = LevelId.ADVANCED,
            title = "مشروع متقدم Flutter: لوحة مهام بمعمارية نظيفة و Cubit وأنيميشن",
            summary = "ابنِ ميزة إنتاجية تفصل الطبقات عبر Cubit / StreamController وتستخدم حالات sealed class و StreamBuilder و AnimatedContainer مع اختبار واجهة.",
            requirements = listOf(
                "تعريف حالات الشاشة باستخدام sealed class (Loading و Loaded).",
                "إنشاء Cubit أو Controller يبث الحالات عبر Stream و emit().",
                "ربط الواجهة عبر StreamBuilder مع انتقال بصري باستخدام AnimatedContainer.",
                "الحفاظ على استخدام const في العناصر الثابتة لتحسين الأداء."
            ),
            starterCode = """
import 'dart:async';
import 'package:flutter/material.dart';

sealed class BoardState {}
class BoardLoading extends BoardState {}
class BoardReady extends BoardState {
  final int doneTasks;
  BoardReady(this.doneTasks);
}

class BoardCubit {
  final _controller = StreamController<BoardState>.broadcast();
  Stream<BoardState> get stream => _controller.stream;

  void emit(BoardState state) => _controller.add(state);

  void completeTask(int count) => emit(BoardReady(count));
  void close() => _controller.close();
}

class CleanBoardView extends StatelessWidget {
  final BoardCubit cubit;
  const CleanBoardView({super.key, required this.cubit});

  @override
  Widget build(BuildContext context) {
    return StreamBuilder<BoardState>(
      stream: cubit.stream,
      initialData: BoardReady(0),
      builder: (context, snapshot) {
        final state = snapshot.data;
        final done = state is BoardReady ? state.doneTasks : 0;
        return AnimatedContainer(
          duration: const Duration(milliseconds: 250),
          padding: const EdgeInsets.all(16),
          color: done > 0 ? Colors.teal.shade50 : Colors.purple.shade50,
          child: Text('المهام المنجزة: ${'$'}done'),
        );
      },
    );
  }
}
""".trimIndent(),
            expectedOutput = "واجهة تستمع لتدفق BoardCubit وتغيّر لونها بسلاسة عبر AnimatedContainer عند إنجاز المهام.",
            track = DiplomaTrack.FLUTTER
        )
    )

    val diplomaCapstone = PracticalProjectSpec(
        id = "flutter_proj_capstone",
        levelId = null,
        title = "مشروع التخرج لدبلوم Flutter: تطبيق متجر رَواج المتكامل",
        summary = "المشروع الختامي الشامل لدبلوم Flutter: يجمع Material 3، التنقل المتعدد، إدارة الحالة، تحميل البيانات غير المتزامنة، التصميم المتجاوب، والحركة الانسيابية في تطبيق متجر حقيقي.",
        requirements = listOf(
            "تصميم نموذج Product مع fromJson وهيكلة Material 3 بثيم موحد.",
            "بناء CartStore (بـ ChangeNotifier أو Cubit/Stream) لإضافة وحذف المنتجات وحساب الإجمالي.",
            "عرض كتالوج المنتجات عبر ListView.builder أو GridView داخل LayoutBuilder متجاوب.",
            "استخدام Navigator.push للانتقال إلى شاشة السلة وتأكيد الطلب مع AnimatedContainer.",
            "حفظ المشروع ونشره في لوحة مشاريع الطلاب للحصول على تقييم الإدارة واعتماد شهادة Flutter."
        ),
        starterCode = """
import 'package:flutter/material.dart';

class StoreProduct {
  final String id;
  final String name;
  final double price;
  const StoreProduct({required this.id, required this.name, required this.price});

  factory StoreProduct.fromJson(Map<String, dynamic> json) => StoreProduct(
        id: json['id'] as String? ?? '',
        name: json['name'] as String? ?? '',
        price: (json['price'] as num?)?.toDouble() ?? 0.0,
      );
}

class StoreCartController extends ChangeNotifier {
  final List<StoreProduct> _cart = [];
  List<StoreProduct> get cart => List.unmodifiable(_cart);
  double get total => _cart.fold(0.0, (sum, p) => sum + p.price);

  void add(StoreProduct product) {
    _cart.add(product);
    notifyListeners();
  }
}

class RawajStoreHome extends StatelessWidget {
  final StoreCartController cart;
  final List<StoreProduct> products;
  const RawajStoreHome({super.key, required this.cart, required this.products});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('متجر رَواج Flutter')),
      body: LayoutBuilder(
        builder: (context, constraints) => ListView.builder(
          padding: const EdgeInsets.all(16),
          itemCount: products.length,
          itemBuilder: (_, index) {
            final item = products[index];
            return Card(
              child: ListTile(
                title: Text(item.name),
                subtitle: Text('${'$'}{item.price} ر.س'),
                trailing: FilledButton(
                  onPressed: () => cart.add(item),
                  child: const Text('أضف للسلة'),
                ),
              ),
            );
          },
        ),
      ),
    );
  }
}
""".trimIndent(),
        expectedOutput = "متجر Flutter متكامل يعرض المنتجات المتجاوبة ويضيفها لسلة StoreCartController ويحسب الإجمالي لحظياً.",
        track = DiplomaTrack.FLUTTER
    )

    val levelQuizzes: Map<LevelId, LevelAssessmentQuiz> = mapOf(
        LevelId.BEGINNER to LevelAssessmentQuiz(
            id = "flutter_quiz_beginner",
            levelId = LevelId.BEGINNER,
            titleAr = "الاختبار التقييمي لمبتدئ Flutter",
            descriptionAr = "اختبر مهارتك العملية الشاملة في StatelessWidget و StatefulWidget و التخطيطات و ListView و الحوارات و Slivers.",
            passingScore = 4,
            xpReward = GamificationEngine.XP_PER_LEVEL_QUIZ,
            track = DiplomaTrack.FLUTTER,
            questions = listOf(
                LevelQuizQuestion(
                    id = "fqb_1",
                    questionAr = "ابنِ StatelessWidget يعيد Scaffold مع AppBar و Text ترحيبي.",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الـ StatelessWidget ينفذ دالة Widget build(BuildContext context) لإرجاع شجرة الواجهة."
                ),
                LevelQuizQuestion(
                    id = "fqb_2",
                    questionAr = "ابنِ StatefulWidget يحتوي على عداد وتحديث للحالة عبر setState().",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "StatefulWidget يستخدم setState(() { ... }) لتحديث المتغيرات وإعادة رسم الواجهة."
                ),
                LevelQuizQuestion(
                    id = "fqb_3",
                    questionAr = "اكتب تخطيط Row أو Column يستخدم Expanded لعرض عنصر مرن بدون Overflow.",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "Expanded يوزع المساحة المتبقية داخل Row أو Column بأمان."
                ),
                LevelQuizQuestion(
                    id = "fqb_4",
                    questionAr = "اكتب ListView.builder لعرض قائمة نصوص مع itemCount و itemBuilder.",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "ListView.builder يبني عناصر القائمة بشكل كسول (Lazy) حسب ما يظهر على الشاشة."
                ),
                LevelQuizQuestion(
                    id = "fqb_5",
                    questionAr = "اكتب دالة أو Widget يعرض حوار تأكيد عبر showDialog (أو لوحة سفلية showModalBottomSheet) مع AlertDialog أو SnackBar.",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "تُستخدم showDialog و showModalBottomSheet و ScaffoldMessenger لعرض التغذية الراجعة وتأكيد القرارات الحساسة."
                ),
                LevelQuizQuestion(
                    id = "fqb_6",
                    questionAr = "ابنِ شاشة تمرير متقدمة باستخدام CustomScrollView تحتوي على SliverAppBar و SliverList.",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "CustomScrollView توحّد التمرير بين الشريط المنسدل SliverAppBar والقوائم SliverList في تمرير سلس واحد."
                )
            )
        ),
        LevelId.INTERMEDIATE to LevelAssessmentQuiz(
            id = "flutter_quiz_intermediate",
            levelId = LevelId.INTERMEDIATE,
            titleAr = "الاختبار التقييمي لمتوسط Flutter",
            descriptionAr = "اختبر إتقانك لـ ChangeNotifier و fromJson و FutureBuilder و LayoutBuilder وحقن الاعتماديات ودعم RTL.",
            passingScore = 4,
            xpReward = GamificationEngine.XP_PER_LEVEL_QUIZ,
            track = DiplomaTrack.FLUTTER,
            questions = listOf(
                LevelQuizQuestion(
                    id = "fqi_1",
                    questionAr = "أنشئ صنف Controller يرث ChangeNotifier ويستدعي notifyListeners() عند التحديث.",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "استدعاء notifyListeners() يحدّث الواجهات المستمعة للـ ChangeNotifier."
                ),
                LevelQuizQuestion(
                    id = "fqi_2",
                    questionAr = "اكتب نموذج Dart يحتوي على factory fromJson(Map<String, dynamic> json).",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "منشئ factory fromJson يحوّل خريطة JSON إلى كائن Dart آمن الأنواع."
                ),
                LevelQuizQuestion(
                    id = "fqi_3",
                    questionAr = "اكتب FutureBuilder يتعامل مع ConnectionState.waiting أو snapshot.hasError ويعرض البيانات.",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "FutureBuilder يربط العمليات غير المتزامنة بالواجهة بسلاسة."
                ),
                LevelQuizQuestion(
                    id = "fqi_4",
                    questionAr = "اكتب واجهة متجاوبة تستخدم LayoutBuilder وفحص constraints.maxWidth.",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "LayoutBuilder يتيح تغيير التخطيط ديناميكياً حسب العرض المتاح."
                ),
                LevelQuizQuestion(
                    id = "fqi_5",
                    questionAr = "طبّق حقن الاعتماديات (DI): عرّف abstract class لمستودع وتنفيذاً له عبر implements ثم احقنه في Service عبر المنشئ.",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "حقن الواجهات المجردة عبر المنشئ يفك الارتباط ويجعل الكود قابلاً للاختبار بسهولة."
                ),
                LevelQuizQuestion(
                    id = "fqi_6",
                    questionAr = "ابنِ عنصر واجهة يدعم العربية RTL بشكل سليم باستخدام Directionality أو EdgeInsetsDirectional.",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "EdgeInsetsDirectional و Directionality تضمن انعكاس المسافات والمحاذاة تلقائياً بين العربية والإنجليزية."
                )
            )
        ),
        LevelId.ADVANCED to LevelAssessmentQuiz(
            id = "flutter_quiz_advanced",
            levelId = LevelId.ADVANCED,
            titleAr = "الاختبار التقييمي لمتقدم Flutter",
            descriptionAr = "قيّم مهارتك في BLoC/Cubit و AnimatedContainer و StreamBuilder و testWidgets و CustomPainter و MethodChannel.",
            passingScore = 4,
            xpReward = GamificationEngine.XP_PER_LEVEL_QUIZ,
            track = DiplomaTrack.FLUTTER,
            questions = listOf(
                LevelQuizQuestion(
                    id = "fqa_1",
                    questionAr = "عرّف حالات sealed class و Cubit يبث الحالة عبر emit() أو StreamController.",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "sealed class مع Cubit تضمن حالات واضحة ومغطاة بالكامل في طبقة العرض."
                ),
                LevelQuizQuestion(
                    id = "fqa_2",
                    questionAr = "استخدم AnimatedContainer مع duration و curve لتنفيذ حركة انسيابية.",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "AnimatedContainer ينفّذ انتقالاً سلساً تلقائياً عند تغير الأبعاد أو الألوان."
                ),
                LevelQuizQuestion(
                    id = "fqa_3",
                    questionAr = "استخدم StreamBuilder للاستماع لتدفق بيانات لحظي مع const داخل الواجهة.",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "StreamBuilder يحدّث الواجهة فورياً عند كل حدث جديد من التدفق."
                ),
                LevelQuizQuestion(
                    id = "fqa_4",
                    questionAr = "اكتب اختبار واجهة باستخدام testWidgets و tester.pumpWidget و expect.",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "testWidgets مع WidgetTester تتحقق آلياً من سلوك الواجهة قبل النشر."
                ),
                LevelQuizQuestion(
                    id = "fqa_5",
                    questionAr = "اكتب رساماً مخصصاً يرث CustomPainter وينفّذ دالتي paint(Canvas canvas, Size size) و shouldRepaint.",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "CustomPainter يمنحك تحكماً مباشراً بـ Canvas مع تحسين الأداء عبر shouldRepaint."
                ),
                LevelQuizQuestion(
                    id = "fqa_6",
                    questionAr = "اكتب تكاملاً مع المنصة عبر MethodChannel و invokeMethod (أو قراءة إعداد بيئة عبر String.fromEnvironment).",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "MethodChannel يربط Dart بـ Kotlin/Swift بينما String.fromEnvironment يحقن إعدادات البيئات بأمان."
                )
            )
        )
    )

    fun findLesson(lessonId: String): DartLesson? = allLessons.firstOrNull { it.id == lessonId }

    fun findProject(projectId: String): PracticalProjectSpec? =
        if (projectId == diplomaCapstone.id) diplomaCapstone
        else levelProjects.values.firstOrNull { it.id == projectId }

    fun findQuizByQuestionId(questionId: String): LevelAssessmentQuiz? =
        levelQuizzes.values.firstOrNull { q -> q.questions.any { it.id == questionId } }
}
