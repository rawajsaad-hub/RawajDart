package com.example.data.curriculum

object HtmlCurriculum {

    val lessonsByLevel: Map<LevelId, List<DartLesson>> = mapOf(
        LevelId.BEGINNER to htmlBeginnerLessons,
        LevelId.INTERMEDIATE to htmlIntermediateLessons,
        LevelId.ADVANCED to htmlAdvancedLessons
    )

    val levelProjects: Map<LevelId, PracticalProjectSpec> = mapOf(
        LevelId.BEGINNER to PracticalProjectSpec(
            id = "html_proj_beginner",
            levelId = LevelId.BEGINNER,
            title = "مشروع المبتدئ: صفحة تعريفية وسيرة ذاتية متكاملة بـ HTML5",
            summary = "ابنِ صفحة سيرة ذاتية عربية RTL متكاملة تتضمن تدرج عناوين، نبذة، قوائم مهارات ومعجم مصطلحات، صورة متجاوبة داخل figure، وروابط داخلية وخارجية آمنة.",
            requirements = listOf(
                "استخدام <!DOCTYPE html> و <html lang=\"ar\" dir=\"rtl\"> مع <meta charset=\"UTF-8\"> و viewport",
                "إضافة تدرج عناوين منطقي <h1> و <h2> مع فقرة تعريفية وتاريخ <time> واقتباس <blockquote>",
                "بناء قائمة مهارات متداخلة <ul>/<ol> وقائمة تعريفية <dl>/<dt>/<dd>",
                "تضمين صورة داخل <figure> مع <figcaption> وسمات alt و width و height و loading=\"lazy\"",
                "إضافة رابط داخلي (#section) ورابط خارجي آمن يحمل target=\"_blank\" rel=\"noopener noreferrer\""
            ),
            starterCode = "<!DOCTYPE html>\n<html lang=\"ar\" dir=\"rtl\">\n<head>\n  <meta charset=\"UTF-8\">\n  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n  <title>سيرتي الذاتية</title>\n</head>\n<body>\n  <!-- ابنِ صفحتك التعريفية هنا -->\n</body>\n</html>",
            expectedOutput = "صفحة سيرة ذاتية قياسية مكتملة بجميع عناصر HTML5 الأساسية",
            track = DiplomaTrack.HTML
        ),
        LevelId.INTERMEDIATE to PracticalProjectSpec(
            id = "html_proj_intermediate",
            levelId = LevelId.INTERMEDIATE,
            title = "مشروع المتوسط: بوابة تسجيل دورة مع جدول مواعيد ووسائط تفاعلية",
            summary = "ابنِ صفحة تسجيل لدورة تدريبية تضم نموذجاً منظماً بـ fieldset والتحقق المدمج، جدول مواعيد كامل مع colspan و scope، فيديو تعريفي بترجمة، وقسم أسئلة شائعة بـ details.",
            requirements = listOf(
                "إنشاء جدول باستخدام <table> و <caption> و <thead> و <tbody> و <tfoot> مع scope و colspan",
                "إنشاء نموذج <form> منظم بـ <fieldset> و <legend> و <select> و <datalist> وسمات required و pattern",
                "تضمين مشغل <video controls poster> يحتوي على <source> وملف ترجمة <track>",
                "إضافة قسم أسئلة شائعة باستخدام <details> و <summary> ومؤشر تقدم <progress>"
            ),
            starterCode = "<form action=\"/enroll\" method=\"post\">\n  <fieldset>\n    <legend>بيانات التسجيل</legend>\n    <!-- أضف حقول التسجيل والجدول والوسائط هنا -->\n  </fieldset>\n</form>",
            expectedOutput = "صفحة تسجيل تفاعلية وجدول مواعيد منظم مع وسائط وعناصر أصلية",
            track = DiplomaTrack.HTML
        ),
        LevelId.ADVANCED to PracticalProjectSpec(
            id = "html_proj_advanced",
            levelId = LevelId.ADVANCED,
            title = "مشروع المتقدم: مدونة تقنية دلالية مهيأة لـ SEO وإمكانية الوصول والأداء",
            summary = "صمم هيكلة مدونة تقنية كاملة بالمعالم الدلالية، وروابط التخطي وسمات WAI-ARIA، ورأس صفحة مجهز بـ Open Graph و JSON-LD وتلميحات الأداء والأمان.",
            requirements = listOf(
                "تهيئة <head> بـ description و canonical و og:title/og:image وبيانات JSON-LD و preconnect/preload",
                "إضافة رابط تخطي Skip Link واستخدام المعالم <header> و <nav> و <main> و <section> و <article> و <aside> و <footer>",
                "تطبيق سمات إمكانية الوصول aria-label و aria-labelledby و aria-live=\"polite\"",
                "بناء قالب بطاقة مقال باستخدام <template> وتأمين الروابط والموارد بـ defer و integrity"
            ),
            starterCode = "<!DOCTYPE html>\n<html lang=\"ar\" dir=\"rtl\">\n<head>\n  <meta charset=\"UTF-8\">\n  <title>مدونة رواج التقنية</title>\n</head>\n<body>\n  <a href=\"#main-content\">تخطَّ إلى المحتوى الرئيسي</a>\n  <header></header>\n  <main id=\"main-content\"></main>\n  <footer></footer>\n</body>\n</html>",
            expectedOutput = "بنية مدونة تقنية احترافية متكاملة وفق معايير SEO و WCAG والأداء",
            track = DiplomaTrack.HTML
        )
    )

