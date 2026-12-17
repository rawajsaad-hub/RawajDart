package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RawajCodeBg
import com.example.ui.theme.RawajCodeBorder
import com.example.ui.theme.RawajCodeComment
import com.example.ui.theme.RawajCodeKeyword
import com.example.ui.theme.RawajCodeNumber
import com.example.ui.theme.RawajCodeString
import com.example.ui.theme.RawajCodeType
import com.example.ui.theme.RawajCyanBright

@Composable
fun DartCodeLab(
    code: String,
    expectedOutput: String? = null,
    onAskAi: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    var showOutput by remember(code) { mutableStateOf(false) }

    val highlighted = remember(code) { highlightDartSyntax(code) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = RawajCodeBg,
        border = BorderStroke(1.dp, RawajCodeBorder)
    ) {
        Column {
            // Top IDE bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF231331))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(Color(0xFFFF5F56), CircleShape)
                    )
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(Color(0xFFFFBD2E), CircleShape)
                    )
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(Color(0xFF27C93F), CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "main.dart",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = Color(0xFFD6C2E8)
                        )
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(code))
                            copied = true
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("copy_code_button")
                    ) {
                        Icon(
                            imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = "نسخ الكود",
                            tint = if (copied) Color(0xFF4ADE80) else Color(0xFFD6C2E8),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    if (!expectedOutput.isNullOrBlank()) {
                        Spacer(Modifier.width(6.dp))
                        FilledTonalButton(
                            onClick = { showOutput = !showOutput },
                            modifier = Modifier.testTag("run_dart_code_button"),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = RawajCyanBright.copy(alpha = 0.18f),
                                contentColor = RawajCyanBright
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (showOutput) "إخفاء المخرجات" else "تشغيل",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            // LTR Code Display
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    Text(
                        text = highlighted,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = Color(0xFFF3E8FF)
                    )
                }
            }

            // Console Output Panel
            if (!expectedOutput.isNullOrBlank()) {
                AnimatedVisibility(
                    visible = showOutput,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F0816))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Terminal,
                                contentDescription = null,
                                tint = RawajCyanBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "مخرجات التشغيل (Console Output)",
                                style = MaterialTheme.typography.labelMedium,
                                color = RawajCyanBright
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = expectedOutput,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = Color(0xFF86EFAC)
                        )
                    }
                }
            }

            if (onAskAi != null) {
                HorizontalDivider(color = RawajCodeBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .background(Color(0xFF231331))
                        .clickable(onClick = onAskAi)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("ask_ai_code_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFE58CFF),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "مراجعة وفهم الكود بالمساعد الذكي AI",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFF3E8FF)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "فتح المساعد الذكي",
                        tint = Color(0xFFD6C2E8),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private val dartKeywords = setOf(
    "void", "var", "final", "const", "class", "extends", "implements", "with",
    "mixin", "abstract", "async", "await", "yield", "return", "if", "else",
    "switch", "for", "in", "while", "try", "catch", "on", "finally", "throw",
    "required", "factory", "super", "this", "late", "true", "false", "null", "print"
)

private val dartTypes = setOf(
    "int", "double", "String", "bool", "num", "List", "Map", "Set",
    "Future", "Stream", "Exception", "Duration", "dynamic", "Object"
)

private fun highlightDartSyntax(code: String): AnnotatedString = buildAnnotatedString {
    append(code)

    // Comments
    Regex("//[^\\n]*").findAll(code).forEach { match ->
        addStyle(SpanStyle(color = RawajCodeComment), match.range.first, match.range.last + 1)
    }

    // Strings
    Regex("'[^']*'|\"[^\"]*\"").findAll(code).forEach { match ->
        addStyle(SpanStyle(color = RawajCodeString), match.range.first, match.range.last + 1)
    }

    // Numbers
    Regex("\\b\\d+(\\.\\d+)?\\b").findAll(code).forEach { match ->
        addStyle(SpanStyle(color = RawajCodeNumber), match.range.first, match.range.last + 1)
    }

    // Words (Keywords & Types)
    Regex("\\b[A-Za-z_][A-Za-z0-9_]*\\b").findAll(code).forEach { match ->
        val word = match.value
        when {
            word in dartKeywords -> addStyle(
                SpanStyle(color = RawajCodeKeyword, fontWeight = FontWeight.SemiBold),
                match.range.first,
                match.range.last + 1
            )
            word in dartTypes -> addStyle(
                SpanStyle(color = RawajCodeType),
                match.range.first,
                match.range.last + 1
            )
        }
    }
}
