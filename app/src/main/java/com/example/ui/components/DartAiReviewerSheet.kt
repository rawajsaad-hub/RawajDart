package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.student.DartAiMode
import com.example.ui.student.DartAiUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DartAiReviewerSheet(
    initialCode: String,
    contextTitle: String,
    uiState: DartAiUiState,
    onAnalyze: (code: String, mode: DartAiMode, question: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboard = LocalClipboardManager.current

    var selectedMode by rememberSaveable { mutableStateOf(DartAiMode.DEBUG) }
    var codeInput by rememberSaveable(initialCode) { mutableStateOf(initialCode) }
    var customQuestion by rememberSaveable { mutableStateOf("") }
    var copiedResponse by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "مساعد Rawaj الذكي لمراجعة Dart",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = contextTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_ai_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "إغلاق"
                    )
                }
            }

            // Mode Selection Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DartAiMode.entries.forEach { mode ->
                    val selected = selectedMode == mode
                    val icon = when (mode) {
                        DartAiMode.DEBUG -> Icons.Default.BugReport
                        DartAiMode.EXPLAIN -> Icons.Default.MenuBook
                        DartAiMode.OPTIMIZE -> Icons.Default.TipsAndUpdates
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { selectedMode = mode },
                        label = { Text(mode.labelAr, style = MaterialTheme.typography.labelMedium) },
                        leadingIcon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("ai_mode_${mode.name.lowercase()}")
                    )
                }
            }

            // Editable Dart Code Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "كود Dart المراد مراجعته",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (codeInput != initialCode) {
                        TextButton(
                            onClick = { codeInput = initialCode },
                            modifier = Modifier.testTag("ai_restore_code_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("استعادة", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    if (codeInput.isNotBlank()) {
                        TextButton(
                            onClick = { codeInput = "" },
                            modifier = Modifier.testTag("ai_clear_code_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("مسح", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // LTR Code TextField
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_code_input_field"),
                    placeholder = {
                        Text(
                            text = "void main() {\n  print('Hello Rawaj Dart');\n}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp
                        )
                    },
                    textStyle = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    ),
                    minLines = 4,
                    maxLines = 10,
                    shape = RoundedCornerShape(14.dp)
                )
            }

            // Optional Student Question
            OutlinedTextField(
                value = customQuestion,
                onValueChange = { customQuestion = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_custom_question_field"),
                label = { Text("سؤال إضافي للمساعد (اختياري)") },
                placeholder = { Text("مثال: لماذا يظهر خطأ null safety هنا؟") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            // Analyze Button
            Button(
                onClick = {
                    copiedResponse = false
                    onAnalyze(codeInput, selectedMode, customQuestion)
                },
                enabled = uiState !is DartAiUiState.Loading && codeInput.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("run_ai_code_review_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (uiState is DartAiUiState.Loading) "جارٍ التحليل..." else "تحليل الكود الآن",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            // AI Output Area
            when (uiState) {
                DartAiUiState.Idle -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ) {
                        Text(
                            text = "يمكنك تعديل الكود أعلاه أو لصق حلك الخاص، ثم اختيار وضع المراجعة للحصول على شرح أو تصحيح فوري.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                DartAiUiState.Loading -> {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = "جارٍ مراجعة الكود بالذكاء الاصطناعي...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                is DartAiUiState.Streaming, is DartAiUiState.Success -> {
                    val isStreaming = uiState is DartAiUiState.Streaming
                    val responseText = when (uiState) {
                        is DartAiUiState.Streaming -> uiState.text
                        is DartAiUiState.Success -> uiState.text
                        else -> ""
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isStreaming) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            else RawajSuccess.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.testTag("ai_response_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(
                                    text = if (isStreaming) "جارٍ كتابة المراجعة..." else "اكتملت المراجعة",
                                    containerColor = if (isStreaming) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        RawajSuccessContainer
                                    },
                                    contentColor = if (isStreaming) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        RawajSuccess
                                    }
                                )

                                if (!isStreaming) {
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(responseText))
                                            copiedResponse = true
                                        },
                                        modifier = Modifier.testTag("copy_ai_response_button")
                                    ) {
                                        Icon(
                                            imageVector = if (copiedResponse) Icons.Default.Check else Icons.Default.ContentCopy,
                                            contentDescription = "نسخ المراجعة",
                                            tint = if (copiedResponse) RawajSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            if (isStreaming) {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            }

                            SelectionContainer {
                                Text(
                                    text = responseText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                is DartAiUiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.testTag("ai_error_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = uiState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
