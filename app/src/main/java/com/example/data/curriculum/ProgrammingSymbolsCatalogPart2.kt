package com.example.data.curriculum

internal object ProgrammingSymbolsCatalogPart2 {

    val htmlSymbols: List<ProgrammingSymbolEntry> = listOf(
        ProgrammingSymbolEntry(
            id = "sym_html_1",
            track = DiplomaTrack.HTML,
            symbol = "<tag>",
            nameAr = "وسم الفتح (Opening Tag)",
            categoryAr = "بنية الوسوم",
            functionAr = "يُعلن بداية عنصر HTML داخل الصفحة مثل العناوين <h1> والفقرات <p> والأقسام <section>.",
            usageExample = "<article class=\"lesson-card\">"
        ),
        ProgrammingSymbolEntry(
            id = "sym_html_2",
            track = DiplomaTrack.HTML,
            symbol = "</tag>",
            nameAr = "وسم الإغلاق (Closing Tag)",
            categoryAr = "بنية الوسوم",
            functionAr = "تُغلق الشرطة المائلة (/) العنصر وتُخبر المتصفح بانتهاء حدوده ومحتواه الداخلي.",
            usageExample = "<h1>أكاديمية رواج</h1>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_html_3",
            track = DiplomaTrack.HTML,
            symbol = "<!DOCTYPE>",
            nameAr = "إعلان نوع المستند HTML5",
            categoryAr = "ترويسة المستند",
            functionAr = "يُكتب في السطر الأول لإخبار المتصفح بتفسير الصفحة وفق معيار HTML5 القياسي الحديث.",
            usageExample = "<!DOCTYPE html>\n<html lang=\"ar\" dir=\"rtl\">"
        ),
        ProgrammingSymbolEntry(
            id = "sym_html_4",
            track = DiplomaTrack.HTML,
            symbol = "<!-- -->",
            nameAr = "تعليق HTML",
            categoryAr = "التوثيق",
            functionAr = "يكتب ملاحظات للمطورين داخل الكود لا تظهر في المتصفح وتساعد على تنظيم الأقسام.",
            usageExample = "<!-- قسم شريط التنقل العلوي -->"
        ),
        ProgrammingSymbolEntry(
            id = "sym_html_5",
            track = DiplomaTrack.HTML,
            symbol = "=\" \"",
            nameAr = "إسناد قيمة السمة (Attribute Value)",
            categoryAr = "السمات",
            functionAr = "تربط اسم السمة بقيمتها داخل وسم الفتح مثل href و src و alt و dir.",
            usageExample = "<img src=\"logo.png\" alt=\"شعار الأكاديمية\">"
        ),
        ProgrammingSymbolEntry(
            id = "sym_html_6",
            track = DiplomaTrack.HTML,
            symbol = "&lt; &gt;",
            nameAr = "كيانات رموز الوسوم (HTML Entities)",
            categoryAr = "الكيانات النصية",
            functionAr = "تعرض الرمزين < و > كنص عادي داخل الصفحة دون أن يفسرهما المتصفح كوسوم برمجية.",
            usageExample = "<p>نكتب الفقرة بالوسم &lt;p&gt;.</p>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_html_7",
            track = DiplomaTrack.HTML,
            symbol = "&amp; / &nbsp;",
            nameAr = "كيان العطف والمسافة غير القابلة للكسر",
            categoryAr = "الكيانات النصية",
            functionAr = "&amp; تعرض الرمز & بأمان، و &nbsp; تمنع انكسار السطر بين كلمتين متلازمتين.",
            usageExample = "<p>HTML &amp; CSS&nbsp;3</p>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_html_8",
            track = DiplomaTrack.HTML,
            symbol = "#id",
            nameAr = "رابط المرساة الداخلي (Fragment Anchor)",
            categoryAr = "الروابط",
            functionAr = "ينقل المستخدم مباشرة إلى عنصر يملك نفس المعرّف id داخل نفس الصفحة.",
            usageExample = "<a href=\"#contact\">انتقل لقسم التواصل</a>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_html_9",
            track = DiplomaTrack.HTML,
            symbol = "./ و ../",
            nameAr = "المسارات النسبية للملفات",
            categoryAr = "الروابط والوسائط",
            functionAr = "./ تشير للمجلد الحالي، بينما ../ تصعد مستوى واحداً للمجلد الأب للوصول للصور والملفات.",
            usageExample = "<link rel=\"stylesheet\" href=\"../css/style.css\">"
        ),
        ProgrammingSymbolEntry(
            id = "sym_html_10",
            track = DiplomaTrack.HTML,
            symbol = "data-*",
            nameAr = "السمات المخصصة للبيانات",
            categoryAr = "التكامل مع JS",
            functionAr = "تخزّن بيانات إضافية مباشرة داخل عنصر HTML لقراءتها بسهولة عبر JavaScript (dataset).",
            usageExample = "<button data-lesson-id=\"html_b1\">ابدأ</button>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_html_11",
            track = DiplomaTrack.HTML,
            symbol = "aria-*",
            nameAr = "سمات إتاحة الوصول (Accessibility)",
            categoryAr = "إتاحة الوصول",
            functionAr = "تصف حالة العنصر أو دوره لقارئات الشاشة لتحسين تجربة ذوي الاحتياجات الخاصة.",
            usageExample = "<button aria-label=\"إغلاق النافذة\">×</button>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_html_12",
            track = DiplomaTrack.HTML,
            symbol = "?key=val",
            nameAr = "معاملات الاستعلام في الروابط",
            categoryAr = "النماذج والروابط",
            functionAr = "تمرّر قيماً للخادم أو الصفحة التالية عبر الرابط عند إرسال نموذج بـ GET أو البحث.",
            usageExample = "<a href=\"/courses?track=html&level=1\">عرض</a>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_html_13",
            track = DiplomaTrack.HTML,
            symbol = "mailto: / tel:",
            nameAr = "بروتوكولات البريد والاتصال",
            categoryAr = "الروابط",
            functionAr = "تفتح تطبيق البريد الإلكتروني أو شاشة الاتصال الهاتفي تلقائياً عند نقر الرابط.",
            usageExample = "<a href=\"mailto:info@rawaj.edu\">راسلنا</a>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_html_14",
            track = DiplomaTrack.HTML,
            symbol = "/",
            nameAr = "مسار الجذر / الإغلاق الاختياري",
            categoryAr = "البنية والروابط",
            functionAr = "في بداية الرابط تشير لجذر الموقع الرئيسي، وتُستخدم داخل وسوم الإغلاق مثل </div>.",
            usageExample = "<a href=\"/index.html\">الرئيسية</a>"
        )
    )

