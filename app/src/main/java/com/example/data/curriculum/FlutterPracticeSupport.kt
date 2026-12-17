package com.example.data.curriculum

internal object FlutterPracticeSupport {

    fun isFlutterQuestionId(questionId: String): Boolean =
        questionId.startsWith("fqb_") || questionId.startsWith("fqi_") || questionId.startsWith("fqa_")

    fun taskForLesson(lesson: DartLesson): PracticeTaskSpec {
        return when (lesson.id) {
            "fb1" -> PracticeTaskSpec(
                promptAr = "ابنِ StatefulWidget أو StatelessWidget يحتوي على دالة Widget build(BuildContext context) تعيد Scaffold مع AppBar ونص Text، أو أضف setState لتحديث عداد.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass MyCounterWidget extends StatefulWidget {\n  const MyCounterWidget({super.key});\n  @override\n  State<MyCounterWidget> createState() => _MyCounterWidgetState();\n}\n\nclass _MyCounterWidgetState extends State<MyCounterWidget> {\n  int count = 0;\n  @override\n  Widget build(BuildContext context) {\n    // أعد Scaffold مع Text وزر يستدعي setState\n    return const Scaffold();\n  }\n}",
                hintAr = "أعد Scaffold(appBar: AppBar(...), body: Text('...'), floatingActionButton: FloatingActionButton(onPressed: () => setState(() => count++)));"
            )
            "fb2" -> PracticeTaskSpec(
                promptAr = "اكتب Widget يستخدم Row أو Column مع Expanded (أو Stack) لعرض عناصر متناسقة بدون Overflow.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass ProfileRow extends StatelessWidget {\n  const ProfileRow({super.key});\n  @override\n  Widget build(BuildContext context) {\n    // استخدم Row أو Column مع Expanded أو Stack\n    return Row(children: []);\n  }\n}",
                hintAr = "استخدم Row(children: [const Icon(Icons.person), const Expanded(child: Text('سارة'))]);"
            )
            "fb3" -> PracticeTaskSpec(
                promptAr = "اكتب Widget يعرض قائمة ديناميكية باستخدام ListView.builder (أو نموذج Form مع TextFormField و validator).",
                starterCode = "import 'package:flutter/material.dart';\n\nclass TasksList extends StatelessWidget {\n  final List<String> items;\n  const TasksList({super.key, required this.items});\n  @override\n  Widget build(BuildContext context) {\n    // أعد ListView.builder مع itemCount و itemBuilder\n    return Container();\n  }\n}",
                hintAr = "استخدم ListView.builder(itemCount: items.length, itemBuilder: (context, i) => ListTile(title: Text(items[i])));"
            )
            "fb4" -> PracticeTaskSpec(
                promptAr = "اكتب Widget يستخدم Navigator.push مع MaterialPageRoute للانتقال لشاشة أخرى أو يقرأ الألوان من Theme.of(context).",
                starterCode = "import 'package:flutter/material.dart';\n\nclass NavButton extends StatelessWidget {\n  const NavButton({super.key});\n  @override\n  Widget build(BuildContext context) {\n    // استخدم Navigator.push مع MaterialPageRoute أو Theme.of(context)\n    return ElevatedButton(onPressed: () {}, child: const Text('انتقال'));\n  }\n}",
                hintAr = "Navigator.push(context, MaterialPageRoute(builder: (_) => const Scaffold()));"
            )
            "fb5" -> PracticeTaskSpec(
                promptAr = "ابنِ Widget يحتوي على زر يعرض حوار تأكيد عبر showDialog مع AlertDialog، أو لوحة سفلية showModalBottomSheet، أو رسالة SnackBar عبر ScaffoldMessenger.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass ConfirmActionButton extends StatelessWidget {\n  const ConfirmActionButton({super.key});\n  @override\n  Widget build(BuildContext context) {\n    // استدعِ showDialog أو showModalBottomSheet أو showSnackBar داخل onPressed\n    return FilledButton(onPressed: () {}, child: const Text('تأكيد'));\n  }\n}",
                hintAr = "showDialog(context: context, builder: (_) => const AlertDialog(title: Text('تأكيد')));"
            )
            "fb6" -> PracticeTaskSpec(
                promptAr = "ابنِ Widget يعرض صورة باستخدام Image.network أو Image.asset مع تحديد BoxFit و errorBuilder (أو نص بخط مخصص fontFamily).",
                starterCode = "import 'package:flutter/material.dart';\n\nclass CourseBanner extends StatelessWidget {\n  const CourseBanner({super.key});\n  @override\n  Widget build(BuildContext context) {\n    // استخدم Image.network مع BoxFit.cover و errorBuilder أو TextStyle(fontFamily: ...)\n    return const SizedBox();\n  }\n}",
                hintAr = "Image.network('https://example.com/a.jpg', fit: BoxFit.cover, errorBuilder: (_, __, ___) => const Icon(Icons.broken_image));"
            )
            "fb7" -> PracticeTaskSpec(
                promptAr = "ابنِ Widget تفاعلي يستخدم InkWell أو GestureDetector أو Dismissible أو Slider للتفاعل اللمسي مع المستخدم.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass InteractiveCard extends StatelessWidget {\n  const InteractiveCard({super.key});\n  @override\n  Widget build(BuildContext context) {\n    // استخدم InkWell أو GestureDetector أو Dismissible أو Slider\n    return const Card();\n  }\n}",
                hintAr = "return InkWell(onTap: () {}, borderRadius: BorderRadius.circular(12), child: const Padding(padding: EdgeInsets.all(16), child: Text('اضغط هنا')));"
            )
            "fb8" -> PracticeTaskSpec(
                promptAr = "ابنِ شاشة تمرير متقدمة باستخدام CustomScrollView تحتوي على SliverAppBar و SliverList (أو DefaultTabController مع TabBar و TabBarView).",
                starterCode = "import 'package:flutter/material.dart';\n\nclass SliverCoursesPage extends StatelessWidget {\n  const SliverCoursesPage({super.key});\n  @override\n  Widget build(BuildContext context) {\n    // أعد CustomScrollView مع slivers: [SliverAppBar(...), SliverList(...)]\n    return const Scaffold();\n  }\n}",
                hintAr = "return const Scaffold(body: CustomScrollView(slivers: [SliverAppBar(title: Text('الدورات'), pinned: true)]));"
            )
            "fi1" -> PracticeTaskSpec(
                promptAr = "عرّف صنف Controller يرث ChangeNotifier ويحتوي على دالة تعدّل الحالة وتستدعي notifyListeners().",
                starterCode = "import 'package:flutter/foundation.dart';\n\nclass CounterController extends ChangeNotifier {\n  int count = 0;\n  // أضف دالة تزيد العداد وتستدعي notifyListeners();\n}",
                hintAr = "void increment() { count++; notifyListeners(); }"
            )
            "fi2" -> PracticeTaskSpec(
                promptAr = "عرّف نموذج Dart يحتوي على factory fromJson أو واجهة تستخدم FutureBuilder للتعامل مع حالات التحميل والبيانات.",
                starterCode = "import 'package:flutter/material.dart';\n\n// عرّف factory fromJson أو FutureBuilder هنا\nclass CourseCard extends StatelessWidget {\n  const CourseCard({super.key});\n  @override\n  Widget build(BuildContext context) {\n    return const SizedBox();\n  }\n}",
                hintAr = "استخدم factory Model.fromJson(Map<String, dynamic> json) أو FutureBuilder(future: ..., builder: (ctx, snap) => ...);"
            )
            "fi3" -> PracticeTaskSpec(
                promptAr = "اكتب واجهة أو صنف مستودع محلي (abstract class أو SharedPreferences) يحفظ ويقرأ إعداداً بشكل غير متزامن عبر Future و async.",
                starterCode = "abstract class LocalPrefs {\n  Future<void> saveTheme(bool dark);\n}\n\n// نفّذ الصنف باستخدام implements أو SharedPreferences مع async\n",
                hintAr = "class AppPrefs implements LocalPrefs { @override Future<void> saveTheme(bool dark) async { ... } }"
            )
            "fi4" -> PracticeTaskSpec(
                promptAr = "ابنِ واجهة متجاوبة تستخدم LayoutBuilder وتفحص constraints.maxWidth لتبديل التخطيط بين الهاتف والتابلت.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass AdaptiveShell extends StatelessWidget {\n  const AdaptiveShell({super.key});\n  @override\n  Widget build(BuildContext context) {\n    // استخدم LayoutBuilder و constraints.maxWidth\n    return const SizedBox();\n  }\n}",
                hintAr = "return LayoutBuilder(builder: (context, constraints) => constraints.maxWidth >= 600 ? const Row() : const Column());"
            )
            "fi5" -> PracticeTaskSpec(
                promptAr = "اكتب واجهة أو Notifier يطبّق أسلوب Riverpod باستخدام ConsumerWidget و ref.watch أو AsyncValue (مع when).",
                starterCode = "import 'package:flutter/material.dart';\n\n// طبّق ConsumerWidget أو Notifier أو AsyncValue مع when / ref.watch\nclass ProfileConsumer extends StatelessWidget {\n  const ProfileConsumer({super.key});\n  @override\n  Widget build(BuildContext context) {\n    return const SizedBox();\n  }\n}",
                hintAr = "استخدم ConsumerWidget مع Widget build(BuildContext context, WidgetRef ref) و ref.watch(...) أو AsyncValue.when(...)."
            )
            "fi6" -> PracticeTaskSpec(
                promptAr = "ابنِ Widget يدعم العربية واللغات المتعددة RTL باستخدام Directionality و TextDirection.rtl أو EdgeInsetsDirectional و Locale.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass LocalizedBanner extends StatelessWidget {\n  const LocalizedBanner({super.key});\n  @override\n  Widget build(BuildContext context) {\n    // استخدم Directionality أو EdgeInsetsDirectional أو Locale\n    return const SizedBox();\n  }\n}",
                hintAr = "return const Directionality(textDirection: TextDirection.rtl, child: Padding(padding: EdgeInsetsDirectional.only(start: 16), child: Text('أهلاً')));"
            )
            "fi7" -> PracticeTaskSpec(
                promptAr = "طبّق نمط المستودع وحقن الاعتماديات (DI): عرّف abstract class لمستودع، وتنفيذاً له عبر implements، ثم احقنه داخل Service عبر المنشئ.",
                starterCode = "abstract class CoursesRepo {\n  Future<List<String>> fetchAll();\n}\n\n// أنشئ تنفيذاً بـ implements واحقنه في Service عبر المنشئ\n",
                hintAr = "class FakeCoursesRepo implements CoursesRepo { @override Future<List<String>> fetchAll() async => ['Flutter']; } class CoursesService { final CoursesRepo repo; CoursesService(this.repo); }"
            )
            "fi8" -> PracticeTaskSpec(
                promptAr = "اكتب معالجة آمنة لحالات الأذونات أو التقاط الصور باستخدام enum لحالات الإذن أو pickImage / Permission مع switch.",
                starterCode = "// عرّف enum PermissionState (أو دالة async تستخدم pickImage / Permission) مع معالجة الحالات\n",
                hintAr = "enum MediaAccess { granted, denied, permanentlyDenied } String handle(MediaAccess s) => switch (s) { MediaAccess.granted => 'OK', _ => 'Denied' };"
            )
            "fa1" -> PracticeTaskSpec(
                promptAr = "عرّف حالات الشاشة باستخدام sealed class ثم أنشئ Cubit أو Controller يبث الحالات عبر emit() أو StreamController.",
                starterCode = "import 'dart:async';\n\n// عرّف sealed class للحالات وصنف Cubit يبث الحالة\n",
                hintAr = "sealed class AppState {} class Loaded extends AppState {} class AppCubit { final _c = StreamController<AppState>(); void emit(AppState s) => _c.add(s); }"
            )
            "fa2" -> PracticeTaskSpec(
                promptAr = "ابنِ Widget يستخدم AnimatedContainer (مع duration و curve) أو Hero (مع tag) لإضافة حركة انسيابية.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass SmoothBox extends StatelessWidget {\n  final bool active;\n  const SmoothBox({super.key, required this.active});\n  @override\n  Widget build(BuildContext context) {\n    // استخدم AnimatedContainer أو Hero\n    return const SizedBox();\n  }\n}",
                hintAr = "return AnimatedContainer(duration: const Duration(milliseconds: 250), width: active ? 200 : 100);"
            )
            "fa3" -> PracticeTaskSpec(
                promptAr = "استخدم StreamBuilder للاستماع لتدفق بيانات لحظي داخل build مع استخدام const للعناصر الثابتة (أو Isolate.run للحسابات الثقيلة).",
                starterCode = "import 'package:flutter/material.dart';\n\nclass LivePoints extends StatelessWidget {\n  final Stream<int> stream;\n  const LivePoints({super.key, required this.stream});\n  @override\n  Widget build(BuildContext context) {\n    // استخدم StreamBuilder مع stream و builder و const\n    return const SizedBox();\n  }\n}",
                hintAr = "return StreamBuilder<int>(stream: stream, builder: (context, snap) => Text('\${snap.data ?? 0}'));"
            )
            "fa4" -> PracticeTaskSpec(
                promptAr = "اكتب اختبار واجهة في Flutter باستخدام testWidgets و tester.pumpWidget و expect.",
                starterCode = "import 'package:flutter/material.dart';\nimport 'package:flutter_test/flutter_test.dart';\n\nvoid main() {\n  // اكتب testWidgets مع tester.pumpWidget و expect\n}",
                hintAr = "testWidgets('test', (tester) async { await tester.pumpWidget(const MaterialApp(home: Text('Hi'))); expect(find.text('Hi'), findsOneWidget); });"
            )
            "fa5" -> PracticeTaskSpec(
                promptAr = "أنشئ صنفاً يرث CustomPainter وينفّذ دالة paint(Canvas canvas, Size size) ودالة shouldRepaint.",
                starterCode = "import 'package:flutter/material.dart';\n\n// عرّف class MyPainter extends CustomPainter مع paint و shouldRepaint\n",
                hintAr = "class CirclePainter extends CustomPainter { @override void paint(Canvas canvas, Size size) { canvas.drawCircle(size.center(Offset.zero), 24, Paint()); } @override bool shouldRepaint(covariant CustomPainter oldDelegate) => false; }"
            )
            "fa6" -> PracticeTaskSpec(
                promptAr = "أنشئ جسر منصة باستخدام MethodChannel (مع invokeMethod و PlatformException) أو EventChannel.",
                starterCode = "import 'package:flutter/services.dart';\n\nclass DeviceBridge {\n  // عرّف MethodChannel واستدعِ invokeMethod داخل try/catch\n}",
                hintAr = "static const _ch = MethodChannel('com.rawaj/device'); Future<int?> battery() async => _ch.invokeMethod<int>('getBattery');"
            )
            "fa7" -> PracticeTaskSpec(
                promptAr = "أنشئ نموذج Firestore مع fromMap/toMap (أو withConverter) وواجهة StreamBuilder تعرض البيانات السحابية لحظياً.",
                starterCode = "import 'package:flutter/material.dart';\n\n// عرّف نموذجاً بـ fromMap / toMap أو StreamBuilder لمزامنة سحابية\n",
                hintAr = "class Note { final String title; Note(this.title); factory Note.fromMap(Map<String, dynamic> m) => Note(m['title'] ?? ''); Map<String, dynamic> toMap() => {'title': title}; }"
            )
            "fa8" -> PracticeTaskSpec(
                promptAr = "أنشئ إعداد بيئة إنتاجي (AppEnvironment أو enum AppFlavor) يقرأ الإعدادات بأمان عبر String.fromEnvironment.",
                starterCode = "enum AppFlavor { dev, staging, prod }\n\n// اقرأ API_BASE_URL أو APP_FLAVOR باستخدام String.fromEnvironment\n",
                hintAr = "class Env { static const api = String.fromEnvironment('API_BASE_URL', defaultValue: 'https://api.example.com'); }"
            )
            else -> PracticeTaskSpec(
                promptAr = "اكتب كود Flutter يطبق مفهوم درس «${lesson.title}».",
                starterCode = "import 'package:flutter/material.dart';\n\nclass PracticeWidget extends StatelessWidget {\n  const PracticeWidget({super.key});\n  @override\n  Widget build(BuildContext context) {\n    return const Scaffold();\n  }\n}",
                hintAr = lesson.quiz.explanationAr
            )
        }
    }

