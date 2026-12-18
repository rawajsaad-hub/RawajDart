package com.example.data.curriculum

internal val cssIntermediateLessons: List<DartLesson> = listOf(
    DartLesson(
        id = "css_i1",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 1,
        title = "التخطيط المرن Flexbox للمحاذاة وتوزيع العناصر",
        subtitle = "إتقان المحور الرئيسي والمتقاطع و justify-content و align-items و flex-wrap و gap",
        durationMinutes = 20,
        coreConcept = "يمنحك Flexbox تحكماً فورياً في توزيع ومحاذاة العناصر على محور واحد (صف أو عمود)، مما يجعله الخيار الأول لأشرطة التنقل وصفوف الأزرار والبطاقات المرنة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "المحور الرئيسي (Main Axis) والمحور المتقاطع (Cross Axis)",
                explanation = "تحدد flex-direction اتجاه المحور الرئيسي (row أو column). تضبط justify-content التوزيع على المحور الرئيسي (space-between, center)، بينما تضبط align-items المحاذاة على المحور العمودي عليه.",
                tip = "لتوسيط عنصر أفقياً وعمودياً داخل حاوية يكفي 3 أسطر: display: flex; justify-content: center; align-items: center;."
            ),
            DeepDiveSection(
                title = "ثلاثية المرونة: flex-grow و flex-shrink و flex-basis",
                explanation = "الاختصار flex: 1 1 240px يعني أن العنصر يبدأ بأساس 240px، ويمكنه التمدد لملء الفراغ (grow: 1) والانكماش عند ضيق الشاشة (shrink: 1)، مع تفعيل flex-wrap: wrap على الحاوية.",
                tip = "استخدم min-width: 0 على ابن flex يحتوي نصاً طويلاً حتى يعمل قص النص ellipsis دون كسر العرض."
            ),
            DeepDiveSection(
                title = "المسافات النظيفة عبر gap والدفع بالهامش التلقائي",
                explanation = "الخاصية gap تفصل بين عناصر Flexbox دون إضافة هوامش زائدة على الحواف الخارجية، كما يدفع margin-inline-start: auto آخر عنصر إلى أقصى الطرف المقابل في شريط التنقل.",
                tip = "يعكس Flexbox اتجاه الصف تلقائياً في الصفحات العربية dir=\"rtl\" دون أي تعديل إضافي."
            )
        ),
        codeExample = """
.navbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  padding: 12px 20px;
}
.nav-links {
  display: flex;
  gap: 16px;
}
.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.hero-actions > button {
  flex: 1 1 180px;
}
        """.trimIndent(),
        expectedOutput = "شريط تنقل متوازن وصف أزرار مرنة تتوزع وتلتف تلقائياً",
        quiz = LessonQuiz(
            question = "أي خاصية في Flexbox تتحكم بمحاذاة العناصر على المحور الرئيسي (Main Axis)؟",
            options = listOf("justify-content", "align-items", "flex-wrap", "place-self"),
            correctIndex = 0,
            explanationAr = "الخاصية justify-content تتحكم بتوزيع العناصر على المحور الرئيسي، بينما align-items على المحور المتقاطع."
        ),
        track = DiplomaTrack.CSS
    ),
    DartLesson(
        id = "css_i2",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 2,
        title = "التخطيط الشبكي CSS Grid والشبكات ثنائية الأبعاد",
        subtitle = "بناء شبكات ديناميكية باستخدام repeat و minmax و grid-template-areas و subgrid",
        durationMinutes = 22,
        coreConcept = "يتفوق CSS Grid في بناء التخطيطات ثنائية الأبعاد (صفوف وأعمدة معاً) مثل شبكات الدبلومات ولوحات التحكم؛ وبسطر واحد يمكنك إنشاء شبكة متجاوبة تتكيف مع كل شاشة دون حتى استعلام @media.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الشبكة الذكية بسطر واحد (auto-fit & minmax)",
                explanation = "القاعدة grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)) تنشئ أكبر عدد ممكن من الأعمدة بعرض لا يقل عن 220px وتوزع المساحة المتبقية بالتساوي عبر وحدة الكسر fr.",
                tip = "استخدم minmax(min(240px, 100%), 1fr) لمنع أي تمرير أفقي على الشاشات الصغيرة جداً."
            ),
            DeepDiveSection(
                title = "تخطيط الصفحات بالأسماء (grid-template-areas)",
                explanation = "يمكنك رسم خريطة مرئية لتخطيط الصفحة بـ grid-template-areas مثل header و sidebar و main و footer، ثم إسناد كل قسم عبر grid-area، وتغيير الخريطة كاملة على الهاتف بسطور معدودة.",
                tip = "استخدم place-items: center كاختصار أنيق لتوسيط محتوى جميع خلايا الشبكة أفقياً وعمودياً."
            ),
            DeepDiveSection(
                title = "محاذاة البطاقات المتداخلة عبر subgrid",
                explanation = "عندما تختلف أطوال العناوين داخل بطاقات متجاورة، يتيح grid-template-rows: subgrid للأبناء مشاركة خطوط صفوف الشبكة الأم فتتساوى أزرار أسفل كل البطاقات على خط واحد.",
                tip = "يمكن جعل بطاقة مميزة تمتد على عمودين عبر grid-column: span 2."
            )
        ),
        codeExample = """
.diploma-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(220px, 100%), 1fr));
  gap: 16px;
}
.dashboard-layout {
  display: grid;
  grid-template-columns: 260px 1fr;
  grid-template-areas:
    "header header"
    "sidebar main";
  gap: 20px;
}
.featured-tile {
  grid-column: span 2;
}
        """.trimIndent(),
        expectedOutput = "شبكة دبلومات مرنة تتوزع تلقائياً مع تخطيط لوحة تحكم بمساحات مسماة",
        quiz = LessonQuiz(
            question = "ماذا تعني القيمة repeat(auto-fit, minmax(220px, 1fr)) في CSS Grid؟",
            options = listOf(
                "توزيع أعمدة مرنة لا يقل عرض الواحد عن 220px وتتمدد لتملأ الصف تلقائياً",
                "إنشاء عمودين ثابتين فقط",
                "تحديد ارتفاع الصف بـ 220px",
                "إخفاء العناصر الزائدة عن الصف"
            ),
            correctIndex = 0,
            explanationAr = "تجمع auto-fit مع minmax لإنشاء شبكة متجاوبة تضبط عدد الأعمدة تلقائياً حسب العرض المتاح."
        ),
        track = DiplomaTrack.CSS
    ),
    DartLesson(
        id = "css_i3",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 3,
        title = "التصميم المتجاوب واستعلامات الوسائط والحاويات (@media & @container)",
        subtitle = "منهجية Mobile-First واستعلامات تفضيلات المستخدم و Container Queries",
        durationMinutes = 20,
        coreConcept = "التصميم المتجاوب يبدأ من شاشة الهاتف أولاً (Mobile-First) ثم يتوسع للشاشات اللوحية والمكتبية؛ وتضيف استعلامات الحاوية @container قدرة المكون على التكيف مع عرض حاويته الخاصة لا عرض الشاشة فقط.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "منهجية Mobile-First وكتابة استعلامات @media الحديثة",
                explanation = "نكتب التصميم الافتراضي لعمود واحد مريح على الهاتف، ثم نضيف نقاط التوقف التصاعدية باستخدام @media (width >= 768px) و @media (width >= 1024px) بصياغة النطاق الحديثة الواضحة.",
                tip = "اجعل نقاط التوقف مبنية على احتياج المحتوى نفسه لا على مقاس هاتف بعينه."
            ),
            DeepDiveSection(
                title = "استعلامات تفضيلات النظام والمستخدم",
                explanation = "يتيح CSS التجاوب مع إعدادات جهاز المستخدم عبر @media (prefers-color-scheme: dark) للوضع الداكن، و@media (prefers-reduced-motion: reduce) لتقليل الحركة، و@media (hover: hover) لأجهزة الفأرة.",
                tip = "لا تعتمد على :hover وحده لكشف معلومات مهمة لأن شاشات اللمس لا تملك مؤشراً عائماً."
            ),
            DeepDiveSection(
                title = "استعلامات الحاوية (@container Queries)",
                explanation = "بإضافة container-type: inline-size على الحاوية، تستطيع البطاقة تغيير تخطيطها من عمودي إلى أفقي بمجرد اتساع حاويتها عبر @container (min-width: 420px) أينما وُضعت في الصفحة.",
                tip = "استعلامات الحاوية تجعل المكونات قابلة لإعادة الاستخدام في الشريط الجانبي والمحتوى الرئيسي معاً."
            )
        ),
        codeExample = """
.card-host {
  container-type: inline-size;
}
.lesson-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
@container (min-width: 420px) {
  .lesson-card {
    flex-direction: row;
    align-items: center;
  }
}
@media (width >= 768px) {
  .courses-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}
        """.trimIndent(),
        expectedOutput = "بطاقة تتكيف مع عرض حاويتها بـ @container وشبكة تتوسع بـ @media",
        quiz = LessonQuiz(
            question = "ما الفرق الأساسي بين @container و @media في التصميم المتجاوب؟",
            options = listOf(
                "@container يقيس أبعاد الحاوية الأب للمكون بينما @media يقيس نافذة المتصفح",
                "@container يعمل للصور فقط",
                "@media لا يدعم الهواتف",
                "كلاهما متطابق تماماً"
            ),
            correctIndex = 0,
            explanationAr = "استعلام الحاوية @container يتيح لكل مكون التجاوب مع المساحة المخصصة له بغض النظر عن حجم الشاشة الكلي."
        ),
        track = DiplomaTrack.CSS
    ),
    DartLesson(
        id = "css_i4",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 4,
        title = "المحددات المركبة والأصناف والعناصر الزائفة",
        subtitle = "استهداف الحالات التفاعلية بـ :focus-visible و :nth-child و ::before/::after",
        durationMinutes = 19,
        coreConcept = "تتيح لك المحددات المركبة والأصناف الزائفة (Pseudo-classes) والعناصر الزائفة (Pseudo-elements) تنسيق حالات التفاعل والتناوب والزخارف بدقة فائقة دون إضافة وسوم HTML زائدة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "المحددات التركيبية (Combinators)",
                explanation = "المسافة (A B) تستهدف أي حفيد، والرمز (A > B) يستهدف الابن المباشر فقط، والرمز (A + B) يستهدف الشقيق التالي مباشرة، بينما (A ~ B) يستهدف جميع الأشقاء اللاحقين.",
                tip = "تفضيل محدد الابن المباشر (>) يمنع تسرب التنسيقات إلى عناصر متداخلة عن طريق الخطأ."
            ),
            DeepDiveSection(
                title = "الأصناف الزائفة للحالات والترتيب",
                explanation = "استخدم :hover و :active للتفاعل، و:focus-visible لإظهار إطار تركيز واضح لمستخدمي لوحة المفاتيح دون إزعاج نقرات الفأرة، و:nth-child(even) لتلوين صفوف الجداول بالتناوب.",
                tip = "تجنب outline: none دون توفير بديل واضح عبر :focus-visible للحفاظ على إمكانية الوصول."
            ),
            DeepDiveSection(
                title = "العناصر الزائفة ::before و ::after و ::marker",
                explanation = "تنشئ ::before و ::after عنصرين افتراضيين داخل العنصر (بشرط وجود خاصية content: \"\") لإضافة خطوط تزيينية أو شارات أو أيقونات خفيفة، بينما ::marker تنسق نقاط وأرقام القوائم.",
                tip = "لا تضع نصوصاً معلوماتية مهمة داخل content في ::before لأن بعض التقنيات لا تقرؤها."
            )
        ),
        codeExample = """
.primary-btn:hover {
  filter: brightness(1.08);
}
.primary-btn:focus-visible {
  outline: 3px solid #d98a1a;
  outline-offset: 3px;
}
.data-table tbody tr:nth-child(even) {
  background-color: #f6f1f8;
}
.section-title::after {
  content: "";
  display: block;
  width: 48px;
  height: 4px;
  border-radius: 99px;
  background: #551465;
  margin-top: 6px;
}
        """.trimIndent(),
        expectedOutput = "زر بإطار تركيز focus-visible وجدول مخطط وعنوان بخط زخرفي ::after",
        quiz = LessonQuiz(
            question = "ما الشرط الإلزامي لكي يظهر العنصر الزائف ::before أو ::after على الصفحة؟",
            options = listOf("تحديد خاصية content", "إضافة z-index", "استخدام position: fixed", "إضافة border"),
            correctIndex = 0,
            explanationAr = "لن يُرسم العنصر الزائف ::before أو ::after أبداً ما لم تُعرّف له الخاصية content (حتى لو كانت فارغة \"\")."
        ),
        track = DiplomaTrack.CSS
    ),
    DartLesson(
        id = "css_i5",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 5,
        title = "الخصائص المنطقية ودعم RTL وتنسيق الوسائط والنماذج",
        subtitle = "استخدام margin-inline و padding-block و accent-color و aspect-ratio و object-fit",
        durationMinutes = 18,
        coreConcept = "الخصائص المنطقية في CSS الحديثة تجعل تصميمك يدعم العربية (RTL) والإنجليزية (LTR) بنفس ملف CSS الواحد تلقائياً، كما تبسّط aspect-ratio و object-fit و accent-color تنسيق الصور والنماذج.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الخصائص المنطقية (Logical Properties) لثنائية RTL و LTR",
                explanation = "استبدل margin-right و margin-left بـ margin-inline-start و margin-inline-end، واستبدل padding-top/bottom بـ padding-block، وborder-right بـ border-inline-start فتنعكس الواجهة تلقائياً عند تغيير اللغة.",
                tip = "استخدم text-align: start بدلاً من text-align: right لدعم اللغتين بملف واحد."
            ),
            DeepDiveSection(
                title = "تثبيت نسب الصور والفيديو بـ aspect-ratio و object-fit",
                explanation = "الخاصية aspect-ratio: 16 / 9 تحفظ تناسب البطاقة في كل المقاسات، ومع object-fit: cover و object-position: top تُملأ الصورة دون مطّ أو تشويه للوجوه.",
                tip = "تغني aspect-ratio عن حيلة padding-top: 56.25% القديمة بالكامل."
            ),
            DeepDiveSection(
                title = "تنسيق عناصر النماذج الحديثة بسهولة",
                explanation = "تُلوّن الخاصية accent-color: #551465 مربعات الاختيار checkbox و radio وأشرطة التمرير range بهوية تطبيقك بسطر واحد، كما تستهدف :valid و :invalid و :placeholder-shown حالات الإدخال.",
                tip = "أضف caret-color لتلوين مؤشر الكتابة داخل الحقول بما يناسب هوية موقعك."
            )
        ),
        codeExample = """
.callout-box {
  border-inline-start: 4px solid #551465;
  padding-block: 14px;
  padding-inline: 18px;
  text-align: start;
}
.course-thumb {
  width: 100%;
  aspect-ratio: 16 / 9;
  object-fit: cover;
  border-radius: 14px;
}
.enroll-form input {
  accent-color: #551465;
  caret-color: #551465;
}
        """.trimIndent(),
        expectedOutput = "صندوق تنبيه داعم لـ RTL/LTR وصورة بنسبة 16:9 ونموذج بلون هوية موحد",
        quiz = LessonQuiz(
            question = "ما البديل المنطقي الحديث لـ border-right في موقع عربي ليدعم RTL و LTR تلقائياً؟",
            options = listOf("border-inline-start", "border-rtl", "border-start-x", "border-block-left"),
            correctIndex = 0,
            explanationAr = "الخاصية border-inline-start تطبق الإطار في بداية السطر (يميناً في RTL ويساراً في LTR) تلقائياً."
        ),
        track = DiplomaTrack.CSS
    ),
    DartLesson(
        id = "css_i6",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 6,
        title = "التأثيرات البصرية الحديثة والتمرير المتقن (Backdrop, Clip & Scroll Snap)",
        subtitle = "بناء البطاقات الزجاجية backdrop-filter وشرائط التمرير الملتصقة scroll-snap",
        durationMinutes = 18,
        coreConcept = "توفر CSS3 أدوات بصرية متقدمة تعمل على بطاقة الرسوميات مثل التمويه الخلفي backdrop-filter والقص الهندسي clip-path والتمرير المغناطيسي scroll-snap لتقديم تجربة شبيهة بالتطبيقات الأصلية.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "التأثير الزجاجي (Glassmorphism) عبر backdrop-filter",
                explanation = "دمج خلفية نصف شفافة background: rgb(255 255 255 / 0.16) مع backdrop-filter: blur(14px) وإطار أبيض خفيف يخلق بطاقات زجاجية راقية فوق الخلفيات الملونة.",
                tip = "اختبر التباين دائماً للتأكد من بقاء النص واضحاً فوق الخلفية المموهة."
            ),
            DeepDiveSection(
                title = "شرائط التمرير المغناطيسية (CSS Scroll Snap)",
                explanation = "بإضافة scroll-snap-type: x mandatory على السلايدر و scroll-snap-align: center على كل بطاقة، تتوقف البطاقة بنعومة في المنتصف عند السحب دون الحاجة لمكتبة JavaScript.",
                tip = "استخدم scroll-padding-inline لضمان ترك هامش أنيق عند استقرار العنصر الملتصق."
            ),
            DeepDiveSection(
                title = "القص الهندسي clip-path والمرشحات filter",
                explanation = "يمكن قص صور أو أقسام إلى أشكال دائرية أو مائلة عبر clip-path: polygon(...)، كما تتيح filter تطبيق تأثيرات blur و grayscale و brightness على العناصر.",
                tip = "استخدم overscroll-behavior: contain داخل القوائم القابلة للتمرير لمنع تمرير الصفحة الخلفية معها."
            )
        ),
        codeExample = """
.glass-pill {
  background: rgb(255 255 255 / 0.16);
  backdrop-filter: blur(12px);
  border: 1px solid rgb(255 255 255 / 0.28);
  border-radius: 18px;
  padding: 16px;
}
.carousel-track {
  display: flex;
  gap: 14px;
  overflow-x: auto;
  scroll-snap-type: x mandatory;
  overscroll-behavior-x: contain;
}
.carousel-slide {
  flex: 0 0 85%;
  scroll-snap-align: center;
}
        """.trimIndent(),
        expectedOutput = "بطاقة زجاجية مموهة وسلايدر أفقي يتوقف بنعومة عند كل شريحة",
        quiz = LessonQuiz(
            question = "أي خاصية تجعل الخلفية الواقعة خلف بطاقة نصف شفافة تظهر مموهة (تأثير زجاجي)؟",
            options = listOf("backdrop-filter: blur()", "filter: glass()", "background-blur: 12px", "opacity-blur: 0.5"),
            correctIndex = 0,
            explanationAr = "الخاصية backdrop-filter تطبق المرشحات مثل blur() على المنطقة الواقعة خلف العنصر الشفاف."
        ),
        track = DiplomaTrack.CSS
    )
)
