package com.example.data.curriculum

internal val bootstrapIntermediateLessonsPart2: List<DartLesson> = listOf(
    DartLesson(
        id = "bs_i5",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 5,
        title = "النوافذ المنبثقة والألواح الجانبية (Modals & Offcanvas)",
        subtitle = "بناء Modal متمركز وقابل للتمرير، الخلفية الثابتة static backdrop، واللوح الجانبي Offcanvas للـ RTL",
        durationMinutes = 25,
        coreConcept = "يقدم Bootstrap 5 مكوني Modal (للإجراءات الحرجة والنماذج المركّزة) و Offcanvas (للقوائم الجانبية وسلات التسوق والفلاتر) مع إدارة كاملة للتركيز (Focus Trap) وإغلاق عبر زر Escape ودعم كامل لاتجاه RTL.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "بنية النافذة المنبثقة (.modal) وتوسيطها وتمريرها",
                explanation = "تبدأ النافذة بـ .modal .fade ثم .modal-dialog ثم .modal-content التي تضم .modal-header و .modal-body و .modal-footer. لتوسيطها رأسياً أضف .modal-dialog-centered، ولجعل محتواها الطويل يتمرر داخلياً أضف .modal-dialog-scrollable، وللأحجام استخدم modal-sm و modal-lg و modal-xl و modal-fullscreen-sm-down.",
                tip = "ضع عناصر .modal دائماً كأبناء مباشرين لوسم <body> (وليس داخل حاوية لها transform أو overflow) لتجنب مشاكل الطبقات z-index."
            ),
            DeepDiveSection(
                title = "منع الإغلاق العرضي بالخلفية الثابتة (Static Backdrop)",
                explanation = "في نماذج الدفع أو الحذف الحساسة نمنع إغلاق النافذة عند النقر خارجها عبر إضافة data-bs-backdrop=\"static\" و data-bs-keyboard=\"false\" على عنصر .modal، فلا تُغلق إلا عبر أزرارها الصريحة.",
                tip = "اربط النافذة بعنوانها عبر aria-labelledby=\"modalTitleId\" لتحسين قراءة الشاشة."
            ),
            DeepDiveSection(
                title = "الألواح الجانبية الانسيابية (Offcanvas) في الواجهات العربية",
                explanation = "يُفتح اللوح الجانبي من بداية الشاشة (.offcanvas-start: يمين في RTL)، أو نهايتها (.offcanvas-end: يسار في RTL)، أو أعلاها (.offcanvas-top) أو أسفلها (.offcanvas-bottom — مثالي لقوائم الهواتف السفلية Bottom Sheets).",
                tip = "تتيح الأصناف المتجاوبة مثل .offcanvas-lg إظهار المحتوى كعمود عادي ثابت على الحاسوب وتحويله إلى درج جانبي منزلق تلقائياً على الهواتف!"
            ),
            DeepDiveSection(
                title = "الربط التصريحي بسمات data-bs-toggle و data-bs-target",
                explanation = "لا تحتاج لكتابة سطر JavaScript واحد لفتح نافذة أو لوح جانبي؛ يكفي وضع data-bs-toggle=\"modal\" (أو \"offcanvas\") مع data-bs-target=\"#targetId\" على الزر، و data-bs-dismiss=\"modal\" على زر الإغلاق.",
                tip = "لفتح نافذة منبثقة من داخل نافذة أخرى، يغلق Bootstrap الأولى تلقائياً عند توجيه الزر للنافذة الثانية."
            )
        ),
        codeExample = """
<button class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#enrollModal">
  تأكيد التسجيل
</button>
<button class="btn btn-outline-primary ms-2" data-bs-toggle="offcanvas" data-bs-target="#filterDrawer">
  تصفية الدروس
</button>

<div class="modal fade" id="enrollModal" data-bs-backdrop="static" tabindex="-1" aria-labelledby="enrollTitle" aria-hidden="true">
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content rounded-4">
      <div class="modal-header">
        <h5 class="modal-title fw-bold" id="enrollTitle">تأكيد الانضمام للدبلوم</h5>
        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="إغلاق"></button>
      </div>
      <div class="modal-body">هل ترغب في بدء دبلوم Bootstrap 5 وحفظ تقدمك سحابياً؟</div>
      <div class="modal-footer">
        <button type="button" class="btn btn-light" data-bs-dismiss="modal">إلغاء</button>
        <button type="button" class="btn btn-primary">نعم، ابدأ الآن</button>
      </div>
    </div>
  </div>
</div>

<div class="offcanvas offcanvas-start" tabindex="-1" id="filterDrawer" aria-labelledby="filterTitle">
  <div class="offcanvas-header border-bottom">
    <h5 class="offcanvas-title fw-bold" id="filterTitle">تصفية المنهج</h5>
    <button type="button" class="btn-close" data-bs-dismiss="offcanvas" aria-label="إغلاق"></button>
  </div>
  <div class="offcanvas-body">اختر المستوى المناسب لك لعرض الدروس والمشاريع.</div>
</div>
        """.trimIndent(),
        expectedOutput = "زر يفتح نافذة Modal متمركزة بخلفية ثابتة وزر آخر يفتح لوح Offcanvas جانبي من جهة البداية",
        quiz = LessonQuiz(
            question = "ما فائدة إضافة الصنف .offcanvas-lg على لوح جانبي في لوحة تحكم Bootstrap 5؟",
            options = listOf(
                "يعرضه كلوح عادي ظاهر داخل الصفحة على الشاشات lg فأعلى، وكدرج منزلق على الشاشات الأصغر",
                "يجعل عرض اللوح 992px دائماً",
                "يمنع إغلاق اللوح على الهواتف",
                "يعطّل الرسوم المتحركة في كل المتصفحات"
            ),
            correctIndex = 0,
            explanationAr = "الأصناف المتجاوبة .offcanvas-{bp} تحوّل القائمة الجانبية بسلاسة بين عمود ثابت على الشاشات الكبيرة ودرج منزلق على الصغيرة."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_i6",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 6,
        title = "التبويبات والأكورديون والطي التفاعلي (Tabs, Pills, Accordion & Collapse)",
        subtitle = "تنظيم المحتوى الكثيف عبر nav-tabs و nav-pills و tab-content وبناء الأسئلة الشائعة بـ accordion",
        durationMinutes = 25,
        coreConcept = "لتجنب الصفحات الطويلة المرهقة، يوفر Bootstrap 5 ثلاثة مكونات تفاعلية متكاملة لإظهار المحتوى عند الطلب: التبويبات (Navs & Tabs)، والأكورديون المتسلسل (Accordion)، ومكون الطي العام (Collapse).",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "التبويبات (Nav Tabs & Pills) ولوحات المحتوى (.tab-content)",
                explanation = "تتكون التبويبات من قائمة <ul class=\"nav nav-tabs\" role=\"tablist\"> (أو nav-pills أو nav-underline) وأزرار .nav-link تحمل data-bs-toggle=\"tab\" و data-bs-target=\"#paneId\"، تقابلها حاوية .tab-content وبداخلها ألواح .tab-pane .fade (مع .show .active للتبويب الافتراضي).",
                tip = "استخدم .nav-pills مع .flex-column لبناء تبويبات عمودية أنيقة لصفحات إعدادات الحساب!"
            ),
            DeepDiveSection(
                title = "الأكورديون التفاعلي (.accordion) والفتح الحصري مقابل المتعدد",
                explanation = "يتكون كل بند داخل .accordion من .accordion-item يضم .accordion-header بداخله .accordion-button، ثم .accordion-collapse .collapse. ربط البنود بسمة data-bs-parent=\"#accordionId\" يغلق البند المفتوح تلقائياً عند فتح بند آخر، وحذفها يتيح إبقاء عدة بنود مفتوحة معاً.",
                tip = "أضف .accordion-flush لإزالة الحدود الخارجية وجعل الأكورديون يندمج بسلاسة داخل بطاقة أو صفحة نظيفة."
            ),
            DeepDiveSection(
                title = "مكون الطي العام (.collapse) والطي الأفقي (.collapse-horizontal)",
                explanation = "يعمل .collapse مع أي عنصر (بطاقة، فلاتر متقدمة، تفاصيل فاتورة) عبر data-bs-toggle=\"collapse\". ويدعم Bootstrap 5 الطي الأفقي أيضاً بإضافة .collapse-horizontal وتحديد عرض داخلي ثابت للمحتوى.",
                tip = "لا تنسَ مزامنة السمتين aria-expanded و aria-controls على الزر المشغّل ليتعرف مستخدمو قارئات الشاشة على حالة الفتح والإغلاق."
            ),
            DeepDiveSection(
                title = "توزيع التبويبات بالتساوي على العرض (.nav-fill و .nav-justified)",
                explanation = "يُوزع .nav-fill المساحة على التبويبات حسب طول نص كل تبويب، بينما يمنح .nav-justified جميع التبويبات عرضاً متساوياً تماماً مهما اختلف طول عنوانها.",
                tip = "على الشاشات الضيقة اجعل التبويبات الكثيرة قابلة للتمرير أفقياً بوضع flex-nowrap overflow-x-auto على قائمة .nav."
            )
        ),
        codeExample = """
<div class="container py-4">
  <ul class="nav nav-pills mb-3 gap-2" id="courseTabs" role="tablist">
    <li class="nav-item" role="presentation">
      <button class="nav-link active" data-bs-toggle="pill" data-bs-target="#paneOverview" type="button" role="tab">نظرة عامة</button>
    </li>
    <li class="nav-item" role="presentation">
      <button class="nav-link" data-bs-toggle="pill" data-bs-target="#paneFaq" type="button" role="tab">الأسئلة الشائعة</button>
    </li>
  </ul>

  <div class="tab-content p-3 bg-white border rounded-4">
    <div class="tab-pane fade show active" id="paneOverview" role="tabpanel">
      يشمل الدبلوم 24 درساً مكثفاً و 4 مشاريع عملية.
    </div>
    <div class="tab-pane fade" id="paneFaq" role="tabpanel">
      <div class="accordion accordion-flush" id="faqAccordion">
        <div class="accordion-item">
          <h2 class="accordion-header">
            <button class="accordion-button collapsed" type="button" data-bs-toggle="collapse" data-bs-target="#faq1">
              هل يدعم Bootstrap 5 اللغة العربية بالكامل؟
            </button>
          </h2>
          <div id="faq1" class="accordion-collapse collapse" data-bs-parent="#faqAccordion">
            <div class="accordion-body">نعم، عبر ملف bootstrap.rtl.min.css والخصائص المنطقية.</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</div>
        """.trimIndent(),
        expectedOutput = "تبويبات nav-pills تفاعلية تضم بداخلها أكورديون accordion-flush للأسئلة الشائعة",
        quiz = LessonQuiz(
            question = "كيف تجعل عدة عناصر داخل مكون .accordion قابلة للبقاء مفتوحة في الوقت نفسه؟",
            options = listOf(
                "بعدم إضافة سمة data-bs-parent على عناصر .accordion-collapse",
                "بإضافة الصنف .accordion-multi على الأب",
                "باستبدال .collapse بـ .show-all",
                "لا يمكن فتح أكثر من عنصر واحد في Bootstrap 5"
            ),
            correctIndex = 0,
            explanationAr = "السمة data-bs-parent هي التي تفرض إغلاق بقية البنود تلقائياً؛ إزالتها تسمح ببقاء عدة بنود مفتوحة معاً."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_i7",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 7,
        title = "القوائم المنسدلة والعروض الشرائحية (Dropdowns & Carousel)",
        subtitle = "dropdown-menu، المحاذاة dropdown-menu-end، الأزرار المقسمة، و Carousel المتجاوب بالتحكم والمؤشرات",
        durationMinutes = 25,
        coreConcept = "يعتمد مكون Dropdown على محرك Popper.js المدمج لتحديد أفضل اتجاه لفتح القائمة دون خروجها عن حدود الشاشة، بينما يتيح مكون Carousel عرض الشرائح والبطاقات الترويجية بسلاسة مع دعم السحب باللمس ولوحة المفاتيح.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "القوائم المنسدلة (.dropdown) والاتجاهات الذكية",
                explanation = "تتكوّن القائمة من غلاف .dropdown وزر يحمل .dropdown-toggle و data-bs-toggle=\"dropdown\"، وقائمة <ul class=\"dropdown-menu\"> تحتوي عناصر .dropdown-item وفواصل .dropdown-divider وعناوين .dropdown-header. وتتوفر أيضاً .dropup و .dropstart و .dropend.",
                tip = "على شريط التنقل استخدم .dropdown-menu-end لقائمة الملف الشخصي حتى لا تخرج القائمة عن حافة الشاشة."
            ),
            DeepDiveSection(
                title = "الأزرار المقسمة (Split Buttons) وسلوك الإغلاق التلقائي",
                explanation = "الزر المقسم يجمع زر إجراء مباشر بجانب سهم قائمة منسدلة (.dropdown-toggle-split) داخل .btn-group. كما تتيح السمة data-bs-auto-close=\"outside\" إبقاء القائمة مفتوحة أثناء اختيار عدة مربعات تصفية داخلها وإغلاقها فقط عند النقر خارجها.",
                tip = "السمة data-bs-auto-close=\"outside\" مثالية لقوائم الفلاتر التي تحتوي على نماذج أو مربعات اختيار."
            ),
            DeepDiveSection(
                title = "بناء عرض شرائحي (.carousel) مع مؤشرات وأسهم وتلاشي",
                explanation = "يحتوي .carousel .slide (مع data-bs-ride=\"carousel\" للتشغيل التلقائي أو بدونها للتحكم اليدوي) على .carousel-indicators للنقاط السفلية، و .carousel-inner لعناصر .carousel-item (يجب تمييز عنصر واحد بـ .active)، وأزرار السابق والتالي .carousel-control-prev/next. وللانتقال بالتلاشي الناعم أضف .carousel-fade.",
                tip = "استخدم data-bs-interval=\"5000\" على كل .carousel-item لضبط مدة عرض مخصصة لكل شريحة بالملي ثانية."
            ),
            DeepDiveSection(
                title = "تجربة المستخدم والوصولية في العروض الشرائحية",
                explanation = "احرص على وضوح النصوص فوق الصور داخل .carousel-caption عبر خلفية شبه شفافة (bg-dark bg-opacity-50 rounded-3)، وتذكّر أن Bootstrap يحترم إعداد تقليل الحركة (prefers-reduced-motion) تلقائياً ويوقف الحركة عند مرور المؤشر.",
                tip = "للخلفيات الفاتحة في Carousel استخدم data-bs-theme=\"dark\" لتلوين الأسهم والمؤشرات بلون داكن مقروء."
            )
        ),
        codeExample = """
<div class="container py-4">
  <div class="dropdown mb-4">
    <button class="btn btn-primary dropdown-toggle" type="button" data-bs-toggle="dropdown" data-bs-auto-close="outside">
      خيارات المسار
    </button>
    <ul class="dropdown-menu shadow-sm">
      <li><h6 class="dropdown-header">إجراءات سريعة</h6></li>
      <li><a class="dropdown-item" href="#lessons">استعراض الدروس</a></li>
      <li><a class="dropdown-item" href="#projects">المشاريع التطبيقية</a></li>
      <li><hr class="dropdown-divider"></li>
      <li><a class="dropdown-item text-danger" href="#reset">إعادة التصفية</a></li>
    </ul>
  </div>

  <div id="heroCarousel" class="carousel slide carousel-fade rounded-4 overflow-hidden shadow-sm">
    <div class="carousel-inner">
      <div class="carousel-item active bg-primary text-white p-5 text-center">
        <h3 class="fw-bold">ابنِ واجهات متجاوبة بسرعة</h3>
        <p class="mb-0">نظام شبكة مرن ومكونات تفاعلية متكاملة.</p>
      </div>
      <div class="carousel-item bg-dark text-white p-5 text-center">
        <h3 class="fw-bold">دعم RTL والوضع الداكن مدمج</h3>
        <p class="mb-0">تجربة عربية أصيلة جاهزة للإنتاج.</p>
      </div>
    </div>
    <button class="carousel-control-prev" type="button" data-bs-target="#heroCarousel" data-bs-slide="prev">
      <span class="carousel-control-prev-icon" aria-hidden="true"></span>
      <span class="visually-hidden">السابق</span>
    </button>
    <button class="carousel-control-next" type="button" data-bs-target="#heroCarousel" data-bs-slide="next">
      <span class="carousel-control-next-icon" aria-hidden="true"></span>
      <span class="visually-hidden">التالي</span>
    </button>
  </div>
</div>
        """.trimIndent(),
        expectedOutput = "قائمة منسدلة منظمة بعناوين وفاصل وعرض شرائحي بتأثير التلاشي وأزرار تنقل",
        quiz = LessonQuiz(
            question = "ما وظيفة السمة data-bs-auto-close=\"outside\" على زر القائمة المنسدلة .dropdown-toggle؟",
            options = listOf(
                "تسمح بالنقر داخل القائمة (مثل تفعيل فلاتر) دون إغلاقها، وتغلقها فقط عند النقر خارجها",
                "تمنع فتح القائمة نهائياً على الهواتف",
                "تغلق القائمة تلقائياً بعد ثانية واحدة",
                "تفتح القائمة خارج حدود المتصفح"
            ),
            correctIndex = 0,
            explanationAr = "القيمة outside تبقي القائمة مفتوحة للتفاعل الداخلي وتغلقها عند النقر في أي مكان خارجها."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_i8",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 8,
        title = "الإشعارات والتلميحات وحالات التحميل (Toasts, Tooltips, Spinners & Placeholders)",
        subtitle = "تفعيل Toasts و Tooltips بـ JS، أشرطة التقدم progress، مؤشرات spinner-border، وهياكل التحميل placeholder-glow",
        durationMinutes = 25,
        coreConcept = "تُميّز حالات التغذية الراجعة الدقيقة التطبيقات الاحترافية عن المواقع العادية؛ ويوفر Bootstrap 5 إشعارات خفيفة (Toasts)، وتلميحات سياقية (Tooltips & Popovers)، ومؤشرات تحميل وأشرطة تقدم وهياكل تحميل هيكلية (Skeleton Placeholders).",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "إشعارات Toasts العائمة ومواضع عرضها",
                explanation = "تُعرض الإشعارات غير المزعجة داخل <div class=\"toast-container position-fixed bottom-0 end-0 p-3\"> بحيث تتكدس عدة إشعارات بنظام فوق بعضها. ونحتاج لإنشاء مثيل عبر bootstrap.Toast.getOrCreateInstance(el).show() لإظهارها عند نجاح حفظ أو حدوث تنبيه.",
                tip = "اضبط role=\"status\" و aria-live=\"polite\" على إشعارات النجاح، و role=\"alert\" و aria-live=\"assertive\" للتنبيهات العاجلة."
            ),
            DeepDiveSection(
                title = "تفعيل التلميحات (Tooltips) والنوافذ التوضيحية (Popovers)",
                explanation = "لأسباب تتعلق بالأداء، لا يُفعّل Bootstrap الـ Tooltips والـ Popovers تلقائياً؛ بل نضيف data-bs-toggle=\"tooltip\" و data-bs-title=\"...\" ثم نفعّلها جميعاً بسطر قصير في JavaScript عبر querySelectorAll وتمرير كل عنصر إلى new bootstrap.Tooltip(el).",
                tip = "استخدم Tooltip للنصوص القصيرة جداً (2–5 كلمات)، و Popover عندما تحتاج عنواناً وفقرة توضيحية أطول."
            ),
            DeepDiveSection(
                title = "أشرطة التقدم (.progress) ومؤشرات الدوران (.spinner-border)",
                explanation = "في Bootstrap 5.3 تُوضع سمات الوصولية (role=\"progressbar\" و aria-valuenow) على حاوية .progress الخارجية، وبداخلها .progress-bar بعرض style=\"width: 75%\" مع خيارات progress-bar-striped و progress-bar-animated. ولأزرار الإرسال ندمج <span class=\"spinner-border spinner-border-sm\"> داخل الزر المعطّل أثناء التحميل.",
                tip = "أضف دائماً نصاً مخفياً visually-hidden داخل الـ Spinner مثل «جارٍ التحميل...» ليدرك مستخدم قارئ الشاشة حالة الانتظار."
            ),
            DeepDiveSection(
                title = "هياكل التحميل الهيكلية (Skeleton Placeholders)",
                explanation = "بدلاً من شاشة فارغة أو مؤشر دوار ممل أثناء جلب البطاقات من الخادم، يمنحك Bootstrap أصناف .placeholder و .placeholder-glow و .placeholder-wave مع عروض col-6 و col-8 لرسم هيكل بطاقة نابض يحسّن الإحساس بالسرعة.",
                tip = "طابق عدد أسطر الـ placeholder مع شكل البطاقة الحقيقية لتفادي قفز العناصر (Layout Shift) بعد اكتمال التحميل."
            )
        ),
        codeExample = """
<div class="container py-4">
  <div class="progress mb-3" role="progressbar" aria-label="تقدم الدبلوم" aria-valuenow="75" aria-valuemin="0" aria-valuemax="100" style="height: 12px;">
    <div class="progress-bar progress-bar-striped progress-bar-animated bg-success" style="width: 75%">75%</div>
  </div>

  <button class="btn btn-primary mb-3" type="button" disabled>
    <span class="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>
    <span role="status">جارٍ حفظ المشروع...</span>
  </button>

  <div class="card p-3 rounded-4 placeholder-glow" style="max-width: 20rem;">
    <span class="placeholder col-7 rounded mb-2"></span>
    <span class="placeholder col-10 rounded mb-1"></span>
    <span class="placeholder col-5 rounded"></span>
  </div>
</div>

<div class="toast-container position-fixed bottom-0 end-0 p-3">
  <div id="saveToast" class="toast text-bg-success border-0" role="status" aria-live="polite" aria-atomic="true">
    <div class="d-flex">
      <div class="toast-body">تم حفظ التعديلات بنجاح ✓</div>
      <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="إغلاق"></button>
    </div>
  </div>
</div>
        """.trimIndent(),
        expectedOutput = "شريط تقدم متحرك 75%، زر بحالة تحميل spinner، بطاقة هيكلية placeholder-glow، وإشعار Toast",
        quiz = LessonQuiz(
            question = "لماذا لا تعمل التلميحات (Tooltips) في Bootstrap 5 بمجرد كتابة data-bs-toggle=\"tooltip\" في HTML فقط؟",
            options = listOf(
                "لأنها اختيارية للأداء وتتطلب تهيئتها برمجياً عبر new bootstrap.Tooltip(el) في JavaScript",
                "لأنها تحتاج مكتبة jQuery لتعمل",
                "لأنها تعمل فقط داخل عناصر Modal",
                "لأنها أُزيلت من Bootstrap 5"
            ),
            correctIndex = 0,
            explanationAr = "الـ Tooltips والـ Popovers تتطلب تهيئة صريحة بـ JavaScript في Bootstrap 5 لتحسين الأداء العام."
        ),
        track = DiplomaTrack.BOOTSTRAP
    )
)
