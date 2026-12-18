package com.example.data.curriculum

data class PracticeTaskSpec(
    val promptAr: String,
    val starterCode: String,
    val hintAr: String
)

data class CodeEvaluationResult(
    val passed: Boolean,
    val feedbackAr: String,
    val simulatedOutput: String = ""
)

object DartPracticeEvaluator {

    fun taskForLesson(lesson: DartLesson): PracticeTaskSpec {
        if (lesson.track == DiplomaTrack.FLUTTER) {
            return FlutterPracticeSupport.taskForLesson(lesson)
        }
        if (MultiTrackPracticeSupport.isWebOrKotlinTrack(lesson.track)) {
            return MultiTrackPracticeSupport.taskForLesson(lesson)
        }
        return when (lesson.id) {
            "b0" -> PracticeTaskSpec(
                promptAr = "اكتب برنامج Dart يحتوي على دالة main() يطبع اسمك و3 أدوات من بيئة عمل Flutter التي تعرفت عليها (مثل VS Code و Android Studio و Git) باستخدام print().",
                starterCode = "void main() {\n  // اكتب اسمك وأدوات بيئة عمل Flutter واطبعها باستخدام print()\n  \n}",
                hintAr = "استخدم دالة void main() وبداخلها أمر print('...'); لطباعة اسمك وأدوات مثل Flutter و VS Code و Git."
            )
            "b1" -> PracticeTaskSpec(
                promptAr = "اكتب برنامجاً يبدأ بدالة void main()، يعرّف متغير String لاسمك ومتغير int للسنة، ثم يطبعهما معاً داخل print() باستخدام علامة \$.",
                starterCode = "void main() {\n  // عرّف String و int ثم اطبعهما معاً\n  \n}",
                hintAr = "مثال: String name = 'أحمد'; int year = 2026; print('\$name - \$year');"
            )
            "b2" -> PracticeTaskSpec(
                promptAr = "عرّف ثابتاً باستخدام const أو final، ومتغيراً رقمياً (int أو double)، ثم احسب قيمة جديدة واطبع النتيجة بـ print().",
                starterCode = "void main() {\n  // استخدم const أو final مع int أو double واطبع الناتج\n  \n}",
                hintAr = "عرّف مثلاً: const double tax = 0.15; final price = 100; ثم احسب الإجمالي واطبعه."
            )
            "b3" -> PracticeTaskSpec(
                promptAr = "اكتب برنامجاً يختبر قيمة متغير score باستخدام جملة if / else أو switch أو المعامل الثلاثي (? :) لطباعة النتيجة أو التقدير.",
                starterCode = "void main() {\n  int score = 85;\n  // اكتب الشرط باستخدام if/else أو switch أو ? : واطبع النتيجة\n  \n}",
                hintAr = "استخدم if (score >= 60) { print('ناجح'); } else { print('حاول مجدداً'); }"
            )
            "b4" -> PracticeTaskSpec(
                promptAr = "أنشئ قائمة List أو خريطة Map لعناصر من اختيارك، ثم استخدم حلقة for أو forEach للمرور عليها وطباعة كل عنصر بـ print().",
                starterCode = "void main() {\n  // أنشئ List أو Map ثم مر على عناصرها بحلقة for\n  \n}",
                hintAr = "مثال: List<String> skills = ['Dart', 'Flutter']; for (var s in skills) { print(s); }"
            )
            "b5" -> PracticeTaskSpec(
                promptAr = "اكتب دالة تستقبل معاملاً مسمى {required String name, String? track} وتستخدم عامل الأمان ?? لإسناد قيمة افتراضية، ثم استدعها في main() واطبع الناتج.",
                starterCode = "// عرّف الدالة هنا مستخدماً {required ...} و ??\n\nvoid main() {\n  // استدعِ الدالة واطبع النتيجة\n  \n}",
                hintAr = "استخدم String welcome({required String name, String? track}) { return '\$name - \${track ?? \"Dart\"}'; }"
            )
            "i1" -> PracticeTaskSpec(
                promptAr = "صمّم صنفاً (class) يحتوي على خصائص final ومنشئ (Constructor) ودالة ملخص، ثم أنشئ كائناً منه داخل main() واطبع ملخصه.",
                starterCode = "// صمّم الـ class هنا مع خصائصه والمنشئ\n\nvoid main() {\n  // أنشئ كائناً من الصنف واطبع بياناته\n  \n}",
                hintAr = "مثال: class Student { final String name; Student(this.name); } ثم final s = Student('سارة'); print(s.name);"
            )
            "i2" -> PracticeTaskSpec(
                promptAr = "أنشئ صنفاً أباً وصنفاً فرعياً يرثه باستخدام extends (مع @override أو خاصية خاصة تبدأ بـ _)، ثم جرّب الكائن داخل main().",
                starterCode = "// أنشئ الصنف الأب والصنف الوارث باستخدام extends\n\nvoid main() {\n  // أنشئ كائناً واطبع النتيجة\n  \n}",
                hintAr = "استخدم class User { ... } ثم class VipUser extends User { @override ... }"
            )
            "i3" -> PracticeTaskSpec(
                promptAr = "عرّف صنفاً مجرداً abstract class أو مزيجاً mixin، ثم طبّقه في صنف جديد باستخدام extends أو implements أو with وشغّله في main().",
                starterCode = "// عرّف abstract class أو mixin وطبّقه في صنف\n\nvoid main() {\n  \n}",
                hintAr = "مثال: mixin Logger { void log(String m) => print(m); } ثم class App with Logger {}"
            )
            "i4" -> PracticeTaskSpec(
                promptAr = "اكتب كوداً داخل main() يستخدم كتلة try و catch (أو صنفاً عاماً <T>) لمعالجة خطأ محتمل بأمان وطباعة النتيجة.",
                starterCode = "void main() {\n  // اكتب كتلة try / catch أو استخدم Generics <T>\n  \n}",
                hintAr = "استخدم try { final n = int.parse('abc'); print(n); } catch (e) { print('خطأ: \$e'); }"
            )
            "a1" -> PracticeTaskSpec(
                promptAr = "اكتب دالة غير متزامنة تعيد Future<String> وتستخدم async، ثم استدعها داخل Future<void> main() async باستخدام await واطبع النتيجة.",
                starterCode = "// عرّف دالة Future<String> ... async هنا\n\nFuture<void> main() async {\n  // استدعِ الدالة باستخدام await واطبع النتيجة\n  \n}",
                hintAr = "Future<String> loadData() async { return 'جاهز'; } ثم final res = await loadData(); print(res);"
            )
            "a2" -> PracticeTaskSpec(
                promptAr = "اكتب دالة مولدة Stream تستخدم async* و yield لإرسال قيم متتالية، ثم استقبلها داخل main() عبر await for واطبع كل قيمة.",
                starterCode = "// عرّف دالة Stream باستخدام async* و yield\n\nFuture<void> main() async {\n  // استقبل القيم عبر await for واطبعها\n  \n}",
                hintAr = "Stream<int> steps() async* { yield 1; yield 2; } ثم await for (final s in steps()) { print(s); }"
            )
            "a3" -> PracticeTaskSpec(
                promptAr = "اكتب دالة حسابية ثم نفذها عبر Isolate.run أو Future غير متزامن داخل main() واطبع النتيجة النهائية.",
                starterCode = "// اكتب دالة الحساب ثم استدعها عبر Isolate.run أو Future\n\nFuture<void> main() async {\n  \n}",
                hintAr = "اكتب دالة int calc() => 42; ثم استدعها عبر await Isolate.run(calc) أو Future(() => calc()) واطبع النتيجة."
            )
            "a4" -> PracticeTaskSpec(
                promptAr = "طبّق نمط الحقن البرمجي بإنشاء واجهة abstract class للمستودع وتمريرها عبر منشئ صنف خدمة Service، ثم اطبع التقرير داخل main().",
                starterCode = "// عرّف abstract class للمستودع وصنف Service يستقبله في المنشئ\n\nvoid main() {\n  \n}",
                hintAr = "abstract class Repo { int count(); } و class Service { final Repo repo; Service(this.repo); }"
            )
            else -> PracticeTaskSpec(
                promptAr = lesson.quiz.question.ifBlank {
                    "اكتب برنامج Dart يطبق مفهوم درس «${lesson.title}» داخل دالة main() مع طباعة المخرجات عبر print()."
                },
                starterCode = "void main() {\n  // اكتب تطبيقك العملي لدرس: ${lesson.title}\n  \n}",
                hintAr = lesson.quiz.explanationAr.ifBlank {
                    "راجع مثال الدرس بالأعلى ثم أعد كتابة الفكرة بأسلوبك داخل دالة main()."
                }
            )
        }
    }

