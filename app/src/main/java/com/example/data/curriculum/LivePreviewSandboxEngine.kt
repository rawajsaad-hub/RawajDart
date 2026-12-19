package com.example.data.curriculum

import kotlin.math.pow

enum class LiveLabMode(val id: String, val titleAr: String, val badgeAr: String) {
    WEB_LIVE("web_live", "معاينة الويب الحية", "HTML • CSS • Bootstrap • JS"),
    PYTHON_LAB("python_lab", "مختبر بايثون التفاعلي", "Python 3")
}

data class WebSandboxTemplate(
    val id: String,
    val titleAr: String,
    val includeBootstrap5: Boolean,
    val html: String,
    val css: String,
    val js: String
)

data class PythonSandboxTemplate(
    val id: String,
    val titleAr: String,
    val code: String
)

data class PythonRunResult(
    val success: Boolean,
    val outputLines: List<String>,
    val statusMessageAr: String,
    val executedLocally: Boolean
)

object WebPreviewSandboxEngine {

    const val SANDBOX_BASE_URL = "https://preview.rawajcode.local/"
    private const val SANDBOX_HOST = "preview.rawajcode.local"

    private val DISALLOWED_BASE_TAG = Regex("<base\\b[^>]*>", RegexOption.IGNORE_CASE)
    private val DISALLOWED_META_REFRESH = Regex(
        "<meta\\b[^>]*http-equiv\\s*=\\s*['\"]?refresh['\"]?[^>]*>",
        RegexOption.IGNORE_CASE
    )
    private val EXTERNAL_SCRIPT_SRC = Regex(
        "<script\\b[^>]*\\bsrc\\s*=[^>]*>\\s*</script>",
        RegexOption.IGNORE_CASE
    )