    fun taskForLevelQuestion(question: LevelQuizQuestion): PracticeTaskSpec {
        return when (question.id) {
            "fqb_1" -> PracticeTaskSpec(
                promptAr = "ابنِ StatelessWidget يحتوي على دالة build ويعيد Scaffold مع AppBar و Text ترحيبي.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass WelcomePage extends StatelessWidget {\n  const WelcomePage({super.key});\n  // أكمل build هنا\n}",
                hintAr = "Widget build(BuildContext context) => Scaffold(appBar: AppBar(title: const Text('أهلاً')), body: const Text('Flutter'));"
            )
            "fqb_2" -> PracticeTaskSpec(
                promptAr = "ابنِ StatefulWidget يحتوي على متغير عداد ويحدثه عبر setState() عند الضغط.",
                starterCode = "import 'package:flutter/material.dart';\n\n// عرّف StatefulWidget مع setState\n",
                hintAr = "استخدم extends StatefulWidget و State<...> مع setState(() => count++);"
            )
            "fqb_3" -> PracticeTaskSpec(
                promptAr = "اكتب تخطيط Row أو Column يحتوي على عنصر Expanded لحماية الواجهة من Overflow.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass FlexRow extends StatelessWidget {\n  const FlexRow({super.key});\n  @override\n  Widget build(BuildContext context) {\n    // أعد Row أو Column مع Expanded\n    return const SizedBox();\n  }\n}",
                hintAr = "return const Row(children: [Expanded(child: Text('نص مرن'))]);"
            )
            "fqb_4" -> PracticeTaskSpec(
                promptAr = "اكتب ListView.builder يعرض قائمة عناصر مع itemCount و itemBuilder.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass ItemsList extends StatelessWidget {\n  const ItemsList({super.key});\n  @override\n  Widget build(BuildContext context) {\n    // أعد ListView.builder\n    return const SizedBox();\n  }\n}",
                hintAr = "return ListView.builder(itemCount: 3, itemBuilder: (_, i) => Text('عنصر \$i'));"
            )
            "fqb_5" -> PracticeTaskSpec(
                promptAr = "اكتب Widget يحتوي على زر يفتح حواراً عبر showDialog (أو showModalBottomSheet) مع AlertDialog أو SnackBar.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass AlertTrigger extends StatelessWidget {\n  const AlertTrigger({super.key});\n  @override\n  Widget build(BuildContext context) {\n    // استخدم showDialog أو showModalBottomSheet أو showSnackBar\n    return ElevatedButton(onPressed: () {}, child: const Text('عرض'));\n  }\n}",
                hintAr = "showDialog(context: context, builder: (_) => const AlertDialog(title: Text('تنبيه')));"
            )
            "fqb_6" -> PracticeTaskSpec(
                promptAr = "ابنِ شاشة تمرير متقدمة باستخدام CustomScrollView تحتوي على SliverAppBar و SliverList.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass SliverView extends StatelessWidget {\n  const SliverView({super.key});\n  @override\n  Widget build(BuildContext context) {\n    // أعد CustomScrollView مع SliverAppBar و SliverList\n    return const SizedBox();\n  }\n}",
                hintAr = "return CustomScrollView(slivers: [const SliverAppBar(title: Text('رَواج')), SliverList.builder(itemCount: 5, itemBuilder: (_, i) => Text('\$i'))]);"
            )
            "fqi_1" -> PracticeTaskSpec(
                promptAr = "عرّف Controller يرث ChangeNotifier ويستدعي notifyListeners() بعد تحديث القائمة أو العداد.",
                starterCode = "import 'package:flutter/foundation.dart';\n\n// عرّف class ... extends ChangeNotifier\n",
                hintAr = "class Store extends ChangeNotifier { int n = 0; void inc() { n++; notifyListeners(); } }"
            )
            "fqi_2" -> PracticeTaskSpec(
                promptAr = "اكتب نموذج Dart يحتوي على factory fromJson(Map<String, dynamic> json).",
                starterCode = "class UserModel {\n  final String name;\n  const UserModel({required this.name});\n  // أضف factory UserModel.fromJson هنا\n}",
                hintAr = "factory UserModel.fromJson(Map<String, dynamic> json) => UserModel(name: json['name'] ?? '');"
            )
            "fqi_3" -> PracticeTaskSpec(
                promptAr = "اكتب FutureBuilder يربط Future مع builder ويتعامل مع ConnectionState أو snapshot.data.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass AsyncLabel extends StatelessWidget {\n  final Future<String> dataFuture;\n  const AsyncLabel({super.key, required this.dataFuture});\n  @override\n  Widget build(BuildContext context) {\n    // أعد FutureBuilder<String>\n    return const SizedBox();\n  }\n}",
                hintAr = "return FutureBuilder<String>(future: dataFuture, builder: (_, snap) => Text(snap.data ?? '...'));"
            )
            "fqi_4" -> PracticeTaskSpec(
                promptAr = "اكتب واجهة متجاوبة تستخدم LayoutBuilder وتتحقق من constraints.maxWidth.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass ResponsiveBox extends StatelessWidget {\n  const ResponsiveBox({super.key});\n  @override\n  Widget build(BuildContext context) {\n    // استخدم LayoutBuilder\n    return const SizedBox();\n  }\n}",
                hintAr = "return LayoutBuilder(builder: (_, c) => Text(c.maxWidth >= 600 ? 'Tablet' : 'Phone'));"
            )
            "fqi_5" -> PracticeTaskSpec(
                promptAr = "طبّق حقن الاعتماديات: عرّف abstract class لمستودع وتنفيذاً له بـ implements ثم احقنه داخل Service عبر المنشئ.",
                starterCode = "abstract class AuthRepo {\n  Future<bool> isSignedIn();\n}\n\n// أنشئ تنفيذاً بـ implements وصنف Service يستقبله بالمنشئ\n",
                hintAr = "class LocalAuthRepo implements AuthRepo { @override Future<bool> isSignedIn() async => true; } class AuthService { final AuthRepo repo; AuthService(this.repo); }"
            )
            "fqi_6" -> PracticeTaskSpec(
                promptAr = "اكتب Widget يدعم اتجاه اللغة العربية RTL عبر Directionality أو EdgeInsetsDirectional.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass RtlTile extends StatelessWidget {\n  const RtlTile({super.key});\n  @override\n  Widget build(BuildContext context) {\n    // استخدم Directionality أو EdgeInsetsDirectional\n    return const SizedBox();\n  }\n}",
                hintAr = "return const Directionality(textDirection: TextDirection.rtl, child: Padding(padding: EdgeInsetsDirectional.only(start: 12), child: Text('مرحباً')));"
            )
            "fqa_1" -> PracticeTaskSpec(
                promptAr = "عرّف حالات sealed class و Cubit يبث الحالة عبر emit() أو StreamController.",
                starterCode = "import 'dart:async';\n\n// عرّف sealed class و Cubit مع emit أو StreamController\n",
                hintAr = "sealed class S {} class Ready extends S {} class MyCubit { void emit(S s) {} }"
            )
            "fqa_2" -> PracticeTaskSpec(
                promptAr = "ابنِ Widget يستخدم AnimatedContainer مع duration لتنفيذ انتقال سلس.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass MotionCard extends StatelessWidget {\n  const MotionCard({super.key});\n  @override\n  Widget build(BuildContext context) {\n    // أعد AnimatedContainer مع duration\n    return const SizedBox();\n  }\n}",
                hintAr = "return AnimatedContainer(duration: const Duration(milliseconds: 300), width: 150, height: 60);"
            )
            "fqa_3" -> PracticeTaskSpec(
                promptAr = "اكتب StreamBuilder يستمع لـ stream ويعرض القيمة اللحظية داخل Widget.",
                starterCode = "import 'package:flutter/material.dart';\n\nclass LiveCounter extends StatelessWidget {\n  final Stream<int> counts;\n  const LiveCounter({super.key, required this.counts});\n  @override\n  Widget build(BuildContext context) {\n    // أعد StreamBuilder<int>\n    return const SizedBox();\n  }\n}",
                hintAr = "return StreamBuilder<int>(stream: counts, builder: (_, s) => Text('\${s.data ?? 0}'));"
            )
            "fqa_4" -> PracticeTaskSpec(
                promptAr = "اكتب اختبار واجهة باستخدام testWidgets و tester.pumpWidget و expect.",
                starterCode = "import 'package:flutter/material.dart';\nimport 'package:flutter_test/flutter_test.dart';\n\nvoid main() {\n  // اكتب testWidgets هنا\n}",
                hintAr = "testWidgets('renders text', (tester) async { await tester.pumpWidget(const MaterialApp(home: Text('OK'))); expect(find.text('OK'), findsOneWidget); });"
            )
            "fqa_5" -> PracticeTaskSpec(
                promptAr = "اكتب رساماً مخصصاً يرث CustomPainter وينفّذ دالتي paint و shouldRepaint.",
                starterCode = "import 'package:flutter/material.dart';\n\n// عرّف class ProgressPainter extends CustomPainter\n",
                hintAr = "class RingPainter extends CustomPainter { @override void paint(Canvas canvas, Size size) {} @override bool shouldRepaint(covariant CustomPainter oldDelegate) => false; }"
            )
            "fqa_6" -> PracticeTaskSpec(
                promptAr = "اكتب تكاملاً مع المنصة باستخدام MethodChannel و invokeMethod (أو قراءة متغير بيئة عبر String.fromEnvironment).",
                starterCode = "import 'package:flutter/services.dart';\n\n// استخدم MethodChannel مع invokeMethod أو String.fromEnvironment\n",
                hintAr = "class NativeBridge { static const ch = MethodChannel('com.rawaj/app'); Future<String?> ping() => ch.invokeMethod<String>('ping'); }"
            )
            else -> PracticeTaskSpec(
                promptAr = question.questionAr,
                starterCode = "import 'package:flutter/material.dart';\n\n// اكتب كود Flutter المطلوب هنا\n",
                hintAr = question.explanationAr
            )
        }
    }