    fun taskForDailyChallenge(challenge: DailyChallenge): PracticeTaskSpec {
        if (challenge.useCustomPrompt) {
            return PracticeTaskSpec(
                promptAr = challenge.promptAr,
                starterCode = challenge.codeSnippet.ifBlank {
                    "void main() {\n  // اكتب حلك البرمجي للتحدي\n  \n}"
                },
                hintAr = challenge.hintAr
            )
        }
        return when (challenge.id) {
            "dc_null_chain" -> PracticeTaskSpec(
                promptAr = "اكتب برنامج Dart يعرّف متغيراً قابلاً للعدم String?، ثم يستخدم عاملي ?. و ?? لإسناد قيمة افتراضية وطباعة الناتج عبر print().",
                starterCode = "void main() {\n  String? city;\n  // استخدم ?. و ?? ثم اطبع النتيجة\n  \n}",
                hintAr = "مثال: final label = city?.toUpperCase() ?? 'صنعاء'; print(label);"
            )
            "dc_list_where_map" -> PracticeTaskSpec(
                promptAr = "أنشئ قائمة أرقام List، ثم صفّ عناصرها بـ .where(...) وحوّلها بـ .map(...) واطبع النتيجة عبر print().",
                starterCode = "void main() {\n  final scores = [40, 85, 92, 55];\n  // استخدم where و map ثم اطبع القائمة\n  \n}",
                hintAr = "استخدم scores.where((s) => s >= 60).map((s) => s + 5).toList() ثم print(...)."
            )
            "dc_cascade_operator" -> PracticeTaskSpec(
                promptAr = "عرّف صنفاً (class) يحتوي على دالة أو خاصية، وأنشئ كائناً منه في main() مستخدماً معامل التتابع (..) مرتين على الأقل، ثم اطبع النتيجة.",
                starterCode = "class Builder {\n  String text = '';\n  void add(String part) => text += part;\n}\n\nvoid main() {\n  // استخدم معامل التتابع .. مع Builder واطبع b.text\n  \n}",
                hintAr = "final b = Builder()..add('Dart ')..add('Pro'); print(b.text);"
            )
            "dc_mixin_order" -> PracticeTaskSpec(
                promptAr = "عرّف مزيجين (mixin) وطبّقهما على صنف عبر الكلمة المفتاحية with، ثم استدعِ دالة الصنف داخل main() واطبع المخرج.",
                starterCode = "// عرّف mixin A و mixin B ثم class Service with A, B\n\nvoid main() {\n  \n}",
                hintAr = "mixin A { String tag() => 'A'; } و mixin B { String tag() => 'B'; } ثم print(Service().tag());"
            )
            "dc_async_order" -> PracticeTaskSpec(
                promptAr = "اكتب برنامجاً يوضّح ترتيب حلقة الأحداث بدمج print() المتزامن مع Future(...) أو scheduleMicrotask(...) داخل main().",
                starterCode = "import 'dart:async';\n\nvoid main() {\n  // اكتب print المتزامن مع Future و scheduleMicrotask\n  \n}",
                hintAr = "print('1'); Future(() => print('2')); scheduleMicrotask(() => print('3')); print('4');"
            )
            "dc_stream_filter" -> PracticeTaskSpec(
                promptAr = "اكتب دالة Stream تستخدم async* و yield لإرسال أرقام، ثم صفّها بـ .where(...) أو استقبلها بـ await for داخل main() واطبعها.",
                starterCode = "// عرّف دالة Stream<int> nums() async* مع yield\n\nFuture<void> main() async {\n  // صفّ التدفق أو استقبله واطبع النتيجة\n  \n}",
                hintAr = "Stream<int> nums() async* { yield 2; yield 4; } ثم final list = await nums().where((n) => n.isEven).toList(); print(list);"
            )
            "dc_late_final" -> PracticeTaskSpec(
                promptAr = "عرّف متغيراً باستخدام late final داخل main()، ثم أسند له قيمة نصية مرة واحدة واطبعه عبر print().",
                starterCode = "void main() {\n  // عرّف متغير late final وأسند قيمته ثم اطبعه\n  \n}",
                hintAr = "late final String course; course = 'Rawaj Dart'; print(course);"
            )
            else -> PracticeTaskSpec(
                promptAr = challenge.promptAr,
                starterCode = challenge.codeSnippet.ifBlank {
                    "void main() {\n  // اكتب حلك البرمجي للتحدي\n  \n}"
                },
                hintAr = challenge.hintAr
            )
        }
    }