    fun isAllowedPreviewUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val normalized = url.trim().lowercase()
        if (normalized == "about:blank") return true
        return normalized.startsWith("https://$SANDBOX_HOST/") || normalized == "https://$SANDBOX_HOST"
    }

    fun sanitizePreviewFragment(rawHtml: String): String {
        return rawHtml
            .replace(DISALLOWED_BASE_TAG, "")
            .replace(DISALLOWED_META_REFRESH, "")
            .replace(EXTERNAL_SCRIPT_SRC, "")
    }

    fun buildSandboxedDocument(
        html: String,
        css: String,
        js: String,
        includeBootstrap5: Boolean = true,
        rtl: Boolean = true
    ): String {
        val safeHtml = sanitizePreviewFragment(html)
        val safeCss = css.replace("</style", "<\\/style", ignoreCase = true)
        val safeJs = js.replace("</script", "<\\/script", ignoreCase = true)
        val dirAttr = if (rtl) "rtl" else "ltr"
        val langAttr = if (rtl) "ar" else "en"
        val bootstrapBlock = if (includeBootstrap5) OFFLINE_BOOTSTRAP5_CSS else ""

        return buildString {
            appendLine("<!DOCTYPE html>")
            appendLine("<html lang=\"$langAttr\" dir=\"$dirAttr\">")
            appendLine("<head>")
            appendLine("  <meta charset=\"UTF-8\">")
            appendLine("  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">")
            appendLine("  <meta http-equiv=\"Content-Security-Policy\" content=\"default-src 'none'; style-src 'unsafe-inline'; script-src 'unsafe-inline'; img-src data:;\">")
            appendLine("  <style>")
            appendLine(BASE_PREVIEW_RESET_CSS)
            if (bootstrapBlock.isNotBlank()) {
                appendLine(bootstrapBlock)
            }
            appendLine(safeCss)
            appendLine("  </style>")
            appendLine("</head>")
            appendLine("<body>")
            appendLine(safeHtml)
            if (safeJs.isNotBlank()) {
                appendLine("  <script>")
                appendLine("    try {")
                appendLine(safeJs)
                appendLine("    } catch (err) {")
                appendLine("      console.error('JS Error: ' + (err && err.message ? err.message : err));")
                appendLine("    }")
                appendLine("  </script>")
            }
            appendLine("</body>")
            appendLine("</html>")
        }
    }

    val templates: List<WebSandboxTemplate> = listOf(
        WebSandboxTemplate(
            id = "bs_card",
            titleAr = "بطاقة Bootstrap 5",
            includeBootstrap5 = true,
            html = """
<div class="container py-3">
  <div class="card shadow-sm border-0">
    <div class="card-body">
      <span class="badge bg-primary mb-2">Bootstrap 5 RTL</span>
      <h2 class="h4 fw-bold mb-2">مرحباً بك في رواج كود</h2>
      <p class="text-muted mb-3">عدّل الكود هنا وشاهد التصميم يتغير فوراً بدون إنترنت.</p>
      <div class="row g-2 mb-3">
        <div class="col-6">
          <div class="p-2 rounded bg-light text-center fw-bold">HTML5 + CSS3</div>
        </div>
        <div class="col-6">
          <div class="p-2 rounded bg-light text-center fw-bold">Grid & Cards</div>
        </div>
      </div>
      <button id="demoBtn" class="btn btn-primary w-100">جرّب التفاعل الآن ✨</button>
      <div id="statusBox" class="alert alert-success mt-3 d-none">تم النقر بنجاح!</div>
    </div>
  </div>
</div>
""".trimIndent(),
            css = """
body {
  background: linear-gradient(135deg, #f8f3fc, #eef4ff);
}
.card {
  border-radius: 18px;
}
""".trimIndent(),
            js = """
let clicks = 0;
const btn = document.getElementById('demoBtn');
const box = document.getElementById('statusBox');
if (btn && box) {
  btn.addEventListener('click', () => {
    clicks++;
    box.classList.remove('d-none');
    box.textContent = 'أحسنت! عدد النقرات: ' + clicks;
    console.log('تم الضغط على الزر #' + clicks);
  });
}
""".trimIndent()
        ),
        WebSandboxTemplate(
            id = "hero_landing",
            titleAr = "صفحة هبوط CSS",
            includeBootstrap5 = false,
            html = """
<section class="hero">
  <span class="pill">رواج كود • تطوير الويب</span>
  <h1>صمّم واجهات ويب عصرية</h1>
  <p>استخدم Flexbox والتدرجات اللونية لبناء صفحة متجاوبة وسريعة.</p>
  <div class="cards">
    <div class="mini-card">⚡ سريع</div>
    <div class="mini-card">📱 متجاوب</div>
    <div class="mini-card">🎨 أنيق</div>
  </div>
</section>
""".trimIndent(),
            css = """
body {
  background: #1a0b24;
  color: #ffffff;
  padding: 16px;
}
.hero {
  background: linear-gradient(135deg, #551465, #2b0636);
  border-radius: 20px;
  padding: 22px;
  border: 1px solid rgba(252, 211, 77, 0.35);
}
.pill {
  display: inline-block;
  background: rgba(252, 211, 77, 0.2);
  color: #fcd34d;
  padding: 4px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}
h1 { margin: 12px 0 8px; font-size: 22px; }
p { color: #e2d8eb; font-size: 14px; line-height: 1.7; }
.cards {
  display: flex;
  gap: 8px;
  margin-top: 14px;
}
.mini-card {
  flex: 1;
  background: rgba(255,255,255,0.12);
  padding: 10px;
  border-radius: 12px;
  text-align: center;
  font-weight: 700;
  font-size: 13px;
}
""".trimIndent(),
            js = """
console.log('تم تحميل صفحة الهبوط بنجاح');
""".trimIndent()
        ),
        WebSandboxTemplate(
            id = "bs_navbar_grid",
            titleAr = "شبكة Bootstrap",
            includeBootstrap5 = true,
            html = """
<nav class="navbar bg-dark text-white px-3 py-2 rounded mb-3 d-flex justify-content-between align-items-center">
  <span class="fw-bold">رواج كود</span>
  <span class="badge bg-warning text-dark">4 مسارات ويب</span>
</nav>
<div class="row g-2">
  <div class="col-6">
    <div class="card p-3 text-center">
      <div class="fw-bold text-danger">HTML5</div>
      <small class="text-muted">الهيكلة</small>
    </div>
  </div>
  <div class="col-6">
    <div class="card p-3 text-center">
      <div class="fw-bold text-primary">CSS3</div>
      <small class="text-muted">التصميم</small>
    </div>
  </div>
  <div class="col-6">
    <div class="card p-3 text-center">
      <div class="fw-bold text-success">Bootstrap</div>
      <small class="text-muted">الشبكة والمكونات</small>
    </div>
  </div>
  <div class="col-6">
    <div class="card p-3 text-center">
      <div class="fw-bold text-warning">JavaScript</div>
      <small class="text-muted">التفاعل</small>
    </div>
  </div>
</div>
""".trimIndent(),
            css = """
body { padding: 12px; background: #f8f9fa; }
""".trimIndent(),
            js = """
console.log('Bootstrap 12-column grid ready');
""".trimIndent()
        ),
        WebSandboxTemplate(
            id = "js_todo",
            titleAr = "مهام JS تفاعلية",
            includeBootstrap5 = true,
            html = """
<div class="container py-2">
  <div class="card p-3 shadow-sm">
    <h3 class="h5 fw-bold mb-2">قائمة مهامي اليومية</h3>
    <div class="d-flex gap-2 mb-3">
      <input id="taskInput" class="form-control" placeholder="أضف مهمة برمجية...">
      <button id="addBtn" class="btn btn-primary">إضافة</button>
    </div>
    <ul id="taskList" class="list-group">
      <li class="list-group-item">✓ مراجعة درس HTML5</li>
    </ul>
  </div>
</div>
""".trimIndent(),
            css = """
body { background: #f3f4f6; }
""".trimIndent(),
            js = """
const input = document.getElementById('taskInput');
const btn = document.getElementById('addBtn');
const list = document.getElementById('taskList');
btn.addEventListener('click', () => {
  const val = input.value.trim();
  if (!val) return;
  const li = document.createElement('li');
  li.className = 'list-group-item';
  li.textContent = '• ' + val;
  list.appendChild(li);
  input.value = '';
  console.log('أُضيفت مهمة: ' + val);
});
""".trimIndent()
        )
    )

    private const val BASE_PREVIEW_RESET_CSS = """
*, *::before, *::after { box-sizing: border-box; }
body {
  margin: 0;
  font-family: system-ui, -apple-system, 'Segoe UI', Tahoma, sans-serif;
  line-height: 1.5;
  color: #1f2937;
  background: #ffffff;
}
img { max-width: 100%; height: auto; }
"""

    // Built-in lightweight offline Bootstrap 5 RTL subset for instant previews without external CDN
    private const val OFFLINE_BOOTSTRAP5_CSS = """
.container, .container-fluid { width: 100%; padding-inline: 12px; margin-inline: auto; }
.row { display: flex; flex-wrap: wrap; margin-inline: -6px; }
.row > * { padding-inline: 6px; width: 100%; }
.g-2 { row-gap: 8px; }
.g-3 { row-gap: 12px; }
.col { flex: 1 0 0%; }
.col-4 { flex: 0 0 33.333%; max-width: 33.333%; }
.col-6 { flex: 0 0 50%; max-width: 50%; }
.col-12 { flex: 0 0 100%; max-width: 100%; }
.d-flex { display: flex; }
.d-grid { display: grid; }
.d-none { display: none !important; }
.d-block { display: block; }
.justify-content-between { justify-content: space-between; }
.justify-content-center { justify-content: center; }
.align-items-center { align-items: center; }
.gap-1 { gap: 4px; } .gap-2 { gap: 8px; } .gap-3 { gap: 12px; }
.w-100 { width: 100%; }
.p-1 { padding: 4px; } .p-2 { padding: 8px; } .p-3 { padding: 14px; } .p-4 { padding: 20px; }
.px-2 { padding-inline: 8px; } .px-3 { padding-inline: 14px; }
.py-1 { padding-block: 4px; } .py-2 { padding-block: 8px; } .py-3 { padding-block: 14px; }
.m-0 { margin: 0; } .mt-2 { margin-top: 8px; } .mt-3 { margin-top: 14px; }
.mb-1 { margin-bottom: 4px; } .mb-2 { margin-bottom: 8px; } .mb-3 { margin-bottom: 14px; }
.text-center { text-align: center; }
.fw-bold { font-weight: 700; }
.h4 { font-size: 1.25rem; margin: 0; }
.h5 { font-size: 1.1rem; margin: 0; }
.text-white { color: #ffffff; }
.text-dark { color: #1f2937; }
.text-muted { color: #6b7280; }
.text-primary { color: #0d6efd; }
.text-success { color: #198754; }
.text-danger { color: #dc3545; }
.text-warning { color: #b45309; }
.bg-white { background-color: #ffffff; }
.bg-light { background-color: #f3f4f6; }
.bg-dark { background-color: #212529; }
.bg-primary { background-color: #551465; color: #ffffff; }
.bg-secondary { background-color: #6c757d; color: #ffffff; }
.bg-success { background-color: #198754; color: #ffffff; }
.bg-danger { background-color: #dc3545; color: #ffffff; }
.bg-warning { background-color: #ffc107; color: #1f2937; }
.bg-info { background-color: #0dcaf0; color: #1f2937; }
.rounded { border-radius: 10px; }
.rounded-3 { border-radius: 14px; }
.rounded-pill { border-radius: 999px; }
.border { border: 1px solid #dee2e6; }
.border-0 { border: 0 !important; }
.shadow-sm { box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08); }
.card { background: #ffffff; border: 1px solid #e5e7eb; border-radius: 14px; overflow: hidden; }
.card-body { padding: 16px; }
.badge { display: inline-block; padding: 4px 10px; font-size: 12px; font-weight: 700; border-radius: 999px; }
.btn {
  display: inline-flex; align-items: center; justify-content: center;
  padding: 10px 16px; border-radius: 10px; border: 1px solid transparent;
  font-weight: 700; font-size: 14px; cursor: pointer; font-family: inherit;
}
.btn-primary { background: #551465; color: #ffffff; }
.btn-secondary { background: #6c757d; color: #ffffff; }
.btn-success { background: #198754; color: #ffffff; }
.btn-danger { background: #dc3545; color: #ffffff; }
.btn-warning { background: #ffc107; color: #1f2937; }
.btn-outline-primary { background: transparent; color: #551465; border-color: #551465; }
.alert { padding: 10px 14px; border-radius: 10px; font-size: 14px; font-weight: 600; }
.alert-success { background: #d1fae5; color: #065f46; border: 1px solid #6ee7b7; }
.alert-info { background: #e0f2fe; color: #075985; border: 1px solid #7dd3fc; }
.alert-warning { background: #fef3c7; color: #92400e; border: 1px solid #fcd34d; }
.alert-danger { background: #fee2e2; color: #991b1b; border: 1px solid #fca5a5; }
.form-control {
  width: 100%; padding: 9px 12px; border: 1px solid #d1d5db; border-radius: 10px;
  font-family: inherit; font-size: 14px; background: #ffffff;
}
.list-group { list-style: none; padding: 0; margin: 0; border: 1px solid #e5e7eb; border-radius: 10px; overflow: hidden; }
.list-group-item { padding: 10px 12px; border-bottom: 1px solid #e5e7eb; background: #ffffff; font-size: 14px; }
.list-group-item:last-child { border-bottom: 0; }
.navbar { width: 100%; }
.table { width: 100%; border-collapse: collapse; }
.table th, .table td { padding: 8px 10px; border-bottom: 1px solid #e5e7eb; text-align: start; }
"""
}

