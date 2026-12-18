package com.example.data.curriculum

internal val bootstrapBeginnerLessonsPart1: List<DartLesson> = listOf(
    DartLesson(
        id = "bs_b1",
        levelId = LevelId.BEGINNER,
        orderInLevel = 1,
        title = "مقدمة Bootstrap 5 وتثبيته ودعم RTL العربي الكامل",
        subtitle = "الفرق بين Bootstrap 5 والإصدارات السابقة، ربط bootstrap.rtl.min.css و bundle.min.js بدون jQuery",
        durationMinutes = 20,
        coreConcept = "يُعد Bootstrap 5 أشهر إطار عمل لبناء واجهات الويب المتجاوبة (Mobile-First)؛ وقد تخلّى تماماً عن jQuery لصالح JavaScript النقي، وأضاف دعماً رسمياً مدمجاً للغة العربية واتجاه RTL عبر ملف bootstrap.rtl.min.css ومتغيرات CSS الحديثة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "بنية الصفحة القياسية ومتطلبات التشغيل",
                explanation = "لكي يعمل Bootstrap 5 بدقة على جميع الأجهزة، يجب تضمين إعلان <!DOCTYPE html> ووسم meta viewport مع خاصية width=device-width, initial-scale=1. وللمواقع العربية نحدد lang=\"ar\" و dir=\"rtl\" على وسم <html> ثم نربط ملف bootstrap.rtl.min.css بدلاً من النسخة الافتراضية.",
                tip = "تذكّر دائماً وضع رابط bootstrap.bundle.min.js قبل إغلاق </body> لأنه يدمج مكتبة Popper.js الضرورية للقوائم المنسدلة والتلميحات."
            ),
            DeepDiveSection(
                title = "لماذا Bootstrap 5 أسرع وأنظف من Bootstrap 4؟",
                explanation = "تخلّص الإصدار الخامس من مكتبة jQuery مما خفّض حجم الحزمة وسرّع التفاعل، وأضاف نظام الخصائص المنطقية (start/end بدلاً من left/right) ليعكس التخطيط تلقائياً بين العربية والإنجليزية، كما اعتمد متغيرات CSS (--bs-*) لتسهيل تغيير الألوان والثيمات لحظياً.",
                tip = "في Bootstrap 5 تبدأ خصائص التفاعل بالبادئة data-bs-* مثل data-bs-toggle بدلاً من data-toggle القديمة."
            ),
            DeepDiveSection(
                title = "طرق التثبيت: CDN مقابل NPM و Sass",
                explanation = "للتجربة السريعة والمشاريع التعليمية يكفي الربط عبر CDN (مثل jsDelivr). أما في المشاريع الإنتاجية الكبيرة فنثبّت الحزمة عبر npm install bootstrap لاستيراد المكونات المطلوبة فقط بـ Sass وتقليل حجم ملف CSS النهائي.",
                tip = "احرص عند استخدام CDN على إضافة سمات integrity و crossorigin لتعزيز أمان التطبيق (Subresource Integrity)."
            ),
            DeepDiveSection(
                title = "توحيد التنسيق الأساسي عبر Reboot",
                explanation = "يدمج Bootstrap طبقة Reboot المبنية على Normalize.css لتوحيد سلوك الخطوط والعناوين والجداول والنماذج بين Chrome و Safari و Firefox، كما يطبّق box-sizing: border-box تلقائياً على جميع العناصر لحساب العرض بدقة.",
                tip = "ضع ملف CSS المخصص لمشروعك دائماً بعد ملف Bootstrap في <head> لتتمكن من تجاوز التنسيقات بسلاسة."
            )
        ),
        codeExample = """
<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>أكاديمية رواج • Bootstrap 5 RTL</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.rtl.min.css">
</head>
<body class="bg-light">
  <main class="container py-5">
    <div class="p-4 bg-white rounded-4 shadow-sm border">
      <h1 class="h3 fw-bold text-primary">أهلاً بك في Bootstrap 5 بالعربية</h1>
      <p class="text-secondary mb-3">واجهة متجاوبة وسريعة بدعم RTL كامل دون jQuery.</p>
      <button class="btn btn-primary px-4" type="button">ابدأ التعلّم الآن</button>
    </div>
  </main>
  <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
        """.trimIndent(),
        expectedOutput = "صفحة عربية متجاوبة باتجاه RTL مربوطة بـ Bootstrap 5 مع بطاقة بيضاء وزِر رئيسي",
        quiz = LessonQuiz(
            question = "ما الملف الصحيح المطلوب ربطه لدعم الواجهات العربية (RTL) في Bootstrap 5 مع القوائم المنسدلة؟",
            options = listOf(
                "bootstrap.rtl.min.css مع bootstrap.bundle.min.js وتعيين dir=\"rtl\"",
                "bootstrap.min.css مع مكتبة jQuery 3 فقط",
                "bootstrap-grid.min.css بدون JavaScript",
                "bootstrap.ltr.css مع خاصية float: right"
            ),
            correctIndex = 0,
            explanationAr = "النسخة الرسمية العربية تستخدم bootstrap.rtl.min.css مع dir=\"rtl\" وملف bundle الذي يضم Popper."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_b2",
        levelId = LevelId.BEGINNER,
        orderInLevel = 2,
        title = "الحاويات ونقاط التوقف المتجاوبة (Containers & Breakpoints)",
        subtitle = "الفرق بين container و container-fluid و container-{breakpoint} وفلسفة Mobile-First",
        durationMinutes = 20,
        coreConcept = "تمثّل الحاويات (Containers) الإطار الأساسي الذي يحتضن نظام الشبكة في Bootstrap 5، وتعمل جنباً إلى جنب مع 6 نقاط توقف قياسية (xs, sm, md, lg, xl, xxl) لتكييف عرض الصفحة بذكاء من الهواتف الصغيرة حتى الشاشات العريضة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "نقاط التوقف الستة في Bootstrap 5 (Breakpoints)",
                explanation = "يعتمد Bootstrap 5 منهجية Mobile-First حيث تُطبَّق القواعد الأساسية على الهواتف (<576px، وتُعرف بـ xs دون لاحقة)، ثم تتدرج: sm (≥576px)، md (≥768px)، lg (≥992px)، xl (≥1200px)، وأخيراً xxl (≥1400px) للشاشات الكبيرة جداً.",
                tip = "عندما تكتب col-md-6 فإن القاعدة تسري على md و lg و xl و xxl ما لم تحدد قاعدة أكبر منها."
            ),
            DeepDiveSection(
                title = "الفرق بين .container و .container-fluid",
                explanation = "يمنح الصنف .container عرضاً أقصى متدرجاً (max-width) يتوسط الصفحة مع هوامش مريحة على الشاشات المتوسطة والكبيرة، بينما يمتد .container-fluid بعرض 100% من الشاشة دائماً وهو مثالي للوحات التحكم والخرائط وأشرطة التنقل العريضة.",
                tip = "استخدم .container لمحتوى القراءة والصفحات التعريفية، و .container-fluid للوحات الإدارة ذات الأعمدة الكثيرة."
            ),
            DeepDiveSection(
                title = "الحاويات المتجاوبة الشرطية .container-{breakpoint}",
                explanation = "تمنحك أصناف مثل .container-lg عرضاً كاملاً 100% على الهواتف والأجهزة اللوحية، ثم تتحول إلى حاوية محدودة العرض ومتمركزة فقط عند بلوغ الشاشة عرض 992px فأكثر، مما يستغل مساحة الشاشات الصغيرة بالكامل.",
                tip = "الحاوية .container-md خيار ممتاز لصفحات المقالات التي تريدها عريضة على الجوال ومقروءة بعرض مريح على الحاسوب."
            ),
            DeepDiveSection(
                title = "تداخل الحاويات وأخطاء الهوامش الشائعة",
                explanation = "يضيف كل container حشوة أفقية داخلية (padding) لتوازن الهوامش السالبة في .row. لذلك لا تضع container داخل container آخر بدون سبب، وإلا تراكمت المسافات الجانبية وأفسدت محاذاة الأعمدة.",
                tip = "يمكنك تغليف قسم كامل بخلفية ممتدة عبر <section class=\"bg-dark\"> وبداخلها <div class=\"container\"> لمحاذاة المحتوى."
            )
        ),
        codeExample = """
<section class="bg-primary text-white py-5">
  <div class="container">
    <h2 class="fw-bold">حاوية قياسية متمركزة (.container)</h2>
    <p class="mb-0">يتغير عرضها الأقصى تلقائياً عند sm و md و lg و xl و xxl.</p>
  </div>
</section>

<section class="bg-white border-bottom py-4">
  <div class="container-fluid px-4">
    <p class="mb-0 fw-semibold">حاوية بعرض الشاشة الكامل (.container-fluid) للوحات التحكم.</p>
  </div>
</section>

<section class="py-4">
  <div class="container-lg bg-light p-4 rounded-3">
    <p class="mb-0">عرض 100% على الهواتف والتابلت، وتُضبط تلقائياً من مقاس lg فأعلى.</p>
  </div>
</section>
        """.trimIndent(),
        expectedOutput = "ثلاثة أقسام متجاوبة تعرض سلوك container و container-fluid و container-lg",
        quiz = LessonQuiz(
            question = "متى يتحول الصنف .container-lg من عرض 100% إلى عرض أقصى ثابت ومتمركز؟",
            options = listOf(
                "عندما يكون عرض الشاشة 992px فأكثر (نقطة توقف lg)",
                "عندما يكون عرض الشاشة 576px فأكثر (sm)",
                "يبقى بعرض 100% دائماً على كل الشاشات",
                "فقط على الشاشات الأصغر من 768px"
            ),
            correctIndex = 0,
            explanationAr = "الحاويات المتجاوبة container-{bp} تكون بعرض 100% حتى بلوغ نقطة التوقف المحددة (lg = 992px)."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_b3",
        levelId = LevelId.BEGINNER,
        orderInLevel = 3,
        title = "نظام الشبكة المرن بـ 12 عموداً (12-Column Grid System)",
        subtitle = "الصفوف .row والأعمدة .col و col-md-* و row-cols-* والتداخل (Nesting) والإزاحة (Offset)",
        durationMinutes = 25,
        coreConcept = "يعتمد نظام الشبكة في Bootstrap 5 على CSS Flexbox ويقسّم عرض أي صف (.row) إلى 12 وحدة مرنة؛ مما يتيح بناء تخطيطات معقدة تتكيف تلقائياً من عمود واحد على الجوال إلى 2 أو 3 أو 4 أعمدة على الشاشات الأكبر.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "قاعدة الـ 12 عموداً والتوزيع التلقائي (.col)",
                explanation = "وضع 3 عناصر بالصنف .col داخل .row يقسم العرض بالتساوي (4 وحدات لكل عمود). أما تحديد الأرقام مثل .col-12 .col-md-6 .col-lg-4 فيمنح العمود كامل العرض على الجوال، ونصف العرض على التابلت، وثلث العرض على الحاسوب.",
                tip = "إذا تجاوز مجموع الأعمدة 12 داخل الصف نفسه يلتف العمود الزائد تلقائياً إلى سطر جديد بشكل نظيف."
            ),
            DeepDiveSection(
                title = "أصناف .row-cols-* السريعة للشبكات المتماثلة",
                explanation = "بدلاً من تكرار col-12 col-sm-6 col-lg-3 على كل بطاقة، يمكنك كتابة row row-cols-1 row-cols-sm-2 row-cols-lg-4 على الصف الأب، ثم وضع .col فقط لكل بطاقة! هذا أسلوب أنظف بكثير للمتاجر ومعارض الدورات.",
                tip = "استخدم .row-cols-auto عندما تريد أن يأخذ كل عمود عرض محتواه الطبيعي فقط."
            ),
            DeepDiveSection(
                title = "تداخل الشبكات (Nesting) والإزاحة (.offset-*)",
                explanation = "يمكن وضع .row جديد داخل أي .col لتقسيم ذلك العمود نفسه إلى 12 وحدة فرعية جديدة! كما تتيح أصناف الإزاحة مثل .offset-md-2 ترك فراغ محسوب بمقدار عمودين في البداية لتوسيط بطاقة أو نموذج.",
                tip = "للتوسيط المباشر على الشاشات الأكبر يمكنك استخدام mx-auto مع col-md-8 كبديل أبسط من offset."
            ),
            DeepDiveSection(
                title = "الأعمدة ذات العرض التلقائي .col-auto وتوحيد الارتفاع",
                explanation = "الصنف .col-auto يجعل العمود ينكمش ليلائم محتواه (مثل أيقونة أو زر)، بينما يتمدد .col بجانبه ليملأ بقية المساحة. وبفضل Flexbox، تتساوى ارتفاعات الأعمدة في الصف الواحد تلقائياً ويمكنك إضافة h-100 على البطاقات داخلها لتتطابق أطوالها.",
                tip = "أضف دائماً h-100 إلى .card داخل شبكة البطاقات حتى لا تظهر البطاقات بأطوال متفاوتة."
            )
        ),
        codeExample = """
<div class="container py-4">
  <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4">
    <div class="col">
      <div class="card h-100 shadow-sm">
        <div class="card-body">
          <h5 class="card-title fw-bold">مسار HTML5</h5>
          <p class="card-text text-secondary">هيكلة صفحات الويب الدلالية.</p>
        </div>
      </div>
    </div>
    <div class="col">
      <div class="card h-100 shadow-sm">
        <div class="card-body">
          <h5 class="card-title fw-bold">مسار CSS3</h5>
          <p class="card-text text-secondary">تصميم متجاوب بـ Flexbox و Grid.</p>
        </div>
      </div>
    </div>
    <div class="col">
      <div class="card h-100 shadow-sm">
        <div class="card-body">
          <h5 class="card-title fw-bold">مسار Bootstrap 5</h5>
          <p class="card-text text-secondary">إنتاجية عالية ومكونات جاهزة.</p>
        </div>
      </div>
    </div>
  </div>
</div>
        """.trimIndent(),
        expectedOutput = "شبكة بطاقات متساوية الارتفاع تعرض عموداً على الجوال وعمودين على التابلت و3 أعمدة على الحاسوب",
        quiz = LessonQuiz(
            question = "ماذا يعني الصنف row row-cols-1 row-cols-md-3 على حاوية الصف في Bootstrap 5؟",
            options = listOf(
                "عرض عمود واحد على الهواتف ثم 3 أعمدة متساوية بدءاً من مقاس md فأعلى",
                "عرض 3 أعمدة على الهواتف وعمود واحد على الحاسوب",
                "إخفاء الصف على الشاشات الصغيرة وإظهاره على md",
                "إضافة مسافة 3rem بين الأعمدة"
            ),
            correctIndex = 0,
            explanationAr = "row-cols-1 تعني عموداً واحداً في وضع الجوال، ثم row-cols-md-3 تحولها إلى 3 أعمدة من 768px فأعلى."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_b4",
        levelId = LevelId.BEGINNER,
        orderInLevel = 4,
        title = "التباعد والفواصل المنطقية (Gutters & Spacing Utilities)",
        subtitle = "أدوات m-* و p-*، الاتجاهات المنطقية ms/me و ps/pe لدعم RTL، وفواصل الشبكة g/gx/gy",
        durationMinutes = 20,
        coreConcept = "يوفر Bootstrap 5 مقياس تباعد قياسياً من 0 إلى 5 (مبني على مضاعفات 1rem = 16px) مع خصائص منطقية (s للبداية و e للنهاية) تتبدل تلقائياً في اللغة العربية RTL، إضافةً إلى فواصل الشبكة (Gutters) للتحكم الدقيق في الفراغات بين الأعمدة والصفوف.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "صيغة أدوات التباعد: {property}{sides}-{breakpoint}-{size}",
                explanation = "الحرف m للهوامش الخارجية (margin) و p للحشوة الداخلية (padding). والجهات هي: t (أعلى)، b (أسفل)، s (بداية: يمين في RTL ويسار في LTR)، e (نهاية)، x (أفقي معاً)، y (رأسي معاً)، أو بدون حرف للجهات الأربع.",
                tip = "استبدل تماماً ml/mr القديمة بـ ms/me في Bootstrap 5 حتى يعمل موقعك بالعربية والإنجليزية دون تعديل."
            ),
            DeepDiveSection(
                title = "مقياس الأحجام من 0 إلى 5 و auto",
                explanation = "القيم القياسية هي: 0 (0px)، 1 (0.25rem = 4px)، 2 (0.5rem = 8px)، 3 (1rem = 16px)، 4 (1.5rem = 24px)، 5 (3rem = 48px). كما يمنحك mx-auto توسيطاً أفقياً فورياً و ms-auto يدفع العنصر إلى الطرف المقابل داخل Flexbox.",
                tip = "استخدم التباعد المتجاوب مثل py-3 py-lg-5 لإبقاء المسافات مدمجة على الجوال ورحبة على الحاسوب."
            ),
            DeepDiveSection(
                title = "فواصل الشبكة (Gutters): g-* و gx-* و gy-*",
                explanation = "على عنصر .row، يتحكم g-3 في الفاصل الأفقي والرأسي معاً بين الأعمدة، بينما يتحكم gx-* في الفاصل الأفقي و gy-* في الفاصل الرأسي فقط. ولإزالة كل الفراغات بين الأعمدة (مثل معرض صور متلاصق) نستخدم g-0.",
                tip = "عند استخدام gx-5 داخل حاوية ضيقة، تأكد من وضع overflow-hidden على القسم الأب لتجنب ظهور شريط تمرير أفقي."
            ),
            DeepDiveSection(
                title = "أداة gap-* مع Flexbox و CSS Grid",
                explanation = "خارج نظام .row/.col، تمنحك أداة gap-2 أو gap-3 مع d-flex أو d-grid مسافات نظيفة بين الأزرار والشارات دون الحاجة لإضافة هوامش ms-2 على كل زر وإزالتها عن الزر الأخير.",
                tip = "يفضَّل d-flex flex-wrap gap-2 لمجموعات الأزرار والوسوم (Chips) لأنها تحافظ على تناسقها عند الالتفاف لسطر جديد."
            )
        ),
        codeExample = """
<div class="container py-4 py-lg-5">
  <div class="row gx-3 gy-4">
    <div class="col-md-6">
      <div class="p-4 bg-white border rounded-4">
        <div class="d-flex align-items-center gap-2 mb-3">
          <span class="badge text-bg-primary">RTL جاهز</span>
          <span class="ms-auto text-muted small">قبل 5 دقائق</span>
        </div>
        <p class="mb-0">استخدام ms-auto و gap-2 يضمن محاذاة نظيفة في العربية والإنجليزية.</p>
      </div>
    </div>
    <div class="col-md-6">
      <div class="p-4 bg-white border rounded-4">
        <p class="mb-3">أزرار متناسقة بـ flex-wrap و gap-2:</p>
        <div class="d-flex flex-wrap gap-2">
          <button class="btn btn-primary px-3">حفظ</button>
          <button class="btn btn-outline-secondary px-3">معاينة</button>
        </div>
      </div>
    </div>
  </div>
</div>
        """.trimIndent(),
        expectedOutput = "بطاقتان متجاوبتان بفواصل gx-3 و gy-4 ومحاذاة منطقية ms-auto وأزرار متباعدة بـ gap-2",
        quiz = LessonQuiz(
            question = "ما الوظيفة الصحيحة للصنف ms-auto داخل صف d-flex في صفحة عربية (dir=\"rtl\")؟",
            options = listOf(
                "يضيف margin-inline-start: auto فيدفع العنصر نحو نهاية السطر (اليسار في RTL)",
                "يخفي العنصر تلقائياً على الشاشات الصغيرة",
                "يضبط حجم الخط إلى تلقائي",
                "يزيل جميع الهوامش الداخلية padding"
            ),
            correctIndex = 0,
            explanationAr = "الخاصية المنطقية ms تعني margin-start، وعند تعيينها إلى auto تدفع العنصر للطرف المقابل."
        ),
        track = DiplomaTrack.BOOTSTRAP
    )
)
