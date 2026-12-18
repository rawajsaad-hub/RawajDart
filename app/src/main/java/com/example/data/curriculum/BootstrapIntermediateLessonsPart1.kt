package com.example.data.curriculum

internal val bootstrapIntermediateLessonsPart1: List<DartLesson> = listOf(
    DartLesson(
        id = "bs_i1",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 1,
        title = "أشرطة التنقل المتجاوبة الاحترافية (Responsive Navbar)",
        subtitle = "navbar-expand-lg، زر القائمة navbar-toggler، الدمج مع البحث والقوائم المنسدلة، و sticky-top",
        durationMinutes = 25,
        coreConcept = "يوفّر مكون Navbar في Bootstrap 5 شريط تنقل متكاملاً يبدأ مطوياً خلف زر قائمة (Hamburger) على الهواتف ويتوسّع تلقائياً إلى شريط أفقي كامل عند نقطة التوقف التي تحددها (مثل navbar-expand-lg).",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تشريح Navbar ونقاط التوسع (navbar-expand-*)",
                explanation = "يتألف الشريط من <nav class=\"navbar navbar-expand-lg\"> وبداخله حاوية (.container)، وعلامة الهوية (.navbar-brand)، وزر الطي (.navbar-toggler مع data-bs-toggle=\"collapse\" و data-bs-target=\"#navId\")، ثم حاوية الروابط (.collapse navbar-collapse) التي تحمل نفس المعرّف id.",
                tip = "لا تنسَ تعيين data-bs-theme=\"dark\" على شريط التنقل ذي الخلفية الداكنة (مثل bg-dark أو bg-primary) لتصبح الروابط وأيقونة القائمة بيضاء تلقائياً."
            ),
            DeepDiveSection(
                title = "محاذاة الروابط في RTL باستخدام ms-auto و me-auto",
                explanation = "بفضل بناء Navbar على Flexbox، فإن إضافة me-auto على قائمة .navbar-nav تدفع نموذج البحث أو زر «تسجيل الدخول» إلى الطرف المقابل، بينما ms-auto تدفع قائمة الروابط نفسها نحو نهاية الشريط.",
                tip = "استخدم nav-link active مع aria-current=\"page\" لتمييز الصفحة الحالية بصرياً ولدى قارئات الشاشة."
            ),
            DeepDiveSection(
                title = "تثبيت الشريط أثناء التمرير: sticky-top مقابل fixed-top",
                explanation = "يُبقي sticky-top الشريط ملتصقاً بأعلى الشاشة أثناء التمرير دون أن يغطي المحتوى تحته، بينما يخرج fixed-top الشريط من تدفق الصفحة ويتطلب إضافة padding-top للـ <body> حتى لا يختبئ العنوان العلوي خلفه.",
                tip = "فضّل sticky-top مع shadow-sm في أغلب المواقع لأنها لا تحتاج حساب ارتفاع يدوي للـ body."
            ),
            DeepDiveSection(
                title = "تحويل قائمة الجوال إلى لوح جانبي (Offcanvas Navbar)",
                explanation = "لتجربة قريبة من التطبيقات الأصلية على الهواتف، يمكن استبدال .collapse بـ .offcanvas .offcanvas-end مع صنف navbar-expand-lg فتفتح القائمة كدرج جانبي انسيابي على الجوال وتظهر كروابط أفقية عادية على الحاسوب.",
                tip = "اختبر دائماً فتح وإغلاق شريط التنقل بعرض 360px للتأكد من عدم التفاف الشعار وزر القائمة لسطرين."
            )
        ),
        codeExample = """
<nav class="navbar navbar-expand-lg bg-primary sticky-top shadow-sm" data-bs-theme="dark">
  <div class="container">
    <a class="navbar-brand fw-bold" href="#">أكاديمية رواج</a>
    <button class="navbar-toggler" type="button" data-bs-toggle="collapse"
            data-bs-target="#mainNav" aria-controls="mainNav"
            aria-expanded="false" aria-label="تبديل القائمة">
      <span class="navbar-toggler-icon"></span>
    </button>
    <div class="collapse navbar-collapse" id="mainNav">
      <ul class="navbar-nav me-auto mb-2 mb-lg-0">
        <li class="nav-item"><a class="nav-link active" aria-current="page" href="#">الرئيسية</a></li>
        <li class="nav-item"><a class="nav-link" href="#tracks">المسارات</a></li>
        <li class="nav-item"><a class="nav-link" href="#projects">المشاريع</a></li>
      </ul>
      <form class="d-flex gap-2" role="search">
        <input class="form-control form-control-sm" type="search" placeholder="ابحث عن درس..." aria-label="بحث">
        <button class="btn btn-light btn-sm fw-bold" type="submit">بحث</button>
      </form>
    </div>
  </div>
</nav>
        """.trimIndent(),
        expectedOutput = "شريط تنقل متجاوب مثبت بالأعلى بخلفية أساسية داكنة يتوسع عند lg ويضم روابط ونموذج بحث",
        quiz = LessonQuiz(
            question = "لماذا نضيف data-bs-theme=\"dark\" على شريط تنقل يحمل الخلفية bg-primary أو bg-dark في Bootstrap 5.3؟",
            options = listOf(
                "لضبط لون الروابط وأيقونة زر القائمة تلقائياً باللون الفاتح المتباين مع الخلفية الداكنة",
                "لتعطيل زر القائمة على الهواتف",
                "لجعل الشريط مخفياً حتى يتم التمرير",
                "لتغيير اتجاه الصفحة من RTL إلى LTR"
            ),
            correctIndex = 0,
            explanationAr = "data-bs-theme=\"dark\" في Bootstrap 5.3 يضبط ألوان النصوص والروابط وأيقونة toggler لتكون واضحة على الخلفية الداكنة."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_i2",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 2,
        title = "النماذج الاحترافية وحقول الإدخال العائمة (Forms & Floating Labels)",
        subtitle = "form-control، form-select، مفاتيح form-switch، مجموعات الإدخال input-group، و form-floating",
        durationMinutes = 25,
        coreConcept = "يقدم Bootstrap 5 منظومة نماذج متطورة توحد مظهر حقول النص والقوائم المنسدلة وصناديق الاختيار عبر كل المتصفحات، مع مكونات عصرية مثل التسميات العائمة (Floating Labels) ومجموعات الإدخال المدمجة (Input Groups).",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "حقول الإدخال القياسية .form-control و .form-select",
                explanation = "يُنسّق الصنف .form-control حقول النص والبريد وكلمة المرور و textarea بعرض 100% وحلقة تركيز ناعمة (focus ring). وللقوائم المنسدلة <select> نستخدم .form-select، مع إمكانية التصغير والتكبير عبر -sm و -lg وربط كل حقل بـ <label class=\"form-label\" for=\"...\">.",
                tip = "استخدم .form-text أسفل الحقل لعرض إرشادات مساعدة (مثل شروط كلمة المرور) واربطها بالحقل عبر aria-describedby."
            ),
            DeepDiveSection(
                title = "التسميات العائمة (.form-floating)",
                explanation = "تُظهر التسمية داخل الحقل كعنصر نائب، ثم ترتفع وتصغر بسلاسة عند التركيز أو الكتابة. الشرط الأساسي لعملها هو وضع <input> أولاً مع سمة placeholder غير فارغة ثم <label> بعدها مباشرة داخل <div class=\"form-floating\">.",
                tip = "احرص دائماً على كتابة placeholder حتى لو لم يظهر بصرياً، لأن Bootstrap يعتمد على المحدد :placeholder-shown لتحريك التسمية."
            ),
            DeepDiveSection(
                title = "مجموعات الإدخال (.input-group) للأيقونات والعملات والأزرار",
                explanation = "تسمح .input-group بدمج نص ثابت (.input-group-text مثل @ أو ر.س) أو زر مباشر على أحد طرفي الحقل في قطعة بصرية متصلة، مع دعم أحجام input-group-sm و input-group-lg.",
                tip = "تجنب وضع أكثر من حقلين داخل input-group واحدة على الهواتف الضيقة حتى لا تنضغط مساحة الكتابة."
            ),
            DeepDiveSection(
                title = "صناديق الاختيار والراديو ومفاتيح التبديل (.form-switch)",
                explanation = "يُستخدم الغلاف .form-check مع .form-check-input و .form-check-label لخيارات checkbox و radio، وبإضافة الصنف .form-switch إلى الغلاف يتحول checkbox فوراً إلى مفتاح تشغيل أنيق (Toggle Switch) مع role=\"switch\".",
                tip = "لترتيب الخيارات أفقياً في سطر واحد أضف .form-check-inline، ولنطاقات الأرقام استخدم .form-range."
            )
        ),
        codeExample = """
<form class="card p-4 shadow-sm rounded-4" style="max-width: 32rem;">
  <h2 class="h5 fw-bold mb-3">التسجيل في كبينة الويب</h2>

  <div class="form-floating mb-3">
    <input type="text" class="form-control" id="studentName" placeholder="الاسم الكامل">
    <label for="studentName">الاسم الكامل</label>
  </div>

  <div class="input-group mb-3">
    <span class="input-group-text">@</span>
    <input type="text" class="form-control" placeholder="اسم المستخدم" aria-label="اسم المستخدم">
  </div>

  <div class="mb-3">
    <label for="trackSelect" class="form-label">اختر المسار المفضل</label>
    <select id="trackSelect" class="form-select">
      <option selected>Bootstrap 5</option>
      <option>HTML5 & CSS3</option>
      <option>JavaScript ES6+</option>
    </select>
  </div>

  <div class="form-check form-switch mb-3">
    <input class="form-check-input" type="checkbox" role="switch" id="notifySwitch" checked>
    <label class="form-check-label" for="notifySwitch">تفعيل تنبيهات الدروس اليومية</label>
  </div>

  <button type="submit" class="btn btn-primary w-100">إنشاء الحساب</button>
</form>
        """.trimIndent(),
        expectedOutput = "نموذج تسجيل متكامل يحتوي حقل floating ومجموعة إدخال input-group وقائمة select ومفتاح switch",
        quiz = LessonQuiz(
            question = "ما الترتيب الصحيح للعناصر داخل .form-floating لكي ترتفع التسمية بشكل سليم؟",
            options = listOf(
                "وضع <input> (مع سمة placeholder) أولاً ثم <label> بعده مباشرة",
                "وضع <label> أولاً ثم <input> بدون placeholder",
                "وضع <label> خارج حاوية .form-floating",
                "استخدام <span> بدلاً من <label>"
            ),
            correctIndex = 0,
            explanationAr = "يعتمد Bootstrap 5 على محدد الأخ المجاور (:placeholder-shown ~ label)، لذا يجب أن يسبق الحقل التسمية ويحمل placeholder."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_i3",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 3,
        title = "التحقق من صحة النماذج (Form Validation UX)",
        subtitle = "سمة novalidate، الأصناف needs-validation و was-validated و is-valid/is-invalid و invalid-feedback",
        durationMinutes = 20,
        coreConcept = "يجمع Bootstrap 5 بين قوة التحقق الأصلي في HTML5 (مثل required و minlength و pattern) وبين رسائل خطأ بصرية مخصصة ومتناسقة (.valid-feedback و .invalid-feedback) بدلاً من الفقاعات الافتراضية المتفاوتة بين المتصفحات.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تعطيل فقاعات المتصفح وتفعيل التحقق المخصص",
                explanation = "نضع سمة novalidate مع الصنف .needs-validation على وسم <form> لمنع رسائل المتصفح الافتراضية، ثم نستمع لحدث submit في JavaScript: إذا أعادت form.checkValidity() القيمة false نوقف الإرسال بـ event.preventDefault() ونضيف الصنف .was-validated إلى النموذج.",
                tip = "بمجرد إضافة .was-validated يلوّن Bootstrap كل الحقول السليمة بالأخضر والخاطئة بالأحمر ويعرض رسائلها تلقائياً."
            ),
            DeepDiveSection(
                title = "رسائل التغذية الراجعة .invalid-feedback و .valid-feedback",
                explanation = "تُوضع رسائل الخطأ والنجاح مباشرة كأشقاء (siblings) بعد الحقل داخل نفس الحاوية. وتظهر .invalid-feedback تلقائياً فقط عندما يكون الحقل غير صالح أو يحمل الصنف .is-invalid، كما يمكن عرضها كفقاعة عائمة عبر .invalid-tooltip داخل حاوية position-relative.",
                tip = "اكتب رسائل خطأ واضحة وقابلة للتنفيذ مثل «أدخل بريداً صحيحاً مثل name@domain.com» بدلاً من «إدخال خاطئ»."
            ),
            DeepDiveSection(
                title = "التحقق الفوري من الخادم عبر .is-valid و .is-invalid",
                explanation = "عند التحقق من قاعدة البيانات (مثلاً هل اسم المستخدم محجوز؟) لا نعتمد على .was-validated وحدها؛ بل نضيف مباشرة .is-invalid أو .is-valid على الحقل المعني، فتظهر الرسالة المرتبطة به دون التأثير على بقية الحقول.",
                tip = "مع .input-group أضف الصنف .has-validation إلى حاوية .input-group حتى تحافظ الزوايا الدائرية على شكلها عند ظهور رسالة الخطأ."
            ),
            DeepDiveSection(
                title = "الوصولية وتوجيه التركيز إلى أول حقل خاطئ",
                explanation = "عند فشل إرسال نموذج طويل على الهاتف، من أفضل الممارسات نقل التركيز تلقائياً إلى أول حقل غير صالح عبر form.querySelector(':invalid')?.focus() وتحديث aria-invalid=\"true\" ليدرك المستخدم فوراً مكان الخطأ.",
                tip = "لا تعتمد على التحقق في المتصفح وحده أبداً؛ تحقق دائماً من البيانات في الخادم أيضاً لحماية تطبيقك."
            )
        ),
        codeExample = """
<form class="row g-3 needs-validation" novalidate id="signupForm">
  <div class="col-md-6">
    <label for="emailField" class="form-label">البريد الإلكتروني</label>
    <input type="email" class="form-control" id="emailField" required>
    <div class="invalid-feedback">يرجى إدخال بريد إلكتروني صحيح.</div>
    <div class="valid-feedback">بريد إلكتروني سليم!</div>
  </div>
  <div class="col-md-6">
    <label for="codeField" class="form-label">رمز الدورة (4 أحرف على الأقل)</label>
    <input type="text" class="form-control" id="codeField" minlength="4" required>
    <div class="invalid-feedback">يجب أن يتكون الرمز من 4 أحرف على الأقل.</div>
  </div>
  <div class="col-12">
    <button class="btn btn-primary" type="submit">تأكيد وإرسال</button>
  </div>
</form>

<script>
  const form = document.getElementById('signupForm');
  form.addEventListener('submit', (e) => {
    if (!form.checkValidity()) {
      e.preventDefault();
      e.stopPropagation();
      form.querySelector(':invalid')?.focus();
    }
    form.classList.add('was-validated');
  });
</script>
        """.trimIndent(),
        expectedOutput = "نموذج يتحقق من البريد والرمز ويعرض رسائل invalid-feedback و valid-feedback مع نقل التركيز للحقل الخاطئ",
        quiz = LessonQuiz(
            question = "ما الصنف الذي يُضاف إلى عنصر <form> بعد فحص checkValidity() لتفعيل عرض رسائل الخطأ المخصصة في Bootstrap؟",
            options = listOf(
                "was-validated",
                "form-checked",
                "is-submitted",
                "validation-active"
            ),
            correctIndex = 0,
            explanationAr = "إضافة الصنف .was-validated تفعّل قواعد :valid و :invalid المنسّقة في Bootstrap وتُظهر رسائل التغذية الراجعة."
        ),
        track = DiplomaTrack.BOOTSTRAP
    ),
    DartLesson(
        id = "bs_i4",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 4,
        title = "أدوات Flexbox والعرض المتجاوب (Flex & Display Utilities)",
        subtitle = "d-flex، flex-column/row، justify-content-*، align-items-*، order-*، والإخفاء المتجاوب d-none d-md-flex",
        durationMinutes = 25,
        coreConcept = "تُغنيك أدوات Flexbox و Display في Bootstrap 5 عن كتابة مئات أسطر CSS المتكررة؛ إذ تتيح التحكم الكامل باتجاه العناصر ومحاذاة المحورين وإعادة الترتيب وإظهار أو إخفاء الكتل حسب مقاس الشاشة عبر أصناف سريعة ومباشرة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تفعيل Flexbox وتغيير الاتجاه المتجاوب",
                explanation = "يُحوّل .d-flex العنصر إلى حاوية مرنة (و .d-inline-flex كحاوية سطرية). ويمكن تكديس العناصر عمودياً على الهاتف ثم تحويلها لأفقية على التابلت بسهولة عبر d-flex flex-column flex-md-row gap-3.",
                tip = "استخدم الصنفين المختصرين .vstack (عمودي بـ flex-column) و .hstack (أفقي متمركز رأسياً) لتخطيطات أسرع وأنظف."
            ),
            DeepDiveSection(
                title = "المحاذاة على المحورين: justify-content و align-items",
                explanation = "تُوزّع justify-content-between و justify-content-center و justify-content-end العناصر على المحور الرئيسي، بينما تضبط align-items-center و align-items-stretch المحاذاة العمودية، ويمكن استثناء عنصر مفرد عبر align-self-end.",
                tip = "لتوسيط عنصر واحد تماماً أفقياً ورأسياً داخل صندوق ذي ارتفاع، اكتب: d-flex justify-content-center align-items-center."
            ),
            DeepDiveSection(
                title = "التمدد والالتفاف وإعادة الترتيب (flex-grow, flex-wrap, order)",
                explanation = "يمنح flex-grow-1 العنصر كل المساحة المتبقية، و flex-shrink-0 يمنع انكماش الأيقونة أو الصورة عند ضيق العرض، و flex-wrap يسمح بالالتفاف لسطر جديد. كما تعيد order-1..5 و order-md-first ترتيب الكتل بصرياً بين الجوال والحاسوب.",
                tip = "احذر من تغيير الترتيب البصري بـ order بشكل يعاكس ترتيب القراءة المنطقي للنماذج حتى لا ترتبك لوحة المفاتيح."
            ),
            DeepDiveSection(
                title = "أدوات العرض والإخفاء المتجاوب (d-none و d-*-block/flex)",
                explanation = "لإظهار شريط جانبي أو جدول تفصيلي فقط على الحاسوب نكتب d-none d-lg-block. ولإظهار زر قائمة مختصر على الهاتف فقط وإخفائه على التابلت فأعلى نكتب d-block d-md-none. كما تتوفر d-print-none لإخفاء الأزرار عند الطباعة.",
                tip = "استخدم d-print-none على أشرطة التنقل وأزرار الإجراء عند تصميم فواتير أو شهادات قابلة للطباعة."
            )
        ),
        codeExample = """
<div class="container py-4">
  <div class="d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-3 p-4 bg-white rounded-4 border shadow-sm">
    <div class="d-flex align-items-center gap-3">
      <div class="rounded-circle bg-primary text-white d-flex justify-content-center align-items-center flex-shrink-0"
           style="width: 48px; height: 48px;">B5</div>
      <div>
        <h3 class="h6 fw-bold mb-1">لوحة متابعة دبلوم Bootstrap</h3>
        <p class="text-body-secondary small mb-0">تتحول من تخطيط عمودي على الهاتف إلى أفقي على التابلت.</p>
      </div>
    </div>
    <div class="d-flex gap-2">
      <button class="btn btn-outline-secondary d-none d-sm-inline-block">تصدير PDF</button>
      <button class="btn btn-primary">متابعة الدرس</button>
    </div>
  </div>
</div>
        """.trimIndent(),
        expectedOutput = "شريط ملخص يتكدس عمودياً على الهاتف ويصطف أفقياً على التابلت مع إخفاء زر التصدير على الشاشات الأصغر من sm",
        quiz = LessonQuiz(
            question = "ماذا يفعل دمج الصنفين d-none d-lg-block على عنصر في Bootstrap 5؟",
            options = listOf(
                "يخفي العنصر على الهواتف والأجهزة اللوحية ويُظهره كـ block بدءاً من مقاس lg فأعلى",
                "يُظهر العنصر على الهواتف ويخفيه على الحاسوب",
                "يخفي العنصر على جميع الشاشات بشكل دائم",
                "يجعل العنصر شفافاً بنسبة 50% على lg"
            ),
            correctIndex = 0,
            explanationAr = "d-none تخفيه افتراضياً من مقاس الجوال، ثم d-lg-block تعيد إظهاره عند عرض 992px فأكثر."
        ),
        track = DiplomaTrack.BOOTSTRAP
    )
)