object PythonSandboxRunner {

    val templates: List<PythonSandboxTemplate> = listOf(
        PythonSandboxTemplate(
            id = "py_welcome",
            titleAr = "ترحيب و f-string",
            code = """
academy = "رواج كود"
track = "Python 3"
lessons = 30
print(f"أهلاً بك في {academy} — مسار {track}!")
print("عدد الدروس المتاحة:", lessons)
""".trimIndent()
        ),
        PythonSandboxTemplate(
            id = "py_loops",
            titleAr = "الحلقات والقوائم",
            code = """
skills = ["Variables", "Lists", "Functions", "OOP"]
print("عدد المهارات:", len(skills))
for skill in skills:
    print(f"- تعلمت: {skill}")
""".trimIndent()
        ),
        PythonSandboxTemplate(
            id = "py_stats",
            titleAr = "حساب الدرجات",
            code = """
scores = [88, 95, 92, 100]
total = sum(scores)
avg = total / len(scores)
print("المجموع:", total)
print("أعلى درجة:", max(scores))
print(f"المعدل العام: {avg}")
""".trimIndent()
        ),
        PythonSandboxTemplate(
            id = "py_range",
            titleAr = "جدول الضرب",
            code = """
number = 5
for i in range(1, 6):
    result = number * i
    print(f"{number} x {i} = {result}")
""".trimIndent()
        ),
        PythonSandboxTemplate(
            id = "py_condition",
            titleAr = "الشروط والتقدير",
            code = """
score = 94
if score >= 90:
    grade = "امتياز"
elif score >= 75:
    grade = "جيد جداً"
else:
    grade = "ناجح"
print(f"درجتك {score} -> التقدير: {grade}")
""".trimIndent()
        )
    )