    fun taskForLevelQuestion(question: LevelQuizQuestion): PracticeTaskSpec {
        if (question.useCustomPrompt) {
            return PracticeTaskSpec(
                promptAr = question.questionAr,
                starterCode = question.codeSnippet?.takeIf { it.isNotBlank() }
                    ?: "void main() {\n  // اكتب الكود المطلوب هنا\n  \n}",
                hintAr = question.explanationAr
            )
        }
        if (FlutterPracticeSupport.isFlutterQuestionId(question.id)) {
            return FlutterPracticeSupport.taskForLevelQuestion(question)
        }
        return when (question.id) {
            "qb_1" -> PracticeTaskSpec(
                promptAr = "اكتب برنامجاً يعرّف ثابتاً وقت الترجمة باستخدام const وآخر وقت التشغيل باستخدام final، ثم اطبع قيمتيهما.",
                starterCode = "void main() {\n  // عرّف const و final واطبعهما\n  \n}",
                hintAr = "const pi = 3.14; final now = DateTime.now(); print('\$pi - \$now');"
            )
            "qb_2" -> PracticeTaskSpec(
                promptAr = "عرّف متغيراً قابلاً للعدم (مثل String?) ثم اطبع قيمة بديلة عند كونه null باستخدام المعامل ??.",
                starterCode = "void main() {\n  String? nickname;\n  // اطبع nickname أو قيمة بديلة باستخدام ??\n  \n}",
                hintAr = "print(nickname ?? 'طالب رواج');"
            )
            "qb_3" -> PracticeTaskSpec(
                promptAr = "أنشئ مجموعة Set لمنع تكرار العناصر وأضف لها عنصراً مكرراً، ثم اطبعها داخل main().",
                starterCode = "void main() {\n  // أنشئ Set<String> أو Set<int> واطبعها\n  \n}",
                hintAr = "final skills = <String>{'Dart', 'Flutter', 'Dart'}; print(skills);"
            )
            "qb_4" -> PracticeTaskSpec(
                promptAr = "اكتب دالة تستقبل معاملاً مسمى إجبارياً باستخدام {required ...}، ثم استدعها داخل main() واطبع الناتج.",
                starterCode = "// عرّف الدالة مع {required ...}\n\nvoid main() {\n  \n}",
                hintAr = "void greet({required String username}) => print('أهلاً \$username'); ثم greet(username: 'سعد');"
            )
            "qi_1" -> PracticeTaskSpec(
                promptAr = "صمّم صنفاً (class) يحتوي على خاصية خاصة تبدأ بشرطة سفلية _ ودالة لقراءتها، ثم أنشئ كائناً منه واطبع القيمة في main().",
                starterCode = "// عرّف class بخاصية خاصة تبدأ بـ _\n\nvoid main() {\n  \n}",
                hintAr = "class Wallet { int _balance = 100; int get balance => _balance; } ثم print(Wallet().balance);"
            )
            "qi_2" -> PracticeTaskSpec(
                promptAr = "عرّف صنفاً أباً ومزيجاً مقيداً بـ mixin ... on، ثم طبّقه في صنف فرعي extends مع with واستدعه في main().",
                starterCode = "// عرّف class أب و mixin مقيد بـ on وصنف فرعي\n\nvoid main() {\n  \n}",
                hintAr = "class Bird {} mixin Flyable on Bird { void fly() => print('يحلق'); } class Eagle extends Bird with Flyable {}"
            )
            "qi_3" -> PracticeTaskSpec(
                promptAr = "اكتب كتلة try و on أو catch داخل main() لالتقاط خطأ FormatException أو غيره بأمان وطباعة رسالة واضحة.",
                starterCode = "void main() {\n  // اكتب try و on FormatException / catch\n  \n}",
                hintAr = "try { print(int.parse('abc')); } on FormatException catch (e) { print('خطأ: \$e'); }"
            )
            "qi_4" -> PracticeTaskSpec(
                promptAr = "صمّم صنفاً (class) يحتوي على منشئ factory يُرجع نسخة من الصنف، ثم اختبره داخل main() واطبع النتيجة.",
                starterCode = "// عرّف class يحتوي على factory constructor\n\nvoid main() {\n  \n}",
                hintAr = "class Config { final String mode; Config._(this.mode); factory Config.prod() => Config._('prod'); }"
            )
            "qa_1" -> PracticeTaskSpec(
                promptAr = "اكتب دالة Future<int> أو Future<String> موسومة بـ async، ثم استدعها بـ await داخل Future<void> main() async واطبع النتيجة.",
                starterCode = "// عرّف دالة Future مع async\n\nFuture<void> main() async {\n  \n}",
                hintAr = "Future<int> load() async => 42; ثم print(await load());"
            )
            "qa_2" -> PracticeTaskSpec(
                promptAr = "اكتب كوداً داخل main() يجدول مهمة عاجلة عبر scheduleMicrotask (أو Future.microtask) ومهمة Future، مع طباعة الرسائل.",
                starterCode = "import 'dart:async';\n\nvoid main() {\n  // استخدم scheduleMicrotask و Future مع print\n  \n}",
                hintAr = "scheduleMicrotask(() => print('micro')); Future(() => print('event')); print('sync');"
            )
            "qa_3" -> PracticeTaskSpec(
                promptAr = "اكتب دالة Stream تستخدم async* و yield لإطلاق قيم متسلسلة، ثم استقبلها بـ await for في main() واطبعها.",
                starterCode = "// عرّف دالة Stream باستخدام async* و yield\n\nFuture<void> main() async {\n  \n}",
                hintAr = "Stream<int> seq() async* { yield 1; yield 2; } ثم await for (final n in seq()) { print(n); }"
            )
            "qa_4" -> PracticeTaskSpec(
                promptAr = "نفّذ دالة معالجة عبر Isolate.run داخل Future<void> main() async واطبع النتيجة النهائية بـ print().",
                starterCode = "import 'dart:isolate';\n\nFuture<void> main() async {\n  // استدعِ Isolate.run واطبع النتيجة\n  \n}",
                hintAr = "final res = await Isolate.run(() => 21 * 2); print(res);"
            )
            else -> PracticeTaskSpec(
                promptAr = question.questionAr,
                starterCode = "void main() {\n  // اكتب الكود المطلوب هنا\n  \n}",
                hintAr = question.explanationAr
            )
        }
    }

    fun evaluateCode(lesson: DartLesson, rawCode: String): CodeEvaluationResult {
        if (lesson.track == DiplomaTrack.FLUTTER) {
            val (cleaned, syntaxError) = FlutterPracticeSupport.evaluateFlutterBaseSyntax(
                rawCode = rawCode,
                stripComments = ::stripComments,
                checkBalancedDelimiters = ::checkBalancedDelimiters
            )
            if (syntaxError != null || cleaned == null) {
                return syntaxError ?: evaluateBaseSyntaxError(rawCode)
            }
            val conceptError = FlutterPracticeSupport.checkLessonConstructs(lesson.id, cleaned)
            if (conceptError != null) {
                return CodeEvaluationResult(passed = false, feedbackAr = conceptError)
            }
            return CodeEvaluationResult(
                passed = true,
                feedbackAr = "أحسنت! كود Flutter سليم ويطبق مهارات الدرس بنجاح. تم إتمام الدرس وفتح التالي.",
                simulatedOutput = "✓ تم التحقق من شجرة Widgets وبنية Flutter بنجاح"
            )
        }

        if (MultiTrackPracticeSupport.isWebOrKotlinTrack(lesson.track)) {
            return MultiTrackPracticeSupport.evaluateCode(
                track = lesson.track,
                rawCode = rawCode,
                expectedOutput = lesson.expectedOutput
            )
        }

        val codeWithoutComments = evaluateBaseSyntax(rawCode)
            ?: return evaluateBaseSyntaxError(rawCode)

        val conceptError = checkLessonConstructs(lesson.id, codeWithoutComments)
        if (conceptError != null) {
            return CodeEvaluationResult(passed = false, feedbackAr = conceptError)
        }

        val preview = extractSimulatedPrintOutput(codeWithoutComments)
        return CodeEvaluationResult(
            passed = true,
            feedbackAr = "أحسنت! الكود سليم ويطبق مهارات الدرس بنجاح. تم إتمام الدرس وفتح التالي.",
            simulatedOutput = preview
        )
    }

