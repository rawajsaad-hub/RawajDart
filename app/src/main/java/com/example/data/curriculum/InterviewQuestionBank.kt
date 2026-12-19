package com.example.data.curriculum

object InterviewQuestionBank {

    val allQuestions: List<InterviewQuestion> = listOf(
        // ==================== JUNIOR (8) ====================
        InterviewQuestion(
            id = "iq_j1",
            track = DiplomaTrack.DART,
            level = InterviewLevel.JUNIOR,
            category = InterviewCategory.DART_CORE,
            questionAr = "ما الفرق الجوهري بين final و const في لغة Dart؟ ومتى يؤثر const على أداء Flutter؟",
            contextHintAr = "فكّر في توقيت تحديد القيمة (Compile-time مقابل Runtime) ومشاركة المرجع في الذاكرة.",
            modelAnswerAr = "كلاهما يمنع إعادة إسناد المتغير بعد تهيئته، لكن final تُحدَّد قيمته وقت التشغيل (Runtime) مثل DateTime.now()، بينما const ثابت وقت الترجمة (Compile-time) ومجمَّد بالكامل (Canonicalized) فلا يُنشأ له سوى نسخة واحدة في الذاكرة. في Flutter يتيح const للـ Widgets تخطّي إعادة البناء عند تحديث الشجرة الأب.",
            keyPointsAr = listOf(
                "final: تهيئة مرة واحدة وقت التشغيل (Runtime)، ومحتوى القائمة final قابل للتعديل.",
                "const: ثابت وقت الترجمة (Compile-time)، ومحتوى المجموعات const غير قابل للتعديل إطلاقاً.",
                "مشاركة الذاكرة (Canonicalization): كائنان const متطابقان يشيران لنفس العنوان في الذاكرة.",
                "أثره في Flutter: تقليل عمل Garbage Collector وتخطي إعادة بناء العناصر الثابتة."
            ),
            commonMistakeAr = "الاعتقاد بأن final List يمنع إضافة عناصر للقائمة؛ الصحيح أن المرجع ثابت فقط بينما const List يمنع التعديل.",
            followUpQuestionAr = "ماذا يحدث لو أنشأت متغيراً static const داخل class مقارنةً بـ final في منشئ الصنف؟",
            codeExample = """
final now = DateTime.now(); // قيمة وقت التشغيل
const appTitle = 'Rawaj';   // قيمة وقت الترجمة
const badge = Icon(Icons.star); // نفس المرجع عند كل build
""".trimIndent()
        ),
        InterviewQuestion(
            id = "iq_j2",
            track = DiplomaTrack.DART,
            level = InterviewLevel.JUNIOR,
            category = InterviewCategory.DART_CORE,
            questionAr = "كيف يعمل Sound Null Safety في Dart؟ وما الفرق بين المعاملات ? و ! و ?? و late؟",
            contextHintAr = "اذكر الأمان وقت الترجمة والخطر عند إساءة استخدام ! أو late.",
            modelAnswerAr = "في Sound Null Safety لا تقبل المتغيرات قيمة null افتراضياً إلا بإضافة ? للنوع (مثل String?). المعامل ?? يوفّر قيمة بديلة آمنة عند وجود null، بينما ! يؤكد للمترجم أن القيمة ليست null لكنه يرمي خطأ وقت التشغيل إذا أخطأت. أما late فتؤجّل التهيئة مع الوعد بتهيئة المتغير قبل أول قراءة.",
            keyPointsAr = listOf(
                "الأنواع غير قابلة للعدم افتراضياً، مما يكتشف الأخطاء وقت الترجمة ويسمح بتحسينات أداء AOT.",
                "استخدام ?. للوصول الآمن و ?? للقيمة الافتراضية بدلاً من ! المتهورة.",
                "late مفيدة للمتغيرات التي تتهيأ في initState مثل AnimationController، لكن قراءتها قبل التهيئة ترمي LateInitializationError."
            ),
            commonMistakeAr = "الإفراط في استخدام علامة ! في كل مكان مما يُفقد التطبيق فائدة Null Safety.",
            followUpQuestionAr = "لماذا لا يرقّي المترجم (Type Promotion) الحقول القابلة للتعديل في الـ class تلقائياً بعد فحص if (field != null)؟"
        ),
        InterviewQuestion(
            id = "iq_j3",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.JUNIOR,
            category = InterviewCategory.FLUTTER_UI,
            questionAr = "اشرح الفرق بين StatelessWidget و StatefulWidget، ولماذا يُفصل كائن State عن StatefulWidget؟",
            contextHintAr = "اربط الإجابة بعدم قابلية الـ Widget للتعديل (Immutability) وإعادة البناء المتكررة.",
            modelAnswerAr = "الـ StatelessWidget واجهة ثابتة تعتمد فقط على مدخلاتها النهائية ولا تملك حالة متغيرة داخلياً. أما StatefulWidget فيملك حالة متغيرة تتحدث عبر setState(). يُفصل State في كائن مستقل لأن الـ Widget نفسه غير قابل للتعديل ويُنشأ ويُرمى باستمرار مع كل إعادة بناء، بينما يبقى كائن State حيّاً في الـ Element Tree محتفظاً ببياناته.",
            keyPointsAr = listOf(
                "كل Widgets في Flutter غير قابلة للتعديل (Immutable) وخفيفة جداً.",
                "كائن State يعيش طوال بقاء الـ Element في الشجرة ولا يُعاد إنشاؤه عند كل build.",
                "دورة الحياة الأساسية: initState -> didChangeDependencies -> build -> didUpdateWidget -> dispose."
            ),
            commonMistakeAr = "تعريف متغيرات متغيرة داخل StatefulWidget نفسه بدلاً من كائن State<T>، أو وضع نداء API داخل build().",
            followUpQuestionAr = "متى يجب فحص خاصية mounted داخل State؟"
        ),
        InterviewQuestion(
            id = "iq_j4",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.JUNIOR,
            category = InterviewCategory.FLUTTER_UI,
            questionAr = "كيف يعمل نظام القيود (Constraints) في تخطيط Flutter؟ وما سبب خطأ RenderFlex overflowed؟",
            contextHintAr = "تذكّر القاعدة الشهيرة: Constraints go down, Sizes go up, Parent sets position.",
            modelAnswerAr = "في Flutter يمرّر الأب قيوداً (الحد الأدنى والأقصى للعرض والارتفاع) إلى الابن، ويختار الابن حجمه ضمن هذه القيود ويعيده للأب، ثم يحدد الأب موضع الابن. يحدث خطأ RenderFlex overflowed عندما تتجاوز مساحة أبناء Row أو Column المساحة المتاحة، أو عند وضع ListView داخل Column بدون تقييد ارتفاعه بـ Expanded.",
            keyPointsAr = listOf(
                "القاعدة الذهبية: Constraints go down, Sizes go up, Parent sets position.",
                "استخدام Expanded أو Flexible لتوزيع المساحة المرنة داخل Row و Column.",
                "استخدام SingleChildScrollView أو Wrap عندما تكون العناصر أكبر من الشاشة."
            ),
            commonMistakeAr = "وضع Expanded داخل Stack أو Container؛ بينما Expanded لا يعمل إلا كابن مباشر لـ Row أو Column أو Flex.",
            followUpQuestionAr = "ما الفرق العملي بين Expanded و Flexible(fit: FlexFit.loose)؟"
        ),
        InterviewQuestion(
            id = "iq_j5",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.JUNIOR,
            category = InterviewCategory.FLUTTER_UI,
            questionAr = "متى نستخدم ListView.builder بدلاً من ListView العادي مع children؟",
            contextHintAr = "قارن بين البناء الفوري لكل العناصر والبناء الكسول (Lazy Rendering).",
            modelAnswerAr = "يبني ListView(children: [...]) جميع عناصر القائمة في الذاكرة دفعة واحدة حتى لو لم تظهر على الشاشة، مما يسبب بطئاً واستهلاك ذاكرة عالياً مع القوائم الطويلة. بينما يبني ListView.builder العناصر بشكل كسول (Lazy) حسب الجزء المرئي على الشاشة فقط (مع منطقة cacheExtent صغيرة) ويعيد تدويرها أثناء التمرير.",
            keyPointsAr = listOf(
                "ListView.builder يبني العناصر المرئية فقط (On-demand / Lazy).",
                "ListView.separated مفيد لإضافة فواصل Divider بانتظام بين العناصر.",
                "تحديد itemExtent أو prototypeItem يسرّع التمرير في القوائم الضخمة."
            ),
            commonMistakeAr = "استخدام shrinkWrap: true داخل SingleChildScrollView مع قائمة طويلة، مما يلغي ميزة البناء الكسول تماماً.",
            followUpQuestionAr = "كيف تتعامل مع قوائم متعددة الأنواع ورأس متمدد بدون shrinkWrap؟ (تلميح: Slivers)"
        ),
        InterviewQuestion(
            id = "iq_j6",
            track = DiplomaTrack.DART,
            level = InterviewLevel.JUNIOR,
            category = InterviewCategory.DART_CORE,
            questionAr = "ما الفرق بين List و Set و Map في Dart، ومتى تختار كلّاً منها؟",
            contextHintAr = "فكّر في الترتيب، السماح بالتكرار، وسرعة البحث (Big-O).",
            modelAnswerAr = "List مجموعة مرتبة بالفهرس وتسمح بالتكرار وتناسب القوائم المعروضة. Set مجموعة عناصر فريدة تمنع التكرار وتوفّر بحثاً سريعاً O(1) بـ contains(). أما Map فتخزّن أزواج مفتاح-قيمة (Key-Value) وتُستخدم لتمثيل JSON والبحث المباشر عبر المعرّف بسرعة O(1).",
            keyPointsAr = listOf(
                "List: مرتبة بالفهرس، البحث الخطي O(n)، مناسبة لـ ListView.",
                "Set: عناصر فريدة، بحث وحذف O(1)، مثالية لتتبع معرفات الدروس المكتملة أو المفضلة.",
                "Map: وصول مباشر بالمفتاح O(1)، أساسية لتحويل JSON والتخزين المؤقت."
            ),
            commonMistakeAr = "البحث المتكرر بـ list.contains(id) داخل build() لقائمة كبيرة بدلاً من استخدام Set.",
            followUpQuestionAr = "كيف تحفظ كائناً مخصصاً داخل Set أو كمفتاح في Map بشكل صحيح؟ (hashCode & ==)"
        ),
        InterviewQuestion(
            id = "iq_j7",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.JUNIOR,
            category = InterviewCategory.FLUTTER_UI,
            questionAr = "ما هو BuildContext في Flutter؟ ولماذا قد يرمي خطأ عند استخدامه بعد await؟",
            contextHintAr = "اربط BuildContext بـ Element وحالة بقاء الشاشة على الشاشة (mounted).",
            modelAnswerAr = "يمثّل BuildContext مرجعاً لموقع الـ Element الحالي داخل شجرة الواجهة ويُستخدم للبحث عن أقرب InheritedWidget أعلى الشجرة مثل Theme.of(context) و Navigator.of(context). بعد عملية await قد يكون المستخدم أغلق الشاشة فتصبح الـ Element غير مربوطة بالشجرة، لذا يجب التحقق من if (!context.mounted) return; قبل استخدامه.",
            keyPointsAr = listOf(
                "كل Element هو في الحقيقة BuildContext يبحث صعوداً في الشجرة فقط.",
                "استخدام context التابع للـ Scaffold الأب قبل وجود Scaffold يسبب خطأ؛ الحل Builder أو استخراج Widget فرعي.",
                "التحقق دائماً من context.mounted بعد أي فجوة غير متزامنة (async gap)."
            ),
            commonMistakeAr = "تخزين BuildContext داخل ViewModel أو Cubit أو استخدامه بعد await دون فحص mounted.",
            followUpQuestionAr = "كيف تصل إلى SnackBar إذا كان الزر في نفس الـ build الذي ينشئ Scaffold؟"
        ),
        InterviewQuestion(
            id = "iq_j8",
            track = DiplomaTrack.DART,
            level = InterviewLevel.JUNIOR,
            category = InterviewCategory.DART_CORE,
            questionAr = "ما الفرق بين Future و Stream في البرمجة غير المتزامنة بـ Dart؟",
            contextHintAr = "قارن بين قيمة واحدة مستقبلية وتدفق مستمر من القيم.",
            modelAnswerAr = "يمثّل Future قيمة واحدة (أو خطأ) ستصل في المستقبل مثل طلب HTTP GET واحد، ويُعالج بـ async/await أو FutureBuilder. أما Stream فيمثّل سلسلة من القيم المتتالية عبر الزمن مثل تحديثات Firestore اللحظية أو حساس الموقع أو WebSocket، ويُعالج بـ listen أو await for أو StreamBuilder.",
            keyPointsAr = listOf(
                "Future = قيمة واحدة غير متزامنة؛ Stream = صفر أو أكثر من القيم عبر الزمن.",
                "الفرق بين Single-Subscription Stream (مستمع واحد) و Broadcast Stream (عدة مستمعين).",
                "إلغاء StreamSubscription وإغلاق StreamController في dispose() لمنع تسرب الذاكرة."
            ),
            commonMistakeAr = "إنشاء Future أو Stream جديد داخل دالة build() مباشرة، ما يسبب إعادة استدعاء الشبكة مع كل setState().",
            followUpQuestionAr = "كيف تحوّل دالة تُنتج عدة قيم تدريجياً إلى Stream باستخدام async* و yield؟"
        ),

        // ==================== MID-LEVEL (8) ====================
        InterviewQuestion(
            id = "iq_m1",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.MID,
            category = InterviewCategory.FLUTTER_UI,
            questionAr = "اشرح الأشجار الثلاث في Flutter (Widget Tree, Element Tree, RenderObject Tree) وكيف تتعاون عند التحديث.",
            contextHintAr = "وضّح دور كل شجرة وماذا يحدث عند تطابق runtimeType و Key.",
            modelAnswerAr = "Widget Tree هي التوصيف غير القابل للتعديل للواجهة. Element Tree هي الوسيط الحي الذي يدير دورة الحياة ويحتفظ بالـ State ويربط بين Widget و RenderObject. أما RenderObject Tree فتتولى حساب القيود والأبعاد والرسم الفعلي. عند استدعاء setState يقارن الـ Element الـ Widget الجديد بالقديم عبر Widget.canUpdate (تطابق runtimeType و Key)؛ فإذا تطابقا يحدّث RenderObject فقط دون إعادة بنائه من الصفر.",
            keyPointsAr = listOf(
                "Widget = مخطط خفيف Immutable، Element = كائن حي وموقع في الشجرة، RenderObject = القياس والرسم الثقيل.",
                "Widget.canUpdate تتحقق من runtimeType و key معاً.",
                "هذه الآلية تجعل إعادة بناء الـ Widgets رخيصة جداً مقارنةً بإعادة إنشاء RenderObjects."
            ),
            commonMistakeAr = "الظن بأن استدعاء build() يعيد رسم كل البكسلات من الصفر أو يدمر جميع الـ RenderObjects.",
            followUpQuestionAr = "لماذا نحتاج ValueKey أو ObjectKey عند حذف أو إعادة ترتيب عناصر StatefulWidget داخل قائمة؟"
        ),
        InterviewQuestion(
            id = "iq_m2",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.MID,
            category = InterviewCategory.STATE_ARCH,
            questionAr = "قارن بين Provider و Riverpod و BLoC/Cubit؛ كيف تختار حل إدارة الحالة المناسب لمشروعك؟",
            contextHintAr = "اذكر الأمان وقت الترجمة، الاعتماد على BuildContext، قابلية الاختبار، وحجم الفريق.",
            modelAnswerAr = "Provider يعتمد على InheritedWidget و BuildContext وهو سهل للمشاريع الصغيرة والمتوسطة لكنه قد يرمي ProviderNotFoundException وقت التشغيل. Riverpod يحل مشاكله بكونه مستقلاً عن BuildContext وآمناً وقت الترجمة مع AsyncValue قوي. أما BLoC/Cubit فيفرض هيكلة صارمة لتدفق الأحداث والحالات ومناسب جداً للفرق الكبيرة والتطبيقات المؤسسية.",
            keyPointsAr = listOf(
                "استخدام Selector في Provider أو select() في Riverpod و buildWhen في BLoC لتقليل إعادة البناء.",
                "Riverpod يدعم تعدد الـ Providers من نفس النوع بسهولة والتخلص التلقائي autoDispose.",
                "BLoC يتفوق في تتبّع التحولات (BlocObserver) ومعالجة تزامن الأحداث (debounce/droppable)."
            ),
            commonMistakeAr = "اختيار مكتبة إدارة حالة معقدة لحالة محلية بسيطة (Ephemeral State) كان يكفيها StatefulWidget.",
            followUpQuestionAr = "ما الفرق بين Ephemeral State (الحالة المحلية) و App State (الحالة المشتركة)؟"
        ),
        InterviewQuestion(
            id = "iq_m3",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.MID,
            category = InterviewCategory.FLUTTER_UI,
            questionAr = "ما هي Keys في Flutter؟ قارن بين ValueKey و ObjectKey و UniqueKey و GlobalKey.",
            contextHintAr = "اشرح متى يخلط Flutter بين حالات عنصرين متجاورين من نفس النوع.",
            modelAnswerAr = "تحفظ الـ Keys هوية الـ Element وحالته عندما تتحرك عناصر من نفس النوع أو تُحذف من قائمة. ValueKey يقارن بقيمة بسيطة مثل المعرّف id، و ObjectKey يقارن بهوية الكائن كله، و UniqueKey ينشئ مفتاحاً فريداً كل مرة (يجبر على إعادة الإنشاء). أما GlobalKey فيسمح بالوصول لحالة Widget عبر الشجرة (مثل FormState) لكنه مكلف فيجب استخدامه بحذر.",
            keyPointsAr = listOf(
                "مطلوبة عند تعديل ترتيب أو حذف عناصر StatefulWidget داخل List/Column.",
                "لا تستخدم UniqueKey داخل build() إذا كنت تريد الحفاظ على حالة العنصر لأنه يدمرها في كل بناء.",
                "GlobalKey مفيد للتحقق من FormState.validate() أو نقل Widget بين أماكن مختلفة في الشجرة."
            ),
            commonMistakeAr = "وضع Key على الـ Child الداخلي بدلاً من العنصر الجذر المباشر داخل القائمة.",
            followUpQuestionAr = "لماذا قد يسبب تمرير GlobalKey جديد في كل build فقدان حالة الحقول النصية؟"
        ),
        InterviewQuestion(
            id = "iq_m4",
            track = DiplomaTrack.DART,
            level = InterviewLevel.MID,
            category = InterviewCategory.DART_CORE,
            questionAr = "كيف يعمل Event Loop في Dart؟ وما الفرق بين Microtask Queue و Event Queue؟",
            contextHintAr = "تذكّر أي طابور له الأولوية القصوى قبل رسم الإطار القادم.",
            modelAnswerAr = "يعمل كل Isolate في Dart بخيط واحد و Event Loop يدير طابورين: Microtask Queue و Event Queue. يبدأ المحرك بتشغيل الكود المتزامن، ثم يفرغ كامل Microtask Queue (مثل scheduleMicrotask و Future.microtask) قبل أن يسحب مهمة واحدة من Event Queue (مثل المؤقتات، اللمس، I/O، و Future العادي).",
            keyPointsAr = listOf(
                "الترتيب: Synchronous Code -> كامل Microtask Queue -> مهمة واحدة من Event Queue -> فحص Microtask مجدداً.",
                "تكديس مهام لا نهائية في Microtask Queue يخنق Event Queue ويجمّد واجهة التطبيق.",
                "Future.value() يجدول callback كـ microtask بينما Future(() => ...) يذهب إلى Event Queue."
            ),
            commonMistakeAr = "الاعتقاد بأن Future(() => ...) يعمل بالتوازي على خيط آخر؛ هو يعمل على نفس الخيط في Event Queue.",
            followUpQuestionAr = "ماذا ستكون نتيجة طباعة: print('1'); Future(() => print('2')); scheduleMicrotask(() => print('3')); print('4');؟",
            codeExample = """
void main() {
  print('1');
  Future(() => print('2'));
  scheduleMicrotask(() => print('3'));
  print('4');
  // المخرجات: 1 ثم 4 ثم 3 ثم 2
}
""".trimIndent()
        ),
        InterviewQuestion(
            id = "iq_m5",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.MID,
            category = InterviewCategory.SYSTEM_RELEASE,
            questionAr = "كيف تصمم طبقة الشبكات والتخزين المحلي (Offline-First) بطريقة احترافية في Flutter؟",
            contextHintAr = "تحدّث عن Repository Pattern، التحويل الآمن لـ JSON، Interceptors، و Cache.",
            modelAnswerAr = "أفصل مصادر البيانات خلف واجهة Repository مجردة تدمج بين RemoteDataSource (عبر Dio مع Interceptors للـ Auth Token وإعادة المحاولة) و LocalDataSource (SQLite/Drift للبيانات العلائقية و FlutterSecureStorage للرموز الحساسة). عند الطلب أُظهر البيانات المخزنة محلياً فوراً ثم أُحدّثها من الخادم مع معالجة مهلة الاتصال (Timeout) وأخطاء HTTP برسائل واضحة.",
            keyPointsAr = listOf(
                "عدم تخزين Tokens أو أسرار في SharedPreferences؛ استخدام FlutterSecureStorage.",
                "تحويل JSON بنماذج صارمة (fromJson / json_serializable / freezed) مع قيم افتراضية آمنة.",
                "عزل الـ API عن الواجهة عبر Repository يسهّل الاختبارات والتبديل لاحقاً."
            ),
            commonMistakeAr = "استدعاء http.get مباشرة داخل initState بالواجهة وترك الاستجابة كـ dynamic Map بدون نماذج.",
            followUpQuestionAr = "كيف تعالج انتهاء صلاحية Access Token (HTTP 401) وتجديده تلقائياً دون فشل طلبات المستخدم؟"
        ),
        InterviewQuestion(
            id = "iq_m6",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.MID,
            category = InterviewCategory.FLUTTER_UI,
            questionAr = "كيف تبني تطبيق Flutter متجاوب (Responsive & Adaptive) ويدعم اللغة العربية RTL بالكامل؟",
            contextHintAr = "اذكر LayoutBuilder، Breakpoints، NavigationRail، و EdgeInsetsDirectional.",
            modelAnswerAr = "أستخدم LayoutBuilder مع نقاط توقف واضحة (Compact < 600dp للهاتف، Medium/Expanded للتابلت) للتبديل بين NavigationBar سفلية و NavigationRail جانبية وتخطيط List-Detail بدلاً من مجرد تكبير العناصر. ولدعم العربية RTL أستخدم EdgeInsetsDirectional و AlignmentDirectional و PositionedDirectional وملفات ARB عبر intl مع اختبار تكبير الخطوط (TextScaler).",
            keyPointsAr = listOf(
                "LayoutBuilder يعتمد على المساحة المتاحة للـ Widget نفسه، وهو أدق من MediaQuery في وضع الشاشة المقسمة.",
                "استبدال left/right بـ start/end في المسافات والمحاذاة والأيقونات الاتجاهية (Icons.AutoMirrored).",
                "تقييد عرض المحتوى الأقصى على الشاشات العريضة لتفادي تمطيط البطاقات."
            ),
            commonMistakeAr = "استخدام MediaQuery.of(context).size داخل كل Widget مما يسبب إعادة بناء غير ضرورية عند فتح لوحة المفاتيح؛ الأفضل MediaQuery.sizeOf(context).",
            followUpQuestionAr = "ما الفرق في الأداء بين MediaQuery.of(context).size و MediaQuery.sizeOf(context)؟"
        ),
        InterviewQuestion(
            id = "iq_m7",
            track = DiplomaTrack.DART,
            level = InterviewLevel.MID,
            category = InterviewCategory.DART_CORE,
            questionAr = "ما الجديد في Dart 3 الذي يحسّن تصميم تطبيقات Flutter (sealed classes, Records, Pattern Matching)؟",
            contextHintAr = "اربط هذه الميزات بتعريف حالات الشاشة وإرجاع قيم متعددة.",
            modelAnswerAr = "أضافت Dart 3 الأصناف المغلقة (sealed classes) لتقييد الوراثة في نفس الملف وإجبار switch على تغطية جميع الحالات وقت الترجمة (مثالي لحالات Loading/Loaded/Error). كما أضافت Records لإرجاع أكثر من قيمة بأمان الأنواع دون إنشاء class مؤقت، و Pattern Matching لتفكيك الكائنات والقوائم بنظافة واختصار.",
            keyPointsAr = listOf(
                "sealed class تمنع نسيان معالجة أي حالة شاشة (Exhaustiveness Checking).",
                "Records مثل (bool ok, String message) بديل خفيف لكائنات النتائج المؤقتة.",
                "switch expression تعيد قيمة مباشرة وتدعم تفكيك الحقول (Object Destructuring)."
            ),
            commonMistakeAr = "استخدام abstract class عادية لحالات BLoC مع default branch يخفي الحالات الجديدة المنسية.",
            followUpQuestionAr = "ما الفرق بين sealed class و final class و base class في Dart 3؟"
        ),
        InterviewQuestion(
            id = "iq_m8",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.MID,
            category = InterviewCategory.STATE_ARCH,
            questionAr = "ما الفرق بين Navigator 1.0 و GoRouter (Navigator 2.0)؟ ومتى تحتاج التوجيه التصريحي؟",
            contextHintAr = "فكّر في الروابط العميقة (Deep Links)، الويب، وحماية مسارات تسجيل الدخول (Redirects).",
            modelAnswerAr = "يعتمد Navigator 1.0 على المكدس الأَمري (push/pop) وهو ممتاز للتنقلات البسيطة والحوارات. أما GoRouter المبني على Navigator 2.0 فيوفّر توجيهاً تصريحياً يعتمد على المسار (URL)، ويدعم Deep Linking و Web URLs، والـ Redirect التلقائي لحماية الشاشات التي تتطلب تسجيل الدخول، و StatefulShellRoute للحفاظ على حالة كل تبويب في NavigationBar.",
            keyPointsAr = listOf(
                "GoRouter يبسّط تعقيد Navigator 2.0 ويوفّر مسارات متداخلة (ShellRoute / StatefulShellRoute).",
                "redirect المركزي يمنع الوصول للشاشات المحمية بدون تكرار الفحص في كل شاشة.",
                "الفرق بين context.go (يستبدل المكدس حسب المسار) و context.push (يضيف فوق المكدس)."
            ),
            commonMistakeAr = "الخلط بين context.go و context.push مما يؤدي لاختفاء زر الرجوع بشكل غير متوقع.",
            followUpQuestionAr = "كيف تحفظ حالة التمرير في كل تبويب داخل Bottom Navigation باستخدام GoRouter؟"
        ),

        // ==================== SENIOR (8) ====================
        InterviewQuestion(
            id = "iq_s1",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.SENIOR,
            category = InterviewCategory.FLUTTER_UI,
            questionAr = "التطبيق يعاني من تقطّع في الإطارات (Jank) أثناء التمرير والحركة؛ ما خطتك المنهجية لتشخيص المشكلة وحلها؟",
            contextHintAr = "ابدأ بالقياس في Profile Mode، وفرّق بين UI Thread و Raster Thread.",
            modelAnswerAr = "أولاً أشغّل التطبيق في وضع Profile على جهاز حقيقي وأفتح Flutter DevTools لفحص Frame Chart. إذا كانت المشكلة في UI Thread أبحث عن عمليات إعادة بناء زائدة (Track Widget Rebuilds)، وحسابات ثقيلة أنقلها إلى Isolate.run()، واستخدام const وتقسيم الـ Widgets. وإذا كانت في Raster Thread أراجع استخدام saveLayer (مثل Opacity و ClipRRect المكثفة)، وأضيف RepaintBoundary حول العناصر المتحركة، وأضبط cacheWidth للصور.",
            keyPointsAr = listOf(
                "القياس دائماً في Profile Mode وليس Debug Mode.",
                "التمييز بين UI Jank (كود Dart و build/layout) و Raster Jank (GPU و shaders و saveLayer).",
                "استخدام RepaintBoundary، وتجنب Opacity حول أشجار كبيرة، وضغط الصور بـ cacheWidth/cacheHeight.",
                "نقل تحليل JSON الضخم أو التشفير إلى Isolate.run()."
            ),
            commonMistakeAr = "التحسين العشوائي بالتخمين دون استخدام DevTools أو القياس في وضع Debug البطيء أصلاً.",
            followUpQuestionAr = "ما هو محرك Impeller في Flutter؟ وكيف يعالج مشكلة Shader Compilation Jank التي كانت في Skia؟"
        ),
        InterviewQuestion(
            id = "iq_s2",
            track = DiplomaTrack.DART,
            level = InterviewLevel.SENIOR,
            category = InterviewCategory.DART_CORE,
            questionAr = "كيف تعمل Isolates في Dart؟ ولماذا لا تتشارك الذاكرة مثل Threads في اللغات الأخرى؟",
            contextHintAr = "تحدّث عن العزل الكامل للذاكرة، Message Passing، SendPort/ReceivePort، و Isolate.run.",
            modelAnswerAr = "كل Isolate في Dart يملك ذاكرة Heap خاصة و Event Loop مستقل ولا يشارك كائنات قابلة للتعديل مع غيره، ما يلغي سباقات البيانات (Race Conditions) والحاجة للأقفال (Locks/Mutexes). يتواصل المعزلان عبر تبادل الرسائل (SendPort و ReceivePort) أو عبر الصيغة المختصرة Isolate.run() للمهام القصيرة، مع دعم نقل البيانات الثابتة بكفاءة عالية عبر TransferableTypedData أو Isolate.exit.",
            keyPointsAr = listOf(
                "لا توجد ذاكرة مشتركة قابلة للتعديل (No Shared Mutable State) -> لا توجد Deadlocks.",
                "Isolate.run() مناسبة لعمليات One-shot الثقيلة وتستخدم Isolate.exit داخلياً لتقليل النسخ.",
                "Long-lived Isolate مع SendPort/ReceivePort مناسب للمعالجة المتكررة المستمرة."
            ),
            commonMistakeAr = "تشغيل Isolate لكل طلب HTTP بسيط؛ عمليات I/O غير محجوبة أصلاً ويكفيها async/await بينما Isolate مخصص لعمليات المعالج CPU-bound.",
            followUpQuestionAr = "هل يمكن استدعاء MethodChannel من داخل Background Isolate في Flutter؟ وكيف؟"
        ),
        InterviewQuestion(
            id = "iq_s3",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.SENIOR,
            category = InterviewCategory.STATE_ARCH,
            questionAr = "كيف تصمم Clean Architecture لتطبيق Flutter كبير يعمل عليه عدة مطورين مع قابلية عالية للاختبار؟",
            contextHintAr = "اشرح قاعدة الاعتماد (Dependency Rule)، التقسيم حسب الميزة (Feature-First)، وحقن الاعتماديات.",
            modelAnswerAr = "أعتمد هيكلة Feature-First بحيث تحتوي كل ميزة على 3 طبقات: Domain (Entities, Repository Interfaces, UseCases نقية بدون Flutter)، Data (Models/DTOs, DataSources, Repository Impl)، و Presentation (Widgets + BLoC/Riverpod). تُحقن الاعتماديات عبر المنشئ (أو GetIt/Riverpod) اعتماداً على الواجهات المجردة في Domain، مما يتيح اختبار كل طبقة بمعزل تام وتوزيع الميزات على المطورين بدون تعارضات.",
            keyPointsAr = listOf(
                "التقسيم Feature-First يتوسع أفضل من Layer-First في المشاريع الكبرى.",
                "فصل DTOs/Models عن Domain Entities يحمي منطق الأعمال من تغييرات الـ API.",
                "اعتماد الطبقات الخارجية على الداخلية (Dependency Inversion) يسهّل استبدال مصادر البيانات في الاختبارات."
            ),
            commonMistakeAr = "المبالغة في إنشاء UseCases فارغة تمرر الطلب فقط بدون منطق أعمال أو قواعد تنسيق (Over-engineering).",
            followUpQuestionAr = "متى يكون نمط MVVM مع Repository كافياً، ومتى يصبح Clean Architecture الكامل مبرراً؟"
        ),
        InterviewQuestion(
            id = "iq_s4",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.SENIOR,
            category = InterviewCategory.SYSTEM_RELEASE,
            questionAr = "كيف تكتشف وتمنع تسرب الذاكرة (Memory Leaks) في تطبيقات Flutter الإنتاجية؟",
            contextHintAr = "اذكر المصادر الشائعة للتسرب وأداة Memory Profiler في DevTools.",
            modelAnswerAr = "أشهر أسباب تسرب الذاكرة في Flutter هي نسيان استدعاء dispose() لـ TextEditingController و ScrollController و AnimationController و FocusNode، أو ترك StreamSubscription و Timer و ChangeNotifier listener نشطة بعد إغلاق الشاشة، أو الاحتفاظ بمرجع BuildContext في كائن طويل العمر. أكتشف التسرب عبر DevTools Memory Tab بمقارنة Heap Snapshots قبل وبعد فتح وإغلاق الشاشة وتتبّع مسار الاحتفاظ (Retaining Path).",
            keyPointsAr = listOf(
                "تحرير كل Controllers والـ Subscriptions والـ Listeners داخل dispose().",
                "فحص Memory Footprint و Diff Snapshots في DevTools لتحديد الكائنات التي لم تُجمع.",
                "تحديد cacheWidth/cacheHeight للصور عالية الدقة لتقليل استهلاك ذاكرة GPU/RAM."
            ),
            commonMistakeAr = "نسيان إلغاء الاستماع (removeListener) عند إضافته يدوياً لـ ValueNotifier أو ScrollController مشترك.",
            followUpQuestionAr = "كيف تتصرف إذا كنت بحاجة لاستدعاء setState بعد عملية await قد تنتهي بعد إغلاق الشاشة؟"
        ),
        InterviewQuestion(
            id = "iq_s5",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.SENIOR,
            category = InterviewCategory.SYSTEM_RELEASE,
            questionAr = "كيف تبني تكاملاً آمناً مع الكود الأصلي (Kotlin / Swift) باستخدام Platform Channels أو Pigeon أو FFI؟",
            contextHintAr = "قارن بين MethodChannel و EventChannel و Pigeon و dart:ffi ومتى تختار كل واحد.",
            modelAnswerAr = "أستخدم MethodChannel لاستدعاء دالة أصلية وإرجاع نتيجة واحدة (Request/Response)، و EventChannel لتدفق أحداث مستمر من النظام كحساس أو حالة اتصال. وفي التكاملات المتكررة أعتمد Pigeon لتوليد واجهات Dart/Kotlin/Swift آمنة الأنواع تلقائياً بدون أخطاء سلاسل نصية. أما إذا احتجت ربط مكتبة C/C++ عالية الأداء بدون تكلفة تسلسل الرسائل فأستخدم dart:ffi.",
            keyPointsAr = listOf(
                "تغليف استدعاءات القناة بـ try / on PlatformException وفصلها خلف Repository قابل للاختبار.",
                "التأكد من إعادة النتائج على الـ Main Thread في Android/iOS.",
                "Pigeon يمنع أخطاء أسماء الدوال والمفاتيح وقت التشغيل بتوليد كود موحّد."
            ),
            commonMistakeAr = "استدعاء MethodChannel مباشرة من داخل الـ Widget بدون تجريد، ما يجعل كتابة Widget Tests شبه مستحيلة.",
            followUpQuestionAr = "كيف تختبر كود يعتمد على MethodChannel داخل Unit Tests بدون جهاز حقيقي؟"
        ),
        InterviewQuestion(
            id = "iq_s6",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.SENIOR,
            category = InterviewCategory.FLUTTER_UI,
            questionAr = "كيف تصمم CustomPainter أو RenderObject مخصص بأداء 120fps بدون إعادة رسم غير ضرورية؟",
            contextHintAr = "اذكر shouldRepaint، معامل repaint (Listenable)، و RepaintBoundary.",
            modelAnswerAr = "داخل CustomPainter أطبّق shouldRepaint بمقارنة دقيقة للحقول المؤثرة فقط حتى لا يُعاد تنفيذ أوامر Canvas عند عدم التغير. وعند وجود حركة مستمرة أمرّر Animation مباشرة إلى الباني super(repaint: animation) ليرسم المحرك الإطار مباشرة دون إعادة بناء الـ Widget، وأغلّفه بـ RepaintBoundary لعزل طبقته في GPU عن باقي الشاشة.",
            keyPointsAr = listOf(
                "تمرير Animation لـ super(repaint: animation) يتجنب استدعاء build() 120 مرة في الثانية.",
                "تجنّب إنشاء كائنات ثقيلة أو عمليات allocation زائدة داخل paint().",
                "تخصيص hitTest إذا كان الشكل المرسوم تفاعلياً مع اللمس."
            ),
            commonMistakeAr = "إرجاع true دائماً من shouldRepaint ووضع CustomPaint بدون RepaintBoundary داخل شاشة ثقيلة.",
            followUpQuestionAr = "متى تلجأ لكتابة RenderBox مخصص بدلاً من CustomPainter؟"
        ),
        InterviewQuestion(
            id = "iq_s7",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.SENIOR,
            category = InterviewCategory.SYSTEM_RELEASE,
            questionAr = "كيف تصمم استراتيجية اختبارات شاملة (Testing Strategy) لتطبيق Flutter إنتاجي؟",
            contextHintAr = "تحدّث عن هرم الاختبارات: Unit و Widget و Golden و Integration و CI.",
            modelAnswerAr = "أبني هرم اختبارات متوازن: النسبة الأكبر Unit Tests سريعة للمنطق والـ UseCases والـ Cubits/Notifiers، يليها Widget Tests تغطي تدفقات الشاشات وتفاعلات المستخدم عبر testWidgets و Fakes/Mocks للـ Repositories، ثم Golden Tests لحماية المكونات البصرية الحساسة من انكسار التصميم، وأخيراً Integration Tests قليلة للمسارات الحرجة (تسجيل الدخول، الشراء) تعمل تلقائياً في خط CI قبل كل دمج.",
            keyPointsAr = listOf(
                "تفضيل Fakes البسيطة أو mocktail لعزل الشبكة وقاعدة البيانات لضمان اختبارات حتمية غير متقلبة (Non-flaky).",
                "الفرق بين tester.pump() (إطار واحد) و tester.pumpAndSettle() (حتى استقرار جميع الحركات).",
                "تشغيل flutter analyze و flutter test آلياً في CI على كل Pull Request."
            ),
            commonMistakeAr = "كتابة اختبارات هشة تعتمد على نصوص ترجمة متغيرة بدلاً من Keys أو Semantics، أو استخدام pumpAndSettle مع مؤشر تحميل لا نهائي.",
            followUpQuestionAr = "كيف تختبر شاشة تحتوي على StreamBuilder أو Timer داخل testWidgets بدون تعليق الاختبار؟"
        ),
        InterviewQuestion(
            id = "iq_s8",
            track = DiplomaTrack.FLUTTER,
            level = InterviewLevel.SENIOR,
            category = InterviewCategory.SYSTEM_RELEASE,
            questionAr = "ما خطواتك لتأمين تطبيق Flutter وتجهيز بيئات العمل (Flavors) والنشر الإنتاجي على المتاجر؟",
            contextHintAr = "غطِّ Flavors، --dart-define، حماية الأسرار، App Check، Obfuscation، وتتبع الأعطال.",
            modelAnswerAr = "أفصل بيئات dev و staging و prod عبر Flavors بمعرّفات حزمة وقواعد بيانات مستقلة، وأحقن إعدادات البيئة بـ --dart-define-from-file دون وضع أي أسرار خادم داخل الكود لأن APK/IPA قابل للهندسة العكسية. أخزّن رموز الجلسة بـ FlutterSecureStorage، أفعّل App Check و HTTPS، وأبني الإصدار بـ --obfuscate --split-debug-info مع رفع رموز التصحيح لـ Crashlytics وربط FlutterError.onError و PlatformDispatcher.instance.onError.",
            keyPointsAr = listOf(
                "لا توجد أسرار آمنة 100% داخل التطبيق العميل؛ الأسرار الحقيقية تبقى على الخادم فقط.",
                "تفعيل --obfuscate مع حفظ --split-debug-info لقراءة تقارير الأعطال لاحقاً.",
                "التقاط الأخطاء العالمية (FlutterError و PlatformDispatcher) وأتمتة البناء عبر CI/CD."
            ),
            commonMistakeAr = "رفع ملف .env أو keystore إلى مستودع Git أو بناء الإصدار بدون split-debug-info مما يجعل تقارير Crashlytics غير مقروءة.",
            followUpQuestionAr = "ما الفرق بين --dart-define وملف .env مقروء كـ Asset من ناحية الأمان والأداء؟"
        )
    ) + MultiTrackInterviewQuestions.allQuestions

    fun questionsForLevel(level: InterviewLevel): List<InterviewQuestion> =
        allQuestions.filter { it.level == level }

    fun questionsForTrack(track: DiplomaTrack): List<InterviewQuestion> =
        allQuestions.filter { it.track == track }

    fun findById(id: String): InterviewQuestion? =
        allQuestions.firstOrNull { it.id == id }
}
