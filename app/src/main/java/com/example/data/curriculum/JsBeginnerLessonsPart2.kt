package com.example.data.curriculum

internal val jsBeginnerLessonsPart2: List<DartLesson> = listOf(
    DartLesson(
        id = "js_b5",
        levelId = LevelId.BEGINNER,
        orderInLevel = 5,
        title = "الدوال المتعمقة: الدوال السهمية والبارامترات والدوال النقية",
        subtitle = "إتقان Declaration و Expression و Arrow Functions ومعاملات ...rest والـ Higher-Order Functions",
        durationMinutes = 22,
        coreConcept = "الدوال في JavaScript هي كائنات من الدرجة الأولى يمكن تخزينها في متغيرات وتمريرها كمعاملات وإرجاعها من دوال أخرى، وهو الأساس الذي تقوم عليه البرمجة الوظيفية والأحداث والبرمجة غير المتزامنة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "أنواع تعريف الدوال والفرق في السلوك",
                explanation = "التصريح المباشر function greet(){} يُرفع كاملاً فيمكن استدعاؤه قبل سطر كتابته؛ بينما التعبير const greet = function(){} والدالة السهمية const greet = () => {} لا تُرفع قيمتها قبل التهيئة، وتمتاز الدالة السهمية بإرجاع ضمني مختصر وعدم امتلاكها لـ this خاص بها.",
                tip = "عند إرجاع كائن مباشرة من دالة سهمية مختصرة، أحطه بقوسين: const makeUser = (name) => ({ name, active: true })."
            ),
            DeepDiveSection(
                title = "المعاملات الافتراضية ومعامل الباقي (...rest)",
                explanation = "المعاملات الافتراضية مثل (tax = 0.15) تُطبق فقط عند تمرير undefined. أما معامل الباقي (...numbers) فيجمع عدداً غير محدود من المعاملات الإضافية في مصفوفة حقيقية، ليحل محل كائن arguments القديم.",
                tip = "ضع معامل ...rest دائماً كآخر معامل في قائمة الدالة، واستخدم تفكيك الكائن كمعامل عند تجاوز 3 معاملات."
            ),
            DeepDiveSection(
                title = "الدوال ذات الترتيب الأعلى (Higher-Order Functions)",
                explanation = "الدالة ذات الترتيب الأعلى هي دالة تستقبل دالة أخرى كمعامل (Callback) أو تُرجع دالة جديدة. هذا النمط يمنحك مرونة هائلة لإعادة استخدام المنطق مثل إنشاء مصنع خصومات أو دوال تحقق قابلة للتخصيص.",
                tip = "تمرير دوال صغيرة مسماة مثل courses.filter(isActive) يجعل الكود يُقرأ كجملة واضحة."
            ),
            DeepDiveSection(
                title = "الدوال النقية (Pure Functions) وتجنب الآثار الجانبية",
                explanation = "الدالة النقية تُعيد دائماً نفس الناتج لنفس المدخلات ولا تعدّل أي متغير خارجي أو مصفوفة أصلية. الاعتماد على الدوال النقية يجعل اختبار الكود وصيانته واكتشاف الأخطاء أسهل بعشرات المرات.",
                tip = "افصل الدوال النقية (الحسابات والتحويلات) عن الدوال ذات الآثار الجانبية (الشبكة وتعديل DOM والتخزين)."
            )
        ),
        codeExample = """
const createDiscount = (rate = 0.1) => (price) => Number((price * (1 - rate)).toFixed(2));
const studentDiscount = createDiscount(0.2);

function sumAll(label, ...values) {
  const total = values.reduce((acc, n) => acc + n, 0);
  return `${'$'}{label}: ${'$'}{total}`;
}

const prices = [100, 250, 400];
const discounted = prices.map(studentDiscount);

console.log(discounted);
console.log(sumAll("المجموع بعد الخصم", ...discounted));
        """.trimIndent(),
        expectedOutput = "[ 80, 200, 320 ]\nالمجموع بعد الخصم: 600",
        quiz = LessonQuiz(
            question = "كيف نُرجع كائناً مباشراً باستخدام الإرجاع الضمني في دالة سهمية بسطر واحد؟",
            options = listOf(
                "const fn = (id) => ({ id, ok: true })",
                "const fn = (id) => { id, ok: true }",
                "const fn = (id) => return { id, ok: true }",
                "const fn = (id) -> { id: id }"
            ),
            correctIndex = 0,
            explanationAr = "إحاطة الكائن بقوسين ({ ... }) تمنع المحرك من تفسير القوسين المعقوفين كجسم دالة."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_b6",
        levelId = LevelId.BEGINNER,
        orderInLevel = 6,
        title = "المصفوفات والتحويل الوظيفي الاحترافي (Arrays Deep Dive)",
        subtitle = "إتقان map و filter و reduce و flatMap والنسخ غير المدمر toSorted وتفكيك المصفوفات",
        durationMinutes = 24,
        coreConcept = "دوال المصفوفات الوظيفية هي العمود الفقري لمعالجة البيانات في تطبيقات الويب الحديثة؛ فهي تحوّل البيانات وتصفيها وتجمعها بأسلوب تصريحي نظيف يحافظ على المصفوفة الأصلية سليمة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "دوال التحويل والتصفية والتسطيح (map, filter, flatMap)",
                explanation = "تُنشئ map مصفوفة جديدة بنفس الطول بعد تحويل كل عنصر، وتُرجع filter العناصر التي تحقق الشرط فقط، بينما تجمع flatMap بين map والتسطيح بمستوى واحد مما يجعلها مثالية لاستخراج قوائم فرعية.",
                tip = "لا تستخدم map إذا لم تكن تحتاج المصفوفة الجديدة؛ استخدم forEach أو for...of للآثار الجانبية فقط."
            ),
            DeepDiveSection(
                title = "قوة reduce في التجميع والتصنيف وبناء الإحصائيات",
                explanation = "تختزل reduce المصفوفة إلى قيمة واحدة: رقم (مجموع/متوسط)، أو كائن (تجميع حسب الفئة Group By)، أو مصفوفة مخصصة. مرّر دائماً قيمة ابتدائية (Initial Value) لتجنب الانهيار مع المصفوفات الفارغة.",
                tip = "في ES2024 توفّر Object.groupBy(items, item => item.category) طريقة مباشرة ونظيفة للتجميع حسب الفئة."
            ),
            DeepDiveSection(
                title = "البحث والفرز الآمن (find, some, every, toSorted)",
                explanation = "تتوقف find و some و every فور إيجاد النتيجة مما يجعلها سريعة جداً. انتبه إلى أن sort() التقليدية ترتّب أبجدياً وتعدل المصفوفة الأصلية! للفرز الرقمي الآمن استخدم [...nums].sort((a, b) => a - b) أو nums.toSorted((a, b) => a - b).",
                tip = "استخدم at(-1) للوصول المباشر لآخر عنصر في المصفوفة بدلاً من arr[arr.length - 1]."
            ),
            DeepDiveSection(
                title = "تفكيك المصفوفات وعامل النشر (...spread)",
                explanation = "يتيح التفكيك استخراج العناصر بوضوح مثل const [first, second, ...others] = list، كما يسهّل تبديل قيمتي متغيرين في سطر واحد [a, b] = [b, a]. ويُستخدم ...spread لدمج مصفوفات أو إضافة عنصر دون تعديل الأصل.",
                tip = "تذكر أن [...arr] يصنع نسخة سطحية؛ إذا احتوت المصفوفة على كائنات متداخلة استخدم structuredClone(arr)."
            )
        ),
        codeExample = """
const students = [
  { name: "أحمد", track: "JS", score: 92 },
  { name: "ليلى", track: "JS", score: 85 },
  { name: "عمر", track: "CSS", score: 54 },
  { name: "نور", track: "JS", score: 78 }
];

const jsPassed = students
  .filter((s) => s.track === "JS" && s.score >= 60)
  .sort((a, b) => b.score - a.score);

const avgScore = jsPassed.reduce((sum, s) => sum + s.score, 0) / jsPassed.length;
const [topStudent, ...rest] = jsPassed;

console.log(`الأول: ${'$'}{topStudent.name} | البقية: ${'$'}{rest.length} | المتوسط: ${'$'}{avgScore.toFixed(1)}`);
        """.trimIndent(),
        expectedOutput = "الأول: أحمد | البقية: 2 | المتوسط: 85.0",
        quiz = LessonQuiz(
            question = "لماذا يعيد [10, 2, 1].sort() النتيجة [1, 10, 2] في JavaScript؟",
            options = listOf(
                "لأن sort() بدون دالة مقارنة تحوّل العناصر لنصوص وترتبها أبجدياً",
                "لأن المصفوفة تحتوي على أرقام زوجية وفردية",
                "لأن sort() ترتب تنازلياً افتراضياً",
                "لأن الرقم 10 أكبر من الحد الأقصى للفرز"
            ),
            correctIndex = 0,
            explanationAr = "لفرز الأرقام تصاعدياً بشكل صحيح يجب تمرير دالة مقارنة: (a, b) => a - b."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_b7",
        levelId = LevelId.BEGINNER,
        orderInLevel = 7,
        title = "الكائنات وتفكيك الخصائص والنسخ العميق (Objects Deep Dive)",
        subtitle = "اختصارات الكائنات، التفكيك المتداخل، Object.entries/fromEntries، والفرق بين النسخ السطحي والعميق",
        durationMinutes = 22,
        coreConcept = "الكائنات هي بنية التمثيل الأساسية لكل الكيانات في JavaScript؛ ومعرفة طرق تفكيكها وتحويلها بـ Object.entries ونسخها بعمق عبر structuredClone تمنع أخطاء التعديل المشترك في الذاكرة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "بناء الكائنات الحديثة والخصائص المحسوبة",
                explanation = "تسمح ES6 باختصار الخصائص عندما يطابق اسم المتغير اسم المفتاح ({ name, level })، وتعريف الدوال مباشرة دون كلمة function، واستخدام مفاتيح ديناميكية محسوبة بين قوسين مربعين مثل { [fieldName]: value }.",
                tip = "للفحص الآمن عن ملكية خاصية داخل كائن استخدم Object.hasOwn(obj, \"key\") الحديثة بدلاً من hasOwnProperty."
            ),
            DeepDiveSection(
                title = "تفكيك الكائنات وإعادة التسمية والقيم الافتراضية",
                explanation = "يمكن استخراج الخصائص المتداخلة وإعطاؤها أسماء بديلة وقيماً افتراضية في خطوة واحدة مثل const { title: courseTitle, hours = 10 } = course، مما يجعل دوال المكونات وواجهات الـ API شديدة الوضوح.",
                tip = "لتفادي خطأ تفكيك undefined في معاملات الدوال، أضف = {} كقيمة افتراضية للمعامل نفسه."
            ),
            DeepDiveSection(
                title = "تحويل الكائنات عبر Object.keys و entries و fromEntries",
                explanation = "يمكنك تحويل أي كائن إلى مصفوفة أزواج [key, value] عبر Object.entries(obj) لتطبيق filter و map عليها، ثم إعادتها كائناً جديداً عبر Object.fromEntries() — وهو نمط قوي جداً لتصفية أو تحويل خصائص الكائنات.",
                tip = "استخدم Object.entries() عند الحاجة لطباعة أو معالجة حقول نموذج ديناميكية دون معرفة أسمائها مسبقاً."
            ),
            DeepDiveSection(
                title = "النسخ السطحي مقابل النسخ العميق (structuredClone)",
                explanation = "النسخ عبر { ...obj } أو Object.assign() سطحي فقط؛ أي أن الكائنات المتداخلة تبقى مشتركة بنفس المرجع وتعديلها يغيّر الأصل! للنسخ العميق الحقيقي استخدم الدالة القياسية structuredClone(obj) التي تدعم حتى Date و Map و Set.",
                tip = "تجنب JSON.parse(JSON.stringify(obj)) للنسخ العميق لأنها تفقد التواريخ والدوال و undefined و Map/Set."
            )
        ),
        codeExample = """
const field = "rating";
const course = {
  id: "js-101",
  title: "دبلوم JavaScript",
  meta: { lessons: 24, active: true },
  [field]: 4.9
};

const { title: courseName, meta: { lessons }, level = "شامل" } = course;

// تحويل قيم الكائن عبر entries + fromEntries
const numericOnly = Object.fromEntries(
  Object.entries(course).filter(([, val]) => typeof val === "number")
);

const deepCopy = structuredClone(course);
deepCopy.meta.lessons = 30; // لا يؤثر على course.meta.lessons

console.log({ courseName, lessons, level, numericOnly, originalLessons: course.meta.lessons });
        """.trimIndent(),
        expectedOutput = "{ courseName: 'دبلوم JavaScript', lessons: 24, level: 'شامل', numericOnly: { rating: 4.9 }, originalLessons: 24 }",
        quiz = LessonQuiz(
            question = "ما الطريقة القياسية الحديثة لإنشاء نسخة عميقة (Deep Clone) من كائن يحتوي على كائنات متداخلة وتواريخ؟",
            options = listOf("structuredClone(obj)", "{ ...obj }", "Object.assign({}, obj)", "Object.freeze(obj)"),
            correctIndex = 0,
            explanationAr = "الدالة القياسية structuredClone() تنسخ الكائنات المتداخلة بعمق مع الحفاظ على أنواع مثل Date و Map و Set."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_b8",
        levelId = LevelId.BEGINNER,
        orderInLevel = 8,
        title = "هياكل البيانات الحديثة و JSON والتدويل (Map, Set, JSON & Intl)",
        subtitle = "استخدام Map و Set للبحث السريع، تحليل JSON بأمان، وتنسيق التواريخ والعملات العربية بـ Intl",
        durationMinutes = 22,
        coreConcept = "توفر JavaScript الحديثة هياكل بيانات عالية الكفاءة مثل Map و Set بجانب أدوات JSON وواجهة التدويل Intl لتنسيق التواريخ والأرقام والعملات العربية بدقة دون الحاجة لمكتبات خارجية ضخمة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "المجموعات Set وإزالة التكرار والعمليات الرياضية",
                explanation = "يخزن Set قيماً فريدة فقط ويوفر فحصاً سريعاً عبر has() بزمن O(1) مقارنة بـ includes() في المصفوفات O(n). ويمكن إزالة التكرار من أي مصفوفة بسطر واحد: [...new Set(items)].",
                tip = "استخدم Set لتتبع المعرّفات المختارة (مثل الدروس المكتملة أو العناصر المحددة) لسرعة الفحص ومنع التكرار."
            ),
            DeepDiveSection(
                title = "الخرائط Map كبديل متفوق للكائنات عند المفاتيح الديناميكية",
                explanation = "على عكس الكائنات التي تحوّل كل مفتاح إلى نص، يقبل Map أي نوع كمفتاح (كائن، رقم، دالة)، ويحفظ ترتيب الإدخال، ويعرف حجمه فوراً عبر .size، وهو أسرع في الإضافة والحذف المتكرر.",
                tip = "استخدم الكائن العادي لسجلات ثابتة البنية (DTO/JSON)، واستخدم Map للذاكرة المؤقتة (Cache) والبيانات الديناميكية."
            ),
            DeepDiveSection(
                title = "تحويل البيانات بـ JSON.stringify و JSON.parse بأمان",
                explanation = "يُستخدم JSON لنقل البيانات عبر الشبكة وحفظها في التخزين المحلي. يقبل JSON.stringify معامل replacer ومسافة تنسيق (2) لطباعة جميلة، بينما يجب دائماً إحاطة JSON.parse بـ try/catch لأن أي نص تالف يرمي SyntaxError.",
                tip = "انتبه أن JSON.stringify يتجاهل الخصائص ذات القيمة undefined والدوال والـ Symbol تلقائياً."
            ),
            DeepDiveSection(
                title = "تنسيق التواريخ والأرقام والعملات العربية بـ Intl API",
                explanation = "واجهة Intl المدمجة في المتصفح تنسّق التواريخ (Intl.DateTimeFormat) والعملات والأرقام (Intl.NumberFormat) والوقت النسبي (Intl.RelativeTimeFormat) باللغة العربية (ar-SA أو ar-YE) دون أي مكتبة إضافية.",
                tip = "خزّن التواريخ دائماً بصيغة ISO UTC في قواعد البيانات، ونسّقها بالمنطقة المحلية للمستخدم فقط عند العرض بـ Intl."
            )
        ),
        codeExample = """
const rawIds = ["js_b1", "js_b2", "js_b1", "js_b3"];
const uniqueIds = [...new Set(rawIds)];

const progressMap = new Map();
progressMap.set("JS", { completed: uniqueIds.length, total: 24 });

const currency = new Intl.NumberFormat("ar-SA", {
  style: "currency",
  currency: "SAR"
}).format(1250.5);

const payload = JSON.stringify({ track: "JS", done: uniqueIds }, null, 2);
const parsed = JSON.parse(payload);

console.log({ count: progressMap.get("JS").completed, currency, parsedCount: parsed.done.length });
        """.trimIndent(),
        expectedOutput = "{ count: 3, currency: '١٬٢٥٠٫٥٠ ر.س.', parsedCount: 3 }",
        quiz = LessonQuiz(
            question = "ما ميزة استخدام Map على الكائن العادي {} عند بناء ذاكرة تخزين مؤقت (Cache) متغيرة؟",
            options = listOf(
                "يقبل أي نوع كمفتاح ويملك خاصية .size وأداءً أفضل للإضافة والحذف المتكرر",
                "يتحول تلقائياً إلى JSON دون تحويل",
                "لا يمكن حذف مفاتيحه بعد إنشائها",
                "يعمل فقط مع الأرقام الصحيحة"
            ),
            correctIndex = 0,
            explanationAr = "يوفر Map مفاتيح من أي نوع وخاصية .size مباشرة وأداءً محسنًا لعمليات الإضافة والحذف المستمرة."
        ),
        track = DiplomaTrack.JAVASCRIPT
    )
)