    fun run(rawCode: String): PythonRunResult {
        val code = rawCode.trim()
        if (code.isBlank()) {
            return PythonRunResult(
                success = false,
                outputLines = emptyList(),
                statusMessageAr = "اكتب كود Python أولاً ثم اضغط تشغيل.",
                executedLocally = false
            )
        }

        // Check balanced parentheses/brackets
        if (!hasBalancedDelimiters(code)) {
            return PythonRunResult(
                success = false,
                outputLines = emptyList(),
                statusMessageAr = "خطأ في الأقواس: تأكد من إغلاق جميع الأقواس () و [] و {} بشكل صحيح.",
                executedLocally = false
            )
        }

        val env = linkedMapOf<String, Any?>()
        val output = mutableListOf<String>()
        val lines = rawCode.lines()

        val executionResult = runCatching {
            executeBlock(lines = lines, startIndex = 0, baseIndent = 0, env = env, output = output)
        }

        if (executionResult.isSuccess && output.isNotEmpty()) {
            return PythonRunResult(
                success = true,
                outputLines = output,
                statusMessageAr = "تم تنفيذ كود Python بنجاح (${output.size} سطر مخرجات) ✓",
                executedLocally = true
            )
        }

        // Fallback to structural validation for advanced Python (async/FastAPI/classes/imports)
        val structural = MultiTrackPracticeSupport.evaluateCode(
            track = DiplomaTrack.PYTHON,
            rawCode = code,
            expectedOutput = ""
        )
        return if (structural.passed) {
            PythonRunResult(
                success = true,
                outputLines = if (output.isNotEmpty()) output else listOf(structural.simulatedOutput),
                statusMessageAr = structural.feedbackAr,
                executedLocally = output.isNotEmpty()
            )
        } else {
            PythonRunResult(
                success = false,
                outputLines = emptyList(),
                statusMessageAr = executionResult.exceptionOrNull()?.message
                    ?: structural.feedbackAr,
                executedLocally = false
            )
        }
    }

