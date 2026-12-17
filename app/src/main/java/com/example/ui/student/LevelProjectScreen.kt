package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.curriculum.CodeEvaluationResult
import com.example.data.curriculum.DartPracticeEvaluator
import com.example.data.curriculum.PracticalProjectSpec
import com.example.data.local.SavedStudentCode
import com.example.ui.components.DartAiReviewerSheet
import com.example.ui.components.DartCodeLab
import com.example.ui.components.DartCodePracticeEditor
import com.example.ui.components.StatusBadge
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelProjectScreen(
    project: PracticalProjectSpec,
    isCompleted: Boolean,
    savedCode: SavedStudentCode? = null,
    onSaveCodeDraft: (code: String, passed: Boolean, output: String, syncCloud: Boolean) -> Unit = { _, _, _, _ -> },
    onBack: () -> Unit,
    onMarkCompletedLocally: () -> Unit,
    onOpenSubmitToBoard: (spec: PracticalProjectSpec, studentCode: String) -> Unit
) {
    BackHandler { onBack() }

    val aiViewModel: DartCodeAiViewModel = viewModel()
    val aiUiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    val practiceGradeState by aiViewModel.practiceGradeState.collectAsStateWithLifecycle()
    LaunchedEffect(project.id) {
        aiViewModel.resetState()
    }

    val practiceTask = remember(project.id) { DartPracticeEvaluator.taskForProject(project) }
    var hasUserEdited by remember(project.id) { mutableStateOf(false) }
    val initialText = savedCode?.code ?: practiceTask.starterCode
    var projectCodeValue by remember(project.id) {
        mutableStateOf(TextFieldValue(initialText, TextRange(initialText.length)))
    }
    LaunchedEffect(project.id, savedCode?.entryId, savedCode?.code) {
        if (!hasUserEdited && savedCode != null && savedCode.code != projectCodeValue.text) {
            projectCodeValue = TextFieldValue(savedCode.code, TextRange(savedCode.code.length))
        }
    }
    LaunchedEffect(project.id, projectCodeValue.text, hasUserEdited) {
        if (hasUserEdited && projectCodeValue.text.isNotBlank()) {
            delay(700L)
            onSaveCodeDraft(projectCodeValue.text, false, "", false)
        }
    }

    var showHint by remember(project.id) { mutableStateOf(false) }
    var showStarterReference by remember(project.id) { mutableStateOf(false) }
    var localEvalResult by remember(project.id) { mutableStateOf<CodeEvaluationResult?>(null) }
    var showAiSheet by remember(project.id) { mutableStateOf(false) }

    val isProjectPassed = isCompleted ||
        savedCode?.passed == true ||
        localEvalResult?.passed == true ||
        (practiceGradeState as? PracticeGradeUiState.Result)?.passed == true

    val savedStatusLabel = when {
        savedCode?.passed == true -> "تم حفظ واعتماد كود المشروع تلقائياً ✓"
        savedCode != null -> "تم حفظ مسودة المشروع تلقائياً"
        else -> null
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "${project.track.shortTitleAr} • ${project.levelId?.titleAr ?: "المشروع النهائي"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = project.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("project_spec_back_button")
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ملخص المشروع العملي",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (isProjectPassed) {
                                    StatusBadge(
                                        text = "تم الإنجاز ✓",
                                        containerColor = RawajSuccessContainer,
                                        contentColor = RawajSuccess,
                                        icon = Icons.Default.CheckCircle
                                    )
                                }
                            }
                            Text(
                                text = project.summary,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "المتطلبات التنفيذية المطلوبة",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            project.requirements.forEach { req ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        imageVector = Icons.Default.TaskAlt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = req,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.dp,
                            if (isProjectPassed) RawajSuccess.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Code,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "اكتب كود المشروع بنفسك",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (isProjectPassed) {
                                    StatusBadge(
                                        text = "تم التحقق",
                                        containerColor = RawajSuccessContainer,
                                        contentColor = RawajSuccess,
                                        icon = Icons.Default.CheckCircle
                                    )
                                }
                            }

                            DartCodePracticeEditor(
                                taskPromptAr = practiceTask.promptAr,
                                hintAr = practiceTask.hintAr,
                                starterCode = practiceTask.starterCode,
                                codeValue = projectCodeValue,
                                onCodeValueChange = { updated ->
                                    hasUserEdited = true
                                    projectCodeValue = updated
                                    localEvalResult = null
                                    if (practiceGradeState !is PracticeGradeUiState.Idle) {
                                        aiViewModel.resetPracticeGrade()
                                    }
                                },
                                showHint = showHint,
                                onToggleHint = { showHint = !showHint },
                                onResetCode = {
                                    hasUserEdited = true
                                    projectCodeValue = TextFieldValue(
                                        practiceTask.starterCode,
                                        TextRange(practiceTask.starterCode.length)
                                    )
                                    localEvalResult = null
                                    aiViewModel.resetPracticeGrade()
                                },
                                localEvalResult = localEvalResult,
                                practiceGradeState = practiceGradeState,
                                primaryButtonLabel = if (isProjectPassed) {
                                    "إعادة فحص كود المشروع ✓"
                                } else {
                                    "فحص كود المشروع واعتماده"
                                },
                                onCheckLocal = {
                                    aiViewModel.resetPracticeGrade()
                                    val result = DartPracticeEvaluator.evaluateProjectCode(
                                        project = project,
                                        rawCode = projectCodeValue.text
                                    )
                                    localEvalResult = result
                                    onSaveCodeDraft(
                                        projectCodeValue.text,
                                        result.passed,
                                        result.simulatedOutput,
                                        result.passed
                                    )
                                    if (result.passed && !isCompleted) {
                                        onMarkCompletedLocally()
                                    }
                                },
                                onGradeWithAi = {
                                    localEvalResult = null
                                    aiViewModel.gradePracticeCode(
                                        lessonTitle = project.title,
                                        taskPrompt = "${practiceTask.promptAr}\nالمتطلبات: ${project.requirements.joinToString("؛ ")}",
                                        studentCode = projectCodeValue.text,
                                        onPassed = {
                                            if (!isCompleted) {
                                                onMarkCompletedLocally()
                                            }
                                        },
                                        onEvaluated = { passed, simOutput ->
                                            onSaveCodeDraft(
                                                projectCodeValue.text,
                                                passed,
                                                simOutput,
                                                passed
                                            )
                                        }
                                    )
                                },
                                isTaskPassed = isProjectPassed,
                                savedStatusLabel = savedStatusLabel,
                                trainerFeedbackNote = savedCode?.adminNote?.takeIf { it.isNotBlank() },
                                testTagPrefix = "project"
                            )
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showStarterReference = !showStarterReference },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("toggle_project_reference_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = if (showStarterReference) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (showStarterReference) {
                                    "إخفاء الحل المرجعي الاسترشادي"
                                } else {
                                    "عرض الحل المرجعي الاسترشادي عند الحاجة"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        AnimatedVisibility(visible = showStarterReference) {
                            DartCodeLab(
                                code = project.starterCode,
                                expectedOutput = project.expectedOutput,
                                onAskAi = { showAiSheet = true }
                            )
                        }

                        FilledTonalButton(
                            onClick = { showAiSheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_project_ai_reviewer_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "مراجعة وتطوير كود مشروعك بالذكاء الاصطناعي",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Button(
                            onClick = {
                                val carryCode = projectCodeValue.text.trim()
                                    .takeIf { it.isNotEmpty() && it != practiceTask.starterCode.trim() }
                                    ?: project.starterCode
                                onOpenSubmitToBoard(project, carryCode)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("submit_project_to_board_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudUpload,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "حفظ ورفع كودك إلى لوحة المشاريع",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    if (showAiSheet) {
        DartAiReviewerSheet(
            initialCode = projectCodeValue.text.ifBlank { project.starterCode },
            contextTitle = project.title,
            uiState = aiUiState,
            onAnalyze = { code, mode, question ->
                aiViewModel.analyzeCode(
                    code = code,
                    contextTitle = "${project.track.shortTitleAr} - مشروع عملي: ${project.title}",
                    mode = mode,
                    customQuestion = question
                )
            },
            onDismiss = { showAiSheet = false }
        )
    }
}