    fun evaluateDailyChallengeCode(challenge: DailyChallenge, rawCode: String): CodeEvaluationResult {
        val codeWithoutComments = evaluateBaseSyntax(rawCode)
            ?: return evaluateBaseSyntaxError(rawCode)

        if (!challenge.useCustomPrompt) {
            val challengeError = checkDailyChallengeConstructs(challenge.id, codeWithoutComments)
            if (challengeError != null) {
                return CodeEvaluationResult(passed = false, feedbackAr = challengeError)
            }
        }

        val preview = extractSimulatedPrintOutput(codeWithoutComments)
        return CodeEvaluationResult(
            passed = true,
            feedbackAr = "عمل رائع! اجتزت التحدي بكتابة الكود بنجاح واكتسبت +${challenge.xpReward} XP.",
            simulatedOutput = preview
        )
    }

    fun evaluateLevelQuestionCode(question: LevelQuizQuestion, rawCode: String): CodeEvaluationResult {
        if (MultiTrackPracticeSupport.isWebOrKotlinQuestionId(question.id)) {
            return MultiTrackPracticeSupport.evaluateCode(
                track = MultiTrackPracticeSupport.trackFromQuestionId(question.id),
                rawCode = rawCode,
                expectedOutput = "تم اجتياز مهمة التقييم بنجاح ✓"
            )
        }
        if (!question.useCustomPrompt && FlutterPracticeSupport.isFlutterQuestionId(question.id)) {
            val (cleaned, syntaxError) = FlutterPracticeSupport.evaluateFlutterBaseSyntax(
                rawCode = rawCode,
                stripComments = ::stripComments,
                checkBalancedDelimiters = ::checkBalancedDelimiters
            )
            if (syntaxError != null || cleaned == null) {
                return syntaxError ?: evaluateBaseSyntaxError(rawCode)
            }
            val taskError = FlutterPracticeSupport.checkLevelQuestionConstructs(question.id, cleaned)
            if (taskError != null) {
                return CodeEvaluationResult(passed = false, feedbackAr = taskError)
            }
            return CodeEvaluationResult(
                passed = true,
                feedbackAr = "ممتاز! كود Flutter يحقق متطلبات هذه المهمة البرمجية بنجاح.",
                simulatedOutput = "✓ تم اجتياز مهمة تقييم Flutter بنجاح"
            )
        }

        val codeWithoutComments = evaluateBaseSyntax(rawCode)
            ?: return evaluateBaseSyntaxError(rawCode)

        if (!question.useCustomPrompt) {
            val taskError = checkLevelQuestionConstructs(question.id, codeWithoutComments)
            if (taskError != null) {
                return CodeEvaluationResult(passed = false, feedbackAr = taskError)
            }
        }

        val preview = extractSimulatedPrintOutput(codeWithoutComments)
        return CodeEvaluationResult(
            passed = true,
            feedbackAr = "ممتاز! الكود يحقق متطلبات هذه المهمة البرمجية بنجاح.",
            simulatedOutput = preview
        )
    }

    fun taskForProject(project: PracticalProjectSpec): PracticeTaskSpec {
        if (project.track == DiplomaTrack.FLUTTER) {
            return FlutterPracticeSupport.taskForProject(project)
        }
        if (MultiTrackPracticeSupport.isWebOrKotlinTrack(project.track)) {
            return MultiTrackPracticeSupport.taskForProject(project)
        }
        return when (project.id) {
            "proj_beginner" -> PracticeTaskSpec(
                promptAr = "نفّذ مشروع حاسبة المصاريف بيدك: عرّف دالة تستقبل Map<String, double> وميزانية، استخدم حلقة تكرار وجملة شرطية و ?? إن لزم، ثم استدعها في main() واطبع النتائج عبر print().",
                starterCode = "// عرّف دالة تحليل المصاريف هنا\n\nvoid main() {\n  final expenses = {'تعليم': 350.0, 'مواصلات': 120.0};\n  // استدعِ دالتك واطبع الملخص\n  \n}",
                hintAr = "استخدم Map<String, double>، وحلقة for أو forEach لحساب المجموع وأعلى فئة، وجملة if أو (? :) للمقارنة مع الميزانية و print()."
            )
            "proj_intermediate" -> PracticeTaskSpec(
                promptAr = "نفّذ نظام المكتبة بـ OOP: صمّم صنفاً بخصائص خاصة تبدأ بـ _ ومزيجاً mixin عبر with ومعالجة استثناء عبر throw أو try/catch، ثم اختبره في main() واطبع المخرجات.",
                starterCode = "// عرّف mixin و class بخصائص خاصة _ و throw/try-catch\n\nvoid main() {\n  // أنشئ كائناً وجرّب الاستعارة مع try/catch\n  \n}",
                hintAr = "عرّف mixin Logger {...} و class Book with Logger { int _copies; ... } مع throw أو try/catch و print()."
            )
            "proj_advanced" -> PracticeTaskSpec(
                promptAr = "ابنِ محرك المزامنة: عرّف واجهة abstract class، ودالة async تستخدم Future، ودالة تدفق Stream تستخدم async* و yield، ثم استقبل التدفق داخل main() واطبعه.",
                starterCode = "// عرّف abstract class و Stream<String> ... async* مع yield\n\nFuture<void> main() async {\n  // استدعِ المحرك عبر await / await for واطبع الحالة\n  \n}",
                hintAr = "استخدم abstract class SyncSource { Future<String> syncModule(); } ثم Stream<String> run() async* { yield ...; } و await for."
            )
            "proj_capstone" -> PracticeTaskSpec(
                promptAr = "اكتب نواة مشروع التخرج (المتجر الإلكتروني): أنشئ أصناف النماذج بـ class و const/final، عالج نقص المخزون بـ throw أو try/catch، واستخدم Future أو Stream غير متزامن داخل main().",
                starterCode = "// اكتب نماذج المتجر (class + const/final) والخدمة غير المتزامنة\n\nFuture<void> main() async {\n  // شغّل سيناريو الطلب واطبع الحالات\n  \n}",
                hintAr = "اجمع بين class و final/const و try/catch أو throw مع Future/async أو Stream/async* و print()."
            )
            else -> PracticeTaskSpec(
                promptAr = project.summary,
                starterCode = "void main() {\n  // اكتب كود تنفيذ المشروع هنا\n  \n}",
                hintAr = project.requirements.joinToString("\n• ", prefix = "• ")
            )
        }
    }

