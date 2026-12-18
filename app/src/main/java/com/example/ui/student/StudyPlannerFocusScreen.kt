package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.DartLesson
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.FocusPhase
import com.example.data.curriculum.FocusSessionPreset
import com.example.data.curriculum.PlannedDaySchedule
import com.example.data.curriculum.SmartStudyPlan
import com.example.data.curriculum.StudyAnalyticsEngine
import com.example.data.curriculum.StudyPace
import com.example.data.curriculum.StudyPlannerState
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyPlannerFocusScreen(
    plannerState: StudyPlannerState,
    studyPlan: SmartStudyPlan,
    onSelectPace: (StudyPace) -> Unit,
    onRecordFocusSession: (minutes: Int) -> Unit,
    onOpenLesson: (DartLesson) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Focus Timer, 1 = 7-Day Planner
    var preset by remember { mutableStateOf(FocusSessionPreset.CLASSIC_25) }
    var phase by remember { mutableStateOf(FocusPhase.FOCUS) }
    var totalSeconds by remember { mutableIntStateOf(FocusSessionPreset.CLASSIC_25.focusMinutes * 60) }
    var remainingSeconds by remember { mutableIntStateOf(FocusSessionPreset.CLASSIC_25.focusMinutes * 60) }
    var isRunning by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(isRunning, phase, preset) {
        while (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds == 0) {
                isRunning = false
                if (phase == FocusPhase.FOCUS) {
                    onRecordFocusSession(preset.focusMinutes)
                    phase = FocusPhase.BREAK
                    totalSeconds = preset.breakMinutes * 60
                    remainingSeconds = totalSeconds
                    snackbarHostState.showSnackbar("أتممت جلسة التركيز! خذ استراحة ${preset.breakMinutes} دقائق ☕")
                } else {
                    phase = FocusPhase.FOCUS
                    totalSeconds = preset.focusMinutes * 60
                    remainingSeconds = totalSeconds
                    snackbarHostState.showSnackbar("انتهت الاستراحة! جاهز لجلسة تركيز جديدة 🎯")
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "المخطط الذكي ومؤقت التركيز",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("planner_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "العودة",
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
            ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("مؤقت التركيز") },
                    icon = { Icon(Icons.Default.Timer, contentDescription = null) },
                    modifier = Modifier.testTag("tab_focus_timer")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("خطة 7 أيام") },
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                    modifier = Modifier.testTag("tab_study_plan")
                )
            }

            if (selectedTab == 0) {
                FocusTimerTab(
                    preset = preset,
                    phase = phase,
                    totalSeconds = totalSeconds,
                    remainingSeconds = remainingSeconds,
                    isRunning = isRunning,
                    plannerState = plannerState,
                    studyPlan = studyPlan,
                    onSelectPreset = { newPreset ->
                        isRunning = false
                        preset = newPreset
                        phase = FocusPhase.FOCUS
                        totalSeconds = newPreset.focusMinutes * 60
                        remainingSeconds = totalSeconds
                    },
                    onToggleStartPause = { isRunning = !isRunning },
                    onReset = {
                        isRunning = false
                        totalSeconds = if (phase == FocusPhase.FOCUS) preset.focusMinutes * 60 else preset.breakMinutes * 60
                        remainingSeconds = totalSeconds
                    },
                    onTogglePhase = {
                        isRunning = false
                        phase = if (phase == FocusPhase.FOCUS) FocusPhase.BREAK else FocusPhase.FOCUS
                        totalSeconds = if (phase == FocusPhase.FOCUS) preset.focusMinutes * 60 else preset.breakMinutes * 60
                        remainingSeconds = totalSeconds
                    },
                    onQuickLogElapsed = {
                        val elapsedMin = ((totalSeconds - remainingSeconds) / 60).coerceAtLeast(1)
                        val logMinutes = if (remainingSeconds == totalSeconds) preset.focusMinutes else elapsedMin
                        isRunning = false
                        onRecordFocusSession(logMinutes)
                        phase = FocusPhase.BREAK
                        totalSeconds = preset.breakMinutes * 60
                        remainingSeconds = totalSeconds
                        scope.launch {
                            snackbarHostState.showSnackbar("تم تسجيل $logMinutes دقيقة تركيز لهدف اليوم ✓")
                        }
                    },
                    onOpenNextLesson = onOpenLesson
                )
            } else {
                SmartStudyPlanTab(
                    studyPlan = studyPlan,
                    onSelectPace = onSelectPace,
                    onOpenLesson = onOpenLesson
                )
            }
            }
        }
    }
}

