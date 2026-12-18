package com.example.data.curriculum

internal val bootstrapAdvancedLessonsPart1: List<DartLesson> = listOf(
    DartLesson(
        id = "bs_a1",
        levelId = LevelId.ADVANCED,
        orderInLevel = 1,
        title = "تخصيص الهوية البصرية عبر متغيرات CSS و Sass (Theming & Sass)",
        subtitle = "تعديل --bs-primary و --bs-border-radius، وتخصيص متغيرات Sass قبل الاستيراد وخرائط \$theme-colors",
        durationMinutes = 30,
        coreConcept = "لا يجب أن تبدو مواقع Bootstrap متشابهة! يمنحك Bootstrap 5 مستويين قويين للتخصيص: التخصيص الفوري في وقت التشغيل عبر متغيرات CSS (--bs-*), والتخصيص العميق وقت البناء عبر متغيرات Sass وخرائط الألوان (\$theme-colors).",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "التخصيص السريع بمتغيرات CSS على :root أو على مكوّن محدد",
                explanation = "يُعرّف Bootstrap مئات المتغيرات مثل --bs-primary و --bs-primary-rgb و --bs-body-font-family و --bs-border-radius. تغيير --bs-primary-rgb (مثلاً 85, 20, 101) ضروري بجانب --bs-primary حتى تعمل الشفافيات مثل bg-primary bg-opacity-10 وحلقات التركيز بلون هويتك تماماً.",
                tip = "يمكنك تخصيص بطاقة واحدة أو زر واحد دون المساس ببقية الموقع عبر إعادة تعريف متغيرات المكوّن مثل --bs-btn-bg و --bs-card-border-radius داخل صنف مخصص."
            ),
            DeepDiveSection(
                title = "ترتيب الاستيراد الذهبي في Sass (Variable Overrides)",
                explanation = "تستخدم كل متغيرات Bootstrap في Sass علامة !default؛ لذلك لكي يأخذ تخصيصك الأسبقية يجب كتابة متغيراتك (مثل \$primary: #551465; و \$border-radius: 1rem;) أولاً، ثم استيراد bootstrap/scss/bootstrap أو استيراد الملفات الجزئية (functions ثم variables ثم maps ثم mixins ثم المكونات).",
                tip = "استخدم دائماً @import \"bootstrap/scss/functions\"; أولاً إذا أردت تعديل خرائط مثل \$theme-colors باستخدام map-merge."
            ),
            DeepDiveSection(
                title = "توسيع خريطة \$theme-colors بألوان العلامة التجارية",
                explanation = "عند إضافة لون مخصص مثل \"brand-gold\": #D99B00 إلى خريطة \$theme-colors عبر map-merge، يقوم Sass تلقائياً بتوليد كل الأصناف المرتبطة به: .btn-brand-gold و .bg-brand-gold و .text-brand-gold و .alert-brand-gold و .badge-brand-gold!",
                tip = "يمكنك أيضاً حذف الألوان غير المستخدمة عبر map-remove لتقليص حجم ملف CSS النهائي."
            ),
            DeepDiveSection(
                title = "تفعيل خيارات Sass الإضافية مثل الظلال والتدرجات",
                explanation = "يضم Bootstrap مفاتيح منطقية في Sass مثل \$enable-shadows: true و \$enable-gradients: true و \$enable-negative-margins: true و \$enable-cssgrid: true؛ وتفعيلها يمنح تصميمك شخصية بصرية مميزة من سطر واحد.",
                tip = "احفظ ملف _variables-custom.scss منفصلاً ومنظماً ليكون المصدر الوحيد لهوية التصميم (Design Tokens) في مشروعك."
            )
        ),
        codeExample = """
/* 1) تخصيص فوري بمتغيرات CSS لهوية رواج البنفسجية */
:root {
  --bs-primary: #551465;
  --bs-primary-rgb: 85, 20, 101;
  --bs-border-radius: 0.85rem;
  --bs-body-font-family: "Cairo", system-ui, sans-serif;
}

.btn-rawaj {
  --bs-btn-color: #fff;
  --bs-btn-bg: #551465;
  --bs-btn-border-color: #551465;
  --bs-btn-hover-bg: #3D0849;
  --bs-btn-hover-border-color: #3D0849;
}

/* 2) تخصيص عميق عبر Sass قبل استيراد Bootstrap */
// ${'$'}primary: #551465;
// ${'$'}secondary: #D99B00;
// ${'$'}enable-shadows: true;
// @import "bootstrap/scss/bootstrap";
        """.trimIndent(),
        expectedOutput = "إعادة تعريف متغيرات الهوية البنفسجية لـ Bootstrap 5 عبر CSS Custom Properties و Sass",
        quiz = LessonQuiz(
            question = "لماذا نحتاج إلى تعديل المتغير --bs-primary-rgb بجانب --bs-primary عند تغيير اللون الأساسي عبر CSS؟",
            options = listOf(
                "لأن أدوات الشفافية مثل bg-opacity-* و border-opacity-* وحلقات التركيز تعتمد على قيم RGB المنفصلة",
                "لأن المتصفحات لا تدعم الألوان الست عشرية Hex",
                "لأن --bs-primary يعمل في الوضع الداكن فقط",
                "لتعطيل ألوان الأزرار تلقائياً"
            ),
            correctIndex = 0,
            explanationAr = "يستخدم Bootstrap 5 صيغة rgba(var(--bs-primary-rgb), var(--bs-bg-opacity)) لدعم التحكم الديناميكي بالشفافية."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_a2",
        levelId = LevelId.ADVANCED,
        orderInLevel = 2,
        title = "الوضع الليلي المتعدد والثيمات الديناميكية (Color Modes)",
        subtitle = "سمة data-bs-theme=\"dark\"، الثيمات الموضعية للمكونات، احترام prefers-color-scheme، والحفظ في localStorage",
        durationMinutes = 25,
        coreConcept = "أدخل Bootstrap 5.3 دعماً أصيلاً للوضع الليلي والثيمات المتعددة عبر السمة data-bs-theme التي يمكن تطبيقها على صفحة <html> بالكامل أو على قسم/بطاقة محددة فقط، مع تبديل لحظي سلس دون إعادة تحميل الصفحة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "آلية عمل data-bs-theme على مستوى الصفحة والمكوّن",
                explanation = "تعيين data-bs-theme=\"dark\" على وسم <html> يبدّل فوراً ألوان الخلفيات والنصوص والحدود والبطاقات والنماذج عبر متغيرات --bs-body-bg و --bs-body-color و --bs-border-color. كما يمكنك تطبيقها على <footer data-bs-theme=\"dark\"> فقط داخل صفحة فاتحة!",
                tip = "استبدل bg-white و text-dark بأصناف متكيفة مع الثيم مثل bg-body و bg-body-tertiary و text-body حتى لا تنكسر الألوان في الوضع الليلي."
            ),
            DeepDiveSection(
                title = "إنشاء ثيم مخصص ثالث مثل [data-bs-theme=\"royal\"]",
                explanation = "لا يقتصر نظام Color Modes على light و dark فقط! يمكنك تعريف محدد CSS باسم [data-bs-theme=\"royal\"] وتحديد متغيرات --bs-body-bg و --bs-body-color و --bs-tertiary-bg فيه، ثم تفعيله على أي قسم أو على الصفحة بأكملها.",
                tip = "تأكد دائماً من اختبار نسبة التباين (4.5:1 على الأقل للنصوص) في كل ثيم مخصص تنشئه."
            ),
            DeepDiveSection(
                title = "منع وميض الثيم الخاطئ (FOUC) واحترام تفضيل النظام",
                explanation = "عند تحميل الصفحة، اقرأ الثيم المحفوظ في localStorage (أو افحص window.matchMedia('(prefers-color-scheme: dark)').matches) واضبط document.documentElement.setAttribute('data-bs-theme', theme) عبر سكربت صغير في <head> قبل رسم الصفحة لمنع الوميض الأبيض المفاجئ.",
                tip = "دعم 3 خيارات (فاتح / داكن / تلقائي حسب النظام) هو المعيار الذهبي في تطبيقات الويب الحديثة."
            ),
            DeepDiveSection(
                title = "مواءمة الصور والأيقونات مع الوضع الداكن",
                explanation = "قد تبدو الشعارات الداكنة غير مرئية فوق خلفية ليلية؛ يمكنك التبديل بين شعارين أو تلطيف سطوع الصور في الوضع الداكن عبر [data-bs-theme=\"dark\"] img.soft-dark { filter: brightness(0.9); }.",
                tip = "تجنب استخدام ألوان hex ثابتة داخل inline style؛ اعتمد دائماً على var(--bs-body-bg) و var(--bs-emphasis-color)."
            )
        ),
        codeExample = """
<html lang="ar" dir="rtl" data-bs-theme="light">
<body>
  <div class="container py-4">
    <div class="p-4 rounded-4 bg-body-tertiary border d-flex justify-content-between align-items-center">
      <div>
        <h2 class="h5 fw-bold text-body mb-1">محوّل الثيم الديناميكي</h2>
        <p class="text-body-secondary mb-0">تتكيّف كل المكونات تلقائياً مع data-bs-theme.</p>
      </div>
      <button id="themeToggle" class="btn btn-primary" type="button">تبديل الوضع الليلي</button>
    </div>
  </div>

  <script>
    const root = document.documentElement;
    const saved = localStorage.getItem('rawaj-theme');
    const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
    root.setAttribute('data-bs-theme', saved || (prefersDark ? 'dark' : 'light'));

    document.getElementById('themeToggle').addEventListener('click', () => {
      const next = root.getAttribute('data-bs-theme') === 'dark' ? 'light' : 'dark';
      root.setAttribute('data-bs-theme', next);
      localStorage.setItem('rawaj-theme', next);
    });
  </script>
</body>
</html>
        """.trimIndent(),
        expectedOutput = "تبديل فوري بين الوضعين الفاتح والداكن مع احترام تفضيل النظام وحفظ الاختيار في localStorage",
        quiz = LessonQuiz(
            question = "أي الأصناف التالية يتكيّف تلقائياً مع الوضعين الفاتح والداكن عند تغيير data-bs-theme؟",
            options = listOf(
                "bg-body-tertiary مع text-body",
                "bg-white مع text-black",
                "bg-light-fixed مع text-dark-fixed",
                "style=\"background: #ffffff; color: #000;\""
            ),
            correctIndex = 0,
            explanationAr = "أصناف bg-body و bg-body-tertiary و text-body تقرأ متغيرات الثيم النشط وتتبدل تلقائياً مع data-bs-theme."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_a3",
        levelId = LevelId.ADVANCED,
        orderInLevel = 3,
        title = "واجهة JavaScript البرمجية وأحداث المكونات (Bootstrap 5 JS API)",
        subtitle = "getOrCreateInstance، التحكم البرمجي بـ Modal/Offcanvas/Toast/Tab، وأحداث show.bs.* و hidden.bs.*",
        durationMinutes = 30,
        coreConcept = "خلف سمات data-bs-* البسيطة يمتلك Bootstrap 5 واجهة JavaScript كائنية نظيفة بدون jQuery تمنحك سيطرة كاملة لفتح وإغلاق المكونات برمجياً بعد استجابات API، والاستماع لدورة حياة كل مكوّن وتنظيفه من الذاكرة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "النمط الصحيح: getOrCreateInstance بدلاً من تكرار new",
                explanation = "عند استدعاء new bootstrap.Modal(el) عدة مرات قد تتعارض الحالات؛ لذلك وفّر Bootstrap 5 الدالة الساكنة bootstrap.Modal.getOrCreateInstance(el, options) (ومثلها لـ Toast و Offcanvas و Collapse و Tab) التي تُعيد المثيل الحالي إن وُجد أو تنشئ واحداً جديداً بأمان.",
                tip = "للتحقق من وجود مثيل دون إنشائه استخدم getInstance(el) التي تعيد null إذا لم يُهيَّأ العنصر بعد."
            ),
            DeepDiveSection(
                title = "دورة حياة الأحداث: show/shown و hide/hidden",
                explanation = "تُطلق معظم المكونات 4 أحداث قياسية: show.bs.modal (قبل بدء الفتح — يمكن إلغاؤه بـ event.preventDefault())، و shown.bs.modal (بعد اكتمال الحركة — مثالي لنقل التركيز لحقل بحث داخل النافذة)، ثم hide.bs.modal و hidden.bs.modal (بعد الإغلاق — مثالي لتفريغ النموذج).",
                tip = "استخدم event.relatedTarget داخل حدث show.bs.modal لمعرفة أي زر بالضبط قام بفتح النافذة وقراءة بياناته عبر data-bs-*!"
            ),
            DeepDiveSection(
                title = "تمرير البيانات الديناميكية لنافذة Modal واحدة",
                explanation = "بدلاً من إنشاء 50 نافذة Modal لجدول يضم 50 طالباً، نضع نافذة واحدة فقط ونمرر data-bs-student-name على كل زر حذف/تعديل، ثم نملأ عنوان ومحتوى النافذة ديناميكياً داخل مستمع show.bs.modal.",
                tip = "استخدم textContent (وليس innerHTML) عند حقن بيانات المستخدم داخل النافذة لحماية التطبيق من هجمات XSS."
            ),
            DeepDiveSection(
                title = "تنظيف الموارد بـ dispose() في تطبيقات الصفحة الواحدة (SPA)",
                explanation = "عند إزالة عنصر DOM يحمل Tooltip أو Modal ديناميكياً في React أو Vue أو تطبيقات SPA، استدعِ instance.dispose() لتحرير مستمعي الأحداث ومنع تسرب الذاكرة وبقاء التلميحات عالقة على الشاشة.",
                tip = "استفد من طرق التحكم البرمجية مثل tabTrigger.show() للانتقال تلقائياً إلى التبويب الذي يحتوي على خطأ تحقق."
            )
        ),
        codeExample = """
const modalEl = document.getElementById('detailsModal');
const modal = bootstrap.Modal.getOrCreateInstance(modalEl, { backdrop: 'static' });

// تعبئة بيانات النافذة ديناميكياً من الزر الذي فتحها
modalEl.addEventListener('show.bs.modal', (event) => {
  const triggerBtn = event.relatedTarget;
  const courseTitle = triggerBtn?.getAttribute('data-bs-course') || 'Bootstrap 5';
  modalEl.querySelector('.modal-title').textContent = `تفاصيل ${'$'}{courseTitle}`;
});

// نقل التركيز لحقل البحث فور اكتمال فتح النافذة
modalEl.addEventListener('shown.bs.modal', () => {
  modalEl.querySelector('input[type="search"]')?.focus();
});

// عرض إشعار Toast برمجياً بعد نجاح عملية API
function notifySuccess(message) {
  const toastEl = document.getElementById('saveToast');
  toastEl.querySelector('.toast-body').textContent = message;
  bootstrap.Toast.getOrCreateInstance(toastEl, { delay: 3000 }).show();
}
        """.trimIndent(),
        expectedOutput = "تحكم برمجي متكامل في Modal و Toast عبر getOrCreateInstance مع قراءة relatedTarget ونقل التركيز",
        quiz = LessonQuiz(
            question = "ما الحدث الأنسب لنقل التركيز (.focus()) إلى حقل إدخال موجود داخل نافذة Modal بعد ظهورها تماماً؟",
            options = listOf(
                "shown.bs.modal",
                "show.bs.modal",
                "hide.bs.modal",
                "DOMContentLoaded"
            ),
            correctIndex = 0,
            explanationAr = "الحدث shown.bs.modal ينطلق بعد اكتمال انتقال CSS وظهور الحقل فعلياً، مما يضمن نجاح .focus()."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_a4",
        levelId = LevelId.ADVANCED,
        orderInLevel = 4,
        title = "أدوات التموضع والطبقات والظلال والتكديس (Position, Z-Index, Shadows & Stacks)",
        subtitle = "position-relative/absolute، translate-middle، z-0..3، shadow-sm/lg، object-fit، و vstack/hstack",
        durationMinutes = 25,
        coreConcept = "يمتلك Bootstrap 5 ترسانة دقيقة من الأدوات المساعدة (Utilities & Helpers) لبناء واجهات عصرية غنية بالتفاصيل: شارات متموضعة فوق الصور، أشرطة عائمة بطبقات z-index منضبطة، ظلال متدرجة، ومكدسات vstack/hstack سريعة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "التموضع الدقيق (Position) وتوسيط الزوايا بـ translate-middle",
                explanation = "تُحدّد position-relative المرجع الأب، ثم تُثبّت position-absolute العنصر الابن عند top-0 أو top-50 أو top-100 مع start-0 أو start-50 أو start-100. وإضافة translate-middle تُمركِز العنصر تماماً حول تلك النقطة (مثلاً نقطة حمراء فوق الزاوية أو مؤشر خطوة فوق خط زمني).",
                tip = "استخدم translate-middle-x أو translate-middle-y للتوسيط على محور واحد فقط دون التأثير على الآخر."
            ),
            DeepDiveSection(
                title = "مقياس الطبقات (z-n1 إلى z-3) والظلال والحدود",
                explanation = "توفر أصناف z-n1 و z-0 و z-1 و z-2 و z-3 تحكماً نظيفاً في التراكم دون أرقام عشوائية مثل z-index: 99999. وتمنحك shadow-none و shadow-sm و shadow و shadow-lg عمقاً بصرياً متناسقاً، مع border-opacity-* و rounded-top-4 و rounded-pill.",
                tip = "أضف focus-ring على العناصر التفاعلية المخصصة لمنحها حلقة تركيز واضحة ومتسقة مع بقية مكونات Bootstrap."
            ),
            DeepDiveSection(
                title = "التحكم بقص الصور والفيديو (object-fit-*) والتفاعلات",
                explanation = "تُطبّق أصناف object-fit-cover و object-fit-contain و object-fit-scale مباشرة على الصور والفيديو داخل البطاقات ذات الارتفاع الثابت لمنع التمطط، بينما تضبط user-select-none و pe-none التحديد واستقبال النقرات.",
                tip = "ادمج icon-link و icon-link-hover لتحريك أيقونة السهم بجانب الرابط برشاقة عند مرور المؤشر."
            ),
            DeepDiveSection(
                title = "مساعدات التكديس السريع .vstack و .hstack مع .vr",
                explanation = "يُرتّب .vstack العناصر رأسياً بكامل العرض مع gap-*، بينما يرتبها .hstack أفقياً ومتمركزة عمودياً مع فاصل عمودي أنيق <div class=\"vr\"></div> بين الأزرار أو الإحصاءات دون كتابة أي سطر CSS.",
                tip = "استخدم .hstack مع .vr لشريط إحصاءات سريع (عدد الدروس | المشاريع | الاختبارات) في ترويسة الملف الشخصي."
            )
        ),
        codeExample = """
<div class="container py-4">
  <div class="card border-0 shadow rounded-4 overflow-hidden" style="max-width: 24rem;">
    <div class="position-relative">
      <img src="cover.jpg" class="w-100 object-fit-cover" style="height: 170px;" alt="غلاف مشروع الويب">
      <span class="position-absolute top-0 start-0 m-3 badge rounded-pill text-bg-dark bg-opacity-75 z-1">
        مشروع متقدم
      </span>
    </div>
    <div class="card-body vstack gap-3">
      <h3 class="h6 fw-bold mb-0">بناء واجهة متجر متجاوب بـ Bootstrap 5</h3>
      <div class="hstack gap-3 small text-body-secondary">
        <span>24 درساً</span>
        <div class="vr"></div>
        <span>4 مشاريع</span>
        <div class="vr"></div>
        <span class="ms-auto fw-bold text-primary">مجاني</span>
      </div>
    </div>
  </div>
</div>
        """.trimIndent(),
        expectedOutput = "بطاقة عصرية بصورة مقصوصة بـ object-fit-cover وشارة متموضعة فوقها ومكدس vstack/hstack بفاصل vr",
        quiz = LessonQuiz(
            question = "ما الوظيفة المدمجة للصنف .hstack مع العنصر <div class=\"vr\"></div> في Bootstrap 5؟",
            options = listOf(
                "ترتيب العناصر أفقياً بمحاذاة رأسية متمركزة مع خط فاصل عمودي أنيق بينها",
                "إنشاء جدول بيانات متجاوب تلقائياً",
                "تحويل العناصر إلى نافذة منبثقة",
                "إخفاء العناصر على الشاشات الصغيرة فقط"
            ),
            correctIndex = 0,
            explanationAr = "hstack هو مساعد Flexbox أفقي متمركز رأسياً، و vr يرسم فاصلاً عمودياً متناسقاً مع حدود الثيم."
        ),
        track = DiplomaTrack.BOOTSTRAP
    )
)