    fun taskForProject(project: PracticalProjectSpec): PracticeTaskSpec {
        return when (project.id) {
            "flutter_proj_beginner" -> PracticeTaskSpec(
                promptAr = "ابنِ تطبيق المهام بـ Flutter: استخدم StatefulWidget مع Scaffold و setState و ListView.builder لعرض المهام وإضافة مهمة جديدة.",
                starterCode = "import 'package:flutter/material.dart';\n\n// أنشئ StatefulWidget مع Scaffold و ListView.builder و setState\n",
                hintAr = "اجمع بين extends StatefulWidget و Scaffold و setState(...) و ListView.builder(itemCount: ..., itemBuilder: ...)."
            )
            "flutter_proj_intermediate" -> PracticeTaskSpec(
                promptAr = "ابنِ تطبيق الأخبار المتصل بـ API: عرّف نموذجاً بـ fromJson، و ChangeNotifier مع notifyListeners()، و FutureBuilder مع LayoutBuilder.",
                starterCode = "import 'package:flutter/material.dart';\n\n// عرّف fromJson و ChangeNotifier و FutureBuilder و LayoutBuilder\n",
                hintAr = "ضمّن factory ...fromJson و extends ChangeNotifier مع notifyListeners() و FutureBuilder و LayoutBuilder."
            )
            "flutter_proj_advanced" -> PracticeTaskSpec(
                promptAr = "ابنِ لوحة المهام الاحترافية: استخدم sealed class للحالات، و Cubit/StreamController، و StreamBuilder مع AnimatedContainer.",
                starterCode = "import 'dart:async';\nimport 'package:flutter/material.dart';\n\n// عرّف sealed class و StreamController/Cubit و StreamBuilder و AnimatedContainer\n",
                hintAr = "ضمّن sealed class و StreamController أو emit( مع StreamBuilder و AnimatedContainer."
            )
            "flutter_proj_capstone" -> PracticeTaskSpec(
                promptAr = "ابنِ نواة مشروع التخرج (متجر رَواج Flutter): اجمع بين Model مع fromJson، وإدارة الحالة (ChangeNotifier أو Stream/Cubit)، و Scaffold مع ListView.builder أو GridView و LayoutBuilder.",
                starterCode = "import 'package:flutter/material.dart';\n\n// اكتب نموذج Product مع fromJson، ومدير السلة، وشاشة المتجر المتجاوبة\n",
                hintAr = "ضمّن factory ...fromJson و ChangeNotifier/notifyListeners (أو Stream/Cubit) و Scaffold و ListView.builder أو GridView و LayoutBuilder."
            )
            else -> PracticeTaskSpec(
                promptAr = project.summary,
                starterCode = "import 'package:flutter/material.dart';\n\n// اكتب كود مشروع Flutter هنا\n",
                hintAr = project.requirements.joinToString("\n• ", prefix = "• ")
            )
        }
    }