    fun evaluateProjectCode(project: PracticalProjectSpec, rawCode: String): CodeEvaluationResult {
        if (project.track == DiplomaTrack.FLUTTER) {
            val (cleaned, syntaxError) = FlutterPracticeSupport.evaluateFlutterBaseSyntax(
                rawCode = rawCode,
                stripComments = ::stripComments,
                checkBalancedDelimiters = ::checkBalancedDelimiters
            )
            if (syntaxError != null || cleaned == null) {
                return syntaxError ?: evaluateBaseSyntaxError(rawCode)
            }
            val projectError = FlutterPracticeSupport.checkProjectConstructs(project.id, cleaned)
            if (projectError != null) {
                return CodeEvaluationResult(passed = false, feedbackAr = projectError)
            }
            return CodeEvaluationResult(
                passed = true,
                feedbackAr = "عمل مميز! كود مشروع Flutter يستوفي المتطلبات التقنية الأساسية بنجاح وتم اعتماده.",
                simulatedOutput = "✓ تم التحقق من هيكل ومكونات مشروع Flutter بنجاح"
            )
        }

        val codeWithoutComments = evaluateBaseSyntax(rawCode)
            ?: return evaluateBaseSyntaxError(rawCode)

        val projectError = checkProjectConstructs(project.id, codeWithoutComments)
        if (projectError != null) {
            return CodeEvaluationResult(passed = false, feedbackAr = projectError)
        }

        val preview = extractSimulatedPrintOutput(codeWithoutComments)
        return CodeEvaluationResult(
            passed = true,
            feedbackAr = "عمل مميز! كود المشروع يستوفي المتطلبات التقنية الأساسية بنجاح وتم اعتماده.",
            simulatedOutput = preview
        )
    }

    fun evaluateSandboxCode(rawCode: String): CodeEvaluationResult {
        val codeWithoutComments = evaluateBaseSyntax(rawCode)
            ?: return evaluateBaseSyntaxError(rawCode)

        val preview = extractSimulatedPrintOutput(codeWithoutComments)
        return CodeEvaluationResult(
            passed = true,
            feedbackAr = "الكود سليم تركيبياً وجاهز للتشغيل! يمكنك أيضاً الاستعانة بالذكاء الاصطناعي لتنفيذه وتفصيل مخرجاته.",
            simulatedOutput = preview
        )
    }

    fun evaluateAiChallengeSyntax(rawCode: String): CodeEvaluationResult {
        val codeWithoutComments = evaluateBaseSyntax(rawCode)
            ?: return evaluateBaseSyntaxError(rawCode)
        return CodeEvaluationResult(
            passed = true,
            feedbackAr = "الصيغة الأساسية لـ Dart سليمة.",
            simulatedOutput = extractSimulatedPrintOutput(codeWithoutComments)
        )
    }

    fun evaluateAiChallengeLocalSuite(
        challenge: AiPersonalizedChallenge,
        rawCode: String
    ): AutomatedTestSuiteResult {
        val codeWithoutComments = evaluateBaseSyntax(rawCode)
        if (codeWithoutComments == null) {
            val syntaxErr = evaluateBaseSyntaxError(rawCode)
            return AutomatedTestSuiteResult(
                allPassed = false,
                scorePercent = 0,
                passedCount = 0,
                totalCount = challenge.testCases.size.coerceAtLeast(1),
                simulatedConsoleOutput = "",
                summaryFeedbackAr = syntaxErr.feedbackAr,
                caseResults = listOf(
                    AutomatedTestCaseResult(
                        nameAr = "فحص الصيغة الأساسية لـ Dart",
                        passed = false,
                        expectedOutput = "كود Dart سليم مع main() و print()",
                        actualOutput = "خطأ تركيبي",
                        reasonAr = syntaxErr.feedbackAr
                    )
                )
            )
        }

        val cases = challenge.testCases.ifEmpty {
            listOf(
                AiChallengeTestCase(
                    nameAr = "سلامة هيكل برنامج Dart",
                    inputDescriptionAr = "التحقق من وجود main() و print()",
                    expectedOutput = "طباعة النتيجة عبر print()",
                    requiredTokens = listOf("main(", "print(")
                )
            )
        }

        val results = cases.map { tc ->
            val missingTokens = tc.requiredTokens.filter { token ->
                token.isNotBlank() && !codeWithoutComments.contains(token)
            }
            val ok = missingTokens.isEmpty()
            AutomatedTestCaseResult(
                nameAr = tc.nameAr,
                passed = ok,
                expectedOutput = tc.expectedOutput,
                actualOutput = if (ok) "العناصر المطلوبة متوفرة في الكود" else "ينقص: ${missingTokens.joinToString(", ")}",
                reasonAr = if (ok) {
                    "العناصر التركيبية المتوقعة موجودة؛ اضغط «اختبار الحل تلقائياً» للتحقق الكامل بالذكاء الاصطناعي."
                } else {
                    "يفتقد الكود العناصر المتوقعة لهذه الحالة: ${missingTokens.joinToString("، ")}"
                }
            )
        }

        val passedCount = results.count { it.passed }
        val total = results.size.coerceAtLeast(1)
        val score = (passedCount * 100) / total
        val preview = extractSimulatedPrintOutput(codeWithoutComments)
        return AutomatedTestSuiteResult(
            allPassed = passedCount == total,
            scorePercent = score,
            passedCount = passedCount,
            totalCount = total,
            simulatedConsoleOutput = preview,
            summaryFeedbackAr = if (passedCount == total) {
                "الفحص المحلي السريع ناجح ($passedCount/$total)! شغّل «اختبار الحل تلقائياً» لاعتماد الحل وكسب XP."
            } else {
                "نجح $passedCount من $total في الفحص المحلي. استكمل العناصر الناقصة ثم أعد الاختبار."
            },
            caseResults = results
        )
    }

    private fun evaluateBaseSyntax(rawCode: String): String? {
        val trimmed = rawCode.trim()
        if (trimmed.isEmpty()) return null
        val codeWithoutComments = stripComments(trimmed)
        if (codeWithoutComments.length < 22) return null
        if (checkBalancedDelimiters(codeWithoutComments) != null) return null
        if (!Regex("""\bmain\s*\(""").containsMatchIn(codeWithoutComments)) return null
        if (!codeWithoutComments.contains(";") && !codeWithoutComments.contains("=>")) return null
        if (!Regex("""\bprint\s*\(""").containsMatchIn(codeWithoutComments)) return null
        return codeWithoutComments
    }

