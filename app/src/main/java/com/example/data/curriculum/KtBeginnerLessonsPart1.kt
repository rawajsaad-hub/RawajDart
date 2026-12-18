package com.example.data.curriculum

internal val ktBeginnerLessonsPart1: List<DartLesson> = listOf(
    DartLesson(
        id = "kt_b1",
        levelId = LevelId.BEGINNER,
        orderInLevel = 1,
        title = "أساسيات Kotlin والأمان الصارم ضد null (val, var & Null Safety)",
        subtitle = "الفرق بين val و var، الأنواع القابلة للعدم String?، الاستدعاء الآمن ?.، ومعامل إلفيس ?:",
        durationMinutes = 20,
        coreConcept = "تدمج Kotlin الأمان ضد أخطاء NullPointerException داخل نظام الأنواع نفسه وقت الترجمة؛ حيث تميز بصرامة بين String (لا تقبل null أبداً) و String? (تقبل null) مع معاملات ?. و ?: للكتابة الآمنة والموجزة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "ثبات المرجع val مقابل المتغير var واستنتاج الأنواع",
                explanation = "الكلمة val تُعرّف مرجعاً للقراءة فقط (مثل final في Java) بينما var تسمح بإعادة الإسناد. يستنتج المترجم النوع تلقائياً (Type Inference) لكن يُفضّل كتابة النوع صراحةً في واجهات الدوال العامة لزيادة الوضوح.",
                tip = "ابدأ دائماً بـ val؛ لا تحول المتغير إلى var إلا عند وجود ضرورة واضحة لتغيّر قيمته."
            ),
            DeepDiveSection(
                title = "الأنواع القابلة للعدم (Nullable) وغير القابلة للعدم (Non-Null)",
                explanation = "افتراضياً لا يمكن إسناد null لأي متغير في Kotlin. لإتاحة null يجب إضافة علامة الاستفهام مثل var bio: String? = null، وعندها يمنعك المترجم من استدعاء bio.length مباشرة إلا بعد فحصها بأمان.",
                tip = "صمّم نماذج بياناتك بأقل عدد ممكن من الخصائص Nullable لتقليل الفحوصات المتكررة في كامل التطبيق."
            ),
            DeepDiveSection(
                title = "الاستدعاء الآمن ?. ومعامل إلفيس ?: مع ?.let { }",
                explanation = "يُنفّذ المعامل ?. العملية فقط إذا لم تكن القيمة null وإلا يُعيد null بأمان. ويوفر معامل إلفيس ?: قيمة بديلة أو خروجاً مبكراً مثل val name = input ?: return. وللتنفيذ الشرطي نستخدم value?.let { ... }.",
                tip = "ادمج السلسلة الآمنة مع ?: في سطر واحد أنيق: val city = user?.address?.city ?: \"غير محدد\"."
            ),
            DeepDiveSection(
                title = "خطورة المعامل !! والبدائل الاحترافية الآمنة",
                explanation = "المعامل !! يجبر المترجم على افتراض أن القيمة ليست null، ويرمي NullPointerException فوراً إذا كانت null! تجنبه في كود الإنتاج واستخدم ?: أو requireNotNull(value) { \"رسالة واضحة\" } عند وجود قيد منطقي مؤكد.",
                tip = "اجعل وجود !! في كودك علامة إنذار تحتاج مراجعة واستبدالاً بـ ?: أو التحقق الصريح."
            )
        ),
        codeExample = """
fun formatWelcome(studentName: String?, track: String?): String {
    val safeName = studentName?.trim()?.takeIf { it.isNotEmpty() } ?: "طالب رواج"
    val safeTrack = track ?: "Kotlin"
    return "مرحباً بك يا ${'$'}safeName في دبلوم ${'$'}safeTrack!"
}

fun main() {
    val nickname: String? = null
    println(formatWelcome(nickname, "Kotlin & Android"))
    nickname?.let { println("الاسم المستعار: ${'$'}it") }
}
        """.trimIndent(),
        expectedOutput = "مرحباً بك يا طالب رواج في دبلوم Kotlin & Android!",
        quiz = LessonQuiz(
            question = "ما الوظيفة الدقيقة للتعبير val display = name ?: \"ضيف\" في Kotlin؟",
            options = listOf(
                "يعيد قيمة name إن لم تكن null، وإلا يعيد القيمة الافتراضية \"ضيف\"",
                "يقارن بين طول النصين ويعيد الأطول",
                "يرمي استثناءً فوراً إذا كانت name فارغة",
                "يحوّل المتغير name إلى var قابلة للتعديل"
            ),
            correctIndex = 0,
            explanationAr = "معامل إلفيس ?: يعيد الطرف الأيسر إذا لم يكن null، وإلا ينفّذ أو يعيد الطرف الأيمن."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_b2",
        levelId = LevelId.BEGINNER,
        orderInLevel = 2,
        title = "أنواع البيانات والتحويل الصريح والقوالب النصية (Types & Strings)",
        subtitle = "الأرقام والفاصل السفلي، التحويل الآمن toIntOrNull، النصوص الخام، والمقارنة == مقابل ===",
        durationMinutes = 20,
        coreConcept = "في Kotlin كل شيء كائن مع تحسين تلقائي للأنواع البدائية على JVM؛ ولا تسمح اللغة بالتحويل الرقمي الضمني الخفي (مثل Int إلى Long)، مما يمنع أخطاء فقدان الدقة الصامتة.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الأنواع الرقمية والتحويل الصريح الآمن",
                explanation = "تدعم Kotlin الأنواع Byte و Short و Int و Long (بلاحقة L) و Double و Float (بلاحقة f) مع إمكانية فصل الأرقام بـ _ مثل 1_500_000. لتحويل نص إلى رقم بأمان دون رمي NumberFormatException استخدم toIntOrNull() أو toDoubleOrNull().",
                tip = "استخدم Long للطوابع الزمنية والمعرّفات الكبيرة، وتجنب Float في الحسابات المالية."
            ),
            DeepDiveSection(
                title = "القوالب النصية والنصوص متعددة الأسطر (Raw Strings)",
                explanation = "تُدمج المتغيرات داخل النصوص عبر \$name والتعبيرات عبر \${price * 1.15}. وللنصوص الطويلة أو قوالب JSON/SQL نستخدم ثلاث علامات اقتباس \"\"\"...\"\"\" مع .trimIndent() أو .trimMargin().",
                tip = "استخدم trimIndent() دائماً مع النصوص متعددة الأسطر لإزالة المسافات البادئة المشتركة تلقائياً."
            ),
            DeepDiveSection(
                title = "فحص وتنظيف النصوص بدوال المكتبة القياسية",
                explanation = "تميّز Kotlin بوضوح بين isEmpty() (طول صفر) و isBlank() (صفر أو مسافات فقط)، كما توفر isNullOrBlank() التي تعمل حتى على String? دون استدعاء آمن! وتوفر split و trim و replace و padStart.",
                tip = "للتحقق من مدخلات المستخدم في النماذج استخدم input.isNullOrBlank() بدلاً من input == null || input == \"\"."
            ),
            DeepDiveSection(
                title = "المقارنة الهيكلية == مقابل المرجعية ===",
                explanation = "على عكس Java، المعامل == في Kotlin يستدعي equals() بأمان ضد null (فيقارن محتوى النصوص والكائنات)، بينما === يقارن هل المتغيران يشيران لنفس العنوان في الذاكرة بالضبط.",
                tip = "قارن النصوص في Kotlin دائماً بـ == وليس بـ .equals()، وللمقارنة دون حساسية لحالة الأحرف استخدم equals(other, ignoreCase = true)."
            )
        ),
        codeExample = """
fun main() {
    val rawAge = "24"
    val parsedAge = rawAge.toIntOrNull() ?: 0
    val salary = 12_500L
    val validInput = "   ".isBlank()

    val card = ""${'"'}
        الطالب: عمر
        العمر: ${'$'}parsedAge
        الراتب المتوقع: ${'$'}{salary + 500} ر.س
    ""${'"'}.trimIndent()

    println("فارغ بالمسافات: ${'$'}validInput | متطابق: ${'$'}{"Kotlin" == "Kotlin"}")
    println(card)
}
        """.trimIndent(),
        expectedOutput = "فارغ بالمسافات: true | متطابق: true\nالطالب: عمر\nالعمر: 24\nالراتب المتوقع: 13000 ر.س",
        quiz = LessonQuiz(
            question = "ما الطريقة الأكثر أماناً لتحويل نص مدخل من المستخدم إلى عدد صحيح Int دون احتمال رمي استثناء؟",
            options = listOf(
                "input.toIntOrNull() ?: 0",
                "input.toInt()",
                "input as Int",
                "Integer.parseInt(input)"
            ),
            correctIndex = 0,
            explanationAr = "الدالة toIntOrNull() تعيد null بأمان عند فشل التحويل بدلاً من رمي NumberFormatException."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_b3",
        levelId = LevelId.BEGINNER,
        orderInLevel = 3,
        title = "التحكم بالتدفق كتعبير: if و when الذكية والنطاقات (Control Flow)",
        subtitle = "استخدام if و when لإرجاع القيم، النطاقات ..< و downTo، وحلقات for و repeat و withIndex",
        durationMinutes = 20,
        coreConcept = "في Kotlin، كل من if و when هما تعبيران (Expressions) يرجعان قيمة مباشرة مما يُغني عن المعامل الثلاثي ?: المربك، وتمنحك when مطابقة قوية للنطاقات والأنواع مع تحويل ذكي تلقائي (Smart Cast).",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "قوة when كبديل متطور لـ switch",
                explanation = "تطابق when قيماً متعددة (1, 2 ->)، أو نطاقات (in 90..100 ->)، أو أنواعاً (is String ->) مع تفعيل Smart Cast تلقائياً داخل الفرع، كما تعمل بدون وسيط كسلسلة شروط نظيفة، ولا تحتاج break أبداً.",
                tip = "عند استخدام when كتعبير لإسناد قيمة، يجبرك المترجم على تغطية جميع الحالات أو إضافة else."
            ),
            DeepDiveSection(
                title = "النطاقات الحديثة (.. و ..< و downTo و step)",
                explanation = "يُنشئ 1..5 نطاقاً شاملاً للطرفين (1 إلى 5)، بينما يُنشئ 0..<size (في Kotlin 1.9+) نطاقاً مفتوح النهاية يمنع خطأ الخروج عن حدود الفهرس. وللعد التنازلي نستخدم 10 downTo 1 step 2.",
                tip = "فضّل 0..<list.size أو list.indices عند المرور بالفهارس لتجنب أخطاء IndexOutOfBoundsException."
            ),
            DeepDiveSection(
                title = "الحلقات العملية: for و withIndex و repeat",
                explanation = "تتيح for ((index, item) in items.withIndex()) الحصول على الفهرس والقيمة معاً بتفكيك نظيف. وإذا أردت تكرار عملية عدد مرات ثابت دون متغير حلقة معقد فاستخدم repeat(3) { step -> ... }.",
                tip = "يمكن استخدام تسميات مخصصة مثل loop@ for (...) مع break@loop للخروج من حلقات متداخلة بوضوح."
            ),
            DeepDiveSection(
                title = "الإرجاع المبكر (Guard Clauses) لتبسيط المنطق",
                explanation = "بدمج if أو معامل إلفيس ?: return في بداية الدالة، تتخلص من التداخلات العميقة وتجعل المسار السعيد (Happy Path) واضحاً ومسطحاً وسهل المراجعة.",
                tip = "إذا وجدت أكثر من مستويين من if المتداخلة، أعد كتابتها باستخدام when أو إرجاع مبكر."
            )
        ),
        codeExample = """
fun classifyScore(score: Int): String = when (score) {
    in 90..100 -> "امتياز"
    in 75..89 -> "جيد جداً"
    in 60..74 -> "ناجح"
    in 0..59 -> "يحتاج مراجعة"
    else -> "درجة غير صالحة"
}

fun main() {
    val scores = listOf(96, 82, 55)
    for ((index, score) in scores.withIndex()) {
        println("${'$'}{index + 1}) ${'$'}score -> ${'$'}{classifyScore(score)}")
    }
    repeat(2) { i -> println("مراجعة #${'$'}{i + 1}") }
}
        """.trimIndent(),
        expectedOutput = "1) 96 -> امتياز\n2) 82 -> جيد جداً\n3) 55 -> يحتاج مراجعة\nمراجعة #1\nمراجعة #2",
        quiz = LessonQuiz(
            question = "ما النطاق الذي يُنشئه التعبير 0..<5 في Kotlin الحديثة؟",
            options = listOf(
                "الأعداد 0, 1, 2, 3, 4 (دون تضمين 5)",
                "الأعداد 0, 1, 2, 3, 4, 5 (شاملاً 5)",
                "الأعداد 1, 2, 3, 4, 5 فقط",
                "العد التنازلي من 5 إلى 0"
            ),
            correctIndex = 0,
            explanationAr = "المعامل ..< يُنشئ نطاقاً مفتوح النهاية (Open-Ended Range) يستبعد الحد الأعلى وهو البديل الحديث لـ until."
        ),
        track = DiplomaTrack.KOTLIN
    ),
    DartLesson(
        id = "kt_b4",
        levelId = LevelId.BEGINNER,
        orderInLevel = 4,
        title = "الدوال المتعمقة: المعاملات الافتراضية والمسماة والدفاعية (Functions)",
        subtitle = "دوال التعبير الواحد، Default & Named Arguments، معامل vararg، وفحوصات require و check",
        durationMinutes = 20,
        coreConcept = "تختصر دوال Kotlin كميات ضخمة من الكود المكرر عبر المعاملات الافتراضية والمسماة ودوال التعبير الواحد، مع أدوات تحقق دفاعي مدمجة مثل require() و check() لفرض العقود البرمجية بوضوح.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "المعاملات الافتراضية والمسماة (Default & Named Arguments)",
                explanation = "بدلاً من كتابة 4 نسخ Overloads لنفس الدالة، تعطي المعاملات قيماً افتراضية وتستدعي فقط ما تريد تغييره بالاسم مثل createCard(title = \"Kotlin\", pinned = true)، مما يجعل الاستدعاء مقروءاً ويمنع خلط المعاملات المتشابهة.",
                tip = "استخدم Named Arguments دائماً عند تمرير قيم Boolean مثل isEnabled = true لكي يفهم القارئ معناها فوراً."
            ),
            DeepDiveSection(
                title = "دوال التعبير الواحد والفرق بين Unit و Nothing",
                explanation = "الدوال القصيرة تُكتب بصيغة fun double(x: Int) = x * 2. الدوال التي لا ترجع قيمة تعيد كائن Unit (مثل void لكنه نوع حقيقي)، أما Nothing فتعني أن الدالة لا تعود أبداً لأنها ترمي استثناءً دائماً (مثل error() أو TODO()).",
                tip = "النوع Nothing يسمح بكتابة val user = findUser(id) ?: error(\"غير موجود\") لأن Nothing نوع فرعي لكل الأنواع."
            ),
            DeepDiveSection(
                title = "معامل العدد المتغير vararg وعامل النشر *",
                explanation = "يتيح vararg tags: String تمرير عدد غير محدد من القيم، ولتمرير مصفوفة جاهزة إلى معامل vararg نضع عامل النشر * قبلها مثل formatTags(*existingArray).",
                tip = "ضع معامل vararg في نهاية المعاملات (أو استخدم أسماء المعاملات لما بعده) لوضوح الاستدعاء."
            ),
            DeepDiveSection(
                title = "التحقق الدفاعي المدمج: require و check و error",
                explanation = "تُستخدم require(price > 0) { \"السعر يجب أن يكون موجباً\" } للتحقق من مدخلات الدالة (ترمي IllegalArgumentException)، بينما check(isInitialized) تتحقق من حالة الكائن الداخلية (ترمي IllegalStateException).",
                tip = "مرّر رسالة الخطأ دائماً داخل لامدا { ... } في require/check كي لا يُنشأ النص في الذاكرة إلا عند الفشل فعلياً."
            )
        ),
        codeExample = """
fun calcInvoice(
    subtotal: Double,
    taxRate: Double = 0.15,
    discount: Double = 0.0
): Double {
    require(subtotal >= 0.0) { "المجموع الفرعي لا يمكن أن يكون سالباً" }
    require(discount in 0.0..subtotal) { "الخصم خارج النطاق المسموح" }
    return (subtotal - discount) * (1.0 + taxRate)
}

fun joinTags(prefix: String = "#", vararg tags: String): String =
    tags.joinToString(" ") { "${'$'}prefix${'$'}it" }

fun main() {
    val total = calcInvoice(subtotal = 200.0, discount = 20.0)
    println("الإجمالي: ${'$'}total | الوسوم: ${'$'}{joinTags(tags = arrayOf("Kotlin", "Android"))}")
}
        """.trimIndent(),
        expectedOutput = "الإجمالي: 207.0 | الوسوم: #Kotlin #Android",
        quiz = LessonQuiz(
            question = "ما الفرق بين require(...) و check(...) في المكتبة القياسية لـ Kotlin؟",
            options = listOf(
                "require تتحقق من صلاحية المدخلات (IllegalArgumentException)، و check تتحقق من حالة الكائن (IllegalStateException)",
                "كلاهما يمنعان تشغيل الدالة وقت الترجمة فقط",
                "check تعمل مع الأرقام فقط و require مع النصوص فقط",
                "require تعيد false بينما check توقف البرنامج"
            ),
            correctIndex = 0,
            explanationAr = "التمييز الدلالي بين require (للمدخلات) و check (للحالة) يجعل رسائل الأخطاء وتشخيص العلل أدق بكثير."
        ),
        track = DiplomaTrack.KOTLIN
    )
)
