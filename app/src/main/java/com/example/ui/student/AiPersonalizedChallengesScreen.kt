package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.curriculum.AiPersonalizedChallenge
import com.example.data.curriculum.AutomatedTestCaseResult
import com.example.data.curriculum.AutomatedTestSuiteResult
import com.example.data.curriculum.DartPracticeEvaluator
import com.example.data.curriculum.DartSkillTopic
import com.example.data.curriculum.StudentWeaknessProfile
import com.example.data.local.SavedStudentCode
import com.example.ui.components.DefaultDartQuickTokens
import com.example.ui.components.StatusBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RawajCodeBg
import com.example.ui.theme.RawajCodeString
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajErrorContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import com.example.ui.theme.RawajWarning
import com.example.ui.theme.RawajWarningContainer
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiPersonalizedChallengesScreen(
    weaknessProfile: StudentWeaknessProfile,
    aiChallenges: List<AiPersonalizedChallenge>,
    completedChallenges: Set<String>,
    savedCodes: Map<String, SavedStudentCode>,
    onChallengeGenerated: (AiPersonalizedChallenge) -> Unit,
    onChallengePassed: (AiPersonalizedChallenge, Int) -> Unit,
    onDeleteAiChallenge: (String) -> Unit,
    onSaveCodeDraft: (challenge: AiPersonalizedChallenge, code: String, passed: Boolean, output: String, syncCloud: Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val aiViewModel: AiChallengeViewModel = viewModel()
    val generatorState by aiViewModel.generatorState.collectAsStateWithLifecycle()
    val autoTestState by aiViewModel.autoTestState.collectAsStateWithLifecycle()

    var selectedTopic by remember { mutableStateOf<DartSkillTopic?>(null) } // null = auto weakest
    var selectedDifficulty by remember { mutableStateOf<String?>(null) } // null = auto by level
    var activeChallengeId by remember(aiChallenges.size) {
        mutableStateOf(aiChallenges.firstOrNull()?.id)
    }

    val activeChallenge = remember(activeChallengeId, aiChallenges) {
        aiChallenges.firstOrNull { it.id == activeChallengeId } ?: aiChallenges.firstOrNull()
    }

    val savedEntry = remember(activeChallenge?.id, savedCodes) {
        activeChallenge?.let { ch ->
            savedCodes[SavedStudentCode.buildEntryId("challenge", ch.id)]
        }
    }

    var hasEdited by remember(activeChallenge?.id) { mutableStateOf(false) }
    var showHint by remember(activeChallenge?.id) { mutableStateOf(false) }
    var localQuickResult by remember(activeChallenge?.id) { mutableStateOf<AutomatedTestSuiteResult?>(null) }
    val initialCode = savedEntry?.code ?: activeChallenge?.starterCode.orEmpty()
    var codeValue by remember(activeChallenge?.id) {
        mutableStateOf(TextFieldValue(initialCode, TextRange(initialCode.length)))
    }

    LaunchedEffect(activeChallenge?.id, savedEntry?.code, activeChallenge?.starterCode) {
        val target = savedEntry?.code?.takeIf { it.isNotBlank() } ?: activeChallenge?.starterCode.orEmpty()
        if (!hasEdited && target.isNotBlank() && codeValue.text != target) {
            codeValue = TextFieldValue(target, TextRange(target.length))
        }
    }

    LaunchedEffect(activeChallenge?.id) {
        aiViewModel.resetAutoTest()
        localQuickResult = null
    }

    LaunchedEffect(activeChallenge?.id, codeValue.text, hasEdited) {
        val current = activeChallenge ?: return@LaunchedEffect
        if (hasEdited && codeValue.text.isNotBlank() && codeValue.text.trim() != current.starterCode.trim()) {
            delay(700L)
            onSaveCodeDraft(current, codeValue.text, false, "", false)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "مولّد التحديات الذكية AI",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${weaknessProfile.activeLevel.titleAr} • اختبار تلقائي للحلول",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("ai_challenges_back_button")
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
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Diagnostic Profile & Generator Controls Card
                item {
                    WeaknessDiagnosticGeneratorCard(
                        profile = weaknessProfile,
                        selectedTopic = selectedTopic,
                        onSelectTopic = { selectedTopic = it },
                        selectedDifficulty = selectedDifficulty,
                        onSelectDifficulty = { selectedDifficulty = it },
                        generatorState = generatorState,
                        onGenerateClick = {
                            aiViewModel.resetGeneratorError()
                            aiViewModel.generatePersonalizedChallenge(
                                profile = weaknessProfile,
                                chosenTopic = selectedTopic,
                                chosenDifficultyAr = selectedDifficulty,
                                previousTitles = aiChallenges.map { it.titleAr },
                                onChallengeReady = { created ->
                                    onChallengeGenerated(created)
                                    activeChallengeId = created.id
                                    hasEdited = false
                                    codeValue = TextFieldValue(
                                        created.starterCode,
                                        TextRange(created.starterCode.length)
                                    )
                                }
                            )
                        }
                    )
                }

                // 2. Active Personalized Challenge Workspace
                if (activeChallenge != null) {
                    val isSolved = activeChallenge.isSolved || activeChallenge.id in completedChallenges
                    item(key = "active_${activeChallenge.id}") {
                        ActiveAiChallengeWorkspaceCard(
                            challenge = activeChallenge,
                            isSolved = isSolved,
                            codeValue = codeValue,
                            onCodeValueChange = {
                                hasEdited = true
                                codeValue = it
                                localQuickResult = null
                            },
                            showHint = showHint,
                            onToggleHint = { showHint = !showHint },
                            onResetCode = {
                                hasEdited = true
                                codeValue = TextFieldValue(
                                    activeChallenge.starterCode,
                                    TextRange(activeChallenge.starterCode.length)
                                )
                                localQuickResult = null
                                aiViewModel.resetAutoTest()
                            },
                            autoTestState = autoTestState,
                            localQuickResult = localQuickResult,
                            onRunAutomatedTests = {
                                localQuickResult = null
                                val snapshotCode = codeValue.text
                                aiViewModel.runAutomatedSolutionTests(
                                    challenge = activeChallenge,
                                    studentCode = snapshotCode,
                                    onEvaluated = { suite ->
                                        onSaveCodeDraft(
                                            activeChallenge,
                                            snapshotCode,
                                            suite.allPassed,
                                            suite.simulatedConsoleOutput,
                                            suite.allPassed
                                        )
                                        if (suite.allPassed) {
                                            onChallengePassed(activeChallenge, suite.scorePercent)
                                        }
                                    }
                                )
                            },
                            onRunQuickLocalCheck = {
                                aiViewModel.resetAutoTest()
                                val snapshotCode = codeValue.text
                                val localSuite = DartPracticeEvaluator.evaluateAiChallengeLocalSuite(
                                    challenge = activeChallenge,
                                    rawCode = snapshotCode
                                )
                                localQuickResult = localSuite
                                onSaveCodeDraft(
                                    activeChallenge,
                                    snapshotCode,
                                    false,
                                    localSuite.simulatedConsoleOutput,
                                    false
                                )
                            }
                        )
                    }
                } else {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "لم تولّد تحدياً مخصصاً بعد",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "اضغط على زر التوليد أعلاه ليقوم الذكاء الاصطناعي ببناء تحدٍ برمجي يناسب مستواك ويعالج نقطة ضعفك مع حالات اختبار تلقائية.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // 3. History of Generated AI Challenges
                if (aiChallenges.isNotEmpty()) {
                    item {
                        Text(
                            text = "تحدياتي المولّدة بالذكاء الاصطناعي (${aiChallenges.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    items(aiChallenges, key = { it.id }) { item ->
                        val selected = item.id == activeChallenge?.id
                        val solved = item.isSolved || item.id in completedChallenges
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { activeChallengeId = item.id }
                                .testTag("ai_challenge_history_${item.id}"),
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
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = item.titleAr,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${item.weaknessTopicAr} • ${item.difficultyAr} • +${item.xpReward} XP • ${item.testCases.size} اختبارات",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (solved) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
                                        contentDescription = if (solved) "محلول" else "قيد الحل",
                                        tint = if (solved) RawajSuccess else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    IconButton(
                                        onClick = { onDeleteAiChallenge(item.id) },
                                        modifier = Modifier.testTag("delete_ai_challenge_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "حذف التحدي المخصص",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun WeaknessDiagnosticGeneratorCard(
    profile: StudentWeaknessProfile,
    selectedTopic: DartSkillTopic?,
    onSelectTopic: (DartSkillTopic?) -> Unit,
    selectedDifficulty: String?,
    onSelectDifficulty: (String?) -> Unit,
    generatorState: ChallengeGeneratorUiState,
    onGenerateClick: () -> Unit
) {
    val isGenerating = generatorState is ChallengeGeneratorUiState.Generating
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "تشخيص مستواك ونقاط ضعفك",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = profile.diagnosticSummaryAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Skill Mastery Mini-Bars for top 3 prioritized topics
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                profile.weakTopics.take(3).forEach { report ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = report.topic.shortLabelAr + if (report.failedAttemptsCount > 0) " • يحتاج تقوية" else "",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (report.failedAttemptsCount > 0) RawajWarning else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${report.masteryPercent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (report.masteryPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = if (report.masteryPercent < 45) RawajWarning else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }

            // Topic selector chips
            Text(
                text = "المحور المستهدف للتحدي:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTopic == null,
                    onClick = { onSelectTopic(null) },
                    label = { Text("تلقائي (${profile.primaryWeakTopic.shortLabelAr})") },
                    modifier = Modifier.testTag("ai_topic_auto")
                )
                DartSkillTopic.entries.forEach { topic ->
                    FilterChip(
                        selected = selectedTopic == topic,
                        onClick = { onSelectTopic(topic) },
                        label = { Text(topic.shortLabelAr) },
                        modifier = Modifier.testTag("ai_topic_${topic.id}")
                    )
                }
            }

            // Difficulty selector chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الصعوبة:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val difficulties = listOf(null to "حسب مستواك", "سهل" to "سهل", "متوسط" to "متوسط", "متقدم" to "متقدم")
                difficulties.forEach { (value, label) ->
                    FilterChip(
                        selected = selectedDifficulty == value,
                        onClick = { onSelectDifficulty(value) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("ai_diff_${value ?: "auto"}")
                    )
                }
            }

            if (generatorState is ChallengeGeneratorUiState.Error) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RawajErrorContainer
                ) {
                    Text(
                        text = generatorState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = RawajError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }

            Button(
                onClick = onGenerateClick,
                enabled = !isGenerating,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("generate_ai_challenge_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("جاري تصميم تحدٍ مخصص وحالات الاختبار بالـ AI...")
                } else {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("ولّد تحدياً برمجياً مخصصاً بالذكاء الاصطناعي")
                }
            }
        }
    }
}

@Composable
private fun ActiveAiChallengeWorkspaceCard(
    challenge: AiPersonalizedChallenge,
    isSolved: Boolean,
    codeValue: TextFieldValue,
    onCodeValueChange: (TextFieldValue) -> Unit,
    showHint: Boolean,
    onToggleHint: () -> Unit,
    onResetCode: () -> Unit,
    autoTestState: AutoTestUiState,
    localQuickResult: AutomatedTestSuiteResult?,
    onRunAutomatedTests: () -> Unit,
    onRunQuickLocalCheck: () -> Unit
) {
    val isTesting = autoTestState is AutoTestUiState.Running
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.2.dp,
            if (isSolved) RawajSuccess.copy(alpha = 0.55f) else RawajCyan.copy(alpha = 0.45f)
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
                    StatusBadge(
                        text = challenge.weaknessTopicAr,
                        containerColor = RawajCyanContainer,
                        contentColor = RawajCyan,
                        icon = Icons.Default.AutoAwesome
                    )
                    StatusBadge(
                        text = challenge.difficultyAr,
                        containerColor = RawajGoldContainer,
                        contentColor = RawajGold
                    )
                }
                StatusBadge(
                    text = if (isSolved) "تم الاجتياز ✓" else "+${challenge.xpReward} XP",
                    containerColor = if (isSolved) RawajSuccessContainer else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (isSolved) RawajSuccess else MaterialTheme.colorScheme.primary,
                    icon = if (isSolved) Icons.Default.CheckCircle else Icons.Default.Bolt
                )
            }

            Text(
                text = challenge.titleAr,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            if (challenge.whyForYouAr.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RawajWarningContainer.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = "لماذا هذا التحدي لك؟ ${challenge.whyForYouAr}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Text(
                    text = challenge.promptAr,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                )
            }

            // Automated Test Cases Spec Preview
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FactCheck,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "حالات الاختبار التلقائي (${challenge.testCases.size}):",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    challenge.testCases.forEachIndexed { idx, tc ->
                        Text(
                            text = "${idx + 1}. ${tc.nameAr} — المتوقع: ${tc.expectedOutput}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onToggleHint,
                    modifier = Modifier.testTag("ai_challenge_toggle_hint_button")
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
                    modifier = Modifier.testTag("ai_challenge_reset_code_button")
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
                        text = challenge.hintAr,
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
                        modifier = Modifier.testTag("ai_challenge_token_$idx")
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = codeValue,
                    onValueChange = onCodeValueChange,
                    label = { Text("solution.dart — اكتب حلك للاختبار التلقائي") },
                    textStyle = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    ),
                    minLines = 7,
                    maxLines = 15,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_challenge_code_editor")
                )
            }

            // Automated Test Results Area
            when (autoTestState) {
                AutoTestUiState.Running -> {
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
                                text = "جاري تشغيل الاختبارات التلقائية (${challenge.testCases.size} حالات) والتحقق من المنطق...",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                is AutoTestUiState.Completed -> {
                    AutomatedTestSuiteResultCard(suite = autoTestState.result)
                }
                is AutoTestUiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RawajErrorContainer
                    ) {
                        Text(
                            text = autoTestState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = RawajError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        )
                    }
                }
                AutoTestUiState.Idle -> {
                    localQuickResult?.let { AutomatedTestSuiteResultCard(suite = it) }
                }
            }

            Button(
                onClick = onRunAutomatedTests,
                enabled = !isTesting,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("ai_challenge_run_autotest_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSolved) RawajSuccess else MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.FactCheck,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isSolved) {
                        "إعادة تشغيل الاختبار التلقائي"
                    } else {
                        "اختبار الحل تلقائياً واكسب +${challenge.xpReward} XP"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }

            OutlinedButton(
                onClick = onRunQuickLocalCheck,
                enabled = !isTesting,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("ai_challenge_quick_syntax_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.BugReport,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("فحص محلي سريع للصيغة والعناصر")
            }
        }
    }
}

@Composable
private fun AutomatedTestSuiteResultCard(suite: AutomatedTestSuiteResult) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("autotest_suite_result_card"),
        shape = RoundedCornerShape(16.dp),
        color = if (suite.allPassed) RawajSuccessContainer else RawajErrorContainer.copy(alpha = 0.72f),
        border = BorderStroke(
            1.dp,
            (if (suite.allPassed) RawajSuccess else RawajError).copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (suite.allPassed) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = if (suite.allPassed) RawajSuccess else RawajError,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "نتيجة الاختبار التلقائي: ${suite.passedCount}/${suite.totalCount}",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (suite.allPassed) RawajSuccess else RawajError,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(
                    text = "${suite.scorePercent}%",
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = if (suite.allPassed) RawajSuccess else RawajError
                )
            }

            Text(
                text = suite.summaryFeedbackAr,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            suite.caseResults.forEach { tc ->
                TestCaseResultRow(tc)
            }

            if (suite.simulatedConsoleOutput.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RawajCodeBg
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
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
                                text = "مخرجات التنفيذ:",
                                style = MaterialTheme.typography.labelSmall,
                                color = RawajCodeString
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = suite.simulatedConsoleOutput,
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
private fun TestCaseResultRow(tc: AutomatedTestCaseResult) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (tc.passed) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                contentDescription = if (tc.passed) "نجح" else "فشل",
                tint = if (tc.passed) RawajSuccess else RawajError,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(16.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = tc.nameAr,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                if (tc.reasonAr.isNotBlank()) {
                    Text(
                        text = tc.reasonAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!tc.passed && tc.expectedOutput.isNotBlank()) {
                    Text(
                        text = "المتوقع: ${tc.expectedOutput}" +
                            if (tc.actualOutput.isNotBlank()) " • الفعلي: ${tc.actualOutput}" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = RawajError
                    )
                }
            }
        }
    }
}
