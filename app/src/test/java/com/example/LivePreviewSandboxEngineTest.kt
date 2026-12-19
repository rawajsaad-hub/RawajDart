package com.example

import com.example.data.curriculum.PythonSandboxRunner
import com.example.data.curriculum.WebPreviewSandboxEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LivePreviewSandboxEngineTest {

    @Test
    fun webPreviewAllowsOnlyLocalSandboxUrls() {
        assertTrue(WebPreviewSandboxEngine.isAllowedPreviewUrl("about:blank"))
        assertTrue(WebPreviewSandboxEngine.isAllowedPreviewUrl("https://preview.rawajcode.local/"))
        assertTrue(WebPreviewSandboxEngine.isAllowedPreviewUrl("https://preview.rawajcode.local/index.html"))

        assertFalse(WebPreviewSandboxEngine.isAllowedPreviewUrl("https://example.com"))
        assertFalse(WebPreviewSandboxEngine.isAllowedPreviewUrl("file:///etc/hosts"))
        assertFalse(WebPreviewSandboxEngine.isAllowedPreviewUrl("content://com.example.provider/data"))
        assertFalse(WebPreviewSandboxEngine.isAllowedPreviewUrl("javascript:alert(1)"))
        assertFalse(WebPreviewSandboxEngine.isAllowedPreviewUrl(""))
        assertFalse(WebPreviewSandboxEngine.isAllowedPreviewUrl(null))
    }

    @Test
    fun webPreviewSanitizesUnsafeTagsAndBundlesOfflineBootstrapAndCsp() {
        val doc = WebPreviewSandboxEngine.buildSandboxedDocument(
            html = """
                <base href="https://evil.example/">
                <meta http-equiv="refresh" content="0;url=https://evil.example">
                <script src="https://evil.example/a.js"></script>
                <div class="card p-3">مرحباً</div>
            """.trimIndent(),
            css = "body { color: red; } </style><script>alert(1)</script>",
            js = "console.log('ok'); </script>",
            includeBootstrap5 = true,
            rtl = true
        )

        assertFalse(doc.contains("<base", ignoreCase = true))
        assertFalse(doc.contains("http-equiv=\"refresh\"", ignoreCase = true))
        assertFalse(doc.contains("https://evil.example/a.js", ignoreCase = true))
        assertTrue(doc.contains("Content-Security-Policy"))
        assertTrue(doc.contains("dir=\"rtl\""))
        assertTrue(doc.contains(".card {"))
        assertTrue(doc.contains("مرحباً"))
    }

    @Test
    fun allPythonStarterTemplatesRunLocallyWithRealOutputs() {
        assertEquals(5, PythonSandboxRunner.templates.size)
        PythonSandboxRunner.templates.forEach { tpl ->
            val result = PythonSandboxRunner.run(tpl.code)
            assertTrue("Template ${tpl.id} should succeed", result.success)
            assertTrue("Template ${tpl.id} should execute locally", result.executedLocally)
            assertTrue("Template ${tpl.id} should print lines", result.outputLines.isNotEmpty())
        }
    }

    @Test
    fun pythonRunnerComputesLoopsConditionsAndFStringsAccurately() {
        val code = """
            scores = [80, 90, 100]
            avg = sum(scores) / len(scores)
            if avg >= 90:
                print(f"ممتاز: {avg}")
            else:
                print("جيد")
            for n in range(1, 4):
                print(n * 2)
        """.trimIndent()

        val result = PythonSandboxRunner.run(code)
        assertTrue(result.success)
        assertTrue(result.executedLocally)
        assertEquals(listOf("ممتاز: 90", "2", "4", "6"), result.outputLines)
    }

    @Test
    fun pythonRunnerRejectsUnbalancedBrackets() {
        val result = PythonSandboxRunner.run("print('hello'")
        assertFalse(result.success)
        assertTrue(result.statusMessageAr.contains("الأقواس"))
    }
}