    fun evaluateFlutterBaseSyntax(
        rawCode: String,
        stripComments: (String) -> String,
        checkBalancedDelimiters: (String) -> String?
    ): Pair<String?, CodeEvaluationResult?> {
        val trimmed = rawCode.trim()
        if (trimmed.isEmpty()) {
            return null to CodeEvaluationResult(
                passed = false,
                feedbackAr = "حقل الكود فارغ! اكتب كود Flutter / Dart بيدك أولاً ثم اضغط على فحص الكود."
            )
        }
        val cleaned = stripComments(trimmed)
        if (cleaned.length < 24) {
            return null to CodeEvaluationResult(
                passed = false,
                feedbackAr = "الكود قصير جداً أو يحتوي على تعليقات فقط. اكتب كود Widget أو الصنف المطلوب بالكامل."
            )
        }
        val balanceErr = checkBalancedDelimiters(cleaned)
        if (balanceErr != null) {
            return null to CodeEvaluationResult(passed = false, feedbackAr = balanceErr)
        }
        if (!cleaned.contains(";") && !cleaned.contains("=>")) {
            return null to CodeEvaluationResult(
                passed = false,
                feedbackAr = "تذكر إنهاء تعليمات Dart / Flutter البرمجية بفاصلة منقوطة (;) أو استخدام =>."
            )
        }
        val hasFlutterOrDartStructure = Regex(
            """\b(class|Widget|build|runApp|main|testWidgets|sealed|abstract|mixin|enum|interface)\b"""
        ).containsMatchIn(cleaned)
        if (!hasFlutterOrDartStructure) {
            return null to CodeEvaluationResult(
                passed = false,
                feedbackAr = "أضف هيكل Flutter/Dart سليم مثل Widget build(BuildContext context) أو class أو void main()."
            )
        }
        return cleaned to null
    }

