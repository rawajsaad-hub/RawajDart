package com.example.data.curriculum

internal val bootstrapAdvancedLessonsPart2: List<DartLesson> = listOf(
    DartLesson(
        id = "bs_a5",
        levelId = LevelId.ADVANCED,
        orderInLevel = 5,
        title = "نظام CSS Grid وواجهة توليد الأدوات (CSS Grid & Utility API)",
        subtitle = "تفعيل \$enable-cssgrid، استخدام .grid و .g-col-* و --bs-gap، وتوليد أصناف مخصصة عبر Utility API في Sass",
        durationMinutes = 30,
        coreConcept = "بجانب شبكة Flexbox التقليدية، يوفر Bootstrap 5 نظام CSS Grid اختيارياً أكثر مرونة للتخطيطات ثنائية الأبعاد، إضافةً إلى Utility API في Sass التي تتيح لك توليد أصناف مساعدة مخصصة متجاوبة تلقائياً وفق نظام مشروعك.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تفعيل نظام CSS Grid في Bootstrap 5 (.grid و .g-col-*)",
                explanation = "عند تفعيل \$enable-cssgrid: true في Sass (وإيقاف \$enable-grid-classes إذا أردت تقليص الحجم)، يمكنك استخدام الحاوية .grid مع أعمدة .g-col-12 .g-col-md-6 .g-col-lg-4. ويتم التحكم بالفجوات والأعمدة مباشرة عبر متغيرات CSS مثل --bs-gap و --bs-columns و --bs-rows.",
                tip = "يدعم نظام .grid تمرير عدد الأعمدة المخصص لحظياً مثل style=\"--bs-columns: 5;\" دون تعديل Sass!"
            ),
            DeepDiveSection(
                title = "البدء المحدد والتداخل النظيف (.g-start-*)",
                explanation = "على عكس الإزاحات في Flexbox، يحدد الصنف .g-start-3 العمود الذي يبدأ منه العنصر بدقة داخل الشبكة (مثل وضع بطاقة تسجيل الدخول من العمود 4 بعرض 6 أعمدة عبر g-col-6 g-start-4) دون عناصر فارغة.",
                tip = "تذكّر أن متغير --bs-gap لا ينشئ هوامش سالبة، لذا لن يسبب أبداً شريط تمرير أفقي غير مرغوب فيه."
            ),
            DeepDiveSection(
                title = "توليد أدوات مخصصة عبر Utility API في Sass",
                explanation = "يُعرّف Bootstrap معظم أصنافه داخل خريطة \$utilities في Sass. باستخدام map-merge يمكنك إضافة أداة جديدة مثل cursor أو letter-spacing مع تفعيل responsive: true فيولّد Sass تلقائياً أصنافاً لكل نقاط التوقف (sm, md, lg, xl, xxl)!",
                tip = "يمكنك أيضاً تعطيل أدوات لا تستخدمها في مشروعك بتعيين قيمتها إلى null في \$utilities لتصغير حجم CSS."
            ),
            DeepDiveSection(
                title = "إضافة حالات التفاعل (state: hover focus) لأدواتك المخصصة",
                explanation = "تدعم خريطة Utility API المفتاح state: hover focus لتوليد أصناف مثل opacity-100-hover أو shadow-lg-hover تلقائياً، مما يمنحك حركات تفاعلية خفيفة دون كتابة قواعد CSS متكررة.",
                tip = "التزم بتسمية واضحة وقصيرة للأدوات المخصصة حتى يفهمها كل أعضاء الفريق فوراً."
            )
        ),
        codeExample = """
<!-- مثال CSS Grid في Bootstrap 5 -->
<div class="grid text-center" style="--bs-gap: 1rem;">
  <div class="g-col-12 g-col-md-6 g-col-lg-4 p-3 bg-body-tertiary border rounded-3">البطاقة 1</div>
  <div class="g-col-12 g-col-md-6 g-col-lg-4 p-3 bg-body-tertiary border rounded-3">البطاقة 2</div>
  <div class="g-col-12 g-col-md-12 g-col-lg-4 p-3 bg-body-tertiary border rounded-3">البطاقة 3</div>
</div>

<!-- تعريف أداة مخصصة عبر Bootstrap Utility API في Sass -->
<style>
/*
${'$'}utilities: map-merge(
  ${'$'}utilities,
  (
    "cursor": (
      property: cursor,
      class: cursor,
      responsive: true,
      values: auto pointer grab not-allowed,
    )
  )
);
*/
</style>
        """.trimIndent(),
        expectedOutput = "تخطيط CSS Grid متجاوب بـ .grid و .g-col-* مع تعريف أداة cursor مخصصة عبر Utility API",
        quiz = LessonQuiz(
            question = "ما المتغير الذي يُفعّل نظام CSS Grid (.grid و .g-col-*) في ملفات Sass الخاصة بـ Bootstrap 5؟",
            options = listOf(
                "\$enable-cssgrid: true",
                "\$use-flexbox-grid: false",
                "\$grid-mode: css2",
                "\$enable-table-grid: true"
            ),
            correctIndex = 0,
            explanationAr = "نظام CSS Grid اختياري في Bootstrap 5 ويُفعّل بتعيين \$enable-cssgrid: true قبل استيراد Bootstrap Sass."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_a6",
        levelId = LevelId.ADVANCED,
        orderInLevel = 6,
        title = "هندسة لوحات التحكم المتجاوبة (Responsive Dashboard Architecture)",
        subtitle = "دمج شريط جانبي offcanvas-lg مع ترويسة sticky-top وبطاقات KPI متجاوبة وجداول بيانات مرنة",
        durationMinutes = 30,
        coreConcept = "بناء لوحة تحكم احترافية بـ Bootstrap 5 يجمع كل ما تعلّمته في هيكل معماري واحد: قائمة جانبية ثابتة على الحاسوب تتحول تلقائياً إلى Offcanvas منزلق على الهواتف، وشريط علوي ثابت، وشبكة بطاقات مؤشرات أداء (KPIs)، وجدول بيانات متجاوب.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "نمط الشريط الجانبي الهجين (.offcanvas-lg)",
                explanation = "استخدم <aside class=\"offcanvas-lg offcanvas-start border-end bg-body-tertiary\"> بعرض ثابت (مثلاً 260px على الشاشات lg فأعلى) داخل حاوية رئيسية d-lg-flex min-vh-100. هكذا يظهر كشريط جانبي دائم على الحاسوب، وينطوي تلقائياً خلف زر قائمة على الهواتف دون تكرار كود الروابط مرتين!",
                tip = "ضع flex-grow-1 min-w-0 على العنصر <main> بجانب الشريط الجانبي؛ الخاصية min-w-0 ضرورية لمنع الجداول الطويلة من دفع المحتوى خارج الشاشة."
            ),
            DeepDiveSection(
                title = "بطاقات مؤشرات الأداء (KPI Cards) بالشبكة المتماثلة",
                explanation = "رتّب بطاقات الإحصاءات الأربع داخل row row-cols-1 row-cols-sm-2 row-cols-xl-4 g-3، واجعل كل بطاقة تحمل h-100 مع أيقونة دائرية ناعمة (bg-primary-subtle text-primary) ورقم بارز fs-3 fw-bold ونسبة نمو بشارة subtle.",
                tip = "استخدم أرقاماً متساوية العرض (font-variant-numeric: tabular-nums) في الإحصاءات والجداول لمحاذاة الأرقام بدقة."
            ),
            DeepDiveSection(
                title = "ترويسة اللوحة وشريط البحث والإجراءات السريعة",
                explanation = "اجعل الشريط العلوي <header class=\"navbar sticky-top bg-body border-bottom px-3\"> يحتوي زر فتح القائمة d-lg-none على الهواتف، وحقل بحث مرن، ومفتاح الوضع الليلي، وقائمة حساب المستخدم بـ dropdown-menu-end.",
                tip = "لا تزدحم الترويسة على الهواتف؛ انقل الأزرار الثانوية إلى قائمة منسدلة أو داخل الشريط الجانبي."
            ),
            DeepDiveSection(
                title = "تنظيم أقسام البيانات: جدول + بطاقة نشاط حديث",
                explanation = "أسفل بطاقات الـ KPI قسّم الصف إلى col-12 col-xl-8 للجدول الرئيسي المتجاوب (.table-responsive) و col-12 col-xl-4 لقائمة النشاط الحديث (.list-group-flush)، فيحصل المدير على نظرة شاملة متوازنة على الحاسوب وتدفق عمودي سلس على الجوال.",
                tip = "أضف حالة فارغة (Empty State) واضحة مع زر إجراء عندما لا توجد بيانات مطابقة للبحث."
            )
        ),
        codeExample = """
<div class="d-lg-flex min-vh-100 bg-body-tertiary">
  <aside class="offcanvas-lg offcanvas-start bg-body border-end p-3" id="dashSidebar" style="width: 260px;">
    <div class="offcanvas-header d-lg-none">
      <h5 class="offcanvas-title fw-bold">لوحة رواج</h5>
      <button type="button" class="btn-close" data-bs-dismiss="offcanvas" data-bs-target="#dashSidebar"></button>
    </div>
    <nav class="nav nav-pills flex-column gap-1">
      <a class="nav-link active" href="#">نظرة عامة</a>
      <a class="nav-link text-body" href="#">الطلاب المسجلون</a>
      <a class="nav-link text-body" href="#">مراجعة المشاريع</a>
    </nav>
  </aside>

  <div class="flex-grow-1 min-w-0 d-flex flex-column">
    <header class="navbar sticky-top bg-body border-bottom px-3">
      <button class="btn btn-outline-secondary d-lg-none" data-bs-toggle="offcanvas" data-bs-target="#dashSidebar">القائمة</button>
      <span class="fw-bold">لوحة تحكم الأكاديمية</span>
      <span class="badge text-bg-primary rounded-pill">مباشر</span>
    </header>
    <main class="container-fluid p-4">
      <div class="row row-cols-1 row-cols-sm-2 row-cols-xl-4 g-3">
        <div class="col"><div class="card h-100 border-0 shadow-sm p-3"><div class="text-body-secondary small">الطلاب</div><div class="fs-3 fw-bold">1,240</div></div></div>
        <div class="col"><div class="card h-100 border-0 shadow-sm p-3"><div class="text-body-secondary small">المشاريع</div><div class="fs-3 fw-bold">318</div></div></div>
      </div>
    </main>
  </div>
</div>
        """.trimIndent(),
        expectedOutput = "هيكل لوحة تحكم متجاوبة بشريط جانبي هجين offcanvas-lg وترويسة ثابتة وشبكة بطاقات KPI",
        quiz = LessonQuiz(
            question = "لماذا يُعد إضافة الصنف min-w-0 على الحاوية الرئيسية flex-grow-1 بجانب الشريط الجانبي خطوة مهمة؟",
            options = listOf(
                "لمنع العناصر العريضة مثل الجداول المتجاوبة من تمديد الحاوية خارج حدود الشاشة داخل Flexbox",
                "لجعل عرض الصفحة صفراً على الهواتف",
                "لتعطيل التمرير الرأسي في الصفحة",
                "لإخفاء الشريط الجانبي تلقائياً"
            ),
            correctIndex = 0,
            explanationAr = "افتراضياً يحمل عنصر Flexbox قيمة min-width: auto؛ تعيين min-w-0 يسمح له بالانكماش وتمكين التمرير الداخلي في .table-responsive."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_a7",
        levelId = LevelId.ADVANCED,
        orderInLevel = 7,
        title = "الوصولية الشاملة ودعم RTL المتقدم (Accessibility & Deep RTL)",
        subtitle = "سمات ARIA، visually-hidden-focusable، روابط تخطي المحتوى، RTLCSS، وعكس الأيقونات الاتجاهية",
        durationMinutes = 25,
        coreConcept = "بناء واجهة عربية احترافية يتجاوز مجرد إضافة dir=\"rtl\"؛ فهو يشمل ضمان وصول جميع المستخدمين عبر لوحة المفاتيح وقارئات الشاشة (WCAG 2.1)، وتوليد ملفات RTL تلقائياً عبر RTLCSS، وضبط الأيقونات الاتجاهية وتنسيق الأرقام.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "روابط تخطي التنقل و .visually-hidden-focusable",
                explanation = "يُخفي الصنف .visually-hidden النص بصرياً مع إبقائه مقروءاً لقارئات الشاشة. أما .visually-hidden-focusable فيُظهر الرابط فور التركيز عليه بزر Tab، وهو مثالي لرابط «انتقل إلى المحتوى الرئيسي» في أعلى كل صفحة.",
                tip = "لا تستبدل العناصر التفاعلية مثل <button> بوسم <div> مع onclick؛ فوسم <button> يوفر دعم Enter و Space و Tab مجاناً."
            ),
            DeepDiveSection(
                title = "إدارة التباين والحركة المخفضة (prefers-reduced-motion)",
                explanation = "يُعطّل Bootstrap 5 تلقائياً أغلب الانتقالات والحركات (مثل انزلاق Carousel و Modal) إذا فعّل المستخدم خيار «تقليل الحركة» في نظام التشغيل. كما يجب التأكد من أن النصوص فوق الأزرار والشارات المخصصة تحقق نسبة تباين ≥ 4.5:1.",
                tip = "عند تخصيص ألوانك في Sass تعتمد دالة color-contrast() في Bootstrap على حساب أفضل لون نص تلقائياً فوق كل لون خلفية."
            ),
            DeepDiveSection(
                title = "بناء نسخة RTL مخصصة عبر أداة RTLCSS",
                explanation = "إذا خصصت Bootstrap عبر Sass، فإن تجميعه ينتج ملف LTR افتراضياً. لتوليد نسخة عربية مطابقة تماماً لتخصيصاتك، نمرّر الملف الناتج عبر أداة RTLCSS (عبر npm script) فتقلب الخصائص الفيزيائية والاتجاهات تلقائياً مع دعم توجيهات /* rtl:ignore */ للأجزاء التي يجب أن تبقى LTR (مثل كتل الكود).",
                tip = "ضع dir=\"ltr\" على وسوم <pre> و <code> وأرقام الهواتف داخل الصفحات العربية حتى تُقرأ بشكل سليم غير معكوس."
            ),
            DeepDiveSection(
                title = "التعامل الصحيح مع الأيقونات الاتجاهية في العربية",
                explanation = "أيقونات الأسهم (التالي/السابق) والعودة يجب أن تنعكس في العربية مقارنة بالإنجليزية، بينما لا تُعكس أيقونات الساعة أو علامة الصح أو شعار العلامة التجارية. استخدم قاعدة [dir=\"rtl\"] .icon-flip { transform: scaleX(-1); } بانتقائية ذكية.",
                tip = "اختبر صفحتك العربية بالكامل باستخدام مفتاح Tab و Shift+Tab فقط للتحقق من وضوح حلقة التركيز ومنطقية التسلسل."
            )
        ),
        codeExample = """
<a class="visually-hidden-focusable btn btn-primary position-absolute top-0 start-0 m-2 z-3" href="#mainContent">
  تخطي إلى المحتوى الرئيسي
</a>

<main id="mainContent" class="container py-4">
  <h1 class="h4 fw-bold mb-3">مثال الوصولية و RTL المتقدم</h1>
  <p class="text-body-secondary">
    كود برمجي محافظ على اتجاهه الصحيح داخل صفحة عربية:
  </p>
  <pre dir="ltr" class="p-3 rounded-3 bg-dark text-light text-start"><code>const modal = bootstrap.Modal.getOrCreateInstance('#demo');</code></pre>
  <button type="button" class="btn btn-outline-primary focus-ring" aria-label="الانتقال إلى الدرس التالي">
    الدرس التالي
  </button>
</main>
        """.trimIndent(),
        expectedOutput = "رابط تخطي يظهر عند التركيز بـ Tab، وكتلة كود dir=\"ltr\" متسقة داخل صفحة عربية مع زر بـ focus-ring",
        quiz = LessonQuiz(
            question = "ما الفرق بين الصنف .visually-hidden والصنف .visually-hidden-focusable في Bootstrap 5؟",
            options = listOf(
                "visually-hidden-focusable يُخفي العنصر بصرياً ثم يُظهره تلقائياً عند التركيز عليه بلوحة المفاتيح (Tab)",
                "visually-hidden يخفي العنصر عن قارئات الشاشة أيضاً",
                "visually-hidden-focusable يعمل على الصور فقط",
                "كلاهما يطابق تماماً d-none"
            ),
            correctIndex = 0,
            explanationAr = "visually-hidden-focusable مثالي لروابط «تخطي إلى المحتوى» حيث يبقى مخفياً حتى يضغط المستخدم Tab."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_a8",
        levelId = LevelId.ADVANCED,
        orderInLevel = 8,
        title = "تحسين الأداء والبناء الإنتاجي المعياري (Performance & Tree-Shaking)",
        subtitle = "الاستيراد الجزئي في Sass و ES Modules، تقليص الحجم بـ PurgeCSS، تحميل Bootstrap Icons، ومؤشرات Lighthouse",
        durationMinutes = 30,
        coreConcept = "استيراد ملف Bootstrap الكامل في مشروع إنتاجي يضيف عشرات الكيلوبايتات من مكونات قد لا تستخدمها. عبر الاستيراد الجزئي في Sass و ES Modules (Tree-Shaking) يمكنك خفض حجم الحزمة بنسبة تتجاوز 65% وتحقيق درجات Lighthouse فوق 95.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الاستيراد الجزئي لملفات Sass (Modular SCSS)",
                explanation = "بدلاً من @import \"bootstrap/scss/bootstrap\";، استورد الأساسيات الإلزامية فقط (functions, variables, maps, mixins, root, reboot) ثم اختر المكونات التي يستخدمها تطبيقك فعلياً (مثل grid, buttons, card, modal, navbar, utilities/api). هكذا تحذف Accordion و Carousel وغيرها إذا لم تستخدمها.",
                tip = "في ملف Sass المعياري تذكّر أن @import \"bootstrap/scss/utilities/api\"; يجب أن يأتي في النهاية دائماً لتوليد أصناف الأدوات."
            ),
            DeepDiveSection(
                title = "Tree-Shaking لملفات JavaScript عبر ES Modules",
                explanation = "بدلاً من تحميل كامل bootstrap.bundle.min.js إذا كنت تحتاج Modal و Dropdown فقط، استورد الصنفين مباشرة في Vite أو Webpack عبر import Modal from 'bootstrap/js/dist/modal'; فتُزال بقية المكونات تلقائياً عند البناء.",
                tip = "استخدم defer على وسم <script> عند التحميل عبر CDN حتى لا يعيق JavaScript رسم الصفحة الأولي (FCP)."
            ),
            DeepDiveSection(
                title = "دمج Bootstrap Icons بكفاءة دون تحميل 2000 أيقونة",
                explanation = "بدلاً من تحميل ملف خط Bootstrap Icons الكامل (المئات من الكيلوبايتات) لاستخدام 10 أيقونات فقط، أدرج الأيقونات المستخدمة كـ Inline SVG أو عبر SVG Sprite، مما يلغي طلبات الشبكة الإضافية ويسمح بتلوينها بـ currentColor.",
                tip = "أضف aria-hidden=\"true\" على الأيقونات الزخرفية بجانب النص، واضبط أبعادها بـ width=\"1em\" height=\"1em\" لتتناسب مع حجم الخط."
            ),
            DeepDiveSection(
                title = "قائمة فحص الإطلاق الإنتاجي ومؤشرات Core Web Vitals",
                explanation = "قبل النشر: فعّل ضغط Brotli/Gzip، استخدم PurgeCSS مع قائمة حماية (safelist) للأصناف المضافة ديناميكياً مثل show و collapsing و was-validated، حدّد أبعاد الصور أو استخدم .ratio لمنع CLS، واختبر الموقع بـ Lighthouse على محاكاة جوال 4G.",
                tip = "احذر مع PurgeCSS من حذف أصناف Bootstrap الديناميكية (مثل fade, show, modal-backdrop, active) — أضفها دائماً في safelist!"
            )
        ),
        codeExample = """
// 1) استيراد جزئي في ملف main.scss لتقليل حجم CSS الإنتاجي
@import "bootstrap/scss/functions";
${'$'}primary: #551465;
@import "bootstrap/scss/variables";
@import "bootstrap/scss/variables-dark";
@import "bootstrap/scss/maps";
@import "bootstrap/scss/mixins";
@import "bootstrap/scss/root";
@import "bootstrap/scss/reboot";
@import "bootstrap/scss/containers";
@import "bootstrap/scss/grid";
@import "bootstrap/scss/buttons";
@import "bootstrap/scss/card";
@import "bootstrap/scss/modal";
@import "bootstrap/scss/utilities";
@import "bootstrap/scss/utilities/api";

// 2) Tree-Shaking في app.js (استيراد المكونات المستخدمة فقط)
// import Modal from 'bootstrap/js/dist/modal';
// import Toast from 'bootstrap/js/dist/toast';
        """.trimIndent(),
        expectedOutput = "بنية استيراد جزئي معيارية لـ Sass و ES Modules تقلّص حجم حزمة Bootstrap 5 للإنتاج",
        quiz = LessonQuiz(
            question = "ما الإجراء الأهم عند استخدام PurgeCSS مع مشروع مبني بـ Bootstrap 5؟",
            options = listOf(
                "إضافة الأصناف المضافة ديناميكياً عبر JS (مثل show و fade و modal-backdrop و was-validated) إلى safelist",
                "حذف ملف bootstrap.rtl.min.css تماماً",
                "استيراد jQuery لتعويض الأصناف المحذوفة",
                "إزالة جميع نقاط التوقف المتجاوبة"
            ),
            correctIndex = 0,
            explanationAr = "لأن PurgeCSS يفحص الملفات الساكنة فقط، يجب حماية الأصناف التي يضيفها Bootstrap JS وقت التشغيل داخل safelist."
        ),
        track = DiplomaTrack.BOOTSTRAP
    )
)
