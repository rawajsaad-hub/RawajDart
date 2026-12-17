package com.example.data.curriculum

val advancedLessonsList = listOf(
    DartLesson(
        id = "a1",
        levelId = LevelId.ADVANCED,
        orderInLevel = 1,
        title = "البرمجة غير المتزامنة (Future & async/await)",
        subtitle = "التعامل مع العمليات البطيئة كالشبكة وقواعد البيانات دون تجميد التطبيق",
        durationMinutes = 20,
        coreConcept = "عند طلب بيانات من الإنترنت أو قاعدة بيانات، لا يتوقف التطبيق عن الاستجابة. يمثل Future قيمة ستتوفر لاحقاً (نجاحاً أو خطأً)، وتسمح async/await بكتابة الكود غير المتزامن كأنه متسلسل وواضح.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "دورة حياة Future الثلاثية",
                explanation = "يمر أي Future بثلاث حالات: قيد الانتظار (Uncompleted)، مكتمل بقيمة (Completed with value)، أو مكتمل بخطأ (Completed with error).",
                tip = "غلف كل عملية await داخل try/catch لالتقاط أعطال الشبكة بأمان."
            ),
            DeepDiveSection(
                title = "تشغيل المهام بالتوازي عبر Future.wait",
                explanation = "إذا احتجت جلب ملف الطالب وقائمة مشاريعه معاً ولا يعتمد أحدهما على الآخر، استخدم Future.wait لتنفيذهما في نفس الوقت وتقليل زمن الانتظار للنصف.",
                tip = "لا تضع await متتالية لمهام مستقلة؛ اجمعها في Future.wait."
            ),
            DeepDiveSection(
                title = "قراءة الكود مع async و await",
                explanation = "أي دالة تستخدم await يجب أن تُوسم بـ async، ويكون نوع إرجاعها Future<T>. داخلها يتوقف تنفيذ السطور التالية مؤقتاً حتى تجهز النتيجة دون حجب واجهة المستخدم.",
                tip = "تذكر أن main() نفسها يمكن أن تكون async void main()."
            )
        ),
        codeExample = """
Future<String> fetchStudentStatus(String username) async {
  await Future.delayed(const Duration(milliseconds: 200));
  return 'الطالب @${'$'}username مفعل في الدبلوم';
}

Future<void> main() async {
  print('جاري التحقق من الخادم...');
  final status = await fetchStudentStatus('rawaj_dev');
  print(status);
}
""".trimIndent(),
        expectedOutput = "جاري التحقق من الخادم...\nالطالب @rawaj_dev مفعل في الدبلوم",
        quiz = LessonQuiz(
            question = "ماذا نستخدم لتشغيل عدة Futures مستقلة في نفس الوقت وانتظارها جميعاً؟",
            options = listOf("Future.sync", "Future.wait", "Future.loop", "Stream.join"),
            correctIndex = 1,
            explanationAr = "الدالة Future.wait تستقبل قائمة من Futures وتنفذها بالتوازي حتى تكتمل جميعها."
        )
    ),
    DartLesson(
        id = "a2",
        levelId = LevelId.ADVANCED,
        orderInLevel = 2,
        title = "التدفقات المستمرة (Streams & StreamController)",
        subtitle = "استقبال سيل مستمر من الأحداث والتحديثات اللحظية",
        durationMinutes = 22,
        coreConcept = "بينما يُرجع Future قيمة واحدة فقط، يُطلق Stream سلسلة متواصلة من القيم عبر الزمن—مثل رسائل الدردشة المباشرة، تحديثات قاعدة البيانات الفورية، أو بيانات المستشعرات.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "أنواع التدفقات: Single vs Broadcast",
                explanation = "التدفق العادي يسمح بمستمع واحد فقط. أما Broadcast Stream (عبر .asBroadcastStream() أو StreamController.broadcast) فيسمح لأكثر من شاشة بالاستماع لنفس البيانات لحظياً.",
                tip = "تأكد دوماً من إلغاء الاشتراك StreamSubscription.cancel() وإغلاق الـ Controller عند الخروج لمنع تسرب الذاكرة."
            ),
            DeepDiveSection(
                title = "المولدات غير المتزامنة (async* و yield)",
                explanation = "يمكنك إنشاء Stream مباشرة عبر دالة موسومة بـ async* وإرسال القيم واحدة تلو الأخرى باستخدام كلمة yield.",
                tip = "تدفقات async* مثالية لعدادات التنازل أو تتبع مراحل الرفع."
            ),
            DeepDiveSection(
                title = "تحويل التدفقات (map & where)",
                explanation = "يمتلك Stream دوال تحويل شبيهة بالقوائم مثل .map() و .where() و .distinct() لتصفية الأحداث قبل وصولها للواجهة.",
                tip = "استخدم await for للمرور على قيم Stream بترتيب وصولها."
            )
        ),
        codeExample = """
Stream<int> progressStream() async* {
  for (var step in [25, 50, 75, 100]) {
    await Future.delayed(const Duration(milliseconds: 50));
    yield step;
  }
}

Future<void> main() async {
  await for (final percent in progressStream()) {
    print('تقدم المزامنة: ${'$'}percent%');
  }
}
""".trimIndent(),
        expectedOutput = "تقدم المزامنة: 25%\nتقدم المزامنة: 50%\nتقدم المزامنة: 75%\nتقدم المزامنة: 100%",
        quiz = LessonQuiz(
            question = "ما الفرق الأساسي بين Future و Stream في Dart؟",
            options = listOf(
                "Future للأرقام فقط و Stream للنصوص",
                "Future يرجع قيمة واحدة مستقبلاً، بينما Stream يرسل سلسلة قيم عبر الزمن",
                "Stream يعمل فقط بدون إنترنت",
                "لا يوجد فرق بينهما"
            ),
            correctIndex = 1,
            explanationAr = "Future يعطي نتيجة واحدة عند اكتماله، بينما Stream ينقل تدفقاً مستمراً من الأحداث."
        )
    ),
    DartLesson(
        id = "a3",
        levelId = LevelId.ADVANCED,
        orderInLevel = 3,
        title = "حلقة الأحداث والمعالجة المتوازية (Event Loop & Isolates)",
        subtitle = "فهم خيط التنفيذ الواحد وتشغيل العمليات الثقيلة في Isolates",
        durationMinutes = 19,
        coreConcept = "تعمل Dart على خيط تنفيذ واحد (Single-threaded Event Loop) سريع جداً، لكن العمليات الحسابية الضخمة أو فك تشفير ملفات JSON الكبيرة يجب نقلها إلى Isolate منفصل حتى لا تتجمد الإطارات.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "المهام الدقيقة مقابل طابور الأحداث (Microtask vs Event Queue)",
                explanation = "تُنفذ المهام المتزامنة أولاً، ثم يفرغ المجدول طابور Microtask بالكامل قبل الانتقال إلى حدث جديد في Event Queue مثل Futures والمؤقتات.",
                tip = "لا تملأ Microtask Queue بحلقات ثقيلة حتى لا تؤخر رسم الواجهة."
            ),
            DeepDiveSection(
                title = "تشغيل المهام الثقيلة عبر Isolate.run()",
                explanation = "تمتلك كل Isolate ذاكرتها المستقلة تماماً ولا تشارك الذاكرة مع الخيط الرئيسي، مما يلغي مشاكل تداخل البيانات (Race Conditions). في Dart الحديثة يكفي استدعاء Isolate.run(() => heavyWork()).",
                tip = "استخدم Isolate.run() عند معالجة صور كبيرة أو تحليل آلاف السجلات."
            ),
            DeepDiveSection(
                title = "متى لا تحتاج إلى Isolate؟",
                explanation = "طلبات الشبكة وقراءة الملفات لا تحتاج إلى Isolate؛ لأن await تترك النظام يعالجها في الخلفية دون إشغال المعالج.",
                tip = "اجعل Isolate فقط للعمليات التي تستهلك CPU بشكل مكثف."
            )
        ),
        codeExample = """
int heavySum(int limit) {
  int sum = 0;
  for (int i = 1; i <= limit; i++) {
    sum += i;
  }
  return sum;
}

Future<void> main() async {
  // محاكاة تمرير حساب ثقيل إلى Isolate.run
  final total = heavySum(1000);
  print('نتيجة المعالجة المستقلة: ${'$'}total');
}
""".trimIndent(),
        expectedOutput = "نتيجة المعالجة المستقلة: 500500",
        quiz = LessonQuiz(
            question = "لماذا تستخدم Dart نظام Isolates بدلاً من الخيوط المشتركة التقليدية؟",
            options = listOf(
                "لأن كل Isolate لها ذاكرة معزولة فتمنع تضارب البيانات",
                "لأن Dart لا تدعم الدوال",
                "لتقليل حجم ملفات الصور فقط",
                "لإلغاء الحاجة إلى main()"
            ),
            correctIndex = 0,
            explanationAr = "عزل الذاكرة في Isolates يمنع تضارب القراءة والكتابة المتزامن ويجعل التنفيذ آمناً."
        )
    ),
    DartLesson(
        id = "a4",
        levelId = LevelId.ADVANCED,
        orderInLevel = 4,
        title = "المعمارية النظيفة وبناء الاختبارات (Clean Architecture & Tests)",
        subtitle = "فصل المستودعات والحقن البرمجي وكتابة Unit Tests",
        durationMinutes = 22,
        coreConcept = "احتراف Dart لا يكتمل بكتابة كود يعمل فقط، بل بتنظيمه في طبقات مستقلة (Models, Repositories, Services) يسهل صيانتها واختبارها آلياً عبر حزمة test.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "نمط المستودع (Repository Pattern)",
                explanation = "نفصل مصدر البيانات خلف واجهة مجردة (abstract interface class AuthRepository)، ثم نربطها بالتنفيذ الفعلي، مما يسمح بتبديل قاعدة البيانات أو كتابة اختبارات سريعة دون تغيير منطق الشاشات.",
                tip = "لا تربط نماذج قاعدة البيانات مباشرة بعناصر العرض إذا احتجت تحويلها."
            ),
            DeepDiveSection(
                title = "حقن التبعيات البسيط (Dependency Injection)",
                explanation = "مرر الاعتماديات عبر المنشئ (Constructor Injection) بدلاً من إنشائها داخلياً، لتكون الشيفرة قابلة للاختبار والمرونة.",
                tip = "استخدم final للحقول المحقونة في المنشئ لضمان ثباتها."
            ),
            DeepDiveSection(
                title = "أساسيات اختبار الوحدات (Unit Testing)",
                explanation = "باستخدام دالة test('وصف', () { expect(actual, equals(expected)); }) تتأكد أن تعديلاتك المستقبلية لن تكسر المنطق الأساسي.",
                tip = "اختبر الحالات الحدية (Edge cases) كالقوائم الفارغة والقيم السالبة دائماً."
            )
        ),
        codeExample = """
abstract class ProjectRepo {
  int countProjects();
}

class CloudProjectRepo implements ProjectRepo {
  @override
  int countProjects() => 12;
}

class DashboardService {
  final ProjectRepo repo;
  DashboardService(this.repo);
  String report() => 'إجمالي المشاريع المعتمدة: ${'$'}{repo.countProjects()}';
}

void main() {
  final service = DashboardService(CloudProjectRepo());
  print(service.report());
}
""".trimIndent(),
        expectedOutput = "إجمالي المشاريع المعتمدة: 12",
        quiz = LessonQuiz(
            question = "ما الميزة الرئيسية لتمرير Repository عبر المنشئ (Constructor Injection)؟",
            options = listOf(
                "يزيد حجم التطبيق",
                "يسهّل اختبار الصنف وتبديل مصدر البيانات دون تعديل المنطق",
                "يمنع استخدام async/await",
                "يجبرنا على استخدام dynamic"
            ),
            correctIndex = 1,
            explanationAr = "حقن التبعيات يفصل الطبقات ويجعل اختبار الكود واستبدال مصادر البيانات سهلاً ونظيفاً."
        )
    )
)

