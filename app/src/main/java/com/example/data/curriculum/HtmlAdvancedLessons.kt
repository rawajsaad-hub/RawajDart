package com.example.data.curriculum

internal val htmlAdvancedLessons: List<DartLesson> = listOf(
    DartLesson(
        id = "html_a1",
        levelId = LevelId.ADVANCED,
        orderInLevel = 1,
        title = "العمارة الدلالية الكاملة Semantic HTML5 وهيكلة المعالم",
        subtitle = "بناء صفحات احترافية باستخدام header و nav و main و section و article و aside و footer",
        durationMinutes = 20,
        coreConcept = "استبدال <div> المتكررة بوسوم المعالم الدلالية (Landmarks) يحوّل الصفحة من مجرد مربعات صمّاء إلى مستند منظم تفهمه المتصفحات ومحركات البحث وتقنيات الوصول بدقة عالية.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "المعالم الرئيسية في هيكل الصفحة",
                explanation = "يمثل <header> الترويسة، و<nav> روابط التنقل الأساسية، و<main> المحتوى الفريد الوحيد في الصفحة، و<aside> المحتوى الجانبي المساند، و<footer> التذييل ومعلومات التواصل عبر <address>.",
                tip = "لا تضع أكثر من وسم <main> ظاهر في الصفحة الواحدة."
            ),
            DeepDiveSection(
                title = "متى نختار <article> ومتى نختار <section>؟",
                explanation = "استخدم <article> للمحتوى المستقل القابل للنشر منفرداً (مثل مقال مدونة، بطاقة منتج، تعليق)، واستخدم <section> لتجميع موضوعات مترابطة داخل الصفحة على أن يبدأ كل قسم بعنوان <h2> أو <h3>.",
                tip = "إذا لم يكن للقسم عنوان واضح فربما الأصح استخدام <div> للتنسيق فقط."
            ),
            DeepDiveSection(
                title = "تعدد <header> و <footer> داخل المقالات",
                explanation = "يمكن لكل <article> أن يحتوي على <header> خاص به (عنوان المقال واسم الكاتب والتاريخ) و<footer> خاص به (الوسوم وروابط المشاركة) دون تعارض مع ترويسة وتذييل الموقع العام.",
                tip = "افحص شجرة المعالم (Landmarks) بأدوات المطور في المتصفح للتأكد من نظافة الهيكل."
            )
        ),
        codeExample = """
<header>
  <h1>بوابة رواج التعليمية</h1>
  <nav aria-label="التنقل الرئيسي">
    <a href="#articles">المقالات</a>
    <a href="#tracks">الدبلومات</a>
  </nav>
</header>
<main id="main-content">
  <section id="articles" aria-labelledby="latest-heading">
    <h2 id="latest-heading">أحدث المقالات التقنية</h2>
    <article>
      <header>
        <h3>لماذا Semantic HTML5 ضرورية؟</h3>
        <time datetime="2026-12-18">18 ديسمبر 2026</time>
      </header>
      <p>تمنح الصفحة بنية واضحة ترفع ترتيب SEO وتسهل التنقل الصوتي.</p>
    </article>
  </section>
  <aside aria-label="موارد مساعدة">
    <h2>دليل المراجع</h2>
  </aside>
</main>
<footer>
  <address>تواصل معنا: <a href="mailto:academy@rawaj.edu">academy@rawaj.edu</a></address>
</footer>
        """.trimIndent(),
        expectedOutput = "صفحة دلالية كاملة تضم header و nav و main و section و article و aside و footer",
        quiz = LessonQuiz(
            question = "أي وسم دلالي يُستخدم لمحتوى مستقل قابل للمشاركة منفرداً مثل مقال أو منشور؟",
            options = listOf("<article>", "<aside>", "<div>", "<main>"),
            correctIndex = 0,
            explanationAr = "الوسم <article> مخصص للمحتوى القائم بذاته الذي يحتفظ بمعناه لو نُقل إلى موقع أو تغذية أخرى."
        ),
        track = DiplomaTrack.HTML
    ),
    DartLesson(
        id = "html_a2",
        levelId = LevelId.ADVANCED,
        orderInLevel = 2,
        title = "إمكانية الوصول الشاملة WAI-ARIA والتنقل بلوحة المفاتيح",
        subtitle = "تطبيق معايير WCAG باستخدام aria-label و aria-live و Skip Links",
        durationMinutes = 22,
        coreConcept = "إمكانية الوصول (Accessibility / a11y) تضمن أن يتمكن جميع المستخدمين—بمن فيهم مستخدمو قارئات الشاشة ولوحة المفاتيح—من تصفح تطبيقاتك بسلاسة؛ وقاعدة ARIA الأولى هي: استخدم وسم HTML الأصلي أولاً قبل اللجوء لـ ARIA.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "روابط التخطي (Skip Links) والتركيز بلوحة المفاتيح",
                explanation = "إضافة رابط في بداية الصفحة <a href=\"#main-content\" class=\"skip-link\">تخطَّ إلى المحتوى الرئيسي</a> تتيح لمستخدم لوحة المفاتيح تجاوز عشرات روابط القوائم بضغطة Tab واحدة.",
                tip = "استخدم <button> للإجراءات داخل الصفحة و<a> للتنقل لرابط؛ لا تحوّل <div> إلى زر."
            ),
            DeepDiveSection(
                title = "سمات التسمية والربط: aria-label و aria-labelledby و aria-describedby",
                explanation = "نستخدم aria-label للأزرار التي تحتوي على أيقونة فقط، وaria-labelledby لربط قسم بعنوان ظاهر، وaria-describedby لربط حقل إدخال برسالة خطأ أو نص مساعدة إضافي.",
                tip = "تجنب وضع aria-hidden=\"true\" على أي عنصر قابل للتركيز مثل زر أو رابط."
            ),
            DeepDiveSection(
                title = "المناطق الحية (aria-live) وحالات التفاعل",
                explanation = "عند تحديث رسالة نجاح أو خطأ ديناميكياً دون إعادة تحميل الصفحة، أضف role=\"status\" أو aria-live=\"polite\" ليقرأها قارئ الشاشة تلقائياً، واستخدم aria-expanded=\"true|false\" للقوائم المنسدلة.",
                tip = "استخدم aria-live=\"assertive\" أو role=\"alert\" فقط للتنبيهات العاجلة والحرجة."
            )
        ),
        codeExample = """
<a href="#main-content" class="skip-link">تخطَّ إلى المحتوى الرئيسي</a>

<button type="button" aria-label="فتح القائمة الجانبية" aria-expanded="false" aria-controls="side-menu">
  <span aria-hidden="true">☰</span>
</button>

<label for="pwd">كلمة المرور</label>
<input id="pwd" type="password" aria-describedby="pwd-hint" required>
<p id="pwd-hint">يجب أن تتكون من 8 خانات على الأقل.</p>

<div role="status" aria-live="polite">تم حفظ تقدمك في الدرس بنجاح.</div>
        """.trimIndent(),
        expectedOutput = "واجهة متاحة بالكامل برابط تخطي وزر أيقوني موسوم ومنطقة تنبيه حية aria-live",
        quiz = LessonQuiz(
            question = "ما السمة المناسبة لإبلاغ قارئ الشاشة تلقائياً عند تغير رسالة حالة ديناميكية؟",
            options = listOf("aria-live=\"polite\"", "aria-hidden=\"true\"", "aria-static=\"on\"", "role=\"none\""),
            correctIndex = 0,
            explanationAr = "السمة aria-live=\"polite\" تجعل قارئ الشاشة يعلن التحديثات النصية الجديدة بلطف فور انتهائه من الجملة الحالية."
        ),
        track = DiplomaTrack.HTML
    ),
    DartLesson(
        id = "html_a3",
        levelId = LevelId.ADVANCED,
        orderInLevel = 3,
        title = "تحسين محركات البحث التقني SEO و Open Graph والبيانات المنظمة",
        subtitle = "تهيئة meta description و canonical وبطاقات المشاركة و JSON-LD",
        durationMinutes = 20,
        coreConcept = "رأس الصفحة <head> هو بطاقة التعريف الرسمية لموقعك أمام جوجل ومنصات التواصل؛ وبإضافة الوسوم الوصفية الدقيقة والبيانات المنظمة Schema.org تحصل على ظهور غني ومشاركات جذابة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "وسوم SEO الأساسية: title و description و canonical",
                explanation = "اجعل <title> فريداً وواضحاً (50–60 حرفاً)، و<meta name=\"description\"> ملخصاً جذاباً (140–160 حرفاً). ووسم <link rel=\"canonical\"> يحدد الرابط الأصلي للصفحة لمنع عقوبة المحتوى المكرر.",
                tip = "استخدم <meta name=\"robots\" content=\"noindex, nofollow\"> لصفحات الإدارة أو البحث الداخلي غير المرغوب فهرستها."
            ),
            DeepDiveSection(
                title = "بطاقات المشاركة الاجتماعية (Open Graph & Twitter Cards)",
                explanation = "وسوم og:title و og:description و og:image و og:url تحدد العنوان والصورة التي تظهر تلقائياً عند مشاركة رابط موقعك في واتساب وتيليجرام وإكس ولينكدإن.",
                tip = "اختر صورة og:image بأبعاد 1200×630 بكسل وبرابط مطلق كامل يبدأ بـ https://."
            ),
            DeepDiveSection(
                title = "البيانات المنظمة (JSON-LD Schema.org)",
                explanation = "تضمين <script type=\"application/ld+json\"> يصف نوع المحتوى (دورة تعليمية Course، مقال، منظمة) لمحركات البحث بدقة، مما يؤهل موقعك للنتائج المنسقة (Rich Results).",
                tip = "اختبر بيانات JSON-LD دائماً بأداة Rich Results Test للتأكد من خلوها من الأخطاء."
            )
        ),
        codeExample = """
<head>
  <meta charset="UTF-8">
  <title>دبلوم HTML5 المكثف | أكاديمية رواج</title>
  <meta name="description" content="تعلّم HTML5 من الصفر حتى الاحتراف وبناء صفحات دلالية وسريعة تدعم العربية.">
  <link rel="canonical" href="https://rawaj.edu/diplomas/html">
  <meta property="og:title" content="دبلوم HTML5 المكثف — أكاديمية رواج">
  <meta property="og:type" content="website">
  <meta property="og:image" content="https://rawaj.edu/assets/html-diploma-og.png">
  <script type="application/ld+json">
  {
    "@context": "https://schema.org",
    "@type": "Course",
    "name": "دبلوم HTML5 الاحترافي",
    "inLanguage": "ar"
  }
  </script>
</head>
        """.trimIndent(),
        expectedOutput = "رأس صفحة مهيأ بالكامل لـ SEO وبطاقات Open Graph وبيانات JSON-LD",
        quiz = LessonQuiz(
            question = "ما وظيفة الوسم <link rel=\"canonical\" href=\"...\"> في SEO؟",
            options = listOf(
                "تحديد الرابط الأصلي المعتمد للصفحة لتفادي تكرار الفهرسة",
                "تسريع تحميل الخطوط العربية",
                "ربط ملف التنسيق CSS بالصفحة",
                "منع فتح الصفحة على الهواتف"
            ),
            correctIndex = 0,
            explanationAr = "الرابط الكانونيكال يخبر محركات البحث بالنسخة الرسمية الوحيدة للصفحة عند تعدد روابطها."
        ),
        track = DiplomaTrack.HTML
    ),
    DartLesson(
        id = "html_a4",
        levelId = LevelId.ADVANCED,
        orderInLevel = 4,
        title = "أداء تحميل الصفحات وتلميحات الموارد (Resource Hints & Scripts)",
        subtitle = "تسريع العرض الأول باستخدام preload و preconnect و defer و fetchpriority",
        durationMinutes = 20,
        coreConcept = "طريقة كتابة وسوم <link> و<script> و<img> في HTML تحدد مباشرة سرعة ظهور المحتوى الرئيسي (LCP) واستجابة الصفحة للمستخدم؛ وبضع سمات قياسية قد تضاعف سرعة موقعك.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الفرق الحاسم بين script العادي و defer و async",
                explanation = "وسم <script> العادي يوقف تحليل HTML حتى يكتمل تحميله وتنفيذه. أما defer فيحمّل السكربت بالتوازي وينفذه بالترتيب بعد اكتمال تحليل DOM، بينما async ينفذه فور تحميله (مناسب لسكربتات التحليلات المستقلة).",
                tip = "اجعل defer خيارك الافتراضي لسكربتات تطبيقك، أو استخدم type=\"module\" فهو يعمل بـ defer تلقائياً."
            ),
            DeepDiveSection(
                title = "تلميحات الشبكة: preconnect و preload و dns-prefetch",
                explanation = "تُنشئ preconnect اتصال TLS مبكراً مع نطاق خارجي مهم، وتُعجّل preload تحميل مورد حرج مثل الخط الرئيسي أو صورة البانر قبل اكتشافه في CSS.",
                tip = "لا تفرط في preload؛ استخدمه فقط لأهم موردين يؤثران على أول شاشة يراها المستخدم."
            ),
            DeepDiveSection(
                title = "أولوية الجلب (fetchpriority) وفك الترميز (decoding)",
                explanation = "إضافة fetchpriority=\"high\" على صورة البانر الرئيسية (LCP) يعطيها أولوية قصوى في المتصفح، بينما decoding=\"async\" للصور الثانوية يمنع تعطيل الخيط الرئيسي للعرض.",
                tip = "تذكّر القاعدة الذهبية: صورة أعلى الصفحة fetchpriority=\"high\" بلا lazy، والصور السفلية loading=\"lazy\"."
            )
        ),
        codeExample = """
<head>
  <link rel="preconnect" href="https://cdn.rawaj.edu" crossorigin>
  <link rel="preload" href="/assets/hero-banner.webp" as="image" fetchpriority="high">
  <link rel="stylesheet" href="/css/main.css">
  <script src="/js/app.js" defer></script>
</head>
<body>
  <img src="/assets/hero-banner.webp" alt="بانر الأكاديمية" width="1200" height="500" fetchpriority="high">
</body>
        """.trimIndent(),
        expectedOutput = "تهيئة تحميل فائقة السرعة عبر preconnect و preload و defer و fetchpriority",
        quiz = LessonQuiz(
            question = "أي سمة تجعل السكربت يُحمّل بالتوازي مع HTML ويُنفّذ بالترتيب بعد اكتمال بناء المستند؟",
            options = listOf("defer", "async", "lazy", "preload"),
            correctIndex = 0,
            explanationAr = "السمة defer تمنع تعطيل تحليل HTML وتحافظ على ترتيب تنفيذ السكربتات بعد جاهزية DOM."
        ),
        track = DiplomaTrack.HTML
    ),
    DartLesson(
        id = "html_a5",
        levelId = LevelId.ADVANCED,
        orderInLevel = 5,
        title = "قوالب HTML5 القابلة لإعادة الاستخدام ومكونات الويب (<template> & <slot>)",
        subtitle = "فهم القوالب الخاملة template وفتحات التخصيص slot و Web Components",
        durationMinutes = 19,
        coreConcept = "تتيح HTML5 بناء أجزاء واجهة قابلة للتكرار بكفاءة عالية عبر <template> الذي يحتفظ بـ HTML خاملاً في الذاكرة دون عرضه حتى يتم استنساخه، ومع <slot> لتمرير محتوى مرن داخل مكونات الويب.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "كيف يعمل وسم <template>؟",
                explanation = "أي كود HTML داخل <template> يتم تحليله والتحقق منه لكنه لا يُرسم على الشاشة ولا تُحمّل صوره ولا تعمل سكربتاته حتى تستنسخه بـ template.content.cloneNode(true).",
                tip = "استخدام <template> أنظف وأكثر أماناً من تجميع سلاسل HTML يدوياً عبر innerHTML."
            ),
            DeepDiveSection(
                title = "تخصيص المحتوى عبر <slot> (الفتحات المسماة والافتراضية)",
                explanation = "داخل مكونات الويب (Web Components)، يسمح <slot> الافتراضي أو المسمى مثل <slot name=\"title\"> للمستخدم بحقن محتواه الخاص في المكان المحدد داخل تصميم المكون.",
                tip = "يمكنك وضع نص افتراضي داخل <slot> يظهر تلقائياً إذا لم يمرر المستخدم محتوى."
            ),
            DeepDiveSection(
                title = "تسمية الوسوم المخصصة (Custom Elements)",
                explanation = "يشترط المعيار القياسي أن يحتوي اسم أي مكون ويب مخصص على شرطة وسطية مثل <rawaj-course-card> لتمييزه مستقبلاً عن أي وسم HTML رسمي جديد.",
                tip = "تدعم المتصفحات اليوم Declarative Shadow DOM عبر <template shadowrootmode=\"open\"> بدون JavaScript."
            )
        ),
        codeExample = """
<template id="lesson-item-template">
  <article class="lesson-row">
    <h3 class="lesson-title"></h3>
    <p class="lesson-meta"></p>
  </article>
</template>

<rawaj-badge-card>
  <template shadowrootmode="open">
    <section class="card">
      <header><slot name="title">عنوان افتراضي</slot></header>
      <div><slot></slot></div>
    </section>
  </template>
  <span slot="title">شهادة HTML5 المعتمدة</span>
  <p>مكتملة بنجاح بعد اجتياز جميع المشاريع.</p>
</rawaj-badge-card>
        """.trimIndent(),
        expectedOutput = "قالب template قابل للاستنساخ ومكون ويب يستخدم Declarative Shadow DOM و slot",
        quiz = LessonQuiz(
            question = "ماذا يحدث للمحتوى الموضوع داخل وسم <template> عند تحميل الصفحة؟",
            options = listOf(
                "يبقى خاملاً غير مرئي حتى يتم استنساخه وإضافته للصفحة",
                "يظهر فوراً في أعلى الصفحة",
                "يُحذف نهائياً من الذاكرة",
                "يتحول تلقائياً إلى جدول"
            ),
            correctIndex = 0,
            explanationAr = "محتوى <template> يُحلل كجزء جاهز للاستنساخ لكنه لا يُعرض ولا ينفذ طلبات صور حتى تفعيله."
        ),
        track = DiplomaTrack.HTML
    ),
    DartLesson(
        id = "html_a6",
        levelId = LevelId.ADVANCED,
        orderInLevel = 6,
        title = "أمان صفحات HTML5 والتحقق القياسي وقائمة فحص الإنتاج",
        subtitle = "تطبيق SRI integrity و CSP وممارسات منع XSS وفحص W3C",
        durationMinutes = 20,
        coreConcept = "قبل نشر أي مشروع HTML5 إلى الإنتاج، يجب تحصين الروابط والسكربتات الخارجية، والتحقق من صحة البنية الدلالية وإمكانية الوصول، والتأكد من خلو الصفحة من ثغرات الحقن.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "سلامة الموارد الفرعية (Subresource Integrity — SRI)",
                explanation = "عند تحميل ملف CSS أو JS من شبكة CDN خارجية، أضف السمة integrity=\"sha384-...\" مع crossorigin=\"anonymous\"؛ فيرفض المتصفح تشغيل الملف فوراً إذا تم التلاعب به.",
                tip = "استخدم SRI دائماً مع المكتبات المستضافة خارج خادمك."
            ),
            DeepDiveSection(
                title = "سياسة أمان المحتوى (CSP) والحماية من XSS",
                explanation = "تحدد Content Security Policy المصادر المسموح بتحميل السكربتات والصور منها، وتمنع تشغيل السكربتات المضمنة الضارة (Inline Script Injection) مما يشكل خط دفاع قوي ضد هجمات XSS.",
                tip = "تجنب معالجات الأحداث المضمنة مثل onclick=\"...\" داخل HTML وانقلها إلى ملفات JS خارجية."
            ),
            DeepDiveSection(
                title = "قائمة فحص الإطلاق الاحترافية (Production Checklist)",
                explanation = "قبل الإطلاق تحقق من: DOCTYPE و lang/dir و viewport و title/description فريدة، وجود h1 واحد، تعبئة alt لجميع الصور، ربط كل input بـ label، صلاحية الكود في W3C Validator، ونتيجة Lighthouse.",
                tip = "صفحة HTML خالية من أخطاء W3C Validator تكون أكثر ثباتاً عبر جميع المتصفحات والأجهزة."
            )
        ),
        codeExample = """
<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta http-equiv="Content-Security-Policy" content="default-src 'self'; img-src 'self' https:;">
  <title>صفحة إنتاج آمنة | رواج</title>
  <link rel="stylesheet"
        href="https://cdn.example.com/theme.min.css"
        integrity="sha384-oqVuAfXRKap7fdgcCY5uykM6+R9GqQ8K/uxy9rx7HNQlGYl1kPzQho1wx4JwY8wC"
        crossorigin="anonymous">
</head>
<body>
  <main>
    <h1>جاهز للإطلاق بمعايير الأمان والجودة</h1>
  </main>
</body>
</html>
        """.trimIndent(),
        expectedOutput = "وثيقة HTML5 محصنة بـ CSP و SRI ومطابقة لقائمة فحص الإنتاج",
        quiz = LessonQuiz(
            question = "ما الغرض من السمة integrity عند تحميل ملف خارجي من CDN؟",
            options = listOf(
                "التحقق من بصمة الملف ومنع تشغيله إذا تعرض للتعديل أو التلاعب",
                "ضغط حجم الملف قبل التحميل",
                "تشفير بيانات النماذج",
                "تحسين ألوان الصفحة"
            ),
            correctIndex = 0,
            explanationAr = "السمة integrity (SRI) تقارن بصمة التشفير (Hash) للملف المحمّل مع البصمة الموثوقة قبل تنفيذه."
        ),
        track = DiplomaTrack.HTML
    )
)
