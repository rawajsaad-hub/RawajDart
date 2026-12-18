package com.example.data.curriculum

object JavaScriptCurriculum {

    val lessonsByLevel: Map<LevelId, List<DartLesson>> = mapOf(
        LevelId.BEGINNER to (jsBeginnerLessonsPart1 + jsBeginnerLessonsPart2),
        LevelId.INTERMEDIATE to (jsIntermediateLessonsPart1 + jsIntermediateLessonsPart2),
        LevelId.ADVANCED to (jsAdvancedLessonsPart1 + jsAdvancedLessonsPart2)
    )

    val levelProjects: Map<LevelId, PracticalProjectSpec> = mapOf(
        LevelId.BEGINNER to PracticalProjectSpec(
            id = "js_proj_beginner",
            levelId = LevelId.BEGINNER,
            title = "مشروع المبتدئ: محرك تحليل درجات وتقارير طلاب متكامل بـ ES6+",
            summary = "ابنِ محرك تقارير طلاب يعالج مصفوفات وكائنات الدرجات باستخدام const/let و Guard Clauses و ?? و ?. و filter/map/reduce و Set و Map وتنسيق Intl و JSON.",
            requirements = listOf(
                "استخدام const و let و Guard Clauses مع معاملات ?. و ?? لحماية البيانات الناقصة",
                "تنظيف أسماء الطلاب والنصوص بـ trim() و Template Literals وتفكيك الكائنات والمصفوفات",
                "تصفية الناجحين وترتيبهم دون تعديل الأصل بـ filter/map/reduce و [...arr].sort()",
                "إزالة التكرار باستخدام Set وتجميع الإحصائيات بـ Map ونسخ عميق عبر structuredClone",
                "تصدير التقرير النهائي بصيغة JSON منسقة وطباعة ملخص عبر console.log"
            ),
            starterCode = "const students = [\n  { id: 1, name: '  أحمد ', scores: [92, 88] },\n  { id: 2, name: 'سارة', scores: [75, 81] }\n];\n// ابنِ محرك تحليل الدرجات والتقارير هنا\n",
            expectedOutput = "تقرير إحصائي متكامل للطلاب الناجحين والمتوسط والترتيب بصيغة JSON",
            track = DiplomaTrack.JAVASCRIPT
        ),
        LevelId.INTERMEDIATE to PracticalProjectSpec(
            id = "js_proj_intermediate",
            levelId = LevelId.INTERMEDIATE,
            title = "مشروع المتوسط: تطبيق إدارة مهام ودورات تفاعلي بـ DOM و Classes و Web Storage",
            summary = "طوّر تطبيق مهام منظم بصنف Class وحقول خاصة #private، يعرض العناصر بـ DocumentFragment و textContent، يدير النقرات بـ Event Delegation، يتحقق من النماذج بـ FormData/RegExp، ويحفظ الحالة في localStorage.",
            requirements = listOf(
                "إنشاء صنف TaskManager يستخدم حقلاً خاصاً #tasks وتغليفاً نظيفاً و CustomError للتحقق",
                "تحديث DOM بأمان عبر createElement و DocumentFragment و textContent و dataset (دون innerHTML)",
                "إدارة أحداث الإضافة والحذف والتبديل بمستمع واحد عبر Event Delegation و closest()",
                "قراءة النموذج عبر FormData مع تحقق بـ RegExp وبحث متأخر بـ Debounce (Closure)",
                "حفظ واسترجاع الحالة عبر localStorage داخل try/catch ومزامنة الفلتر بـ URLSearchParams"
            ),
            starterCode = "class TaskManager {\n  #tasks = [];\n  // أكمل إدارة المهام وربط DOM و localStorage هنا\n}\n",
            expectedOutput = "تطبيق مهام تفاعلي آمن وسريع يحفظ بياناته محلياً ويدعم البحث والفلترة",
            track = DiplomaTrack.JAVASCRIPT
        ),
        LevelId.ADVANCED to PracticalProjectSpec(
            id = "js_proj_advanced",
            levelId = LevelId.ADVANCED,
            title = "مشروع المتقدم: محرك بيانات غير متزامن وتفاعلي بـ Fetch و Proxy و Store",
            summary = "ابنِ طبقة بيانات إنتاجية تجمع Fetch API مع AbortController و Retry بالتراجع الأسي، وتنسيق Promise.allSettled، ومتجر حالة تفاعلي بـ Proxy/Observer مع حماية أمان واختبار وحدة بـ Mock Fetch.",
            requirements = listOf(
                "بناء عميل Fetch غير متزامن يفحص response.ok ويدعم AbortController و Retry بالتراجع الأسي",
                "جلب عدة موارد بالتوازي عبر Promise.allSettled ومعالجة النجاح والفشل الجزئي بأمان",
                "إنشاء حالة تفاعلية بـ Proxy/Reflect أو متجر Store بنمط Observer مع دالة unsubscribe",
                "تأمين البيانات ضد Prototype Pollution وتوليد معرفات جلسة عبر crypto.randomUUID()",
                "كتابة اختبار وحدة سريع بحقن اعتمادية fetcher الوهمية والتحقق بـ console.assert"
            ),
            starterCode = "async function apiRequest(url, { signal, fetcher = fetch } = {}) {\n  // ابنِ عميل البيانات التفاعلي الآمن واختباره هنا\n}\n",
            expectedOutput = "طبقة بيانات إنتاجية مرنة وتفاعلية ومختبرة آلياً بـ JavaScript الحديثة",
            track = DiplomaTrack.JAVASCRIPT
        )
    )