object DartCurriculum {
    val levels: List<LevelId> = LevelId.entries.sortedBy { it.order }

    val allLessons: List<DartLesson> = beginnerLessonsList + intermediateLessonsList + advancedLessonsList

    val lessonsByLevel: Map<LevelId, List<DartLesson>> = mapOf(
        LevelId.BEGINNER to beginnerLessonsList,
        LevelId.INTERMEDIATE to intermediateLessonsList,
        LevelId.ADVANCED to advancedLessonsList
    )

    val levelProjects: Map<LevelId, PracticalProjectSpec> = mapOf(
        LevelId.BEGINNER to PracticalProjectSpec(
            id = "proj_beginner",
            levelId = LevelId.BEGINNER,
            title = "مشروع المستوى المبتدئ: حاسبة المصاريف الذكية",
            summary = "طبّق المتغيرات والقوائم والخرائط والجمل الشرطية والدوال لبناء حاسبة تحليل المصاريف الشهرية وتصنيفها.",
            requirements = listOf(
                "تخزين المصاريف في Map<String, double> حسب الفئة (طعام، تعليم، مواصلات).",
                "كتابة دالة تحسب المجموع الكلي وأعلى فئة إنفاقاً باستخدام حلقة تكرار.",
                "استخدام جملة شرطية لتنبيه المستخدم إذا تجاوزت المصاريف الميزانية الشهرية.",
                "معالجة القيم الفارغة بأمان باستخدام ?? في حال عدم وجود فئة."
            ),
            starterCode = """
void analyzeExpenses(Map<String, double> expenses, double budget) {
  double total = 0;
  String topCategory = 'لا يوجد';
  double maxSpend = 0;

  expenses.forEach((category, amount) {
    total += amount;
    if (amount > maxSpend) {
      maxSpend = amount;
      topCategory = category;
    }
  });

  final status = total <= budget ? 'ضمن الميزانية' : 'تجاوزت الميزانية!';
  print('الإجمالي: ${'$'}total | أعلى فئة: ${'$'}topCategory | الحالة: ${'$'}status');
}

void main() {
  analyzeExpenses({'تعليم': 350, 'مواصلات': 120, 'كتب': 180}, 700);
}
""".trimIndent(),
            expectedOutput = "الإجمالي: 650.0 | أعلى فئة: تعليم | الحالة: ضمن الميزانية"
        ),
        LevelId.INTERMEDIATE to PracticalProjectSpec(
            id = "proj_intermediate",
            levelId = LevelId.INTERMEDIATE,
            title = "مشروع المستوى المتوسط: نظام إدارة المكتبة الرقمية (OOP)",
            summary = "صمم هيكلاً كائني التوجه لإدارة الكتب والأعضاء والاستعارة مع التغليف والوراثة ومعالجة الاستثناءات.",
            requirements = listOf(
                "إنشاء صنف أساسي Item وصنف فرعي Book يرثه مع إضافة خصائص المؤلف والنسخ المتاحة.",
                "تطبيق التغليف _availableCopies مع دالتي borrow() و returnBook().",
                "رمي استثناء مخصص BookUnavailableException عند محاولة استعارة كتاب نفدت نسخه.",
                "استخدام Mixin لتسجيل عمليات الاستعارة تلقائياً."
            ),
            starterCode = """
class BookUnavailableException implements Exception {
  final String title;
  BookUnavailableException(this.title);
  @override
  String toString() => 'الكتاب "${'$'}title" غير متاح حالياً';
}

mixin AuditLogger {
  void log(String msg) => print('[سجل المكتبة] ${'$'}msg');
}

class Book with AuditLogger {
  final String title;
  int _copies;
  Book(this.title, this._copies);

  void borrow() {
    if (_copies <= 0) throw BookUnavailableException(title);
    _copies--;
    log('تمت استعارة: ${'$'}title (المتبقي: ${'$'}_copies)');
  }
}

void main() {
  final dartBook = Book('إتقان Dart', 1);
  try {
    dartBook.borrow();
    dartBook.borrow();
  } on BookUnavailableException catch (e) {
    print(e);
  }
}
""".trimIndent(),
            expectedOutput = "[سجل المكتبة] تمت استعارة: إتقان Dart (المتبقي: 0)\nالكتاب \"إتقان Dart\" غير متاح حالياً"
        ),
        LevelId.ADVANCED to PracticalProjectSpec(
            id = "proj_advanced",
            levelId = LevelId.ADVANCED,
            title = "مشروع المستوى المتقدم: محرك مزامنة البيانات التدفقي",
            summary = "ابنِ محرك مزامنة غير متزامن يعتمد على Streams و Future.wait ونمط المستودع لإرسال حالات التحديث لحظياً.",
            requirements = listOf(
                "تعريف واجهة مجردة SyncRepository وجلب مصادر متعددة بالتوازي عبر Future.wait.",
                "بث حالة التقدم عبر Stream<String> باستخدام async* و yield.",
                "تطبيق try/catch لمعالجة انقطاع الاتصال مع إعادة المحاولة.",
                "تنظيم الشيفرة طبقياً لفصل الخدمة عن مصدر البيانات."
            ),
            starterCode = """
abstract class SyncSource {
  Future<String> syncModule();
}

class LessonsSync implements SyncSource {
  @override
  Future<String> syncModule() async => 'تمت مزامنة الدروس';
}

class ProjectsSync implements SyncSource {
  @override
  Future<String> syncModule() async => 'تمت مزامنة المشاريع';
}

Stream<String> runSyncPipeline(List<SyncSource> sources) async* {
  yield 'بدء المزامنة المتوازية...';
  final results = await Future.wait(sources.map((s) => s.syncModule()));
  for (final item in results) {
    yield item;
  }
  yield 'اكتملت المزامنة بنجاح';
}

Future<void> main() async {
  await for (final event in runSyncPipeline([LessonsSync(), ProjectsSync()])) {
    print(event);
  }
}
""".trimIndent(),
            expectedOutput = "بدء المزامنة المتوازية...\nتمت مزامنة الدروس\nتمت مزامنة المشاريع\nاكتملت المزامنة بنجاح"
        )
    )

