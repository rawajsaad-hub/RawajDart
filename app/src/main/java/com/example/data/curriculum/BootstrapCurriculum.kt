package com.example.data.curriculum

object BootstrapCurriculum {

    val lessonsByLevel: Map<LevelId, List<DartLesson>> = mapOf(
        LevelId.BEGINNER to (bootstrapBeginnerLessonsPart1 + bootstrapBeginnerLessonsPart2),
        LevelId.INTERMEDIATE to (bootstrapIntermediateLessonsPart1 + bootstrapIntermediateLessonsPart2),
        LevelId.ADVANCED to (bootstrapAdvancedLessonsPart1 + bootstrapAdvancedLessonsPart2)
    )

    val levelProjects: Map<LevelId, PracticalProjectSpec> = mapOf(
        LevelId.BEGINNER to PracticalProjectSpec(
            id = "bs_proj_beginner",
            levelId = LevelId.BEGINNER,
            title = "مشروع المبتدئ: صفحة هبوط عربية متجاوبة بالكامل بـ Bootstrap 5 RTL",
            summary = "ابنِ صفحة هبوط لأكاديمية أو متجر عربي باستخدام bootstrap.rtl.min.css، حاوية .container، شبكة .row/.row-cols-* متجاوبة بـ g-4، بطاقات متساوية الارتفاع h-100، جدول أسعار متجاوب بـ .table-responsive، وتنبيه قابل للإغلاق وشارات حالة.",
            requirements = listOf(
                "تهيئة صفحة عربية بـ lang=\"ar\" و dir=\"rtl\" وربط bootstrap.rtl.min.css",
                "بناء قسم ترحيبي باستخدام .container وعناوين display-* وفقرة .lead وأزرار .btn مع gap-2",
                "توزيع 3 بطاقات دورات متساوية الارتفاع عبر row-cols-1 row-cols-md-3 g-4 مع h-100 و stretched-link",
                "إنشاء جدول مقارنة الخطط داخل .table-responsive مع table-hover و table-striped وشارات text-bg-*",
                "إضافة مسار تنقل .breadcrumb وتنبيه .alert-dismissible مع زر .btn-close"
            ),
            starterCode = "<!DOCTYPE html>\n<html lang=\"ar\" dir=\"rtl\">\n<body>\n  <main class=\"container py-5\">\n    <!-- ابنِ صفحة الهبوط المتجاوبة بـ Bootstrap 5 RTL هنا -->\n  </main>\n</body>\n</html>",
            expectedOutput = "صفحة هبوط عربية متجاوبة بشبكة بطاقات وجدول متجاوب وتنبيهات وشارات Bootstrap 5",
            track = DiplomaTrack.BOOTSTRAP
        ),
        LevelId.INTERMEDIATE to PracticalProjectSpec(
            id = "bs_proj_intermediate",
            levelId = LevelId.INTERMEDIATE,
            title = "مشروع المتوسط: بوابة تسجيل وتصفح دورات تفاعلية بـ Bootstrap 5",
            summary = "طوّر واجهة تفاعلية متكاملة تضم شريط تنقل متجاوب navbar-expand-lg مع sticky-top، ونموذج تسجيل بحقول form-floating و input-group والتحقق بـ needs-validation/was-validated، ونافذة تأكيد Modal، ولوح فلاتر جانبي Offcanvas، وتبويبات وأكورديون وإشعار Toast.",
            requirements = listOf(
                "بناء شريط تنقل .navbar-expand-lg .sticky-top مع زر .navbar-toggler ونموذج بحث",
                "إنشاء نموذج تسجيل يستخدم .form-floating و .form-select و .form-switch مع التحقق .needs-validation و .invalid-feedback",
                "تضمين نافذة .modal متمركزة (data-bs-backdrop=\"static\") ولوح .offcanvas-start للفلاتر",
                "تنظيم المحتوى داخل .nav-pills و .tab-content مع أكورديون .accordion-flush للأسئلة الشائعة",
                "إضافة شريط تقدم .progress وهياكل .placeholder-glow وإشعار .toast عند الحفظ"
            ),
            starterCode = "<nav class=\"navbar navbar-expand-lg bg-primary sticky-top\" data-bs-theme=\"dark\">\n  <!-- أكمل شريط التنقل والنموذج والـ Modal والـ Offcanvas والتبويبات هنا -->\n</nav>",
            expectedOutput = "واجهة ويب تفاعلية شاملة لمكونات Bootstrap 5 دون jQuery",
            track = DiplomaTrack.BOOTSTRAP
        ),
        LevelId.ADVANCED to PracticalProjectSpec(
            id = "bs_proj_advanced",
            levelId = LevelId.ADVANCED,
            title = "مشروع المتقدم: لوحة تحكم أكاديمية متعددة الثيمات (Dark Mode + JS API + Sass)",
            summary = "هندِس لوحة إدارة احترافية تجمع تخصيص الهوية عبر --bs-primary و --bs-primary-rgb، وتبديل الوضع الليلي data-bs-theme وحفظه في localStorage، وشريطاً جانبياً هجيناً offcanvas-lg مع min-w-0، وتحكماً برمجياً بـ bootstrap.Modal.getOrCreateInstance و Toast ورابط تخطي الوصولية.",
            requirements = listOf(
                "تخصيص متغيرات الهوية (--bs-primary و --bs-primary-rgb و --bs-border-radius) أو متغيرات Sass",
                "تفعيل تبديل الوضع الفاتح والداكن عبر data-bs-theme مع bg-body و bg-body-tertiary وحفظه في localStorage",
                "تصميم هيكل لوحة تحكم بـ d-lg-flex و offcanvas-lg مع flex-grow-1 min-w-0 وبطاقات KPI متجاوبة",
                "إدارة نافذة تفاصيل ديناميكية عبر bootstrap.Modal.getOrCreateInstance وحدث show.bs.modal مع event.relatedTarget",
                "تضمين رابط .visually-hidden-focusable وكتلة dir=\"ltr\" وخطة استيراد Sass جزئية للأداء"
            ),
            starterCode = "<div class=\"d-lg-flex min-vh-100 bg-body-tertiary\" data-bs-theme=\"light\">\n  <!-- ابنِ لوحة التحكم المتجاوبة والوضع الليلي وواجهة JS API هنا -->\n</div>",
            expectedOutput = "لوحة تحكم احترافية متعددة الثيمات ومهيأة للأداء والوصولية بـ Bootstrap 5.3",
            track = DiplomaTrack.BOOTSTRAP
        )
    )