    val diplomaCapstone = PracticalProjectSpec(
        id = "js_proj_capstone",
        levelId = null,
        title = "مشروع التخرج: منصة أكاديمية تفاعلية كاملة بمعايير الإنتاج (Full Modern JavaScript)",
        summary = "ادمج كل مهارات دبلوم JavaScript المكثف (24 درساً): وحدات ES Modules، أصناف #private، شجرة DOM آمنة مع Event Delegation، بحث بـ Debounce، عميل Fetch بـ AbortController و Promise.allSettled، متجر حالة تفاعلي بـ Proxy/Store، مزامنة BroadcastChannel، أمان XSS واختبارات وحدة.",
        requirements = listOf(
            "معمارية وحدات ES Modules نظيفة تفصل طبقة API عن متجر الحالة وعن واجهة DOM",
            "عميل Fetch إنتاجي يدعم response.ok و AbortController و Retry و Promise.allSettled",
            "واجهة DOM عالية الأداء تستخدم DocumentFragment و textContent و Event Delegation و IntersectionObserver",
            "متجر حالة تفاعلي بـ Proxy/Observer وحفظ آمن في localStorage ومزامنة التبويبات بـ BroadcastChannel",
            "تحقق نماذج بـ FormData/RegExp وحماية XSS و Prototype Pollution مع اختبارات وحدة بحقن الاعتماديات"
        ),
        starterCode = "// مشروع التخرج الشامل لدبلوم JavaScript الحديث\nasync function bootstrapAcademyApp() {\n  // ابدأ بناء المعمارية المتكاملة هنا\n}\n",
        expectedOutput = "تطبيق ويب إنتاجي متكامل وآمن وعالي الأداء بلغة JavaScript ES2024+",
        track = DiplomaTrack.JAVASCRIPT
    )