    private fun executeBlock(
        lines: List<String>,
        startIndex: Int,
        baseIndent: Int,
        env: MutableMap<String, Any?>,
        output: MutableList<String>,
        maxSteps: Int = 200
    ): Int {
        var i = startIndex
        var steps = 0
        var lastIfMatched = false

        while (i < lines.size && steps < maxSteps) {
            val rawLine = lines[i]
            val trimmed = stripInlineComment(rawLine).trim()
            if (trimmed.isEmpty()) {
                i++
                continue
            }
            val indent = rawLine.takeWhile { it == ' ' || it == '\t' }.length
            if (indent < baseIndent) break
            if (indent > baseIndent) {
                i++
                continue
            }
            steps++

            when {
                trimmed.startsWith("for ") && trimmed.contains(" in ") && trimmed.endsWith(":") -> {
                    val header = trimmed.removePrefix("for ").removeSuffix(":").trim()
                    val varName = header.substringBefore(" in ").trim()
                    val iterableExpr = header.substringAfter(" in ").trim()
                    val iterable = evalIterable(iterableExpr, env)
                    val bodyStart = i + 1
                    val bodyEnd = findBlockEnd(lines, bodyStart, indent)
                    val bodyIndent = firstContentIndent(lines, bodyStart, bodyEnd) ?: (indent + 4)
                    for (item in iterable.take(40)) {
                        env[varName] = item
                        executeBlock(lines, bodyStart, bodyIndent, env, output, maxSteps)
                    }
                    i = bodyEnd
                }
                trimmed.startsWith("if ") && trimmed.endsWith(":") -> {
                    val condExpr = trimmed.removePrefix("if ").removeSuffix(":").trim()
                    val condTrue = evalBoolean(condExpr, env)
                    val bodyStart = i + 1
                    val bodyEnd = findBlockEnd(lines, bodyStart, indent)
                    val bodyIndent = firstContentIndent(lines, bodyStart, bodyEnd) ?: (indent + 4)
                    lastIfMatched = condTrue
                    if (condTrue) {
                        executeBlock(lines, bodyStart, bodyIndent, env, output, maxSteps)
                    }
                    i = bodyEnd
                }
                trimmed.startsWith("elif ") && trimmed.endsWith(":") -> {
                    val bodyStart = i + 1
                    val bodyEnd = findBlockEnd(lines, bodyStart, indent)
                    val bodyIndent = firstContentIndent(lines, bodyStart, bodyEnd) ?: (indent + 4)
                    if (!lastIfMatched) {
                        val condExpr = trimmed.removePrefix("elif ").removeSuffix(":").trim()
                        if (evalBoolean(condExpr, env)) {
                            lastIfMatched = true
                            executeBlock(lines, bodyStart, bodyIndent, env, output, maxSteps)
                        }
                    }
                    i = bodyEnd
                }
                trimmed == "else:" -> {
                    val bodyStart = i + 1
                    val bodyEnd = findBlockEnd(lines, bodyStart, indent)
                    val bodyIndent = firstContentIndent(lines, bodyStart, bodyEnd) ?: (indent + 4)
                    if (!lastIfMatched) {
                        executeBlock(lines, bodyStart, bodyIndent, env, output, maxSteps)
                    }
                    lastIfMatched = false
                    i = bodyEnd
                }
                trimmed.startsWith("print(") && trimmed.endsWith(")") -> {
                    val argsRaw = trimmed.removePrefix("print(").removeSuffix(")")
                    val args = splitTopLevelArgs(argsRaw).map { formatPyValue(evalExpr(it, env)) }
                    output.add(args.joinToString(" "))
                    i++
                }
                isAssignment(trimmed) -> {
                    val eqIdx = findAssignmentEquals(trimmed)
                    val varName = trimmed.substring(0, eqIdx).trim().substringBefore(":").trim()
                    val expr = trimmed.substring(eqIdx + 1).trim()
                    if (varName.matches(Regex("[a-zA-Z_][a-zA-Z0-9_]*"))) {
                        env[varName] = evalExpr(expr, env)
                    }
                    i++
                }
                else -> i++
            }
        }
        return i
    }

