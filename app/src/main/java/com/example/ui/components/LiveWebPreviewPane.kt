package com.example.ui.components

import android.annotation.SuppressLint
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.curriculum.WebPreviewSandboxEngine
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajSuccess
import java.io.ByteArrayInputStream

data class PreviewConsoleEntry(
    val message: String,
    val isError: Boolean
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LiveWebPreviewPane(
    htmlDocument: String,
    refreshNonce: Int,
    consoleLogs: List<PreviewConsoleEntry>,
    onConsoleMessage: (PreviewConsoleEntry) -> Unit,
    onClearConsole: () -> Unit,
    onForceRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    previewHeight: Dp = 320.dp
) {
    var phoneViewportMode by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_web_preview_pane"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Browser Chrome Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                    Box(Modifier.size(9.dp).clip(CircleShape).background(RawajGold))
                    Box(Modifier.size(9.dp).clip(CircleShape).background(RawajSuccess))
                    Text(
                        text = "معاينة فورية آمنة • preview.rawajcode.local",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { phoneViewportMode = !phoneViewportMode },
                        modifier = Modifier.testTag("preview_viewport_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (phoneViewportMode) Icons.Default.Devices else Icons.Default.PhoneAndroid,
                            contentDescription = if (phoneViewportMode) "عرض كامل" else "عرض مقاس الجوال",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onForceRefresh,
                        modifier = Modifier.testTag("preview_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "تحديث المعاينة",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Sandboxed WebView Surface
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE5E7EB).copy(alpha = if (phoneViewportMode) 0.65f else 0f))
                    .padding(if (phoneViewportMode) 10.dp else 0.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                val frameMod = if (phoneViewportMode) {
                    Modifier
                        .widthIn(max = 360.dp)
                        .fillMaxWidth()
                        .height(previewHeight)
                        .clip(RoundedCornerShape(14.dp))
                } else {
                    Modifier
                        .fillMaxWidth()
                        .height(previewHeight)
                }

                AndroidView(
                    modifier = frameMod.testTag("sandboxed_preview_webview"),
                    factory = { context ->
                        WebView(context).apply {
                            settings.apply {
                                javaScriptEnabled = true
                                allowFileAccess = false
                                allowContentAccess = false
                                domStorageEnabled = false
                                databaseEnabled = false
                                setGeolocationEnabled(false)
                                javaScriptCanOpenWindowsAutomatically = false
                                setSupportMultipleWindows(false)
                                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                cacheMode = WebSettings.LOAD_NO_CACHE
                                loadWithOverviewMode = true
                                useWideViewPort = true
                            }
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val target = request?.url?.toString()
                                    return !WebPreviewSandboxEngine.isAllowedPreviewUrl(target)
                                }

                                override fun shouldInterceptRequest(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): WebResourceResponse? {
                                    val url = request?.url?.toString()
                                    if (WebPreviewSandboxEngine.isAllowedPreviewUrl(url)) {
                                        return null
                                    }
                                    return WebResourceResponse(
                                        "text/plain",
                                        "UTF-8",
                                        204,
                                        "Blocked in offline sandbox",
                                        emptyMap(),
                                        ByteArrayInputStream(ByteArray(0))
                                    )
                                }
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                                    val msg = consoleMessage?.message()?.trim().orEmpty()
                                    if (msg.isNotEmpty()) {
                                        val isErr = consoleMessage?.messageLevel() == ConsoleMessage.MessageLevel.ERROR
                                        onConsoleMessage(PreviewConsoleEntry(message = msg, isError = isErr))
                                    }
                                    return true
                                }
                            }
                            tag = ""
                        }
                    },
                    update = { webView ->
                        val signature = "$refreshNonce|$htmlDocument"
                        if (webView.tag != signature) {
                            webView.tag = signature
                            webView.loadDataWithBaseURL(
                                WebPreviewSandboxEngine.SANDBOX_BASE_URL,
                                htmlDocument,
                                "text/html",
                                "UTF-8",
                                null
                            )
                        }
                    },
                    onRelease = { webView ->
                        webView.stopLoading()
                        webView.destroy()
                    }
                )
            }

            // Live JavaScript Console Output Strip
            Surface(
                color = Color(0xFF16111F),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Terminal,
                                contentDescription = null,
                                tint = RawajGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "وحدة تحكم JS (${consoleLogs.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (consoleLogs.isNotEmpty()) {
                            IconButton(
                                onClick = onClearConsole,
                                modifier = Modifier.testTag("preview_clear_console_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteSweep,
                                    contentDescription = "مسح المخرجات",
                                    tint = Color.White.copy(alpha = 0.72f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    if (consoleLogs.isEmpty()) {
                        Text(
                            text = "ستظهر مخرجات console.log() وأي أخطاء JavaScript هنا تلقائياً.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.55f)
                        )
                    } else {
                        consoleLogs.takeLast(6).forEach { entry ->
                            Text(
                                text = "> ${entry.message}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = if (entry.isError) RawajError else Color(0xFF86EFAC)
                            )
                        }
                    }
                }
            }
        }
    }
}