    fun checkLessonConstructs(lessonId: String, code: String): String? {
        return when (lessonId) {
            "fb1" -> {
                val hasWidget = Regex("""\b(StatelessWidget|StatefulWidget)\b""").containsMatchIn(code)
                val hasBuild = Regex("""\bWidget\s+build\s*\(""").containsMatchIn(code)
                val hasScaffoldOrSetState = Regex("""\b(Scaffold|setState|MaterialApp)\b""").containsMatchIn(code)
                when {
                    !hasWidget -> "عرّف واجهة ترث StatelessWidget أو StatefulWidget."
                    !hasBuild -> "أضف دالة Widget build(BuildContext context) لإرجاع شجرة الـ Widgets."
                    !hasScaffoldOrSetState -> "استخدم Scaffold أو MaterialApp أو setState داخل الكود."
                    else -> null
                }
            }
            "fb2" -> {
                val hasLayout = Regex("""\b(Row|Column|Stack)\b""").containsMatchIn(code)
                val hasFlexOrPos = Regex("""\b(Expanded|Flexible|Positioned|PositionedDirectional|SizedBox|Padding)\b""").containsMatchIn(code)
                when {
                    !hasLayout -> "استخدم أحد عناصر التخطيط Row أو Column أو Stack."
                    !hasFlexOrPos -> "استخدم Expanded أو Flexible أو Positioned أو Padding لضبط التموضع ومنع Overflow."
                    else -> null
                }
            }
            "fb3" -> {
                val hasListOrForm = Regex("""ListView\.builder|ListView\.separated|\bForm\b|\bTextFormField\b""").containsMatchIn(code)
                if (!hasListOrForm) {
                    "استخدم ListView.builder لعرض القائمة الديناميكية أو Form مع TextFormField للتحقق من المدخلات."
                } else null
            }
            "fb4" -> {
                val hasNavOrTheme = Regex("""Navigator\.(push|pop)|MaterialPageRoute|Theme\.of|ThemeData|ColorScheme""").containsMatchIn(code)
                if (!hasNavOrTheme) {
                    "استخدم Navigator.push / MaterialPageRoute للتنقل أو Theme.of(context) / ThemeData لتطبيق الثيم."
                } else null
            }
            "fb5" -> {
                val hasDialogOrSheet = Regex("""\b(showDialog|AlertDialog|showModalBottomSheet|showSnackBar|SnackBar)\b""").containsMatchIn(code)
                if (!hasDialogOrSheet) {
                    "استخدم showDialog مع AlertDialog أو showModalBottomSheet أو SnackBar لعرض الحوارات والتنبيهات."
                } else null
            }
            "fb6" -> {
                val hasMediaOrFont = Regex("""Image\.(network|asset)|\b(BoxFit|errorBuilder|fontFamily|FadeInImage)\b""").containsMatchIn(code)
                if (!hasMediaOrFont) {
                    "استخدم Image.network أو Image.asset مع BoxFit/errorBuilder أو fontFamily لإدارة الصور والخطوط."
                } else null
            }
            "fb7" -> {
                val hasGestureOrInput = Regex("""\b(InkWell|GestureDetector|Dismissible|Slider|Switch|Checkbox|ChoiceChip|FilterChip)\b""").containsMatchIn(code)
                if (!hasGestureOrInput) {
                    "استخدم أحد عناصر التفاعل اللمسي مثل InkWell أو GestureDetector أو Dismissible أو Slider."
                } else null
            }
            "fb8" -> {
                val hasSliverOrTabs = Regex("""\b(CustomScrollView|SliverAppBar|SliverList|SliverGrid|DefaultTabController|TabBar)\b""").containsMatchIn(code)
                if (!hasSliverOrTabs) {
                    "استخدم CustomScrollView مع SliverAppBar/SliverList أو DefaultTabController مع TabBar."
                } else null
            }
            "fi1" -> {
                val hasNotifier = Regex("""\bChangeNotifier\b""").containsMatchIn(code)
                val hasNotify = Regex("""\bnotifyListeners\s*\(""").containsMatchIn(code)
                when {
                    !hasNotifier -> "عرّف الصنف بحيث يرث من ChangeNotifier."
                    !hasNotify -> "استدعِ notifyListeners() بعد تعديل الحالة لإبلاغ الواجهات المستمعة."
                    else -> null
                }
            }
            "fi2" -> {
                val hasJsonOrFutureBuilder = Regex("""\bfromJson\b|\bFutureBuilder\b|\bjsonDecode\b""").containsMatchIn(code)
                if (!hasJsonOrFutureBuilder) {
                    "استخدم factory fromJson لتحويل JSON أو FutureBuilder لعرض البيانات غير المتزامنة."
                } else null
            }
            "fi3" -> {
                val hasAsyncStorage = Regex("""\b(SharedPreferences|Future|async)\b""").containsMatchIn(code)
                val hasClass = Regex("""\bclass\s+[A-Za-z_][A-Za-z0-9_]*""").containsMatchIn(code)
                if (!hasAsyncStorage || !hasClass) {
                    "عرّف صنف تخزين محلي يستخدم Future و async (أو SharedPreferences) لحفظ وقراءة البيانات."
                } else null
            }
            "fi4" -> {
                val hasResponsive = Regex("""\b(LayoutBuilder|MediaQuery|GoRouter)\b""").containsMatchIn(code)
                if (!hasResponsive) {
                    "استخدم LayoutBuilder (مع constraints.maxWidth) أو MediaQuery أو GoRouter للتصميم المتجاوب."
                } else null
            }
            "fi5" -> {
                val hasRiverpod = Regex("""\b(ConsumerWidget|ConsumerStatefulWidget|Notifier|AsyncValue|WidgetRef|Provider)\b|ref\.(watch|read|listen)""").containsMatchIn(code)
                if (!hasRiverpod) {
                    "استخدم نمط Riverpod مثل ConsumerWidget مع ref.watch أو Notifier أو AsyncValue."
                } else null
            }
            "fi6" -> {
                val hasI18nOrRtl = Regex("""\b(Directionality|EdgeInsetsDirectional|TextDirection|Locale|supportedLocales|Intl|DateFormat)\b""").containsMatchIn(code)
                if (!hasI18nOrRtl) {
                    "استخدم Directionality أو EdgeInsetsDirectional أو Locale لدعم العربية RTL والتدويل."
                } else null
            }
            "fi7" -> {
                val hasAbstract = Regex("""\babstract\s+(interface\s+)?class\b""").containsMatchIn(code)
                val hasImplementsOrDi = Regex("""\b(implements|GetIt)\b""").containsMatchIn(code)
                if (!hasAbstract || !hasImplementsOrDi) {
                    "عرّف واجهة مستودع بـ abstract class ونفّذها باستخدام implements (أو سجلها في GetIt)."
                } else null
            }
            "fi8" -> {
                val hasDeviceOrPermission = Regex("""\b(Permission|pickImage|ImagePicker|AppLifecycleState|enum|switch)\b""").containsMatchIn(code)
                if (!hasDeviceOrPermission) {
                    "عالج حالات الأذونات أو التقاط الصور باستخدام enum مع switch أو Permission / pickImage."
                } else null
            }
            "fa1" -> {
                val hasState = Regex("""\bsealed\s+class\b|\babstract\s+class\b""").containsMatchIn(code)
                val hasBlocOrStream = Regex("""\b(Cubit|Bloc|StreamController|emit)\b""").containsMatchIn(code)
                when {
                    !hasState -> "عرّف حالات الشاشة باستخدام sealed class أو abstract class."
                    !hasBlocOrStream -> "أضف Cubit أو StreamController مع دالة emit لإصدار الحالات."
                    else -> null
                }
            }
            "fa2" -> {
                val hasAnim = Regex("""\b(AnimatedContainer|AnimatedOpacity|AnimatedScale|Hero|AnimationController)\b""").containsMatchIn(code)
                if (!hasAnim) {
                    "استخدم AnimatedContainer أو Hero أو AnimationController لإضافة الرسوم المتحركة."
                } else null
            }
            "fa3" -> {
                val hasStreamOrIsolate = Regex("""\b(StreamBuilder|RepaintBoundary)\b|Isolate\.run""").containsMatchIn(code)
                val hasConstOrIsolate = Regex("""\bconst\b|Isolate\.run""").containsMatchIn(code)
                when {
                    !hasStreamOrIsolate -> "استخدم StreamBuilder أو Isolate.run أو RepaintBoundary لتحسين الأداء."
                    !hasConstOrIsolate -> "استخدم const مع العناصر الثابتة لتحسين الأداء."
                    else -> null
                }
            }
            "fa4" -> {
                val hasTestWidgets = Regex("""\btestWidgets\s*\(""").containsMatchIn(code)
                val hasPumpOrExpect = Regex("""\b(pumpWidget|expect)\b""").containsMatchIn(code)
                if (!hasTestWidgets || !hasPumpOrExpect) {
                    "استخدم testWidgets مع tester.pumpWidget و expect لكتابة اختبار واجهة Flutter سليم."
                } else null
            }
            "fa5" -> {
                val hasPainter = Regex("""\bCustomPainter\b""").containsMatchIn(code)
                val hasPaint = Regex("""\bvoid\s+paint\s*\(""").containsMatchIn(code)
                val hasShouldRepaint = Regex("""\bshouldRepaint\s*\(""").containsMatchIn(code)
                when {
                    !hasPainter -> "عرّف صنفاً يرث من CustomPainter."
                    !hasPaint -> "أضف دالة void paint(Canvas canvas, Size size) للرسم على اللوحة."
                    !hasShouldRepaint -> "نفّذ دالة shouldRepaint لتحديد متى يلزم إعادة الرسم."
                    else -> null
                }
            }
            "fa6" -> {
                val hasChannel = Regex("""\b(MethodChannel|EventChannel)\b""").containsMatchIn(code)
                val hasCall = Regex("""\b(invokeMethod|receiveBroadcastStream|PlatformException)\b""").containsMatchIn(code)
                if (!hasChannel || !hasCall) {
                    "استخدم MethodChannel مع invokeMethod (أو EventChannel مع receiveBroadcastStream) للتواصل مع المنصة."
                } else null
            }
            "fa7" -> {
                val hasFirebaseOrSync = Regex("""\b(fromMap|toMap|withConverter|StreamBuilder|FirebaseAuth|FirebaseFirestore)\b""").containsMatchIn(code)
                if (!hasFirebaseOrSync) {
                    "استخدم fromMap/toMap أو withConverter أو StreamBuilder لتمثيل المزامنة السحابية مع Firebase."
                } else null
            }
            "fa8" -> {
                val hasEnv = Regex("""String\.fromEnvironment|\b(AppFlavor|AppEnvironment|Flavor)\b""").containsMatchIn(code)
                if (!hasEnv) {
                    "اقرأ إعدادات البيئة عبر String.fromEnvironment أو عرّف AppFlavor / AppEnvironment."
                } else null
            }
            else -> null
        }
    }

