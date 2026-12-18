package com.example.data.curriculum

internal val bootstrapBeginnerLessonsPart2: List<DartLesson> = listOf(
    DartLesson(
        id = "bs_b5",
        levelId = LevelId.BEGINNER,
        orderInLevel = 5,
        title = "الطباعة والنصوص والألوان الدلالية (Typography & Colors)",
        subtitle = "عناوين display-* و h1..h6، أوزان الخطوط fw-*، الألوان text-bg-* و subtle، واختصار النص text-truncate",
        durationMinutes = 20,
        coreConcept = "يقدم Bootstrap 5 نظام طباعة هرمياً مرناً وألواناً دلالية متوافقة مع تباين الوصولية (primary, secondary, success, danger, warning, info) إضافة إلى أصناف text-bg-* و bg-*-subtle التي تضمن وضوح النص تلقائياً في الوضعين الفاتح والداكن.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "التسلسل الهرمي للعناوين (h1..h6 و display-1..6)",
                explanation = "يمكن فصل الشكل البصري عن الوسم الدلالي؛ فمثلاً تكتب <p class=\"h2\"> أو <h1 class=\"h4\"> للحفاظ على بنية SEO الصحيحة. ولعناوين الواجهات الترحيبية الكبيرة يوفر الإطار display-1 حتى display-6، مع صنف .lead للفقرات الافتتاحية المميزة.",
                tip = "استخدم وسم <h1> مرة واحدة فقط لكل صفحة، واضبط حجمه البصري بـ display-5 أو fs-2 حسب التصميم."
            ),
            DeepDiveSection(
                title = "أدوات حجم الخط والوزن وارتفاع السطر والمحاذاة",
                explanation = "تتحكم fs-1..6 بحجم الخط، و fw-bold / fw-semibold / fw-medium بالوزن، و lh-sm / lh-base / lh-lg بارتفاع السطر (مهم جداً لراحة القراءة العربية)، و text-start / text-center / text-end بالمحاذاة المنطقية المتجاوبة مثل text-center text-md-start.",
                tip = "في الفقرات العربية الطويلة استخدم lh-lg لتحسين قابلية القراءة ومنع تلاصق الحروف والتشكيل."
            ),
            DeepDiveSection(
                title = "الألوان الدلالية وأصناف text-bg-* و subtle في Bootstrap 5.3",
                explanation = "بدلاً من تخمين لون النص المناسب فوق الخلفية، يضبط الصنف text-bg-primary أو text-bg-warning لون الخلفية ولون النص المتباين معاً تلقائياً. كما توفر bg-primary-subtle مع text-primary-emphasis و border-primary-subtle بطاقات ناعمة وعصرية تدعم الوضع الداكن.",
                tip = "تجنب استخدام text-muted القديمة وفضّل text-body-secondary في Bootstrap 5.3 لتوافق كامل مع الوضع الداكن."
            ),
            DeepDiveSection(
                title = "اقتطاع النصوص الطويلة والروابط المنسّقة",
                explanation = "يُضيف الصنف text-truncate ثلاث نقاط (...) تلقائياً عند امتلاء السطر (يتطلب display: block أو inline-block)، كما تمنحك link-underline-opacity-0 و link-offset-2 روابط نظيفة وأنيقة دون قواعد CSS إضافية.",
                tip = "استخدم text-break للنصوص التقنية والروابط الطويلة جداً حتى لا تكسر عرض البطاقة على الهواتف."
            )
        ),
        codeExample = """
<article class="container py-4">
  <span class="badge bg-primary-subtle text-primary-emphasis border border-primary-subtle rounded-pill px-3 py-2 mb-2">
    دبلوم تطوير الويب
  </span>
  <h1 class="display-6 fw-bold mb-2">تصميم طباعة احترافية مع Bootstrap 5</h1>
  <p class="lead text-body-secondary lh-lg">
    تجمع أدوات النصوص والألوان الدلالية بين سرعة التنفيذ وتباين الألوان المريح للعين.
  </p>
  <div class="p-3 rounded-3 text-bg-dark d-flex justify-content-between align-items-center">
    <span class="text-truncate me-3">عنوان طويل جداً يُقتطع بأناقة عبر text-truncate عند ضيق المساحة</span>
    <a href="#details" class="link-warning link-offset-2 link-underline-opacity-50 fw-semibold flex-shrink-0">التفاصيل</a>
  </div>
</article>
        """.trimIndent(),
        expectedOutput = "مقال بتسلسل طباعي واضح مع شارة subtle وفقرة lead وشريط داكن يقتطع النص الطويل",
        quiz = LessonQuiz(
            question = "ما ميزة استخدام الصنف text-bg-warning بدلاً من bg-warning وحدها؟",
            options = listOf(
                "يضبط لون الخلفية التحذيرية مع لون نص متباين ومقروء تلقائياً",
                "يحوّل النص إلى خط مائل فقط",
                "يضيف إطاراً متقطعاً حول العنصر",
                "يعمل فقط داخل الجداول"
            ),
            correctIndex = 0,
            explanationAr = "أصناف text-bg-* تضبط الخلفية ولون النص المتباين معاً لضمان وضوح القراءة وسهولة الوصول."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_b6",
        levelId = LevelId.BEGINNER,
        orderInLevel = 6,
        title = "الصور ونسب الأبعاد والجداول المتجاوبة (Images, Ratio & Tables)",
        subtitle = "img-fluid و ratio-16x9، وتنسيق الجداول table-striped و table-hover و table-responsive",
        durationMinutes = 20,
        coreConcept = "يعالج Bootstrap 5 اثنتين من أكثر مشاكل التجاوب شيوعاً في الويب: تمدّد الصور والفيديوهات خارج الشاشة (عبر img-fluid و ratio)، وكسر التخطيط بسبب الجداول العريضة (عبر table-responsive).",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الصور المتجاوبة وأشكال الإطارات",
                explanation = "يُطبّق الصنف .img-fluid قاعدتي max-width: 100% و height: auto فتصغر الصورة تلقائياً مع حاويتها دون تشويه. وللصور المصغّرة والرمزية نستخدم .img-thumbnail أو .rounded-4 أو .rounded-circle مع object-fit-cover لتثبيت الأبعاد.",
                tip = "استخدم وسم <figure class=\"figure\"> مع <figcaption class=\"figure-caption\"> للصور المرفقة بوصف توضيحي."
            ),
            DeepDiveSection(
                title = "أداة نسبة الأبعاد (.ratio) للفيديو والخرائط والصور",
                explanation = "لتضمين فيديو يوتيوب أو خريطة أو بطاقة صورة بنسبة عرض لارتفاع ثابتة (16:9 أو 4:3 أو 1:1) دون اهتزاز الصفحة (CLS)، نغلف العنصر داخل <div class=\"ratio ratio-16x9\"> فيحافظ على النسبة على كل الأجهزة.",
                tip = "يمكن تخصيص أي نسبة غير قياسية مباشرة عبر متغير CSS: style=\"--bs-aspect-ratio: 50%;\"."
            ),
            DeepDiveSection(
                title = "بناء الجداول الاحترافية وتلوينها",
                explanation = "إضافة .table على وسم <table> تنسّقه فوراً بحدود خفيفة وتباعد مريح. ويمكن دمجها مع .table-striped لتظليل الصفوف بالتناوب، و .table-hover لإبراز الصف عند التمرير، و .table-bordered أو .table-borderless، و .align-middle لمحاذاة الخلايا رأسياً.",
                tip = "أضف الصنف .table-group-divider على <tbody> لرسم خط فاصل واضح بين رأس الجدول وبياناته."
            ),
            DeepDiveSection(
                title = "الجداول المتجاوبة (.table-responsive)",
                explanation = "عندما يحتوي الجدول على 5 أعمدة أو أكثر سيتجاوز عرض شاشة الهاتف؛ غلّف الجدول دائماً بـ <div class=\"table-responsive\"> أو <div class=\"table-responsive-md\"> لإتاحة التمرير الأفقي السلس داخل الجدول فقط دون تخريب بقية الصفحة.",
                tip = "أضف text-nowrap على خلايا التواريخ والأرقام داخل الجدول المتجاوب لمنع التفافها بشكل مشوّه."
            )
        ),
        codeExample = """
<div class="container py-4">
  <div class="ratio ratio-16x9 rounded-4 overflow-hidden shadow-sm mb-4 bg-dark">
    <img src="banner.jpg" class="object-fit-cover w-100 h-100" alt="غلاف دورة برمجة الويب">
  </div>

  <div class="table-responsive rounded-3 border bg-white shadow-sm">
    <table class="table table-hover table-striped align-middle mb-0">
      <thead class="table-light">
        <tr>
          <th scope="col">الطالب</th>
          <th scope="col">المسار</th>
          <th scope="col">الحالة</th>
          <th scope="col" class="text-end">التقدير</th>
        </tr>
      </thead>
      <tbody class="table-group-divider">
        <tr>
          <td class="fw-semibold">سارة أحمد</td>
          <td>Bootstrap 5</td>
          <td><span class="badge text-bg-success">مكتمل</span></td>
          <td class="text-end fw-bold">98%</td>
        </tr>
      </tbody>
    </table>
  </div>
</div>
        """.trimIndent(),
        expectedOutput = "صورة بنسبة 16:9 وجدول بيانات متجاوب قابل للتمرير أفقياً مع تظليل صفوف وشارات حالة",
        quiz = LessonQuiz(
            question = "ما الحل القياسي في Bootstrap 5 لمنع جدول عريض من كسر عرض شاشة الهاتف؟",
            options = listOf(
                "تغليف وسم <table> داخل حاوية <div class=\"table-responsive\">",
                "إضافة img-fluid إلى وسم <table>",
                "تطبيق الصنف text-truncate على <table>",
                "وضع الجدول داخل <nav>"
            ),
            correctIndex = 0,
            explanationAr = "الحاوية .table-responsive توفر تمريرًا أفقياً منظماً للجدول على الشاشات الضيقة دون كسر التخطيط."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_b7",
        levelId = LevelId.BEGINNER,
        orderInLevel = 7,
        title = "الأزرار والشارات والتنبيهات التفاعلية (Buttons, Badges & Alerts)",
        subtitle = "أنماط الأزرار btn و btn-outline، مجموعات الأزرار btn-group، الشارات العائمة، والتنبيهات القابلة للإغلاق",
        durationMinutes = 20,
        coreConcept = "تمثل الأزرار والشارات والتنبيهات أدوات التغذية الراجعة والتفاعل اليومية في أي تطبيق ويب؛ ويوفر Bootstrap 5 أنماطاً متناسقة تدعم حالات التفعيل والتعطيل والإغلاق التلقائي بالاعتماد على سمات data-bs-*.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "أنماط الأزرار وأحجامها وحالاتها",
                explanation = "يبدأ أي زر بالصنف الأساسي .btn ثم نمط اللون مثل .btn-primary (للإجراء الأهم) أو .btn-outline-secondary (للإجراءات الثانوية) أو .btn-link. وتُضبط الأحجام بـ .btn-lg و .btn-sm، ولزر ممتد بعرض الحاوية نضعه داخل <div class=\"d-grid\">.",
                tip = "استخدم زراً واحداً فقط بنمط btn-primary في كل بطاقة أو نموذج لتوجيه انتباه المستخدم بوضوح."
            ),
            DeepDiveSection(
                title = "مجموعات الأزرار (Button Groups) وأزرار التبديل",
                explanation = "تجمع الحاوية .btn-group عدة أزرار مترابطة في شريط واحد متّصل (مثل شريط التصفية: الكل / مجاني / مدفوع)، ويمكن تحويل حقول radio و checkbox إلى أزرار تبديل أنيقة باستخدام .btn-check مع <label class=\"btn btn-outline-primary\">.",
                tip = "أضف سمة role=\"group\" و aria-label على .btn-group لتحسين قراءة الشاشة."
            ),
            DeepDiveSection(
                title = "الشارات (Badges) وعدادات الإشعارات العائمة",
                explanation = "تُستخدم .badge لعرض التصنيفات والعدادات، وعند دمجها مع .rounded-pill تأخذ شكلاً كبسولياً ناعماً. ولعرض عدّاد فوق زاوية زر نستخدم position-relative على الزر و position-absolute top-0 start-100 translate-middle على الشارة.",
                tip = "أضف <span class=\"visually-hidden\">رسائل غير مقروءة</span> داخل الشارة الرقمية لمستخدمي قارئات الشاشة."
            ),
            DeepDiveSection(
                title = "التنبيهات التفاعلية القابلة للإغلاق (Dismissible Alerts)",
                explanation = "يُعرض التنبيه بـ alert alert-success (أو danger/warning/info) مع role=\"alert\". ولجعله قابلاً للإغلاق نضيف .alert-dismissible fade show وبداخله زر <button type=\"button\" class=\"btn-close\" data-bs-dismiss=\"alert\" aria-label=\"إغلاق\"></button>.",
                tip = "استخدم .alert-link على أي رابط داخل التنبيه ليأخذ لوناً متناغماً ومتبايناً مع لون التنبيه تلقائياً."
            )
        ),
        codeExample = """
<div class="container py-4">
  <div class="alert alert-success alert-dismissible fade show d-flex align-items-center" role="alert">
    <div>تم حفظ بيانات التسجيل بنجاح! راجع <a href="#portal" class="alert-link">بوابة الطالب</a>.</div>
    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="إغلاق"></button>
  </div>

  <div class="d-flex flex-wrap align-items-center gap-3 mt-3">
    <button type="button" class="btn btn-primary position-relative">
      الإشعارات
      <span class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">
        4
        <span class="visually-hidden">إشعارات غير مقروءة</span>
      </span>
    </button>

    <div class="btn-group" role="group" aria-label="تصفية الدروس">
      <button type="button" class="btn btn-outline-primary active">الكل</button>
      <button type="button" class="btn btn-outline-primary">المبتدئ</button>
      <button type="button" class="btn btn-outline-primary">المتقدم</button>
    </div>
  </div>
</div>
        """.trimIndent(),
        expectedOutput = "تنبيه نجاح قابل للإغلاق وزر إشعارات بعدّاد أحمر عائم ومجموعة أزرار تصفية",
        quiz = LessonQuiz(
            question = "ما السمة المطلوبة على زر الإغلاق .btn-close ليقوم بإخفاء عنصر التنبيه .alert تلقائياً؟",
            options = listOf(
                "data-bs-dismiss=\"alert\"",
                "data-close=\"true\"",
                "data-bs-toggle=\"hide\"",
                "onclick=\"alert.hide()\""
            ),
            correctIndex = 0,
            explanationAr = "السمة data-bs-dismiss=\"alert\" تربط زر الإغلاق بمحرك Bootstrap JS لإغلاق التنبيه بسلاسة."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_b8",
        levelId = LevelId.BEGINNER,
        orderInLevel = 8,
        title = "البطاقات ومجموعات القوائم ومسار التنقل (Cards, List Group & Pagination)",
        subtitle = "تشريح البطاقة card-header/body/footer، stretched-link، القوائم list-group، ومسار breadcrumb والترقيم",
        durationMinutes = 25,
        coreConcept = "تُشكّل البطاقات (Cards) ومجموعات القوائم (List Groups) العمود الفقري لمعظم واجهات الويب الحديثة؛ إذ تجمع الصورة والعنوان والمحتوى والإجراءات داخل حاوية مرنة قابلة للدمج مع نظام الشبكة وأدوات التنقل مثل Breadcrumb و Pagination.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "التشريح الكامل للبطاقة (.card) وتوسيع منطقة النقر",
                explanation = "تتكون البطاقة من .card كحاوية رئيسية، مع أجزاء اختيارية: .card-img-top للصورة العلوية، .card-header للرأس، .card-body للمحتوى (.card-title و .card-subtitle و .card-text)، و .card-footer للتذييل. ولجعل البطاقة كلها قابلة للنقر نضيف .stretched-link على الرابط الرئيسي بداخلها.",
                tip = "ضع .card-footer بخلفية bg-transparent border-top-0 عندما تريد زر إجراء محاذياً للأسفل في جميع بطاقات الصف."
            ),
            DeepDiveSection(
                title = "مجموعات القوائم (.list-group) والتفاعلية",
                explanation = "تُنشئ .list-group قوائم منظمة بحدود دقيقة، وعند استخدام <div class=\"list-group\"> مع روابط <a class=\"list-group-item list-group-item-action\"> تحصل على تأثير تمرير ونقر وحالة .active. كما يزيل .list-group-flush الحدود الخارجية لدمج القائمة بسلاسة داخل بطاقة.",
                tip = "استخدم .list-group-numbered لترقيم العناصر تلقائياً عبر عدّادات CSS دون كتابة أرقام يدوياً."
            ),
            DeepDiveSection(
                title = "مسار التنقل (Breadcrumb) للتوجيه داخل التطبيق",
                explanation = "يُظهر مسار التنقل موقع المستخدم الهرمي (الرئيسية / برمجة الويب / Bootstrap) باستخدام <nav aria-label=\"breadcrumb\"> وقائمة <ol class=\"breadcrumb\">، مع تمييز العنصر الأخير بـ .active و aria-current=\"page\".",
                tip = "يمكن تغيير الفاصل بين عناصر المسار بسهولة عبر المتغير --bs-breadcrumb-divider."
            ),
            DeepDiveSection(
                title = "ترقيم الصفحات (Pagination) للبيانات الكبيرة",
                explanation = "تُعرض أزرار التنقل بين الصفحات عبر <ul class=\"pagination\"> وعناصر .page-item و .page-link مع حالات .active و .disabled وأحجام pagination-sm و pagination-lg، وتُوسّط بسهولة باستخدام justify-content-center.",
                tip = "غلّف القائمة دائماً بوسم <nav aria-label=\"التنقل بين الصفحات\"> لدعم الوصولية."
            )
        ),
        codeExample = """
<div class="container py-4">
  <nav aria-label="breadcrumb" class="mb-3">
    <ol class="breadcrumb">
      <li class="breadcrumb-item"><a href="#">الرئيسية</a></li>
      <li class="breadcrumb-item"><a href="#">برمجة الويب</a></li>
      <li class="breadcrumb-item active" aria-current="page">Bootstrap 5</li>
    </ol>
  </nav>

  <div class="card shadow-sm rounded-4 overflow-hidden" style="max-width: 24rem;">
    <div class="card-header bg-primary text-white fw-bold">دبلوم Bootstrap 5 المكثف</div>
    <ul class="list-group list-group-flush list-group-numbered">
      <li class="list-group-item d-flex justify-content-between align-items-center">
        نظام الشبكة والتجاوب <span class="badge text-bg-success rounded-pill">8 دروس</span>
      </li>
      <li class="list-group-item d-flex justify-content-between align-items-center">
        المكونات والنماذج <span class="badge text-bg-primary rounded-pill">8 دروس</span>
      </li>
    </ul>
    <div class="card-footer bg-white">
      <a href="#start" class="btn btn-primary w-100 stretched-link">افتح المسار</a>
    </div>
  </div>
</div>
        """.trimIndent(),
        expectedOutput = "مسار تنقل Breadcrumb يليه بطاقة مرقمة بقائمة list-group-flush وزر ممتد بـ stretched-link",
        quiz = LessonQuiz(
            question = "ما فائدة إضافة الصنف .list-group-flush لقائمة موضوعة داخل عنصر .card؟",
            options = listOf(
                "يزيل الحدود الخارجية والزوايا الدائرية لتندمج القائمة بسلاسة مع حواف البطاقة",
                "يحوّل القائمة إلى أزرار أفقية",
                "يخفي كل عناصر القائمة حتى النقر عليها",
                "يلوّن القائمة باللون الأحمر تلقائياً"
            ),
            correctIndex = 0,
            explanationAr = "list-group-flush يزيل الحدود الخارجية والزوايا لتبدو القائمة جزءاً متكاملاً من داخل البطاقة."
        ),
        track = DiplomaTrack.BOOTSTRAP
    )
)