    val cssSymbols: List<ProgrammingSymbolEntry> = listOf(
        ProgrammingSymbolEntry(
            id = "sym_css_1",
            track = DiplomaTrack.CSS,
            symbol = ".class",
            nameAr = "محدد الصنف (Class Selector)",
            categoryAr = "المحددات",
            functionAr = "تستهدف النقطة جميع العناصر التي تحمل اسم الصنف نفسه لتطبيق تنسيق موحّد وقابل لإعادة الاستخدام.",
            usageExample = ".card { border-radius: 16px; padding: 20px; }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_css_2",
            track = DiplomaTrack.CSS,
            symbol = "#id",
            nameAr = "محدد المعرّف الفريد (ID Selector)",
            categoryAr = "المحددات",
            functionAr = "يستهدف رمز المربع (#) عنصراً واحداً فريداً في الصفحة بأولوية تحديد (Specificity) عالية جداً.",
            usageExample = "#hero-banner { background: #430454; }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_css_3",
            track = DiplomaTrack.CSS,
            symbol = "*",
            nameAr = "المحدد الشامل (Universal Selector)",
            categoryAr = "المحددات",
            functionAr = "يُطبّق القاعدة على جميع عناصر الصفحة دفعة واحدة، وشائع جداً لضبط box-sizing: border-box.",
            usageExample = "* { box-sizing: border-box; margin: 0; }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_css_4",
            track = DiplomaTrack.CSS,
            symbol = ">",
            nameAr = "محدد الابن المباشر (Child Combinator)",
            categoryAr = "الروابط العلائقية",
            functionAr = "يستهدف العناصر الأبناء المباشرين فقط داخل عنصر أب دون التأثير على الأحفاد الأعمق.",
            usageExample = ".nav > li { display: inline-flex; }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_css_5",
            track = DiplomaTrack.CSS,
            symbol = "+ و ~",
            nameAr = "محددات الأشقاء (Adjacent & General Sibling)",
            categoryAr = "الروابط العلائقية",
            functionAr = "(+) يستهدف الشقيق التالي مباشرة فقط، بينما (~) يستهدف جميع الأشقاء اللاحقين في نفس الأب.",
            usageExample = "h2 + p { margin-top: 8px; }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_css_6",
            track = DiplomaTrack.CSS,
            symbol = ":",
            nameAr = "الأصناف الزائفة (Pseudo-Classes)",
            categoryAr = "الحالات التفاعلية",
            functionAr = "تنسّق العنصر في حالة معينة مثل التحويم (:hover)، التركيز (:focus)، أو الترتيب (:nth-child).",
            usageExample = ".btn:hover { transform: translateY(-2px); }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_css_7",
            track = DiplomaTrack.CSS,
            symbol = "::",
            nameAr = "العناصر الزائفة (Pseudo-Elements)",
            categoryAr = "العناصر التوليدية",
            functionAr = "تُنشئ أو تنسّق جزءاً معيناً من العنصر مثل ::before و ::after و ::placeholder.",
            usageExample = ".badge::before { content: \"★ \"; }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_css_8",
            track = DiplomaTrack.CSS,
            symbol = "--var",
            nameAr = "المتغيرات المخصصة (Custom Properties)",
            categoryAr = "الثيم والتصميم",
            functionAr = "تبدأ بشرطتين لتخزين ألوان وأبعاد قابلة لإعادة الاستخدام وتغييرها ديناميكياً عبر var(--name).",
            usageExample = ":root { --brand: #551465; }\nh1 { color: var(--brand); }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_css_9",
            track = DiplomaTrack.CSS,
            symbol = "@",
            nameAr = "القواعد الشرطية والتنظيمية (At-Rules)",
            categoryAr = "التجاوب والحركة",
            functionAr = "تُعلن قواعد خاصة مثل @media للتجاوب، @keyframes للحركة، @layer للطبقات، و @container.",
            usageExample = "@media (max-width: 768px) { .grid { grid-template-columns: 1fr; } }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_css_10",
            track = DiplomaTrack.CSS,
            symbol = "[attr=val]",
            nameAr = "محدد السمات (Attribute Selector)",
            categoryAr = "المحددات",
            functionAr = "يستهدف العناصر بناءً على وجود سمة HTML معينة أو تطابق قيمتها مثل حقول الإدخال.",
            usageExample = "input[type=\"email\"] { border-color: #551465; }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_css_11",
            track = DiplomaTrack.CSS,
            symbol = "&",
            nameAr = "مرجع الأب في التداخل الحديث (CSS Nesting)",
            categoryAr = "التنظيم الحديث",
            functionAr = "يمثل المحدد الأب داخل قواعد CSS المتداخلة لتقليل التكرار وتنظيم الحالات مثل &:hover.",
            usageExample = ".card { padding: 16px; &:hover { box-shadow: 0 8px 24px #0002; } }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_css_12",
            track = DiplomaTrack.CSS,
            symbol = "!important",
            nameAr = "تجاوز الأولوية القسري",
            categoryAr = "الأولوية",
            functionAr = "يمنح الخاصية أعلى أولوية ممكنة لتتغلب على أي قاعدة أخرى (يُستخدم بحذر للضرورة فقط).",
            usageExample = ".hidden { display: none !important; }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_css_13",
            track = DiplomaTrack.CSS,
            symbol = "/* */",
            nameAr = "تعليق CSS",
            categoryAr = "التوثيق",
            functionAr = "يضيف شروحات وفواصل تنظيمية داخل ملف الأنماط دون أي تأثير على العرض.",
            usageExample = "/* === تنسيقات بطاقات الدورات === */"
        ),
        ProgrammingSymbolEntry(
            id = "sym_css_14",
            track = DiplomaTrack.CSS,
            symbol = ",",
            nameAr = "تجميع المحددات (Selector List)",
            categoryAr = "المحددات",
            functionAr = "تُطبّق نفس كتلة التنسيق على عدة محددات مختلفة في قاعدة واحدة لتقليل تكرار الكود.",
            usageExample = "h1, h2, h3 { font-weight: 800; }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_css_15",
            track = DiplomaTrack.CSS,
            symbol = "{ : ; }",
            nameAr = "كتلة التصريحات (Declaration Block)",
            categoryAr = "البنية الأساسية",
            functionAr = "تحيط { } بخصائص التنسيق، وتفصل (:) بين الخاصية وقيمتها، وتنهي (;) كل تصريح.",
            usageExample = ".pill { color: #fff; background: #551465; }"
        )
    )

