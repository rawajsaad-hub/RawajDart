package com.example.data.curriculum

internal val jsAdvancedLessonsPart1: List<DartLesson> = listOf(
    DartLesson(
        id = "js_a1",
        levelId = LevelId.ADVANCED,
        orderInLevel = 1,
        title = "البرمجة غير المتزامنة المتعمقة: Promises و Async/Await و Fetch API",
        subtitle = "حالات الوعد، طلبات POST/Headers الاحترافية، فحص response.ok، وإلغاء الطلبات بـ AbortController",
        durationMinutes = 26,
        coreConcept = "تقوم تطبيقات الويب الحديثة على الوعود (Promises) وصياغة async/await للتعامل مع الشبكة والعمليات البطيئة دون تجميد الواجهة، مع التحكم الكامل بالمهلة وإلغاء الطلبات عبر AbortController.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "دورة حياة الوعد Promise وحالاته الثلاث",
                explanation = "يمر أي Promise بحالة انتظار pending ثم يستقر نهائياً إما بالنجاح fulfilled أو بالرفض rejected ولا يمكن تغيير حالته بعد ذلك. تُعيد كل دالة async وعداً تلقائياً، وتوقف await تنفيذ الدالة فقط دون حجب خيط المتصفح.",
                tip = "استخدم try / catch / finally داخل دوال async لالتقاط أخطاء الشبكة وإيقاف مؤشرات التحميل بأمان."
            ),
            DeepDiveSection(
                title = "التعامل الإنتاجي مع Fetch API ورموز HTTP",
                explanation = "لا يرمي fetch() خطأً عند استجابة 404 أو 500 لأنه يرى الاستجابة كاتصال شبكي ناجح! لذا يجب دائماً فحص if (!response.ok) throw new Error(...). وعند إرسال POST نحدد method و headers: { 'Content-Type': 'application/json' } و body: JSON.stringify(data).",
                tip = "اعزل منطق Fetch في دالة مساعدة apiClient(path, options) توحّد الترويسات وفحص الأخطاء لكل التطبيق."
            ),
            DeepDiveSection(
                title = "إلغاء الطلبات ومنع سباقات البيانات بـ AbortController",
                explanation = "عند كتابة المستخدم في مربع بحث بسرعة، قد يصل رد الطلب القديم بعد الجديد فيعرض نتائج خاطئة (Race Condition)! بتمرير { signal: controller.signal } إلى fetch يمكنك إلغاء الطلب السابق فور بدء طلب جديد أو تحديد مهلة بـ AbortSignal.timeout(8000).",
                tip = "عند الإلغاء يرمي fetch خطأ اسمه err.name === 'AbortError'؛ تجاهله بهدوء ولا تعرضه كعطل للمستخدم."
            ),
            DeepDiveSection(
                title = "تجنب فخ التسلسل البطيء (Async Waterfall)",
                explanation = "كتابة await fetchA(); ثم await fetchB(); لطلبين مستقلين يضاعف زمن الانتظار! بدلاً منهما ابدأ الطلبين معاً ثم انتظر نتيجتهما عبر await Promise.all([fetchA(), fetchB()]).",
                tip = "لا تستخدم await متسلسلاً داخل حلقة for للطلبات المستقلة؛ اجمع الوعود في مصفوفة واستخدم Promise.allSettled أو حد تزامن."
            )
        ),
        codeExample = """
async function fetchWorkshops(query, signal) {
  const url = new URL("https://api.example.com/workshops");
  url.searchParams.set("q", query);

  const response = await fetch(url, {
    headers: { Accept: "application/json" },
    signal: signal ?? AbortSignal.timeout(8000)
  });

  if (!response.ok) {
    throw new Error(`خطأ HTTP: ${'$'}{response.status}`);
  }
  return response.json();
}

async function loadWorkshops() {
  const controller = new AbortController();
  try {
    const data = await fetchWorkshops("javascript", controller.signal);
    console.log("عدد الورش:", data.length);
  } catch (err) {
    if (err.name !== "AbortError") console.error("فشل التحميل:", err.message);
  }
}
        """.trimIndent(),
        expectedOutput = "جلب قائمة الورش مع مهلة أمان وإلغاء سليم وفحص response.ok",
        quiz = LessonQuiz(
            question = "لماذا يجب التحقق من response.ok بعد استدعاء await fetch(url)؟",
            options = listOf(
                "لأن fetch لا يرفض الوعد عند رموز الخطأ 404 أو 500 بل عند فشل الشبكة فقط",
                "لأن response.ok تحوّل النص تلقائياً إلى JSON",
                "لأن fetch لا يعمل بدون فحص response.ok",
                "لأن response.ok تلغي الطلب تلقائياً"
            ),
            correctIndex = 0,
            explanationAr = "يرفض fetch الوعد فقط عند انقطاع الشبكة أو منع CORS، أما أخطاء HTTP 4xx/5xx فيجب فحصها عبر response.ok."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_a2",
        levelId = LevelId.ADVANCED,
        orderInLevel = 2,
        title = "حلقة الأحداث والتزامن المتقدم (Event Loop & Concurrency)",
        subtitle = "Call Stack و Microtasks مقابل Macrotasks، وتنسيق Promise.all / allSettled / race / any",
        durationMinutes = 28,
        coreConcept = "رغم أن JavaScript تعمل على خيط رئيسي واحد (Single-Threaded)، إلا أن حلقة الأحداث (Event Loop) وطوابير المهام الدقيقة (Microtasks) والكبيرة (Macrotasks) تمكّنها من إدارة آلاف العمليات غير المتزامنة بكفاءة عالية.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تشريح حلقة الأحداث: Call Stack و Microtask و Macrotask",
                explanation = "ينفذ المحرك الكود المتزامن في Call Stack أولاً. وعندما يفرغ المكدس، يفرّغ بالكامل طابور Microtask Queue (مثل Promise.then و queueMicrotask و await) قبل أن ينتقل لمهمة واحدة فقط من Macrotask Queue (مثل setTimeout و setInterval وأحداث DOM).",
                tip = "تذكّر القاعدة الذهبية: Promise.resolve().then(...) يُنفذ دائماً قبل setTimeout(..., 0)."
            ),
            DeepDiveSection(
                title = "تنسيق الوعود: all و allSettled و race و any",
                explanation = "تنتظر Promise.all نجاح الجميع وتفشل فوراً بأول رفض (Fail-Fast)؛ وتنتظر Promise.allSettled استقرار الجميع مع تقارير { status, value/reason }؛ وتُرجع Promise.race أول وعد يستقر (نجاحاً أو فشلاً)؛ بينما تُرجع Promise.any أول وعد ينجح فقط.",
                tip = "استخدم Promise.allSettled في لوحات التحكم متعددة المصادر حتى لا يُخفي فشل خدمة ثانوية باقي البيانات."
            ),
            DeepDiveSection(
                title = "إعادة المحاولة بالتراجع الأسي (Exponential Backoff)",
                explanation = "عند فشل طلب شبكة مؤقت (503 أو انقطاع لحظي)، أعد المحاولة عدد مرات محدود مع مضاعفة زمن الانتظار (مثلاً 300ms ثم 600ms ثم 1200ms) وإضافة عشوائية خفيفة (Jitter) لعدم إغراق الخادم.",
                tip = "لا تُعد المحاولة أبداً على أخطاء العميل الدائمة مثل 400 أو 401 أو 404؛ أعد فقط على أخطاء الشبكة و 5xx."
            ),
            DeepDiveSection(
                title = "التحكم في التزامن وتفادي تجميد الإطارات",
                explanation = "إطلاق 200 طلب fetch في نفس اللحظة قد يخنق المتصفح أو الخادم؛ لذلك يُستخدم نمط Worker Pool لتشغيل 4 إلى 6 طلبات فقط بالتوازي. كما يُستخدم requestAnimationFrame لمزامنة التحديثات البصرية مع معدل تحديث الشاشة.",
                tip = "حافظ على كل مهمة متزامنة في الخيط الرئيسي تحت 16ms لضمان تجربة سلسة بسرعة 60 إطاراً في الثانية."
            )
        ),
        codeExample = """
const wait = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

async function retryWithBackoff(task, maxRetries = 3, baseMs = 200) {
  for (let attempt = 0; attempt <= maxRetries; attempt++) {
    try {
      return await task();
    } catch (err) {
      if (attempt === maxRetries) throw err;
      await wait(baseMs * 2 ** attempt);
    }
  }
}

async function loadDashboard() {
  const results = await Promise.allSettled([
    Promise.resolve("الملف الشخصي"),
    Promise.reject(new Error("خدمة الإشعارات متوقفة")),
    Promise.resolve("سجل التقدم")
  ]);
  const succeeded = results.filter((r) => r.status === "fulfilled").map((r) => r.value);
  console.log("الأقسام الجاهزة:", succeeded.join(" + "));
}

loadDashboard();
        """.trimIndent(),
        expectedOutput = "الأقسام الجاهزة: الملف الشخصي + سجل التقدم",
        quiz = LessonQuiz(
            question = "أي من الكتل التالية يُنفّذ أولاً بعد انتهاء الكود المتزامن في Call Stack؟",
            options = listOf(
                "رد النداء في Promise.resolve().then(...) لأنه في طابور Microtask Queue",
                "رد النداء في setTimeout(..., 0) لأنه مؤقت صفري",
                "حدث النقر التالي للمستخدم",
                "يُنفّذان بترتيب عشوائي"
            ),
            correctIndex = 0,
            explanationAr = "يُفرّغ المحرك كامل طابور Microtask Queue (الوعود و queueMicrotask) قبل أخذ أي مهمة من Macrotask Queue مثل setTimeout."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_a3",
        levelId = LevelId.ADVANCED,
        orderInLevel = 3,
        title = "المكررات والمولدات والرموز الفريدة (Iterators, Generators & Symbols)",
        subtitle = "بروتوكول [Symbol.iterator]، التقييم الكسول بـ function* و yield، والمولدات غير المتزامنة for await...of",
        durationMinutes = 26,
        coreConcept = "تتيح المكررات والمولدات (Generators) إنتاج سلاسل بيانات ضخمة أو غير محدودة خطوة بخطوة عند الطلب (Lazy Evaluation) دون تحميلها كلها في الذاكرة دفعة واحدة، وهو أساس معالجة الصفحات المتتابعة والتدفقات.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "بروتوكول التكرار [Symbol.iterator]",
                explanation = "أي كائن ينفّذ الطريقة [Symbol.iterator]() ويُرجع كائناً يمتلك دالة next() تعيد { value, done } يصبح قابلاً للتكرار تلقائياً في for...of وعامل النشر ...spread والتفكيك [a, b].",
                tip = "استخدم Symbol.iterator لبناء هياكل بيانات مخصصة (مثل Range أو LinkedList) تتكامل طبيعياً مع لغة JavaScript."
            ),
            DeepDiveSection(
                title = "الدوال المولدة function* والتقييم الكسول بـ yield",
                explanation = "الدالة المولدة function* لا تنفذ جسمها دفعة واحدة؛ بل تتوقف مؤقتاً عند كل yield وتحتفظ بحالتها المحلية كاملة، ثم تستأنف التنفيذ من نفس السطر عند استدعاء next() التالي — مما يتيح إنشاء متتاليات لا نهائية بذاكرة شبه صفرية.",
                tip = "يمكن تفويض مولد إلى مولد آخر بسهولة باستخدام التعبير yield* anotherGenerator()."
            ),
            DeepDiveSection(
                title = "المولدات غير المتزامنة async function* وحلقة for await...of",
                explanation = "تجمع async function* بين await و yield لجلب صفحات API متتابعة (Pagination) صفحة تلو الأخرى فقط عندما يطلب المستهلك المزيد، وتُستهلك بأناقة عبر حلقة for await (const item of stream).",
                tip = "المولد غير المتزامن مثالي لقراءة آلاف السجلات من API مقسّم لصفحات مع إمكانية التوقف المبكر بـ break."
            ),
            DeepDiveSection(
                title = "الرموز الفريدة Symbol وحماية الخصائص الداخلية",
                explanation = "كل استدعاء لـ Symbol('desc') يُنشئ معرفاً فريداً لا يتطابق مع أي قيمة أخرى في البرنامج، ولا يظهر في Object.keys() أو JSON.stringify()، مما يجعله مثالياً لإضافة بيانات وصفية أو توسيع الكائنات دون تصادم مع خصائص أخرى.",
                tip = "تستخدم JavaScript رموزاً معروفة (Well-Known Symbols) مثل Symbol.iterator و Symbol.toStringTag لتخصيص سلوك اللغة نفسها."
            )
        ),
        codeExample = """
function* idGenerator(prefix = "RWJ") {
  let seq = 1001;
  while (true) {
    yield `${'$'}{prefix}-${'$'}{seq++}`;
  }
}

const range = {
  from: 1,
  to: 4,
  *[Symbol.iterator]() {
    for (let n = this.from; n <= this.to; n++) yield n;
  }
};

const ids = idGenerator("JS");
console.log(ids.next().value, ids.next().value, [...range]);
        """.trimIndent(),
        expectedOutput = "JS-1001 JS-1002 [ 1, 2, 3, 4 ]",
        quiz = LessonQuiz(
            question = "ما الميزة الأهم للدوال المولدة function* و yield عند التعامل مع مجموعات بيانات ضخمة؟",
            options = listOf(
                "التقييم الكسول (Lazy Evaluation) بإنتاج القيم عند الطلب فقط دون حجز الذاكرة لكل المجموعة",
                "تشغيل الكود تلقائياً على بطاقة الرسوميات GPU",
                "تحويل الكائنات تلقائياً إلى ملفات CSV",
                "إلغاء الحاجة إلى حلقات for تماماً"
            ),
            correctIndex = 0,
            explanationAr = "المولد ينتج قيمة واحدة عند كل استدعاء next() ويعلق التنفيذ حتى يُطلب التالي، ما يوفر الذاكرة والمعالج."
        ),
        track = DiplomaTrack.JAVASCRIPT
    ),
    DartLesson(
        id = "js_a4",
        levelId = LevelId.ADVANCED,
        orderInLevel = 4,
        title = "البرمجة الوصفية: Proxy و Reflect و WeakMap (Metaprogramming)",
        subtitle = "بناء أنظمة تفاعلية Reactivity بـ Proxy، تمرير Reflect بأمان، ومنع تسرب الذاكرة بـ WeakMap",
        durationMinutes = 28,
        coreConcept = "تمنحك أدوات البرمجة الوصفية (Proxy و Reflect و WeakMap) قدرة استثنائية على اعتراض عمليات القراءة والكتابة على الكائنات لبناء أنظمة تحقق تلقائي وأنظمة تفاعل شبيهة بـ Vue.js مع إدارة ذاكرة ذكية.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "اعتراض عمليات الكائنات باستخدام Proxy Traps",
                explanation = "يغلّف new Proxy(target, handler) أي كائن ويعترض عملياته عبر مصائد (Traps) مثل get و set و has و deleteProperty. يمكنك عبر مصيدة set فرض التحقق من الأنواع أو إطلاق إعادة رسم تلقائية للواجهة فور تعديل أي خاصية!",
                tip = "تذكّر أن مصيدة set يجب أن تُعيد true عند نجاح التعيين وإلا سيرمي المحرك TypeError في الوضع الصارم."
            ),
            DeepDiveSection(
                title = "لماذا نستخدم Reflect داخل Proxy؟",
                explanation = "يوفر كائن Reflect دوال مقابلة لكل مصيدة في Proxy (مثل Reflect.get(target, prop, receiver) و Reflect.set(...)) لضمان تنفيذ السلوك الافتراضي بدقة وتمرير سياق receiver الصحيح مع الـ getters والوراثة.",
                tip = "اجعل استخدام Reflect.get و Reflect.set داخل مصائد Proxy عادة دائمة لضمان سلوك مطابق لمواصفة اللغة."
            ),
            DeepDiveSection(
                title = "الذاكرة الضعيفة WeakMap و WeakSet ومنع التسرب",
                explanation = "في WeakMap يجب أن تكون المفاتيح كائنات فقط، ويحتفظ بها بمرجع ضعيف؛ أي بمجرد حذف الكائن من DOM أو انتهاء استخدامه، يحرّر جامع القمامة (Garbage Collector) بياناته تلقائياً دون الحاجة لحذف يدوي!",
                tip = "استخدم WeakMap لربط حالة خاصة أو بيانات مخبئية بعناصر DOM دون التسبب في تسرب للذاكرة."
            ),
            DeepDiveSection(
                title = "واصفات الخصائص Object.defineProperty",
                explanation = "تملك كل خاصية في JavaScript ثلاث صفات خفية: writable (قابلة للتعديل)، enumerable (تظهر في Object.keys)، و configurable (قابلة للحذف أو إعادة التهيئة). ويمكن التحكم بها بدقة عبر Object.defineProperty.",
                tip = "لتثبيت كائن إعدادات بالكامل ومنع أي إضافة أو تعديل عليه استخدم Object.freeze() بدلاً من تهيئة كل خاصية يدوياً."
            )
        ),
        codeExample = """
function createReactiveState(initial, onChange) {
  return new Proxy(initial, {
    get(target, prop, receiver) {
      return Reflect.get(target, prop, receiver);
    },
    set(target, prop, value, receiver) {
      if (prop === "xp" && (typeof value !== "number" || value < 0)) {
        throw new TypeError("نقاط XP يجب أن تكون رقماً موجباً");
      }
      const prev = target[prop];
      const ok = Reflect.set(target, prop, value, receiver);
      if (ok && prev !== value) onChange(prop, value, prev);
      return ok;
    }
  });
}

const state = createReactiveState({ xp: 100 }, (k, v) => console.log(`تغيّر ${'$'}{k} إلى ${'$'}{v}`));
state.xp = 250;
        """.trimIndent(),
        expectedOutput = "تغيّر xp إلى 250",
        quiz = LessonQuiz(
            question = "لماذا نستخدم WeakMap بدلاً من Map عند ربط بيانات وصفية بعناصر DOM مؤقتة؟",
            options = listOf(
                "لأن WeakMap لا يمنع جامع القمامة من تحرير الذاكرة عند إزالة عنصر DOM من الصفحة",
                "لأن WeakMap يدعم تحويل البيانات مباشرة إلى JSON",
                "لأن WeakMap يسمح باستخدام النصوص والأرقام كمفاتيح",
                "لأن WeakMap يحتفظ بالبيانات بعد إغلاق المتصفح"
            ),
            correctIndex = 0,
            explanationAr = "المرجع الضعيف في WeakMap يتيح تحرير الكائن وبياناته المربوطة به تلقائياً فور زوال المراجع الأخرى له."
        ),
        track = DiplomaTrack.JAVASCRIPT
    )
)
