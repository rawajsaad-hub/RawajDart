package com.example.data.curriculum

/**
 * بطاقات المراجعة السريعة (Spaced Repetition Flashcards) لمسارات Python و Kotlin
 * وتطوير الويب (HTML5 / CSS3 / Bootstrap 5 / JavaScript) — 36 بطاقة إضافية مرتبطة بالدروس.
 */
internal object MultiTrackFlashcards {

    val allCards: List<StudyFlashcard> = listOf(
        // ==================== PYTHON (8 CARDS) ====================
        StudyFlashcard(
            id = "fc_py1",
            track = DiplomaTrack.PYTHON,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.PYTHON_CORE,
            frontPromptAr = "ما الفرق بين == و is في Python؟",
            backAnswerAr = "== تقارن القيم (Value Equality)، بينما is تقارن هوية الكائن في الذاكرة (Object Identity). استخدم is فقط مع None و True و False.",
            codeHint = "if result is None:\n    print('لا توجد قيمة')",
            linkedLessonId = "py_b1"
        ),
        StudyFlashcard(
            id = "fc_py2",
            track = DiplomaTrack.PYTHON,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.PYTHON_CORE,
            frontPromptAr = "لماذا يجب تجنّب def add(x, items=[]) في Python؟",
            backAnswerAr = "لأن القيمة الافتراضية [] تُنشأ مرة واحدة فقط عند تعريف الدالة وتتشاركها جميع الاستدعاءات اللاحقة. البديل الصحيح: items: list | None = None.",
            codeHint = "def add(x: int, items: list[int] | None = None):\n    items = [] if items is None else items",
            linkedLessonId = "py_b4"
        ),
        StudyFlashcard(
            id = "fc_py3",
            track = DiplomaTrack.PYTHON,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.PYTHON_CORE,
            frontPromptAr = "ما الفرق بين list و tuple و set و dict في Python؟",
            backAnswerAr = "list مرتبة وقابلة للتعديل، tuple مرتبة وغير قابلة للتعديل، set فريدة العناصر وبحثها O(1)، و dict أزواج مفتاح-قيمة مرتبة بإدخالها وبحثها O(1).",
            codeHint = "nums = [1, 2]\npoint = (10, 20)\nunique = {1, 2}\nuser = {'name': 'سارة'}",
            linkedLessonId = "py_b7"
        ),
        StudyFlashcard(
            id = "fc_py4",
            track = DiplomaTrack.PYTHON,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.PYTHON_CORE,
            frontPromptAr = "ما فائدة عبارة with (Context Manager) عند التعامل مع الملفات والاتصالات؟",
            backAnswerAr = "تضمن إغلاق الملف أو تحرير المورد تلقائياً عبر __exit__ فور الخروج من الكتلة، حتى لو حدث استثناء أثناء التنفيذ.",
            codeHint = "with open('data.txt', 'r', encoding='utf-8') as f:\n    content = f.read()",
            linkedLessonId = "py_i1"
        ),
        StudyFlashcard(
            id = "fc_py5",
            track = DiplomaTrack.PYTHON,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.PYTHON_CORE,
            frontPromptAr = "متى تستخدم Generator باستخدام yield بدلاً من إرجاع list كاملة؟",
            backAnswerAr = "عند معالجة بيانات ضخمة أو ملفات كبيرة؛ لأن yield يولّد عنصراً واحداً عند الطلب (Lazy Evaluation) فيحافظ على ذاكرة ثابتة O(1).",
            codeHint = "def read_lines(path):\n    with open(path) as f:\n        for line in f:\n            yield line.strip()",
            linkedLessonId = "py_i4"
        ),
        StudyFlashcard(
            id = "fc_py6",
            track = DiplomaTrack.PYTHON,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.PYTHON_CORE,
            frontPromptAr = "ما فائدة @dataclass في Python؟",
            backAnswerAr = "تولّد تلقائياً الدوال المتكررة مثل __init__ و __repr__ و __eq__، ويمكن إضافة frozen=True لجعل الكائن غير قابل للتعديل و slots=True لتقليل الذاكرة.",
            codeHint = "@dataclass(frozen=True, slots=True)\nclass Course:\n    title: str\n    hours: int",
            linkedLessonId = "py_i8"
        ),
        StudyFlashcard(
            id = "fc_py7",
            track = DiplomaTrack.PYTHON,
            levelId = LevelId.ADVANCED,
            category = FlashcardCategory.ASYNC_CONCURRENCY,
            frontPromptAr = "متى تختار asyncio ومتى تختار multiprocessing في Python؟",
            backAnswerAr = "asyncio للمهام المعتمدة على الشبكة والملفات (I/O-bound) لآلاف الطلبات المتزامنة، و multiprocessing للمهام الحسابية الثقيلة (CPU-bound) لتجاوز قيد الـ GIL.",
            codeHint = "results = await asyncio.gather(fetch(u1), fetch(u2))",
            linkedLessonId = "py_a2"
        ),
        StudyFlashcard(
            id = "fc_py8",
            track = DiplomaTrack.PYTHON,
            levelId = LevelId.ADVANCED,
            category = FlashcardCategory.PYTHON_CORE,
            frontPromptAr = "ما دور @functools.wraps(func) عند كتابة Decorator؟",
            backAnswerAr = "ينسخ البيانات الوصفية للدالة الأصلية (__name__, __doc__, __annotations__) إلى الدالة المغلّفة، مما يحافظ على التوثيق والتصحيح وإطارات مثل FastAPI.",
            codeHint = "from functools import wraps\n@wraps(fn)\ndef wrapper(*a, **kw): return fn(*a, **kw)",
            linkedLessonId = "py_a5"
        ),

        // ==================== KOTLIN (8 CARDS) ====================
        StudyFlashcard(
            id = "fc_kt1",
            track = DiplomaTrack.KOTLIN,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.KOTLIN_COROUTINES,
            frontPromptAr = "ما الفرق بين val و var و const val في Kotlin؟",
            backAnswerAr = "val مرجع للقراءة فقط يتحدد وقت التشغيل، و var قابل لإعادة الإسناد، أما const val فثابت وقت الترجمة (Compile-time) للأنواع الأولية و String.",
            codeHint = "const val API_VER = 2\nval name = \"Rawaj\"\nvar count = 0",
            linkedLessonId = "kt_b1"
        ),
        StudyFlashcard(
            id = "fc_kt2",
            track = DiplomaTrack.KOTLIN,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.KOTLIN_COROUTINES,
            frontPromptAr = "كيف تتعامل مع المتغيرات القابلة للعدم (String?) بأمان في Kotlin؟",
            backAnswerAr = "استخدم ?. للاستدعاء الآمن، و ?: (Elvis) لتوفير قيمة بديلة، و ?.let { ... } لتنفيذ كتلة عند وجود قيمة، وتجنّب !! المتهورة.",
            codeHint = "val display = user?.name?.trim() ?: \"طالب جديد\"",
            linkedLessonId = "kt_b3"
        ),
        StudyFlashcard(
            id = "fc_kt3",
            track = DiplomaTrack.KOTLIN,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.KOTLIN_COROUTINES,
            frontPromptAr = "متى نستخدم الدوال النطاقية let و apply و also في Kotlin؟",
            backAnswerAr = "let لتحويل قيمة أو تنفيذ كود عند عدم كونها null (تعيد آخر سطر)، apply لتهيئة خصائص كائن (تعيد الكائن نفسه عبر this)، و also للتسجيل أو أثر جانبي (تعيد الكائن عبر it).",
            codeHint = "val cfg = Config().apply { timeout = 30 }.also { log(it) }",
            linkedLessonId = "kt_b6"
        ),
        StudyFlashcard(
            id = "fc_kt4",
            track = DiplomaTrack.KOTLIN,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.KOTLIN_COROUTINES,
            frontPromptAr = "ما الميزة الأهم لـ sealed interface مع تعبير when في Kotlin؟",
            backAnswerAr = "يعرف المترجم جميع الأنواع الفرعية وقت الترجمة فيفرض تغطيتها كلها في when (Exhaustive)، مما يمنع نسيان حالة مثل Loading أو Error.",
            codeHint = "sealed interface LoadState {\n    data object Loading : LoadState\n    data class Ready(val count: Int) : LoadState\n}",
            linkedLessonId = "kt_i1"
        ),
        StudyFlashcard(
            id = "fc_kt5",
            track = DiplomaTrack.KOTLIN,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.KOTLIN_COROUTINES,
            frontPromptAr = "ما الفرق بين launch و async في Kotlin Coroutines؟",
            backAnswerAr = "launch تُطلق عملية دون قيمة مرجعة وتعيد Job، بينما async تُطلق عملية تعيد Deferred<T> ننتظر نتيجتها عبر await() لتنفيذ عدة مهام بالتوازي.",
            codeHint = "val a = async { fetchUser() }\nval b = async { fetchCourses() }\ncombine(a.await(), b.await())",
            linkedLessonId = "kt_i3"
        ),
        StudyFlashcard(
            id = "fc_kt6",
            track = DiplomaTrack.KOTLIN,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.KOTLIN_COROUTINES,
            frontPromptAr = "ما الفرق بين StateFlow و SharedFlow؟",
            backAnswerAr = "StateFlow يحمل دائماً قيمة حالية ويتجاهل القيم المتكررة المماثلة وهو مثالي لحالة الشاشة UiState، بينما SharedFlow مناسب للأحداث اللحظية (One-shot events).",
            codeHint = "private val _uiState = MutableStateFlow(UiState())\nval uiState: StateFlow<UiState> = _uiState.asStateFlow()",
            linkedLessonId = "kt_i6"
        ),
        StudyFlashcard(
            id = "fc_kt7",
            track = DiplomaTrack.KOTLIN,
            levelId = LevelId.ADVANCED,
            category = FlashcardCategory.KOTLIN_COROUTINES,
            frontPromptAr = "لماذا يجب عدم ابتلاع CancellationException داخل catch في Coroutines؟",
            backAnswerAr = "لأن Kotlin تستخدم CancellationException لإلغاء العمليات الفرعية ضمن Structured Concurrency؛ ابتلاعها يبقي الـ Coroutine يعمل بالخلفية ويسبب تسرب موارد.",
            codeHint = "catch (e: CancellationException) { throw e }\ncatch (e: Exception) { handleError(e) }",
            linkedLessonId = "kt_a1"
        ),
        StudyFlashcard(
            id = "fc_kt8",
            track = DiplomaTrack.KOTLIN,
            levelId = LevelId.ADVANCED,
            category = FlashcardCategory.KOTLIN_COROUTINES,
            frontPromptAr = "ما فائدة inline مع reified في الدوال العامة (Generics) بـ Kotlin؟",
            backAnswerAr = "تُبقي نوع T متاحاً وقت التشغيل متجاوزةً Type Erasure في JVM، ما يتيح كتابة فحوص مثل value is T أو T::class.java مباشرة.",
            codeHint = "inline fun <reified T> parse(json: String): T = ...",
            linkedLessonId = "kt_a4"
        ),

        // ==================== HTML5 (5 CARDS) ====================
        StudyFlashcard(
            id = "fc_html1",
            track = DiplomaTrack.HTML,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.WEB_UI,
            frontPromptAr = "ما وظيفة <!DOCTYPE html> و lang=\"ar\" dir=\"rtl\" في أعلى صفحة HTML5؟",
            backAnswerAr = "<!DOCTYPE html> يُفعّل وضع المعايير القياسي للمتصفح، و lang=\"ar\" يساعد قارئات الشاشة ومحركات البحث، و dir=\"rtl\" يضبط اتجاه القراءة والتخطيط من اليمين لليسار.",
            codeHint = "<!DOCTYPE html>\n<html lang=\"ar\" dir=\"rtl\">",
            linkedLessonId = "html_b1"
        ),
        StudyFlashcard(
            id = "fc_html2",
            track = DiplomaTrack.HTML,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.WEB_UI,
            frontPromptAr = "ما الفرق الدلالي بين <button> و <a href> في HTML5؟",
            backAnswerAr = "استخدم <a href> للتنقل إلى صفحة أو قسم آخر، واستخدم <button> لتنفيذ إجراء داخل الصفحة (إرسال نموذج، فتح نافذة). كلاهما يدعم لوحة المفاتيح تلقائياً.",
            codeHint = "<a href=\"/courses\">تصفح المسارات</a>\n<button type=\"button\">حفظ التقدم</button>",
            linkedLessonId = "html_b4"
        ),
        StudyFlashcard(
            id = "fc_html3",
            track = DiplomaTrack.HTML,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.WEB_UI,
            frontPromptAr = "كيف تربط <label> بحقل <input> لرفع إتاحة الوصول وسهولة النقر؟",
            backAnswerAr = "بتطابق سمة for في <label> مع id في <input>؛ عندها يؤدي النقر على النص إلى تركيز الحقل وتقرأه قارئات الشاشة بوضوح.",
            codeHint = "<label for=\"email\">البريد الإلكتروني</label>\n<input id=\"email\" type=\"email\" required>",
            linkedLessonId = "html_i1"
        ),
        StudyFlashcard(
            id = "fc_html4",
            track = DiplomaTrack.HTML,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.WEB_UI,
            frontPromptAr = "ما الفرق بين <script defer> و <script async>؟",
            backAnswerAr = "كلاهما ينزّل الملف بالتوازي دون تعطيل HTML، لكن defer يحافظ على الترتيب وينفذ بعد اكتمال تحليل DOM، بينما async ينفذ فور اكتمال التحميل دون ضمان الترتيب.",
            codeHint = "<script src=\"app.js\" defer></script>",
            linkedLessonId = "html_i4"
        ),
        StudyFlashcard(
            id = "fc_html5",
            track = DiplomaTrack.HTML,
            levelId = LevelId.ADVANCED,
            category = FlashcardCategory.WEB_UI,
            frontPromptAr = "لماذا نحدد width و height على وسم <img> في HTML5؟",
            backAnswerAr = "لحجز نسبة أبعاد الصورة قبل تحميلها، مما يمنع قفز المحتوى وتزحزح التخطيط (CLS) ويحسّن مؤشرات Core Web Vitals.",
            codeHint = "<img src=\"hero.webp\" width=\"800\" height=\"450\" alt=\"واجهة المنصة\">",
            linkedLessonId = "html_a2"
        ),

        // ==================== CSS3 (5 CARDS) ====================
        StudyFlashcard(
            id = "fc_css1",
            track = DiplomaTrack.CSS,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.WEB_UI,
            frontPromptAr = "ماذا تغيّر القاعدة box-sizing: border-box في CSS؟",
            backAnswerAr = "تجعل width و height يشملان المحتوى و padding و border معاً بدلاً من إضافتها فوق العرض، مما يمنع كسر التخطيطات المتجاوبة.",
            codeHint = "*, *::before, *::after { box-sizing: border-box; }",
            linkedLessonId = "css_b2"
        ),
        StudyFlashcard(
            id = "fc_css2",
            track = DiplomaTrack.CSS,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.WEB_UI,
            frontPromptAr = "ما ترتيب قوة أولوية المحددات (CSS Specificity) من الأقوى للأضعف؟",
            backAnswerAr = "Inline Styles (1,0,0,0) ثم ID (#id) ثم Class/Attribute/Pseudo-class (.btn, :hover) ثم Element/Pseudo-element (div, ::before).",
            codeHint = "/* 0,1,1,0 أقوى من 0,0,2,0 */\n#hero .title { color: #1976d2; }",
            linkedLessonId = "css_b5"
        ),
        StudyFlashcard(
            id = "fc_css3",
            track = DiplomaTrack.CSS,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.WEB_UI,
            frontPromptAr = "ما الفرق بين justify-content و align-items في Flexbox؟",
            backAnswerAr = "justify-content يحاذي العناصر على المحور الرئيسي (Main Axis)، بينما align-items يحاذيها على المحور المتعامد (Cross Axis).",
            codeHint = ".toolbar {\n  display: flex;\n  justify-content: space-between;\n  align-items: center;\n}",
            linkedLessonId = "css_i1"
        ),
        StudyFlashcard(
            id = "fc_css4",
            track = DiplomaTrack.CSS,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.WEB_UI,
            frontPromptAr = "كيف تبني شبكة بطاقات متجاوبة بـ CSS Grid في سطر واحد بدون Media Queries؟",
            backAnswerAr = "باستخدام repeat(auto-fit, minmax(min(100%, 260px), 1fr))، فتتوزع الأعمدة تلقائياً حسب العرض المتاح دون تمرير أفقي.",
            codeHint = ".grid {\n  display: grid;\n  grid-template-columns: repeat(auto-fit, minmax(min(100%, 260px), 1fr));\n  gap: 1rem;\n}",
            linkedLessonId = "css_i3"
        ),
        StudyFlashcard(
            id = "fc_css5",
            track = DiplomaTrack.CSS,
            levelId = LevelId.ADVANCED,
            category = FlashcardCategory.WEB_UI,
            frontPromptAr = "لماذا نفضّل تحريك transform و opacity بدلاً من top و width في أنيميشن CSS؟",
            backAnswerAr = "لأن transform و opacity يعملان على طبقة الـ GPU Compositor دون إعادة حساب Layout أو إعادة رسم Paint، مما يمنح حركة 60-120fps سلسة.",
            codeHint = ".card:hover { transform: translateY(-4px); opacity: 0.96; }",
            linkedLessonId = "css_a2"
        ),

        // ==================== BOOTSTRAP 5 (5 CARDS) ====================
        StudyFlashcard(
            id = "fc_bs1",
            track = DiplomaTrack.BOOTSTRAP,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.WEB_UI,
            frontPromptAr = "كيف تعمل أصناف الشبكة col-12 col-md-6 col-lg-4 في Bootstrap 5؟",
            backAnswerAr = "وفق مبدأ Mobile-First: عمود كامل (12/12) على الهواتف، عمودان (6/12) بدءاً من md (768px)، وثلاثة أعمدة (4/12) بدءاً من lg (992px).",
            codeHint = "<div class=\"row g-3\">\n  <div class=\"col-12 col-md-6 col-lg-4\">بطاقة</div>\n</div>",
            linkedLessonId = "bs_b1"
        ),
        StudyFlashcard(
            id = "fc_bs2",
            track = DiplomaTrack.BOOTSTRAP,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.WEB_UI,
            frontPromptAr = "لماذا استبدل Bootstrap 5 أصناف ml/mr بـ ms/me؟",
            backAnswerAr = "لدعم الاتجاهين LTR و RTL تلقائياً باستخدام الخصائص المنطقية (Start/End)؛ فـ ms-3 تعني هامش بداية السطر (يمين في العربية ويسار في الإنجليزية).",
            codeHint = "<span class=\"badge bg-primary ms-2\">جديد</span>",
            linkedLessonId = "bs_b4"
        ),
        StudyFlashcard(
            id = "fc_bs3",
            track = DiplomaTrack.BOOTSTRAP,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.WEB_UI,
            frontPromptAr = "ما دور سمة data-bs-toggle و data-bs-target في مكونات Bootstrap 5؟",
            backAnswerAr = "تُفعّل المكونات التفاعلية (Modal, Collapse, Offcanvas, Dropdown) مباشرة من HTML عبر Bootstrap JS المدمج دون الحاجة لكتابة كود jQuery أو JS يدوي.",
            codeHint = "<button class=\"btn btn-primary\" data-bs-toggle=\"modal\" data-bs-target=\"#infoModal\">عرض</button>",
            linkedLessonId = "bs_i1"
        ),
        StudyFlashcard(
            id = "fc_bs4",
            track = DiplomaTrack.BOOTSTRAP,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.WEB_UI,
            frontPromptAr = "كيف تفعّل الوضع الليلي (Dark Mode) في Bootstrap 5.3؟",
            backAnswerAr = "بإضافة السمة data-bs-theme=\"dark\" على وسم <html> لكامل الصفحة أو على أي مكوّن محدد (مثل <nav data-bs-theme=\"dark\">).",
            codeHint = "<html lang=\"ar\" dir=\"rtl\" data-bs-theme=\"dark\">",
            linkedLessonId = "bs_i5"
        ),
        StudyFlashcard(
            id = "fc_bs5",
            track = DiplomaTrack.BOOTSTRAP,
            levelId = LevelId.ADVANCED,
            category = FlashcardCategory.WEB_UI,
            frontPromptAr = "ما الطريقة الأنظف لتخصيص ألوان Bootstrap 5 دون !important؟",
            backAnswerAr = "تجاوز متغيرات Sass (\$primary) قبل @import لملفات Bootstrap، أو تعديل متغيرات CSS القياسية (--bs-primary, --bs-body-bg) في :root أو المكوّن.",
            codeHint = ":root {\n  --bs-primary: #6a1b9a;\n  --bs-border-radius: 0.75rem;\n}",
            linkedLessonId = "bs_a2"
        ),

        // ==================== JAVASCRIPT (5 CARDS) ====================
        StudyFlashcard(
            id = "fc_js1",
            track = DiplomaTrack.JAVASCRIPT,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.JS_DOM,
            frontPromptAr = "ما الفرق بين == و === في JavaScript؟",
            backAnswerAr = "== تقوم بتحويل قسري للأنواع (Type Coercion) مثل '5' == 5 (true)، بينما === تقارن القيمة والنوع معاً دون تحويل قسري وهي المعيار الآمن دائماً.",
            codeHint = "'5' == 5   // true (تجنبها)\n'5' === 5  // false (الآمنة)",
            linkedLessonId = "js_b1"
        ),
        StudyFlashcard(
            id = "fc_js2",
            track = DiplomaTrack.JAVASCRIPT,
            levelId = LevelId.BEGINNER,
            category = FlashcardCategory.JS_DOM,
            frontPromptAr = "ما الفرق بين map() و filter() و reduce() في مصفوفات JavaScript؟",
            backAnswerAr = "map تحوّل كل عنصر لمصفوفة جديدة بنفس الطول، filter تختار العناصر المطابقة لشرط، و reduce تختزل المصفوفة لقيمة واحدة (كمجموع أو كائن). جميعها لا تعدّل المصفوفة الأصلية.",
            codeHint = "const total = prices.filter(p => p > 0).reduce((s, p) => s + p, 0);",
            linkedLessonId = "js_b5"
        ),
        StudyFlashcard(
            id = "fc_js3",
            track = DiplomaTrack.JAVASCRIPT,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.JS_DOM,
            frontPromptAr = "لماذا نفضّل textContent على innerHTML عند عرض بيانات المستخدم في DOM؟",
            backAnswerAr = "لأن textContent يُدرج النص كنص خام آمن تماماً، بينما innerHTML يحلل HTML وقد يُنفّذ وسوماً خبيثة تؤدي لثغرة XSS.",
            codeHint = "titleEl.textContent = userInput; // آمن ضد XSS",
            linkedLessonId = "js_i2"
        ),
        StudyFlashcard(
            id = "fc_js4",
            track = DiplomaTrack.JAVASCRIPT,
            levelId = LevelId.INTERMEDIATE,
            category = FlashcardCategory.JS_DOM,
            frontPromptAr = "ما ميزة Event Delegation عند التعامل مع عناصر كثيرة أو مضافة ديناميكياً؟",
            backAnswerAr = "تُثبّت مستمع حدث واحداً على العنصر الأب وتستخدم event.target.closest() لتحديد العنصر الفرعي؛ مما يوفر الذاكرة ويدعم العناصر الجديدة تلقائياً.",
            codeHint = "ul.addEventListener('click', e => {\n  const li = e.target.closest('li');\n  if (li) select(li.dataset.id);\n});",
            linkedLessonId = "js_i5"
        ),
        StudyFlashcard(
            id = "fc_js5",
            track = DiplomaTrack.JAVASCRIPT,
            levelId = LevelId.ADVANCED,
            category = FlashcardCategory.JS_DOM,
            frontPromptAr = "ما أولوية التنفيذ بين Promise.then (Microtask) و setTimeout (Macrotask) في Event Loop؟",
            backAnswerAr = "بعد فراغ Call Stack، يُفرّغ المحرك كامل طابور Microtasks (مثل Promise.then و await) أولاً قبل تنفيذ أي Macrotask (مثل setTimeout(..., 0)).",
            codeHint = "setTimeout(() => log('macro'), 0);\nPromise.resolve().then(() => log('micro')); // تطبع أولاً",
            linkedLessonId = "js_a1"
        )
    )
}