    val diplomaCapstone = PracticalProjectSpec(
        id = "proj_capstone",
        levelId = null,
        title = "المشروع النهائي للدبلوم: محرك متجر إلكتروني متكامل بـ Dart",
        summary = "مشروع التخرج المتكامل الذي يجمع كل مهارات الدبلوم: هيكلة OOP، أمان Null Safety، معالجة الأخطاء، المستودعات، والبرمجة غير المتزامنة والتدفقات.",
        requirements = listOf(
            "تصميم نماذج Product و CartItem و Order باستخدام OOP و const/final.",
            "بناء CartService بتغليف كامل مع استثناء مخصص عند نقص المخزون.",
            "إنشاء مستودع غير متزامن OrderRepository يحفظ الطلبات عبر Future.",
            "بث إشعارات حالة الطلب لحظياً عبر Stream (تأكيد، تجهيز، شحن).",
            "حفظ المشروع ونشره في لوحة مشاريع الطلاب للحصول على تقييم الإدارة."
        ),
        starterCode = """
class OutOfStockException implements Exception {
  final String product;
  OutOfStockException(this.product);
  @override
  String toString() => 'نفدت كمية المنتج: ${'$'}product';
}

class Product {
  final String id;
  final String name;
  final double price;
  int stock;
  Product({required this.id, required this.name, required this.price, required this.stock});
}

class StoreEngine {
  Future<void> placeOrder(Product item, int qty) async {
    if (qty > item.stock) throw OutOfStockException(item.name);
    item.stock -= qty;
    await Future.delayed(const Duration(milliseconds: 100));
  }

  Stream<String> trackOrder(String orderId) async* {
    for (final stage in ['تم التأكيد', 'جاري التجهيز', 'خرج للتوصيل']) {
      await Future.delayed(const Duration(milliseconds: 50));
      yield 'طلب #${'$'}orderId: ${'$'}stage';
    }
  }
}

Future<void> main() async {
  final store = StoreEngine();
  final courseKit = Product(id: 'p1', name: 'حقيبة Dart الاحترافية', price: 150.0, stock: 5);
  await store.placeOrder(courseKit, 2);
  await for (final status in store.trackOrder('RWJ-101')) {
    print(status);
  }
}
""".trimIndent(),
        expectedOutput = "طلب #RWJ-101: تم التأكيد\nطلب #RWJ-101: جاري التجهيز\nطلب #RWJ-101: خرج للتوصيل"
    )

    fun findLesson(lessonId: String): DartLesson? = allLessons.firstOrNull { it.id == lessonId }

    fun findProject(projectId: String): PracticalProjectSpec? =
        if (projectId == diplomaCapstone.id) diplomaCapstone
        else levelProjects.values.firstOrNull { it.id == projectId }
}