    private fun evaluateBaseSyntaxError(rawCode: String): CodeEvaluationResult {
        val trimmed = rawCode.trim()
        if (trimmed.isEmpty()) {
            return CodeEvaluationResult(
                passed = false,
                feedbackAr = "حقل الكود فارغ! اكتب كود Dart بيدك أولاً ثم اضغط على فحص الكود."
            )
        }

        val codeWithoutComments = stripComments(trimmed)
        if (codeWithoutComments.length < 22) {
            return CodeEvaluationResult(
                passed = false,
                feedbackAr = "الكود قصير جداً أو يحتوي على تعليقات فقط. اكتب أوامر Dart الفعلية داخل الدالة."
            )
        }

        val balanceError = checkBalancedDelimiters(codeWithoutComments)
        if (balanceError != null) {
            return CodeEvaluationResult(passed = false, feedbackAr = balanceError)
        }

        if (!Regex("""\bmain\s*\(""").containsMatchIn(codeWithoutComments)) {
            return CodeEvaluationResult(
                passed = false,
                feedbackAr = "تأكد من وجود نقطة البداية main() في الكود مثل: void main() { ... }"
            )
        }

        if (!codeWithoutComments.contains(";") && !codeWithoutComments.contains("=>")) {
            return CodeEvaluationResult(
                passed = false,
                feedbackAr = "تذكر إنهاء تعليمات Dart البرمجية بفاصلة منقوطة (;) في نهاية الأسطر."
            )
        }

        return CodeEvaluationResult(
            passed = false,
            feedbackAr = "أضف أمر الطباعة print(...) لعرض نتيجة برنامجك والتحقق منه."
        )
    }

    private fun stripComments(code: String): String {
        val out = StringBuilder(code.length)
        var i = 0
        var inSingle = false
        var inDouble = false
        var escaped = false
        while (i < code.length) {
            val ch = code[i]
            if (inSingle || inDouble) {
                out.append(ch)
                if (escaped) {
                    escaped = false
                } else if (ch == '\\') {
                    escaped = true
                } else if (inSingle && ch == '\'') {
                    inSingle = false
                } else if (inDouble && ch == '"') {
                    inDouble = false
                }
                i++
                continue
            }
            if (ch == '\'' ) {
                inSingle = true
                out.append(ch)
                i++
                continue
            }
            if (ch == '"') {
                inDouble = true
                out.append(ch)
                i++
                continue
            }
            if (ch == '/' && i + 1 < code.length && code[i + 1] == '/') {
                i += 2
                while (i < code.length && code[i] != '\n') i++
                continue
            }
            if (ch == '/' && i + 1 < code.length && code[i + 1] == '*') {
                i += 2
                while (i + 1 < code.length && !(code[i] == '*' && code[i + 1] == '/')) i++
                i = if (i + 1 < code.length) i + 2 else code.length
                continue
            }
            out.append(ch)
            i++
        }
        return out.toString().trim()
    }

    private fun checkBalancedDelimiters(code: String): String? {
        var curly = 0
        var paren = 0
        var square = 0
        var inSingle = false
        var inDouble = false
        var escaped = false

        for (ch in code) {
            if (escaped) {
                escaped = false
                continue
            }
            if (ch == '\\' && (inSingle || inDouble)) {
                escaped = true
                continue
            }
            if (ch == '\'' && !inDouble) {
                inSingle = !inSingle
                continue
            }
            if (ch == '"' && !inSingle) {
                inDouble = !inDouble
                continue
            }
            if (inSingle || inDouble) continue

            when (ch) {
                '{' -> curly++
                '}' -> {
                    curly--
                    if (curly < 0) return "يوجد قوس إغلاق '}' زائد بدون قوس فتح '{'."
                }
                '(' -> paren++
                ')' -> {
                    paren--
                    if (paren < 0) return "يوجد قوس إغلاق ')' زائد بدون قوس فتح '('."
                }
                '[' -> square++
                ']' -> {
                    square--
                    if (square < 0) return "يوجد قوس إغلاق ']' زائد بدون قوس فتح '['."
                }
            }
        }

        if (inSingle) return "علامة التنصيص المفردة (') غير مغلقة في النص."
        if (inDouble) return "علامة التنصيص المزدوجة (\") غير مغلقة في النص."
        if (curly != 0) return "الأقواس المعقوفة { } غير متوازنة. تأكد من إغلاق كل '{' بـ '}'."
        if (paren != 0) return "الأقواس الدائرية ( ) غير متوازنة."
        if (square != 0) return "الأقواس المربعة [ ] غير متوازنة."
        return null
    }