@Composable
private fun FocusTimerTab(
    preset: FocusSessionPreset,
    phase: FocusPhase,
    totalSeconds: Int,
    remainingSeconds: Int,
    isRunning: Boolean,
    plannerState: StudyPlannerState,
    studyPlan: SmartStudyPlan,
    onSelectPreset: (FocusSessionPreset) -> Unit,
    onToggleStartPause: () -> Unit,
    onReset: () -> Unit,
    onTogglePhase: () -> Unit,
    onQuickLogElapsed: () -> Unit,
    onOpenNextLesson: (DartLesson) -> Unit
) {
    val progress = if (totalSeconds <= 0) 0f else (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formattedClock = "%02d:%02d".format(mins, secs)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Preset Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FocusSessionPreset.entries.forEach { itemPreset ->
                    FilterChip(
                        selected = preset == itemPreset,
                        onClick = { onSelectPreset(itemPreset) },
                        label = {
                            Text(
                                text = itemPreset.labelAr,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("focus_preset_${itemPreset.id}")
                    )
                }
            }
        }

        // Main Pomodoro Ring Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("focus_timer_stage_card"),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (phase == FocusPhase.FOCUS) MaterialTheme.colorScheme.primary.copy(alpha = 0.28f) else RawajSuccess.copy(alpha = 0.35f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StatusBadge(
                        text = if (phase == FocusPhase.FOCUS) "وضع التركيز العميق • ${preset.focusMinutes} دقيقة" else "استراحة قصيرة • ${preset.breakMinutes} دقائق",
                        containerColor = if (phase == FocusPhase.FOCUS) MaterialTheme.colorScheme.primaryContainer else RawajSuccessContainer,
                        contentColor = if (phase == FocusPhase.FOCUS) MaterialTheme.colorScheme.primary else RawajSuccess,
                        icon = if (phase == FocusPhase.FOCUS) Icons.Default.SelfImprovement else Icons.Default.Coffee
                    )

                    val ringColor = if (phase == FocusPhase.FOCUS) RawajPlum else RawajSuccess
                    val trackColor = ringColor.copy(alpha = 0.14f)

                    Box(
                        modifier = Modifier.size(210.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokePx = 14.dp.toPx()
                            val inset = strokePx / 2f
                            val arcSize = Size(size.width - strokePx, size.height - strokePx)
                            val topLeft = Offset(inset, inset)
                            drawArc(
                                color = trackColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = ringColor,
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = formattedClock,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 44.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isRunning) "جارٍ العد التنازلي..." else phase.labelAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Primary Start / Pause + Reset row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onToggleStartPause,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .heightIn(min = 50.dp)
                                .testTag("focus_start_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (isRunning) "إيقاف مؤقت" else "ابدأ الجلسة")
                        }
                        OutlinedButton(
                            onClick = onReset,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("focus_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Replay,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("إعادة")
                        }
                    }

                    // Secondary actions: Switch phase or log completed focus session
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onTogglePhase,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("focus_switch_phase_button")
                        ) {
                            Text(
                                text = if (phase == FocusPhase.FOCUS) "انتقل للاستراحة" else "العودة للتركيز",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (phase == FocusPhase.FOCUS) {
                            FilledTonalButton(
                                onClick = onQuickLogElapsed,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("focus_log_session_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "إتمام وتسجيل",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Goal Progress Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("focus_daily_goal_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    if (studyPlan.isTodayGoalMet) RawajSuccess.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "هدف التركيز اليومي (${studyPlan.pace.labelAr})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        StatusBadge(
                            text = "${studyPlan.todayFocusMinutes} / ${studyPlan.pace.dailyTargetMinutes} د",
                            containerColor = if (studyPlan.isTodayGoalMet) RawajSuccessContainer else RawajGoldContainer,
                            contentColor = if (studyPlan.isTodayGoalMet) RawajSuccess else RawajGold,
                            icon = if (studyPlan.isTodayGoalMet) Icons.Default.CheckCircle else Icons.Default.LocalFireDepartment
                        )
                    }
                    LinearProgressIndicator(
                        progress = { studyPlan.todayGoalProgressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (studyPlan.isTodayGoalMet) RawajSuccess else RawajPlum,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        text = "إجمالي الجلسات المكتملة: ${plannerState.completedFocusSessions} جلسة • المجموع الكلي: ${StudyAnalyticsEngine.formatStudyDurationAr(plannerState.totalFocusMinutes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Next Lesson Quick Focus Card
        studyPlan.nextLessonToFocus?.let { nextLesson ->
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenNextLesson(nextLesson) }
                        .testTag("focus_next_lesson_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = RawajCyanContainer.copy(alpha = 0.55f)),
                    border = BorderStroke(1.dp, RawajCyan.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RawajCyan.copy(alpha = 0.18f)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = RawajCyan,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(22.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "درسك التالي للتركيز الآن",
                                style = MaterialTheme.typography.labelMedium,
                                color = RawajCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = nextLesson.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${if (nextLesson.track == DiplomaTrack.FLUTTER) "Flutter" else "Dart"} • ${nextLesson.levelId.titleAr} • ${nextLesson.durationMinutes} د",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "فتح الدرس",
                            tint = RawajCyan
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun SmartStudyPlanTab(
    studyPlan: SmartStudyPlan,
    onSelectPace: (StudyPace) -> Unit,
    onOpenLesson: (DartLesson) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Forecast Hero Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("planner_forecast_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(RawajPlumDeep, RawajPlum, RawajPlumVibrant)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Flag,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "توقّع إتمام الدبلومين",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Text(
                            text = if (studyPlan.remainingLessonsCount == 0) {
                                "تهانينا! أنهيت جميع دروس Dart و Flutter بنجاح 🎉"
                            } else {
                                "على الوتيرة «${studyPlan.pace.labelAr}» (${studyPlan.pace.dailyTargetMinutes} د/يوم)، ستنهي الـ ${studyPlan.remainingLessonsCount} درساً المتبقية خلال حوالي ${studyPlan.estimatedDaysToGraduate} يوماً."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusBadge(
                                text = "${studyPlan.remainingLessonsCount} درس متبقٍ",
                                containerColor = Color.White.copy(alpha = 0.18f),
                                contentColor = Color.White,
                                icon = Icons.AutoMirrored.Filled.MenuBook
                            )
                            StatusBadge(
                                text = StudyAnalyticsEngine.formatStudyDurationAr(studyPlan.remainingMinutes),
                                containerColor = RawajGoldContainer.copy(alpha = 0.95f),
                                contentColor = RawajGold,
                                icon = Icons.Default.Schedule
                            )
                        }
                    }
                }
            }
        }

        // Pace Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "اختر وتيرة الدراسة اليومية",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudyPace.entries.forEach { pace ->
                        val selected = studyPlan.pace == pace
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectPace(pace) }
                                .testTag("planner_pace_${pace.id}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = pace.labelAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${pace.dailyTargetMinutes} د/يوم",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7-Day Schedule Cards
        if (studyPlan.upcomingWeek.isNotEmpty()) {
            item {
                Text(
                    text = "جدول الأيام السبعة القادمة",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            items(studyPlan.upcomingWeek, key = { it.dayNumber }) { daySchedule ->
                PlannedDayCard(
                    schedule = daySchedule,
                    onOpenLesson = onOpenLesson
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun PlannedDayCard(
    schedule: PlannedDaySchedule,
    onOpenLesson: (DartLesson) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("planner_day_${schedule.dayNumber}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (schedule.dayNumber == 1) RawajCyan.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = schedule.dayLabelAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (schedule.dayNumber == 1) RawajCyan else MaterialTheme.colorScheme.primary
                )
                StatusBadge(
                    text = "${schedule.estimatedMinutes} دقيقة",
                    containerColor = RawajCyanContainer,
                    contentColor = RawajCyan,
                    icon = Icons.Default.Schedule
                )
            }

            schedule.plannedLessons.forEachIndexed { idx, lesson ->
                if (idx > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenLesson(lesson) }
                        .heightIn(min = 48.dp)
                        .padding(vertical = 4.dp)
                        .testTag("planner_lesson_${lesson.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${if (lesson.track == DiplomaTrack.FLUTTER) "Flutter" else "Dart"} • ${lesson.levelId.titleAr} • ${lesson.durationMinutes} د",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "فتح الدرس",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "💡 ${schedule.reviewTipAr}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