    val bootstrapSymbols: List<ProgrammingSymbolEntry> = listOf(
        ProgrammingSymbolEntry(
            id = "sym_bs_1",
            track = DiplomaTrack.BOOTSTRAP,
            symbol = "col-{bp}-{n}",
            nameAr = "رموز أعمدة الشبكة المتجاوبة (12-Col Grid)",
            categoryAr = "نظام الشبكة",
            functionAr = "تقسم الصف إلى 12 عموداً حسب نقطة التوقف (sm/md/lg/xl/xxl) لبناء تخطيطات مرنة لكل الشاشات.",
            usageExample = "<div class=\"col-12 col-md-6 col-lg-4\">بطاقة</div>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_bs_2",
            track = DiplomaTrack.BOOTSTRAP,
            symbol = "g-* / gx-* / gy-*",
            nameAr = "رموز الفواصل بين الأعمدة (Gutters)",
            categoryAr = "نظام الشبكة",
            functionAr = "تتحكم في المسافات الأفقية والعمودية بين أعمدة الصف من 0 إلى 5 بسلاسة تامة.",
            usageExample = "<div class=\"row g-4\">...</div>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_bs_3",
            track = DiplomaTrack.BOOTSTRAP,
            symbol = "ms-* / me-*",
            nameAr = "هوامش البداية والنهاية الداعمة لـ RTL",
            categoryAr = "المسافات والاتجاه",
            functionAr = "تستبدل اليسار واليمين بالبداية (start) والنهاية (end) لتعمل تلقائياً مع الواجهات العربية RTL.",
            usageExample = "<span class=\"ms-2 me-auto\">ابدأ الآن</span>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_bs_4",
            track = DiplomaTrack.BOOTSTRAP,
            symbol = "m-* / p-*",
            nameAr = "رموز الهوامش الخارجية والحشو الداخلي",
            categoryAr = "المسافات",
            functionAr = "m للهوامش (margin) و p للحشو (padding)، مع t/b/x/y لتحديد الجهة ومقياس من 0 إلى 5.",
            usageExample = "<section class=\"py-5 px-3 my-4\">...</section>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_bs_5",
            track = DiplomaTrack.BOOTSTRAP,
            symbol = "data-bs-toggle",
            nameAr = "سمة تفعيل المكوّنات التفاعلية دون JS",
            categoryAr = "المكوّنات التفاعلية",
            functionAr = "تفعّل النوافذ المنبثقة (modal)، القوائم المنسدلة (dropdown)، الـ collapse، والـ offcanvas تلقائياً.",
            usageExample = "<button data-bs-toggle=\"modal\" data-bs-target=\"#enrollModal\">سجّل</button>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_bs_6",
            track = DiplomaTrack.BOOTSTRAP,
            symbol = "data-bs-target",
            nameAr = "سمة ربط الزر بالمكوّن المستهدف",
            categoryAr = "المكوّنات التفاعلية",
            functionAr = "تحدد محدد CSS (مثل #menu) للعنصر الذي سيُفتح أو يُغلق عند نقر زر التحكم.",
            usageExample = "<button data-bs-toggle=\"collapse\" data-bs-target=\"#navMenu\">القائمة</button>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_bs_7",
            track = DiplomaTrack.BOOTSTRAP,
            symbol = "data-bs-theme",
            nameAr = "سمة تبديل الوضع الليلي والنهاري",
            categoryAr = "الثيمات",
            functionAr = "تُبدّل ألوان الصفحة كاملة أو أي مكوّن منفرد بين الوضع الداكن (dark) والفاتح (light) فوراً.",
            usageExample = "<html lang=\"ar\" dir=\"rtl\" data-bs-theme=\"dark\">"
        ),
        ProgrammingSymbolEntry(
            id = "sym_bs_8",
            track = DiplomaTrack.BOOTSTRAP,
            symbol = "--bs-*",
            nameAr = "متغيرات CSS المخصصة في Bootstrap 5",
            categoryAr = "التخصيص",
            functionAr = "تتيح تخصيص الألوان والخطوط والانحناءات مثل --bs-primary و --bs-body-bg دون تعديل ملفات المصدر.",
            usageExample = ":root { --bs-primary: #551465; --bs-border-radius: 1rem; }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_bs_9",
            track = DiplomaTrack.BOOTSTRAP,
            symbol = "d-* / d-{bp}-*",
            nameAr = "رموز الإظهار والإخفاء والتخطيط المرن",
            categoryAr = "العرض والتجاوب",
            functionAr = "تضبط خاصية display (flex/grid/none/block) بشكل متجاوب لإخفاء أو إظهار عناصر حسب حجم الشاشة.",
            usageExample = "<div class=\"d-none d-md-flex align-items-center gap-3\">...</div>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_bs_10",
            track = DiplomaTrack.BOOTSTRAP,
            symbol = "btn-*",
            nameAr = "رموز أنماط وأحجام الأزرار",
            categoryAr = "المكوّنات",
            functionAr = "تنّسق الأزرار بألوان دلالية (primary/success/outline-primary) وأحجام جاهزة (btn-lg/btn-sm).",
            usageExample = "<button class=\"btn btn-primary btn-lg\">ابدأ الدبلوم</button>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_bs_11",
            track = DiplomaTrack.BOOTSTRAP,
            symbol = "bg-* / text-*",
            nameAr = "رموز ألوان الخلفية والنص الدلالية",
            categoryAr = "الألوان",
            functionAr = "تُطبّق ألوان النظام والخلفيات الناعمة (bg-primary-subtle / text-body-secondary) بتباين متوازن.",
            usageExample = "<span class=\"badge bg-success-subtle text-success\">مكتمل</span>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_bs_12",
            track = DiplomaTrack.BOOTSTRAP,
            symbol = "is-valid / is-invalid",
            nameAr = "رموز التحقق من صحة النماذج",
            categoryAr = "النماذج",
            functionAr = "تُلوّن حقول الإدخال وتُظهر رسائل التغذية الراجعة (.valid-feedback / .invalid-feedback) بوضوح.",
            usageExample = "<input class=\"form-control is-invalid\" required>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_bs_13",
            track = DiplomaTrack.BOOTSTRAP,
            symbol = "rounded-* / shadow-*",
            nameAr = "رموز الزوايا الدائرية والظلال",
            categoryAr = "التصميم البصري",
            functionAr = "تمنح البطاقات والأزرار انحناءات متناسقة (rounded-4 / rounded-pill) وعمقاً عبر الظلال (shadow-sm).",
            usageExample = "<div class=\"card rounded-4 shadow-sm p-3\">محتوى</div>"
        ),
        ProgrammingSymbolEntry(
            id = "sym_bs_14",
            track = DiplomaTrack.BOOTSTRAP,
            symbol = "visually-hidden",
            nameAr = "صنف الإخفاء البصري لقارئات الشاشة",
            categoryAr = "إتاحة الوصول",
            functionAr = "يُخفي النص بصرياً مع إبقائه مقروءاً لقارئات الشاشة لدعم إتاحة الوصول الاحترافية.",
            usageExample = "<span class=\"visually-hidden\">جارٍ التحميل...</span>"
        )
    )