    fun checkLevelQuestionConstructs(questionId: String, code: String): String? {
        return when (questionId) {
            "fqb_1" -> {
                val ok = Regex("""\bStatelessWidget\b""").containsMatchIn(code) &&
                    Regex("""\bScaffold\b""").containsMatchIn(code) &&
                    Regex("""\bText\s*\(""").containsMatchIn(code)
                if (!ok) "تأكد من وراثة StatelessWidget وإرجاع Scaffold يحتوي على Text." else null
            }
            "fqb_2" -> {
                val ok = Regex("""\bStatefulWidget\b""").containsMatchIn(code) &&
                    Regex("""\bsetState\s*\(""").containsMatchIn(code)
                if (!ok) "استخدم StatefulWidget واستدعِ setState(...) لتحديث الحالة." else null
            }
            "fqb_3" -> {
                val ok = Regex("""\b(Row|Column)\b""").containsMatchIn(code) &&
                    Regex("""\bExpanded\b""").containsMatchIn(code)
                if (!ok) "استخدم Row أو Column وبداخلها عنصر Expanded." else null
            }
            "fqb_4" -> {
                val ok = code.contains("ListView.builder") &&
                    Regex("""\bitemBuilder\b""").containsMatchIn(code)
                if (!ok) "استخدم ListView.builder مع الخاصية itemBuilder." else null
            }
            "fqb_5" -> {
                val ok = Regex("""\b(showDialog|showModalBottomSheet|showSnackBar)\b""").containsMatchIn(code) &&
                    Regex("""\b(AlertDialog|SnackBar|BottomSheet|builder|content)\b""").containsMatchIn(code)
                if (!ok) "استخدم showDialog مع AlertDialog أو showModalBottomSheet أو showSnackBar مع SnackBar." else null
            }
            "fqb_6" -> {
                val ok = Regex("""\bCustomScrollView\b""").containsMatchIn(code) &&
                    Regex("""\b(SliverAppBar|SliverList|SliverGrid)\b""").containsMatchIn(code)
                if (!ok) "استخدم CustomScrollView وبداخلها SliverAppBar و SliverList." else null
            }
            "fqi_1" -> {
                val ok = Regex("""\bChangeNotifier\b""").containsMatchIn(code) &&
                    Regex("""\bnotifyListeners\s*\(""").containsMatchIn(code)
                if (!ok) "عرّف صنفاً يرث ChangeNotifier ويستدعي notifyListeners()." else null
            }
            "fqi_2" -> {
                val ok = Regex("""\bfactory\b""").containsMatchIn(code) &&
                    Regex("""\bfromJson\b""").containsMatchIn(code)
                if (!ok) "أضف منشئ factory ...fromJson(Map<String, dynamic> json)." else null
            }
            "fqi_3" -> {
                val ok = Regex("""\bFutureBuilder\b""").containsMatchIn(code) &&
                    Regex("""\bbuilder\b""").containsMatchIn(code)
                if (!ok) "استخدم FutureBuilder مع الخاصية builder." else null
            }
            "fqi_4" -> {
                val ok = Regex("""\bLayoutBuilder\b""").containsMatchIn(code) &&
                    code.contains("maxWidth")
                if (!ok) "استخدم LayoutBuilder وافحص constraints.maxWidth." else null
            }
            "fqi_5" -> {
                val ok = Regex("""\babstract\s+(interface\s+)?class\b""").containsMatchIn(code) &&
                    Regex("""\bimplements\b""").containsMatchIn(code)
                if (!ok) "عرّف abstract class لمستودع ونفّذه بـ implements ثم احقنه عبر المنشئ." else null
            }
            "fqi_6" -> {
                val ok = Regex("""\b(Directionality|EdgeInsetsDirectional|TextDirection\.rtl|Locale)\b""").containsMatchIn(code)
                if (!ok) "استخدم Directionality أو EdgeInsetsDirectional أو TextDirection.rtl لدعم العربية RTL." else null
            }
            "fqa_1" -> {
                val ok = Regex("""\bsealed\s+class\b""").containsMatchIn(code) &&
                    Regex("""\b(Cubit|emit|StreamController)\b""").containsMatchIn(code)
                if (!ok) "عرّف حالات sealed class مع Cubit أو StreamController و emit." else null
            }
            "fqa_2" -> {
                val ok = Regex("""\bAnimatedContainer\b""").containsMatchIn(code) &&
                    Regex("""\bduration\b""").containsMatchIn(code)
                if (!ok) "استخدم AnimatedContainer مع تحديد الخاصية duration." else null
            }
            "fqa_3" -> {
                val ok = Regex("""\bStreamBuilder\b""").containsMatchIn(code) &&
                    Regex("""\bstream\b""").containsMatchIn(code)
                if (!ok) "استخدم StreamBuilder مع تمرير stream و builder." else null
            }
            "fqa_4" -> {
                val ok = Regex("""\btestWidgets\b""").containsMatchIn(code) &&
                    Regex("""\bpumpWidget\b""").containsMatchIn(code) &&
                    Regex("""\bexpect\b""").containsMatchIn(code)
                if (!ok) "استخدم testWidgets مع tester.pumpWidget و expect." else null
            }
            "fqa_5" -> {
                val ok = Regex("""\bCustomPainter\b""").containsMatchIn(code) &&
                    Regex("""\bvoid\s+paint\s*\(""").containsMatchIn(code) &&
                    Regex("""\bshouldRepaint\s*\(""").containsMatchIn(code)
                if (!ok) "عرّف صنفاً يرث CustomPainter وينفذ paint و shouldRepaint." else null
            }
            "fqa_6" -> {
                val ok = (Regex("""\bMethodChannel\b""").containsMatchIn(code) &&
                    Regex("""\binvokeMethod\b""").containsMatchIn(code)) ||
                    code.contains("String.fromEnvironment")
                if (!ok) "استخدم MethodChannel مع invokeMethod أو String.fromEnvironment." else null
            }
            else -> null
        }
    }

