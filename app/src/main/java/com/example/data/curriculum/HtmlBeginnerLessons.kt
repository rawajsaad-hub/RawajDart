package com.example.data.curriculum

internal val htmlBeginnerLessons: List<DartLesson> = listOf(
    DartLesson(
        id = "html_b1",
        levelId = LevelId.BEGINNER,
        orderInLevel = 1,
        title = "هيكل مستند HTML5 وإعدادات الرأس ودعم العربية (RTL)",
        subtitle = "تأسيس الصفحة القياسية باستخدام DOCTYPE و head و meta و body",
        durationMinutes = 16,
        coreConcept = "لغة HTML5 هي البنية الأساسية لكل صفحة ويب؛ يبدأ كل مستند حديث بإعلان <!DOCTYPE html> لتفعيل وضع المعايير القياسية في المتصفح، ثم ينقسم إلى <head> للبيانات الوصفية و<body> للمحتوى الظاهر.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تشريح مستند HTML5 القياسي",
                explanation = "إعلان <!DOCTYPE html> يمنع المتصفح من الدخول في وضع التوافق القديم (Quirks Mode). داخل <html> نضع <head> الذي يحمل الترميز والعنوان والروابط الخارجية، ثم <body> الذي يضم كل ما يراه ويتفاعل معه المستخدم.",
                tip = "اكتب اسم المستند الرئيسي في أي موقع index.html ليكون الصفحة الافتراضية تلقائياً."
            ),
            DeepDiveSection(
                title = "ضبط اللغة العربية والاتجاه (lang & dir)",
                explanation = "إضافة lang=\"ar\" dir=\"rtl\" داخل وسم <html> تضبط اتجاه النصوص والقوائم والجداول من اليمين لليسار تلقائياً، وتساعد قارئات الشاشة على نطق العربية بمخارج صحيحة.",
                tip = "إذا احتجت مقطعاً إنجليزياً وسط نص عربي مثل كود أو رابط، غلفه بوسم <span dir=\"ltr\"> أو <bdi> لمنع تداخل العلامات."
            ),
            DeepDiveSection(
                title = "وسوم meta الأساسية في الرأس",
                explanation = "وسم <meta charset=\"UTF-8\"> يضمن عرض الحروف العربية والرموز دون تشويه، بينما <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\"> يجعل الصفحة متجاوبة مع شاشات الهواتف.",
                tip = "ضع <meta charset=\"UTF-8\"> كأول وسم داخل <head> قبل <title> لضمان قراءة العنوان العربي بشكل سليم."
            )
        ),
        codeExample = """
<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>أكاديمية رواج للويب</title>
</head>
<body>
  <h1>مرحباً بك في دبلوم HTML5 المكثف</h1>
  <p>ابدأ رحلتك في بناء صفحات ويب قياسية وسريعة تدعم اللغة العربية بالكامل.</p>
</body>
</html>
        """.trimIndent(),
        expectedOutput = "صفحة ويب عربية RTL قياسية مع viewport وعنوان رئيسي وفقرة ترحيبية",
        quiz = LessonQuiz(
            question = "ما السمة المستخدمة لضبط اتجاه صفحة HTML للغة العربية من اليمين إلى اليسار؟",
            options = listOf("dir=\"rtl\"", "align=\"right\"", "flow=\"arabic\"", "rtl=\"true\""),
            correctIndex = 0,
            explanationAr = "السمة dir=\"rtl\" داخل وسم <html> تضبط اتجاه الصفحة كاملاً من اليمين إلى اليسار."
        ),
        track = DiplomaTrack.HTML
    ),
    DartLesson(
        id = "html_b2",
        levelId = LevelId.BEGINNER,
        orderInLevel = 2,
        title = "تدرج العناوين وتنسيق النصوص الدلالي والاقتباسات",
        subtitle = "استخدام h1-h6 و strong و em و blockquote و code و time باحتراف",
        durationMinutes = 18,
        coreConcept = "النصوص في HTML5 لا تُكتب لتجميل الشكل فحسب، بل لنقل المعنى والأهمية؛ لذا نميز بين التشديد الدلالي <strong> والتوكيد <em>، وبين الفقرات والاقتباسات والأكواد البرمجية.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "هرمية العناوين h1 إلى h6",
                explanation = "يمثل <h1> العنوان الرئيسي الوحيد للصفحة، تليه <h2> للأقسام الكبرى و<h3> للعناوين الفرعية دون قفز عشوائي بين المستويات، مما يمنح قارئات الشاشة ومحركات البحث خريطة دقيقة للمحتوى.",
                tip = "لا تستخدم <h4> لمجرد أن خطه أصغر؛ استخدم التدرج المنطقي واترك التحكم بالحجم لـ CSS."
            ),
            DeepDiveSection(
                title = "الفرق الدلالي بين strong/em و b/i",
                explanation = "الوسم <strong> يعبر عن أهمية بالغة للنص (مثل تحذير)، و<em> يعبر عن نبرة توكيد تغير معنى الجملة، بينما <b> و <i> للتمييز البصري فقط دون ثقل دلالي.",
                tip = "استخدم <mark> لتمييز كلمات البحث المطابقة، و<abbr title=\"...\"> لشرح الاختصارات التقنية."
            ),
            DeepDiveSection(
                title = "الاقتباسات والأكواد والتواريخ المقروءة آلياً",
                explanation = "للاقتباسات الطويلة نستخدم <blockquote> مع السمة cite، وللأكواد نستخدم <code> داخل <pre> للحفاظ على المسافات، وللتواريخ نستخدم <time datetime=\"2026-12-18\">.",
                tip = "استخدم <kbd> للإشارة إلى اختصارات لوحة المفاتيح مثل <kbd>Ctrl</kbd> + <kbd>S</kbd>."
            )
        ),
        codeExample = """
<article>
  <h1>دليل تنسيق النصوص في HTML5</h1>
  <p>نُشر في <time datetime="2026-12-18">18 ديسمبر 2026</time></p>
  <p>تذكّر أن <strong>الدلالة الصحيحة</strong> أهم من <em>الشكل وحده</em>.</p>
  <blockquote cite="https://developer.mozilla.org">
    <p>بنية HTML النظيفة هي أساس الويب السريع والمتاح للجميع.</p>
  </blockquote>
  <pre><code>&lt;h1&gt;أهلاً بالويب&lt;/h1&gt;</code></pre>
</article>
        """.trimIndent(),
        expectedOutput = "مقال منسق بعناوين متدرجة وتاريخ واقتباس ومقطع كود منسق",
        quiz = LessonQuiz(
            question = "أي وسم يُستخدم لعرض كود برمجي مع الحفاظ على المسافات والأسطر الجديدة كما كُتبت؟",
            options = listOf("<pre> مع <code>", "<p> مع <br>", "<quote>", "<text>"),
            correctIndex = 0,
            explanationAr = "دمج <pre> مع <code> يحافظ على المسافات والأسطر ويعرّف المحتوى ككود برمجي."
        ),
        track = DiplomaTrack.HTML
    ),
    DartLesson(
        id = "html_b3",
        levelId = LevelId.BEGINNER,
        orderInLevel = 3,
        title = "الروابط التشعبية والمسارات والروابط الداخلية الآمنة",
        subtitle = "إتقان وسم <a> والروابط النسبية والمطلقة وروابط الأقسام والبريد",
        durationMinutes = 18,
        coreConcept = "الوسم <a href=\"...\"> هو الجسر الذي يربط صفحات الإنترنت ببعضها، ويدعم التنقل بين الصفحات، والقفز إلى أقسام داخل الصفحة نفسها، وفتح تطبيقات البريد والهاتف وتحميل الملفات.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "المسارات المطلقة مقابل المسارات النسبية",
                explanation = "المسار المطلق يبدأ بالبروتوكول الكامل مثل https://example.com/about، أما المسار النسبي فيُقاس بالنسبة للملف الحالي مثل ./lessons/html.html أو ../index.html للعودة مجلداً للأعلى.",
                tip = "استخدم المسارات النسبية داخل موقعك حتى تعمل الروابط بسلاسة محلياً وعلى الاستضافة."
            ),
            DeepDiveSection(
                title = "الروابط المرساة (#id) وبروتوكولات التواصل",
                explanation = "يمكن القفز مباشرة إلى أي عنصر يحمل id=\"pricing\" عبر <a href=\"#pricing\">. كما يدعم href بروتوكول mailto: للبريد وtel: للاتصال الهاتفي السريع.",
                tip = "أضف السمة download إلى رابط ملف PDF مثل <a href=\"syllabus.pdf\" download> لتحميله مباشرة بدل فتحه."
            ),
            DeepDiveSection(
                title = "أمان الروابط الخارجية (rel=\"noopener noreferrer\")",
                explanation = "عند فتح موقع خارجي في تبويب جديد بـ target=\"_blank\"، أضف rel=\"noopener noreferrer\" لحماية صفحتك من استغلال نافذة window.opener ومنع تسريب رابط الإحالة.",
                tip = "اجعل نص الرابط وصفياً مثل «تحميل خطة الدبلوم PDF» بدل العبارة المبهمة «اضغط هنا»."
            )
        ),
        codeExample = """
<nav aria-label="التنقل السريع">
  <a href="#syllabus">خطة الدبلوم</a> |
  <a href="./projects.html">المشاريع العملية</a> |
  <a href="https://developer.mozilla.org" target="_blank" rel="noopener noreferrer">مرجع MDN</a> |
  <a href="mailto:info@rawaj.edu">راسلنا بالبريد</a>
</nav>
<section id="syllabus">
  <h2>خطة دبلوم HTML5</h2>
  <a href="files/html5-guide.pdf" download>تحميل الدليل بصيغة PDF</a>
</section>
        """.trimIndent(),
        expectedOutput = "شريط روابط يضم رابطاً داخلياً ونسبياً وخارجياً آمناً ورابط بريد وتحميل ملف",
        quiz = LessonQuiz(
            question = "ما السمة الموصى بإضافتها مع target=\"_blank\" عند الربط بموقع خارجي؟",
            options = listOf("rel=\"noopener noreferrer\"", "secure=\"true\"", "safe=\"blank\"", "sandbox=\"link\""),
            correctIndex = 0,
            explanationAr = "السمة rel=\"noopener noreferrer\" تمنع الصفحة المفتوحة من الوصول لـ window.opener وتحمي الخصوصية."
        ),
        track = DiplomaTrack.HTML
    ),
    DartLesson(
        id = "html_b4",
        levelId = LevelId.BEGINNER,
        orderInLevel = 4,
        title = "الصور المتجاوبة وعناصر figure و picture وتحسين الأداء",
        subtitle = "عرض الصور باحتراف باستخدام alt و srcset و loading=\"lazy\" و figcaption",
        durationMinutes = 20,
        coreConcept = "الصور تشكل النسبة الأكبر من حجم صفحات الويب؛ وإدارتها الصحيحة بوسوم <img> و<figure> و<picture> تمنح المستخدم صوراً حادة وسريعة التحميل دون اهتزاز التخطيط (CLS).",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "سمات الصورة الأساسية ومنع اهتزاز الصفحة",
                explanation = "السمة alt ضرورية لوصف الصورة لقارئات الشاشة وعند فشل التحميل. وتحديد width و height يحجز مساحة الصورة مسبقاً في المتصفح فيمنع قفز المحتوى (Cumulative Layout Shift).",
                tip = "للصور الزخرفية البحتة اترك السمة فارغة alt=\"\" ليتخطاها قارئ الشاشة دون إزعاج."
            ),
            DeepDiveSection(
                title = "التحميل الكسول (loading=\"lazy\") والوصف بـ figure",
                explanation = "السمة loading=\"lazy\" تؤجل تحميل الصور البعيدة أسفل الصفحة حتى يقترب المستخدم منها. وعندما تحتاج الصورة لتعليق توضيحي نجمعها داخل <figure> مع <figcaption>.",
                tip = "لا تضع loading=\"lazy\" على الصورة الرئيسية في أعلى الشاشة (Hero) حتى لا يتأخر ظهورها."
            ),
            DeepDiveSection(
                title = "الصور المتجاوبة عبر srcset و <picture>",
                explanation = "تسمح السمة srcset بتزويد المتصفح بعدة دقات للصورة ليختار الأنسب للشاشة، بينما يتيح وسم <picture> تقديم صيغ حديثة مثل WebP/AVIF مع صورة احتياطية PNG/JPG.",
                tip = "صيغتا WebP و AVIF تقللان حجم الصورة بنسبة 30% إلى 60% مع الحفاظ على الجودة."
            )
        ),
        codeExample = """
<figure>
  <picture>
    <source srcset="campus-wide.webp" type="image/webp">
    <img src="campus-wide.jpg"
         alt="قاعة التدريب العملية في أكاديمية رواج"
         width="800" height="450"
         loading="lazy" decoding="async">
  </picture>
  <figcaption>الشكل 1: بيئة التدريب التفاعلي لطلاب دبلوم الويب.</figcaption>
</figure>
        """.trimIndent(),
        expectedOutput = "صورة متجاوبة بصيغة WebP احتياطية داخل figure مع تعليق توضيحي وتحميل كسول",
        quiz = LessonQuiz(
            question = "لماذا يُنصح بتحديد السمتين width و height داخل وسم <img>؟",
            options = listOf(
                "لحجز مساحة الصورة مسبقاً ومنع قفز تخطيط الصفحة أثناء التحميل",
                "لتحويل الصورة تلقائياً إلى فيديو",
                "لإلغاء الحاجة إلى السمة alt",
                "لتشفير رابط الصورة"
            ),
            correctIndex = 0,
            explanationAr = "معرفة المتصفح للأبعاد مسبقاً تحجز نسبة العرض للارتفاع وتمنع اهتزاز الصفحة (CLS)."
        ),
        track = DiplomaTrack.HTML
    ),
    DartLesson(
        id = "html_b5",
        levelId = LevelId.BEGINNER,
        orderInLevel = 5,
        title = "القوائم المرتبة وغير المرتبة وقوائم التعريف المتقدمة",
        subtitle = "تنظيم العناصر باستخدام ul و ol و dl/dt/dd والقوائم المتداخلة",
        durationMinutes = 16,
        coreConcept = "القوائم ليست للنقاط فقط؛ بل هي الأساس الدلالي لقوائم التنقل، وخطوات الشرح المتسلسلة، ومعاجم المصطلحات، وبطاقات المواصفات التفصيلية.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "القوائم غير المرتبة (ul) والمرتبة (ol)",
                explanation = "استخدم <ul> عندما لا يؤثر ترتيب العناصر على المعنى (مثل قائمة المهارات)، واستخدم <ol> للخطوات المتسلسلة؛ وتدعم <ol> السمات start لتحديد رقم البداية وreversed للعد التنازلي وtype.",
                tip = "يجب أن يكون الابن المباشر الوحيد داخل <ul> و <ol> هو وسم <li>."
            ),
            DeepDiveSection(
                title = "القوائم المتداخلة (Nested Lists)",
                explanation = "عند بناء فهرس دروس أو قائمة منسدلة متعددة المستويات، ضع القائمة الفرعية <ul> أو <ol> داخل وسم <li> الأب نفسه وليس بين وسوم <li>.",
                tip = "التداخل الصحيح داخل <li> يضمن صحة المستند عند الفحص في W3C Validator."
            ),
            DeepDiveSection(
                title = "قوائم التعريف الوصفية (dl, dt, dd)",
                explanation = "وسم <dl> (Description List) مثالي للأزواج «مصطلح ووصف» مثل الأسئلة الشائعة أو مواصفات الدورة: <dt> للمصطلح و<dd> للشرح التفصيلي.",
                tip = "يمكن أن يتبع المصطلح الواحد <dt> أكثر من وصف <dd> حسب الحاجة."
            )
        ),
        codeExample = """
<h2>خطوات بناء موقعك الأول</h2>
<ol start="1">
  <li>تخطيط بنية الصفحات
    <ul>
      <li>الصفحة الرئيسية</li>
      <li>صفحة المشاريع</li>
    </ul>
  </li>
  <li>كتابة كود HTML5 الدلالي</li>
  <li>فحص الصفحة ونشرها</li>
</ol>

<dl>
  <dt>HTML5</dt>
  <dd>لغة توصيف الهيكلة القياسية لبناء صفحات وتطبيقات الويب.</dd>
  <dt>DOM</dt>
  <dd>نموذج الكائنات الشجري الذي يمثل عناصر الصفحة في المتصفح.</dd>
</dl>
        """.trimIndent(),
        expectedOutput = "قائمة خطوات مرقمة متداخلة مع قائمة تعريفية للمصطلحات التقنية",
        quiz = LessonQuiz(
            question = "ما الوسوم الصحيحة لبناء قائمة تعريفية (مصطلح وشرحه) في HTML5؟",
            options = listOf("<dl> و <dt> و <dd>", "<ul> و <term> و <desc>", "<list> و <key> و <val>", "<ol> و <def>"),
            correctIndex = 0,
            explanationAr = "القائمة التعريفية تتكون من الحاوية <dl> والمصطلح <dt> والوصف <dd>."
        ),
        track = DiplomaTrack.HTML
    ),
    DartLesson(
        id = "html_b6",
        levelId = LevelId.BEGINNER,
        orderInLevel = 6,
        title = "عناصر الكتلة والسطر والسمات العامة وكيانات HTML",
        subtitle = "فهم Block vs Inline واستخدام id و class و data-* ورموز Entities",
        durationMinutes = 18,
        coreConcept = "فهم الفرق بين العناصر الكتلية (Block) والسطرية (Inline) والسمات العامة (Global Attributes) يمكّنك من بناء تخطيطات دقيقة وربط HTML بسلاسة مع CSS و JavaScript.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "العناصر الكتلية (Block) مقابل السطرية (Inline)",
                explanation = "العناصر الكتلية مثل <div> و<p> و<section> تبدأ في سطر جديد وتشغل العرض المتاح كاملاً، بينما العناصر السطرية مثل <span> و<a> و<strong> تأخذ عرض محتواها فقط داخل السطر.",
                tip = "تجنب وضع عنصر كتلي مثل <div> داخل وسم فقرة <p> لأن المتصفح سيغلق <p> تلقائياً بشكل غير متوقع."
            ),
            DeepDiveSection(
                title = "السمات العامة: id و class و data-*",
                explanation = "السمة id يجب أن تكون فريدة تماماً في الصفحة، بينما class قابلة للتكرار على عدة عناصر لتنسيقها معاً. والسمات المخصصة data-* مثل data-track=\"html\" تخزن بيانات نظيفة يقرؤها JavaScript.",
                tip = "استخدم hidden لإخفاء عنصر دلالياً، وtabindex=\"0\" لإدراج عنصر مخصص في تنقل لوحة المفاتيح."
            ),
            DeepDiveSection(
                title = "كيانات الرموز المحجوزة (HTML Entities)",
                explanation = "لأن الرموز < و > و & محجوزة لوسوم HTML، نكتبها على هيئة كيانات: &lt; و &gt; و &amp;، كما نستخدم &copy; لرمز حقوق النشر و&nbsp; للمسافة غير القابلة للكسر.",
                tip = "استخدم الكيانات دائماً عند عرض أمثلة أكواد HTML داخل الصفحة حتى لا يفسرها المتصفح كوسوم حقيقية."
            )
        ),
        codeExample = """
<div id="course-card-html" class="track-card featured" data-track="html" data-level="beginner">
  <h3>دبلوم <span class="highlight">HTML5</span> التأسيسي</h3>
  <p>لكتابة وسم فقرة نستخدم الصيغة <code>&lt;p&gt;نص&lt;/p&gt;</code> داخل المستند.</p>
  <small>جميع الحقوق محفوظة &copy; 2026 أكاديمية رواج</small>
</div>
        """.trimIndent(),
        expectedOutput = "بطاقة منظمة بسمات id و class و data-* مع عرض كيانات HTML بوضوح",
        quiz = LessonQuiz(
            question = "أي سمة تُستخدم لتخزين بيانات مخصصة على عنصر HTML لقراءتها لاحقاً عبر JavaScript؟",
            options = listOf("data-*", "meta-*", "var-*", "custom-*"),
            correctIndex = 0,
            explanationAr = "السمات التي تبدأ بـ data- مثل data-course-id هي المعيار الرسمي في HTML5 لتخزين البيانات المخصصة."
        ),
        track = DiplomaTrack.HTML
    )
)