    val javascriptSymbols: List<ProgrammingSymbolEntry> = listOf(
        ProgrammingSymbolEntry(
            id = "sym_js_1",
            track = DiplomaTrack.JAVASCRIPT,
            symbol = "=>",
            nameAr = "الدالة السهمية (Arrow Function)",
            categoryAr = "الدوال",
            functionAr = "تُنشئ دالة مختصرة وترث قيمة this من النطاق المحيط تلقائياً، مثالية مع map و filter والأحداث.",
            usageExample = "const doubled = nums.map(n => n * 2);"
        ),
        ProgrammingSymbolEntry(
            id = "sym_js_2",
            track = DiplomaTrack.JAVASCRIPT,
            symbol = "=== / !==",
            nameAr = "المساواة الصارمة (Strict Equality)",
            categoryAr = "المقارنة",
            functionAr = "تقارن القيمة والنوع معاً دون تحويل ضمني للأنواع؛ وهي الخيار الآمن الموصى به دائماً بدل ==.",
            usageExample = "if (status === 200 && role !== 'guest') { open(); }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_js_3",
            track = DiplomaTrack.JAVASCRIPT,
            symbol = "?.",
            nameAr = "الربط الاختياري (Optional Chaining)",
            categoryAr = "أمان البيانات",
            functionAr = "يصل إلى الخصائص المتداخلة أو الدوال بأمان ويُعيد undefined بدل رمي TypeError عند غياب كائن.",
            usageExample = "const city = student?.address?.city;"
        ),
        ProgrammingSymbolEntry(
            id = "sym_js_4",
            track = DiplomaTrack.JAVASCRIPT,
            symbol = "??",
            nameAr = "معامل الدمج الفارغ (Nullish Coalescing)",
            categoryAr = "أمان البيانات",
            functionAr = "يعود للقيمة الافتراضية فقط عند null أو undefined، محافظاً على القيم الصالحة مثل 0 و \"\" و false.",
            usageExample = "const retries = config.retries ?? 3;"
        ),
        ProgrammingSymbolEntry(
            id = "sym_js_5",
            track = DiplomaTrack.JAVASCRIPT,
            symbol = "...",
            nameAr = "معامل النشر والتجميع (Spread & Rest)",
            categoryAr = "المصفوفات والكائنات",
            functionAr = "ينسخ ويدمج المصفوفات والكائنات دون تعديل الأصل، ويجمع المعاملات المتبقية في الدوال.",
            usageExample = "const updated = { ...user, active: true };"
        ),
        ProgrammingSymbolEntry(
            id = "sym_js_6",
            track = DiplomaTrack.JAVASCRIPT,
            symbol = "`\${ }`",
            nameAr = "القوالب النصية (Template Literals)",
            categoryAr = "النصوص",
            functionAr = "تُكتب بعلامة Backtick (`) لتضمين التعبيرات والمتغيرات وإنشاء نصوص متعددة الأسطر بسهولة.",
            usageExample = "const msg = `مرحباً \${user.name}، نقاطك \${xp}!`;"
        ),
        ProgrammingSymbolEntry(
            id = "sym_js_7",
            track = DiplomaTrack.JAVASCRIPT,
            symbol = "{ a, b } / [x, y]",
            nameAr = "تفكيك الكائنات والمصفوفات (Destructuring)",
            categoryAr = "المتغيرات",
            functionAr = "يستخرج خصائص الكائن أو عناصر المصفوفة مباشرة إلى متغيرات مستقلة في سطر واحد نظيف.",
            usageExample = "const { title, level = 'beginner' } = lesson;"
        ),
        ProgrammingSymbolEntry(
            id = "sym_js_8",
            track = DiplomaTrack.JAVASCRIPT,
            symbol = "#field",
            nameAr = "الحقول والدوال الخاصة في الكلاسات",
            categoryAr = "البرمجة الكائنية",
            functionAr = "يفرض رمز المربع (#) خصوصية حقيقية على الحقل أو الدالة داخل class ويمنع الوصول لها من الخارج.",
            usageExample = "class Wallet { #balance = 0; get balance() { return this.#balance; } }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_js_9",
            track = DiplomaTrack.JAVASCRIPT,
            symbol = "??= / &&= / ||=",
            nameAr = "معاملات الإسناد المنطقي",
            categoryAr = "الإسناد الحديث",
            functionAr = "تُسند القيمة الجديدة شرطياً فقط عند كون المتغير فارغاً (??=) أو صادقاً (&&=) أو كاذباً (||=).",
            usageExample = "settings.lang ??= 'ar';"
        ),
        ProgrammingSymbolEntry(
            id = "sym_js_10",
            track = DiplomaTrack.JAVASCRIPT,
            symbol = "&& / || / !",
            nameAr = "المعاملات المنطقية والتقييم القصير",
            categoryAr = "المنطق",
            functionAr = "تربط الشروط المنطقية (و / أو / نفي) وتدعم التقييم القصير (Short-Circuiting) في التعبيرات.",
            usageExample = "const canEnter = isSignedIn && !isBanned;"
        ),
        ProgrammingSymbolEntry(
            id = "sym_js_11",
            track = DiplomaTrack.JAVASCRIPT,
            symbol = "? :",
            nameAr = "المعامل الشرطي الثلاثي (Ternary)",
            categoryAr = "التحكم بالتدفق",
            functionAr = "يختار بين قيمتين أو تعبيرين بناءً على شرط منطقي داخل سطر واحد.",
            usageExample = "const badge = passed ? 'مجتاز' : 'قيد الدراسة';"
        ),
        ProgrammingSymbolEntry(
            id = "sym_js_12",
            track = DiplomaTrack.JAVASCRIPT,
            symbol = "function*",
            nameAr = "نجمة الدالة المولّدة (Generator)",
            categoryAr = "التدفقات والتكرار",
            functionAr = "تُنشئ دالة قابلة للتوقف والاستئناف عبر yield لإنتاج القيم تدريجياً عند الطلب.",
            usageExample = "function* ids() { let i = 1; while (true) yield i++; }"
        ),
        ProgrammingSymbolEntry(
            id = "sym_js_13",
            track = DiplomaTrack.JAVASCRIPT,
            symbol = "/pattern/g",
            nameAr = "التعبير النمطي (RegExp Literal)",
            categoryAr = "معالجة النصوص",
            functionAr = "يبحث أو يتحقق أو يستبدل الأنماط داخل النصوص مثل البريد الإلكتروني وأرقام الهواتف.",
            usageExample = "const isEmail = /^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$/.test(email);"
        ),
        ProgrammingSymbolEntry(
            id = "sym_js_14",
            track = DiplomaTrack.JAVASCRIPT,
            symbol = "**",
            nameAr = "معامل القوة الأسّية (Exponentiation)",
            categoryAr = "العمليات الحسابية",
            functionAr = "يرفع العدد الأيسر إلى أسّ العدد الأيمن ببديل أوضح وأقصر من Math.pow().",
            usageExample = "const kb = 2 ** 10; // 1024"
        ),
        ProgrammingSymbolEntry(
            id = "sym_js_15",
            track = DiplomaTrack.JAVASCRIPT,
            symbol = "[key]",
            nameAr = "الوصول الديناميكي والمفاتيح المحسوبة",
            categoryAr = "الكائنات",
            functionAr = "يتيح قراءة أو إنشاء خاصية في كائن باستخدام قيمة متغير ديناميكي وقت التشغيل.",
            usageExample = "const key = 'python';\nconst stats = { [key]: 30 };"
        ),
        ProgrammingSymbolEntry(
            id = "sym_js_16",
            track = DiplomaTrack.JAVASCRIPT,
            symbol = "// و /* */",
            nameAr = "التعليقات السطرية ومتعددة الأسطر",
            categoryAr = "التوثيق",
            functionAr = "تشرح الكود وتوثّق الدوال (خاصة صيغة JSDoc /** ... */) دون التأثير على التنفيذ.",
            usageExample = "// جلب قائمة الدبلومات من الخادم"
        )
    )
}