    private fun findBlockEnd(lines: List<String>, start: Int, parentIndent: Int): Int {
        var idx = start
        while (idx < lines.size) {
            val trimmed = stripInlineComment(lines[idx]).trim()
            if (trimmed.isNotEmpty()) {
                val ind = lines[idx].takeWhile { it == ' ' || it == '\t' }.length
                if (ind <= parentIndent) break
            }
            idx++
        }
        return idx
    }

    private fun firstContentIndent(lines: List<String>, start: Int, end: Int): Int? {
        for (idx in start until end) {
            val trimmed = stripInlineComment(lines[idx]).trim()
            if (trimmed.isNotEmpty()) {
                return lines[idx].takeWhile { it == ' ' || it == '\t' }.length
            }
        }
        return null
    }

    private fun evalIterable(expr: String, env: Map<String, Any?>): List<Any?> {
        val t = expr.trim()
        if (t.startsWith("range(") && t.endsWith(")")) {
            val args = splitTopLevelArgs(t.removePrefix("range(").removeSuffix(")"))
                .mapNotNull { toNumber(evalExpr(it, env))?.toInt() }
            return when (args.size) {
                1 -> (0 until args[0].coerceAtMost(50)).toList()
                2 -> (args[0] until args[1].coerceAtMost(args[0] + 50)).toList()
                3 -> {
                    val step = args[2].takeIf { it != 0 } ?: 1
                    buildList {
                        var cur = args[0]
                        var count = 0
                        while (count < 50 && ((step > 0 && cur < args[1]) || (step < 0 && cur > args[1]))) {
                            add(cur)
                            cur += step
                            count++
                        }
                    }
                }
                else -> emptyList()
            }
        }
        val value = evalExpr(t, env)
        return when (value) {
            is List<*> -> value
            is String -> value.map { it.toString() }
            else -> emptyList()
        }
    }

    private fun evalBoolean(expr: String, env: Map<String, Any?>): Boolean {
        val t = expr.trim()
        val ops = listOf(">=", "<=", "==", "!=", ">", "<")
        for (op in ops) {
            val idx = findTopLevelOperator(t, op)
            if (idx >= 0) {
                val left = evalExpr(t.substring(0, idx), env)
                val right = evalExpr(t.substring(idx + op.length), env)
                val lNum = toNumber(left)
                val rNum = toNumber(right)
                return if (lNum != null && rNum != null) {
                    when (op) {
                        ">=" -> lNum >= rNum
                        "<=" -> lNum <= rNum
                        "==" -> lNum == rNum
                        "!=" -> lNum != rNum
                        ">" -> lNum > rNum
                        "<" -> lNum < rNum
                        else -> false
                    }
                } else {
                    when (op) {
                        "==" -> formatPyValue(left) == formatPyValue(right)
                        "!=" -> formatPyValue(left) != formatPyValue(right)
                        else -> false
                    }
                }
            }
        }
        val v = evalExpr(t, env)
        return when (v) {
            is Boolean -> v
            is Number -> v.toDouble() != 0.0
            is String -> v.isNotEmpty()
            is Collection<*> -> v.isNotEmpty()
            else -> v != null
        }
    }

