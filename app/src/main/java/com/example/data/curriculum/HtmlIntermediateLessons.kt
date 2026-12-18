package com.example.data.curriculum

internal val htmlIntermediateLessons: List<DartLesson> = listOf(
    DartLesson(
        id = "html_i1",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 1,
        title = "النماذج التفاعلية Forms وأنواع حقول HTML5 الحديثة",
        subtitle = "بناء نماذج احترافية بـ form و label وأنواع input المتخصصة",
        durationMinutes = 20,
        coreConcept = "النموذج <form> هو حلقة الوصل الرئيسية لجمع بيانات المستخدم؛ واختيار نوع <input> الدقيق مثل email و tel و date و number يوفّر لوحة مفاتيح مناسبة على الهواتف وتجربة إدخال مريحة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "خصائص النموذج action و method و enctype",
                explanation = "تحدد action عنوان الخادم المستقبِل للبيانات، وتحدد method طريقة الإرسال (GET للاستعلام والبحث، وPOST للبيانات الحساسة والتسجيل). وعند رفع ملفات يجب إضافة enctype=\"multipart/form-data\".",
                tip = "لا ترسل كلمات المرور عبر method=\"get\" أبداً لأنها ستظهر مكشوفة في شريط العنوان URL."
            ),
            DeepDiveSection(
                title = "الربط الإلزامي بين label و input وسمة name",
                explanation = "ربط <label for=\"email\"> مع <input id=\"email\"> يسمح بالنقر على التسمية للتركيز داخل الحقل ويدعم قارئات الشاشة. أما السمة name فهي المفتاح الذي يُرسل به الحقل للخادم.",
                tip = "أي حقل بدون السمة name لن تُرسل قيمته عند ضغط زر الإرسال submit."
            ),
            DeepDiveSection(
                title = "أنواع المدخلات الذكية على الهواتف",
                explanation = "استخدام type=\"email\" يظهر علامة @ في لوحة المفاتيح، وtype=\"tel\" يظهر لوحة الأرقام، وtype=\"date\" يفتح منتقي التاريخ الأصلي، كما يدعم type=\"file\" السمة accept=\".pdf,image/*\".",
                tip = "استخدم placeholder كمثال توضيحي فقط ولا تعتمد عليه كبديل عن وسم <label>."
            )
        ),
        codeExample = """
<form action="/api/enroll" method="post" enctype="multipart/form-data">
  <label for="studentName">الاسم الكامل</label>
  <input id="studentName" name="fullName" type="text" placeholder="مثال: سارة الأحمد" required>

  <label for="studentEmail">البريد الإلكتروني</label>
  <input id="studentEmail" name="email" type="email" autocomplete="email" required>

  <label for="birthDate">تاريخ البدء المفضل</label>
  <input id="birthDate" name="startDate" type="date" required>

  <button type="submit">تأكيد التسجيل</button>
</form>
        """.trimIndent(),
        expectedOutput = "نموذج التحاق متكامل بحقول الاسم والبريد والتاريخ مع ربط labels",
        quiz = LessonQuiz(
            question = "أي سمة ضرورية في كل حقل إدخال لكي تُرسل قيمته إلى الخادم عند إرسال النموذج؟",
            options = listOf("name", "placeholder", "class", "title"),
            correctIndex = 0,
            explanationAr = "السمة name تحدد اسم المفتاح الذي يربط قيمة الحقل في طلب الإرسال للخادم."
        ),
        track = DiplomaTrack.HTML
    ),
    DartLesson(
        id = "html_i2",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 2,
        title = "تنظيم النماذج والتحقق المدمج من البيانات (Validation)",
        subtitle = "استخدام fieldset و select و datalist و pattern و autocomplete",
        durationMinutes = 20,
        coreConcept = "النماذج الطويلة تصبح سهلة وواضحة عند تقسيمها منطقياً بـ <fieldset> و<legend> مع تفعيل التحقق المدمج في المتصفح عبر required و minlength و pattern قبل كتابة سطر JavaScript واحد.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تجميع الحقول بـ fieldset و legend",
                explanation = "وسم <fieldset> يجمع الحقول المترابطة (مثل البيانات الشخصية أو اختيار المسار)، ويمنحها <legend> عنواناً دلالياً تقرؤه قارئات الشاشة مع كل خيار radio أو checkbox بداخله.",
                tip = "عند استخدام أزرار الاختيار المفرد type=\"radio\" أعطِ جميع الخيارات نفس قيمة السمة name."
            ),
            DeepDiveSection(
                title = "القوائم المنسدلة select والاقتراحات الذكية datalist",
                explanation = "وسم <select> يتيح اختياراً مقيداً ويمكن تصنيفه بـ <optgroup>، أما <datalist> المرتبط عبر list=\"...\" فيمنح المستخدم اقتراحات تلقائية مع حرية كتابة قيمة مخصصة.",
                tip = "استخدم <textarea rows=\"4\" maxlength=\"400\"> للملاحظات متعددة الأسطر."
            ),
            DeepDiveSection(
                title = "قواعد التحقق الأصلية (Constraint Validation)",
                explanation = "سمات مثل required و minlength و maxlength و min و max و step و pattern=\"[A-Za-z0-9_]{4,16}\" تتحقق من صيغة البيانات فورياً وتعرض رسائل تنبيه للمستخدم.",
                tip = "أضف السمة title مع pattern لتشرح للمستخدم التنسيق المطلوب بوضوح عند الخطأ."
            )
        ),
        codeExample = """
<form action="/profile" method="post">
  <fieldset>
    <legend>تفضيلات دبلوم الويب</legend>
    <label for="trackSelect">اختر المسار</label>
    <select id="trackSelect" name="track" required>
      <optgroup label="تطوير الواجهات">
        <option value="html">دبلوم HTML5</option>
        <option value="css">دبلوم CSS3</option>
      </optgroup>
    </select>

    <label for="cityInput">المدينة</label>
    <input id="cityInput" name="city" list="cities" required>
    <datalist id="cities">
      <option value="صنعاء"></option>
      <option value="الرياض"></option>
      <option value="القاهرة"></option>
    </datalist>

    <label for="userCode">رمز الطالب (6 أحرف أو أرقام)</label>
    <input id="userCode" name="code" pattern="[A-Za-z0-9]{6}" title="أدخل 6 أحرف إنجليزية أو أرقام" required>
  </fieldset>
  <button type="submit">حفظ الإعدادات</button>
</form>
        """.trimIndent(),
        expectedOutput = "نموذج منظم داخل fieldset مع select و datalist وتحقق pattern",
        quiz = LessonQuiz(
            question = "ما الوسم الذي يوفر قائمة اقتراحات تلقائية لحقل <input> مع السماح بالكتابة الحرة؟",
            options = listOf("<datalist>", "<select>", "<optiongroup>", "<suggest>"),
            correctIndex = 0,
            explanationAr = "الوسم <datalist> المرتبط عبر السمة list يعرض اقتراحات ذكية دون تقييد المستخدم بها فقط."
        ),
        track = DiplomaTrack.HTML
    ),
    DartLesson(
        id = "html_i3",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 3,
        title = "الجداول الاحترافية ودمج الخلايا وإتاحة الوصول",
        subtitle = "بناء الجداول المعقدة باستخدام thead و tbody و tfoot و colspan و scope",
        durationMinutes = 18,
        coreConcept = "الجداول في HTML5 مخصصة لعرض البيانات المجدولة مثل الخطط الدراسية والفواتير والدرجات؛ وهيكلة الجدول بأقسامه الثلاثة وسمة scope تجعل قراءته سهلة للبشر وبرامج القراءة الآلية.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تشريح الجدول: caption و thead و tbody و tfoot",
                explanation = "يضع <caption> عنواناً للجدول، ويفصل <thead> صفوف العناوين، و<tbody> صفوف البيانات، و<tfoot> صف الإجماليات والملخصات (مما يتيح للمتصفح تكرار الرأس والتذييل تلقائياً عند الطباعة).",
                tip = "استخدم <colgroup> و <col> لتنسيق أعمدة كاملة دفعة واحدة دون تكرار الكلاسات."
            ),
            DeepDiveSection(
                title = "دمج الخلايا أفقياً (colspan) وعمودياً (rowspan)",
                explanation = "السمة colspan=\"2\" تدمج خليتين في نفس الصف، بينما rowspan=\"2\" تدمج خليتين عمودياً عبر صفين متتاليين، مما يتيح بناء جداول حصص وتقارير مرنة.",
                tip = "احسب مجموع الأعمدة في كل صف بدقة بعد الدمج حتى لا ينزاح تخطيط الجدول."
            ),
            DeepDiveSection(
                title = "إمكانية الوصول في الجداول عبر scope",
                explanation = "إضافة scope=\"col\" لعناوين الأعمدة وscope=\"row\" لعناوين الصفوف داخل <th> تربط كل خلية بيانات بعناوينها تلقائياً لقارئات الشاشة.",
                tip = "لا تستخدم <table> لتخطيط تصميم الصفحة العام؛ الجداول للبيانات فقط، والتخطيط لـ CSS Grid و Flexbox."
            )
        ),
        codeExample = """
<table>
  <caption>توزيع ساعات دبلوم HTML5 المكثف</caption>
  <thead>
    <tr>
      <th scope="col">المستوى</th>
      <th scope="col">عدد الدروس</th>
      <th scope="col">المشروع العملي</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <th scope="row">المبتدئ</th>
      <td>6 دروس</td>
      <td>صفحة شخصية متجاوبة</td>
    </tr>
    <tr>
      <th scope="row">المتوسط</th>
      <td>6 دروس</td>
      <td>نظام تسجيل وجدول مواعيد</td>
    </tr>
  </tbody>
  <tfoot>
    <tr>
      <th scope="row" colspan="2">إجمالي الساعات التدريبية</th>
      <td>18 درساً + 4 مشاريع</td>
    </tr>
  </tfoot>
</table>
        """.trimIndent(),
        expectedOutput = "جدول دراسي منظم مع caption و thead و tbody و tfoot ودمج خلايا colspan",
        quiz = LessonQuiz(
            question = "ما السمة المستخدمة لدمج خليتين أفقياً داخل صف واحد في جدول HTML؟",
            options = listOf("colspan", "rowspan", "merge-cols", "span-x"),
            correctIndex = 0,
            explanationAr = "السمة colspan تدمج عدة أعمدة أفقياً في خلية واحدة، بينما rowspan تدمج الصفوف عمودياً."
        ),
        track = DiplomaTrack.HTML
    ),
    DartLesson(
        id = "html_i4",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 4,
        title = "تضمين الوسائط المتعددة: الفيديو والصوت والترجمة النصية",
        subtitle = "استخدام video و audio و source و poster و track للترجمة",
        durationMinutes = 18,
        coreConcept = "يدعم HTML5 تشغيل الفيديو والصوت أصلياً داخل المتصفح دون إضافات خارجية، مع إمكانية توفير عدة صيغ تشغيل وصورة غلاف وترجمة نصية متعددة اللغات.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تشغيل الفيديو الاحترافي بوسم <video>",
                explanation = "أضف controls لإظهار أزرار التشغيل، وposter لعرض صورة غلاف قبل البدء، وpreload=\"metadata\" لتحميل مدة وأبعاد الفيديو فقط دون استهلاك باقة المستخدم.",
                tip = "تمنع المتصفحات الحديثة التشغيل التلقائي autoplay إلا إذا اقترن بسمة muted."
            ),
            DeepDiveSection(
                title = "تعدد الصيغ عبر <source> ووسم <audio>",
                explanation = "يمكن وضع أكثر من <source> داخل <video> أو <audio> (مثل MP4 و WebM أو MP3 و OGG) ليختار المتصفح أول صيغة يدعمها، مع نص احتياطي يظهر في المتصفحات القديمة.",
                tip = "أضف playsinline في الفيديو على الهواتف لمنع فرض وضع ملء الشاشة التلقائي في iOS."
            ),
            DeepDiveSection(
                title = "إضافة الترجمة النصية عبر <track> (WebVTT)",
                explanation = "وسم <track kind=\"subtitles\" src=\"ar.vtt\" srclang=\"ar\" label=\"العربية\" default> يضيف ترجمة متزامنة للفيديو ترفع إمكانية الوصول وتجربة التعلم.",
                tip = "ملفات الترجمة .vtt نصية خفيفة تبدأ بالسطر WEBVTT وتدعم العربية بترميز UTF-8."
            )
        ),
        codeExample = """
<video controls width="640" poster="lesson-cover.jpg" preload="metadata" playsinline>
  <source src="html5-intro.webm" type="video/webm">
  <source src="html5-intro.mp4" type="video/mp4">
  <track kind="subtitles" src="captions-ar.vtt" srclang="ar" label="العربية" default>
  متصفحك لا يدعم تشغيل الفيديو؛ يمكنك <a href="html5-intro.mp4">تحميل الدرس هنا</a>.
</video>

<audio controls preload="none">
  <source src="summary-ar.mp3" type="audio/mpeg">
</audio>
        """.trimIndent(),
        expectedOutput = "مشغل فيديو متعدد الصيغ بغلاف وترجمة عربية ومشغل ملخص صوتي",
        quiz = LessonQuiz(
            question = "أي وسم يُستخدم داخل <video> لإضافة ملف ترجمة نصية (.vtt)؟",
            options = listOf("<track>", "<subtitle>", "<caption>", "<source-text>"),
            correctIndex = 0,
            explanationAr = "الوسم <track> مع kind=\"subtitles\" أو \"captions\" يربط ملفات الترجمة WebVTT بالفيديو."
        ),
        track = DiplomaTrack.HTML
    ),
    DartLesson(
        id = "html_i5",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 5,
        title = "الإطارات المضمنة الآمنة iframe والرسوم المتجهية SVG",
        subtitle = "تضمين الخرائط والفيديوهات بأمان وبناء أيقونات SVG حادة الدقة",
        durationMinutes = 19,
        coreConcept = "يسمح وسم <iframe> بتضمين محتوى خارجي مثل الخرائط أو المحررات التفاعلية داخل صفحتك، بينما يمنحك <svg> رسوماً وأيقونات متجهية لا تفقد جودتها عند أي تكبير.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تأمين الإطار المضمن عبر sandbox و title",
                explanation = "السمة title إلزامية في <iframe> لوصف محتواه لقارئات الشاشة، والسمة sandbox تفرض عزلاً أمنياً يمنع السكربتات أو النوافذ المنبثقة إلا ما تسمح به صراحة مثل allow-scripts.",
                tip = "أضف loading=\"lazy\" و referrerpolicy=\"no-referrer\" لتحسين الأداء والخصوصية في الإطارات."
            ),
            DeepDiveSection(
                title = "الرسوم المتجهية المدمجة Inline SVG",
                explanation = "عناصر <svg viewBox=\"0 0 100 100\"> تُرسم رياضياً بالوسوم مثل <circle> و<rect> و<path>، ويمكن تلوينها بـ CSS بسهولة وتظل فائقة الحدة على شاشات Retina.",
                tip = "لأيقونات SVG التوضيحية أضف role=\"img\" ووسم <title> بداخلها، وللأيقونات الزخرفية أضف aria-hidden=\"true\"."
            ),
            DeepDiveSection(
                title = "متى نختار SVG ومتى نختار Canvas؟",
                explanation = "اختر <svg> للشعارات والأيقونات والرسوم التفاعلية القابلة للتكبير، واختر <canvas> للألعاب السريعة ومعالجة آلاف البكسلات لحظياً عبر JavaScript.",
                tip = "احتفظ بقيمة viewBox داخل <svg> دائماً ليتجاوب الرسم تلقائياً مع أي عرض حاوية."
            )
        ),
        codeExample = """
<iframe
  src="https://www.openstreetmap.org/export/embed.html"
  title="خريطة موقع أكاديمية رواج"
  width="100%" height="260"
  loading="lazy"
  sandbox="allow-scripts allow-same-origin">
</iframe>

<svg viewBox="0 0 120 40" width="120" height="40" role="img" aria-label="شارة التميز">
  <rect x="2" y="2" width="116" height="36" rx="10" fill="#551465" />
  <circle cx="24" cy="20" r="8" fill="#D4A537" />
</svg>
        """.trimIndent(),
        expectedOutput = "إطار خريطة معزول أمنياً بـ sandbox مع شارة متجهية SVG مدمجة",
        quiz = LessonQuiz(
            question = "ما فائدة السمة sandbox داخل وسم <iframe>؟",
            options = listOf(
                "فرض قيود أمنية وعزل المحتوى المضمن لمنع السلوك الضار",
                "تلوين حدود الإطار تلقائياً",
                "تحويل الإطار إلى صورة ثابتة",
                "زيادة سرعة المعالج"
            ),
            correctIndex = 0,
            explanationAr = "السمة sandbox تعزل المحتوى الخارجي وتمنع النوافذ المنبثقة والسكربتات والنماذج إلا بالصلاحيات المحددة."
        ),
        track = DiplomaTrack.HTML
    ),
    DartLesson(
        id = "html_i6",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 6,
        title = "العناصر التفاعلية الأصلية في HTML5 بدون JavaScript",
        subtitle = "استخدام details و summary و dialog و progress و meter و popover",
        durationMinutes = 18,
        coreConcept = "تتضمن HTML5 الحديثة مكونات تفاعلية جاهزة مدمجة في المتصفح—مثل القوائم القابلة للطي والنوافذ المنبثقة ومؤشرات التقدم—تعمل بإتاحة وصول كاملة وبأقل قدر ممكن من الكود.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "القوائم القابلة للطي (<details> و <summary>)",
                explanation = "عنصر <details> ينشئ قسماً يفتح ويغلق بالنقر ولوحة المفاتيح دون أي JavaScript، ويمثل <summary> العنوان الظاهر. يمكن إضافة السمة open ليكون مفتوحاً افتراضياً أو name لتكوين أكورديون مترابط.",
                tip = "مثالي لصفحات الأسئلة الشائعة (FAQ) وتفاصيل مناهج الدبلومات."
            ),
            DeepDiveSection(
                title = "النوافذ الحوارية (<dialog>) والنوافذ المنبثقة (popover)",
                explanation = "يوفر <dialog> نافذة حوارية قياسية تدعم الإغلاق بزر Esc، كما تتيح السمة الحديثة popover مع popovertarget إظهار وإخفاء قوائم وتنبيهات فوق المحتوى بـ HTML فقط.",
                tip = "استخدم <form method=\"dialog\"> داخل <dialog> لإغلاق النافذة تلقائياً عند الضغط على زر التأكيد."
            ),
            DeepDiveSection(
                title = "الفرق بين <progress> و <meter>",
                explanation = "يُستخدم <progress value=\"70\" max=\"100\"> لقياس تقدم مهمة جارية نحو الاكتمال (مثل إنجاز الدبلوم)، بينما يُستخدم <meter min=\"0\" max=\"100\" low=\"40\" high=\"80\" optimum=\"90\" value=\"85\"> لقياس قيمة ضمن نطاق (مثل التقييم أو السعة).",
                tip = "ضع نصاً بديلاً مثل «70%» بين وسمي الفتح والإغلاق لدعم قارئات الشاشة."
            )
        ),
        codeExample = """
<details name="faq" open>
  <summary>هل أحصل على شهادة بعد إتمام دبلوم HTML5؟</summary>
  <p>نعم، بعد إتمام الدروس والمشاريع والاختبارات ومشروع التخرج.</p>
</details>

<label for="trackProgress">تقدمك في الدبلوم:</label>
<progress id="trackProgress" value="75" max="100">75%</progress>

<label for="quizScore">درجة الاختبار:</label>
<meter id="quizScore" min="0" max="100" low="50" high="80" optimum="95" value="90">90%</meter>
        """.trimIndent(),
        expectedOutput = "سؤال شائع قابل للطي مع شريط تقدم progress ومقياس تقييم meter",
        quiz = LessonQuiz(
            question = "ما الوسم الأنسب لتمثيل نسبة إنجاز مهمة جارية (مثل تحميل ملف أو إتمام دورة)؟",
            options = listOf("<progress>", "<meter>", "<range>", "<status>"),
            correctIndex = 0,
            explanationAr = "وسم <progress> مخصص لتقدم المهام نحو الاكتمال، بينما <meter> للقياسات الثابتة ضمن نطاق."
        ),
        track = DiplomaTrack.HTML
    )
)
