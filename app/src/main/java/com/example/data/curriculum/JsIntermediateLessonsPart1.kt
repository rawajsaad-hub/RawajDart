package com.example.data.curriculum

internal val jsIntermediateLessonsPart1: List<DartLesson> = listOf(
    DartLesson(
        id = "js_i1",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 1,
        title = "شجرة DOM الاحترافية: الاستعلام والإنشاء والتحديث الآمن (DOM Mastery)",
        subtitle = "استعلامات querySelector و closest، التحديث المجمع DocumentFragment، وحماية XSS بـ textContent",
        durationMinutes = 24,
        coreConcept = "يمثل DOM (Document Object Model) شجرة برمجية حية لجميع عناصر HTML في الصفحة؛ وإدارة قراءته وتحديثه بكفاءة وأمان عبر DocumentFragment و textContent هي مفتاح بناء واجهات سريعة وخالية من الثغرات.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الاستعلام الدقيق والتنقل في الشجرة (querySelector & closest)",
                explanation = "تعيد querySelector أول عنصر مطابق لمحدد CSS وتعيد querySelectorAll قائمة NodeList ساكنة تدعم forEach. وللتنقل نحو الأعلى باتجاه الأب المطابق لمحدد معين نستخدم element.closest('.card') بدلاً من السلاسل الهشة مثل parentElement.parentElement.",
                tip = "خزّن المراجع للعناصر المتكرر استخدامها في متغيرات const بدلاً من إعادة البحث في DOM داخل كل نقرة."
            ),
            DeepDiveSection(
                title = "الأمان أولاً: textContent مقابل innerHTML",
                explanation = "إدراج مدخلات المستخدم عبر innerHTML يفتح ثغرة XSS خطيرة تتيح حقن وسوم <script> أو أحداث onerror. أما textContent فيتعامل مع النص كنص خام فقط وهو أسرع لأنه لا يستدعي محلل HTML في المتصفح.",
                tip = "عند بناء عناصر ديناميكية مع بيانات مستخدم، أنشئ العناصر بـ document.createElement واملأ نصوصها بـ textContent."
            ),
            DeepDiveSection(
                title = "تجميع الإضافات عبر DocumentFragment لتقليل Reflow",
                explanation = "إضافة 100 عنصر داخل حلقة مباشرة إلى DOM تجبر المتصفح على إعادة حساب التخطيط عشرات المرات. بدلاً من ذلك، أضف جميع العناصر إلى document.createDocumentFragment() في الذاكرة ثم ألحقها بالصفحة بعملية append() واحدة.",
                tip = "استخدم الطرق الحديثة append() و prepend() و before() و remove() و replaceChildren() لبساطتها وقوتها."
            ),
            DeepDiveSection(
                title = "التحكم النظيف بالأنماط والبيانات (classList & dataset)",
                explanation = "تجنب تعديل element.style بشكل مفرط؛ بدلاً منه بدّل الأصناف عبر classList.add / remove / toggle(\"active\", condition). ولربط بيانات وصفية بالعناصر استخدم سمات data-* واقرأها تلقائياً عبر element.dataset.courseId.",
                tip = "استخدم السمة defer على وسم <script src=\"app.js\" defer> لضمان جاهزية شجرة DOM قبل التنفيذ دون حجب العرض."
            )
        ),
        codeExample = """
const listEl = document.querySelector("#coursesList");
const statusEl = document.querySelector("#status");

function renderCourses(courses) {
  const fragment = document.createDocumentFragment();
  for (const item of courses) {
    const li = document.createElement("li");
    li.classList.add("course-item");
    li.dataset.courseId = item.id;
    li.textContent = `${'$'}{item.title} (${'$'}{item.hours} ساعة)`;
    fragment.append(li);
  }
  listEl.replaceChildren(fragment);
  statusEl.textContent = `تم عرض ${'$'}{courses.length} دورات بنجاح`;
}

renderCourses([{ id: "js", title: "دبلوم JavaScript", hours: 40 }]);
        """.trimIndent(),
        expectedOutput = "عرض قائمة الدورات بأمان عبر textContent ودفعة DOM واحدة عبر DocumentFragment",
        quiz = LessonQuiz(
            question = "لماذا يُفضّل استخدام DocumentFragment عند إدراج قائمة كبيرة من العناصر في DOM؟",
            options = listOf(
                "لأنه يجمّع العناصر في الذاكرة ويُلحقها بعملية واحدة تقلل إعادة حساب التخطيط Reflow",
                "لأنه يحوّل HTML تلقائياً إلى JSON",
                "لأنه يمنع تشغيل ملفات CSS على العناصر",
                "لأنه يحفظ العناصر في قاعدة البيانات"
            ),
            correctIndex = 0,
            explanationAr = "استخدام DocumentFragment يمنع إعادة الرسم المتكررة داخل الحلقة ويدفع كل العناصر دفعة واحدة إلى DOM."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_i2",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 2,
        title = "نظام الأحداث المتقدم وتفويض الأحداث (Events & Delegation)",
        subtitle = "مراحل الالتقاط والفقاعة Bubbling، تفويض الأحداث، خيارات المستمعات، والأحداث المخصصة CustomEvent",
        durationMinutes = 24,
        coreConcept = "الأحداث في المتصفح تسري عبر شجرة DOM في ثلاث مراحل؛ وفهم هذه الدورة يمكّنك من استخدام نمط تفويض الأحداث (Event Delegation) لإدارة قوائم ضخمة وديناميكية بمستمع واحد فقط.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "دورة حياة الحدث: الالتقاط والهدف والفقاعة",
                explanation = "عند النقر على زر داخل بطاقة، يبدأ الحدث من document نزولاً نحو الزر (Capturing Phase)، ثم يصل للعنصر المنقور (Target Phase)، ثم يصعد مجدداً نحو الأعلى (Bubbling Phase). افتراضياً تستمع addEventListener في مرحلة الفقاعة.",
                tip = "افهم الفرق بين event.target (العنصر الدقيق الذي نُقر فعلاً) و event.currentTarget (العنصر المرتبط به المستمع)."
            ),
            DeepDiveSection(
                title = "نمط تفويض الأحداث (Event Delegation)",
                explanation = "بدلاً من ربط 500 مستمع click على 500 زر حذف في قائمة، اربط مستمعاً واحداً على القائمة الأب وتحقق عبر event.target.closest('button[data-action]'). يعمل هذا النمط تلقائياً حتى مع العناصر المضافة لاحقاً!",
                tip = "تفويض الأحداث يقلل استهلاك الذاكرة بشكل جذري ويجعل تحديث القوائم أسهل بكثير."
            ),
            DeepDiveSection(
                title = "التحكم الدقيق: preventDefault و خيارات المستمع",
                explanation = "تُوقف event.preventDefault() السلوك الافتراضي للمتصفح (مثل إعادة تحميل الصفحة عند إرسال النموذج). وتتيح الخيارات المتقدمة { once: true } لحذف المستمع تلقائياً بعد أول تنفيذ، و { passive: true } لتسريع التمرير، و { signal } لإلغاء عدة مستمعات دفعة واحدة.",
                tip = "استخدم AbortController مع خيار { signal } لإزالة جميع مستمعات المكون بسطر واحد controller.abort() ومنع تسرب الذاكرة."
            ),
            DeepDiveSection(
                title = "الأحداث المخصصة (CustomEvent) للتواصل بين المكونات",
                explanation = "يمكن لأي وحدة إرسال إشعار منظم لباقي أجزاء الصفحة عبر element.dispatchEvent(new CustomEvent('cart:updated', { detail: { count: 3 }, bubbles: true })) دون ربط المكونات ببعضها مباشرة.",
                tip = "اعتمد تسمية واضحة بنطاق مثل 'auth:login' أو 'course:enrolled' للأحداث المخصصة."
            )
        ),
        codeExample = """
const taskList = document.querySelector("#taskList");
const controller = new AbortController();

taskList.addEventListener("click", (event) => {
  const deleteBtn = event.target.closest("[data-action='delete']");
  if (!deleteBtn) return;

  const taskItem = deleteBtn.closest("li");
  const taskId = taskItem.dataset.id;
  taskItem.remove();

  taskList.dispatchEvent(
    new CustomEvent("task:removed", { detail: { taskId }, bubbles: true })
  );
}, { signal: controller.signal });
        """.trimIndent(),
        expectedOutput = "حذف أي مهمة حالية أو مستقبلية عبر مستمع واحد على الأب وإطلاق حدث مخصص",
        quiz = LessonQuiz(
            question = "ما الفرق الأساسي بين event.target و event.currentTarget داخل مستمع حدث؟",
            options = listOf(
                "target هو العنصر الذي وقع عليه النقر فعلياً، بينما currentTarget هو العنصر الذي رُبط عليه المستمع",
                "كلاهما يشيران دائماً إلى document",
                "target يعمل مع لوحة المفاتيح فقط",
                "currentTarget يعيد نص العنصر بدلاً من الكائن"
            ),
            correctIndex = 0,
            explanationAr = "في تفويض الأحداث يكون currentTarget هو العنصر الأب، بينما target هو العنصر الداخلي الذي استقبل التفاعل."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_i3",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 3,
        title = "النماذج التفاعلية والتحقق المتقدم والتعبيرات النمطية (Forms & RegExp)",
        subtitle = "استخلاص البيانات بـ FormData، واجهة Constraint Validation، والتعبيرات النمطية وتأخير البحث Debounce",
        durationMinutes = 24,
        coreConcept = "النماذج هي قناة الإدخال الرئيسية للمستخدمين؛ وجمع FormData مع التحقق المدمج والتعبيرات النمطية (RegExp) وتقنية Debounce يقدم تجربة سريعة وموثوقة قبل إرسال البيانات للخادم.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "قراءة جميع الحقول بسهولة عبر FormData",
                explanation = "بدلاً من استعلام كل حقل منفرداً بـ querySelector، يجمع new FormData(form) تلقائياً كل الحقول التي تملك سمة name (بما فيها الملفات والقوائم) ويمكن تحويله لكائن عبر Object.fromEntries(formData.entries()).",
                tip = "للخيارات المتعددة (checkboxes) بنفس الاسم استخدم formData.getAll('skills') بدلاً من get()."
            ),
            DeepDiveSection(
                title = "التحقق الأصلي ورسائل الخطأ المخصصة",
                explanation = "يوفر كل حقل خصائص validity و checkValidity() و reportValidity()؛ كما يمكنك ضبط رسالة تحقق عربية دقيقة عبر input.setCustomValidity('كلمة المرور قصيرة') وتفريغها بنص فارغ \"\" فور تصحيح المدخل.",
                tip = "استمع لحدث input لمسح رسالة الخطأ المخصصة فوراً بمجرد أن يبدأ المستخدم بالتصحيح."
            ),
            DeepDiveSection(
                title = "التعبيرات النمطية (Regular Expressions) العملية",
                explanation = "تُستخدم RegExp لفحص الأنماط المعقدة (البريد، أرقام الهواتف، كلمات المرور القوية) عبر .test(str) للتحقق، و .match() للاستخراج، و .replace() للتنقية. تذكر رموز البداية ^ والنهاية $ والمحددات \\d و \\w و + و {min,max}.",
                tip = "تجنب كتابة تعبيرات نمطية شديدة التداخل (Catastrophic Backtracking) واختبرها دائماً على مدخلات غير صالحة."
            ),
            DeepDiveSection(
                title = "تقنية تأخير التنفيذ (Debounce) لحقول البحث",
                explanation = "عند ربط البحث المباشر بحدث input، سيُرسل طلب مع كل حرف يُكتب! دالة Debounce تؤجل التنفيذ لمدة 300ms بعد توقف المستخدم عن الكتابة، فتوفر 80% من طلبات الخادم وتحافظ على سلاسة الواجهة.",
                tip = "استخدم Debounce للبحث والتحقق عبر الخادم، واستخدم Throttle لأحداث التمرير scroll وتغيير الحجم resize."
            )
        ),
        codeExample = """
const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;
const phonePattern = /^\+?[0-9]{9,15}$/;

function validateRegistration(data) {
  const errors = {};
  if (!emailPattern.test(data.email?.trim() ?? "")) {
    errors.email = "صيغة البريد الإلكتروني غير صحيحة";
  }
  if (!phonePattern.test(data.phone?.trim() ?? "")) {
    errors.phone = "رقم الهاتف يجب أن يتكون من 9 إلى 15 رقماً";
  }
  return { isValid: Object.keys(errors).length === 0, errors };
}

console.log(validateRegistration({ email: "sara@rawaj.edu", phone: "+967771234567" }));
        """.trimIndent(),
        expectedOutput = "{ isValid: true, errors: {} }",
        quiz = LessonQuiz(
            question = "ما الوظيفة الرئيسية لتقنية Debounce عند ربطها بحقل بحث تفاعلي؟",
            options = listOf(
                "تأجيل تنفيذ البحث حتى يتوقف المستخدم عن الكتابة لمدة محددة لتقليل الطلبات المتكررة",
                "منع المستخدم من كتابة أكثر من 10 أحرف",
                "تشفير نص البحث قبل عرضه",
                "تحديث الصفحة تلقائياً بعد كل حرف"
            ),
            correctIndex = 0,
            explanationAr = "الـ Debounce ينتظر فترة هدوء قصيرة بعد آخر ضغطة مفتاح ثم ينفذ عملية البحث مرة واحدة فقط."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_i4",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 4,
        title = "الإغلاق البرمجي والنطاق المعجمي وسياق this (Closures & this)",
        subtitle = "كيف تتذكر الدوال بيئتها عبر Closures، بناء Memoize/Debounce، وقواعد this و bind/call/apply",
        durationMinutes = 26,
        coreConcept = "الإغلاق البرمجي (Closure) هو قدرة الدالة الداخلية على الاحتفاظ بالوصول إلى متغيرات الدالة الأم حتى بعد انتهاء تنفيذ الأم؛ وهو من أعمق مفاهيم JavaScript التي تشغّل الحالة الخاصة والذاكرة المخبئية والأحداث.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تشريح النطاق المعجمي والإغلاق (Lexical Scope & Closure)",
                explanation = "يُحدد النطاق في JavaScript حسب مكان كتابة الدالة في الكود (معجمياً) لا مكان استدعائها. عند إرجاع دالة داخلية، يبقي المحرك المتغيرات التي تستخدمها حية في الذاكرة ضمن بيئة محمية لا يمكن لأي كود خارجي العبث بها مباشرة.",
                tip = "استخدم Closures لإنشاء حالة خاصة (Encapsulation) مثل عدّاد أو مدير جلسة دون كشف المتغيرات الداخلية."
            ),
            DeepDiveSection(
                title = "تطبيقات عملية: Debounce والذاكرة المخبئية Memoization",
                explanation = "تعتمد دالة debounce(fn, delay) على closure لتخزين معرّف timerId الخاص بها، وتعتمد memoize(fn) على closure لتخزين كائن Map للنتائج المحسوبة سابقاً فتعيد النتيجة فوراً دون إعادة الحساب المكلف.",
                tip = "انتبه في الذاكرة المخبئية لعدم نموها إلى ما لا نهاية؛ ضع حداً أقصى لعدد العناصر المحفوظة."
            ),
            DeepDiveSection(
                title = "قواعد تحديد قيمة this الأربعة",
                explanation = "تُحدد this وقت الاستدعاء وفق 4 قواعد: (1) الاستدعاء كطريقة كائن obj.fn() يجعلها obj، (2) الاستدعاء بـ new ينشئ كائناً جديداً، (3) call/apply/bind تحددها صراحةً، (4) الدالة العادية الحرة في Strict Mode تجعلها undefined. أما الدالة السهمية => فترث this من النطاق المحيط بها.",
                tip = "لا تستخدم الدالة السهمية كطريقة مباشرة داخل كائن إذا كنت تحتاج this ليشير إلى الكائن نفسه."
            ),
            DeepDiveSection(
                title = "الربط الصريح عبر call و apply و bind",
                explanation = "تستدعي call(ctx, a, b) و apply(ctx, [a, b]) الدالة فوراً بسياق this محدد، بينما تُنشئ bind(ctx) نسخة جديدة مربوطة دائماً بذلك السياق — وهو مفيد جداً عند تمرير طريقة كائن كـ Callback لمستمع حدث.",
                tip = "في الكود الحديث، الدالة السهمية داخل الكلاس أو bind(this) تمنع ضياع سياق this عند تمرير الدوال."
            )
        ),
        codeExample = """
function createCounter(initial = 0) {
  let count = initial; // متغير خاص محمي بالإغلاق
  return {
    increment(step = 1) { count += step; return count; },
    getValue() { return count; }
  };
}

function memoize(fn) {
  const cache = new Map();
  return (arg) => {
    if (cache.has(arg)) return cache.get(arg);
    const result = fn(arg);
    cache.set(arg, result);
    return result;
  };
}

const counter = createCounter(10);
const fastSquare = memoize((n) => n * n);

console.log(counter.increment(5), fastSquare(12), fastSquare(12));
        """.trimIndent(),
        expectedOutput = "15 144 144",
        quiz = LessonQuiz(
            question = "كيف تحدد الدالة السهمية (Arrow Function) قيمة this بداخلها؟",
            options = listOf(
                "ترث قيمة this معجمياً من النطاق الخارجي الذي كُتبت فيه ولا تملك this خاصاً بها",
                "تأخذ this من العنصر الذي استدعاها دائماً",
                "تضبط this تلقائياً على null",
                "تتغير قيمتها باستخدام bind() فقط"
            ),
            correctIndex = 0,
            explanationAr = "الدوال السهمية لا تنشئ ارتباط this خاصاً بها بل ترثه من النطاق المحيط وقت التعريف."
        ),
        track = DiplomaTrack.JAVASCRIPT
    )
)
