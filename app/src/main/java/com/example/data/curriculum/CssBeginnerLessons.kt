package com.example.data.curriculum

internal val cssBeginnerLessons: List<DartLesson> = listOf(
    DartLesson(
        id = "css_b1",
        levelId = LevelId.BEGINNER,
        orderInLevel = 1,
        title = "المحددات الأساسية ونموذج الصندوق (Selectors & Box Model)",
        subtitle = "فهم تشريح العنصر: المحتوى والحشوة padding والحدود border والهوامش margin",
        durationMinutes = 18,
        coreConcept = "كل عنصر في صفحة الويب يُعامل في CSS كصندوق مستطيل يتألف من المحتوى الداخلي، الحشوة padding، الإطار border، والهامش الخارجي margin؛ وتفعيل box-sizing: border-box يجعل حساب الأبعاد دقيقاً ومتوقعاً دائماً.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "المحددات الأساسية: العنصر والصنف والمعرف",
                explanation = "يستهدف محدد العنصر (p) جميع الفقرات، ويستهدف محدد الصنف (.card) كل عنصر يحمل الكلاس، بينما يستهدف المعرف (#hero) عنصراً فريداً؛ كما يمكن استهداف السمات مثل input[type=\"email\"].",
                tip = "اعتمد على محددات الأصناف (.class) في أغلب تنسيقاتك لأنها قابلة لإعادة الاستخدام وسهلة الصيانة."
            ),
            DeepDiveSection(
                title = "قاعدة box-sizing: border-box الذهبية",
                explanation = "افتراضياً يضيف المتصفح قيمة padding و border فوق width فيتمدد العنصر ويكسر الشبكة. أما مع box-sizing: border-box فيُحسب الحشو والحدود ضمن العرض المحدد بدقة.",
                tip = "ابدأ كل مشروع بالقاعدة: *, *::before, *::after { box-sizing: border-box; }."
            ),
            DeepDiveSection(
                title = "تداخل الهوامش العمودية (Margin Collapse)",
                explanation = "عند التقاء هامش سفلي لعنصر مع هامش علوي للعنصر التالي له، يدمج المتصفح الهامشين ويأخذ القيمة الأكبر فقط بدلاً من جمعهما، بينما لا يحدث هذا التداخل في Flexbox أو Grid.",
                tip = "استخدم الاختصارات المنظمة مثل padding: 16px 24px (عمودي ثم أفقي) لاختصار الكود."
            )
        ),
        codeExample = """
*, *::before, *::after {
  box-sizing: border-box;
}
.course-card {
  width: 320px;
  background: #ffffff;
  color: #1d1023;
  padding: 20px 24px;
  border: 1.5px solid #d7c6df;
  border-radius: 16px;
  margin-bottom: 16px;
}
        """.trimIndent(),
        expectedOutput = "بطاقة ثابتة العرض 320px بحواف دائرية وهندسة صندوق دقيقة دون تمدد",
        quiz = LessonQuiz(
            question = "ما تأثير تطبيق box-sizing: border-box على عنصر عرضه 300px وحشوته 20px؟",
            options = listOf(
                "يبقى العرض الإجمالي 300px شاملاً الحشوة والحدود",
                "يصبح العرض الإجمالي 340px",
                "يُلغي الحشوة padding تلقائياً",
                "يخفي الحدود border"
            ),
            correctIndex = 0,
            explanationAr = "قيمة border-box تجعل العرض المحدد يشمل المحتوى والحشوة والحدود معاً."
        ),
        track = DiplomaTrack.CSS
    ),
    DartLesson(
        id = "css_b2",
        levelId = LevelId.BEGINNER,
        orderInLevel = 2,
        title = "التعاقب والوراثة وأولوية المحددات (Cascade & Specificity)",
        subtitle = "كيف يختار المتصفح القاعدة الفائزة عند تضارب تنسيقات CSS",
        durationMinutes = 18,
        coreConcept = "حرف C في CSS يعني Cascading (التعاقب)؛ وعندما تطبق عدة قواعد على نفس العنصر يقرر المتصفح الفائز عبر ثلاثية: الأهمية والأصل، ثم وزن الأولوية (Specificity)، ثم الترتيب في الملف.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "حساب وزن الأولوية (Specificity)",
                explanation = "يُحسب الوزن كثلاث خانات (ID, Class/Attr/Pseudo-class, Element). فالمعرف #nav يملك وزناً (1,0,0)، والصنف .btn يملك (0,1,0)، والعنصر p يملك (0,0,1)، والوزن الأعلى يفوز دائماً بغض النظر عن الترتيب.",
                tip = "عند تساوي الوزن تماماً، تفوز القاعدة المكتوبة لاحقاً في ملف CSS."
            ),
            DeepDiveSection(
                title = "الوراثة الطبيعية (Inheritance)",
                explanation = "الخصائص المتعلقة بالنصوص مثل color و font-family و line-height و direction تورّث تلقائياً للأبناء، بينما خصائص الصندوق مثل margin و padding و border و background لا تورّث.",
                tip = "اضبط font-family و color و line-height مرة واحدة على body لتنسيق كامل الصفحة بتناسق."
            ),
            DeepDiveSection(
                title = "تجنب !important والتحكم بالوزن النظيف",
                explanation = "الإكثار من !important يخلق صراعاً يصعب صيانته؛ بدلاً منه حافظ على محددات مسطّحة قليلة التداخل واستخدم :where() لخفض الوزن إلى صفر عند بناء أنماط أساسية.",
                tip = "استخدم DevTools (تبويب Computed) لمعرفة أي قاعدة بالضبط انتصرت ولماذا."
            )
        ),
        codeExample = """
body {
  font-family: "Cairo", sans-serif;
  color: #1f1428;
  line-height: 1.7;
}
:where(.btn) {
  padding: 10px 18px;
  border-radius: 10px;
}
.btn.btn-primary {
  background-color: #551465;
  color: #ffffff;
}
        """.trimIndent(),
        expectedOutput = "تنسيق متدرج بوزن منخفض ونظيف مع وراثة خطوط وألوان الصفحة",
        quiz = LessonQuiz(
            question = "أي المحددات التالية يملك أعلى أولوية (Specificity) في CSS؟",
            options = listOf("#header .nav-link", ".header .nav-link", "header nav a", ":where(#header)"),
            correctIndex = 0,
            explanationAr = "وجود محدد معرف ID (#header) يمنحه وزناً (1,1,0) وهو أعلى من الأصناف والعناصر، بينما :where() وزنه صفر."
        ),
        track = DiplomaTrack.CSS
    ),
    DartLesson(
        id = "css_b3",
        levelId = LevelId.BEGINNER,
        orderInLevel = 3,
        title = "أنظمة الألوان والخلفيات والتدرجات والظلال العميقة",
        subtitle = "إتقان HEX و RGB و HSL و OKLCH و linear-gradient و box-shadow",
        durationMinutes = 18,
        coreConcept = "الألوان والخلفيات والظلال تصنع الهوية البصرية والعمق في واجهات الويب؛ وفهم صيغ الألوان الحديثة مثل HSL و OKLCH يتيح بناء درجات لونية متناغمة بسهولة ودقة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "اختيار صيغة اللون المناسبة: HEX و RGB و HSL",
                explanation = "تُستخدم HEX (#551465) للألوان الثابتة، وrgb(85 20 101 / 0.85) للشفافية، أما hsl(288 67% 24%) فسهلة التعديل لتوليد درجات أفتح أو أغمق بتغيير الإضاءة (Lightness) فقط.",
                tip = "تأكد دوماً من تباين لون النص مع الخلفية بنسبة لا تقل عن 4.5:1 لسهولة القراءة."
            ),
            DeepDiveSection(
                title = "التدرجات اللونية والصور الخلفية الاحترافية",
                explanation = "يدعم CSS تدرجات خطية linear-gradient ودائرية radial-gradient، كما يمكن تكديس طبقة تدرج نصف شفافة فوق صورة خلفية مع background-size: cover و background-position: center لإبراز النص.",
                tip = "استخدم background-repeat: no-repeat مع background-size: cover لمنع تكرار الصور الخلفية."
            ),
            DeepDiveSection(
                title = "الظلال المتعددة الطبقات (Layered box-shadow)",
                explanation = "دمج ظل قريب ناعم مع ظل أوسع خفيف يمنح البطاقات ارتفاعاً واقعياً شبيهاً بـ Material 3 بدلاً من الظلال السوداء الحادة.",
                tip = "للعناصر ذات الأشكال الشفافة أو PNG/SVG استخدم filter: drop-shadow(...) بدلاً من box-shadow."
            )
        ),
        codeExample = """
.hero-banner {
  background-image:
    linear-gradient(135deg, rgb(85 20 101 / 0.92), rgb(40 3 51 / 0.88)),
    url("academy-bg.webp");
  background-size: cover;
  background-position: center;
  color: #ffffff;
  border-radius: 24px;
  padding: 28px;
  box-shadow:
    0 4px 12px rgb(40 3 51 / 0.14),
    0 16px 32px rgb(40 3 51 / 0.18);
}
        """.trimIndent(),
        expectedOutput = "بطاقة بطلة بتدرج لوني فوق صورة خلفية وظل ناعم متعدد الطبقات",
        quiz = LessonQuiz(
            question = "أي خاصية تجعل صورة الخلفية تغطي كامل مساحة الحاوية دون تشويه أبعادها؟",
            options = listOf("background-size: cover", "background-fit: fill", "background-scale: 100%", "image-cover: true"),
            correctIndex = 0,
            explanationAr = "القيمة cover في background-size تملأ الحاوية بالكامل مع الحفاظ على نسبة أبعاد الصورة."
        ),
        track = DiplomaTrack.CSS
    ),
    DartLesson(
        id = "css_b4",
        levelId = LevelId.BEGINNER,
        orderInLevel = 4,
        title = "تنسيق النصوص والخطوط العربية (Arabic Typography)",
        subtitle = "ضبط @font-face و font-display و line-height و text-wrap للغة العربية",
        durationMinutes = 17,
        coreConcept = "الطباعة النظيفة تمثل أكثر من 80% من جودة تجربة القراءة؛ وتحتاج النصوص العربية عناية خاصة بارتفاع السطر line-height واختيار خطوط حديثة وتجنب تباعد الحروف letter-spacing الذي يقطع اتصال الكلمات العربية.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تحميل الخطوط السريع عبر @font-face و font-display: swap",
                explanation = "صيغة WOFF2 هي الأخف والأسرع على الويب؛ وإضافة font-display: swap تعرض خطاً احتياطياً فوراً حتى يكتمل تحميل الخط المخصص فلا يرى المستخدم نصاً مخفياً.",
                tip = "لا تستخدم letter-spacing الموجب مع النصوص العربية لأنه يفصل الحروف المتصلة."
            ),
            DeepDiveSection(
                title = "ارتفاع السطر وطول السطر المريح للقراءة",
                explanation = "للفقرات العربية يُنصح بـ line-height بين 1.65 و 1.85 وبعرض أقصى للفقرة حول 60ch–70ch (عبر max-width: 65ch) لراحة العين أثناء القراءة الطويلة.",
                tip = "استخدم قيماً بلا وحدات لـ line-height مثل 1.7 حتى يتناسب تلقائياً مع كل أحجام الخطوط."
            ),
            DeepDiveSection(
                title = "قص النصوص الطويلة وتوازن العناوين",
                explanation = "استخدم text-wrap: balance للعناوين لتوزيع الكلمات بالتساوي بين الأسطر، وoverflow-wrap: break-word لمنع الروابط الطويلة من الخروج خارج البطاقة.",
                tip = "لقص عنوان طويل بعلامة «...» بعد سطرين استخدم display: -webkit-box مع -webkit-line-clamp: 2 و overflow: hidden."
            )
        ),
        codeExample = """
@font-face {
  font-family: "Tajawal";
  src: url("/fonts/tajawal-regular.woff2") format("woff2");
  font-weight: 400;
  font-display: swap;
}
.article-title {
  font-size: clamp(1.4rem, 2.5vw, 2.2rem);
  font-weight: 800;
  line-height: 1.35;
  text-wrap: balance;
}
.article-body {
  max-width: 65ch;
  line-height: 1.8;
  overflow-wrap: break-word;
}
        """.trimIndent(),
        expectedOutput = "عناوين متوازنة ومتدرجة الحجم وفقرة عربية مريحة للقراءة",
        quiz = LessonQuiz(
            question = "لماذا يُنصح بإضافة font-display: swap داخل @font-face؟",
            options = listOf(
                "لعرض النص فوراً بخط احتياطي ثم تبديله عند اكتمال تحميل الخط المخصص",
                "لتغيير حجم الخط تلقائياً على الهاتف",
                "لمنع تحميل الخطوط من الإنترنت",
                "لقلب اتجاه النص إلى اليسار"
            ),
            correctIndex = 0,
            explanationAr = "القيمة swap تمنع وميض النص المخفي (FOIT) وتضمن ظهور المحتوى للمستخدم فوراً."
        ),
        track = DiplomaTrack.CSS
    ),
    DartLesson(
        id = "css_b5",
        levelId = LevelId.BEGINNER,
        orderInLevel = 5,
        title = "وحدات القياس المرنة والدوال الرياضية (rem, dvh, calc, clamp)",
        subtitle = "الانتقال من px الثابتة إلى قياسات ذكية تتكيف مع كل الشاشات وإعدادات الخط",
        durationMinutes = 18,
        coreConcept = "الاعتماد على px لكل شيء يكسر إعدادات تكبير الخط لدى المستخدمين؛ بينما تمنحك الوحدات النسبية (rem, %, dvh, ch) والدوال الرياضية (calc, min, max, clamp) تصميماً مرناً يتكيف تلقائياً.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الفرق بين rem و em و px",
                explanation = "وحدة rem تُقاس نسبةً إلى حجم خط الجذر <html> (افتراضياً 16px) فتظل ثابتة ومتوقعة، أما em فتُقاس نسبةً إلى حجم خط العنصر الأب مما يجعلها مفيدة للمسافات المربوطة بحجم زر معين.",
                tip = "استخدم rem لأحجام الخطوط والمسافات الكبرى حتى يحترم موقعك تفضيلات خط المتصفح."
            ),
            DeepDiveSection(
                title = "وحدات الشاشة الحديثة (vw, vh, dvh, svh)",
                explanation = "على الهواتف قد يغطي شريط العنوان جزءاً من 100vh؛ لذا وفرت CSS الحديثة 100dvh (Dynamic Viewport Height) التي تتحدث تلقائياً مع ظهور واختفاء أشرطة المتصفح.",
                tip = "استخدم min-height: 100dvh بدلاً من height: 100vh للواجهات الكاملة حتى لا ينقص المحتوى."
            ),
            DeepDiveSection(
                title = "الدوال الرياضية: calc() و min() و clamp()",
                explanation = "تجمع calc(100% - 32px) بين وحدات مختلفة، وتضبط width: min(92%, 1120px) حاوية متجاوبة بسطر واحد، بينما تضبط clamp(1rem, 2vw, 1.5rem) حداً أدنى وقيمة مرنة وحداً أقصى.",
                tip = "ضع مسافات حول علامتي + و - داخل calc() مثل calc(100% - 2rem) لتعمل القاعدة بنجاح."
            )
        ),
        codeExample = """
.page-shell {
  width: min(92%, 1100px);
  min-height: 100dvh;
  margin-inline: auto;
  padding-block: clamp(1rem, 3vw, 2.5rem);
}
.sidebar-main {
  width: calc(100% - 18rem);
  font-size: clamp(0.95rem, 1.2vw, 1.125rem);
}
        """.trimIndent(),
        expectedOutput = "حاوية مركزية مرنة وخطوط ومسافات متكيفة عبر min و clamp و dvh",
        quiz = LessonQuiz(
            question = "ما فائدة الدالة clamp(1rem, 2.5vw, 2rem) في CSS؟",
            options = listOf(
                "تحديد قيمة مرنة محصورة بين حد أدنى 1rem وحد أقصى 2rem",
                "جمع القيم الثلاث معاً",
                "اختيار القيمة العشوائية بينها",
                "تثبيت الخط على 2.5px فقط"
            ),
            correctIndex = 0,
            explanationAr = "الدالة clamp(min, preferred, max) تحافظ على مرونة القيمة مع ضمان عدم نزولها عن الحد الأدنى أو تجاوزها الحد الأقصى."
        ),
        track = DiplomaTrack.CSS
    ),
    DartLesson(
        id = "css_b6",
        levelId = LevelId.BEGINNER,
        orderInLevel = 6,
        title = "خصائص العرض والتموضع وطبقات التراص (Display, Position & z-index)",
        subtitle = "التحكم الدقيق بموضع العناصر عبر relative و absolute و fixed و sticky",
        durationMinutes = 20,
        coreConcept = "فهم أوضاع التموضع الخمسة وسياق التراص (Stacking Context) يمكّنك من تثبيت أشرطة التنقل العلوية، ووضع الشارات فوق البطاقات، وبناء النوافذ العائمة دون تداخل غير مرغوب.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "العلاقة بين position: relative و position: absolute",
                explanation = "العنصر الذي يحمل position: absolute يتموضع بالنسبة لأقرب أب يحمل position غير static (عادة relative). لذلك نضع relative على البطاقة الأب ونضع الشارة بـ absolute في الزاوية.",
                tip = "استخدم inset: 0 كاختصار حديث لـ top: 0; right: 0; bottom: 0; left: 0;."
            ),
            DeepDiveSection(
                title = "الفرق بين fixed و sticky",
                explanation = "العنصر fixed يظل مثبتاً بالنسبة لنافذة المتصفح دائماً، بينما sticky يتصرف كعنصر عادي حتى يصل إلى إزاحة مثل top: 0 أثناء التمرير فيلتصق داخل حدود حاويته الأب فقط.",
                tip = "إذا لم يعمل position: sticky فتأكد أن الحاوية الأب لا تحمل overflow: hidden؛ استبدلها بـ overflow: clip."
            ),
            DeepDiveSection(
                title = "طبقات z-index وسياق التراص (Stacking Context)",
                explanation = "تحدد z-index أي عنصر يظهر فوق الآخر للعناصر المتموضعة أو أبناء Flex/Grid. انتبه أن خصائص مثل opacity < 1 أو transform أو isolation: isolate تنشئ سياق تراص مستقل.",
                tip = "أضف isolation: isolate على المكونات المستقلة لتنظيم طبقاتها الداخلية ومنع تسرب z-index للخارج."
            )
        ),
        codeExample = """
.top-navbar {
  position: sticky;
  top: 0;
  z-index: 20;
  background: #551465;
  color: #ffffff;
  padding: 12px 20px;
}
.track-tile {
  position: relative;
  isolation: isolate;
  padding: 20px;
}
.track-badge {
  position: absolute;
  inset-block-start: 10px;
  inset-inline-end: 10px;
  z-index: 2;
}
        """.trimIndent(),
        expectedOutput = "شريط تنقل ملتصق sticky وبطاقة بشارة عائمة متموضعة بدقة داخلها",
        quiz = LessonQuiz(
            question = "لجعل عنصر يحمل position: absolute يتموضع بالنسبة لبطاقته الأب، ماذا نضيف للبطاقة الأب؟",
            options = listOf("position: relative", "display: block", "float: right", "z-index: 100"),
            correctIndex = 0,
            explanationAr = "إعطاء الأب position: relative يجعله المرجع الإحداثي لكل الأبناء ذوي position: absolute بداخله."
        ),
        track = DiplomaTrack.CSS
    )
)