    private fun evalExpr(raw: String, env: Map<String, Any?>): Any? {
        val t = raw.trim()
        if (t.isEmpty()) return ""
        if (t == "True") return true
        if (t == "False") return false
        if (t == "None") return null

        // Binary arithmetic (+, -, *, /, //, %, **) checked at top level before single literals/calls
        for (op in listOf("+", "-")) {
            val idx = findLastTopLevelOperator(t, op)
            if (idx > 0) {
                val left = evalExpr(t.substring(0, idx), env)
                val right = evalExpr(t.substring(idx + op.length), env)
                if (op == "+" && (left is String || right is String)) {
                    return formatPyValue(left) + formatPyValue(right)
                }
                val l = toNumber(left)
                val r = toNumber(right)
                if (l != null && r != null) {
                    return normalizeNumber(if (op == "+") l + r else l - r)
                }
            }
        }
        for (op in listOf("//", "*", "/", "%")) {
            val idx = findLastTopLevelOperator(t, op)
            if (idx > 0) {
                val l = toNumber(evalExpr(t.substring(0, idx), env))
                val r = toNumber(evalExpr(t.substring(idx + op.length), env))
                if (l != null && r != null) {
                    return when (op) {
                        "*" -> normalizeNumber(l * r)
                        "/" -> if (r != 0.0) normalizeNumber(l / r) else 0
                        "//" -> if (r != 0.0) (l / r).toInt() else 0
                        "%" -> if (r != 0.0) normalizeNumber(l % r) else 0
                        else -> 0
                    }
                }
            }
        }
        val powIdx = findLastTopLevelOperator(t, "**")
        if (powIdx > 0) {
            val l = toNumber(evalExpr(t.substring(0, powIdx), env))
            val r = toNumber(evalExpr(t.substring(powIdx + 2), env))
            if (l != null && r != null) return normalizeNumber(l.pow(r))
        }

        // Parenthesized expression (...)
        if (t.startsWith("(") && t.endsWith(")")) {
            return evalExpr(t.substring(1, t.length - 1), env)
        }

        // f-string: f"..." or f'...'
        if ((t.startsWith("f\"") && t.endsWith("\"")) || (t.startsWith("f'") && t.endsWith("'"))) {
            val inner = t.substring(2, t.length - 1)
            return Regex("\\{([^{}]+)\\}").replace(inner) { match ->
                formatPyValue(evalExpr(match.groupValues[1], env))
            }
        }

        // Plain string literal
        if ((t.startsWith("\"") && t.endsWith("\"") && !hasUnescapedQuoteInside(t, '"')) ||
            (t.startsWith("'") && t.endsWith("'") && !hasUnescapedQuoteInside(t, '\''))
        ) {
            return t.substring(1, t.length - 1)
        }

        // List literal [...]
        if (t.startsWith("[") && t.endsWith("]")) {
            val inner = t.substring(1, t.length - 1).trim()
            if (inner.isEmpty()) return emptyList<Any?>()
            return splitTopLevelArgs(inner).map { evalExpr(it, env) }
        }

        // Builtin functions: len, sum, max, min, abs, round, int, float, str
        val callMatch = Regex("^([a-zA-Z_][a-zA-Z0-9_]*)\\((.*)\\)$").matchEntire(t)
        if (callMatch != null) {
            val fn = callMatch.groupValues[1]
            val argList = splitTopLevelArgs(callMatch.groupValues[2]).map { evalExpr(it, env) }
            when (fn) {
                "len" -> {
                    val v = argList.firstOrNull()
                    return when (v) {
                        is Collection<*> -> v.size
                        is String -> v.length
                        else -> 0
                    }
                }
                "sum" -> {
                    val nums = (argList.firstOrNull() as? Collection<*>)?.mapNotNull { toNumber(it) }.orEmpty()
                    val total = nums.sum()
                    return normalizeNumber(total)
                }
                "max" -> {
                    val nums = (argList.firstOrNull() as? Collection<*>)?.mapNotNull { toNumber(it) }
                        ?: argList.mapNotNull { toNumber(it) }
                    return nums.maxOrNull()?.let(::normalizeNumber) ?: 0
                }
                "min" -> {
                    val nums = (argList.firstOrNull() as? Collection<*>)?.mapNotNull { toNumber(it) }
                        ?: argList.mapNotNull { toNumber(it) }
                    return nums.minOrNull()?.let(::normalizeNumber) ?: 0
                }
                "abs" -> return toNumber(argList.firstOrNull())?.let { normalizeNumber(kotlin.math.abs(it)) } ?: 0
                "int" -> return toNumber(argList.firstOrNull())?.toInt() ?: 0
                "float" -> return toNumber(argList.firstOrNull()) ?: 0.0
                "str" -> return formatPyValue(argList.firstOrNull())
            }
        }

        // Numeric literal
        t.toIntOrNull()?.let { return it }
        t.toDoubleOrNull()?.let { return it }

        // Variable lookup
        if (t in env) return env[t]

        return t
    }

    private fun toNumber(value: Any?): Double? = when (value) {
        is Int -> value.toDouble()
        is Long -> value.toDouble()
        is Double -> value
        is Float -> value.toDouble()
        is String -> value.trim().toDoubleOrNull()
        else -> null
    }

    private fun normalizeNumber(value: Double): Number {
        return if (value % 1.0 == 0.0 && value in Int.MIN_VALUE.toDouble()..Int.MAX_VALUE.toDouble()) {
            value.toInt()
        } else {
            ((value * 100.0).toInt() / 100.0)
        }
    }

    private fun formatPyValue(value: Any?): String = when (value) {
        null -> "None"
        true -> "True"
        false -> "False"
        is List<*> -> "[${value.joinToString(", ") { formatPyValue(it) }}]"
        else -> value.toString()
    }

    private fun isAssignment(line: String): Boolean = findAssignmentEquals(line) > 0

