package com.example.data.curriculum

internal val cssAdvancedLessons: List<DartLesson> = listOf(
    DartLesson(
        id = "css_a1",
        levelId = LevelId.ADVANCED,
        orderInLevel = 1,
        title = "متغيرات CSS المخصصة وبناء أنظمة التصميم والثيم الداكن",
        subtitle = "توحيد Design Tokens داخل :root وتبديل الثيمات بسلاسة مع @property",
        durationMinutes = 20,
        coreConcept = "المتغيرات المخصصة في CSS (--token) حية داخل المتصفح وتخضع للتعاقب والوراثة؛ مما يتيح بناء نظام تصميم موحد وتبديل الوضع الفاتح والداكن أو ألوان العلامة بتحديث قيم الجذر فقط.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "طبقات الرموز التصميمية (Design Tokens)",
                explanation = "افصل الألوان الأساسية (--plum-700) عن الألوان الدلالية (--surface-bg, --text-primary, --accent) داخل :root، ومرر قيمة احتياطية عند القراءة عبر var(--accent, #551465).",
                tip = "تبديل الثيم الداكن عبر [data-theme=\"dark\"] يعيد تعريف الرموز الدلالية فقط دون تعديل أي مكون."
            ),
            DeepDiveSection(
                title = "دعم الوضع الداكن الأصلي بـ color-scheme و light-dark()",
                explanation = "إضافة color-scheme: light dark يكيّف أشرطة التمرير وعناصر النماذج الأصلية مع الثيم، والدالة الحديثة light-dark(#ffffff, #16111c) تختار اللون المناسب تلقائياً بسطر واحد.",
                tip = "احفظ المسافات والانحناءات (--radius-md, --space-4) كمتغيرات أيضاً لتوحيد إيقاع الواجهة."
            ),
            DeepDiveSection(
                title = "تعريف أنواع المتغيرات بـ @property",
                explanation = "قاعدة @property تمنح المتغير نوعاً صريحاً مثل syntax: \"<color>\" أو \"<angle>\"، مما يمكّن المتصفح من عمل انتقال حركي (transition) سلس حتى داخل التدرجات اللونية.",
                tip = "يمكن قراءة وتعديل متغيرات CSS لحظياً من JavaScript عبر element.style.setProperty()."
            )
        ),
        codeExample = """
:root {
  color-scheme: light dark;
  --brand-plum: #551465;
  --brand-gold: #d98a1a;
  --surface: #ffffff;
  --on-surface: #1d1023;
  --radius-card: 20px;
}
[data-theme="dark"] {
  --surface: #1a1024;
  --on-surface: #f4eef8;
}
.surface-card {
  background: var(--surface);
  color: var(--on-surface);
  border-radius: var(--radius-card);
  border: 1px solid color-mix(in srgb, var(--brand-plum) 25%, transparent);
}
        """.trimIndent(),
        expectedOutput = "نظام تصميم كامل بمتغيرات دلالية يدعم الوضع الفاتح والداكن فوراً",
        quiz = LessonQuiz(
            question = "ما فائدة القيمة الثانية داخل var(--brand-color, #551465)؟",
            options = listOf(
                "تُستخدم كقيمة احتياطية إذا لم يكن المتغير --brand-color معرّفاً",
                "تمثل اللون في الوضع الداكن فقط",
                "تحدد لون الإطار الخارجي",
                "تُدمج مع اللون الأول بنسبة 50%"
            ),
            correctIndex = 0,
            explanationAr = "الوسيط الثاني في دالة var() هو قيمة احتياطية (Fallback) تُفعّل تلقائياً عند غياب المتغير."
        ),
        track = DiplomaTrack.CSS
    ),
    DartLesson(
        id = "css_a2",
        levelId = LevelId.ADVANCED,
        orderInLevel = 2,
        title = "التحويلات والانتقالات الحركية عالية الأداء (Transform & Transition)",
        subtitle = "تحقيق 60 إطاراً في الثانية بتحريك transform و opacity ومنحنيات cubic-bezier",
        durationMinutes = 19,
        coreConcept = "الحركة المدروسة تمنح المستخدم تغذية راجعة واضحة وتجعل الواجهة حية؛ وللحصول على نعومة فائقة دون تقطيع يجب تحريك الخصائص المعالجة على معالج الرسوميات (GPU) فقط.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "قاعدة الأداء الذهبية: transform و opacity فقط",
                explanation = "تحريك خصائص مثل width أو top أو margin يجبر المتصفح على إعادة حساب تخطيط الصفحة (Reflow/Layout) في كل إطار، بينما تحريك transform و opacity يعمل مباشرة في طبقة التركيب (Composite) بسلاسة 60fps.",
                tip = "تجنب transition: all؛ حدد الخصائص المتحركة صراحة مثل transition: transform 0.25s ease, opacity 0.25s ease."
            ),
            DeepDiveSection(
                title = "منحنيات التسارع المخصصة (Easing & cubic-bezier)",
                explanation = "الانتقال الخطي linear يبدو آلياً، بينما تمنح cubic-bezier(0.22, 1, 0.36, 1) انطلاقة سريعة وتوقفاً ناعماً طبيعياً يليق ببطاقات وأزرار التطبيقات الاحترافية.",
                tip = "حافظ على مدة الانتقالات التفاعلية الصغيرة بين 150ms و 300ms لتبدو سريعة الاستجابة."
            ),
            DeepDiveSection(
                title = "التحويلات ثنائية وثلاثية الأبعاد والخصائص المستقلة",
                explanation = "يمكن اليوم كتابة translate و scale و rotate كخصائص مستقلة دون الحاجة لإعادة كتابة سلسلة transform كاملة عند hover، كما يضبط transform-origin نقطة الارتكاز.",
                tip = "لا تضف will-change: transform لكل العناصر؛ استخدمها بحذر على العناصر المتحركة باستمرار فقط."
            )
        ),
        codeExample = """
.interactive-card {
  transition:
    transform 240ms cubic-bezier(0.22, 1, 0.36, 1),
    box-shadow 240ms ease;
}
.interactive-card:hover {
  transform: translateY(-6px) scale(1.01);
  box-shadow: 0 18px 34px rgb(85 20 101 / 0.2);
}
.interactive-card:active {
  transform: translateY(-1px) scale(0.99);
}
        """.trimIndent(),
        expectedOutput = "بطاقة تفاعلية ترتفع بنعومة فائقة وتستجيب للضغط بأداء 60fps",
        quiz = LessonQuiz(
            question = "ما الخاصيتان الأفضل أداءً للتحريك في CSS دون التسبب بإعادة حساب التخطيط (Layout Reflow)؟",
            options = listOf("transform و opacity", "width و height", "top و left", "margin و padding"),
            correctIndex = 0,
            explanationAr = "الخاصيتان transform و opacity تُعالجان في مرحلة التركيب على GPU فتمنحان حركة ناعمة عالية الأداء."
        ),
        track = DiplomaTrack.CSS
    ),
    DartLesson(
        id = "css_a3",
        levelId = LevelId.ADVANCED,
        orderInLevel = 3,
        title = "الرسوم المتحركة المتقدمة بـ @keyframes واحترام تفضيل الحركة",
        subtitle = "بناء أنيميشن متعدد المراحل و animation-fill-mode و prefers-reduced-motion",
        durationMinutes = 20,
        coreConcept = "عندما تحتاج حركة متعددة الخطوات أو مؤثرات تحميل (Skeleton Shimmer) أو ظهور متتابع للبطاقات، تمنحك قاعدة @keyframes تحكماً كاملاً بالجدول الزمني للحركة مع احترام راحة المستخدم.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "بناء جدول زمني دقيق بـ @keyframes",
                explanation = "نعرّف مراحل الحركة بنسب مئوية (0%, 50%, 100%) ثم نربطها بالعنصر عبر animation مع المدة والمنحنى والتكرار، وanimation-fill-mode: both يحافظ على حالة البداية والنهاية.",
                tip = "لظهور متتابع (Stagger) لبطاقات القائمة، مرر --delay مختلفاً لكل بطاقة في animation-delay."
            ),
            DeepDiveSection(
                title = "حركات التحميل الأنيقة (Pulse & Shimmer)",
                explanation = "يمكن إنشاء مؤشرات تحميل Skeleton خفيفة بـ @keyframes تحرك background-position أو opacity دون صور GIF ثقيلة.",
                tip = "استخدم animation-play-state: paused لإيقاف حركة مستمرة مؤقتاً عند تمرير المؤشر فوقها."
            ),
            DeepDiveSection(
                title = "الالتزام بإتاحة الوصول عبر prefers-reduced-motion",
                explanation = "يعاني بعض المستخدمين من دوار الحركة؛ لذا يجب إيقاف أو تقليص الحركات الكبيرة داخل @media (prefers-reduced-motion: reduce) كمعيار احترافي إلزامي.",
                tip = "احرص أن يظل المحتوى مفهوماً ومكتملاً تماماً حتى عند تعطيل جميع الرسوم المتحركة."
            )
        ),
        codeExample = """
@keyframes fadeSlideUp {
  from {
    opacity: 0;
    transform: translateY(16px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.reveal-card {
  animation: fadeSlideUp 380ms cubic-bezier(0.22, 1, 0.36, 1) both;
}
@media (prefers-reduced-motion: reduce) {
  .reveal-card {
    animation: none;
  }
}
        """.trimIndent(),
        expectedOutput = "حركة ظهور متدرجة للبطاقات تحترم تفضيل تقليل الحركة تلقائياً",
        quiz = LessonQuiz(
            question = "كيف نحترم إعدادات المستخدمين الذين يفضلون تقليل أو إيقاف الحركات في CSS؟",
            options = listOf(
                "باستخدام @media (prefers-reduced-motion: reduce)",
                "بإزالة جميع ملفات CSS",
                "باستخدام animation-safe: true",
                "بتقليل شفافية العنصر فقط"
            ),
            correctIndex = 0,
            explanationAr = "استعلام prefers-reduced-motion يتيح تعطيل أو تبسيط الحركات تلقائياً لمن فعّل تقليل الحركة في نظامه."
        ),
        track = DiplomaTrack.CSS
    ),
    DartLesson(
        id = "css_a4",
        levelId = LevelId.ADVANCED,
        orderInLevel = 4,
        title = "معمارية CSS الحديثة وطبقات التعاقب (@layer و Nesting و BEM)",
        subtitle = "تنظيم المشاريع الكبيرة بـ @layer والتداخل الأصلي CSS Nesting دون فوضى",
        durationMinutes = 20,
        coreConcept = "في التطبيقات الكبيرة تصبح إدارة أولوية ملفات CSS تحدياً حقيقياً؛ وتحل طبقات التعاقب @layer والتداخل الأصلي (Native CSS Nesting) ومنهجية BEM هذه المشكلة بأناقة دون أدوات بناء معقدة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "طبقات التعاقب القياسية (@layer)",
                explanation = "الإعلان المسبق @layer reset, tokens, base, components, utilities يحدد أولوية الطبقات بوضوح تام؛ فتتفوق طبقة utilities دائماً على components حتى لو كان محدد components أعلى وزناً.",
                tip = "أي قاعدة خارج @layer تملك أولوية أعلى من القواعد داخل الطبقات؛ لذا ضع كامل معمارية مشروعك داخل طبقات."
            ),
            DeepDiveSection(
                title = "التداخل الأصلي في CSS (Native CSS Nesting)",
                explanation = "تدعم المتصفحات الحديثة كتابة القواعد المتداخلة وحالات &:hover واستعلامات @media داخل كتلة المكون مباشرة باستخدام الرمز & دون الحاجة لمُصرّف Sass.",
                tip = "لا تتجاوز مستويين أو ثلاثة من التداخل حتى لا يصبح المحدد طويلاً وصعب التتبع."
            ),
            DeepDiveSection(
                title = "تسمية الأصناف الواضحة (BEM Architecture)",
                explanation = "تعتمد BEM على ثلاثية: المكون (.card)، العنصر (.card__title)، والحالة المعدّلة (.card--featured)، مما يمنع تصادم الأسماء بين الفرق البرمجية.",
                tip = "اجمع بين @layer لترتيب الطبقات و BEM لتسمية المكونات للحصول على كود قابل للتوسع."
            )
        ),
        codeExample = """
@layer reset, base, components, utilities;

@layer components {
  .diploma-card {
    background: var(--surface, #ffffff);
    padding: 18px;
    border-radius: 16px;

    & .diploma-card__title {
      font-weight: 700;
    }
    &:hover {
      transform: translateY(-3px);
    }
  }
}
@layer utilities {
  .sr-only {
    position: absolute;
    width: 1px;
    height: 1px;
    overflow: hidden;
  }
}
        """.trimIndent(),
        expectedOutput = "معمارية CSS مقسمة لطبقات @layer مع تداخل أصلي وتسمية BEM نظيفة",
        quiz = LessonQuiz(
            question = "في الإعلان @layer base, components, utilities; أي طبقة تفوز عند تعارض خاصية بين قاعدتين؟",
            options = listOf("utilities", "base", "components", "تُلغى القاعدتان"),
            correctIndex = 0,
            explanationAr = "الطبقة المذكورة أخيراً في إعلان @layer (هنا utilities) تملك الأولوية الأعلى."
        ),
        track = DiplomaTrack.CSS
    ),
    DartLesson(
        id = "css_a5",
        levelId = LevelId.ADVANCED,
        orderInLevel = 5,
        title = "محددات ودوال CSS الحديثة فائقة القوة (:has() و :is() و color-mix())",
        subtitle = "استهداف العنصر الأب بـ :has() وتوليد الألوان المشتقة تلقائياً بـ color-mix()",
        durationMinutes = 19,
        coreConcept = "أضافت CSS الحديثة قدرات كانت تتطلب JavaScript سابقاً؛ أبرزها محدد الأب العلائقي :has() الذي يغيّر تصميم الحاوية حسب ما بداخلها، ودالة color-mix() لتوليد تدرجات وشفافيات ذكية من لون واحد.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "محدد الأب العلائقي (:has())",
                explanation = "يتيح .card:has(img) تنسيق البطاقة فقط إذا احتوت على صورة، ويتيح .field:has(input:invalid) تلوين حدود الحقل والتسمية معاً بالأحمر عند وجود خطأ دون سطر JavaScript واحد.",
                tip = "يمكن استخدام :has(:checked) لبناء مفاتيح تبديل وتصفيات تفاعلية خالصة بـ CSS."
            ),
            DeepDiveSection(
                title = "اختصار المحددات والتحكم بالوزن عبر :is() و :where()",
                explanation = "تختصر :is(h1, h2, h3) تكرار القواعد الطويلة وتأخذ وزن أقوى محدد بداخلها، بينما تؤدي :where(h1, h2, h3) نفس الاختصار مع وزن صفري تماماً (0,0,0).",
                tip = "كلاهما متسامح (Forgiving Selector List) فلا يتعطل السطر بأكمله إذا لم يفهم المتصفح محددًا واحداً داخله."
            ),
            DeepDiveSection(
                title = "مزج الألوان الديناميكي بـ color-mix()",
                explanation = "الدالة color-mix(in oklch, var(--brand-plum) 15%, white) تولّد لون خلفية ناعم متناسق مع أي لون علامة ديناميكي تلقائياً.",
                tip = "المزج في فضاء الألوان oklch يعطي تدرجات أزهى وأكثر توازناً بصرياً من srgb."
            )
        ),
        codeExample = """
.field:has(input:invalid:not(:placeholder-shown)) {
  border-color: #c62828;
  background: color-mix(in srgb, #c62828 8%, #ffffff);
}
.track-card:has(.badge-new) {
  border: 2px solid var(--brand-gold, #d98a1a);
}
:where(.article-content) :is(h2, h3, h4) {
  color: var(--brand-plum, #551465);
  scroll-margin-top: 84px;
}
        """.trimIndent(),
        expectedOutput = "تنسيق ذكي لحالات الحقول والبطاقات عبر :has() وتوليد ألوان بـ color-mix()",
        quiz = LessonQuiz(
            question = "ماذا يستهدف المحدد .card:has(img) في CSS الحديثة؟",
            options = listOf(
                "كل عنصر .card يحتوي بداخله على وسم <img>",
                "كل صورة موجودة خارج .card",
                "البطاقات الفارغة من الصور فقط",
                "الصور التي تحمل الكلاس .card"
            ),
            correctIndex = 0,
            explanationAr = "المحدد العلائقي :has() يسمح بتطبيق التنسيق على العنصر الأب بناءً على وجود عناصر أو حالات معينة داخله."
        ),
        track = DiplomaTrack.CSS
    ),
    DartLesson(
        id = "css_a6",
        levelId = LevelId.ADVANCED,
        orderInLevel = 6,
        title = "تحسين أداء CSS وإمكانية الوصول والتدقيق قبل الإنتاج",
        subtitle = "استخدام content-visibility و contain ومعايير التباين WCAG و Critical CSS",
        durationMinutes = 20,
        coreConcept = "أداء CSS يؤثر مباشرة على زمن العرض الأول وسلاسة التمرير في الأجهزة المتوسطة؛ ومن خلال الاحتواء (contain) وتأجيل الرسم (content-visibility) وتطبيق معايير التباين واللمس يصبح موقعك جاهزاً للإنتاج العالمي.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تأجيل رسم الأقسام البعيدة بـ content-visibility: auto",
                explanation = "تخبر content-visibility: auto مع contain-intrinsic-size المتصفح بتأجيل حساب التخطيط والرسم للأقسام البعيدة أسفل الصفحة حتى يقترب المستخدم منها، مما يسرّع التحميل الأولي بشكل هائل.",
                tip = "طبّقها على بطاقات القوائم الطويلة أو أقسام التذييل الثقيلة."
            ),
            DeepDiveSection(
                title = "معايير الوصول البصري واللمسي (WCAG & Touch Targets)",
                explanation = "احرص على مساحة لمس لا تقل عن 48px×48px للأزرار والروابط على الهواتف، ونسبة تباين 4.5:1 للنصوص العادية، مع الحفاظ على وضوح الواجهة عند تكبير الخط إلى 200%.",
                tip = "استخدم @media (forced-colors: active) لضمان بقاء الإطارات واضحة في وضع التباين العالي."
            ),
            DeepDiveSection(
                title = "تنظيف CSS الحرجة وتقليل الحجم (Critical CSS & Minification)",
                explanation = "تجنب سلاسل المحددات العميقة غير الضرورية، احذف القواعد غير المستخدمة، ضمّن أنماط أول شاشة (Above-the-fold) بكفاءة، واختبر الموقع عبر Lighthouse لتقليص CLS إلى صفر.",
                tip = "حجز aspect-ratio للصور والبطاقات و font-display: swap هما أقوى سلاحين ضد اهتزاز التخطيط CLS."
            )
        ),
        codeExample = """
.long-curriculum-section {
  content-visibility: auto;
  contain-intrinsic-size: 0 520px;
}
.touch-action-btn {
  min-width: 48px;
  min-height: 48px;
  padding-inline: 18px;
  border-radius: 14px;
  background: #551465;
  color: #ffffff;
}
@media (forced-colors: active) {
  .touch-action-btn {
    border: 2px solid ButtonText;
  }
}
        """.trimIndent(),
        expectedOutput = "أقسام محسّنة الأداء بـ content-visibility وأزرار مطابقة لمعايير اللمس والتباين",
        quiz = LessonQuiz(
            question = "ما فائدة تطبيق content-visibility: auto على أقسام طويلة أسفل الصفحة؟",
            options = listOf(
                "تأجيل تخطيط ورسم الأقسام خارج الشاشة لتسريع العرض الأولي للصفحة",
                "إخفاء القسم نهائياً عن محركات البحث",
                "ضغط الصور داخل القسم تلقائياً",
                "تحويل القسم إلى نافذة منبثقة"
            ),
            correctIndex = 0,
            explanationAr = "الخاصية content-visibility: auto تتخطى أعمال التخطيط والرسم للعناصر غير المرئية حتى تقترب من نافذة العرض."
        ),
        track = DiplomaTrack.CSS
    )
)
