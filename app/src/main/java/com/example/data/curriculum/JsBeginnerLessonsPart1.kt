package com.example.data.curriculum

internal val jsBeginnerLessonsPart1: List<DartLesson> = listOf(
    DartLesson(
        id = "js_b1",
        levelId = LevelId.BEGINNER,
        orderInLevel = 1,
        title = "أساسيات JavaScript الحديثة: المتغيرات والنطاق (let, const & Scope)",
        subtitle = "الفرق بين const و let و var، النطاق الكتلي Block Scope، والرفع Hoisting والمنطقة الميتة TDZ",
        durationMinutes = 20,
        coreConcept = "تعتمد JavaScript الحديثة (ES6+) على const للقيم التي لا يُعاد إسنادها و let للقيم المتغيرة داخل نطاق الكتلة { }، مما يقضي على أخطاء التسرب النطاقي والرفع الخفي الشائعة في var.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الفرق الجوهري بين const و let و var",
                explanation = "المتغير المعرّف بـ var يتبع نطاق الدالة (Function Scope) فقط، لذا يتسرب خارج جمل if و for ويسمح بإعادة تعريفه دون خطأ. أما const و let فهما محصوران داخل الكتلة { } (Block Scope) ويمنعان إعادة التعريف داخل نفس النطاق.",
                tip = "اجعل const خيارك الافتراضي دائماً، ولا تستخدم let إلا عندما تحتاج فعلياً لإعادة إسناد المتغير مثل العدادات."
            ),
            DeepDiveSection(
                title = "الرفع (Hoisting) والمنطقة الميتة المؤقتة (TDZ)",
                explanation = "يقوم محرك JavaScript برفع التصريحات في مرحلة التهيئة؛ لكن var تُعطى قيمة undefined مبكراً فتسبب أخطاء صامتة، بينما تبقى const و let في المنطقة الميتة المؤقتة (Temporal Dead Zone) فترمي ReferenceError فور محاولة قراءتها قبل سطر تعريفها.",
                tip = "عرّف المتغيرات دائماً في أعلى النطاق الذي تُستخدم فيه لتكون قراءة الكود خطية وواضحة."
            ),
            DeepDiveSection(
                title = "const مع الكائنات والمصفوفات (ثبات المرجع لا المحتوى)",
                explanation = "الكلمة const تمنع إعادة ربط اسم المتغير بمرجع جديد، لكنها لا تمنع تعديل خصائص الكائن أو إضافة عناصر للمصفوفة بداخلها. إذا أردت منع تعديل المحتوى نفسه فاستخدم Object.freeze().",
                tip = "عند تحديث مصفوفة أو كائن في التطبيقات الحديثة، فضّل إنشاء نسخة جديدة عبر عامل النشر ... بدلاً من التعديل المباشر."
            ),
            DeepDiveSection(
                title = "أدوات التصحيح في وحدة التحكم (Console API)",
                explanation = "لا تقتصر وحدة التحكم على console.log فقط؛ بل توفر console.table() لعرض المصفوفات والكائنات كجدول منسق، و console.warn() / console.error() للتنبيهات، و console.group() لتجميع السجلات المترابطة.",
                tip = "اطبع المتغيرات داخل قوسين مثل console.log({ score, passed }) لتظهر بأسمائها وقيمها بوضوح."
            )
        ),
        codeExample = """
const academyName = "أكاديمية رواج";
let completedCount = 0;

const courses = ["Dart", "Flutter", "JavaScript"];
courses.push("Kotlin"); // مسموح لأن المرجع ثابت

for (let i = 0; i < courses.length; i++) {
  completedCount += 1;
}

const formatCourse = (name) => `مسار ${'$'}{name} التفاعلي`;
const labels = courses.map(formatCourse);

console.log({ academyName, completedCount });
console.log(labels.join(" | "));
        """.trimIndent(),
        expectedOutput = "مسار Dart التفاعلي | مسار Flutter التفاعلي | مسار JavaScript التفاعلي | مسار Kotlin التفاعلي",
        quiz = LessonQuiz(
            question = "ماذا يحدث عند محاولة قراءة متغير معرّف بـ let قبل سطر تعريفه داخل نفس الكتلة؟",
            options = listOf(
                "يرمي المحرك ReferenceError بسبب المنطقة الميتة المؤقتة TDZ",
                "يُرجع القيمة undefined بصمت دون خطأ",
                "يحوّله تلقائياً إلى null",
                "يُعيد قيمة فارغة \"\""
            ),
            correctIndex = 0,
            explanationAr = "متغيرات let و const تكون في Temporal Dead Zone قبل سطر تعريفها وترمي ReferenceError عند الوصول المبكر."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_b2",
        levelId = LevelId.BEGINNER,
        orderInLevel = 2,
        title = "أنواع البيانات والتحويل الصريح والمقارنة الصارمة (Types & Coercion)",
        subtitle = "الأنواع الأولية السبعة، فخاخ == مقابل ===، قيم Truthy/Falsy، ودقة الأرقام و BigInt",
        durationMinutes = 22,
        coreConcept = "JavaScript لغة ديناميكية الأنواع تضم 7 أنواع أولية (Primitives) بجانب الكائنات (Objects)؛ وإتقان التحويل الصريح للأنواع واستخدام المقارنة الصارمة === يحميك من أكثر أخطاء الويب شيوعاً.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الأنواع الأولية السبعة مقابل الكائنات المرجعية",
                explanation = "الأنواع الأولية هي: string و number و boolean و undefined و null و symbol و bigint، وتُنسخ بالقيمة (By Value) وهي غير قابلة للتغيير. أما الكائنات والمصفوفات والدوال فتُمرر بالمرجع (By Reference). لاحظ أن typeof null تُعيد \"object\" وهو خطأ تاريخي معروف في اللغة.",
                tip = "للتحقق من المصفوفات استخدم Array.isArray(value) وليس typeof لأن typeof [] يعيد \"object\"."
            ),
            DeepDiveSection(
                title = "المقارنة الصارمة === مقابل المرنة == و Object.is()",
                explanation = "المعامل == يقوم بتحويل ضمني خفي للأنواع فقد يعتبر \"0\" == false صحيحاً! أما === فيقارن القيمة والنوع معاً دون تحويل. وللحالات النادرة مثل مقارنة NaN مع NaN أو +0 مع -0 نستخدم Object.is(a, b).",
                tip = "استخدم === و !== في 99% من حالات المقارنة لتجنب المفاجآت المنطقية."
            ),
            DeepDiveSection(
                title = "قيم Truthy و Falsy والتحويل الصريح",
                explanation = "توجد 7 قيم Falsy فقط في JavaScript: false و 0 و -0 و 0n و \"\" و null و undefined و NaN؛ وما عداها يُعامل كـ Truthy (حتى المصفوفة الفارغة [] والكائن الفارغ {}). وللتحويل الواضح نستخدم Number() و String() و Boolean().",
                tip = "قبل تحويل نص مدخل من المستخدم إلى رقم، تحقق عبر Number.isFinite(Number(input)) لضمان صلاحيته."
            ),
            DeepDiveSection(
                title = "دقة الأرقام العشرية و NaN و BigInt",
                explanation = "تُخزن الأرقام بصيغة IEEE 754 ذات 64 بت، لذا 0.1 + 0.2 يساوي 0.30000000000000004؛ للحسابات المالية نستخدم القروش كأعداد صحيحة أو التقريب المنسق. وعندما تفشل عملية حسابية ينتج NaN ويجب فحصه عبر Number.isNaN() لا بـ ===.",
                tip = "للمعرّفات الرقمية الضخمة التي تتجاوز Number.MAX_SAFE_INTEGER استخدم BigInt بإضافة n مثل 9007199254740993n."
            )
        ),
        codeExample = """
const rawPrice = "149.50";
const parsedPrice = Number(rawPrice);
const isValidPrice = Number.isFinite(parsedPrice);

const exactCompare = ("5" === 5);       // false
const looseCompare = ("5" == 5);        // true (تجنبها!)
const isNotANum = Number.isNaN(Number("abc")); // true

const invoiceCents = 1999 + 501; // حساب مالي دقيق بالهللات
const formattedTotal = (invoiceCents / 100).toFixed(2);

console.log({ isValidPrice, exactCompare, looseCompare, isNotANum, formattedTotal });
        """.trimIndent(),
        expectedOutput = "{ isValidPrice: true, exactCompare: false, looseCompare: true, isNotANum: true, formattedTotal: '25.00' }",
        quiz = LessonQuiz(
            question = "ما النتيجة الصحيحة لتعبير Array.isArray([]) و typeof null على الترتيب؟",
            options = listOf(
                "true و \"object\"",
                "true و \"null\"",
                "false و \"null\"",
                "true و \"array\""
            ),
            correctIndex = 0,
            explanationAr = "Array.isArray([]) يعيد true بينما typeof null يعيد \"object\" بسبب سلوك تاريخي في مواصفة JavaScript."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_b3",
        levelId = LevelId.BEGINNER,
        orderInLevel = 3,
        title = "العوامل المنطقية وهياكل التحكم واتخاذ القرار (Control Flow)",
        subtitle = "الشروط المتقدمة، Guard Clauses، معامل الدمج الفارغ ??، والوصول الاختياري الآمن ?.",
        durationMinutes = 20,
        coreConcept = "تتيح هياكل التحكم الحديثة توجيه مسار البرنامج بوضوح دون تداخلات عميقة، وذلك عبر الإرجاع المبكر Guard Clauses والعوامل الذكية مثل ?? و ?. التي تحمي الكود من القيم الفارغة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "نمط الحماية المبكرة (Guard Clauses)",
                explanation = "بدلاً من تداخل عدة جمل if داخل بعضها (هرم الهلاك)، افحص شروط الرفض أو الخطأ في بداية الدالة وأرجع النتيجة مبكراً؛ فيبقى المنطق الرئيسي مسطحاً وسهل القراءة والصيانة.",
                tip = "إذا تجاوز تداخل جمل if مستويين، أعد هيكلتها باستخدام Guard Clauses أو خريطة بحث Object/Map."
            ),
            DeepDiveSection(
                title = "الفرق الحاسم بين || و ?? (Nullish Coalescing)",
                explanation = "المعامل || يستبدل القيمة اليسرى بكل قيم Falsy بما فيها 0 و \"\" و false، مما يفسد قيماً صحيحة مثل درجة صفرية! أما معامل ?? فلا يعود للقيمة الافتراضية إلا عندما تكون اليسرى null أو undefined فقط.",
                tip = "استخدم ?? دائماً للقيم الافتراضية للعدادات والأرقام والنصوص مثل const score = inputScore ?? 0."
            ),
            DeepDiveSection(
                title = "الوصول الاختياري الآمن ?. (Optional Chaining)",
                explanation = "عند قراءة خاصية متداخلة مثل user?.profile?.city أو استدعاء دالة اختيارية callback?.()، يتوقف التعبير بأمان ويعيد undefined إذا كان أحد الأطراف null أو undefined بدلاً من إيقاف التطبيق بخطأ TypeError.",
                tip = "ادمج ?. مع ?? لكتابة سطر واحد آمن وأنيق: const city = student?.address?.city ?? \"غير محدد\"."
            ),
            DeepDiveSection(
                title = "جملة switch والمعامل الثلاثي ?:",
                explanation = "تُستخدم switch لمقارنة قيمة واحدة بعدة حالات متطابقة صارماً (===) مع تذكر كتابة break أو return في كل حالة لمنع التتابع غير المقصود (Fallthrough). أما المعامل الثلاثي ?: فممتاز للتعبيرات القصيرة الواضحة.",
                tip = "تجنب تداخل المعاملات الثلاثية (? : ? :) لأنها تصعّب القراءة، واستبدلها بدالة صغيرة واضحة."
            )
        ),
        codeExample = """
function evaluateStudent(student) {
  if (!student) return "بيانات الطالب غير متوفرة";

  const score = student.exam?.score ?? 0; // يحافظ على 0 ولا يستبدله!
  const city = student.profile?.city ?? "غير محدد";
  const status = score >= 60 ? "ناجح" : "يحتاج مراجعة";

  let grade;
  switch (true) {
    case score >= 90: grade = "امتياز"; break;
    case score >= 75: grade = "جيد جداً"; break;
    case score >= 60: grade = "ناجح"; break;
    default: grade = "راسب";
  }
  return `${'$'}{student.name} (${'$'}{city}): ${'$'}{score}% - ${'$'}{status} [${'$'}{grade}]`;
}

console.log(evaluateStudent({ name: "سارة", exam: { score: 0 } }));
        """.trimIndent(),
        expectedOutput = "سارة (غير محدد): 0% - يحتاج مراجعة [راسب]",
        quiz = LessonQuiz(
            question = "ما ناتج التعبير (0 ?? 100) مقارنة بـ (0 || 100) في JavaScript؟",
            options = listOf(
                "0 للـ ?? و 100 للـ ||",
                "100 لكليهما",
                "0 لكليهما",
                "undefined للـ ?? و 0 للـ ||"
            ),
            correctIndex = 0,
            explanationAr = "المعامل ?? يتحقق فقط من null و undefined فيُبقي الصفر 0، بينما || يعامل 0 كـ Falsy فيعيد 100."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_b4",
        levelId = LevelId.BEGINNER,
        orderInLevel = 4,
        title = "الحلقات التكرارية ومعالجة النصوص الاحترافية (Loops & Strings)",
        subtitle = "اختيار الحلقة الأنسب (for, for...of, while) وإتقان القوالب النصية ودوال النصوص",
        durationMinutes = 20,
        coreConcept = "تُستخدم الحلقات لتكرار العمليات بدقة، وتقدم ES6+ حلقة for...of النظيفة للمرور على المصفوفات والنصوص، إلى جانب ترسانة من دوال النصوص والقوالب النصية لبناء محتوى ديناميكي متقن.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الفرق بين for و for...of و for...in",
                explanation = "حلقة for التقليدية تمنحك تحكماً كاملاً بالعداد والفهرس؛ وحلقة for...of تمر مباشرة على قيم المصفوفات والنصوص و Set و Map؛ أما for...in فتمر على أسماء الخصائص القابلة للتعداد في الكائنات (ولا يُنصح بها للمصفوفات).",
                tip = "استخدم for (const [index, item] of list.entries()) للحصول على الفهرس والقيمة معاً بأناقة."
            ),
            DeepDiveSection(
                title = "حلقات while و do...while والتحكم بـ break و continue",
                explanation = "نستخدم while عندما لا نعرف عدد التكرارات مسبقاً (مثل انتظار شرط تحقق)، و do...while عندما يجب تنفيذ الكتلة مرة واحدة على الأقل. الكلمة continue تتخطى الدورة الحالية، و break تخرج من الحلقة فوراً.",
                tip = "تأكد دائماً من تحديث متغير الشرط داخل while لتفادي الحلقات اللانهائية التي تجمد المتصفح."
            ),
            DeepDiveSection(
                title = "القوالب النصية متعددة الأسطر (Template Literals)",
                explanation = "باستخدام علامات الإمالة الخلفية `...` يمكنك كتابة نصوص متعددة الأسطر وتضمين أي تعبير JavaScript داخل \${...} دون الحاجة لعمليات الجمع المتكررة + التي تكثر فيها أخطاء المسافات.",
                tip = "يمكنك استدعاء دوال أو استخدام المعامل الثلاثي مباشرة داخل \${...} لتنسيق الرسائل بوضوح."
            ),
            DeepDiveSection(
                title = "تنظيف وتحليل النصوص بدوال String الحديثة",
                explanation = "النصوص في JavaScript غير قابلة للتعديل (Immutable)، لذا تعيد دوال مثل trim() و toLowerCase() و slice() و replaceAll() و split() و padStart() نصاً جديداً. وهي أساسية لتنظيف مدخلات البحث والنماذج.",
                tip = "عند مقارنة نصوص بحث عربية أو إنجليزية، اجمع trim().toLowerCase() قبل includes() لضمان نتائج دقيقة."
            )
        ),
        codeExample = """
const rawTags = "  JavaScript,  es6 , DOM,  async  ";
const normalized = [];

for (const part of rawTags.split(",")) {
  const clean = part.trim();
  if (!clean) continue;
  normalized.push(`#${'$'}{clean.toLowerCase()}`);
}

const invoiceCode = String(42).padStart(5, "0");
const summary = `الوسوم (${'$'}{normalized.length}): ${'$'}{normalized.join(" ")} | رقم: INV-${'$'}{invoiceCode}`;
console.log(summary);
        """.trimIndent(),
        expectedOutput = "الوسوم (4): #javascript #es6 #dom #async | رقم: INV-00042",
        quiz = LessonQuiz(
            question = "أي حلقة هي الأنسب والأكثر أماناً للمرور مباشرة على قيم عناصر مصفوفة في JavaScript الحديثة؟",
            options = listOf("for...of", "for...in", "switch...of", "foreach_key"),
            correctIndex = 0,
            explanationAr = "الحلقة for...of مصممة خصيصاً للمرور على قيم الكائنات القابلة للتكرار مثل المصفوفات والنصوص و Set و Map."
        ),
        track = DiplomaTrack.JAVASCRIPT
    )
)