    val diplomaCapstone = PracticalProjectSpec(
        id = "bs_proj_capstone",
        levelId = null,
        title = "مشروع التخرج: منصة ويب عربية متكاملة بـ Bootstrap 5.3 (RTL + Dark Mode + Dashboard + Modular Build)",
        summary = "ادمج جميع مهارات دبلوم Bootstrap 5 المكثف (24 درساً): التأسيس بـ RTL والشبكة المرنة و CSS Grid، النماذج والتحقق والتغذية الراجعة، شريط التنقل والـ Offcanvas والـ Modal والتبويبات، تخصيص الهوية بمتغيرات CSS و Sass و Utility API، التحكم البرمجي بـ Bootstrap JS API، والوصولية وتحسين الأداء الإنتاجي.",
        requirements = listOf(
            "واجهة RTL كاملة (bootstrap.rtl.min.css + خصائص منطقية ms/me و ps/pe + dir=\"ltr\" للأكواد)",
            "تخصيص هوية بصرية متكاملة (--bs-primary/--bs-primary-rgb + ثيم فاتح وداكن عبر data-bs-theme)",
            "لوحة إدارة وصفحة هبوط متجاوبتان تجمعان Navbar و Offcanvas-lg و Grid/CSS Grid و Cards و Table Responsive",
            "نموذج تفاعلي مع التحقق المخصص (needs-validation/was-validated) والتحكم البرمجي بـ Modal و Toast و Tooltips",
            "التزام كامل بالوصولية (visually-hidden-focusable و ARIA و focus-ring) وبنية Sass معيارية خفيفة للأداء"
        ),
        starterCode = "<!DOCTYPE html>\n<html lang=\"ar\" dir=\"rtl\" data-bs-theme=\"light\">\n<!-- مشروع التخرج الشامل لدبلوم Bootstrap 5.3 -->\n<body>\n  <main class=\"container py-4\"></main>\n</body>\n</html>",
        expectedOutput = "منصة ويب عربية متكاملة جاهزة للإنتاج ومطابقة لمعايير Bootstrap 5.3",
        track = DiplomaTrack.BOOTSTRAP
    )

