package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.example.data.curriculum.DailyChallenge
import com.example.data.curriculum.DartAssessments
import com.example.data.curriculum.DartPracticeEvaluator
import com.example.data.curriculum.GamificationSummary
import com.example.data.curriculum.StudentWeaknessProfile
import com.example.data.local.SavedStudentCode
import com.example.ui.components.DartCodePracticeEditor
import com.example.ui.components.StatusBadge
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyChallengesScreen(
    completedChallenges: Set<String>,
    summary: GamificationSummary,
    savedCodes: Map<String, SavedStudentCode> = emptyMap(),
    dailyChallenges: List<DailyChallenge> = DartAssessments.dailyChallenges,
    initialChallengeId: String? = null,
    weaknessProfile: StudentWeaknessProfile? = null,
    aiChallengesCount: Int = 0,
    reminderEnabled: Boolean = false,
    onOpenAiChallenges: () -> Unit = {},
    onOpenReminderSettings: () -> Unit = {},
    onSaveCodeDraft: (challenge: DailyChallenge, code: String, passed: Boolean, output: String, syncCloud: Boolean) -> Unit = { _, _, _, _, _ -> },
    onBack: () -> Unit,
    onChallengeSolved: (DailyChallenge) -> Unit
) {
    BackHandler { onBack() }

    val pool = remember(dailyChallenges) { dailyChallenges.ifEmpty { DartAssessments.dailyChallenges } }
    val todayChallenge = remember(pool) { DartAssessments.challengeForDay(challenges = pool) }
    var activeChallengeId by remember(initialChallengeId) {
        mutableStateOf(
            initialChallengeId?.takeIf { id -> pool.any { it.id == id } } ?: todayChallenge.id
        )
    }
    val activeChallenge = remember(activeChallengeId, pool, todayChallenge) {
        pool.firstOrNull { it.id == activeChallengeId } ?: todayChallenge
    }
    val practiceTask = remember(
        activeChallenge.id,
        activeChallenge.promptAr,
        activeChallenge.codeSnippet,
        activeChallenge.hintAr,
        activeChallenge.useCustomPrompt
    ) {
        DartPracticeEvaluator.taskForDailyChallenge(activeChallenge)
    }
    val entryId = remember(activeChallenge.id) {
        SavedStudentCode.buildEntryId("challenge", activeChallenge.id)
    }
    val savedCode = savedCodes[entryId]

    var hasUserEdited by remember(activeChallenge.id) { mutableStateOf(false) }
    val initialText = savedCode?.code ?: practiceTask.starterCode
    var challengeCodeValue by remember(activeChallenge.id) {
        mutableStateOf(
            TextFieldValue(
                initialText,
                TextRange(initialText.length)
            )
        )
    }
    LaunchedEffect(activeChallenge.id, savedCode?.code, practiceTask.starterCode) {
        val target = savedCode?.code?.takeIf { it.isNotBlank() } ?: practiceTask.starterCode
        if (!hasUserEdited && target.isNotBlank() && challengeCodeValue.text != target) {
            challengeCodeValue = TextFieldValue(target, TextRange(target.length))
        }
    }
    LaunchedEffect(activeChallenge.id, challengeCodeValue.text, hasUserEdited) {
        if (hasUserEdited &&
            challengeCodeValue.text.isNotBlank() &&
            challengeCodeValue.text.trim() != practiceTask.starterCode.trim()
        ) {
            delay(700L)
            onSaveCodeDraft(activeChallenge, challengeCodeValue.text, false, "", false)
        }
    }

    var localEvalResult by remember(activeChallenge.id) { mutableStateOf<CodeEvaluationResult?>(null) }
    var showHint by remember(activeChallenge.id) { mutableStateOf(false) }

    val aiViewModel: DartCodeAiViewModel = viewModel()
    val practiceGradeState by aiViewModel.practiceGradeState.collectAsStateWithLifecycle()
    LaunchedEffect(activeChallenge.id) {
        aiViewModel.resetState()
    }

    val isActiveSolved = activeChallenge.id in completedChallenges
    val isToday = activeChallenge.id == todayChallenge.id

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "التحديات اليومية والـ Streak",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "أُنجز ${completedChallenges.size} من ${pool.size} تحديات",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("challenges_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenReminderSettings,
                        modifier = Modifier.testTag("challenges_reminder_settings_button")
                    ) {
                        Icon(
                            imageVector = if (reminderEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                            contentDescription = "إعدادات التذكير اليومي وحماية السلسلة",
                            tint = if (reminderEnabled) RawajGold else MaterialTheme.colorScheme.primary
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
                    .widthIn(max = 700.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Streak & XP Header Banner
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = RawajGoldContainer
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = RawajGold,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "سلسلة التعلم: ${summary.effectiveStreakDays} يوم",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (summary.isActiveToday) "نشاط اليوم مسجل بنجاح ✓" else "اكتب حل تحدي اليوم لحفظ سلسلتك!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (summary.isActiveToday) RawajSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            StatusBadge(
                                text = "${summary.totalXp} XP",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary,
                                icon = Icons.Default.Bolt
                            )
                        }
                    }
                }

                // Active Coding Challenge Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.2.dp,
                            if (isActiveSolved) RawajSuccess.copy(alpha = 0.5f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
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
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (isToday) {
                                        StatusBadge(
                                            text = "تحدي اليوم",
                                            containerColor = RawajGoldContainer,
                                            contentColor = RawajGold,
                                            icon = Icons.Default.Star
                                        )
                                    }
                                    StatusBadge(
                                        text = activeChallenge.difficultyAr,
                                        containerColor = RawajCyanContainer,
                                        contentColor = RawajCyan
                                    )
                                }

                                StatusBadge(
                                    text = if (isActiveSolved) "محلول ✓" else "+${activeChallenge.xpReward} XP",
                                    containerColor = if (isActiveSolved) RawajSuccessContainer else MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = if (isActiveSolved) RawajSuccess else MaterialTheme.colorScheme.primary,
                                    icon = if (isActiveSolved) Icons.Default.CheckCircle else Icons.Default.Bolt
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = activeChallenge.titleAr,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = activeChallenge.levelId.titleAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            val savedStatusText = when {
                                savedCode?.passed == true || localEvalResult?.passed == true -> "الحل المعتمد محفوظ تلقائياً ✓"
                                savedCode != null || (hasUserEdited && challengeCodeValue.text.trim() != practiceTask.starterCode.trim()) ->
                                    "المسودة محفوظة تلقائياً ✓"
                                else -> null
                            }

                            DartCodePracticeEditor(
                                taskPromptAr = practiceTask.promptAr,
                                hintAr = practiceTask.hintAr,
                                starterCode = practiceTask.starterCode,
                                codeValue = challengeCodeValue,
                                onCodeValueChange = {
                                    hasUserEdited = true
                                    challengeCodeValue = it
                                    localEvalResult = null
                                },
                                showHint = showHint,
                                onToggleHint = { showHint = !showHint },
                                onResetCode = {
                                    hasUserEdited = true
                                    challengeCodeValue = TextFieldValue(
                                        practiceTask.starterCode,
                                        TextRange(practiceTask.starterCode.length)
                                    )
                                    localEvalResult = null
                                    aiViewModel.resetPracticeGrade()
                                },
                                localEvalResult = localEvalResult,
                                practiceGradeState = practiceGradeState,
                                primaryButtonLabel = if (isActiveSolved) {
                                    "إعادة فحص الكود"
                                } else {
                                    "فحص الكود واكسب +${activeChallenge.xpReward} XP"
                                },
                                onCheckLocal = {
                                    aiViewModel.resetPracticeGrade()
                                    val result = DartPracticeEvaluator.evaluateDailyChallengeCode(
                                        activeChallenge,
                                        challengeCodeValue.text
                                    )
                                    localEvalResult = result
                                    onSaveCodeDraft(
                                        activeChallenge,
                                        challengeCodeValue.text,
                                        result.passed,
                                        result.simulatedOutput,
                                        result.passed
                                    )
                                    if (result.passed) {
                                        onChallengeSolved(activeChallenge)
                                    }
                                },
                                onGradeWithAi = {
                                    localEvalResult = null
                                    val snapshotChallenge = activeChallenge
                                    val snapshotCode = challengeCodeValue.text
                                    aiViewModel.gradePracticeCode(
                                        lessonTitle = snapshotChallenge.titleAr,
                                        taskPrompt = practiceTask.promptAr,
                                        studentCode = snapshotCode,
                                        onPassed = { onChallengeSolved(snapshotChallenge) },
                                        onEvaluated = { passed, simOut ->
                                            onSaveCodeDraft(snapshotChallenge, snapshotCode, passed, simOut, passed)
                                        }
                                    )
                                },
                                isTaskPassed = isActiveSolved,
                                testTagPrefix = "daily_challenge",
                                savedStatusLabel = savedStatusText,
                                trainerFeedbackNote = savedCode?.adminNote?.takeIf { it.isNotBlank() }
                            )
                        }
                    }
                }

                // All Challenges Switcher
                item {
                    Text(
                        text = "بنك التحديات البرمجية (${pool.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                items(pool, key = { it.id }) { challenge ->
                    val solved = challenge.id in completedChallenges
                    val selected = challenge.id == activeChallenge.id
                    val isDaily = challenge.id == todayChallenge.id

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeChallengeId = challenge.id }
                            .testTag("challenge_item_${challenge.id}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            1.dp,
                            when {
                                selected -> MaterialTheme.colorScheme.primary
                                solved -> RawajSuccess.copy(alpha = 0.45f)
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = challenge.titleAr,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isDaily) {
                                        Text(
                                            text = "• اليوم",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RawajGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = "${challenge.levelId.titleAr} • ${challenge.difficultyAr} • +${challenge.xpReward} XP",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Icon(
                                imageVector = if (solved) Icons.Default.CheckCircle else Icons.Default.Bolt,
                                contentDescription = if (solved) "مكتمل" else "متاح",
                                tint = if (solved) RawajSuccess else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}
