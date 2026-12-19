package com.example.ui.student

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.InterviewLevel
import com.example.data.curriculum.MockInterviewFocus
import com.example.data.curriculum.MockInterviewMessage
import com.example.data.curriculum.MockInterviewReport
import com.example.ui.components.StatusBadge
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajErrorContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajPlum
import com.example.ui.theme.RawajPlumDeep
import com.example.ui.theme.RawajPlumVibrant
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import com.example.ui.theme.RawajWarning
import com.example.ui.theme.RawajWarningContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun InterviewMockTab(
    mockState: MockInterviewUiState,
    onSelectLevel: (InterviewLevel) -> Unit,
    onSelectFocus: (MockInterviewFocus) -> Unit,
    onStartMock: () -> Unit,
    onSendReply: (String) -> Unit,
    onFinishMock: () -> Unit,
    onResetMock: () -> Unit
) {
    when (val phase = mockState.phase) {
        is MockSessionPhase.Setup -> {
            MockInterviewSetupView(
                state = mockState,
                onSelectLevel = onSelectLevel,
                onSelectFocus = onSelectFocus,
                onStartMock = onStartMock
            )
        }
        is MockSessionPhase.Active -> {
            MockInterviewActiveChatView(
                state = mockState,
                onSendReply = onSendReply,
                onFinishMock = onFinishMock,
                onResetMock = onResetMock
            )
        }
        is MockSessionPhase.FinishingReport -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "جارٍ إعداد تقرير الجاهزية الوظيفية...",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "يحلل المُقابِل الذكي إجاباتك ويستخرج نقاط القوة وخطة التطوير العملية.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        is MockSessionPhase.Finished -> {
            MockInterviewReportView(
                report = phase.report,
                level = mockState.level,
                focus = mockState.focus,
                onStartNew = onResetMock
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MockInterviewSetupView(
    state: MockInterviewUiState,
    onSelectLevel: (InterviewLevel) -> Unit,
    onSelectFocus: (MockInterviewFocus) -> Unit,
    onStartMock: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mock_interview_setup_view"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(RawajPlumDeep, RawajPlum, RawajPlumVibrant)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatusBadge(
                            text = "محاكاة مقابلة حقيقية بالذكاء الاصطناعي",
                            containerColor = Color.White.copy(alpha = 0.16f),
                            contentColor = Color.White,
                            icon = Icons.Default.Psychology
                        )
                        Text(
                            text = "مقابلة عمل تقنية تفاعلية",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "يتقمص الذكاء الاصطناعي دور قائد فريق هندسي (Tech Lead) ليطرح عليك أسئلة متدرجة في المسار الذي تختاره (Dart، Flutter، Python، Kotlin، والويب) ثم يصدر تقريراً شاملاً لجاهزيتك الوظيفية.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.90f)
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "1. اختر مستوى الوظيفة المستهدف",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InterviewLevel.entries.forEach { level ->
                            FilterChip(
                                selected = state.level == level,
                                onClick = { onSelectLevel(level) },
                                label = { Text(level.labelAr) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("mock_level_${level.id}")
                            )
                        }
                    }
                    Text(
                        text = state.level.subtitleAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "2. اختر محور المقابلة",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MockInterviewFocus.entries.forEach { focus ->
                            FilterChip(
                                selected = state.focus == focus,
                                onClick = { onSelectFocus(focus) },
                                label = { Text(focus.labelAr) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("mock_focus_${focus.id}")
                            )
                        }
                    }
                }
            }
        }

        if (!state.errorMessage.isNullOrBlank()) {
            item {
                InterviewErrorBanner(message = state.errorMessage)
            }
        }

        item {
            Button(
                onClick = onStartMock,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("start_mock_interview_button")
            ) {
                Icon(
                    imageVector = Icons.Default.RocketLaunch,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "ابدأ المقابلة التفاعلية الآن",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MockInterviewActiveChatView(
    state: MockInterviewUiState,
    onSendReply: (String) -> Unit,
    onFinishMock: () -> Unit,
    onResetMock: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(state.messages.size, state.messages.lastOrNull()?.text?.length) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .testTag("mock_interview_active_chat")
    ) {
        // Active session status bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${state.level.labelAr} • ${state.focus.labelAr}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "إجاباتك حتى الآن: ${state.candidateTurnsCount} • أجب بوضوح ثم أنهِ للتقييم",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onFinishMock,
                    enabled = !state.isInterviewerTyping && state.candidateTurnsCount > 0,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("finish_mock_interview_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Flag,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("إنهاء وتقييم")
                }
            }
        }

        AnimatedVisibility(visible = !state.errorMessage.isNullOrBlank()) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                InterviewErrorBanner(message = state.errorMessage.orEmpty())
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.messages, key = { it.id }) { msg ->
                MockChatBubble(message = msg)
            }
            if (state.isInterviewerTyping && state.messages.none { it.isStreaming }) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "المُقابِل الذكي يجهّز السؤال...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Composer
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onResetMock,
                    modifier = Modifier.testTag("reset_mock_session_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "إعادة بدء المقابلة",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("اكتب إجابتك التقنية هنا...") },
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mock_interview_reply_input")
                )
                IconButton(
                    onClick = {
                        val textToSend = inputText.trim()
                        if (textToSend.isNotEmpty()) {
                            inputText = ""
                            onSendReply(textToSend)
                        }
                    },
                    enabled = inputText.isNotBlank() && !state.isInterviewerTyping,
                    modifier = Modifier.testTag("mock_interview_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "إرسال الإجابة",
                        tint = if (inputText.isNotBlank() && !state.isInterviewerTyping) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MockChatBubble(message: MockInterviewMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isInterviewer) Arrangement.Start else Arrangement.End
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isInterviewer) 4.dp else 18.dp,
                bottomEnd = if (message.isInterviewer) 18.dp else 4.dp
            ),
            color = if (message.isInterviewer) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.primary
            },
            border = if (message.isInterviewer) {
                BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.20f))
            } else {
                null
            },
            modifier = Modifier.widthIn(max = 340.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (message.isInterviewer) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = if (message.isInterviewer) "المُقابِل التقني (Tech Lead)" else "إجابتك",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (message.isInterviewer) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            Color.White.copy(alpha = 0.85f)
                        }
                    )
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (message.isInterviewer) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        Color.White
                    }
                )
            }
        }
    }
}