    val diplomaCapstone = PracticalProjectSpec(
        id = "html_proj_capstone",
        levelId = null,
        title = "مشروع التخرج: بوابة أكاديمية برمجية كاملة بمعايير الإنتاج HTML5",
        summary = "ابنِ الهيكلة الكاملة لبوابة أكاديمية تعليمية متعددة الأقسام تجمع كل مهارات دبلوم HTML5 المكثف: الرأس القياسي وSEO، المعالم الدلالية، الجداول، النماذج المتحققة، الوسائط، القوالب، وإتاحة الوصول.",
        requirements = listOf(
            "رأس <head> متكامل: charset و viewport و description و canonical و Open Graph و JSON-LD و CSP",
            "بنية دلالية كاملة مع Skip Link (header, nav, main, section, article, aside, footer, address)",
            "جدول مسارات أكاديمي كامل (caption, thead, tbody, tfoot, scope, colspan)",
            "نموذج التحاق احترافي (fieldset, legend, label/input, select/optgroup, datalist, required/pattern)",
            "قسم وسائط <video>/<track> أو <picture> مع أسئلة شائعة <details>/<summary> وقالب <template>"
        ),
        starterCode = "<!DOCTYPE html>\n<html lang=\"ar\" dir=\"rtl\">\n<head>\n  <meta charset=\"UTF-8\">\n  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n  <title>بوابة أكاديمية رواج</title>\n</head>\n<body>\n  <!-- ابنِ بوابة الأكاديمية المتكاملة هنا -->\n</body>\n</html>",
        expectedOutput = "بوابة ويب إنتاجية متكاملة ومطابقة لمعايير HTML5 الدلالية والأمنية وإتاحة الوصول",
        track = DiplomaTrack.HTML
    )

