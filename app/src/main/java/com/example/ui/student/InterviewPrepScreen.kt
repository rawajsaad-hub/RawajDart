package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.InterviewAnswerEvaluation
import com.example.data.curriculum.InterviewCategory
import com.example.data.curriculum.InterviewLevel
import com.example.data.curriculum.InterviewQuestion
import com.example.data.curriculum.InterviewQuestionBank
import com.example.data.local.InterviewProgressSnapshot
import com.example.ui.components.DartCodeLab
import com.example.ui.components.StatusBadge
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajPlum
import com.example.ui.theme.RawajPlumDeep
import com.example.ui.theme.RawajPlumVibrant
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import com.example.ui.theme.RawajWarning
import com.example.ui.theme.RawajWarningContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterviewPrepScreen(
    progress: InterviewProgressSnapshot,
    initialQuestionId: String? = null,
    onToggleMastered: (String) -> Unit,
    onRecordAiScore: (questionId: String, scoreOutOf10: Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val interviewViewModel: InterviewPrepViewModel = viewModel()
    val answerEvalState by interviewViewModel.answerEvalState.collectAsStateWithLifecycle()
    val mockState by interviewViewModel.mockState.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Question Bank, 1 = AI Mock Interview
    var selectedTrack by remember { mutableStateOf<DiplomaTrack?>(null) }
    var selectedLevel by remember { mutableStateOf<InterviewLevel?>(null) }
    var selectedCategory by remember { mutableStateOf<InterviewCategory?>(null) }
    var activeQuestion by remember(initialQuestionId) {
        mutableStateOf(initialQuestionId?.let { InterviewQuestionBank.findById(it) })
    }

    val totalQuestions = InterviewQuestionBank.allQuestions.size
    val masteredCount = progress.masteredQuestionIds.count { id ->
        InterviewQuestionBank.findById(id) != null
    }
    val averageAiScore = remember(progress.bestScoresByQuestionId) {
        val scores = progress.bestScoresByQuestionId.values
        if (scores.isEmpty()) null else (scores.sum().toFloat() / scores.size)
    }
    val filteredQuestions = remember(selectedTrack, selectedLevel, selectedCategory) {
        InterviewQuestionBank.allQuestions.filter { q ->
            (selectedTrack == null || q.track == selectedTrack) &&
                (selectedLevel == null || q.level == selectedLevel) &&
                (selectedCategory == null || q.category == selectedCategory)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "التحضير لمقابلات العمل",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "بنك أسئلة جميع المسارات ومقابلات AI التفاعلية",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("interview_prep_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "الرجوع",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp)
                    .testTag("interview_prep_screen")
            ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("بنك الأسئلة ($totalQuestions)") },
                    icon = { Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("interview_tab_bank")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("مقابلة AI تفاعلية") },
                    icon = { Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("interview_tab_mock")
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Readiness Hero Card
                    item {
                        InterviewReadinessHeroCard(
                            masteredCount = masteredCount,
                            totalQuestions = totalQuestions,
                            averageAiScore = averageAiScore,
                            onStartMockInterview = { selectedTab = 1 }
                        )
                    }

                    // Track Filter Row (All 8 Diplomas)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedTrack == null,
                                onClick = { selectedTrack = null },
                                label = { Text("كل المسارات ($totalQuestions)") },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("interview_filter_track_all")
                            )
                            DiplomaTrack.entries.forEach { track ->
                                val trackCount = remember(track) {
                                    InterviewQuestionBank.questionsForTrack(track).size
                                }
                                FilterChip(
                                    selected = selectedTrack == track,
                                    onClick = {
                                        selectedTrack = if (selectedTrack == track) null else track
                                    },
                                    label = { Text("${track.cardTitleEn} ($trackCount)") },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("interview_filter_track_${track.id}")
                                )
                            }
                        }
                    }

                    // Level Filter Row
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedLevel == null,
                                onClick = { selectedLevel = null },
                                label = { Text("كل المستويات ($totalQuestions)") },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("interview_filter_level_all")
                            )
                            InterviewLevel.entries.forEach { level ->
                                FilterChip(
                                    selected = selectedLevel == level,
                                    onClick = {
                                        selectedLevel = if (selectedLevel == level) null else level
                                    },
                                    label = { Text(level.labelAr) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("interview_filter_level_${level.id}")
                                )
                            }
                        }
                    }

                    // Category Filter Row
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text("كل المحاور") },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("interview_filter_cat_all")
                            )
                            InterviewCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = {
                                        selectedCategory = if (selectedCategory == cat) null else cat
                                    },
                                    label = { Text(cat.labelAr) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("interview_filter_cat_${cat.id}")
                                )
                            }
                        }
                    }

                    // Question Cards or Empty Filter State
                    if (filteredQuestions.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "لا توجد أسئلة مطابقة للفلتر الحالي",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "جرّب إلغاء أحد الفلاتر أو عرض جميع أسئلة المسارات.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            selectedTrack = null
                                            selectedLevel = null
                                            selectedCategory = null
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("interview_reset_filters_button")
                                    ) {
                                        Text("عرض جميع الأسئلة")
                                    }
                                }
                            }
                        }
                    } else {
                        items(filteredQuestions, key = { it.id }) { question ->
                            val isMastered = question.id in progress.masteredQuestionIds
                            val bestScore = progress.bestScoresByQuestionId[question.id]
                            InterviewQuestionCard(
                                question = question,
                                isMastered = isMastered,
                                bestScore = bestScore,
                                onClick = {
                                    interviewViewModel.resetAnswerEvaluation()
                                    activeQuestion = question
                                }
                            )
                        }
                    }

                    item { Spacer(Modifier.height(16.dp)) }
                }
            } else {
                InterviewMockTab(
                    mockState = mockState,
                    onSelectLevel = interviewViewModel::updateMockLevel,
                    onSelectFocus = interviewViewModel::updateMockFocus,
                    onStartMock = interviewViewModel::startMockInterview,
                    onSendReply = interviewViewModel::sendMockReply,
                    onFinishMock = interviewViewModel::finishMockInterview,
                    onResetMock = interviewViewModel::resetMockSession
                )
            }
            }
        }
    }

    activeQuestion?.let { question ->
        InterviewQuestionPracticeSheet(
            question = question,
            isMastered = question.id in progress.masteredQuestionIds,
            bestScore = progress.bestScoresByQuestionId[question.id],
            evalState = answerEvalState,
            onEvaluateAnswer = { answer ->
                interviewViewModel.evaluateQuestionAnswer(question, answer) { eval ->
                    onRecordAiScore(question.id, eval.scoreOutOf10)
                }
            },
            onToggleMastered = { onToggleMastered(question.id) },
            onDismiss = {
                interviewViewModel.resetAnswerEvaluation()
                activeQuestion = null
            }
        )
    }
}