    val levelQuizzes: Map<LevelId, LevelAssessmentQuiz> = mapOf(
        LevelId.BEGINNER to LevelAssessmentQuiz(
            id = "quiz_js_beginner",
            levelId = LevelId.BEGINNER,
            titleAr = "اختبار مستوى JavaScript المبتدئ",
            descriptionAr = "اختبار شامل لأساسيات ES6+ والأنواع والتحكم والحلقات والدوال والمصفوفات والكائنات و Map/Set/JSON",
            xpReward = 180,
            passingScore = 4,
            questions = listOf(
                LevelQuizQuestion(
                    id = "jq_b1",
                    questionAr = "عرّف مصفوفة بـ const ودالة سهمية => تضاعف القيم باستخدام map واطبع النتيجة بـ console.log.",
                    codeSnippet = "const nums = [1, 2, 3]; const dbl = nums.map((n) => n * 2); console.log(dbl);",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "استخدام const والدوال السهمية و map يشكّل أساس كتابة كود ES6+ نظيف.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "jq_b2",
                    questionAr = "اكتب دالة تستخدم التحقق المبكر Guard Clause والمقارنة الصارمة === والوصول الآمن ?. مع معامل الدمج الفارغ ??.",
                    codeSnippet = "const getScore = (u) => { if (!u) return 0; return u.exam?.score ?? 0; }; console.log(getScore({ exam: { score: 0 } }));",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الجمع بين ?. و ?? يحافظ على القيمة الصفرية 0 ويمنع أخطاء TypeError.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "jq_b3",
                    questionAr = "استخدم حلقة for...of لتنظيف نصوص مصفوفة بـ trim() و Template Literals وتخزينها في مصفوفة جديدة.",
                    codeSnippet = "const out = []; for (const t of [' js ', ' css ']) { out.push(`#${'$'}{t.trim()}`); } console.log(out);",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "حلقة for...of مع trim() والقوالب النصية تنظف البيانات بوضوح وأمان.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "jq_b4",
                    questionAr = "اكتب دالة ذات معامل افتراضي ومعامل ...rest تحسب المجموع باستخدام reduce دون تعديل أي متغير خارجي.",
                    codeSnippet = "const sum = (base = 0, ...vals) => vals.reduce((a, b) => a + b, base); console.log(sum(10, 5, 15));",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "معامل ...rest يجمع القيم في مصفوفة حقيقية تدعم reduce مباشرة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "jq_b5",
                    questionAr = "نفّذ تفكيكاً لكائن مع قيمة افتراضية، وأنشئ نسخة عميقة منه عبر structuredClone واطبع النتيجة.",
                    codeSnippet = "const obj = { name: 'JS', meta: { h: 24 } }; const { name, level = 'A' } = obj; const copy = structuredClone(obj); console.log(name, level, copy.meta.h);",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "التفكيك يبسط قراءة الخصائص بينما structuredClone يمنع التعديل المشترك للكائنات المتداخلة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "jq_b6",
                    questionAr = "أزل التكرار من مصفوفة عبر new Set، وخزّن النتيجة في new Map، ثم حوّل كائناً إلى نص عبر JSON.stringify.",
                    codeSnippet = "const uniq = [...new Set(['a', 'b', 'a'])]; const m = new Map([['ids', uniq]]); console.log(JSON.stringify(m.get('ids')));",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "Set يضمن التفرد بسرعة O(1) و Map ينظم الأزواج و JSON.stringify يجهزها للنقل أو التخزين.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.JAVASCRIPT
        ),
        LevelId.INTERMEDIATE to LevelAssessmentQuiz(
            id = "quiz_js_intermediate",
            levelId = LevelId.INTERMEDIATE,
            titleAr = "اختبار مستوى JavaScript المتوسط",
            descriptionAr = "اختبار مكثف لـ DOM وتفويض الأحداث والنماذج و RegExp والإغلاقات والأصناف والوحدات والتخزين ومعالجة الأخطاء",
            xpReward = 220,
            passingScore = 4,
            questions = listOf(
                LevelQuizQuestion(
                    id = "jq_i1",
                    questionAr = "التقط قائمة بـ querySelector، وأضف عنصراً عبر createElement و textContent، واربط حدث click بـ addEventListener.",
                    codeSnippet = "const list = document.querySelector('#list'); const li = document.createElement('li'); li.textContent = 'مهمة'; list.append(li); list.addEventListener('click', (e) => console.log(e.target));",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "استخدام createElement و textContent مع addEventListener يبني تفاعلات DOM آمنة ضد XSS.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "jq_i2",
                    questionAr = "طبّق نمط تفويض الأحداث Event Delegation باستخدام event.target.closest() وأطلق حدثاً مخصصاً CustomEvent.",
                    codeSnippet = "list.addEventListener('click', (e) => { const btn = e.target.closest('[data-del]'); if (btn) list.dispatchEvent(new CustomEvent('item:del')); });",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "تفويض الأحداث مع closest() يعالج العناصر الحالية والمستقبلية بمستمع واحد فقط.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "jq_i3",
                    questionAr = "اكتب تعبيراً نمطياً RegExp يتحقق من صيغة بريد إلكتروني عبر .test()، واستخلص حقول نموذج باستخدام FormData.",
                    codeSnippet = "const re = /^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$/; const check = (e) => re.test(e); console.log(check('a@b.com'));",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "دمج FormData مع RegExp يختصر كود النماذج ويضمن دقة التحقق.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "jq_i4",
                    questionAr = "ابنِ دالة تستخدم الإغلاق البرمجي Closure لإنشاء عدّاد خاص أو دالة debounce تخفي متغيراتها الداخلية.",
                    codeSnippet = "function makeCounter() { let n = 0; return () => ++n; } const next = makeCounter(); console.log(next(), next());",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الإغلاق البرمجي يحتفظ بالمتغير الداخلي حيّاً ومحمياً من التعديل الخارجي المباشر.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "jq_i5",
                    questionAr = "أنشئ صنفاً class يحتوي على حقل خاص #value ودالة get وطريقة static، وأنشئ نسخة منه بـ new.",
                    codeSnippet = "class Box { #value = 0; constructor(v) { this.#value = v; } get value() { return this.#value; } static zero() { return new Box(0); } } console.log(Box.zero().value);",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الحقول الخاصة # تفرض التغليف الحقيقي داخل أصناف JavaScript الحديثة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "jq_i6",
                    questionAr = "احفظ كائناً في localStorage داخل try/catch، وعرّف صنف خطأ مخصص يمتد من Error مع تمرير cause.",
                    codeSnippet = "class AppError extends Error { constructor(m, opt) { super(m, opt); this.name = 'AppError'; } } try { localStorage.setItem('k', JSON.stringify({ ok: 1 })); } catch (e) { throw new AppError('فشل', { cause: e }); }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "إحاطة التخزين بـ try/catch مع Error مخصص و cause يضمن مرونة وتشخيصاً دقيقاً.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.JAVASCRIPT
        ),
        LevelId.ADVANCED to LevelAssessmentQuiz(
            id = "quiz_js_advanced",
            levelId = LevelId.ADVANCED,
            titleAr = "اختبار مستوى JavaScript المتقدم",
            descriptionAr = "اختبار متعمق للبرمجة غير المتزامنة والتزامن والمولدات و Proxy وأنماط التصميم والأمان والاختبارات",
            xpReward = 260,
            passingScore = 4,
            questions = listOf(
                LevelQuizQuestion(
                    id = "jq_a1",
                    questionAr = "اكتب دالة async تستخدم await fetch مع AbortController وتتحقق من response.ok داخل try/catch.",
                    codeSnippet = "async function run() { const ac = new AbortController(); try { const r = await fetch('/api', { signal: ac.signal }); if (!r.ok) throw new Error(r.status); return await r.json(); } catch (e) { console.error(e); } }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "فحص response.ok وإدارة الإلغاء عبر AbortController ضروريان في أي عميل Fetch إنتاجي.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "jq_a2",
                    questionAr = "نفّذ عدة وعود بالتوازي باستخدام Promise.allSettled واطبع القيم الناجحة فقط دون توقف بسبب فشل أحدها.",
                    codeSnippet = "async function loadAll() { const res = await Promise.allSettled([Promise.resolve(1), Promise.reject('err')]); console.log(res.filter((r) => r.status === 'fulfilled')); }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "Promise.allSettled تتيح عرض البيانات الناجحة ومعالجة الأعطال الجزئية بأمان.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "jq_a3",
                    questionAr = "اكتب دالة مولدة function* تستخدم yield لإنتاج معرّفات متسلسلة كسولة واستدعِ next().value.",
                    codeSnippet = "function* seq() { let i = 1; while (true) yield `ID-${'$'}{i++}`; } const g = seq(); console.log(g.next().value);",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "الدوال المولدة تنتج القيم عند الطلب فقط مما يحفظ الذاكرة في السلاسل الكبيرة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "jq_a4",
                    questionAr = "أنشئ كائناً تفاعلياً باستخدام new Proxy و Reflect.set يطبع إشعاراً عند تغيير أي خاصية.",
                    codeSnippet = "const p = new Proxy({ x: 1 }, { set(t, k, v, r) { console.log(k, v); return Reflect.set(t, k, v, r); } }); p.x = 5;",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "دمج Proxy مع Reflect يعترض التغييرات بأمان مع احترام سلوك اللغة القياسي.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "jq_a5",
                    questionAr = "ابنِ متجر حالة خفيفاً بنمط Observer (subscribe / setState) يُعيد دالة إلغاء الاشتراك unsubscribe.",
                    codeSnippet = "function createStore(init) { let s = init; const ls = new Set(); return { set(v) { s = v; ls.forEach((f) => f(s)); }, sub(f) { ls.add(f); return () => ls.delete(f); } }; }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "إرجاع دالة إلغاء الاشتراك يحمي المتجر من تسرب الذاكرة والمستمعات الميتة.",
                    useCustomPrompt = true
                ),
                LevelQuizQuestion(
                    id = "jq_a6",
                    questionAr = "اكتب دالة آمنة تولّد معرّفاً عبر crypto.randomUUID() أو تختبر دالة غير متزامنة بحقن mockFetch و console.assert.",
                    codeSnippet = "async function test() { const id = crypto.randomUUID(); const mock = async () => ({ ok: true }); const r = await mock(); console.assert(r.ok && id.length > 10); }",
                    options = listOf("تطبيق عملي بالكود"),
                    correctIndex = 0,
                    explanationAr = "Web Crypto API تضمن أمان المعرفات، وحقن الاعتماديات يجعل الاختبارات فورية ومستقلة عن الشبكة.",
                    useCustomPrompt = true
                )
            ),
            track = DiplomaTrack.JAVASCRIPT
        )
    )
}
