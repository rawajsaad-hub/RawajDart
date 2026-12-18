package com.example.data.curriculum

internal val jsIntermediateLessonsPart2: List<DartLesson> = listOf(
    DartLesson(
        id = "js_i5",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 5,
        title = "البرمجة كائنية التوجه والسلسلة النموذجية (Classes & Prototypes)",
        subtitle = "الأصناف الحديثة، الحقول الخاصة #private، الوراثة بـ extends/super، وفهم Prototype Chain",
        durationMinutes = 26,
        coreConcept = "تعتمد JavaScript في جوهرها على الوراثة النموذجية (Prototypal Inheritance)، وتقدّم صياغة class الحديثة طبقة منظمة فوقها مع دعم حقيقي للحقول الخاصة (#) والـ getters/setters والدوال الثابتة static.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "بناء الأصناف والوراثة عبر extends و super",
                explanation = "يُنفذ constructor عند إنشاء كائن جديد بـ new. وعندما يرث صنف فرعي من صنف أب باستخدام extends، يجب استدعاء super(...) قبل استخدام this لتهيئة خصائص الأب، ويمكن إعادة تعريف الطرق (Override) وتوسيعها عبر super.method().",
                tip = "فضّل التركيب (Composition) على سلاسل الوراثة العميقة؛ اجعل الوراثة بعمق مستوى أو مستويين على الأكثر."
            ),
            DeepDiveSection(
                title = "التغليف الحقيقي بالحقول الخاصة (#private) و getters/setters",
                explanation = "إضافة علامة # قبل اسم الخاصية أو الدالة مثل #balance تجعلها خاصة تماماً على مستوى المحرك ولا يمكن قراءتها من خارج الصنف. وتسمح get و set بفرض قواعد تحقق صارمة عند القراءة والكتابة.",
                tip = "استخدم #private لحماية البيانات الحساسة مثل الرصيد أو الحالة الداخلية، ووفّر طرقاً عامة واضحة لتعديلها."
            ),
            DeepDiveSection(
                title = "الخصائص والدوال الثابتة (static)",
                explanation = "تُرتبط الطرق الثابتة static بالصنف نفسه لا بالنسخ الفردية (مثل Course.fromJson(data) أو Math.max)، وهي مثالية لدوال المصنع Factory Methods وعدادات النسخ وثوابت الإعداد.",
                tip = "تذكّر أن this داخل دالة static يشير إلى الصنف نفسه وليس إلى كائن نسخة."
            ),
            DeepDiveSection(
                title = "كيف تعمل السلسلة النموذجية (Prototype Chain) تحت الغطاء؟",
                explanation = "كل كائن يمتلك رابطاً داخلياً [[Prototype]] يشير إلى نموذجه الأولي. عند طلب خاصية غير موجودة في الكائن، يبحث المحرك عنها صعوداً في السلسلة حتى يجدها أو يصل إلى null؛ وجميع طرق الصنف تُخزن مرة واحدة في ClassName.prototype لتوفير الذاكرة.",
                tip = "لا تعدّل أبداً النماذج المدمجة مثل Array.prototype أو Object.prototype لتفادي تضارب المكتبات."
            )
        ),
        codeExample = """
class BankAccount {
  #balance = 0;

  constructor(owner, initial = 0) {
    this.owner = owner;
    this.deposit(initial);
  }

  deposit(amount) {
    if (amount <= 0) throw new Error("المبلغ يجب أن يكون موجباً");
    this.#balance += amount;
  }

  get balance() {
    return this.#balance;
  }

  static createDemo(owner) {
    return new BankAccount(owner, 500);
  }
}

const acc = BankAccount.createDemo("خالد");
acc.deposit(250);
console.log(`${'$'}{acc.owner}: ${'$'}{acc.balance} ر.س`);
        """.trimIndent(),
        expectedOutput = "خالد: 750 ر.س",
        quiz = LessonQuiz(
            question = "كيف نعرّف خاصية خاصة حقيقية (Private Field) لا يمكن الوصول إليها من خارج الصنف في ES2022+؟",
            options = listOf(
                "بإضافة الرمز # قبل اسم الخاصية مثل #balance",
                "بإضافة الرمز _ مثل _balance",
                "باستخدام الكلمة المفتاحية hidden balance",
                "بتعريفها خارج جسم class"
            ),
            correctIndex = 0,
            explanationAr = "البادئة # تفرض الخصوصية الصارمة على مستوى المحرك، بينما _ مجرد اتفاق تسمية لا يمنع الوصول."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_i6",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 6,
        title = "وحدات ES Modules وتنظيم المشاريع الكبيرة (Modules & Architecture)",
        subtitle = "تقسيم الكود بـ import/export، التحميل الكسول Dynamic import()، ومنع تلويث النطاق العالمي",
        durationMinutes = 20,
        coreConcept = "نظام وحدات ES Modules هو المعيار الرسمي في المتصفحات و Node.js لتقسيم التطبيق إلى ملفات معزولة وقابلة لإعادة الاستخدام؛ فكل وحدة تعمل تلقائياً في الوضع الصارم Strict Mode ولها نطاق خاص بها.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "التصدير المسمّى (Named) مقابل التصدير الافتراضي (Default)",
                explanation = "يمكن للملف الواحد تصدير عدة دوال وثوابت مسماة (export const/function) وتصدير افتراضي واحد (export default). التصدير المسمّى يدعم الإكمال التلقائي وإعادة التسمية الآمنة وإزالة الكود غير المستخدم (Tree Shaking).",
                tip = "فضّل التصدير المسمّى (Named Exports) في أغلب وحدات المشروع لتوحيد أسماء الدوال وتسهيل البحث."
            ),
            DeepDiveSection(
                title = "إعادة التسمية والتجميع (as و Barrel Exports)",
                explanation = "لتجنب تصادم الأسماء عند الاستيراد استخدم import { format as formatPrice } from './price.js'. كما يمكن إنشاء ملف index.js يعيد التصدير (export { ... } from './...') لتبسيط مسارات الاستيراد للوحدة.",
                tip = "لا تبالغ في ملفات Barrel الضخمة إذا كانت تجمع عشرات الوحدات الثقيلة حتى لا تبطئ التحزيم."
            ),
            DeepDiveSection(
                title = "الاستيراد الديناميكي الكسول Dynamic import()",
                explanation = "على عكس import الثابت في أعلى الملف، تُرجع الدالة import('./chart.js') وعداً (Promise) يُحمّل الملف فقط عند الحاجة (مثل النقر على زر الرسوم البيانية)، مما يسرّع الإقلاع الأولي للتطبيق بشكل كبير.",
                tip = "فعّل <script type=\"module\" src=\"main.js\"> في HTML لتعمل الوحدات تلقائياً بوضع defer و Strict Mode."
            ),
            DeepDiveSection(
                title = "فصل المسؤوليات وبنية المجلدات النظيفة",
                explanation = "افصل ملفات التطبيق إلى طبقات واضحة: طبقة النماذج والبيانات (api/services)، وطبقة المنطق النقي (domain/utils)، وطبقة العرض والتفاعل (ui/components)، وتجنب الاعتماد الدائري (Circular Dependencies) بين ملفين.",
                tip = "القاعدة الذهبية: طبقة المنطق والبيانات لا يجب أن تستورد أي شيء يتعلق بـ document أو DOM."
            )
        ),
        codeExample = """
// --- file: pricing.js ---
export const VAT_RATE = 0.15;
export function calcTotal(subtotal) {
  return Number((subtotal * (1 + VAT_RATE)).toFixed(2));
}

// --- file: main.js ---
// import { calcTotal, VAT_RATE } from "./pricing.js";
async function loadReportModule() {
  const summary = { vat: VAT_RATE, total: calcTotal(200) };
  console.log("تقرير الوحدة:", summary);
}

loadReportModule();
        """.trimIndent(),
        expectedOutput = "تقرير الوحدة: { vat: 0.15, total: 230 }",
        quiz = LessonQuiz(
            question = "ما الفائدة الرئيسية لاستخدام الاستيراد الديناميكي import('./module.js') داخل دالة async؟",
            options = listOf(
                "تحميل الوحدة كسولاً عند الحاجة فقط (Code Splitting) لتسريع فتح الصفحة",
                "السماح بالوصول لملفات نظام التشغيل مباشرة",
                "إلغاء الوضع الصارم Strict Mode",
                "تشغيل الكود بدون دعم المتصفح للوعود"
            ),
            correctIndex = 0,
            explanationAr = "الاستيراد الديناميكي يؤخر تنزيل وتنفيذ الكود الثانوي حتى يحتاجه المستخدم فعلياً."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_i7",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 7,
        title = "التخزين المحلي وواجهات المتصفح الحديثة (Web Storage, URL & Observers)",
        subtitle = "حفظ الحالة بـ localStorage بأمان، إدارة URLSearchParams، ومراقبة الرؤية بـ IntersectionObserver",
        durationMinutes = 24,
        coreConcept = "يمنحك المتصفح منظومة قوية من واجهات Web APIs تتيح حفظ تفضيلات المستخدم محلياً، ومزامنة حالة البحث مع رابط الصفحة URL، وتحميل العناصر كسولاً بكفاءة عالية عبر Observers.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "التخزين الآمن بـ localStorage و sessionStorage",
                explanation = "يحتفظ localStorage بالبيانات (حوالي 5MB) حتى بعد إغلاق المتصفح، بينما يُمسح sessionStorage بإغلاق التبويب. كلاهما يخزن نصوصاً فقط لذا نغلفهما بـ JSON.stringify/parse داخل try/catch لاحتمال امتلاء السعة أو حظرهما في الوضع الخفي.",
                tip = "لا تخزّن أبداً كلمات المرور أو رموز المصادقة الحساسة (Tokens) غير المحمية في localStorage لتفادي سرقتها عبر XSS."
            ),
            DeepDiveSection(
                title = "التحكم الاحترافي بالروابط عبر URL و URLSearchParams",
                explanation = "بدلاً من تقطيع الروابط يدوياً بـ split('?')، يحلل كائن new URL(location.href) البروتوكول والمسار والمعاملات بدقة، ويمكّنك URLSearchParams من قراءة وتعديل معاملات الفلترة (?track=js&page=2) بسهولة وأمان.",
                tip = "استخدم history.replaceState لمزامنة الفلاتر مع رابط الصفحة كي يتمكن المستخدم من مشاركة نفس العرض."
            ),
            DeepDiveSection(
                title = "مراقبة الظهور والأبعاد (IntersectionObserver & ResizeObserver)",
                explanation = "بدلاً من الاستماع المستمر لحدث scroll البطيء لحساب موقع العناصر، يُبلغك IntersectionObserver تلقائياً عند دخول العنصر لشاشة المستخدم (مثالي للتحميل الكسول واللانهائي والأنيميشن عند التمرير).",
                tip = "أوقف مراقبة العنصر عبر observer.unobserve(entry.target) بمجرد إتمام تحميله لتوفير الموارد."
            ),
            DeepDiveSection(
                title = "واجهات تحسين التجربة: Clipboard وحالة الشبكة",
                explanation = "تتيح navigator.clipboard.writeText(code) نسخ الأكواد بزر واحد بشكل غير متزامن وآمن، كما تتيح navigator.onLine وحدثا online/offline إظهار تنبيه فوري للمستخدم عند انقطاع الإنترنت.",
                tip = "تتطلب Clipboard API سياقاً آمناً (HTTPS أو localhost) واستجابة مباشرة لتفاعل مستخدم مثل نقرة زر."
            )
        ),
        codeExample = """
const STORAGE_KEY = "rawaj_js_prefs";

function savePrefs(prefs) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(prefs));
  } catch (err) {
    console.warn("تعذر الحفظ المحلي:", err.message);
  }
}

const url = new URL("https://rawaj.edu/courses?track=js&level=intermediate");
const params = url.searchParams;
params.set("page", "2");

savePrefs({ theme: "dark", track: params.get("track") });
console.log(url.toString());
        """.trimIndent(),
        expectedOutput = "https://rawaj.edu/courses?track=js&level=intermediate&page=2",
        quiz = LessonQuiz(
            question = "ما البديل الحديث عالي الأداء لمراقبة دخول عنصر إلى مجال رؤية الشاشة بدلاً من حدث scroll المتكرر؟",
            options = listOf(
                "IntersectionObserver",
                "setInterval مع getBoundingClientRect",
                "localStorage.watch()",
                "window.onmouseover"
            ),
            correctIndex = 0,
            explanationAr = "يعمل IntersectionObserver خارج المسار الحرج للتمرير ويُطلق إشعاراً فقط عند تغيّر حالة التقاطع مع الشاشة."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_i8",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 8,
        title = "إدارة الأخطاء الاحترافية وتقنيات التصحيح (Error Handling & Debugging)",
        subtitle = "أصناف الأخطاء المخصصة مع cause، نمط Result الآمن، وقياس الأداء بـ performance.now()",
        durationMinutes = 22,
        coreConcept = "التطبيق الاحترافي لا يفترض أن كل شيء سيعمل دائماً؛ بل يتوقع الأخطاء ويصنفها بدقة عبر أصناف خطأ مخصصة وكتل try/catch/finally منظمة ليقدم رسائل واضحة للمستخدم وسجلات دقيقة للمطور.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تشريح try / catch / finally وأنواع الأخطاء المدمجة",
                explanation = "يميز المحرك بين SyntaxError و ReferenceError و TypeError و RangeError. وتُنفذ كتلة finally دائماً سواء نجح الكود أو فشل — وهي المكان المثالي لإيقاف مؤشر التحميل (isLoading = false) أو إغلاق الموارد.",
                tip = "لا تترك كتلة catch فارغة أبداً (catch (e) {})؛ سجّل الخطأ أو عالجه بوضوح كي لا تختفي العلل بصمت."
            ),
            DeepDiveSection(
                title = "بناء أصناف أخطاء مخصصة وخاصية cause الحديثة",
                explanation = "بوراثة Error (مثل class ApiError extends Error) وإضافة statusCode وتمرير { cause: originalError }، تحافظ على تتبع الخطأ الأصلي (Error Chaining) وتميز بسهولة بين خطأ شبكة وخطأ تحقق عبر instanceof.",
                tip = "عيّن this.name = this.constructor.name داخل الصنف المخصص لتظهر تسمية الخطأ واضحة في السجلات."
            ),
            DeepDiveSection(
                title = "نمط Result الآمن ({ ok, data, error })",
                explanation = "في العمليات المتوقعة الفشل مثل تحليل JSON أو التحقق من نموذج، يمكنك إرجاع كائن منظم { ok: true, data } أو { ok: false, error } بدلاً من رمي استثناءات تعطل تدفق الواجهة.",
                tip = "استخدم throw للأخطاء الاستثنائية غير المتوقعة، ونمط Result للنتائج التجارية المتوقعة."
            ),
            DeepDiveSection(
                title = "التصحيح المتقدم وقياس الأداء",
                explanation = "تُوقف كلمة debugger التنفيذ تلقائياً عند فتح DevTools لفحص المتغيرات خطوة بخطوة، وتتحقق console.assert(cond, msg) من الشروط المفترضة، بينما يقيس performance.now() زمن تنفيذ الخوارزميات بدقة الملي ثانية.",
                tip = "احرص على التقاط الأخطاء العالمية غير المعالجة عبر window.addEventListener('unhandledrejection', ...) في بيئة الإنتاج."
            )
        ),
        codeExample = """
class ValidationError extends Error {
  constructor(message, field, options) {
    super(message, options);
    this.name = "ValidationError";
    this.field = field;
  }
}

function safeJsonParse(raw) {
  try {
    return { ok: true, data: JSON.parse(raw) };
  } catch (err) {
    return { ok: false, error: new ValidationError("ملف JSON تالف", "payload", { cause: err }) };
  }
}

const bad = safeJsonParse("{invalid}");
console.log(bad.ok, bad.error.name, bad.error.field);
        """.trimIndent(),
        expectedOutput = "false ValidationError payload",
        quiz = LessonQuiz(
            question = "ما الفائدة من تمرير { cause: originalError } عند إنشاء خطأ جديد داخل كتلة catch؟",
            options = listOf(
                "الاحتفاظ بالخطأ الأصلي وتتبع سلسلة السبب الكاملة عند التشخيص",
                "إعادة تشغيل الدالة تلقائياً مرتين",
                "إخفاء تفاصيل الخطأ عن وحدة التحكم",
                "منع تنفيذ كتلة finally"
            ),
            correctIndex = 0,
            explanationAr = "الخاصية القياسية Error.cause تربط الخطأ عالي المستوى بالخطأ التقني الأصلي دون فقدان أثر المكدس Stack Trace."
        ),
        track = DiplomaTrack.JAVASCRIPT
    )
)