    fun checkProjectConstructs(projectId: String, code: String): String? {
        return when (projectId) {
            "flutter_proj_beginner" -> {
                val hasStateful = Regex("""\bStatefulWidget\b""").containsMatchIn(code) &&
                    Regex("""\bsetState\s*\(""").containsMatchIn(code)
                val hasUi = Regex("""\bScaffold\b""").containsMatchIn(code) &&
                    code.contains("ListView.builder")
                if (!hasStateful || !hasUi) {
                    "يتطلب مشروع مبتدئ Flutter استخدام StatefulWidget مع setState و Scaffold و ListView.builder."
                } else null
            }
            "flutter_proj_intermediate" -> {
                val hasJson = Regex("""\bfromJson\b""").containsMatchIn(code)
                val hasNotifier = Regex("""\bChangeNotifier\b""").containsMatchIn(code) &&
                    Regex("""\bnotifyListeners\s*\(""").containsMatchIn(code)
                val hasFutureAndLayout = Regex("""\bFutureBuilder\b""").containsMatchIn(code) &&
                    Regex("""\bLayoutBuilder\b""").containsMatchIn(code)
                if (!hasJson || !hasNotifier || !hasFutureAndLayout) {
                    "تأكد من تضمين fromJson و ChangeNotifier/notifyListeners و FutureBuilder و LayoutBuilder."
                } else null
            }
            "flutter_proj_advanced" -> {
                val hasSealed = Regex("""\bsealed\s+class\b""").containsMatchIn(code)
                val hasStreamState = Regex("""\b(StreamController|Cubit|emit)\b""").containsMatchIn(code) &&
                    Regex("""\bStreamBuilder\b""").containsMatchIn(code)
                val hasAnim = Regex("""\bAnimatedContainer\b""").containsMatchIn(code)
                if (!hasSealed || !hasStreamState || !hasAnim) {
                    "يتطلب مشروع متقدم Flutter الجمع بين sealed class و Cubit/StreamController و StreamBuilder و AnimatedContainer."
                } else null
            }
            "flutter_proj_capstone" -> {
                val hasModel = Regex("""\bfromJson\b""").containsMatchIn(code)
                val hasStateMgmt = Regex("""\b(ChangeNotifier|notifyListeners|Cubit|StreamController|StreamBuilder)\b""").containsMatchIn(code)
                val hasUiList = Regex("""\bScaffold\b""").containsMatchIn(code) &&
                    Regex("""ListView\.builder|GridView""").containsMatchIn(code)
                val hasResponsive = Regex("""\bLayoutBuilder\b""").containsMatchIn(code)
                if (!hasModel || !hasStateMgmt || !hasUiList || !hasResponsive) {
                    "مشروع التخرج لـ Flutter يتطلب نموذجاً بـ fromJson، وإدارة حالة (ChangeNotifier أو Cubit/Stream)، و Scaffold مع ListView.builder/GridView و LayoutBuilder."
                } else null
            }
            else -> null
        }
    }
}