    private fun findAssignmentEquals(line: String): Int {
        var inSingle = false
        var inDouble = false
        var depth = 0
        for (i in line.indices) {
            val c = line[i]
            when {
                c == '\'' && !inDouble -> inSingle = !inSingle
                c == '"' && !inSingle -> inDouble = !inDouble
                !inSingle && !inDouble -> {
                    when (c) {
                        '(', '[', '{' -> depth++
                        ')', ']', '}' -> depth--
                        '=' -> if (depth == 0) {
                            val prev = line.getOrNull(i - 1)
                            val next = line.getOrNull(i + 1)
                            if (prev !in listOf('=', '!', '<', '>') && next != '=') return i
                        }
                    }
                }
            }
        }
        return -1
    }

    private fun splitTopLevelArgs(raw: String): List<String> {
        val result = mutableListOf<String>()
        val cur = StringBuilder()
        var inSingle = false
        var inDouble = false
        var depth = 0
        for (c in raw) {
            when {
                c == '\'' && !inDouble -> {
                    inSingle = !inSingle
                    cur.append(c)
                }
                c == '"' && !inSingle -> {
                    inDouble = !inDouble
                    cur.append(c)
                }
                !inSingle && !inDouble && c in listOf('(', '[', '{') -> {
                    depth++
                    cur.append(c)
                }
                !inSingle && !inDouble && c in listOf(')', ']', '}') -> {
                    depth--
                    cur.append(c)
                }
                !inSingle && !inDouble && depth == 0 && c == ',' -> {
                    result.add(cur.toString().trim())
                    cur.clear()
                }
                else -> cur.append(c)
            }
        }
        val tail = cur.toString().trim()
        if (tail.isNotEmpty()) result.add(tail)
        return result
    }

    private fun findTopLevelOperator(expr: String, op: String): Int {
        var inSingle = false
        var inDouble = false
        var depth = 0
        for (i in 0..(expr.length - op.length)) {
            val c = expr[i]
            when {
                c == '\'' && !inDouble -> inSingle = !inSingle
                c == '"' && !inSingle -> inDouble = !inDouble
                !inSingle && !inDouble -> {
                    when (c) {
                        '(', '[', '{' -> depth++
                        ')', ']', '}' -> depth--
                    }
                    if (depth == 0 && expr.startsWith(op, i)) return i
                }
            }
        }
        return -1
    }

    private fun findLastTopLevelOperator(expr: String, op: String): Int {
        var inSingle = false
        var inDouble = false
        var depth = 0
        var lastIdx = -1
        for (i in 0..(expr.length - op.length)) {
            val c = expr[i]
            when {
                c == '\'' && !inDouble -> inSingle = !inSingle
                c == '"' && !inSingle -> inDouble = !inDouble
                !inSingle && !inDouble -> {
                    when (c) {
                        '(', '[', '{' -> depth++
                        ')', ']', '}' -> depth--
                    }
                    if (depth == 0 && expr.startsWith(op, i)) {
                        if (op == "*" && (expr.getOrNull(i - 1) == '*' || expr.getOrNull(i + 1) == '*')) continue
                        if (op == "/" && (expr.getOrNull(i - 1) == '/' || expr.getOrNull(i + 1) == '/')) continue
                        lastIdx = i
                    }
                }
            }
        }
        return lastIdx
    }

    private fun hasUnescapedQuoteInside(text: String, quote: Char): Boolean {
        for (i in 1 until text.length - 1) {
            if (text[i] == quote && text.getOrNull(i - 1) != '\\') return true
        }
        return false
    }

    private fun stripInlineComment(line: String): String {
        var inSingle = false
        var inDouble = false
        for (i in line.indices) {
            val c = line[i]
            when {
                c == '\'' && !inDouble -> inSingle = !inSingle
                c == '"' && !inSingle -> inDouble = !inDouble
                c == '#' && !inSingle && !inDouble -> return line.substring(0, i)
            }
        }
        return line
    }

    private fun hasBalancedDelimiters(code: String): Boolean {
        val stack = ArrayDeque<Char>()
        var inSingle = false
        var inDouble = false
        for (c in code) {
            when {
                c == '\'' && !inDouble -> inSingle = !inSingle
                c == '"' && !inSingle -> inDouble = !inDouble
                !inSingle && !inDouble -> when (c) {
                    '(', '[', '{' -> stack.addLast(c)
                    ')' -> if (stack.removeLastOrNull() != '(') return false
                    ']' -> if (stack.removeLastOrNull() != '[') return false
                    '}' -> if (stack.removeLastOrNull() != '{') return false
                }
            }
        }
        return stack.isEmpty()
    }
}