    private fun checkLessonConstructs(lessonId: String, code: String): String? {
        return when (lessonId) {
            "b0" -> {
                val printCount = Regex("""\bprint\s*\(""").findAll(code).count()
                if (printCount < 1 || code.length < 40) {
                    "اكتب على الأقل اسمك وأسماء 3 أدوات من بيئة عمل Flutter واطبعها باستخدام print()."
                } else null
            }
            "b1" -> {
                val hasVar = Regex("""\b(String|int|var|final)\b""").containsMatchIn(code)
                if (!hasVar) "عرّف متغيراً على الأقل (مثل String name أو int year) ثم اطبعه داخل print()." else null
            }
            "b2" -> {
                val hasConstOrFinal = Regex("""\b(const|final)\b""").containsMatchIn(code)
                val hasNumber = Regex("""\b(int|double|num|var|final|const)\b""").containsMatchIn(code)
                when {
                    !hasConstOrFinal -> "يتطلب هذا الدرس تعريف ثابت باستخدام const أو final."
                    !hasNumber -> "استخدم نوعاً رقمياً مثل int أو double لإجراء عملية حسابية."
                    else -> null
                }
            }
            "b3" -> {
                val hasBranch = Regex("""\b(if|switch)\b""").containsMatchIn(code) || code.contains("?")
                if (!hasBranch) "استخدم جملة شرطية (if / else أو switch أو المعامل الثلاثي ? :) لاتخاذ قرار في الكود." else null
            }
            "b4" -> {
                val hasCollection = Regex("""\b(List|Map|Set)\b""").containsMatchIn(code) ||
                    (code.contains("[") && code.contains("]"))
                val hasLoop = Regex("""\b(for|while|forEach)\b""").containsMatchIn(code)
                when {
                    !hasCollection -> "أنشئ قائمة List أو خريطة Map أولاً (مثال: ['Dart', 'Flutter'])."
                    !hasLoop -> "استخدم حلقة تكرارية (for أو forEach أو while) للمرور على عناصر المجموعة."
                    else -> null
                }
            }
            "b5" -> {
                val hasNullSafety = code.contains("??") || code.contains("?") || Regex("""\brequired\b""").containsMatchIn(code)
                if (!hasNullSafety) "طبّق قواعد Null Safety في دالتك باستخدام ? أو ?? أو required." else null
            }
            "i1" -> {
                if (!Regex("""\bclass\s+[A-Za-z_][A-Za-z0-9_]*""").containsMatchIn(code)) {
                    "يتطلب الدرس تعريف صنف باستخدام الكلمة المفتاحية class ثم إنشاء كائن منه داخل main()."
                } else null
            }
            "i2" -> {
                val hasClass = Regex("""\bclass\s+[A-Za-z_][A-Za-z0-9_]*""").containsMatchIn(code)
                val hasOopFeature = Regex("""\bextends\b""").containsMatchIn(code) ||
                    code.contains("@override") ||
                    Regex("""\b_[A-Za-z0-9_]+""").containsMatchIn(code)
                when {
                    !hasClass -> "عرّف الأصناف المطلوبة باستخدام class."
                    !hasOopFeature -> "استخدم الوراثة (extends) أو التغليف (_) أو @override في الصنف."
                    else -> null
                }
            }
            "i3" -> {
                val hasAbstraction = Regex("""\b(abstract|mixin|implements|with|extension)\b""").containsMatchIn(code)
                if (!hasAbstraction) "عرّف abstract class أو mixin أو extension وطبّقه داخل الكود." else null
            }
            "i4" -> {
                val hasTryCatch = Regex("""\btry\b""").containsMatchIn(code) && Regex("""\bcatch\b|\bon\b""").containsMatchIn(code)
                val hasGeneric = Regex("""\bclass\s+[A-Za-z_][A-Za-z0-9_]*\s*<""").containsMatchIn(code)
                if (!hasTryCatch && !hasGeneric) {
                    "استخدم كتلة try / catch لمعالجة الأخطاء أو عرّف صنفاً عاماً باستخدام <T>."
                } else null
            }
            "a1" -> {
                val hasFuture = Regex("""\bFuture\b""").containsMatchIn(code)
                val hasAsync = Regex("""\basync\b""").containsMatchIn(code)
                val hasAwait = Regex("""\bawait\b""").containsMatchIn(code)
                when {
                    !hasFuture -> "استخدم Future لتمثيل العملية غير المتزامنة."
                    !hasAsync || !hasAwait -> "استخدم الكلمتين المفتاحيتين async و await لتنفيذ الدالة غير المتزامنة."
                    else -> null
                }
            }
            "a2" -> {
                val hasStream = Regex("""\bStream\b""").containsMatchIn(code) || Regex("""\bStreamController\b""").containsMatchIn(code)
                val hasEmitter = code.contains("async*") || Regex("""\byield\b|\blisten\b""").containsMatchIn(code)
                when {
                    !hasStream -> "استخدم Stream أو StreamController في الكود."
                    !hasEmitter -> "استخدم async* مع yield أو listen لإرسال واستقبال قيم التدفق."
                    else -> null
                }
            }
            "a3" -> {
                val hasAsyncOrIsolate = Regex("""\b(Isolate|Future|async)\b""").containsMatchIn(code)
                if (!hasAsyncOrIsolate) "نفّذ العملية الحسابية عبر Isolate.run أو Future غير متزامن." else null
            }
            "a4" -> {
                val hasInterface = Regex("""\b(abstract|implements)\b""").containsMatchIn(code)
                val hasClass = Regex("""\bclass\s+[A-Za-z_][A-Za-z0-9_]*""").containsMatchIn(code)
                if (!hasInterface || !hasClass) {
                    "عرّف واجهة abstract class للمستودع ومررها عبر المنشئ إلى صنف الخدمة."
                } else null
            }
            else -> null
        }
    }

    private fun checkDailyChallengeConstructs(challengeId: String, code: String): String? {
        return when (challengeId) {
            "dc_null_chain" -> {
                if (!code.contains("?.") || !code.contains("??")) {
                    "استخدم معامل الوصول الآمن (?.) ومعامل القيمة البديلة (??) في الكود."
                } else null
            }
            "dc_list_where_map" -> {
                if (!code.contains(".where(") || !code.contains(".map(")) {
                    "استخدم دالتي .where(...) و .map(...) لتحويل القائمة وتصفيتها."
                } else null
            }
            "dc_cascade_operator" -> {
                val hasClass = Regex("""\bclass\s+[A-Za-z_][A-Za-z0-9_]*""").containsMatchIn(code)
                if (!hasClass || !code.contains("..")) {
                    "عرّف class واستخدم معامل التتابع (..) لاستدعاء الدوال على الكائن."
                } else null
            }
            "dc_mixin_order" -> {
                val mixinCount = Regex("""\bmixin\s+[A-Za-z_][A-Za-z0-9_]*""").findAll(code).count()
                val hasWith = Regex("""\bwith\b""").containsMatchIn(code)
                if (mixinCount < 2 || !hasWith) {
                    "عرّف مزيجين (mixin) على الأقل وطبقهما على صنف باستخدام with."
                } else null
            }
            "dc_async_order" -> {
                val hasAsyncItem = Regex("""\b(Future|scheduleMicrotask)\b""").containsMatchIn(code)
                if (!hasAsyncItem) {
                    "استخدم Future أو scheduleMicrotask بجانب print() لتوضيح Event Loop."
                } else null
            }
            "dc_stream_filter" -> {
                val hasStream = Regex("""\bStream\b""").containsMatchIn(code)
                val hasGenerator = code.contains("async*") && Regex("""\byield\b""").containsMatchIn(code)
                if (!hasStream || !hasGenerator) {
                    "عرّف دالة Stream باستخدام async* و yield ثم اطبع المخرجات."
                } else null
            }
            "dc_late_final" -> {
                val hasLateFinal = Regex("""\blate\s+final\b""").containsMatchIn(code)
                if (!hasLateFinal) {
                    "عرّف متغيراً باستخدام late final ثم أسند له قيمة واحدة واطبعها."
                } else null
            }
            else -> null
        }
    }

