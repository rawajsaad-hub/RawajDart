package com.example.data.curriculum

val flutterAdvancedLessonsList = listOf(
    DartLesson(
        id = "fa1",
        levelId = LevelId.ADVANCED,
        orderInLevel = 1,
        title = "المعمارية النظيفة ونمط BLoC / Cubit الكامل",
        subtitle = "فصل الطبقات (Domain, Data, Presentation) وإدارة الحالات الصارمة بـ sealed classes و Cubit",
        durationMinutes = 32,
        coreConcept = "في التطبيقات الإنتاجية الضخمة يصبح خلط منطق الأعمال والـ API داخل الواجهة سبباً مباشراً لتعقد الصيانة والأخطاء. تجمع المعمارية النظيفة (Clean Architecture) مع نمط BLoC/Cubit بين فصل واضح للطبقات وتدفق أحادي الاتجاه (Unidirectional Data Flow) تحكمه حالات sealed class مغطاة بالكامل وقت الترجمة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الطبقات الثلاث: Presentation و Domain و Data",
                explanation = "طبقة Domain مستقلة تماماً عن Flutter وتحتوي على الكيانات (Entities) وواجهات المستودعات (Repository Contracts) وحالات الاستخدام (UseCases). طبقة Data تنفّذ تلك الواجهات عبر REST/Firestore/SQLite، بينما طبقة Presentation تضم الـ Widgets و BLoC/Cubit فقط.",
                tip = "قاعدة الاعتماد الذهبية: طبقة Domain لا تستورد أبداً package:flutter/material.dart أو أي مكتبة خارجية."
            ),
            DeepDiveSection(
                title = "الفرق بين Cubit و Bloc ومتى نختار كلّاً منهما",
                explanation = "يُعد Cubit أخف وأبسط حيث يستقبل استدعاءات دوال مباشرة ويصدر حالات عبر emit(). بينما يستقبل Bloc كائنات أحداث (Events) ويحوّلها عبر Event Transformers مثل debounce و droppable، مما يجعله مثالياً للبحث الفوري والتدفقات المعقدة.",
                tip = "ابدأ بـ Cubit في 80% من الشاشات، وانتقل إلى Bloc عندما تحتاج تتبّع الأحداث أو تحويلها بـ concurrency transformers."
            ),
            DeepDiveSection(
                title = "تصميم الحالات الصارمة بـ Dart 3 sealed classes",
                explanation = "تعريف الحالات كـ sealed class (مثل Initial و Loading و Loaded و Error) يجبر المترجم على التحقق من تغطية كل حالة داخل switch expression في الواجهة، ويمنع الحالات المستحيلة مثل أن يكون التطبيق في حالة تحميل وخطأ في آن واحد.",
                tip = "استخدم BlocBuilder لإعادة البناء، و BlocListener للتأثيرات الجانبية (SnackBar/Navigation)، و BlocConsumer عند الحاجة لكليهما."
            ),
            DeepDiveSection(
                title = "تتبّع الحالات عالمياً عبر BlocObserver وتقليل إعادة البناء",
                explanation = "يوفّر BlocObserver نقطة مركزية لتسجيل كل انتقال (onChange / onTransition) وكل خطأ (onError) لأغراض التحليل والتشخيص. وللأداء استخدم buildWhen أو context.select لمراقبة حقل واحد من الحالة فقط.",
                tip = "احرص على أن تكون كائنات الحالة غير قابلة للتعديل (Immutable) وتدعم مقارنة القيم (Equatable أو ==) لمنع إعادة البناء المكررة."
            ),
            DeepDiveSection(
                title = "دورة حياة Cubit وإغلاق التدفقات",
                explanation = "عند توفير Cubit عبر BlocProvider ينشئ الإطار الكائن تلقائياً ويستدعي close() عند خروج الشاشة من الشجرة. أما إذا أنشأت StreamController يدوياً فيجب إغلاقه في close() أو dispose() وفحص isClosed قبل استدعاء emit().",
                tip = "تجنب تمرير BuildContext إلى داخل دوال Cubit أو UseCase؛ أعد الحالة للواجهة ودع BlocListener يتولى التنقل."
            )
        ),
        codeExample = """
import 'dart:async';
import 'package:flutter/material.dart';

// 1. Domain Layer: حالات صارمة بـ Dart 3 sealed class
sealed class CourseBoardState {
  const CourseBoardState();
}

class BoardLoading extends CourseBoardState {
  const BoardLoading();
}

class BoardLoaded extends CourseBoardState {
  final List<String> modules;
  final int completedCount;
  const BoardLoaded({required this.modules, required this.completedCount});
}

class BoardFailure extends CourseBoardState {
  final String message;
  const BoardFailure(this.message);
}

// 2. Presentation Logic: Cubit مبسّط يبث الحالات عبر Stream
class CourseBoardCubit {
  final _controller = StreamController<CourseBoardState>.broadcast();
  CourseBoardState _state = const BoardLoading();

  Stream<CourseBoardState> get stream => _controller.stream;
  CourseBoardState get state => _state;

  void emit(CourseBoardState next) {
    if (_controller.isClosed) return;
    _state = next;
    _controller.add(next);
  }

  Future<void> loadModules() async {
    emit(const BoardLoading());
    await Future.delayed(const Duration(milliseconds: 120));
    emit(const BoardLoaded(
      modules: ['Clean Architecture', 'BLoC & Cubit', 'Performance & DevTools'],
      completedCount: 1,
    ));
  }

  void markNextCompleted() {
    final current = _state;
    if (current is BoardLoaded && current.completedCount < current.modules.length) {
      emit(BoardLoaded(
        modules: current.modules,
        completedCount: current.completedCount + 1,
      ));
    }
  }

  void close() => _controller.close();
}

// 3. UI Layer: switch شامل يغطي جميع الحالات بأمان
class CourseBoardScreen extends StatelessWidget {
  final CourseBoardCubit cubit;
  const CourseBoardScreen({super.key, required this.cubit});

  @override
  Widget build(BuildContext context) {
    return StreamBuilder<CourseBoardState>(
      stream: cubit.stream,
      initialData: cubit.state,
      builder: (context, snapshot) {
        return switch (snapshot.data!) {
          BoardLoading() => const Center(child: CircularProgressIndicator()),
          BoardFailure(:final message) => Center(child: Text('خطأ: ${'$'}message')),
          BoardLoaded(:final modules, :final completedCount) => Column(
              children: [
                Text('المنجز: ${'$'}completedCount / ${'$'}{modules.length}'),
                for (final m in modules) ListTile(title: Text(m)),
              ],
            ),
        };
      },
    );
  }
}
""".trimIndent(),
        expectedOutput = "فصل نظيف للحالات بـ sealed class وتحديث أحادي الاتجاه عبر Cubit و StreamBuilder بدون منطق أعمال داخل الـ Widget.",
        quiz = LessonQuiz(
            question = "ما الفائدة الرئيسية من استخدام sealed class لتعريف حالات BLoC أو Cubit في Dart 3؟",
            options = listOf(
                "زيادة حجم ملف التطبيق",
                "إجبار المترجم على التحقق من تغطية كل الحالات الممكنة داخل switch ومنع الحالات المتناقضة",
                "الاستغناء عن Widget build",
                "تشغيل الكود بدون async"
            ),
            correctIndex = 1,
            explanationAr = "sealed class تضمن فحصاً شمولياً (Exhaustiveness Checking) في switch وتمنع نسيان معالجة حالة التحميل أو الخطأ."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fa2",
        levelId = LevelId.ADVANCED,
        orderInLevel = 2,
        title = "الرسوم المتحركة الاحترافية (Implicit, Explicit, Hero & Staggered)",
        subtitle = "تصميم حركات سلسة بمعدل 120fps باستخدام AnimatedContainer و AnimationController و Tween",
        durationMinutes = 30,
        coreConcept = "الحركة المدروسة في واجهة المستخدم توضّح العلاقات المكانية وتمنح التطبيق إحساساً حياً ومتقناً. يوفّر Flutter مستويين متكاملين: حركات ضمنية سريعة (Implicit Animations) لا تتطلب متحكماً، وحركات صريحة كاملة التحكم (Explicit Animations) عبر AnimationController و Tween و Curves.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الحركات الضمنية (Implicit Animations) للانتقالات السريعة",
                explanation = "عناصر مثل AnimatedContainer و AnimatedOpacity و AnimatedSwitcher و AnimatedPositioned تحسب الانتقال تلقائياً كلما تغيّرت خصائصها. يكفي تحديد duration و curve مثل Curves.easeOutCubic للحصول على حركة ناعمة بسطور قليلة.",
                tip = "استخدم AnimatedSwitcher مع ValueKey لتبديل النصوص أو الأيقونات بتلاشي وتكبير أنيق."
            ),
            DeepDiveSection(
                title = "الحركات الصريحة (Explicit) و SingleTickerProviderStateMixin",
                explanation = "عندما تحتاج تكراراً مستمراً، إيقافاً مؤقتاً، عكساً، أو تزامن عدة عناصر، استخدم AnimationController مع SingleTickerProviderStateMixin لربط الإطارات بـ VSync الخاص بالشاشة (60/120Hz) ومنع استهلاك البطارية عند إخفاء الشاشة.",
                tip = "تذكّر دائماً استدعاء _controller.dispose() داخل dispose() وإلا سيظهر خطأ Ticker leak."
            ),
            DeepDiveSection(
                title = "توصيل Tween و CurvedAnimation و AnimatedBuilder للأداء الأمثل",
                explanation = "يقوم Tween بتحويل نطاق المتحكم (0.0 إلى 1.0) إلى ألوان أو زوايا أو إزاحات (ColorTween, AlignmentTween). وتمرير العنصر الثابت عبر معامل child داخل AnimatedBuilder يمنع إعادة بناء الشجرة الفرعية في كل إطار (Frame).",
                tip = "لا تستدعِ setState في كل نبضة من addListener إذا أمكنك استخدام AnimatedBuilder لحصر إعادة البناء في أصغر جزء."
            ),
            DeepDiveSection(
                title = "الانتقال التشاركي (Hero) والحركات المتدرجة (Staggered)",
                explanation = "يربط Hero عنصرين عبر شاشتين بنفس الـ tag لينتقل بسلاسة أثناء التنقل. أما الحركات المتدرجة (Staggered Animations) فتستخدم Interval(0.0, 0.5) و Interval(0.4, 1.0) على نفس AnimationController لتنسيق ظهور عدة عناصر بتسلسل سينمائي.",
                tip = "تجنّب تكرار نفس Hero tag في نفس الشاشة؛ وإلا سيتوقف التنقل باستثناء Hero tag conflict."
            ),
            DeepDiveSection(
                title = "الفيزياء الحركية واحترام إعدادات إمكانية الوصول",
                explanation = "يدعم Flutter محاكاة النوابض الحقيقية عبر SpringSimulation لإحساس طبيعي عند السحب والإفلات. كما يجب مراعاة MediaQuery.disableAnimationsOf(context) لتقليل أو تعطيل الحركة للمستخدمين الذين فعّلوا خيار تقليل الحركة.",
                tip = "اجعل مدة الانتقالات الصغيرة بين 180 و 320 مللي ثانية؛ الحركات الطويلة تشعر المستخدم ببطء التطبيق."
            )
        ),
        codeExample = """
import 'package:flutter/material.dart';

class AnimatedCourseBadge extends StatefulWidget {
  const AnimatedCourseBadge({super.key});

  @override
  State<AnimatedCourseBadge> createState() => _AnimatedCourseBadgeState();
}

class _AnimatedCourseBadgeState extends State<AnimatedCourseBadge>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;
  late final Animation<double> _scaleAnim;
  bool _expanded = false;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 450),
    );
    _scaleAnim = Tween<double>(begin: 0.94, end: 1.04).animate(
      CurvedAnimation(parent: _controller, curve: Curves.easeOutBack),
    );
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  void _toggle() {
    setState(() => _expanded = !_expanded);
    if (_expanded) {
      _controller.forward();
    } else {
      _controller.reverse();
    }
  }

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return GestureDetector(
      onTap: _toggle,
      child: AnimatedBuilder(
        animation: _scaleAnim,
        child: const Icon(Icons.auto_awesome, color: Colors.amber),
        builder: (context, iconChild) => Transform.scale(
          scale: _scaleAnim.value,
          child: AnimatedContainer(
            duration: const Duration(milliseconds: 280),
            curve: Curves.easeOutCubic,
            width: _expanded ? 280 : 190,
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(
              color: _expanded ? scheme.primaryContainer : scheme.surfaceContainerHigh,
              borderRadius: BorderRadius.circular(_expanded ? 24 : 14),
            ),
            child: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                Hero(tag: 'diploma_star', child: iconChild!),
                const SizedBox(width: 10),
                const Text('شارة الإتقان المتقدم'),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
""".trimIndent(),
        expectedOutput = "بطاقة تفاعلية تجمع بين AnimatedContainer و AnimationController و AnimatedBuilder و Hero بحركة ناعمة خالية من إعادة البناء الزائدة.",
        quiz = LessonQuiz(
            question = "لماذا نمرّر العناصر الفرعية الثابتة في معامل child داخل AnimatedBuilder؟",
            options = listOf(
                "لأن Flutter يمنع وضع عناصر داخل builder",
                "لتفادي إعادة بناء تلك العناصر الثابتة في كل إطار حركة (60-120 مرة بالثانية)",
                "لإلغاء الحاجة إلى dispose()",
                "لتعطيل الـ Curves"
            ),
            correctIndex = 1,
            explanationAr = "معامل child يُبنى مرة واحدة فقط ويعاد استخدامه عبر جميع إطارات الحركة مما يحافظ على سلاسة الأداء."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fa3",
        levelId = LevelId.ADVANCED,
        orderInLevel = 3,
        title = "تحسين الأداء، DevTools، التحديث اللحظي و Isolates",
        subtitle = "القضاء على تقطّع الإطارات (Jank)، استخدام const و RepaintBoundary و Isolate.run و StreamBuilder",
        durationMinutes = 30,
        coreConcept = "الحفاظ على ميزانية الإطار (16.6ms عند 60fps أو 8.3ms عند 120fps) هو ما يميّز التطبيق الهاوي عن الإنتاجي. ستتعلم تشخيص الاختناقات عبر Flutter DevTools، وعزل الحسابات الثقيلة في Isolates منفصلة، وتحسين شجرة الرسم بـ const و RepaintBoundary و StreamBuilder.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تشخيص اختناقات الأداء بـ Flutter DevTools و Profile Mode",
                explanation = "لا تقِس الأداء أبداً في وضع Debug لأن JIT والـ assertions تبطئه بشكل مضلّل. شغّل التطبيق في وضع Profile (flutter run --profile) وافحص Performance Overlay و Frame Chart للتمييز بين بطء خيط الواجهة (UI Thread) وبطء خيط الرسم (Raster Thread).",
                tip = "استخدم علامة Track Widget Rebuilds في DevTools لاكتشاف العناصر التي تُعاد بناؤها بلا داعٍ."
            ),
            DeepDiveSection(
                title = "قوة const وتقسيم الـ Widgets الصغيرة و RepaintBoundary",
                explanation = "تُثبّت كلمة const كائن الـ Widget في الذاكرة وقت الترجمة فيتخطى المحرك مقارنته وإعادة بنائه. كما أن تغليف عنصر سريع التغير (كمؤشر تحميل أو خريطة) داخل RepaintBoundary يعزل طبقة رسمه في GPU حتى لا يعيد رسم الشاشة بأكملها.",
                tip = "استخرج الأجزاء المتحركة إلى StatelessWidget/StatefulWidget مستقلة بدلاً من دوال مساعدة (Helper Methods) داخل build."
            ),
            DeepDiveSection(
                title = "منع تجمّد الواجهة باستخدام Isolates و Isolate.run()",
                explanation = "يعمل كود Dart على خيط رئيسي واحد (Main Isolate) مع Event Loop. العمليات الثقيلة على المعالج (مثل تحليل JSON ضخم، تشفير، أو معالجة صور) تجمد الواجهة. باستخدام Isolate.run(() => heavyWork()) تنقل الحساب لخيط خلفي حقيقي يعيد النتيجة عبر Future.",
                tip = "على الويب استخدم compute() التي تتحول تلقائياً لخيار آمن، وعلى الهاتف يوفّر Isolate.run صيغة نظيفة ومباشرة في Dart 3."
            ),
            DeepDiveSection(
                title = "كفاءة القوائم الطويلة والصور وتدفقات StreamBuilder",
                explanation = "في القوائم الضخمة حدد itemExtent أو prototypeItem لتسريع حساب التمرير، وحدد cacheWidth/cacheHeight للصور لتقليل استهلاك الذاكرة. وعند استخدام StreamBuilder احفظ مرجع الـ Stream في initState أو في Cubit حتى لا يُنشأ تدفق جديد مع كل إعادة بناء.",
                tip = "تجنّب استخدام Opacity حول شجرة كبيرة متحركة، وفضّل AnimatedOpacity أو تلوين الألوان بشفافية مباشرة."
            )
        ),
        codeExample = """
import 'dart:async';
import 'dart:convert';
import 'dart:isolate';
import 'package:flutter/material.dart';

// تحليل JSON ضخم في Isolate منفصل لمنع تجميد الإطارات
Future<List<String>> parseLargeCatalogInBackground(String rawJson) {
  return Isolate.run(() {
    final decoded = jsonDecode(rawJson) as List<dynamic>;
    return decoded.map((e) => e.toString()).toList(growable: false);
  });
}

class LiveTelemetryPanel extends StatefulWidget {
  final Stream<int> activeUsersStream;
  const LiveTelemetryPanel({super.key, required this.activeUsersStream});

  @override
  State<LiveTelemetryPanel> createState() => _LiveTelemetryPanelState();
}

class _LiveTelemetryPanelState extends State<LiveTelemetryPanel> {
  @override
  Widget build(BuildContext context) {
    return RepaintBoundary(
      child: Card(
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Row(
            children: [
              const Icon(Icons.bolt, color: Colors.amber),
              const SizedBox(width: 12),
              Expanded(
                child: StreamBuilder<int>(
                  stream: widget.activeUsersStream,
                  initialData: 0,
                  builder: (context, snapshot) {
                    final count = snapshot.data ?? 0;
                    return Text(
                      'المستخدمون النشطون الآن: ${'$'}count',
                      style: Theme.of(context).textTheme.titleMedium,
                    );
                  },
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
""".trimIndent(),
        expectedOutput = "تحليل البيانات الثقيلة داخل Isolate.run دون تجميد الواجهة، مع تحديث لحظي محصور داخل RepaintBoundary و StreamBuilder و const.",
        quiz = LessonQuiz(
            question = "ما الوضع الصحيح لقياس أداء تطبيق Flutter واكتشاف تقطّع الإطارات (Jank)؟",
            options = listOf(
                "وضع Debug مع Hot Reload",
                "وضع Profile عبر flutter run --profile على جهاز حقيقي",
                "قراءة الكود يدوياً فقط",
                "تعطيل جميع Widgets"
            ),
            correctIndex = 1,
            explanationAr = "وضع Profile يجمع بين ترجمة AOT السريعة القريبة من الإصدار النهائي وتفعيل أدوات قياس Flutter DevTools."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fa4",
        levelId = LevelId.ADVANCED,
        orderInLevel = 4,
        title = "الاختبارات الشاملة وبناء الإصدارات والنشر (Testing, Golden & Release)",
        subtitle = "اختبارات Unit و Widget و Integration و Golden Tests وتجهيز AAB/IPA للنشر",
        durationMinutes = 30,
        coreConcept = "التطبيقات الاحترافية لا تعتمد على التجربة اليدوية قبل كل تحديث؛ بل تحمي جودتها بهرم اختبارات آلي (Unit, Widget, Golden, Integration) وتضبط إعدادات التحزيم والتوقيع والتصغير (R8/Obfuscation) قبل رفع التطبيق إلى Google Play و App Store.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "هرم الاختبارات في Flutter: Unit و Widget و Integration",
                explanation = "تختبر Unit Tests الدوال والنماذج والـ UseCases بسرعة فائقة في الذاكرة. وتختبر Widget Tests سلوك الشاشة ونقرات الأزرار عبر testWidgets و WidgetTester بدون محاكي. أما Integration Tests فتختبر الرحلة الكاملة للمستخدم على جهاز فعلي.",
                tip = "استخدم نمط Arrange-Act-Assert و mocktail أو Fakes لعزل الشبكة وقاعدة البيانات في الاختبارات."
            ),
            DeepDiveSection(
                title = "أساسيات WidgetTester: pumpWidget و pump و pumpAndSettle",
                explanation = "تُنشئ pumpWidget الشجرة للمرة الأولى، وتدفع pump() إطاراً واحداً (مفيد أثناء التحميل أو الحركات اللانهائية)، بينما تنتظر pumpAndSettle() انتهاء جميع الرسوم المتحركة قبل التحقق بـ expect و find.text أو find.byKey.",
                tip = "تجنّب pumpAndSettle عند وجود CircularProgressIndicator لا ينتهي وإلا سينتهي الاختبار بمهلة Timeout."
            ),
            DeepDiveSection(
                title = "الاختبارات البصرية (Golden Tests) لاكتشاف انكسار التصميم",
                explanation = "تقارن matchesGoldenFile() لقطة بكسل حقيقية للـ Widget مع صورة مرجعية محفوظة في المستودع، مما يكشف فورياً أي تداخل نصوص أو انزياح في التصميم عند تعديل الثيم أو الخطوط.",
                tip = "حدّث الصور المرجعية عبر flutter test --update-goldens عند إجراء تعديل بصري مقصود فقط."
            ),
            DeepDiveSection(
                title = "تحزيم الإنتاج وحماية الكود (App Bundle, Obfuscation & Tree-Shaking)",
                explanation = "استخدم flutter build appbundle --release --obfuscate --split-debug-info=build/symbols لتوليد ملف AAB مضغوط ومشوّش رموز Dart مع حفظ خرائط الرموز لتحليل الأعطال في Crashlytics، ولا تنسَ تقليص حجم الخطوط والأيقونات غير المستخدمة.",
                tip = "فعّل shrinkResources و minifyEnabled في build.gradle.kts لإصدار Release لتقليص حجم الحزمة بنسبة كبيرة."
            )
        ),
        codeExample = """
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

class EnrollButton extends StatefulWidget {
  const EnrollButton({super.key});
  @override
  State<EnrollButton> createState() => _EnrollButtonState();
}

class _EnrollButtonState extends State<EnrollButton> {
  bool _enrolled = false;

  @override
  Widget build(BuildContext context) {
    return FilledButton(
      key: const Key('enroll_btn'),
      onPressed: () => setState(() => _enrolled = true),
      child: Text(_enrolled ? 'تم التسجيل بنجاح' : 'سجّل في الدبلوم'),
    );
  }
}

void main() {
  testWidgets('النقر على زر التسجيل يحدّث النص تلقائياً', (WidgetTester tester) async {
    await tester.pumpWidget(
      const MaterialApp(home: Scaffold(body: EnrollButton())),
    );

    expect(find.text('سجّل في الدبلوم'), findsOneWidget);
    expect(find.text('تم التسجيل بنجاح'), findsNothing);

    await tester.tap(find.byKey(const Key('enroll_btn')));
    await tester.pump();

    expect(find.text('تم التسجيل بنجاح'), findsOneWidget);
  });
}
""".trimIndent(),
        expectedOutput = "نجاح اختبار الواجهة (1 test passed) بعد التحقق من النص الأولي ومحاكاة النقر وإعادة ضخ الإطار عبر tester.pump().",
        quiz = LessonQuiz(
            question = "ما الفرق بين tester.pump() و tester.pumpAndSettle() في اختبارات واجهة Flutter؟",
            options = listOf(
                "لا يوجد أي فرق بينهما",
                "pump() تُنفّذ إطاراً واحداً بينما pumpAndSettle() تنتظر حتى تنتهي جميع الحركات المتكررة",
                "pumpAndSettle() تعمل مع قواعد البيانات فقط",
                "pump() تحذف التطبيق من الجهاز"
            ),
            correctIndex = 1,
            explanationAr = "pump() مثالية لتحديث فوري أو عند وجود مؤشر تحميل مستمر، بينما pumpAndSettle() تنتظر استقرار كل الإطارات والانتقالات."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fa5",
        levelId = LevelId.ADVANCED,
        orderInLevel = 5,
        title = "الرسم المخصص والواجهات الإبداعية (CustomPainter, Canvas & CustomClipper)",
        subtitle = "رسم المخططات البيانية، الأقواس الدائرية، المنحنيات البصرية (Bezier)، والقص المخصص بأعلى دقة",
        durationMinutes = 28,
        coreConcept = "عندما تحتاج رسماً بيانياً دائرياً مخصصاً، موجات زخرفية، أو توقيعاً يدوياً لا تغطيه الـ Widgets الجاهزة، يمنحك CustomPaint وصولاً مباشراً إلى لوحة Canvas وفرشاة Paint عبر محرك Impeller/Skia بأداء رسومي أصلي فائق.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تشريح CustomPaint و CustomPainter",
                explanation = "يمرر CustomPaint مساحة الرسم (size) إلى دالة paint(Canvas canvas, Size size) حيث ترسم باستخدام Paint لتحديد اللون وسماكة الخط (strokeWidth) ونمط الرسم (PaintingStyle.fill أو stroke) ونهايات الخطوط (StrokeCap.round).",
                tip = "استخدم دالة shouldRepaint(covariant MyPainter oldDelegate) بحذر وأعد true فقط عند تغيّر القيم المؤثرة في الرسم."
            ),
            DeepDiveSection(
                title = "الأشكال الهندسية، الأقواس، والمنحنيات (Path & Bezier)",
                explanation = "تتيح Canvas رسم دوائر (drawCircle)، أقواس تقدم (drawArc)، وتدرجات لونية عبر SweepGradient/LinearGradient داخل Paint.shader. أما المسارات الحرة فتبنيها بـ Path عبر moveTo و lineTo و quadraticBezierTo لرسم موجات وأشكال متقدمة.",
                tip = "تذكّر أن الزوايا في drawArc تُقاس بالراديان (math.pi) وتبدأ من الساعة 3؛ لبدء القوس من الأعلى استخدم -math.pi / 2."
            ),
            DeepDiveSection(
                title = "القص المخصص بـ CustomClipper و ClipPath",
                explanation = "يسمح ClipPath مع CustomClipper<Path> بقص أي Widget (كصورة أو تدرج أو بطاقة) بشكل موجة أو تذكرة مسنّنة أو سداسي. لكن القص المكلف يجب تجنبه داخل قوائم سريعة التمرير بدون RepaintBoundary.",
                tip = "لتحقيق سلاسة 120fps عند تحريك رسوم CustomPainter، مرّر Animation إلى معامل repaint في الباني super(repaint: animation)."
            ),
            DeepDiveSection(
                title = "أداء Canvas واختبارات النقر (hitTest)",
                explanation = "غلّف CustomPaint داخل RepaintBoundary عندما يتغير الرسم بشكل متكرر، وتجنّب إنشاء كائنات Paint أو Path ضخمة بلا داعٍ إن أمكن إعادة استخدامها. كما يمكنك تخصيص hitTest(Offset position) لجعل منطقة مرسومة فقط قابلة للنقر.",
                tip = "مرّر دائماً size مناسباً لـ CustomPaint أو ضع child داخله حتى لا يصبح حجم لوحة الرسم Size.zero."
            )
        ),
        codeExample = """
import 'dart:math' as math;
import 'package:flutter/material.dart';

class DiplomaProgressRing extends StatelessWidget {
  final double progress; // 0.0 -> 1.0
  const DiplomaProgressRing({super.key, required this.progress});

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return RepaintBoundary(
      child: CustomPaint(
        size: const Size.square(140),
        painter: _RingPainter(
          progress: progress.clamp(0.0, 1.0),
          trackColor: scheme.surfaceContainerHighest,
          activeColor: scheme.primary,
        ),
        child: SizedBox(
          width: 140,
          height: 140,
          child: Center(
            child: Text(
              '${'$'}{(progress * 100).round()}%',
              style: Theme.of(context).textTheme.headlineSmall,
            ),
          ),
        ),
      ),
    );
  }
}

class _RingPainter extends CustomPainter {
  final double progress;
  final Color trackColor;
  final Color activeColor;

  const _RingPainter({
    required this.progress,
    required this.trackColor,
    required this.activeColor,
  });

  @override
  void paint(Canvas canvas, Size size) {
    final center = size.center(Offset.zero);
    final radius = (size.shortestSide / 2) - 10;

    final trackPaint = Paint()
      ..color = trackColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 12;

    final activePaint = Paint()
      ..color = activeColor
      ..style = PaintingStyle.stroke
      ..strokeWidth = 12
      ..strokeCap = StrokeCap.round;

    canvas.drawCircle(center, radius, trackPaint);
    canvas.drawArc(
      Rect.fromCircle(center: center, radius: radius),
      -math.pi / 2,
      2 * math.pi * progress,
      false,
      activePaint,
    );
  }

  @override
  bool shouldRepaint(covariant _RingPainter oldDelegate) {
    return oldDelegate.progress != progress ||
        oldDelegate.activeColor != activeColor ||
        oldDelegate.trackColor != trackColor;
  }
}
""".trimIndent(),
        expectedOutput = "حلقة تقدم دائرية مرسومة مباشرة على Canvas مع حواف مستديرة (StrokeCap.round) وإعادة رسم انتقائية عبر shouldRepaint.",
        quiz = LessonQuiz(
            question = "ما دور دالة shouldRepaint في CustomPainter؟",
            options = listOf(
                "تحديد لون الخلفية للتطبيق",
                "إخبار محرك Flutter ما إذا كانت البيانات تغيرت ويستلزم إعادة استدعاء paint() أم يمكن إعادة استخدام الرسم السابق",
                "تحويل الكود إلى Kotlin",
                "حذف اللوحة من الذاكرة"
            ),
            correctIndex = 1,
            explanationAr = "إرجاع false عند عدم تغير الخصائص يمنع إعادة تنفيذ أوامر Canvas بلا داعٍ ويحافظ على سرعة الإطارات."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fa6",
        levelId = LevelId.ADVANCED,
        orderInLevel = 6,
        title = "قنوات المنصة والتكامل الأصلي (MethodChannel, EventChannel & Pigeon)",
        subtitle = "التواصل ثنائي الاتجاه بين Dart وكود Android (Kotlin) و iOS (Swift) بأمان الأنواع",
        durationMinutes = 30,
        coreConcept = "رغم توفر آلاف الحزم على pub.dev، تحتاج التطبيقات الكبرى أحياناً استدعاء SDK أصلي أو حساس نظام غير مغطّى بحزمة جاهزة. يوفّر Flutter قنوات المنصة (Platform Channels) لتبادل الرسائل غير المتزامنة بين Dart وكل من Kotlin و Swift.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "MethodChannel للطلبات الفردية (Request/Response)",
                explanation = "تُنشئ MethodChannel باسم فريد (مثل com.rawaj.app/device) ثم تستدعي invokeMethod<T>('getBatteryLevel', args). في جانب Android يلتقط MethodChannel داخل MainActivity الرسالة ويعيد result.success(...) أو result.error(...).",
                tip = "استخدم معرّف النطاق العكسي (Reverse Domain) لأسماء القنوات لتجنب أي تعارض مع الحزم الأخرى."
            ),
            DeepDiveSection(
                title = "EventChannel لتدفقات البيانات المستمرة (Streams)",
                explanation = "عندما تريد الاستماع لتغييرات مستمرة من النظام (مثل حالة الشحن، حساسات الحركة، أو اتصال Bluetooth)، استخدم EventChannel الذي يحوّل أحداث المنصة الأصلية إلى Dart Stream جاهز للربط بـ StreamBuilder.",
                tip = "تذكّر إلغاء اشتراك StreamSubscription في dispose() لكي يُعلم EventChannel المنصة الأصلية بإيقاف الحساس."
            ),
            DeepDiveSection(
                title = "معالجة PlatformException وضمان سلامة الخيوط",
                explanation = "يجب تغليف استدعاءات invokeMethod داخل try / on PlatformException للتعامل بلباقة مع الأجهزة غير المدعومة أو الأذونات المرفوضة. وفي Android/iOS تأكد من إرجاع النتيجة على الـ Main Thread دائماً.",
                tip = "لفّ استدعاءات MethodChannel داخل Repository قابل للاستبدال (Interface) لتتمكن من اختباره في Unit Tests بدون جهاز."
            ),
            DeepDiveSection(
                title = "التوليد الآمن للأنواع باستخدام Pigeon و FFI",
                explanation = "في التكاملات الكبيرة يقلل Pigeon الأخطاء الإملائية في أسماء الدوال والمفاتيح بتوليد كود Dart و Kotlin و Swift آمن الأنواع تلقائياً. أما استدعاء مكتبات C/C++ عالية الأداء فيتم مباشرة بدون تسلسل رسائل عبر dart:ffi.",
                tip = "اختبر قنوات المنصة محلياً في Flutter باستخدام TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger."
            )
        ),
        codeExample = """
import 'package:flutter/services.dart';

class NativeDeviceBridge {
  static const MethodChannel _methodChannel = MethodChannel('com.rawaj.diploma/device');
  static const EventChannel _batteryStreamChannel = EventChannel('com.rawaj.diploma/battery_events');

  Future<int?> fetchBatteryLevel() async {
    try {
      final level = await _methodChannel.invokeMethod<int>('getBatteryLevel');
      return level;
    } on PlatformException catch (e) {
      // معالجة الخطأ القادم من Kotlin/Swift بدون تعطل التطبيق
      debugPrint('Platform error [${'$'}{e.code}]: ${'$'}{e.message}');
      return null;
    } on MissingPluginException {
      // عند التشغيل في بيئة اختبار بدون تنفيذ أصلي
      return null;
    }
  }

  Stream<String> watchChargingState() {
    return _batteryStreamChannel
        .receiveBroadcastStream()
        .map((event) => event.toString());
  }
}

void debugPrint(String message) {
  // بديل طباعة آمن في بيئة التدريب
  assert(message.isNotEmpty);
}
""".trimIndent(),
        expectedOutput = "جسر نظيف لقنوات المنصة يقرأ مستوى البطارية عبر MethodChannel مع معالجة PlatformException ويراقب التغيرات عبر EventChannel.",
        quiz = LessonQuiz(
            question = "أي نوع من قنوات المنصة في Flutter هو الأنسب للاستماع لتدفق أحداث مستمر من حساس في Android/iOS؟",
            options = listOf(
                "MethodChannel فقط",
                "EventChannel لتحويل أحداث المنصة إلى Dart Stream",
                "LayoutBuilder",
                "SharedPreferences"
            ),
            correctIndex = 1,
            explanationAr = "EventChannel مصمم خصيصاً لبث تدفقات الأحداث المستمرة (Streams) من الكود الأصلي إلى Dart."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fa7",
        levelId = LevelId.ADVANCED,
        orderInLevel = 7,
        title = "التكامل الإنتاجي مع Firebase في Flutter (Auth, Firestore & FCM)",
        subtitle = "ربط المصادقة الآمنة، المزامنة اللحظية بـ withConverter، الاستعلامات المفهرسة، والإشعارات الفورية",
        durationMinutes = 32,
        coreConcept = "يُعد Firebase الشريك السحابي الأشهر لتطبيقات Flutter بفضل حزم FlutterFire الرسمية. سنتعلم هنا أنماط الإنتاج الصحيحة: تهيئة FlutterFire CLI، تحويل المستندات بأمان عبر withConverter، المزامنة اللحظية مع Firestore مع العمل دون إنترنت، وإدارة الإشعارات الفورية FCM.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تهيئة FlutterFire والمصادقة التفاعلية (authStateChanges)",
                explanation = "بعد تهيئة Firebase.initializeApp(options: DefaultFirebaseOptions.currentPlatform) داخل main()، اربط جذر التطبيق بتدفق FirebaseAuth.instance.authStateChanges() ليتحول تلقائياً بين شاشة تسجيل الدخول والشاشة الرئيسية فور تغير حالة الجلسة.",
                tip = "استخدم WidgetsFlutterBinding.ensureInitialized() قبل استدعاء Firebase.initializeApp() دائماً."
            ),
            DeepDiveSection(
                title = "تحويل بيانات Firestore بأمان الأنواع عبر withConverter",
                explanation = "بدلاً من التعامل مع Map<String, dynamic> المتكررة والعرضة للأخطاء في كل شاشة، يتيح withConverter<T> ربط دوال fromFirestore و toFirestore مرة واحدة في المستودع فتصبح جميع الاستعلامات والـ Streams آمنة الأنواع (Type-Safe).",
                tip = "لا تجلب كامل المجموعة دفعة واحدة؛ استخدم limit() و startAfterDocument() للتصفح التدريجي (Pagination)."
            ),
            DeepDiveSection(
                title = "الكتابة الذرية (Batch & Transactions) والعمل دون إنترنت",
                explanation = "يدعم Firestore التخزين المؤقت المحلي تلقائياً على الهاتف، فتظهر تعديلات المستخدم فوراً (Optimistic UI) وتُزامن عند عودة الاتصال. وللعمليات الحساسة كنقل رصيد أو تحديث عداد استخدم runTransaction أو WriteBatch لضمان اتساق البيانات.",
                tip = "احمِ بياناتك دائماً بقواعد Security Rules صارمة من جهة الخادم تتحقق من request.auth.uid وصحة الحقول."
            ),
            DeepDiveSection(
                title = "الإشعارات الفورية (FCM) والتعامل مع حالات التطبيق الثلاث",
                explanation = "يعالج Firebase Messaging الإشعارات في ثلاث حالات: الواجهة الأمامية (onMessage)، الخلفية عند النقر (onMessageOpenedApp)، والتطبيق المغلق (getInitialMessage). ولا تنسَ طلب إذن الإشعارات على Android 13+ و iOS.",
                tip = "خزّن رمز FCM Token لكل مستخدم وحدّثه عبر onTokenRefresh لإرسال إشعارات مخصصة بدقة."
            )
        ),
        codeExample = """
import 'dart:async';
import 'package:flutter/material.dart';

class StudentNote {
  final String id;
  final String title;
  final bool pinned;
  const StudentNote({required this.id, required this.title, this.pinned = false});

  factory StudentNote.fromMap(String id, Map<String, dynamic> map) => StudentNote(
        id: id,
        title: map['title'] as String? ?? '',
        pinned: map['pinned'] as bool? ?? false,
      );

  Map<String, dynamic> toMap() => {'title': title, 'pinned': pinned};
}

abstract class CloudNotesRepository {
  Stream<List<StudentNote>> watchNotes(String uid);
  Future<void> saveNote(String uid, StudentNote note);
}

class LiveNotesSection extends StatelessWidget {
  final Stream<List<StudentNote>> notesStream;
  const LiveNotesSection({super.key, required this.notesStream});

  @override
  Widget build(BuildContext context) {
    return StreamBuilder<List<StudentNote>>(
      stream: notesStream,
      builder: (context, snapshot) {
        if (snapshot.connectionState == ConnectionState.waiting) {
          return const Center(child: CircularProgressIndicator());
        }
        if (snapshot.hasError) {
          return const Center(child: Text('تعذر مزامنة الملاحظات السحابية'));
        }
        final notes = snapshot.data ?? const [];
        if (notes.isEmpty) {
          return const Center(child: Text('لا توجد ملاحظات بعد'));
        }
        return ListView.builder(
          itemCount: notes.length,
          itemBuilder: (_, i) => ListTile(
            leading: Icon(notes[i].pinned ? Icons.push_pin : Icons.note_outlined),
            title: Text(notes[i].title),
          ),
        );
      },
    );
  }
}
""".trimIndent(),
        expectedOutput = "نموذج بيانات آمن مع fromMap/toMap ومستودع سحابي ومراقبة لحظية للحالات الثلاث (التحميل، الخطأ، البيانات) عبر StreamBuilder.",
        quiz = LessonQuiz(
            question = "ما فائدة استخدام withConverter مع مجموعات Cloud Firestore في Flutter؟",
            options = listOf(
                "ضغط الصور تلقائياً",
                "تحويل المستندات تلقائياً بين Map<String, dynamic> وكائنات Dart آمنة الأنواع",
                "إلغاء الحاجة لقواعد الأمان Security Rules",
                "زيادة عدد القراءات المدفوعة"
            ),
            correctIndex = 1,
            explanationAr = "withConverter يوحّد منطق التحويل (fromFirestore/toFirestore) في مكان واحد ويحمي الكود من أخطاء الأنواع وقت التشغيل."
        ),
        track = DiplomaTrack.FLUTTER
    ),
    DartLesson(
        id = "fa8",
        levelId = LevelId.ADVANCED,
        orderInLevel = 8,
        title = "الأمان الإنتاجي، بيئات العمل Flavors و CI/CD التلقائي",
        subtitle = "فصل بيئات التطوير والإنتاج بـ --dart-define، حماية الأسرار، وتدفقات النشر الآلي",
        durationMinutes = 28,
        coreConcept = "المرحلة الأخيرة قبل أن تصبح مهندس Flutter جاهزاً لسوق العمل هي هندسة الإطلاق: فصل بيئات التطوير والتجربة والإنتاج (Flavors)، منع تسرب المفاتيح السرية في الكود، تتبّع الأعطال الإنتاجية، وأتمتة الفحص والبناء والنشر عبر CI/CD.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "فصل البيئات (dev / staging / prod) باستخدام Flavors و --dart-define",
                explanation = "تتيح Flavors تثبيت نسخة التطوير ونسخة الإنتاج معاً على نفس الجهاز بمعرّف حزمة وأيقونة وقاعدة بيانات مستقلة. وتُحقن إعدادات البيئة بأمان وقت البناء عبر --dart-define-from-file=config/prod.json وتُقرأ بـ String.fromEnvironment.",
                tip = "لا ترفع ملفات الأسرار الحقيقية (.env أو keystores أو prod.json) إلى مستودع Git أبداً؛ أضفها إلى .gitignore."
            ),
            DeepDiveSection(
                title = "أساسيات أمان تطبيقات الهاتف في Flutter",
                explanation = "تذكر أن أي مفتاح مضمّن داخل APK/IPA يمكن استخراجه بالهندسة العكسية؛ لذلك تبقى مفاتيح الخادم السرية في Backend فقط. خزّن رموز الجلسة (Tokens) في FlutterSecureStorage، فعّل App Check، واستخدم HTTPS مع تشفير الاتصالات.",
                tip = "فعّل --obfuscate مع --split-debug-info في بناء الإصدار لتصعيب الهندسة العكسية لكود Dart."
            ),
            DeepDiveSection(
                title = "التقاط الأعطال العالمية (FlutterError & PlatformDispatcher)",
                explanation = "في دالة main() اربط FlutterError.onError لأخطاء إطار Flutter، و PlatformDispatcher.instance.onError لأخطاء Dart غير المتزامنة، وأرسل التقارير إلى خدمة مراقبة مثل Firebase Crashlytics مع إخفاء البيانات الشخصية الحساسة.",
                tip = "أضف سجلات سياقية (Breadcrumbs) لتحديد آخر شاشة وإجراء قام به المستخدم قبل العطل."
            ),
            DeepDiveSection(
                title = "خط أنابيب CI/CD الآلي (GitHub Actions / Codemagic)",
                explanation = "في كل Pull Request يشغّل خط CI تلقائياً: flutter pub get ثم flutter analyze ثم dart format --set-exit-if-changed ثم flutter test. وعند الدمج في فرع الإصدار يبني AAB/IPA موقعاً ويرفعه آلياً إلى مسار الاختبار الداخلي (Internal Testing).",
                tip = "ابدأ ببوابات جودة صارمة في analysis_options.yaml (flutter_lints) لمنع تراكم الديون التقنية مع نمو الفريق."
            )
        ),
        codeExample = """
enum AppFlavor { dev, staging, prod }

class AppEnvironment {
  final AppFlavor flavor;
  final String apiBaseUrl;
  final bool enableVerboseLogs;

  const AppEnvironment({
    required this.flavor,
    required this.apiBaseUrl,
    required this.enableVerboseLogs,
  });

  static AppEnvironment fromBuildDefines() {
    const flavorName = String.fromEnvironment('APP_FLAVOR', defaultValue: 'dev');
    const apiUrl = String.fromEnvironment(
      'API_BASE_URL',
      defaultValue: 'https://dev-api.rawaj.academy',
    );
    final parsedFlavor = switch (flavorName) {
      'prod' => AppFlavor.prod,
      'staging' => AppFlavor.staging,
      _ => AppFlavor.dev,
    };
    return AppEnvironment(
      flavor: parsedFlavor,
      apiBaseUrl: apiUrl,
      enableVerboseLogs: parsedFlavor != AppFlavor.prod,
    );
  }
}

void main() {
  final env = AppEnvironment.fromBuildDefines();
  assert(env.apiBaseUrl.startsWith('https://'));
}
""".trimIndent(),
        expectedOutput = "قراءة إعدادات البيئة بأمان وقت البناء عبر String.fromEnvironment وتحديد AppFlavor بدون كتابة مفاتيح سرية داخل الكود.",
        quiz = LessonQuiz(
            question = "ما الممارسة الأمنية الصحيحة للتعامل مع إعدادات البيئات والمفاتيح في تطبيقات Flutter الإنتاجية؟",
            options = listOf(
                "كتابة جميع كلمات المرور ومفاتيح الخادم داخل ملف Dart ورفعه إلى Git",
                "حقن إعدادات البيئة غير السرية بـ --dart-define-from-file وإبقاء أسرار الخادم في Backend محمي",
                "حفظ مفاتيح API في SharedPreferences كنص عادي",
                "تعطيل HTTPS في بيئة الإنتاج"
            ),
            correctIndex = 1,
            explanationAr = "تُمرَّر إعدادات البيئات وقت البناء عبر --dart-define بينما تُحفظ الأسرار الحقيقية على الخادم فقط ولا تُضمّن في حزمة التطبيق."
        ),
        track = DiplomaTrack.FLUTTER
    )
)