    val levelQuizzes: Map<LevelId, LevelAssessmentQuiz> = mapOf(
        LevelId.BEGINNER to LevelAssessmentQuiz(
            id = "quiz_html_beginner",
            levelId = LevelId.BEGINNER,
            titleAr = "اختبار مستوى HTML المبتدئ",
            descriptionAr = "اختبار شامل لهيكلة مستند HTML5 وتنسيق النصوص والروابط والصور والقوائم والسمات العامة",
            xpReward = 140,
            passingScore = 3,
            questions = listOf(
                LevelQuizQuestion(
                    id = "hq_b1",
                    questionAr = "اكتب هيكلة مستند HTML5 عربي RTL تتضمن <!DOCTYPE html> و <meta charset=\"UTF-8\"> وعنوان <h1> وفقرة <p>.",
                    codeSnippet = "<!DOCTYPE html><html lang=\"ar\" dir=\"rtl\"><head><meta charset=\"UTF-8\"></head><body><h1>أهلاً</h1><p>نص</p></body></html>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "المستند القياسي يبدأ بـ <!DOCTYPE html> مع lang=\"ar\" dir=\"rtl\" وترميز UTF-8."
                ).copy(useCustomPrompt = true),
                LevelQuizQuestion(
                    id = "hq_b2",
                    questionAr = "اكتب رابطاً خارجياً آمناً <a href=\"https://example.com\" target=\"_blank\" rel=\"noopener noreferrer\"> مع صورة داخل <figure> لها نص بديل alt و <figcaption>.",
                    codeSnippet = "<a href=\"https://example.com\" target=\"_blank\" rel=\"noopener noreferrer\">زيارة</a>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "نجمع rel=\"noopener noreferrer\" مع target=\"_blank\" ونربط الصورة بتعليقها عبر <figure> و <figcaption>.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "hq_b3",
                    questionAr = "أنشئ قائمة خطوات مرتبة <ol> تحتوي على قائمة فرعية متداخلة <ul>، ثم أضف قائمة تعريفية <dl> تضم <dt> و <dd>.",
                    codeSnippet = "<ol><li>الخطوة الأولى<ul><li>تفصيل</li></ul></li></ol><dl><dt>HTML</dt><dd>لغة التوصيف</dd></dl>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "القائمة الفرعية توضع داخل <li> الأب، وقوائم المصطلحات تستخدم <dl> و <dt> و <dd>.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "hq_b4",
                    questionAr = "أنشئ بطاقة <div> تحمل id و class وسمة مخصصة data-track=\"html\" واعرض بداخلها كوداً نصياً باستخدام <code> وكيانات &lt; و &gt;.",
                    codeSnippet = "<div id=\"c1\" class=\"card\" data-track=\"html\"><code>&lt;p&gt;مرحباً&lt;/p&gt;</code></div>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "السمات data-* تخزن بيانات مخصصة، وكيانات &lt; و &gt; تمنع تفسير النص كوسم فعلي.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.HTML
        ),
        LevelId.INTERMEDIATE to LevelAssessmentQuiz(
            id = "quiz_html_intermediate",
            levelId = LevelId.INTERMEDIATE,
            titleAr = "اختبار مستوى HTML المتوسط",
            descriptionAr = "اختبار مكثف للنماذج المتحققة والجداول المتقدمة والوسائط والعناصر التفاعلية الأصلية",
            xpReward = 160,
            passingScore = 3,
            questions = listOf(
                LevelQuizQuestion(
                    id = "hq_i1",
                    questionAr = "أنشئ نموذجاً <form method=\"post\"> داخل <fieldset> و <legend> يحتوي على <label> مرتبط بـ <input type=\"email\" name=\"email\" required> وزر <button type=\"submit\">.",
                    codeSnippet = "<form method=\"post\"><fieldset><legend>التسجيل</legend><label for=\"e\">البريد</label><input id=\"e\" name=\"email\" type=\"email\" required><button type=\"submit\">إرسال</button></fieldset></form>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "النماذج المنظمة تجمع الحقول بـ fieldset/legend وتربط label بـ id مع السمة name و required.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "hq_i2",
                    questionAr = "ابنِ جدولاً <table> يحتوي على <caption> و <thead> و <tbody> و <tfoot> مع استخدام scope=\"col\" و colspan=\"2\".",
                    codeSnippet = "<table><caption>الدرجات</caption><thead><tr><th scope=\"col\">الطالب</th><th scope=\"col\">الدرجة</th></tr></thead><tbody><tr><td>سارة</td><td>98</td></tr></tbody><tfoot><tr><td colspan=\"2\">ممتاز</td></tr></tfoot></table>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "فصل أقسام الجدول مع scope و colspan يضمن وضوح البيانات وإتاحة الوصول.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "hq_i3",
                    questionAr = "اكتب وسم <video controls poster=\"cover.jpg\"> يحتوي على <source> بصيغة MP4 وملف ترجمة عربية <track kind=\"subtitles\">.",
                    codeSnippet = "<video controls poster=\"cover.jpg\"><source src=\"demo.mp4\" type=\"video/mp4\"><track kind=\"subtitles\" src=\"ar.vtt\" srclang=\"ar\" label=\"العربية\" default></video>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "وسم <video> يدعم تعدد الصيغ عبر <source> والترجمة النصية عبر <track>.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "hq_i4",
                    questionAr = "أنشئ سؤالاً قابلاً للطي بـ <details> و <summary>، وأضف مؤشر تقدم <progress value=\"80\" max=\"100\"> ووسم <iframe title=\"خريطة\" sandbox>.",
                    codeSnippet = "<details><summary>سؤال شائع</summary><p>إجابة مختصرة</p></details><progress value=\"80\" max=\"100\">80%</progress>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "العناصر التفاعلية الأصلية مثل details و progress تعمل بدون JavaScript وبإتاحة وصول مدمجة.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.HTML
        ),
        LevelId.ADVANCED to LevelAssessmentQuiz(
            id = "quiz_html_advanced",
            levelId = LevelId.ADVANCED,
            titleAr = "اختبار مستوى HTML المتقدم",
            descriptionAr = "اختبار العمارة الدلالية ومعايير WAI-ARIA وتحسين SEO والأداء والقوالب والأمان",
            xpReward = 200,
            passingScore = 3,
            questions = listOf(
                LevelQuizQuestion(
                    id = "hq_a1",
                    questionAr = "اكتب بنية دلالية كاملة تضم رابط تخطي <a href=\"#main\"> ومعالم <header> و <nav> و <main id=\"main\"> و <article> و <aside> و <footer>.",
                    codeSnippet = "<a href=\"#main\">تخطي</a><header><nav></nav></header><main id=\"main\"><article></article><aside></aside></main><footer></footer>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "المعالم الدلالية مع رابط التخطي تجعل الصفحة واضحة لمحركات البحث ومستخدمي لوحة المفاتيح.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "hq_a2",
                    questionAr = "اكتب زراً أيقونياً يحمل aria-label و aria-expanded=\"false\"، ومنطقة إشعار حية تستخدم role=\"status\" و aria-live=\"polite\".",
                    codeSnippet = "<button type=\"button\" aria-label=\"القائمة\" aria-expanded=\"false\">☰</button><div role=\"status\" aria-live=\"polite\">تم الحفظ</div>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "سمات WAI-ARIA تصف الأزرار الأيقونية وتنقل تحديثات الحالة الحية لقارئات الشاشة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "hq_a3",
                    questionAr = "اكتب وسوم <head> للـ SEO والأداء تشمل meta description و link rel=\"canonical\" و og:title و <script src=\"app.js\" defer>.",
                    codeSnippet = "<head><meta name=\"description\" content=\"وصف\"><link rel=\"canonical\" href=\"https://rawaj.edu\"><meta property=\"og:title\" content=\"رواج\"><script src=\"app.js\" defer></script></head>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الجمع بين وسوم SEO و Open Graph والسمة defer يرفع الظهور وسرعة تحميل الصفحة معاً.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "hq_a4",
                    questionAr = "أنشئ قالب <template id=\"card-tpl\"> يحتوي على <article> و <slot name=\"title\">، وأضف وسم <link rel=\"stylesheet\" integrity=\"...\" crossorigin=\"anonymous\">.",
                    codeSnippet = "<template id=\"card-tpl\"><article><slot name=\"title\"></slot></article></template>",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "قوالب template وفتحات slot تبني مكونات نظيفة، بينما integrity تحمي الموارد الخارجية من التلاعب.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.HTML
        )
    )
}

object CssCurriculum {

    val lessonsByLevel: Map<LevelId, List<DartLesson>> = mapOf(
        LevelId.BEGINNER to cssBeginnerLessons,
        LevelId.INTERMEDIATE to cssIntermediateLessons,
        LevelId.ADVANCED to cssAdvancedLessons
    )

    val levelProjects: Map<LevelId, PracticalProjectSpec> = mapOf(
        LevelId.BEGINNER to PracticalProjectSpec(
            id = "css_proj_beginner",
            levelId = LevelId.BEGINNER,
            title = "مشروع المبتدئ: تنسيق بطاقة دورة وهوية بصرية متكاملة بـ CSS3",
            summary = "نسّق بطاقة دبلوم عربية RTL متكاملة تجمع ضبط نموذج الصندوق، التدرجات والظلال متعددة الطبقات، الطباعة العربية المرنة، ووحدات rem و clamp() مع شارة مموضعة بـ absolute.",
            requirements = listOf(
                "ضبط *, *::before, *::after { box-sizing: border-box; } وتجنب الإفراط في التحديد أو !important",
                "استخدام نظام ألوان حديث (HSL أو OKLCH) وتدرج linear-gradient مع ظل ناعم متعدد الطبقات box-shadow",
                "تنسيق الخطوط العربية بـ clamp() و line-height مريح (1.6 - 1.8) و font-weight متدرج",
                "ضبط الحشوة والحدود والزوايا الدائرية padding و border و border-radius بوحدات rem",
                "إضافة شارة status badge باستخدام position: relative على البطاقة و position: absolute مع z-index"
            ),
            starterCode = "*, *::before, *::after {\n  box-sizing: border-box;\n}\n.course-card {\n  position: relative;\n  /* اكتب تنسيقات البطاقة والخطوط والظلال هنا */\n}",
            expectedOutput = "بطاقة دورة عربية أنيقة بتدرج لوني وخطوط مرنة وهندسة صندوق دقيقة",
            track = DiplomaTrack.CSS
        ),
        LevelId.INTERMEDIATE to PracticalProjectSpec(
            id = "css_proj_intermediate",
            levelId = LevelId.INTERMEDIATE,
            title = "مشروع المتوسط: واجهة مسارات متجاوبة بـ Flexbox و Grid و RTL الحديث",
            summary = "صمّم صفحة مسارات أكاديمية متجاوبة بالكامل تجمع شريط تنقل بـ Flexbox، شبكة بطاقات ذكية بـ CSS Grid و auto-fit، استعلامات @media و @container، خصائص منطقية لدعم RTL، وتأثيرات زجاجية مع Scroll Snap.",
            requirements = listOf(
                "بناء شريط تنقل أفقي مرن بـ display: flex و justify-content و align-items و gap",
                "بناء شبكة بطاقات متجاوبة بـ display: grid و repeat(auto-fit, minmax(240px, 1fr))",
                "تطبيق Mobile-First باستخدام @media (min-width: ...) مع دعم @container للبطاقات",
                "استخدام الخصائص المنطقية (padding-inline و margin-block و border-inline-start) وضبط الصور بـ aspect-ratio و object-fit: cover",
                "تنسيق حالات :hover و :focus-visible وإضافة تأثير زجاجي backdrop-filter: blur() أو شريط تمرير scroll-snap-type"
            ),
            starterCode = ".nav-bar {\n  display: flex;\n  align-items: center;\n  justify-content: space-between;\n  gap: 1rem;\n}\n.diploma-grid {\n  display: grid;\n  /* أكمل التخطيط الشبكي المتجاوب والخصائص المنطقية */\n}",
            expectedOutput = "واجهة مسارات متجاوبة بالكامل تدعم الهاتف والتابلت والـ RTL بسلاسة",
            track = DiplomaTrack.CSS
        ),
        LevelId.ADVANCED to PracticalProjectSpec(
            id = "css_proj_advanced",
            levelId = LevelId.ADVANCED,
            title = "مشروع المتقدم: نظام تصميم معماري بـ @layer ومتغيرات الثيم والحركة الآمنة",
            summary = "أنشئ نظام تصميم احترافياً منظماً بطبقات @layer ومتغيرات :root للوضعين الفاتح والداكن، مع محددات حديثة (:has() و color-mix()) وتحويلات وحركات GPU تحترم تفضيل تقليل الحركة.",
            requirements = listOf(
                "تنظيم الأولوية باستخدام @layer reset, tokens, components, utilities و CSS Nesting",
                "تعريف لوحة Design Tokens في :root وتبديلها للوضع الداكن عبر [data-theme=\"dark\"] أو prefers-color-scheme",
                "استخدام محدد حديث مثل :has() أو :is() مع اشتقاق لون تفاعلي عبر color-mix()",
                "بناء حركة ناعمة تعتمد على transform و opacity فقط مع @keyframes و transition",
                "احترام إمكانية الوصول عبر @media (prefers-reduced-motion: reduce) و :focus-visible واضح"
            ),
            starterCode = "@layer tokens, components;\n@layer tokens {\n  :root {\n    --brand-primary: #551465;\n  }\n}\n/* أكمل نظام الثيمات والحركة والمحددات الحديثة هنا */",
            expectedOutput = "نظام تصميم CSS3 معماري قابل للتوسع بثيم داكن وحركات عالية الأداء",
            track = DiplomaTrack.CSS
        )
    )

    val diplomaCapstone = PracticalProjectSpec(
        id = "css_proj_capstone",
        levelId = null,
        title = "مشروع التخرج: نظام تصميم متكامل لأكاديمية رواج بمعايير الإنتاج CSS3",
        summary = "صمّم واجهة أكاديمية برمجية متكاملة تجمع جميع مهارات دبلوم CSS3 المكثف: طبقات @layer، رموز التصميم والثيم الداكن، طباعة عربية مرنة بـ clamp()، تخطيط هجين Flexbox + Grid + @container، خصائص RTL منطقية، تفاعلات :has()، حركات GPU آمنة، وتدقيق الأداء وإتاحة الوصول.",
        requirements = listOf(
            "معمارية منظمة بطبقات @layer ومتغيرات :root للوضعين الفاتح والداكن مع color-mix()",
            "طباعة عربية متدرجة بـ clamp() ووحدات rem/dvh ونموذج صندوق border-box",
            "تخطيط متجاوب بالكامل (Flexbox للرأس + CSS Grid للشبكة + @media و @container + Scroll Snap)",
            "خصائص منطقية كاملة لدعم RTL وتنسيق صور ونماذج بـ aspect-ratio و accent-color و :focus-visible",
            "انتقالات و @keyframes عالية الأداء على transform/opacity فقط مع prefers-reduced-motion و content-visibility: auto"
        ),
        starterCode = "@layer reset, tokens, layout, components;\n@layer tokens {\n  :root {\n    --brand-plum: #551465;\n    --brand-gold: #d98a1a;\n    --surface: #ffffff;\n  }\n}\n/* ابنِ نظام التصميم الإنتاجي المتكامل هنا */",
        expectedOutput = "نظام تصميم CSS3 إنتاجي متكامل متجاوب وآمن للأداء وإمكانية الوصول",
        track = DiplomaTrack.CSS
    )

    val levelQuizzes: Map<LevelId, LevelAssessmentQuiz> = mapOf(
        LevelId.BEGINNER to LevelAssessmentQuiz(
            id = "quiz_css_beginner",
            levelId = LevelId.BEGINNER,
            titleAr = "اختبار مستوى CSS المبتدئ",
            descriptionAr = "اختبار شامل للمحددات ونموذج الصندوق والتعاقب والألوان والخطوط العربية ووحدات القياس والتموضع",
            xpReward = 140,
            passingScore = 3,
            questions = listOf(
                LevelQuizQuestion(
                    id = "cq_b1",
                    questionAr = "اكتب قاعدة CSS شاملة تضبط box-sizing: border-box، وقاعدة لصنف .card تضبط padding و border و border-radius و color.",
                    codeSnippet = "* { box-sizing: border-box; } .card { padding: 16px; border: 1px solid #d7c6df; border-radius: 16px; color: #551465; }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "ضبط box-sizing: border-box يجعل الحشوة padding والحدود border محتسبة بدقة داخل العرض المحدد.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "cq_b2",
                    questionAr = "اكتب قاعدة لصنف .hero-banner تستخدم خلفية متدرجة linear-gradient وظلاً ناعماً box-shadow مع لون نص متباين.",
                    codeSnippet = ".hero-banner { background: linear-gradient(135deg, #551465, #2a0436); color: #ffffff; box-shadow: 0 12px 24px rgba(0, 0, 0, 0.16); }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "التدرجات linear-gradient والظلال الطبقية box-shadow تمنح الواجهة عمقاً ووضوحاً بصرياً.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "cq_b3",
                    questionAr = "اكتب قاعدة عنوان .title تستخدم حجماً مرناً بالدالة clamp() مع line-height و font-weight وقياس عرض أقصى بالوحدة ch أو rem.",
                    codeSnippet = ".title { font-size: clamp(1.25rem, 2.5vw, 2.2rem); line-height: 1.4; font-weight: 700; max-width: 60ch; }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الدالة clamp() مع rem و line-height تحقق طباعة عربية مريحة ومتكيفة على كل الشاشات.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "cq_b4",
                    questionAr = "أنشئ حاوية .card تحمل position: relative وشريطاً أو شارة .badge بداخلها تستخدم position: absolute و top و z-index.",
                    codeSnippet = ".card { position: relative; } .badge { position: absolute; top: 12px; inset-inline-end: 12px; z-index: 2; }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "التموضع المطلق absolute يستند إلى أقرب أب يحمل position: relative وتتحكم z-index بترتيب الطبقات.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.CSS
        ),
        LevelId.INTERMEDIATE to LevelAssessmentQuiz(
            id = "quiz_css_intermediate",
            levelId = LevelId.INTERMEDIATE,
            titleAr = "اختبار مستوى CSS المتوسط",
            descriptionAr = "اختبار مكثف لـ Flexbox و CSS Grid والتصميم المتجاوب والمحددات الزائفة و RTL والتأثيرات البصرية",
            xpReward = 160,
            passingScore = 3,
            questions = listOf(
                LevelQuizQuestion(
                    id = "cq_i1",
                    questionAr = "اكتب قاعدة .grid تستخدم display: grid مع grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)) و gap.",
                    codeSnippet = ".grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 16px; }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "CSS Grid مع auto-fit و minmax يبني شبكة بطاقات متجاوبة تلقائياً دون استعلامات وسائط معقدة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "cq_i2",
                    questionAr = "اكتب شريط تنقل .navbar يستخدم display: flex و justify-content و align-items و flex-wrap و gap، مع استعلام @media للشاشات المتوسطة.",
                    codeSnippet = ".navbar { display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px; } @media (min-width: 48rem) { .navbar { padding-inline: 2rem; } }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "Flexbox مثالي لمحاذاة عناصر شريط التنقل مع استعلامات @media بمنهجية Mobile-First.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "cq_i3",
                    questionAr = "اكتب قاعدة لصنف .course-thumb تضبط الخصائص المنطقية padding-inline و aspect-ratio و object-fit: cover، وحالة تفاعل :focus-visible.",
                    codeSnippet = ".course-thumb { padding-inline: 1rem; aspect-ratio: 16 / 9; object-fit: cover; } .course-thumb:focus-visible { outline: 3px solid #d98a1a; }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الخصائص المنطقية تدعم RTL تلقائياً، و aspect-ratio مع object-fit تمنع تشوه الصور، و :focus-visible يضمن إتاحة الوصول.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "cq_i4",
                    questionAr = "اكتب قاعدة لعنصر .glass-panel تستخدم backdrop-filter: blur(12px) وشريط تمرير .carousel يستخدم scroll-snap-type: x mandatory.",
                    codeSnippet = ".glass-panel { background: rgba(255, 255, 255, 0.72); backdrop-filter: blur(12px); } .carousel { overflow-x: auto; scroll-snap-type: x mandatory; }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "تأثير الزجاج المصنفر backdrop-filter و Scroll Snap يمنحان الواجهة طابع تطبيقات أصلية مصقولة.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.CSS
        ),
        LevelId.ADVANCED to LevelAssessmentQuiz(
            id = "quiz_css_advanced",
            levelId = LevelId.ADVANCED,
            titleAr = "اختبار مستوى CSS المتقدم",
            descriptionAr = "اختبار متغيرات الثيمات والأنيميشن ومعمارية @layer والمحددات الحديثة (:has و color-mix) والأداء",
            xpReward = 200,
            passingScore = 3,
            questions = listOf(
                LevelQuizQuestion(
                    id = "cq_a1",
                    questionAr = "عرّف متغيرات التصميم داخل :root مع نسخة داكنة في [data-theme=\"dark\"] واستخدمها عبر var() مع transition على transform.",
                    codeSnippet = ":root { --accent: #551465; } [data-theme=\"dark\"] { --accent: #c58ae0; } .box { color: var(--accent); transition: transform 0.2s ease; }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "المتغيرات المخصصة مع تبديل السمة تمنح نظام ثيمات مرن، وتحريك transform يحافظ على 60 إطاراً في الثانية.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "cq_a2",
                    questionAr = "أنشئ حركة @keyframes fadeSlide تحرك opacity و transform فقط، وأضف قاعدة @media (prefers-reduced-motion: reduce) لإيقاف الحركة.",
                    codeSnippet = "@keyframes fadeSlide { from { opacity: 0; transform: translateY(12px); } to { opacity: 1; transform: translateY(0); } } @media (prefers-reduced-motion: reduce) { * { animation: none; } }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الاعتماد على opacity و transform مع احترام prefers-reduced-motion يجمع بين الأداء العالي وإتاحة الوصول.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "cq_a3",
                    questionAr = "نظّم كود CSS باستخدام @layer tokens, components وعرّف قاعدة بطاقة تستخدم CSS Nesting أو :has() لتغيير الإطار عند احتواء مدخل غير صالح.",
                    codeSnippet = "@layer tokens, components; @layer components { .field:has(input:invalid) { border-color: #d32f2f; } }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "طبقات @layer تمنع صراع التحديد، والمحدد الأبوي :has() ينسق الحاوية ديناميكياً حسب حالة أبنائها.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "cq_a4",
                    questionAr = "اكتب قاعدة تستخدم الدالة color-mix() لاشتقاق لون خلفية ناعم، مع خاصية content-visibility: auto لتحسين سرعة تصيير الأقسام الطويلة.",
                    codeSnippet = ".chip { background: color-mix(in srgb, #551465 15%, white); } .long-section { content-visibility: auto; contain-intrinsic-size: 400px; }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "color-mix() تشتق درجات لونية برمجياً داخل CSS، و content-visibility: auto تؤجل تصيير العناصر خارج الشاشة.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.CSS
        )
    )
}