    val levelQuizzes: Map<LevelId, LevelAssessmentQuiz> = mapOf(
        LevelId.BEGINNER to LevelAssessmentQuiz(
            id = "quiz_bs_beginner",
            levelId = LevelId.BEGINNER,
            titleAr = "اختبار مستوى Bootstrap 5 المبتدئ",
            descriptionAr = "اختبار تطبيقي على RTL والحاويات ونظام الشبكة والتباعد المنطقي والطباعة والجداول والأزرار والبطاقات",
            xpReward = 180,
            passingScore = 4,
            questions = listOf(
                LevelQuizQuestion(
                    id = "bq_b1",
                    questionAr = "اكتب بنية HTML عربية بـ dir=\"rtl\" تحتوي حاوية .container وزر .btn-primary مع ربط bootstrap.rtl.min.css.",
                    codeSnippet = "<html lang=\"ar\" dir=\"rtl\"><head><link rel=\"stylesheet\" href=\"bootstrap.rtl.min.css\"></head><body><div class=\"container py-4\"><button class=\"btn btn-primary\">ابدأ</button></div></body></html>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "استخدام dir=\"rtl\" مع bootstrap.rtl.min.css يضمن تخطيطاً عربياً قياسياً منذ اللحظة الأولى.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "bq_b2",
                    questionAr = "أنشئ صفاً متجاوباً يستخدم .row و .row-cols-1 .row-cols-md-3 مع فاصل g-4 وثلاث بطاقات .card .h-100.",
                    codeSnippet = "<div class=\"row row-cols-1 row-cols-md-3 g-4\"><div class=\"col\"><div class=\"card h-100 p-3\">بطاقة</div></div></div>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "دمج row-cols-* مع g-4 و h-100 يبني شبكة بطاقات متساوية الارتفاع وسهلة الصيانة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "bq_b3",
                    questionAr = "اكتب شريطاً أفقياً باستخدام d-flex و gap-2 و ms-auto لدفع شارة .badge إلى نهاية السطر.",
                    codeSnippet = "<div class=\"d-flex align-items-center gap-2 p-3\"><span>العنوان</span><span class=\"badge text-bg-primary ms-auto\">جديد</span></div>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الخاصية المنطقية ms-auto تعمل بسلاسة في RTL و LTR وتدفع العنصر للطرف المقابل.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "bq_b4",
                    questionAr = "اكتب جدولاً متجاوباً مغلفاً بـ .table-responsive مع .table .table-striped .table-hover وشارة حالة.",
                    codeSnippet = "<div class=\"table-responsive\"><table class=\"table table-striped table-hover\"><tbody><tr><td>رواج</td><td><span class=\"badge text-bg-success\">ناجح</span></td></tr></tbody></table></div>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "تغليف الجدول بـ .table-responsive يمنع كسر عرض الشاشات الصغيرة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "bq_b5",
                    questionAr = "أنشئ تنبيه نجاح قابل للإغلاق (.alert .alert-success .alert-dismissible .fade .show) مع زر .btn-close.",
                    codeSnippet = "<div class=\"alert alert-success alert-dismissible fade show\" role=\"alert\">تم الحفظ<button type=\"button\" class=\"btn-close\" data-bs-dismiss=\"alert\" aria-label=\"إغلاق\"></button></div>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "السمة data-bs-dismiss=\"alert\" مع .btn-close تفعّل إغلاق التنبيه تلقائياً.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "bq_b6",
                    questionAr = "اكتب بطاقة .card تحتوي قائمة .list-group .list-group-flush ورابطاً ممتداً بـ .stretched-link.",
                    codeSnippet = "<div class=\"card\"><ul class=\"list-group list-group-flush\"><li class=\"list-group-item\">الدرس الأول</li></ul><div class=\"card-body\"><a href=\"#\" class=\"btn btn-primary stretched-link\">افتح</a></div></div>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "list-group-flush تدمج القائمة داخل البطاقة بلا حدود مضاعفة، و stretched-link توسّع مساحة النقر.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.BOOTSTRAP
        ),
        LevelId.INTERMEDIATE to LevelAssessmentQuiz(
            id = "quiz_bs_intermediate",
            levelId = LevelId.INTERMEDIATE,
            titleAr = "اختبار مستوى Bootstrap 5 المتوسط",
            descriptionAr = "اختبار تطبيقي على Navbar والنماذج والتحقق و Flexbox والـ Modal و Offcanvas والتبويبات والأكورديون و Toast",
            xpReward = 220,
            passingScore = 4,
            questions = listOf(
                LevelQuizQuestion(
                    id = "bq_i1",
                    questionAr = "اكتب شريط تنقل .navbar .navbar-expand-lg مع زر .navbar-toggler و data-bs-toggle=\"collapse\" وقائمة .navbar-nav.",
                    codeSnippet = "<nav class=\"navbar navbar-expand-lg bg-primary\" data-bs-theme=\"dark\"><div class=\"container\"><a class=\"navbar-brand\" href=\"#\">رواج</a><button class=\"navbar-toggler\" data-bs-toggle=\"collapse\" data-bs-target=\"#nav\"></button><div class=\"collapse navbar-collapse\" id=\"nav\"><ul class=\"navbar-nav\"><li class=\"nav-item\"><a class=\"nav-link\" href=\"#\">الرئيسية</a></li></ul></div></div></nav>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الربط بين data-bs-target و id الحاوية المطوية يجعل الشريط متجاوباً تلقائياً.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "bq_i2",
                    questionAr = "أنشئ حقلاً بتسمية عائمة .form-floating ومفتاح تبديل .form-check .form-switch داخل نموذج.",
                    codeSnippet = "<form><div class=\"form-floating mb-3\"><input type=\"email\" class=\"form-control\" id=\"em\" placeholder=\"البريد\"><label for=\"em\">البريد</label></div><div class=\"form-check form-switch\"><input class=\"form-check-input\" type=\"checkbox\" role=\"switch\" id=\"sw\"><label class=\"form-check-label\" for=\"sw\">تفعيل</label></div></form>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "يجب أن يسبق <input> المزوّد بـ placeholder وسم <label> ليعمل .form-floating بنجاح.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "bq_i3",
                    questionAr = "اكتب نموذج تحقق يحمل .needs-validation و novalidate وحقل required مع رسالة .invalid-feedback.",
                    codeSnippet = "<form class=\"needs-validation\" novalidate><input type=\"text\" class=\"form-control\" required><div class=\"invalid-feedback\">هذا الحقل مطلوب</div><button class=\"btn btn-primary mt-2\" type=\"submit\">إرسال</button></form>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "novalidate تعطل رسائل المتصفح الافتراضية لتظهر رسائل Bootstrap المنسّقة عند إضافة was-validated.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "bq_i4",
                    questionAr = "اكتب حاوية Flexbox تتحول من عمودي على الجوال إلى أفقي على التابلت مع إخفاء زر ثانوي على الجوال (d-none d-md-inline-block).",
                    codeSnippet = "<div class=\"d-flex flex-column flex-md-row justify-content-between gap-3\"><button class=\"btn btn-outline-secondary d-none d-md-inline-block\">تصدير</button><button class=\"btn btn-primary\">حفظ</button></div>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "أدوات flex-column flex-md-row مع d-none d-md-* تمنح تجاوباً فورياً دون CSS إضافي.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "bq_i5",
                    questionAr = "اكتب زر تشغيل مع نافذة .modal .fade (data-bs-backdrop=\"static\") أو لوح جانبي .offcanvas .offcanvas-start.",
                    codeSnippet = "<button class=\"btn btn-primary\" data-bs-toggle=\"modal\" data-bs-target=\"#m1\">فتح</button><div class=\"modal fade\" id=\"m1\" data-bs-backdrop=\"static\"><div class=\"modal-dialog modal-dialog-centered\"><div class=\"modal-content p-3\">محتوى</div></div></div>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "data-bs-backdrop=\"static\" يمنع إغلاق النافذة بالنقر خارجها في الإجراءات الحساسة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "bq_i6",
                    questionAr = "اكتب مكون .accordion أو تبويبات .nav-pills مع شريط تقدم .progress أو هيكل تحميل .placeholder-glow.",
                    codeSnippet = "<div class=\"progress mb-2\" role=\"progressbar\" aria-valuenow=\"60\" aria-valuemin=\"0\" aria-valuemax=\"100\"><div class=\"progress-bar\" style=\"width: 60%\">60%</div></div><div class=\"placeholder-glow\"><span class=\"placeholder col-8\"></span></div>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "دمج أشرطة التقدم وهياكل التحميل يحسن تجربة المستخدم أثناء العمليات غير المتزامنة.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.BOOTSTRAP
        ),
        LevelId.ADVANCED to LevelAssessmentQuiz(
            id = "quiz_bs_advanced",
            levelId = LevelId.ADVANCED,
            titleAr = "اختبار مستوى Bootstrap 5 المتقدم",
            descriptionAr = "اختبار تطبيقي على تخصيص Sass و CSS Variables والوضع الليلي و JS API و CSS Grid ولوحات التحكم والأداء",
            xpReward = 260,
            passingScore = 4,
            questions = listOf(
                LevelQuizQuestion(
                    id = "bq_a1",
                    questionAr = "خصّص اللون الأساسي في :root بتعريف --bs-primary و --bs-primary-rgb و --bs-border-radius.",
                    codeSnippet = ":root { --bs-primary: #551465; --bs-primary-rgb: 85, 20, 101; --bs-border-radius: 1rem; }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "تحديث --bs-primary-rgb يضمن عمل أدوات الشفافية bg-opacity-* وحلقات التركيز بلون هويتك.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "bq_a2",
                    questionAr = "اكتب كود JavaScript يبدّل السمة data-bs-theme بين light و dark على document.documentElement ويحفظها في localStorage.",
                    codeSnippet = "const root = document.documentElement; const next = root.getAttribute('data-bs-theme') === 'dark' ? 'light' : 'dark'; root.setAttribute('data-bs-theme', next); localStorage.setItem('theme', next);",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "نظام Color Modes في Bootstrap 5.3 يعتمد على data-bs-theme لتبديل الثيم لحظياً.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "bq_a3",
                    questionAr = "اكتب كود JavaScript يستخدم bootstrap.Modal.getOrCreateInstance أو bootstrap.Toast.getOrCreateInstance مع حدث show.bs.modal.",
                    codeSnippet = "const el = document.getElementById('m'); const modal = bootstrap.Modal.getOrCreateInstance(el); el.addEventListener('show.bs.modal', (e) => console.log(e.relatedTarget)); modal.show();",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "getOrCreateInstance تمنع تكرار المثيلات وتتيح التحكم الكامل بالمكونات ودورة حياتها.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "bq_a4",
                    questionAr = "أنشئ بطاقة تحتوي صورة بـ object-fit-cover وشارة متموضعة بـ position-absolute ومكدس .hstack مع فاصل .vr.",
                    codeSnippet = "<div class=\"card position-relative\"><span class=\"position-absolute top-0 start-0 badge text-bg-dark\">جديد</span><div class=\"card-body hstack gap-2\"><span>24 درساً</span><div class=\"vr\"></div><span>4 مشاريع</span></div></div>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "مساعدات التموضع و hstack مع vr تختصر بناء البطاقات الغنية بالتفاصيل.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "bq_a5",
                    questionAr = "اكتب تخطيط CSS Grid في Bootstrap 5 باستخدام .grid و .g-col-12 .g-col-md-6 مع متغير --bs-gap، أو هيكل لوحة تحكم بـ .offcanvas-lg و min-w-0.",
                    codeSnippet = "<div class=\"grid\" style=\"--bs-gap: 1rem;\"><div class=\"g-col-12 g-col-md-6 p-3 border\">عمود 1</div><div class=\"g-col-12 g-col-md-6 p-3 border\">عمود 2</div></div>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "نظام .grid و .g-col-* يوفر مرونة CSS Grid ثنائية الأبعاد مع التحكم بـ --bs-gap.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "bq_a6",
                    questionAr = "اكتب رابط تخطي للوصولية بـ .visually-hidden-focusable أو استيراد Sass جزئي يبدأ بـ bootstrap/scss/functions وينتهي بـ utilities/api.",
                    codeSnippet = "<a class=\"visually-hidden-focusable btn btn-primary\" href=\"#main\">تخطي إلى المحتوى</a><main id=\"main\"><pre dir=\"ltr\"><code>bootstrap.Modal</code></pre></main>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الجمع بين الوصولية (visually-hidden-focusable) والاستيراد الجزئي في Sass يضمن تطبيقاً سريعاً وشاملاً.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.BOOTSTRAP
        )
    )
}
