package com.example.data.curriculum

internal val jsAdvancedLessonsPart2: List<DartLesson> = listOf(
    DartLesson(
        id = "js_a5",
        levelId = LevelId.ADVANCED,
        orderInLevel = 5,
        title = "أنماط التصميم المعمارية وإدارة الحالة (Design Patterns & State)",
        subtitle = "نمط Pub/Sub وبناء متجر حالة مركزي، Strategy و Factory، والتركيب الوظيفي Pipe/Compose",
        durationMinutes = 26,
        coreConcept = "كتابة تطبيقات JavaScript قابلة للنمو تتطلب أنماطاً معمارية مجربة تفصل تدفق الحالة عن العرض (Observer/Store) وتستبدل الشروط المتشابكة بـ Strategy وتركيب دوال نقية.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "نمط المراقب (Observer / Pub-Sub) ومتجر الحالة المركزي",
                explanation = "يحتفظ متجر الحالة (Store) بالحالة كـ Single Source of Truth، ولا تتغير إلا عبر دوال تحديث منظمة، ثم يبلّغ جميع المشتركين (Subscribers) المسجلين في Set لتحديث الواجهة بتزامن كامل مع إعادة دالة unsubscribe للتنظيف.",
                tip = "ارجع دائماً دالة إلغاء الاشتراك () => listeners.delete(fn) من دالة subscribe لمنع تسرب الذاكرة."
            ),
            DeepDiveSection(
                title = "نمط الاستراتيجية (Strategy) والمصنع (Factory)",
                explanation = "بدلاً من سلسلة if/else طويلة لحساب أنواع الخصومات أو طرق الدفع، خزّن كل خوارزمية في خريطة استراتيجيات { student: fn1, coupon: fn2 } واخترها بالمفتاح. ويُستخدم Factory لإنشاء كائنات مهيأة مسبقاً دون كشف تعقيد البناء.",
                tip = "استبدال switch الضخمة بكائن استراتيجيات يحقق مبدأ Open/Closed فيسهل إضافة حالة جديدة دون تعديل الكود القديم."
            ),
            DeepDiveSection(
                title = "خط الأنابيب والتركيب الوظيفي (Pipe & Compose)",
                explanation = "يمكن دمج سلسلة من الدوال الصغيرة النقية في خط معالجة واحد عبر pipe(trimText, toLower, removeSpaces)(input)، مما يجعل تحويلات البيانات واضحة وقابلة لإعادة الاستخدام والاختبار كل خطوة على حدة.",
                tip = "اجعل كل دالة في الـ pipe ذات مدخل واحد ومخرج واحد لتكون قابلة للتركيب بسلاسة تامة."
            ),
            DeepDiveSection(
                title = "تحديث الحالة غير القابل للتعديل (Immutability)",
                explanation = "بدلاً من تعديل المصفوفة أو الكائن الأصلي داخل المتجر، أنشئ حالة جديدة عبر { ...state, items: [...state.items, newItem] }. هذه المقاربة تجعل مقارنة التغييرات سريعة (prev !== next) وتدعم ميزة التراجع Undo/Redo بسهولة.",
                tip = "اجعل دوال التحديث (Reducers) نقية تماماً لتتمكن من إعادة تشغيل نفس سلسلة الإجراءات والحصول على نفس الحالة."
            )
        ),
        codeExample = """
function createStore(initialState) {
  let state = initialState;
  const listeners = new Set();
  return {
    getState: () => state,
    setState(updater) {
      state = typeof updater === "function" ? updater(state) : { ...state, ...updater };
      listeners.forEach((fn) => fn(state));
    },
    subscribe(fn) {
      listeners.add(fn);
      return () => listeners.delete(fn);
    }
  };
}

const pipe = (...fns) => (x) => fns.reduce((v, f) => f(v), x);
const store = createStore({ count: 0 });
const unsubscribe = store.subscribe((s) => console.log("الحالة:", s.count));

store.setState((s) => ({ ...s, count: s.count + 1 }));
unsubscribe();
        """.trimIndent(),
        expectedOutput = "الحالة: 1",
        quiz = LessonQuiz(
            question = "ما الهدف الأساسي من إعادة دالة unsubscribe من دالة الاشتراك في نمط Observer / Store؟",
            options = listOf(
                "تمكين المكون من إلغاء اشتراكه عند إزالته ومنع استدعاءات ميتة وتسرب الذاكرة",
                "حذف الحالة المخزنة داخل المتجر بالكامل",
                "تحويل المتجر إلى وضع غير متزامن",
                "منع المشتركين الآخرين من استلام التحديثات"
            ),
            correctIndex = 0,
            explanationAr = "إلغاء الاشتراك عند مغادرة الشاشة أو إزالة العنصر يمنع تراكم المراجع المنسية في الذاكرة."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_a6",
        levelId = LevelId.ADVANCED,
        orderInLevel = 6,
        title = "خيوط الخلفية والاتصال اللحظي والتدفقات (Workers, WebSockets & Streams)",
        subtitle = "نقل الحسابات الثقيلة لـ Web Workers، المحادثات اللحظية بـ WebSockets، ومعالجة Streams و BroadcastChannel",
        durationMinutes = 26,
        coreConcept = "عندما تتجاوز متطلبات التطبيق قدرات الخيط الرئيسي أو طلبات HTTP التقليدية، تفتح لك واجهات Web Workers و WebSockets و Streams و BroadcastChannel آفاق التطبيقات اللحظية وفائقة السرعة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تشغيل الحسابات الثقيلة في Web Workers دون تجميد الواجهة",
                explanation = "يعمل Web Worker على خيط منفصل تماماً عن الخيط الرئيسي (لا يصل إلى DOM)، ويتواصل معه عبر postMessage و onmessage. وهو مثالي لفرز مئات الآلاف من السجلات، معالجة الصور، أو فك ضغط البيانات مع إبقاء الواجهة سلسة 100%.",
                tip = "لنقل مصفوفات ثنائية ضخمة (ArrayBuffer) إلى Worker دون نسخ مكلف، مرّرها كـ Transferable Objects."
            ),
            DeepDiveSection(
                title = "الاتصال ثنائي الاتجاه اللحظي عبر WebSockets",
                explanation = "يبقي WebSocket قناة TCP مفتوحة بين المتصفح والخادم لتبادل الرسائل الفورية (المحادثات، الأسعار الحية، الألعاب الجماعية) بأقل تأخير ممكن. وفي الإنتاج نضيف إعادة اتصال تلقائية بتراجع أسي عند حدث close.",
                tip = "تحقق دائماً من socket.readyState === WebSocket.OPEN قبل استدعاء socket.send() لتجنب استثناءات الإرسال."
            ),
            DeepDiveSection(
                title = "معالجة البيانات الضخمة تدريجياً بـ Streams API",
                explanation = "بدلاً من انتظار تنزيل ملف أو استجابة ذكاء اصطناعي كاملة في الذاكرة، يقرأ response.body.getReader() أو TextDecoderStream البيانات كقطع متتابعة (Chunks) ويعرضها للمستخدم لحظة بلحظة.",
                tip = "استخدم Streams مع ردود البث النصي (SSE / Streaming API) لتقديم تجربة عرض فورية دون انتظار طويل."
            ),
            DeepDiveSection(
                title = "مزامنة التبويبات المفتوحة عبر BroadcastChannel",
                explanation = "إذا فتح المستخدم تطبيقك في 3 تبويبات وسجّل الخروج في أحدها أو بدّل الثيم الداكن، يتيح new BroadcastChannel('app_sync') بث رسالة فورية لجميع التبويبات من نفس النطاق لتحديث حالتها فوراً.",
                tip = "أغلق القناة بـ channel.close() عند عدم الحاجة إليها وتأكد من التحقق من نوع الرسالة (event.data.type)."
            )
        ),
        codeExample = """
// مزامنة الحالة الفورية بين تبويبات المتصفح
const syncChannel = new BroadcastChannel("rawaj_academy_sync");

function broadcastThemeChange(theme) {
  syncChannel.postMessage({ type: "THEME_CHANGED", theme, at: Date.now() });
}

syncChannel.addEventListener("message", (event) => {
  if (event.data?.type === "THEME_CHANGED") {
    console.log("تحديث الثيم من تبويب آخر:", event.data.theme);
  }
});

broadcastThemeChange("dark");
        """.trimIndent(),
        expectedOutput = "تحديث الثيم من تبويب آخر: dark",
        quiz = LessonQuiz(
            question = "لماذا نستخدم Web Worker عند تنفيذ عملية حسابية ثقيلة مثل معالجة صورة أو تحليل 500 ألف سجل؟",
            options = listOf(
                "لتنفيذ العمل على خيط خلفية مستقل يمنع تجميد التفاعل والرسوم في الخيط الرئيسي",
                "لأنه يمنح وصولاً أسرع لتعديل عناصر DOM مباشرة",
                "لأنه يضغط حجم ملفات CSS تلقائياً",
                "لأنه يعمل بدون اتصال بالإنترنت فقط"
            ),
            correctIndex = 0,
            explanationAr = "الـ Web Worker يعزل المهام المكثفة للمعالج في خيط مستقل، مما يحفظ سلاسة التمرير والنقر في الواجهة."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_a7",
        levelId = LevelId.ADVANCED,
        orderInLevel = 7,
        title = "أمان JavaScript وإدارة الذاكرة والأداء (Security & Performance)",
        subtitle = "الوقاية من XSS و Prototype Pollution، منع Memory Leaks، تجنب Layout Thrashing، و Web Crypto API",
        durationMinutes = 26,
        coreConcept = "الفرق بين مبرمج مبتدئ ومهندس واجهات محترف يظهر في تفاصيل الأمان وإدارة الذاكرة وسرعة الاستجابة؛ فكود آمن وخالٍ من التسريبات يحمي بيانات المستخدمين ويحافظ على أداء ثابت لساعات.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الحماية من XSS وتلوث النموذج الأولي (Prototype Pollution)",
                explanation = "لمنع XSS لا تُدخل بيانات المستخدم في innerHTML أو eval() أو new Function() وافحص الروابط كي تبدأ بـ https:// (لا javascript:). ولمنع Prototype Pollution تجنب دمج مفاتيح خطرة مثل __proto__ و constructor و prototype من مدخلات JSON غير الموثوقة.",
                tip = "أنشئ قواميس بحث نظيفة بدون نموذج أولي عبر Object.create(null) أو استخدم Map عند تخزين مفاتيح قادمة من المستخدم."
            ),
            DeepDiveSection(
                title = "مصادر تسرب الذاكرة الأربعة (Memory Leaks) وكيفية منعها",
                explanation = "أشهر أسباب التسرب في SPA هي: (1) متغيرات عالمية منسية، (2) مؤقتات setInterval لم تُلغَ بـ clearInterval، (3) مستمعات أحداث لم تُزل عند حذف المكون، و (4) إغلاقات تحتفظ بمراجع لعناصر DOM محذوفة (Detached DOM Nodes).",
                tip = "استخدم تبويب Memory (Heap Snapshot) في Chrome DevTools لمقارنة الذاكرة قبل وبعد التنقل بين الشاشات."
            ),
            DeepDiveSection(
                title = "تجنب اضطراب التخطيط (Layout Thrashing) والتحسين الذكي",
                explanation = "قراءة خصائص هندسية مثل offsetHeight ثم كتابة style.height داخل حلقة يجبر المتصفح على إعادة حساب التخطيط في كل دورة! اقرأ كل القياسات أولاً ثم طبّق كل الكتابات دفعة واحدة، واستخدم Throttle لأحداث التمرير.",
                tip = "قِس الأداء الحقيقي قبل التحسين (Measure First) عبر Performance Panel بدلاً من التخمين."
            ),
            DeepDiveSection(
                title = "التشفير وتوليد المعرفات الآمنة بـ Web Crypto API",
                explanation = "لا تستخدم Math.random() أبداً لتوليد رموز أمنية أو معرّفات جلسات! استخدم crypto.randomUUID() للمعرفات الفريدة، و crypto.getRandomValues() للعشوائية الآمنة، و crypto.subtle.digest('SHA-256', data) لحساب البصمات التشفيرية.",
                tip = "تعمل Web Crypto API بسرعة أصلية في المتصفح وتوفر معايير تشفير معتمدة دون مكتبات خارجية."
            )
        ),
        codeExample = """
const FORBIDDEN_KEYS = new Set(["__proto__", "constructor", "prototype"]);

function safeMerge(target, source) {
  const result = { ...target };
  for (const [key, value] of Object.entries(source)) {
    if (FORBIDDEN_KEYS.has(key)) continue;
    result[key] = value;
  }
  return result;
}

function isSafeHttpUrl(raw) {
  try {
    const parsed = new URL(raw);
    return parsed.protocol === "https:" || parsed.protocol === "http:";
  } catch {
    return false;
  }
}

const sessionId = crypto.randomUUID();
console.log({ safeUrl: isSafeHttpUrl("javascript:alert(1)"), hasUuid: sessionId.length > 20 });
        """.trimIndent(),
        expectedOutput = "{ safeUrl: false, hasUuid: true }",
        quiz = LessonQuiz(
            question = "ما الطريقة التشفيرية الآمنة لتوليد معرّف فريد (UUID) في JavaScript الحديثة بدلاً من Math.random()؟",
            options = listOf(
                "crypto.randomUUID()",
                "Date.now().toString()",
                "Math.floor(Math.random() * 1000)",
                "JSON.stringify(new Object())"
            ),
            correctIndex = 0,
            explanationAr = "توفر واجهة Web Crypto API الدالة القياسية crypto.randomUUID() المبنية على مولّد عشوائي آمن تشفيرياً."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_a8",
        levelId = LevelId.ADVANCED,
        orderInLevel = 8,
        title = "الاختبارات الآلية وتوثيق الأنواع والتهيئة للإنتاج (Testing & Production)",
        subtitle = "اختبارات الوحدة AAA، حقن الاعتماديات Mocking، توثيق JSDoc، وتدقيق الحزم Tree Shaking",
        durationMinutes = 24,
        coreConcept = "الكود الذي لم يُختبر يصبح عُرضة للانكسار مع كل تعديل؛ وتبنّي اختبارات الوحدة المنظمة وحقن الاعتماديات وتوثيق الأنواع بـ JSDoc مع تحسين الحزم يرفع مشروعك إلى معايير الإنتاج الاحترافية.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "اختبارات الوحدة بنموذج Arrange - Act - Assert",
                explanation = "كل اختبار وحدة جيد ينقسم إلى ثلاث خطوات واضحة: تهيئة المدخلات (Arrange)، تنفيذ الدالة المختبرة (Act)، والتحقق الصارم من النتيجة المتوقعة (Assert) مع تغطية الحالات الطبيعية وحالات الحافة (Edge Cases) كالقوائم الفارغة والمدخلات السالبة.",
                tip = "اختبر السلوك والمخرجات (Behavior) لا تفاصيل التنفيذ الداخلية، حتى لا تنكسر اختباراتك عند تحسين الكود."
            ),
            DeepDiveSection(
                title = "حقن الاعتماديات (Dependency Injection) لاختبار الكود غير المتزامن",
                explanation = "بدلاً من استدعاء fetch مباشرة داخل دالة منطق معقدة، مرّرها كمعامل اختياري (fetcher = fetch). هكذا يمكنك في الاختبار تمرير دالة وهمية سريعة (Mock/Stub) تختبر نجاح وفشل الشبكة في أجزاء من الملي ثانية دون إنترنت!",
                tip = "الدوال النقية + حقن الاعتماديات يجعلان 90% من مشروعك قابلاً للاختبار الآلي السريع والمستقر."
            ),
            DeepDiveSection(
                title = "التوثيق الذكي بالأنواع باستخدام JSDoc والاستعداد لـ TypeScript",
                explanation = "إضافة تعليقات /** @param {number} price @returns {number} */ مع // @ts-check تمنح محرر الأكواد فحص أنواع وإكمالاً تلقائياً فورياً حتى داخل ملفات .js العادية، وتمهد الطريق للانتقال السلس نحو TypeScript.",
                tip = "وثّق أشكال كائنات API عبر @typedef كي يكشف المحرر أي خطأ إملائي في أسماء الخصائص قبل التشغيل."
            ),
            DeepDiveSection(
                title = "قائمة تدقيق الإنتاج (Tree Shaking & Code Splitting)",
                explanation = "قبل النشر، استخدم أدوات التحزيم (مثل Vite) لتفعيل Tree Shaking لإزالة الدوال غير المستخدمة، وتقسيم الحزم عبر Dynamic import()، وتصغير الملفات (Minification)، وإزالة سجلات التصحيح الحساسة وتفعيل مراقبة الأخطاء.",
                tip = "استورد الدالة المحددة فقط مثل import { debounce } بدلاً من استيراد مكتبة كاملة لتقليص حجم الحزمة."
            )
        ),
        codeExample = """
/**
 * @param {string} url
 * @param {typeof fetch} [fetcher=fetch]
 */
async function loadCourseTitle(url, fetcher = fetch) {
  const res = await fetcher(url);
  if (!res.ok) throw new Error("فشل الجلب");
  const json = await res.json();
  return json.title;
}

// اختبار وحدة سريع بحقن اعتماد وهمي (Mock)
async function testLoadCourseTitle() {
  const mockFetch = async () => ({ ok: true, json: async () => ({ title: "JS Pro" }) });
  const title = await loadCourseTitle("/api/js", mockFetch);
  console.assert(title === "JS Pro", "فشل اختبار العنوان");
  console.log("نجح الاختبار:", title);
}

testLoadCourseTitle();
        """.trimIndent(),
        expectedOutput = "نجح الاختبار: JS Pro",
        quiz = LessonQuiz(
            question = "كيف يساعد حقن الاعتماديات (مثل تمرير fetcher = fetch كمعامل) في اختبار الدوال غير المتزامنة؟",
            options = listOf(
                "يتيح تمرير دالة وهمية سريعة تختبر حالات النجاح والفشل دون الحاجة لاتصال شبكي حقيقي",
                "يجعل المتصفح يخزن جميع الردود إلى الأبد",
                "يُلغي الحاجة لاستخدام async و await",
                "يمنع الدالة من رمي الأخطاء"
            ),
            correctIndex = 0,
            explanationAr = "حقن الاعتماديات يعزل منطق الدالة عن الشبكة الخارجية فيجعل الاختبارات سريعة وموثوقة وقابلة للتكرار."
        ),
        track = DiplomaTrack.JAVASCRIPT
    )
)
