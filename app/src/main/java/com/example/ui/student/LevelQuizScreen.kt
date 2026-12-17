package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.curriculum.CodeEvaluationResult
import com.example.data.curriculum.DartPracticeEvaluator
import com.example.data.curriculum.LevelAssessmentQuiz
import com.example.data.curriculum.LevelQuizQuestion
import com.example.data.local.SavedStudentCode
import com.example.ui.components.DartCodePracticeEditor
import com.example.ui.components.StatusBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RawajCodeBg
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelQuizScreen(
    quiz: LevelAssessmentQuiz,
    alreadyPassed: Boolean,
    savedCodes: Map<String, SavedStudentCode> = emptyMap(),
    initialQuestionId: String? = null,
    onSaveCodeDraft: (question: LevelQuizQuestion, code: String, passed: Boolean, output: String, syncCloud: Boolean) -> Unit = { _, _, _, _, _ -> },
    onBack: () -> Unit,
    onQuizPassed: () -> Unit
) {
    BackHandler { onBack() }

    val aiViewModel: DartCodeAiViewModel = viewModel()
    val practiceGradeState by aiViewModel.practiceGradeState.collectAsStateWithLifecycle()

    val startIdx = remember(quiz.id, initialQuestionId) {
        initialQuestionId?.let { target ->
            quiz.questions.indexOfFirst { it.id == target }.takeIf { it >= 0 }
        } ?: 0
    }
    var currentIndex by remember(quiz.id, initialQuestionId) { mutableIntStateOf(startIdx) }
    var showSummary by remember(quiz.id) { mutableStateOf(false) }
    var showHint by remember(quiz.id, currentIndex) { mutableStateOf(false) }

    val taskCodes = remember(quiz.id) { mutableStateMapOf<Int, TextFieldValue>() }
    val taskResults = remember(quiz.id) { mutableStateMapOf<Int, CodeEvaluationResult>() }
    val taskUserEdited = remember(quiz.id) { mutableStateMapOf<Int, Boolean>() }

    LaunchedEffect(quiz.id, quiz.questions.size, savedCodes) {
        quiz.questions.forEachIndexed { idx, q ->
            val entry = savedCodes[SavedStudentCode.buildEntryId("quiz", q.id)]
            if (entry != null) {
                if (taskUserEdited[idx] != true && taskCodes[idx] == null) {
                    taskCodes[idx] = TextFieldValue(entry.code, TextRange(entry.code.length))
                }
                if (entry.passed && taskResults[idx] == null) {
                    taskResults[idx] = CodeEvaluationResult(
                        passed = true,
                        feedbackAr = "الحل المعتمد محفوظ مسبقاً ✓",
                        simulatedOutput = entry.lastOutput
                    )
                }
            }
        }
    }

    LaunchedEffect(quiz.id, currentIndex) {
        aiViewModel.resetPracticeGrade()
    }

    LaunchedEffect(practiceGradeState) {
        val aiRes = practiceGradeState as? PracticeGradeUiState.Result
        if (aiRes != null && taskResults[currentIndex]?.passed != true) {
            taskResults[currentIndex] = CodeEvaluationResult(
                passed = aiRes.passed,
                feedbackAr = aiRes.feedbackAr,
                simulatedOutput = aiRes.simulatedOutput
            )
        }
    }

    val questions = quiz.questions
    val currentQuestion = questions.getOrNull(currentIndex)
    val passedCount = questions.indices.count { idx -> taskResults[idx]?.passed == true }
    val passedNow = passedCount >= quiz.passingScore

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "${quiz.track.shortTitleAr} • ${quiz.levelId.titleAr}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = quiz.titleAr,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("level_quiz_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة"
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
            if (!showSummary && currentQuestion != null) {
                val practiceTask = remember(currentQuestion) {
                    DartPracticeEvaluator.taskForLevelQuestion(currentQuestion)
                }
                val savedEntry = savedCodes[SavedStudentCode.buildEntryId("quiz", currentQuestion.id)]
                val currentCodeValue = taskCodes[currentIndex] ?: TextFieldValue(
                    text = savedEntry?.code ?: practiceTask.starterCode,
                    selection = TextRange((savedEntry?.code ?: practiceTask.starterCode).length)
                )
                val currentResult = taskResults[currentIndex]
                val editedCurrent = taskUserEdited[currentIndex] == true

                LaunchedEffect(currentQuestion.id, currentCodeValue.text, editedCurrent) {
                    if (editedCurrent &&
                        currentCodeValue.text.isNotBlank() &&
                        currentCodeValue.text.trim() != practiceTask.starterCode.trim()
                    ) {
                        delay(700L)
                        onSaveCodeDraft(currentQuestion, currentCodeValue.text, false, "", false)
                    }
                }

                val progress = (currentIndex + 1).toFloat() / questions.size.coerceAtLeast(1)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header Progress Card
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Code,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "المهمة البرمجية ${currentIndex + 1} من ${questions.size}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    StatusBadge(
                                        text = if (alreadyPassed) "مجتاز سابقاً" else "+${quiz.xpReward} XP",
                                        containerColor = if (alreadyPassed) RawajSuccessContainer else RawajGoldContainer,
                                        contentColor = if (alreadyPassed) RawajSuccess else RawajGold,
                                        icon = if (alreadyPassed) Icons.Default.CheckCircle else Icons.Default.Bolt
                                    )
                                }

                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )

                                Text(
                                    text = "المطلوب للنجاح: كتابة واجتياز ${quiz.passingScore} من ${questions.size} مهام (المجتاز حالياً: $passedCount)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Hands-On Coding Task Card
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                val savedStatusText = when {
                                    savedEntry?.passed == true || currentResult?.passed == true -> "الحل المعتمد محفوظ تلقائياً ✓"
                                    savedEntry != null || (editedCurrent && currentCodeValue.text.trim() != practiceTask.starterCode.trim()) ->
                                        "المسودة محفوظة تلقائياً ✓"
                                    else -> null
                                }

                                DartCodePracticeEditor(
                                    taskPromptAr = practiceTask.promptAr,
                                    hintAr = practiceTask.hintAr,
                                    starterCode = practiceTask.starterCode,
                                    codeValue = currentCodeValue,
                                    onCodeValueChange = { updated ->
                                        taskUserEdited[currentIndex] = true
                                        taskCodes[currentIndex] = updated
                                    },
                                    showHint = showHint,
                                    onToggleHint = { showHint = !showHint },
                                    onResetCode = {
                                        taskUserEdited[currentIndex] = true
                                        taskCodes[currentIndex] = TextFieldValue(
                                            practiceTask.starterCode,
                                            TextRange(practiceTask.starterCode.length)
                                        )
                                        taskResults.remove(currentIndex)
                                        aiViewModel.resetPracticeGrade()
                                    },
                                    localEvalResult = currentResult,
                                    practiceGradeState = practiceGradeState,
                                    primaryButtonLabel = if (currentResult?.passed == true) {
                                        "إعادة فحص الكود"
                                    } else {
                                        "فحص الكود واعتماد المهمة"
                                    },
                                    onCheckLocal = {
                                        aiViewModel.resetPracticeGrade()
                                        val res = DartPracticeEvaluator.evaluateLevelQuestionCode(
                                            currentQuestion,
                                            currentCodeValue.text
                                        )
                                        taskResults[currentIndex] = res
                                        onSaveCodeDraft(
                                            currentQuestion,
                                            currentCodeValue.text,
                                            res.passed,
                                            res.simulatedOutput,
                                            res.passed
                                        )
                                    },
                                    onGradeWithAi = {
                                        val capturingIndex = currentIndex
                                        val capturingQuestion = currentQuestion
                                        val snapshotCode = currentCodeValue.text
                                        aiViewModel.gradePracticeCode(
                                            lessonTitle = "${quiz.titleAr} - مهمة ${capturingIndex + 1}",
                                            taskPrompt = practiceTask.promptAr,
                                            studentCode = snapshotCode,
                                            onPassed = {
                                                taskResults[capturingIndex] = CodeEvaluationResult(
                                                    passed = true,
                                                    feedbackAr = "ممتاز! تم اعتماد الكود عبر المساعد الذكي AI."
                                                )
                                            },
                                            onEvaluated = { passed, simOut ->
                                                onSaveCodeDraft(capturingQuestion, snapshotCode, passed, simOut, passed)
                                            }
                                        )
                                    },
                                    isTaskPassed = currentResult?.passed == true,
                                    testTagPrefix = "level_quiz_task",
                                    savedStatusLabel = savedStatusText,
                                    trainerFeedbackNote = savedEntry?.adminNote?.takeIf { it.isNotBlank() }
                                )

                                // Next Task / Finish Assessment button once checked
                                val hasCheckedCurrent = currentResult != null ||
                                    practiceGradeState is PracticeGradeUiState.Result
                                if (hasCheckedCurrent) {
                                    Button(
                                        onClick = {
                                            if (currentIndex < questions.lastIndex) {
                                                currentIndex += 1
                                            } else {
                                                val finalPassed = questions.indices.count { idx ->
                                                    taskResults[idx]?.passed == true
                                                }
                                                if (finalPassed >= quiz.passingScore) {
                                                    onQuizPassed()
                                                }
                                                showSummary = true
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 50.dp)
                                            .testTag("level_quiz_action_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (currentResult?.passed == true) {
                                                RawajSuccess
                                            } else {
                                                MaterialTheme.colorScheme.secondary
                                            }
                                        )
                                    ) {
                                        Text(
                                            text = if (currentIndex < questions.lastIndex) {
                                                "الانتقال للمهمة التالية"
                                            } else {
                                                "عرض النتيجة النهائية"
                                            },
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(Modifier.height(16.dp)) }
                }
            } else {
                // Quiz Result Summary
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (passedNow) RawajSuccessContainer else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                            ),
                            border = BorderStroke(
                                1.5.dp,
                                if (passedNow) RawajSuccess else MaterialTheme.colorScheme.error
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (passedNow) Icons.Default.EmojiEvents else Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = if (passedNow) RawajSuccess else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = if (passedNow) "مبارك! اجتزت التقييم العملي بنجاح" else "حاول مرة أخرى لإتقان المهام البرمجية",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = if (passedNow) RawajSuccess else MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "النتيجة: $passedCount من ${questions.size} مهام برمجية (المطلوب ${quiz.passingScore})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (passedNow) {
                                    StatusBadge(
                                        text = "مكافأة الإتقان: +${quiz.xpReward} XP",
                                        containerColor = RawajGoldContainer,
                                        contentColor = RawajGold,
                                        icon = Icons.Default.Bolt
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    currentIndex = 0
                                    showSummary = false
                                    taskCodes.clear()
                                    taskResults.clear()
                                    taskUserEdited.clear()
                                    aiViewModel.resetPracticeGrade()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("level_quiz_retry_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("إعادة الاختبار")
                            }

                            Button(
                                onClick = onBack,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("level_quiz_finish_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (passedNow) RawajSuccess else MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text("العودة للمستوى")
                            }
                        }
                    }

                    item {
                        Text(
                            text = "مراجعة المهام البرمجية",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    itemsIndexed(questions) { idx, q ->
                        val res = taskResults[idx]
                        val ok = res?.passed == true
                        val spec = DartPracticeEvaluator.taskForLevelQuestion(q)
                        val writtenCode = taskCodes[idx]?.text?.trim().orEmpty()

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                1.dp,
                                if (ok) RawajSuccess.copy(alpha = 0.4f) else MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (ok) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                        contentDescription = null,
                                        tint = if (ok) RawajSuccess else MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "${idx + 1}. ${spec.promptAr}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                if (writtenCode.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = RawajCodeBg
                                    ) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = writtenCode,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    lineHeight = 18.sp
                                                ),
                                                color = Color.White,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = if (ok) "الحالة: مجتاز بنجاح ✓" else "تلميح: ${spec.hintAr}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (ok) RawajSuccess else MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = q.explanationAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}