    private fun checkLevelQuestionConstructs(questionId: String, code: String): String? {
        return when (questionId) {
            "qb_1" -> {
                val hasConst = Regex("""\bconst\b""").containsMatchIn(code)
                val hasFinal = Regex("""\bfinal\b""").containsMatchIn(code)
                if (!hasConst || !hasFinal) "عرّف كلاً من const و final داخل main() واطبعهما." else null
            }
            "qb_2" -> {
                if (!code.contains("?") || !code.contains("??")) {
                    "عرّف متغيراً قابلاً للعدم (?) واستخدم معه معامل القيمة الافتراضية (??)."
                } else null
            }
            "qb_3" -> {
                val hasSet = Regex("""\bSet\b""").containsMatchIn(code) || code.contains("{") && code.contains("}")
                val hasVariable = Regex("""\b(final|var|Set)\b""").containsMatchIn(code)
                if (!hasSet || !hasVariable) {
                    "أنشئ مجموعة Set (مثل Set<String> أو <String>{...}) واطبعها."
                } else null
            }
            "qb_4" -> {
                if (!Regex("""\brequired\b""").containsMatchIn(code)) {
                    "استخدم الكلمة المفتاحية required داخل المعاملات المسماة {...} للدالة."
                } else null
            }
            "qi_1" -> {
                val hasClass = Regex("""\bclass\s+[A-Za-z_][A-Za-z0-9_]*""").containsMatchIn(code)
                val hasPrivate = Regex("""\b_[A-Za-z0-9_]+""").containsMatchIn(code)
                if (!hasClass || !hasPrivate) {
                    "عرّف صنفاً class يحتوي على خاصية خاصة تبدأ بشرطة سفلية _."
                } else null
            }
            "qi_2" -> {
                val hasMixinOn = Regex("""\bmixin\s+[A-Za-z_][A-Za-z0-9_]*\s+on\s+[A-Za-z_][A-Za-z0-9_]*""").containsMatchIn(code)
                val hasWith = Regex("""\bwith\b""").containsMatchIn(code)
                if (!hasMixinOn || !hasWith) {
                    "عرّف mixin مقيداً بـ on على الصنف الأب وطبقه باستخدام with."
                } else null
            }
            "qi_3" -> {
                val hasTry = Regex("""\btry\b""").containsMatchIn(code)
                val hasOnOrCatch = Regex("""\b(on|catch)\b""").containsMatchIn(code)
                if (!hasTry || !hasOnOrCatch) {
                    "استخدم كتلة try مع on ExceptionType أو catch لمعالجة الخطأ."
                } else null
            }
            "qi_4" -> {
                val hasClass = Regex("""\bclass\s+[A-Za-z_][A-Za-z0-9_]*""").containsMatchIn(code)
                val hasFactory = Regex("""\bfactory\b""").containsMatchIn(code)
                if (!hasClass || !hasFactory) {
                    "عرّف صنفاً class يحتوي على منشئ factory واستدعه في main()."
                } else null
            }
            "qa_1" -> {
                val hasFuture = Regex("""\bFuture\b""").containsMatchIn(code)
                val hasAsync = Regex("""\basync\b""").containsMatchIn(code)
                val hasAwait = Regex("""\bawait\b""").containsMatchIn(code)
                if (!hasFuture || !hasAsync || !hasAwait) {
                    "استخدم Future مع async و await لتنفيذ الدالة غير المتزامنة."
                } else null
            }
            "qa_2" -> {
                val hasMicrotask = Regex("""\b(scheduleMicrotask|Future\.microtask)\b""").containsMatchIn(code)
                if (!hasMicrotask) {
                    "استخدم scheduleMicrotask أو Future.microtask في الكود."
                } else null
            }
            "qa_3" -> {
                val hasStream = Regex("""\bStream\b""").containsMatchIn(code)
                val hasYield = code.contains("async*") && Regex("""\byield\b""").containsMatchIn(code)
                if (!hasStream || !hasYield) {
                    "استخدم Stream مع async* و yield في الدالة المولدة."
                } else null
            }
            "qa_4" -> {
                if (!Regex("""\bIsolate\b""").containsMatchIn(code)) {
                    "استخدم Isolate (مثل Isolate.run) لتنفيذ المهمة في معزل مستقل."
                } else null
            }
            else -> null
        }
    }

    private fun checkProjectConstructs(projectId: String, code: String): String? {
        return when (projectId) {
            "proj_beginner" -> {
                val hasMap = Regex("""\bMap\b""").containsMatchIn(code) || (code.contains("{") && code.contains(":"))
                val hasLoop = Regex("""\b(for|forEach|while)\b""").containsMatchIn(code)
                val hasBranch = Regex("""\bif\b""").containsMatchIn(code) || (code.contains("?") && code.contains(":"))
                if (!hasMap || !hasLoop || !hasBranch) {
                    "يجب أن يتضمن المشروع المبتدئ Map للمصاريف، وحلقة تكرار (for/forEach)، وشرطاً (if أو ? :) لمقارنة الميزانية."
                } else null
            }
            "proj_intermediate" -> {
                val hasClass = Regex("""\bclass\s+[A-Za-z_][A-Za-z0-9_]*""").containsMatchIn(code)
                val hasPrivate = Regex("""\b_[A-Za-z0-9_]+""").containsMatchIn(code)
                val hasMixin = Regex("""\bmixin\b""").containsMatchIn(code) && Regex("""\bwith\b""").containsMatchIn(code)
                val hasErrorHandling = Regex("""\b(try|catch|throw)\b""").containsMatchIn(code)
                if (!hasClass || !hasPrivate || !hasMixin || !hasErrorHandling) {
                    "تأكد من تضمين class مع خاصية خاصة (_)، و mixin عبر with، ومعالجة استثناء عبر throw أو try/catch."
                } else null
            }
            "proj_advanced" -> {
                val hasAbstract = Regex("""\babstract\s+class\b""").containsMatchIn(code)
                val hasFuture = Regex("""\bFuture\b""").containsMatchIn(code) && Regex("""\basync\b""").containsMatchIn(code)
                val hasStream = Regex("""\bStream\b""").containsMatchIn(code) && code.contains("async*") && Regex("""\byield\b""").containsMatchIn(code)
                if (!hasAbstract || !hasFuture || !hasStream) {
                    "يجب أن يجمع المشروع المتقدم بين abstract class و Future/async و Stream باستخدام async* و yield."
                } else null
            }
            "proj_capstone" -> {
                val hasClass = Regex("""\bclass\s+[A-Za-z_][A-Za-z0-9_]*""").containsMatchIn(code)
                val hasConstOrFinal = Regex("""\b(const|final)\b""").containsMatchIn(code)
                val hasErrorHandling = Regex("""\b(try|catch|throw)\b""").containsMatchIn(code)
                val hasAsyncOrStream = Regex("""\b(Future|Stream|async|await)\b""").containsMatchIn(code)
                if (!hasClass || !hasConstOrFinal || !hasErrorHandling || !hasAsyncOrStream) {
                    "مشروع التخرج يتطلب دمج class مع final/const، ومعالجة الأخطاء (try/catch أو throw)، والبرمجة غير المتزامنة (Future/Stream)."
                } else null
            }
            else -> null
        }
    }

    private fun extractSimulatedPrintOutput(code: String): String {
        val matches = Regex("""print\s*\(\s*(['"])(.*?)\1\s*\)\s*;""").findAll(code)
            .map { it.groupValues[2] }
            .toList()
        return if (matches.isNotEmpty()) {
            matches.joinToString("\n")
        } else {
            "✓ تم التحقق من بنية الكود واستخدام print() بنجاح"
        }
    }
}
