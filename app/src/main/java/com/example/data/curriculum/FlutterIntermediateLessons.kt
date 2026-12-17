package com.example.data.curriculum

val flutterIntermediateLessonsList = listOf(
    DartLesson(
        id = "fi1",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 1,
        title = "إدارة الحالة المتقدمة (ChangeNotifier, Provider & Selector)",
        subtitle = "فصل منطق الأعمال عن الواجهة والتحكم الدقيق في نطاق إعادة البناء",
        durationMinutes = 25,
        coreConcept = "عندما تتشارك عدة شاشات نفس الحالة (مثل سلة المشتريات أو حساب الطالب) يصبح setState غير كافٍ. عبر ChangeNotifier مع Provider نرفع الحالة إلى Controller مستقل، ونستدعي notifyListeners() لتحديث الأجزاء المستمعة فقط بكفاءة عالية.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تصميم Controller نظيف يرث ChangeNotifier",
                explanation = "نخفي القوائم والحقول بـ private (_) ونكشفها عبر getters غير قابلة للتعديل مثل List.unmodifiable(_items) لضمان أن كل تعديل يمر بدوال الـ Controller ويستدعي notifyListeners().",
                tip = "استخدم ValueNotifier<T> و ValueListenableBuilder للحالات البسيطة المكونة من قيمة واحدة بدون كتابة صنف كامل."
            ),
            DeepDiveSection(
                title = "الفرق الجوهري بين context.watch و context.read و context.select",
                explanation = "يعيد context.watch<T>() بناء الواجهة عند أي تغيير، بينما context.read<T>() يقرأ الكائن مرة واحدة داخل onPressed دون استماع. أما context.select<Cart, int>((c) => c.count) فيعيد البناء فقط إذا تغير العدد بالذات.",
                tip = "لا تستدعِ context.watch داخل onPressed أو initState أبداً؛ استخدم context.read هناك."
            ),
            DeepDiveSection(
                title = "تقليص إعادة البناء باستخدام Consumer و child الثابت",
                explanation = "يمرر Consumer معامل child اختياري يُبنى مرة واحدة ولا يُعاد بناؤه عند تغير البيانات، وهو مثالي للأيقونات والصور الثابتة داخل بطاقة متغيرة الأرقام.",
                tip = "ضع ChangeNotifierProvider في أقرب أب مشترك للشاشات التي تحتاج الحالة، وليس بالضرورة في جذر التطبيق دائماً."
            ),
            DeepDiveSection(
                title = "تنظيم أكثر من مزوّد بـ MultiProvider و ProxyProvider",
                explanation = "عندما يعتمد مزوّد (مثل OrdersController) على مزوّد آخر (مثل AuthController)، نجمعهم في MultiProvider ونربط الاعتمادية بـ ChangeNotifierProxyProvider لضمان تحديث التابعين عند تسجيل الخروج.",
                tip = "تذكّر تحرير أي StreamSubscription داخل دالة dispose() الخاصة بالـ ChangeNotifier."
            ),
            DeepDiveSection(
                title = "اختبار ChangeNotifier بوحدة اختبار مستقلة",
                explanation = "لأن ChangeNotifier لا يعتمد على شجرة Widgets، يمكن اختباره مباشرة بـ test() والتحقق من تغير القيم وعدد مرات استدعاء المستمعين خلال أجزاء من الثانية.",
                tip = "أضف دالة reset() في Controllers الجلسة لمسح بيانات المستخدم بأمان عند تسجيل الخروج."
            )
        ),
        codeExample = """
import 'package:flutter/foundation.dart';

class CartController extends ChangeNotifier {
  final List<String> _items = [];
  List<String> get items => List.unmodifiable(_items);
  int get count => _items.length;

  void addItem(String product) {
    _items.add(product);
    notifyListeners();
  }

  void removeAt(int index) {
    if (index >= 0 && index < _items.length) {
      _items.removeAt(index);
      notifyListeners();
    }
  }

  void clear() {
    if (_items.isEmpty) return;
    _items.clear();
    notifyListeners();
  }
}

void main() {
  final cart = CartController();
  cart.addListener(() => print('عدد عناصر السلة الآن: ${'$'}{cart.count}'));
  cart.addItem('كتاب Flutter الاحترافي');
  cart.addItem('دورة إدارة الحالة');
}
""".trimIndent(),
        expectedOutput = "عدد عناصر السلة الآن: 1\nعدد عناصر السلة الآن: 2",
        quiz = LessonQuiz(
            question = "أي دالة نستخدمها داخل Provider للاستماع لتغير حقل محدد فقط داخل ChangeNotifier وتجنب إعادة البناء الزائدة؟",
            options = listOf("context.select", "context.read", "context.rebuild", "context.dispose"),
            correctIndex = 0,
            explanationAr = "context.select يعيد بناء الواجهة فقط عندما تتغير القيمة المحددة التي اخترتها."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fi2",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 2,
        title = "الشبكات و REST APIs وتحويل JSON (http, Dio & FutureBuilder)",
        subtitle = "جلب وإرسال البيانات بأمان مع Interceptors، معالجة الأخطاء، و Pagination",
        durationMinutes = 27,
        coreConcept = "يتواصل تطبيق Flutter مع الخوادم عبر REST APIs باستخدام http أو Dio. نحوّل استجابات JSON إلى نماذج Dart قوية الأنواع عبر factory fromJson و toJson، وندير حالات الانتظار والخطأ والبيانات الفارغة بوضوح عبر FutureBuilder أو Controllers.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تحويل JSON الآمن (fromJson / toJson & json_serializable)",
                explanation = "بدلاً من الوصول العشوائي لخرائط json['price'] التي قد تنهار عند تغير نوع الحقل، نكتب factory Course.fromJson يحوّل الأرقام بأمان بـ (json['price'] as num?)?.toDouble() ?? 0.0 ويوفر قيماً افتراضية.",
                tip = "في المشاريع المتوسطة والكبيرة استخدم json_serializable أو freezed لتوليد كود التحويل تلقائياً دون أخطاء إملائية."
            ),
            DeepDiveSection(
                title = "قوة حزمة Dio مع Interceptors و CancelToken",
                explanation = "تضيف Dio مزايا إنتاجية مهمة: BaseOptions لتوحيد الرابط الأساسي والمهل الزمنية (connectTimeout)، و Interceptors لإرفاق Authorization Bearer Token تلقائياً وتجديده عند 401، و CancelToken لإلغاء الطلبات عند مغادرة الشاشة.",
                tip = "لا تطبع رؤوس التوثيق (Authorization headers) في سجلات الإنتاج أبداً."
            ),
            DeepDiveSection(
                title = "حالات FutureBuilder الأربع وتفادي إعادة الطلب",
                explanation = "داخل builder نفحص: 1) الانتظار (ConnectionState.waiting)، 2) الخطأ (snapshot.hasError) مع زر إعادة المحاولة، 3) البيانات الفارغة، 4) العرض الناجح. خزّن الـ Future في متغير داخل initState حتى لا يُعاد استدعاء الـ API مع كل setState.",
                tip = "أضف زر «إعادة المحاولة» يحدّث متغير الـ Future داخل setState عند فشل الاتصال."
            ),
            DeepDiveSection(
                title = "تغليف الأخطاء في طبقة Repository",
                explanation = "حوّل استثناءات الشبكة (SocketException, TimeoutException, HTTP 500) داخل طبقة الـ Repository إلى أخطاء مفهومة للمستخدم (AppFailure) بدلاً من عرض رسالة تقنية خام في الواجهة.",
                tip = "استخدم نمط Result<T> أو sealed class لإرجاع النجاح أو الفشل بوضوح تام."
            )
        ),
        codeExample = """
import 'package:flutter/material.dart';

class CourseModel {
  final String id;
  final String title;
  final int lessons;
  const CourseModel({required this.id, required this.title, required this.lessons});

  factory CourseModel.fromJson(Map<String, dynamic> json) => CourseModel(
        id: json['id'] as String? ?? '',
        title: json['title'] as String? ?? 'دورة بدون عنوان',
        lessons: (json['lessons'] as num?)?.toInt() ?? 0,
      );

  Map<String, dynamic> toJson() => {'id': id, 'title': title, 'lessons': lessons};
}

class CourseFutureView extends StatelessWidget {
  final Future<CourseModel> courseFuture;
  final VoidCallback onRetry;
  const CourseFutureView({super.key, required this.courseFuture, required this.onRetry});

  @override
  Widget build(BuildContext context) {
    return FutureBuilder<CourseModel>(
      future: courseFuture,
      builder: (context, snapshot) {
        if (snapshot.connectionState == ConnectionState.waiting) {
          return const Center(child: CircularProgressIndicator());
        }
        if (snapshot.hasError) {
          return Center(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                const Text('تعذر تحميل البيانات من الخادم'),
                const SizedBox(height: 8),
                OutlinedButton(onPressed: onRetry, child: const Text('إعادة المحاولة')),
              ],
            ),
          );
        }
        final course = snapshot.data!;
        return ListTile(
          title: Text(course.title),
          subtitle: Text('${'$'}{course.lessons} دروس تطبيقية'),
        );
      },
    );
  }
}
""".trimIndent(),
        expectedOutput = "يعرض مؤشر التحميل ثم بيانات الدورة المحولة من JSON، أو رسالة خطأ مع زر إعادة المحاولة عند الفشل.",
        quiz = LessonQuiz(
            question = "لماذا يجب حفظ الـ Future في متغير داخل initState بدلاً من استدعاء الدالة مباشرة داخل build مع FutureBuilder؟",
            options = listOf(
                "لمنع إعادة إرسال طلب الشبكة مع كل إعادة بناء للواجهة",
                "لأن FutureBuilder لا يعمل مع دوال async",
                "لتعطيل التحقق من الأخطاء",
                "لأن initState أسرع من JSON"
            ),
            correctIndex = 0,
            explanationAr = "إنشاء Future جديد داخل build يعيد تنفيذ طلب الشبكة في كل مرة يُعاد فيها رسم الشاشة."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fi3",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 3,
        title = "التخزين المحلي و Offline-First (SharedPreferences, SecureStorage & SQLite)",
        subtitle = "اختيار أداة التخزين المناسبة وحفظ البيانات الحساسة وبناء تطبيق يعمل بدون إنترنت",
        durationMinutes = 25,
        coreConcept = "يعتمد التخزين المحلي الاحترافي في Flutter على اختيار الأداة الصحيحة لكل نوع بيانات: SharedPreferences للتفضيلات البسيطة، flutter_secure_storage للتوكنات والمفاتيح المشفرة، و SQLite (sqflite / Drift) للجداول العلائقية والبحث السريع والعمل Offline-First.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "حفظ الإعدادات الخفيفة بـ SharedPreferences",
                explanation = "تخزن أزواج مفتاح-قيمة (bool, int, double, String, List<String>) بشكل غير متزامن. مناسبة لوضع الثيم واللغة وحالة إتمام شاشات الترحيب.",
                tip = "استخدم SharedPreferencesAsync في الإصدارات الحديثة لتجنب مشاكل تزامن الذاكرة المؤقتة."
            ),
            DeepDiveSection(
                title = "حماية التوكنات بـ flutter_secure_storage",
                explanation = "يخزّن القيم مشفرة داخل Android Keystore و iOS Keychain، لذلك هو المكان الوحيد المعتمد لحفظ رموز الجلسة (Refresh Token) أو البيانات السرية على الجهاز.",
                tip = "لا تحفظ كلمات المرور الخام أو مفاتيح API السرية داخل SharedPreferences أبداً."
            ),
            DeepDiveSection(
                title = "قواعد البيانات العلائقية وترحيل الجداول (SQLite / Drift)",
                explanation = "تتيح sqflite و Drift كتابة استعلامات مفهرسة بـ Parameterized Queries مثل where: 'id = ?', whereArgs: [id] لمنع SQL Injection، مع إدارة تغييرات المخطط عبر onUpgrade(db, oldVersion, newVersion).",
                tip = "توفر Drift استعلامات Stream تفاعلية تتحدث تلقائياً في الواجهة فور تعديل أي صف في الجدول."
            ),
            DeepDiveSection(
                title = "استراتيجية Cache-Then-Network للعمل دون إنترنت",
                explanation = "عند فتح الشاشة نعرض البيانات المخزنة محلياً خلال أقل من 50ms، وبالتوازي نطلب التحديث من الخادم ونحفظه في القاعدة المحلية ليُحدّث الواجهة بسلاسة دون انتظار مزعج.",
                tip = "خزّن طابعاً زمنياً (lastSyncedAt) ومؤشراً لحالة المزامنة (pendingSync) للعمليات المنفذة بدون إنترنت."
            )
        ),
        codeExample = """
abstract class PreferencesStore {
  Future<void> saveDarkMode(bool enabled);
  Future<bool> isDarkMode();
  Future<void> saveLastSyncMillis(int epochMillis);
  Future<int> getLastSyncMillis();
}

class InMemoryPrefsStore implements PreferencesStore {
  final Map<String, Object> _box = {};

  @override
  Future<void> saveDarkMode(bool enabled) async => _box['dark_mode'] = enabled;

  @override
  Future<bool> isDarkMode() async => (_box['dark_mode'] as bool?) ?? false;

  @override
  Future<void> saveLastSyncMillis(int epochMillis) async => _box['last_sync'] = epochMillis;

  @override
  Future<int> getLastSyncMillis() async => (_box['last_sync'] as int?) ?? 0;
}

Future<void> main() async {
  final store = InMemoryPrefsStore();
  await store.saveDarkMode(true);
  await store.saveLastSyncMillis(1700000000000);
  print('الوضع الداكن: ${'$'}{await store.isDarkMode()} | آخر مزامنة: ${'$'}{await store.getLastSyncMillis()}');
}
""".trimIndent(),
        expectedOutput = "الوضع الداكن: true | آخر مزامنة: 1700000000000",
        quiz = LessonQuiz(
            question = "أين يجب تخزين رمز الجلسة الحساس (Auth Token) على جهاز المستخدم في تطبيق Flutter؟",
            options = listOf("flutter_secure_storage", "ملف نصي مكشوف", "SharedPreferences", "متغير عام في main.dart"),
            correctIndex = 0,
            explanationAr = "flutter_secure_storage يشفر البيانات باستخدام Keystore في أندرويد و Keychain في iOS."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fi4",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 4,
        title = "التصميم المتجاوب والتوجيه المتقدم (LayoutBuilder, Adaptive UI & GoRouter)",
        subtitle = "تكييف التطبيق للهاتف والتابلت والويب وبناء مسارات عميقة محمية بـ GoRouter",
        durationMinutes = 25,
        coreConcept = "من قاعدة كود واحدة يعمل تطبيق Flutter على الهاتف والتابلت والشاشات القابلة للطي والويب. يتيح LayoutBuilder تبديل الهيكل حسب العرض المتاح (NavigationBar مقابل NavigationRail)، بينما يدير GoRouter الروابط العميقة، ShellRoute، وحماية المسارات عبر redirect.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الفرق بين LayoutBuilder و MediaQuery.sizeOf",
                explanation = "يعيد MediaQuery.sizeOf(context) أبعاد النافذة الكلية دون الاستماع لتغير الكيبورد، بينما يمنحك LayoutBuilder القيود الفعلية للحاوية الحالية (constraints.maxWidth) وهو الأدق في وضع الشاشة المقسمة (Split-Screen).",
                tip = "تجنب MediaQuery.of(context).size داخل العناصر العميقة لأنها تعيد البناء عند ظهور لوحة المفاتيح."
            ),
            DeepDiveSection(
                title = "نقاط التوقف القياسية (Compact, Medium, Expanded)",
                explanation = "أقل من 600dp للهواتف (NavigationBar سفلي وعمود واحد)، بين 600 و 840dp للتابلت المتوسط (NavigationRail جانبي وشبكة عمودين)، وأكبر من 840dp لعرض Master-Detail بصفحتين متجاورتين.",
                tip = "قيّد عرض النماذج والمقالات على الشاشات العريضة بـ ConstrainedBox(constraints: BoxConstraints(maxWidth: 680))."
            ),
            DeepDiveSection(
                title = "التوجيه التصريحي والروابط العميقة بـ GoRouter",
                explanation = "يعرّف GoRouter شجرة المسارات بوضوح مثل /courses/:courseId، ويدعم قراءة المعاملات عبر state.pathParameters['courseId']، والانتقال الآمن بـ context.go(...) و context.push(...).",
                tip = "استخدم StatefulShellRoute.indexedStack للحفاظ على حالة كل تبويب في NavigationBar مع روابط عميقة."
            ),
            DeepDiveSection(
                title = "حماية المسارات (Route Guards) عبر redirect",
                explanation = "بدلاً من فحص تسجيل الدخول داخل كل شاشة، نكتب دالة redirect مركزية في GoRouter تعيد توجيه غير المسجلين إلى /login وتعيدهم تلقائياً لوجهتهم بعد الدخول.",
                tip = "مرر refreshListenable: authNotifier إلى GoRouter ليعيد تقييم الحماية تلقائياً عند تسجيل الدخول أو الخروج."
            )
        ),
        codeExample = """
import 'package:flutter/material.dart';

class ResponsiveCoursesShell extends StatelessWidget {
  final int selectedIndex;
  final ValueChanged<int> onSelect;
  const ResponsiveCoursesShell({
    super.key,
    required this.selectedIndex,
    required this.onSelect,
  });

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        final isExpanded = constraints.maxWidth >= 600;
        if (isExpanded) {
          return Scaffold(
            body: Row(
              children: [
                NavigationRail(
                  selectedIndex: selectedIndex,
                  onDestinationSelected: onSelect,
                  labelType: NavigationRailLabelType.all,
                  destinations: const [
                    NavigationRailDestination(icon: Icon(Icons.school), label: Text('الدروس')),
                    NavigationRailDestination(icon: Icon(Icons.folder), label: Text('المشاريع')),
                  ],
                ),
                const VerticalDivider(width: 1),
                const Expanded(child: Center(child: Text('عرض التابلت المتجاوب'))),
              ],
            ),
          );
        }
        return Scaffold(
          body: const Center(child: Text('عرض الهاتف المدمج')),
          bottomNavigationBar: NavigationBar(
            selectedIndex: selectedIndex,
            onDestinationSelected: onSelect,
            destinations: const [
              NavigationDestination(icon: Icon(Icons.school), label: 'الدروس'),
              NavigationDestination(icon: Icon(Icons.folder), label: 'المشاريع'),
            ],
          ),
        );
      },
    );
  }
}
""".trimIndent(),
        expectedOutput = "يبدّل تلقائياً بين NavigationRail جانبي عند عرض >= 600dp و NavigationBar سفلي على الهواتف.",
        quiz = LessonQuiz(
            question = "أي ميزة في GoRouter تُستخدم لفحص تسجيل دخول المستخدم وإعادة توجيهه مركزياً قبل فتح الشاشات المحمية؟",
            options = listOf("redirect", "navigatorKey", "initialLocation", "errorBuilder"),
            correctIndex = 0,
            explanationAr = "دالة redirect في GoRouter تعمل كحارس مركزي يفحص حالة التوثيق قبل السماح بفتح أي مسار."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fi5",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 5,
        title = "إدارة الحالة الحديثة بـ Riverpod (Providers, Notifier & AsyncValue)",
        subtitle = "إدارة حالة آمنة وقت الترجمة بدون الاعتماد على BuildContext ومعالجة احترافية للبيانات غير المتزامنة",
        durationMinutes = 26,
        coreConcept = "يحل Riverpod قيود Provider التقليدي مثل أخطاء ProviderNotFoundException في وقت التشغيل. يعتمد على ProviderScope في جذر التطبيق، و ConsumerWidget مع كائن ref لقراءة ومراقبة الحالات، و AsyncValue لمعالجة حالات التحميل والبيانات والخطأ في سطر واحد عبر when().",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "لماذا يتفوق Riverpod على Provider التقليدي؟",
                explanation = "لا يعتمد Riverpod على شجرة الـ BuildContext لإيجاد الـ Provider، فيكتشف أخطاء الأنواع وقت الترجمة (Compile-time Safe)، ويسمح بدمج عدة Providers بسهولة، ويدعم التخلص التلقائي من الحالة عبر autoDispose.",
                tip = "ضع ProviderScope(child: const MyApp()) في دالة runApp لتهيئة حاوية Riverpod."
            ),
            DeepDiveSection(
                title = "أنواع الـ Providers الأساسية في Riverpod 2",
                explanation = "Provider للقيم الثابتة والمستودعات، NotifierProvider للحالات المتزامنة القابلة للتعديل، و AsyncNotifierProvider أو FutureProvider للعمليات غير المتزامنة، و StreamProvider للتدفقات اللحظية.",
                tip = "استخدم ref.watch داخل build، و ref.read داخل ردود الأفعال (onPressed)، و ref.listen للتنبيهات و SnackBar."
            ),
            DeepDiveSection(
                title = "التعامل الأنيق مع AsyncValue.when",
                explanation = "تُغلف بيانات FutureProvider و AsyncNotifier داخل AsyncValue<T> التي تُجبرك على معالجة الحالات الثلاث: data(value) و loading() و error(err, stack) بوضوح تام دون أي null crashes.",
                tip = "يمكنك استخدام skipLoadingOnRefresh: false عند تنفيذ سحب للتحديث لإظهار حالة التحديث."
            ),
            DeepDiveSection(
                title = "تخصيص الـ Providers بالمعاملات (.family) والتنظيف التلقائي (.autoDispose)",
                explanation = "تسمح .family بتمرير معرّف الدرس أو المنتج مثل courseProvider('fb5')، بينما تحرر .autoDispose الذاكرة تلقائياً بمجرد إغلاق الشاشة وعدم وجود مستمعين.",
                tip = "عند كتابة اختبارات، مرر overrides داخل ProviderContainer لاستبدال الـ Repository بسهولة تامة."
            )
        ),
        codeExample = """
import 'package:flutter/material.dart';

// محاكاة واضحة لنمط AsyncValue و Notifier المستخدم في Riverpod
sealed class AsyncValue<T> {
  const AsyncValue();
  R when<R>({
    required R Function(T data) data,
    required R Function() loading,
    required R Function(Object error) error,
  }) => switch (this) {
        AsyncData<T>(value: final v) => data(v),
        AsyncLoading<T>() => loading(),
        AsyncError<T>(err: final e) => error(e),
      };
}

class AsyncData<T> extends AsyncValue<T> {
  final T value;
  const AsyncData(this.value);
}

class AsyncLoading<T> extends AsyncValue<T> {
  const AsyncLoading();
}

class AsyncError<T> extends AsyncValue<T> {
  final Object err;
  const AsyncError(this.err);
}

class RiverpodStyleCoursesView extends StatelessWidget {
  final AsyncValue<List<String>> coursesState;
  const RiverpodStyleCoursesView({super.key, required this.coursesState});

  @override
  Widget build(BuildContext context) {
    return coursesState.when(
      loading: () => const Center(child: CircularProgressIndicator()),
      error: (err) => Center(child: Text('حدث خطأ: ${'$'}err')),
      data: (list) => ListView.builder(
        itemCount: list.length,
        itemBuilder: (_, i) => ListTile(title: Text(list[i])),
      ),
    );
  }
}
""".trimIndent(),
        expectedOutput = "عرض أنيق يغطي حالات التحميل والخطأ والبيانات عبر نمط AsyncValue.when المستخدم في Riverpod.",
        quiz = LessonQuiz(
            question = "أي دالة على كائن ref في Riverpod تُستخدم لعرض SnackBar أو التنقل عند تغير حالة معينة دون إعادة بناء الواجهة؟",
            options = listOf("ref.listen", "ref.watch", "ref.dispose", "ref.mount"),
            correctIndex = 0,
            explanationAr = "ref.listen مخصصة للتأثيرات الجانبية مثل عرض SnackBar أو Dialog عند تغير قيمة الـ Provider."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fi6",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 6,
        title = "التدويل وتعدد اللغات ودعم العربية RTL (Localization, ARB & intl)",
        subtitle = "بناء تطبيقات متعددة اللغات بملفات ARB وتنسيق التواريخ والعملات والأرقام",
        durationMinutes = 22,
        coreConcept = "يدعم Flutter التدويل (i18n/l10n) بشكل أصيل عبر حزمة flutter_localizations وملفات ARB (app_ar.arb و app_en.arb) التي تولّد فئة AppLocalizations آمنة الأنواع، مع قلب تلقائي لاتجاه الواجهة (RTL) وتنسيق التواريخ والعملات عبر intl.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تفعيل التدويل وملفات ARB في مشروع Flutter",
                explanation = "نضيف flutter_localizations و intl في pubspec.yaml مع generate: true، ثم ننشئ ملفات app_ar.arb و app_en.arb ليولّد Flutter فئة AppLocalizations.of(context)! تلقائياً.",
                tip = "استخدم معاملات ديناميكية داخل ملفات ARB مثل «مرحباً {name}» وصيغ الجمع (plural) للعربية بدقة."
            ),
            DeepDiveSection(
                title = "ضبط localizationsDelegates و supportedLocales",
                explanation = "نمرر GlobalMaterialLocalizations.delegate و GlobalWidgetsLocalizations.delegate و GlobalCupertinoLocalizations.delegate إلى MaterialApp فيتقلب اتجاه الشاشة والتواريخ وأزرار الرجوع تلقائياً عند اختيار Locale('ar').",
                tip = "تحقق من Directionality.of(context) == TextDirection.rtl عندما تحتاج سلوكاً خاصاً بالاتجاه."
            ),
            DeepDiveSection(
                title = "كتابة تخطيطات محايدة الاتجاه (Directional Widgets)",
                explanation = "استخدم دائماً EdgeInsetsDirectional و AlignmentDirectional و PositionedDirectional و BorderRadiusDirectional بدلاً من left/right حتى يبدو التطبيق مثالياً بالعربية والإنجليزية بدون أي كود شرطي.",
                tip = "للأكواد البرمجية وأرقام الهاتف والبريد، غلف النص بـ Directionality(textDirection: TextDirection.ltr, ...) داخل الواجهة العربية."
            ),
            DeepDiveSection(
                title = "تنسيق العملات والتواريخ عبر حزمة intl",
                explanation = "يوفر DateFormat.yMMMd('ar') و NumberFormat.currency(locale: 'ar_SA', symbol: 'ر.س') تنسيقاً محلياً دقيقاً بدلاً من دمج النصوص يدوياً.",
                tip = "احفظ اللغة المختارة في SharedPreferences ومررها لخاصية locale في MaterialApp للتبديل الفوري دون إعادة تشغيل."
            )
        ),
        codeExample = """
import 'package:flutter/material.dart';

class LocalizedAppShell extends StatelessWidget {
  final Locale currentLocale;
  const LocalizedAppShell({super.key, required this.currentLocale});

  @override
  Widget build(BuildContext context) {
    final isArabic = currentLocale.languageCode == 'ar';
    return MaterialApp(
      locale: currentLocale,
      supportedLocales: const [Locale('ar'), Locale('en')],
      home: Directionality(
        textDirection: isArabic ? TextDirection.rtl : TextDirection.ltr,
        child: Scaffold(
          appBar: AppBar(title: Text(isArabic ? 'أكاديمية فلاتر' : 'Flutter Academy')),
          body: Padding(
            padding: const EdgeInsetsDirectional.only(start: 20, end: 20, top: 16),
            child: Align(
              alignment: AlignmentDirectional.topStart,
              child: Text(isArabic ? 'واجهة تدعم العربية RTL بالكامل' : 'Full LTR/RTL Support'),
            ),
          ),
        ),
      ),
    );
  }
}
""".trimIndent(),
        expectedOutput = "تطبيق يبدّل اللغة واتجاه الواجهة والهوامش تلقائياً بين العربية RTL والإنجليزية LTR.",
        quiz = LessonQuiz(
            question = "أي فئة هوامش نستخدمها لضمان انعكاس المسافات تلقائياً بين العربية (RTL) والإنجليزية (LTR)؟",
            options = listOf("EdgeInsetsDirectional", "EdgeInsetsFixed", "PaddingLeftOnly", "MarginLTR"),
            correctIndex = 0,
            explanationAr = "EdgeInsetsDirectional تستخدم start و end بدلاً من left و right فتنعكس تلقائياً مع اتجاه اللغة."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fi7",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 7,
        title = "حقن الاعتماديات ونمط المستودع (Dependency Injection, GetIt & Repository)",
        subtitle = "فك الارتباط بين الطبقات لتسهيل الصيانة والاختبار وتبديل مصادر البيانات بسطر واحد",
        durationMinutes = 24,
        coreConcept = "عندما تنشئ الشاشة ApiClient بداخلها مباشرة يصبح الكود متشابكاً ويستحيل اختباره بدون إنترنت. بحقن الاعتماديات (Constructor Injection أو GetIt) مع نمط Repository تعتمد الشاشات على عقود مجردة (abstract interface class) ويمكن تبديل التنفيذ الحقيقي بوهمي بسهولة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "مبدأ انقلاب الاعتمادية (Dependency Inversion)",
                explanation = "تعتمد الطبقات العليا (UI و Controllers) على واجهة مجردة مثل CoursesRepository وليس على تفاصيل http أو Firestore. بذلك إذا غيرت الخادم لاحقاً لا تمس سطراً واحداً في شاشات الواجهة.",
                tip = "عرّف العقود بـ abstract interface class في Dart 3 لفرض الفصل الصارم."
            ),
            DeepDiveSection(
                title = "الحقن عبر المنشئ (Constructor Injection) مقابل Service Locator (GetIt)",
                explanation = "Constructor Injection هو الأوضح والأسهل تتبعاً للمكونات الصغيرة، بينما يوفّر GetIt تسجيلاً مركزياً عبر registerLazySingleton للخدمات المشتركة (مثل AuthService و DioClient) و registerFactory للـ Controllers المتجددة.",
                tip = "فضّل تمرير الاعتماديات عبر المنشئ في الـ ViewModels و الـ Cubits، واستخدم GetIt في نقطة التجميع (Composition Root) فقط."
            ),
            DeepDiveSection(
                title = "توحيد المصادر في Repository (Remote + Local DataSource)",
                explanation = "يجمع الـ Repository بين RemoteDataSource (الشبكة) و LocalDataSource (الذاكرة المحلية)، ويقرر متى يجلب من الكاش ومتى يحدّث من الخادم بشفافية كاملة أمام الواجهة.",
                tip = "اجعل كل DataSource مسؤولاً عن مصدر واحد فقط (Single Responsibility Principle)."
            ),
            DeepDiveSection(
                title = "سهولة الاختبار عبر Fake Repositories",
                explanation = "عند اختبار Controller لا تحتاج خادماً حقيقياً؛ يكفي تمرير FakeCoursesRepository يعيد بيانات فورية لتختبر كل حالات النجاح والخطأ بسرعة فائقة.",
                tip = "استخدم registerSingletonAsync في GetIt للخدمات التي تحتاج تهيئة غير متزامنة مثل SharedPreferences."
            )
        ),
        codeExample = """
abstract interface class CoursesRepository {
  Future<List<String>> fetchAll();
}

class RemoteCoursesRepository implements CoursesRepository {
  @override
  Future<List<String>> fetchAll() async => ['Flutter DI', 'Repository Pattern'];
}

class FakeCoursesRepository implements CoursesRepository {
  @override
  Future<List<String>> fetchAll() async => ['بيانات اختبار فورية'];
}

class CoursesService {
  final CoursesRepository repository;
  const CoursesService(this.repository);

  Future<int> loadCount() async => (await repository.fetchAll()).length;
}

Future<void> main() async {
  final prodService = CoursesService(RemoteCoursesRepository());
  final testService = CoursesService(FakeCoursesRepository());
  print('الإنتاج: ${'$'}{await prodService.loadCount()} | الاختبار: ${'$'}{await testService.loadCount()}');
}
""".trimIndent(),
        expectedOutput = "الإنتاج: 2 | الاختبار: 1",
        quiz = LessonQuiz(
            question = "ما الفائدة الأساسية من اعتماد Controllers على واجهة abstract Repository وتمريرها عبر المنشئ؟",
            options = listOf(
                "فصل منطق الأعمال عن تفاصيل الشبكة وسهولة تبديلها بـ FakeRepository في الاختبارات",
                "زيادة حجم ملف APK",
                "إلغاء الحاجة لـ async و await",
                "منع استخدام StatefulWidget"
            ),
            correctIndex = 0,
            explanationAr = "حقن الاعتماديات عبر واجهة مجردة يفك الارتباط ويجعل الاختبار والصيانة وتغيير الخادم في غاية السهولة."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fi8",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 8,
        title = "التعامل مع عتاد الجهاز والأذونات (Camera, Photo Picker & Permissions)",
        subtitle = "اختيار الصور بأمان بدون أذونات تخزين، التعامل مع الأذونات الحساسة، ودورة حياة التطبيق",
        durationMinutes = 23,
        coreConcept = "يصل تطبيق Flutter لميزات الجهاز عبر إضافات رسمية (Plugins) مثل image_picker و geolocator و permission_handler. يجب الالتزام بمبدأ أقل الصلاحيات، واستخدام Android Photo Picker لاختيار الصور دون أذونات تخزين، ومعالجة رفض الإذن بلباقة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "اختيار الصور بأمان عبر image_picker و Photo Picker",
                explanation = "يستخدم image_picker على أندرويد الحديث منتقي الصور المدمج في النظام (Photo Picker) مما يتيح للمستخدم اختيار صورة لملفه الشخصي بدون طلب أذونات READ_MEDIA_IMAGES أو الوصول لكامل المعرض.",
                tip = "اضبط maxWidth و imageQuality: 80 داخل pickImage لتقليل حجم الصور المرفوعة للخادم."
            ),
            DeepDiveSection(
                title = "التعامل الاحترافي مع حالات الأذونات (Granted, Denied, PermanentlyDenied)",
                explanation = "لا تطلب الإذن فور فتح التطبيق؛ اشرح أولاً للمستخدم سبب الحاجة (مثل الكاميرا لمسح رمز QR)، ثم اطلب الإذن. وفي حال الرفض الدائم (isPermanentlyDenied) اعرض زراً واضحاً يفتح إعدادات التطبيق بـ openAppSettings().",
                tip = "اختبر دائماً سيناريو رفض المستخدم للإذن للتأكد من عدم توقف الشاشة أو انهيارها."
            ),
            DeepDiveSection(
                title = "مراقبة دورة حياة التطبيق بـ AppLifecycleListener / WidgetsBindingObserver",
                explanation = "عند انتقال التطبيق للخلفية (paused) أوقف الكاميرا أو الصوت أو التتبع، وعند العودة للمقدمة (resumed) أعد التحقق من الأذونات أو حدّث البيانات الحية.",
                tip = "استخدم AppLifecycleListener الجديد في Flutter 3.13+ لأنه أنظف وأكثر أماناً من خلط Mixin."
            ),
            DeepDiveSection(
                title = "فصل إضافات المنصة خلف خدمة DeviceMediaService",
                explanation = "غلف استدعاءات image_picker أو geolocator داخل خدمة مستقلة مع معالجة PlatformException حتى لا تنهار الشاشة على المحاكيات أو الأجهزة التي تفتقر لحساس معين.",
                tip = "تحقق دائماً من أن النتيجة المرجعة من pickImage ليست null لأن المستخدم قد يضغط رجوع دون اختيار صورة."
            )
        ),
        codeExample = """
enum PermissionOutcome { granted, denied, permanentlyDenied }

abstract interface class DevicePermissionService {
  Future<PermissionOutcome> requestCamera();
}

class SmartCameraCoordinator {
  final DevicePermissionService permissions;
  const SmartCameraCoordinator(this.permissions);

  Future<String> startScanner() async {
    final outcome = await permissions.requestCamera();
    return switch (outcome) {
      PermissionOutcome.granted => 'تم تفعيل الماسح الضوئي بنجاح',
      PermissionOutcome.denied => 'نحتاج إذن الكاميرا لمسح رمز الشهادة',
      PermissionOutcome.permanentlyDenied => 'يرجى تفعيل إذن الكاميرا من إعدادات التطبيق',
    };
  }
}

class GrantedPermissionsMock implements DevicePermissionService {
  @override
  Future<PermissionOutcome> requestCamera() async => PermissionOutcome.granted;
}

Future<void> main() async {
  final coordinator = SmartCameraCoordinator(GrantedPermissionsMock());
  print(await coordinator.startScanner());
}
""".trimIndent(),
        expectedOutput = "تم تفعيل الماسح الضوئي بنجاح",
        quiz = LessonQuiz(
            question = "ما أفضل ممارسة عند رفض المستخدم لإذن الكاميرا بشكل دائم (permanentlyDenied)؟",
            options = listOf(
                "شرح السبب بلباقة وتوفير زر يفتح إعدادات التطبيق (openAppSettings)",
                "إغلاق التطبيق فوراً",
                "طلب الإذن في حلقة لا نهائية",
                "تجاهل النتيجة وتشغيل الكاميرا مباشرة"
            ),
            correctIndex = 0,
            explanationAr = "عند الرفض الدائم يمنع النظام إظهار نافذة الإذن مجدداً، والحل الصحيح هو توجيه المستخدم بلباقة لإعدادات التطبيق."
        ),
        track = DiplomaTrack.FLUTTER
    )
)
