package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.CodeEvaluationResult
import com.example.ui.student.PracticeGradeUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RawajCodeBg
import com.example.ui.theme.RawajCodeString
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajErrorContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer

val DefaultDartQuickTokens = listOf(
    "void main() {\n  \n}",
    "print('');",
    "final ",
    "const ",
    "String ",
    "int ",
    " => ",
    " ?? ",
    "class ",
    "async ",
    "await ",
    ";"
)

@Composable
fun DartCodePracticeEditor(
    taskPromptAr: String,
    hintAr: String,
    starterCode: String,
    codeValue: TextFieldValue,
    onCodeValueChange: (TextFieldValue) -> Unit,
    showHint: Boolean,
    onToggleHint: () -> Unit,
    onResetCode: () -> Unit,
    localEvalResult: CodeEvaluationResult?,
    practiceGradeState: PracticeGradeUiState,
    primaryButtonLabel: String,
    onCheckLocal: () -> Unit,
    onGradeWithAi: () -> Unit,
    isTaskPassed: Boolean,
    testTagPrefix: String,
    modifier: Modifier = Modifier,
    savedStatusLabel: String? = null,
    trainerFeedbackNote: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        ) {
            Text(
                text = taskPromptAr,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            )
        }

        if (!savedStatusLabel.isNullOrBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.testTag("${testTagPrefix}_saved_status")
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (isTaskPassed) RawajSuccess else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = savedStatusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isTaskPassed) RawajSuccess else MaterialTheme.colorScheme.primary
                )
            }
        }

        if (!trainerFeedbackNote.isNullOrBlank()) {
            TrainerFeedbackNoteBanner(
                note = trainerFeedbackNote,
                testTag = "${testTagPrefix}_trainer_feedback"
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onToggleHint,
                modifier = Modifier.testTag("${testTagPrefix}_toggle_hint_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = RawajGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(if (showHint) "إخفاء التلميح" else "تلميح الحل")
            }

            TextButton(
                onClick = onResetCode,
                modifier = Modifier.testTag("${testTagPrefix}_reset_code_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text("إعادة القالب")
            }
        }

        AnimatedVisibility(visible = showHint) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = RawajGoldContainer.copy(alpha = 0.65f)
            ) {
                Text(
                    text = hintAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(DefaultDartQuickTokens) { idx, token ->
                SuggestionChip(
                    onClick = {
                        val text = codeValue.text
                        val start = codeValue.selection.start.coerceIn(0, text.length)
                        val end = codeValue.selection.end.coerceIn(0, text.length)
                        val minIdx = minOf(start, end)
                        val maxIdx = maxOf(start, end)
                        val updated = text.substring(0, minIdx) + token + text.substring(maxIdx)
                        onCodeValueChange(
                            TextFieldValue(
                                text = updated,
                                selection = TextRange(minIdx + token.length)
                            )
                        )
                    },
                    label = {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = token.trim(),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp
                            )
                        }
                    },
                    modifier = Modifier.testTag("${testTagPrefix}_token_chip_$idx")
                )
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(
                value = codeValue,
                onValueChange = onCodeValueChange,
                label = { Text("main.dart — اكتب كود Dart هنا") },
                textStyle = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                ),
                minLines = 6,
                maxLines = 14,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${testTagPrefix}_code_editor")
            )
        }

        when (practiceGradeState) {
            PracticeGradeUiState.Evaluating -> {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(
                            text = "جاري تحليل وفحص الكود عبر المساعد الذكي AI...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            is PracticeGradeUiState.Result -> {
                CodePracticeFeedbackBanner(
                    passed = practiceGradeState.passed,
                    feedbackAr = practiceGradeState.feedbackAr,
                    simulatedOutput = practiceGradeState.simulatedOutput
                )
            }
            is PracticeGradeUiState.Error -> {
                CodePracticeFeedbackBanner(
                    passed = false,
                    feedbackAr = practiceGradeState.message,
                    simulatedOutput = ""
                )
            }
            PracticeGradeUiState.Idle -> {
                localEvalResult?.let { res ->
                    CodePracticeFeedbackBanner(
                        passed = res.passed,
                        feedbackAr = res.feedbackAr,
                        simulatedOutput = res.simulatedOutput
                    )
                }
            }
        }

        Button(
            onClick = onCheckLocal,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("${testTagPrefix}_check_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isTaskPassed) RawajSuccess else MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = primaryButtonLabel,
                style = MaterialTheme.typography.labelLarge
            )
        }

        OutlinedButton(
            onClick = onGradeWithAi,
            enabled = practiceGradeState !is PracticeGradeUiState.Evaluating,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("${testTagPrefix}_ai_grade_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text("تقييم وتصحيح الكود بالمساعد الذكي AI")
        }
    }
}

@Composable
fun CodePracticeFeedbackBanner(
    passed: Boolean,
    feedbackAr: String,
    simulatedOutput: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("practice_feedback_banner"),
        shape = RoundedCornerShape(14.dp),
        color = if (passed) RawajSuccessContainer else RawajErrorContainer,
        border = BorderStroke(
            width = 1.dp,
            color = (if (passed) RawajSuccess else RawajError).copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (passed) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                    contentDescription = if (passed) "الكود صحيح" else "ملاحظات على الكود",
                    tint = if (passed) RawajSuccess else RawajError,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = feedbackAr,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (passed) RawajSuccess else RawajError,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
            }

            if (simulatedOutput.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RawajCodeBg
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Terminal,
                                contentDescription = null,
                                tint = RawajCodeString,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "مخرجات التشغيل المتوقعة:",
                                style = MaterialTheme.typography.labelSmall,
                                color = RawajCodeString
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = simulatedOutput,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    lineHeight = 18.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrainerFeedbackNoteBanner(
    note: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = RawajGoldContainer.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, RawajGold.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.RateReview,
                contentDescription = "ملاحظة المدرب",
                tint = RawajGold,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "ملاحظة المدرب / الإدارة على كودك:",
                    style = MaterialTheme.typography.labelMedium,
                    color = RawajGold,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