@Composable
private fun InterviewReadinessHeroCard(
    masteredCount: Int,
    totalQuestions: Int,
    averageAiScore: Float?,
    onStartMockInterview: () -> Unit
) {
    val ratio = if (totalQuestions > 0) masteredCount.toFloat() / totalQuestions else 0f
    Card(
        shape = RoundedCornerShape(22.dp),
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
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = "جاهزية المقابلات",
                        containerColor = Color.White.copy(alpha = 0.16f),
                        contentColor = Color.White,
                        icon = Icons.Default.WorkOutline
                    )
                    if (averageAiScore != null) {
                        StatusBadge(
                            text = "متوسط AI: ${"%.1f".format(averageAiScore)}/10",
                            containerColor = RawajGoldContainer,
                            contentColor = RawajGold
                        )
                    }
                }
                Text(
                    text = "أتقنت $masteredCount من $totalQuestions سؤال مقابلة",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = RawajGold,
                    trackColor = Color.White.copy(alpha = 0.22f)
                )
                OutlinedButton(
                    onClick = onStartMockInterview,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("hero_open_mock_interview_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "جرّب مقابلة عمل تفاعلية مع الذكاء الاصطناعي",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun InterviewQuestionCard(
    question: InterviewQuestion,
    isMastered: Boolean,
    bestScore: Int?,
    onClick: () -> Unit
) {
    val levelColor = when (question.level) {
        InterviewLevel.JUNIOR -> RawajSuccess
        InterviewLevel.MID -> RawajCyan
        InterviewLevel.SENIOR -> RawajGold
    }
    val levelContainer = when (question.level) {
        InterviewLevel.JUNIOR -> RawajSuccessContainer
        InterviewLevel.MID -> RawajCyanContainer
        InterviewLevel.SENIOR -> RawajGoldContainer
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isMastered) RawajSuccess.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("interview_question_card_${question.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = question.level.labelAr,
                    containerColor = levelContainer,
                    contentColor = levelColor
                )
                StatusBadge(
                    text = question.track.cardTitleEn,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.weight(1f))
                if (bestScore != null) {
                    StatusBadge(
                        text = "AI $bestScore/10",
                        containerColor = RawajGoldContainer,
                        contentColor = RawajGold
                    )
                }
                if (isMastered) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "سؤال متقن",
                        tint = RawajSuccess,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = question.questionAr,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = question.category.labelAr,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InterviewQuestionPracticeSheet(
    question: InterviewQuestion,
    isMastered: Boolean,
    bestScore: Int?,
    evalState: AnswerEvalUiState,
    onEvaluateAnswer: (String) -> Unit,
    onToggleMastered: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var candidateAnswer by remember(question.id) { mutableStateOf("") }
    var showModelAnswer by remember(question.id) { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.testTag("interview_practice_sheet")
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = question.level.labelAr,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                    StatusBadge(
                        text = question.track.cardTitleEn,
                        containerColor = RawajCyanContainer,
                        contentColor = RawajCyan
                    )
                    if (bestScore != null) {
                        StatusBadge(
                            text = "أفضل تقييم: $bestScore/10",
                            containerColor = RawajGoldContainer,
                            contentColor = RawajGold
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_interview_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "إغلاق نافذة التدريب"
                    )
                }
            }

            Text(
                text = question.questionAr,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = RawajCyanContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = RawajCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "تلميح المقابلة: ${question.contextHintAr}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Candidate Answer & AI Grading Box
            Text(
                text = "أجب بصياغتك واحصل على تقييم فوري بالذكاء الاصطناعي",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            OutlinedTextField(
                value = candidateAnswer,
                onValueChange = { candidateAnswer = it },
                placeholder = { Text("اكتب إجابتك كما لو كنت في مقابلة عمل حقيقية...") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("interview_answer_input")
            )

            Button(
                onClick = { onEvaluateAnswer(candidateAnswer) },
                enabled = evalState !is AnswerEvalUiState.Evaluating,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("evaluate_interview_answer_button")
            ) {
                if (evalState is AnswerEvalUiState.Evaluating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("جارٍ تحليل إجابتك...")
                } else {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("قيّم إجابتي بالذكاء الاصطناعي")
                }
            }

            when (evalState) {
                is AnswerEvalUiState.Error -> InterviewErrorBanner(message = evalState.message)
                is AnswerEvalUiState.Evaluated -> AiEvaluationScoreCard(evaluation = evalState.evaluation)
                else -> Unit
            }

            HorizontalDivider()

            // Toggleable Model Answer & Mastery Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showModelAnswer = !showModelAnswer },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("toggle_model_answer_button")
                ) {
                    Icon(
                        imageVector = if (showModelAnswer) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (showModelAnswer) "إخفاء النموذجية" else "الإجابة النموذجية")
                }

                OutlinedButton(
                    onClick = onToggleMastered,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isMastered) RawajSuccess else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("toggle_mastered_question_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (isMastered) RawajSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isMastered) "تم الإتقان ✓" else "تحديد كمتقن",
                        color = if (isMastered) RawajSuccess else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            AnimatedVisibility(visible = showModelAnswer) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, RawajSuccess.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "الإجابة النموذجية",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = RawajSuccess
                            )
                            Text(
                                text = question.modelAnswerAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "نقاط يبحث عنها المُقابِل:",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            question.keyPointsAr.forEach { pt ->
                                Text(
                                    text = "• $pt",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    question.codeExample?.let { snippet ->
                        DartCodeLab(code = snippet)
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RawajWarningContainer,
                        border = BorderStroke(1.dp, RawajWarning.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = RawajWarning,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "خطأ شائع تجنّبه: ${question.commonMistakeAr}",
                                style = MaterialTheme.typography.bodySmall,
                                color = RawajWarning
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "سؤال متابعة محتمل (Follow-up):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = question.followUpQuestionAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
        }
        }
    }
}

@Composable
private fun AiEvaluationScoreCard(evaluation: InterviewAnswerEvaluation) {
    val accentColor = when {
        evaluation.scoreOutOf10 >= 8 -> RawajSuccess
        evaluation.scoreOutOf10 >= 6 -> RawajGold
        else -> RawajWarning
    }
    val badgeBg = when {
        evaluation.scoreOutOf10 >= 8 -> RawajSuccessContainer
        evaluation.scoreOutOf10 >= 6 -> RawajGoldContainer
        else -> RawajWarningContainer
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_evaluation_result_card")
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
                    text = "تقييم الذكاء الاصطناعي",
                    containerColor = badgeBg,
                    contentColor = accentColor,
                    icon = Icons.Default.AutoAwesome
                )
                Text(
                    text = "${evaluation.scoreOutOf10} / 10",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
            }
            Text(
                text = evaluation.verdictAr,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (evaluation.strengthsAr.isNotEmpty()) {
                Text(
                    text = "نقاط القوة:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = RawajSuccess
                )
                evaluation.strengthsAr.forEach { item ->
                    Text("✓ $item", style = MaterialTheme.typography.bodySmall)
                }
            }

            if (evaluation.missingPointsAr.isNotEmpty()) {
                Text(
                    text = "نقاط لتقوية الإجابة:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = RawajWarning
                )
                evaluation.missingPointsAr.forEach { item ->
                    Text("• $item", style = MaterialTheme.typography.bodySmall)
                }
            }

            if (evaluation.improvedAnswerAr.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "صياغة مقترحة أقوى للمقابلة:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = evaluation.improvedAnswerAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (evaluation.followUpQuestionAr.isNotBlank()) {
                Text(
                    text = "سؤال متابعة من المُقابِل: ${evaluation.followUpQuestionAr}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