@Composable
private fun MockInterviewReportView(
    report: MockInterviewReport,
    level: InterviewLevel,
    focus: MockInterviewFocus,
    onStartNew: () -> Unit
) {
    val scoreColor = when {
        report.overallScore >= 80 -> RawajSuccess
        report.overallScore >= 60 -> RawajGold
        else -> RawajWarning
    }
    val scoreContainer = when {
        report.overallScore >= 80 -> RawajSuccessContainer
        report.overallScore >= 60 -> RawajGoldContainer
        else -> RawajWarningContainer
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mock_interview_report_view"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, scoreColor.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            text = report.readinessLabelAr,
                            containerColor = scoreContainer,
                            contentColor = scoreColor,
                            icon = Icons.Default.AutoAwesome
                        )
                        Text(
                            text = "${report.overallScore}%",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = scoreColor
                        )
                    }
                    LinearProgressIndicator(
                        progress = { report.overallScore / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = scoreColor
                    )
                    Text(
                        text = "${level.labelAr} • ${focus.labelAr}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = report.summaryAr,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (report.strongAreasAr.isNotEmpty()) {
            item {
                ReportBulletsCard(
                    title = "نقاط القوة التي برزت في إجاباتك",
                    bullets = report.strongAreasAr,
                    accentColor = RawajSuccess,
                    icon = Icons.Default.CheckCircle
                )
            }
        }

        if (report.improvementAreasAr.isNotEmpty()) {
            item {
                ReportBulletsCard(
                    title = "محاور تحتاج إلى تعميق قبل المقابلة الحقيقية",
                    bullets = report.improvementAreasAr,
                    accentColor = RawajWarning,
                    icon = Icons.Default.WarningAmber
                )
            }
        }

        if (report.actionPlanAr.isNotEmpty()) {
            item {
                ReportBulletsCard(
                    title = "خطة التحضير المقترحة",
                    bullets = report.actionPlanAr,
                    accentColor = RawajCyan,
                    icon = Icons.Default.TipsAndUpdates
                )
            }
        }

        item {
            Button(
                onClick = onStartNew,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("start_new_mock_after_report_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("بدء مقابلة تجريبية جديدة")
            }
        }
    }
}

@Composable
private fun ReportBulletsCard(
    title: String,
    bullets: List<String>,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.30f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }
            bullets.forEach { bullet ->
                Text(
                    text = "• $bullet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
internal fun InterviewErrorBanner(message: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = RawajErrorContainer,
        border = BorderStroke(1.dp, RawajError.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.WarningAmber,
                contentDescription = null,
                tint = RawajError,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = RawajError
            )
        }
    }
}
