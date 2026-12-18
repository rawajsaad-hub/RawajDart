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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumSearchEngine
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.FlutterCheatSheetCatalog
import com.example.data.curriculum.GamificationSummary
import com.example.data.curriculum.LessonStudyNote
import com.example.data.curriculum.StudyAnalyticsEngine
import com.example.data.curriculum.StudyAnalyticsSummary
import com.example.data.curriculum.TrackLevelBreakdown
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudyNoteEditorBottomSheet
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajPlum
import com.example.ui.theme.RawajPlumDeep
import com.example.ui.theme.RawajPlumVibrant
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyNotesAndAnalyticsScreen(
    analytics: StudyAnalyticsSummary,
    gamificationSummary: GamificationSummary,
    notes: List<LessonStudyNote>,
    initialTab: Int = 0, // 0 = Analytics, 1 = Notes
    onUpdateNote: (note: LessonStudyNote, content: String, isPinned: Boolean) -> Unit,
    onTogglePin: (lessonId: String) -> Unit,
    onDeleteNote: (lessonId: String) -> Unit,
    onOpenLessonById: (lessonId: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var noteSearchQuery by remember { mutableStateOf("") }
    var noteTrackFilter by remember { mutableStateOf<DiplomaTrack?>(null) }
    var onlyPinnedNotes by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<LessonStudyNote?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current

    val filteredNotes = remember(notes, noteSearchQuery, noteTrackFilter, onlyPinnedNotes) {
        val norm = CurriculumSearchEngine.normalizeForSearch(noteSearchQuery)
        notes.filter { note ->
            val matchesTrack = noteTrackFilter == null || note.track == noteTrackFilter
            val matchesPin = !onlyPinnedNotes || note.isPinned
            val matchesQuery = norm.isBlank() ||
                norm in CurriculumSearchEngine.normalizeForSearch("${note.lessonTitleAr} ${note.content}")
            matchesTrack && matchesPin && matchesQuery
        }.sortedWith(
            compareByDescending<LessonStudyNote> { it.isPinned }
                .thenByDescending { it.updatedAtMillis }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "الملاحظات وتحليلات التقدم",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("notes_analytics_back_button")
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
                    text = { Text("تحليلات التقدم") },
                    icon = { Icon(Icons.Default.Analytics, contentDescription = null) },
                    modifier = Modifier.testTag("tab_study_analytics")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("دفتر الملاحظات (${notes.size})") },
                    icon = { Icon(Icons.Default.EditNote, contentDescription = null) },
                    modifier = Modifier.testTag("tab_study_notes")
                )
            }

            if (selectedTab == 0) {
                AnalyticsDashboardTab(
                    analytics = analytics,
                    gamificationSummary = gamificationSummary,
                    onOpenRecommendedLesson = onOpenLessonById,
                    onCopyReport = {
                        val report = StudyAnalyticsEngine.buildPlainTextReport(
                            summary = analytics,
                            xp = gamificationSummary.totalXp,
                            streakDays = gamificationSummary.effectiveStreakDays
                        )
                        clipboard.setText(AnnotatedString(report))
                        scope.launch {
                            snackbarHostState.showSnackbar("تم نسخ تقرير التقدم الدراسي بنجاح ✓")
                        }
                    }
                )
            } else {
                PersonalNotesTab(
                    notes = filteredNotes,
                    totalNotesCount = notes.size,
                    searchQuery = noteSearchQuery,
                    onSearchChange = { noteSearchQuery = it },
                    trackFilter = noteTrackFilter,
                    onTrackFilterChange = { noteTrackFilter = it },
                    onlyPinned = onlyPinnedNotes,
                    onToggleOnlyPinned = { onlyPinnedNotes = !onlyPinnedNotes },
                    onEditNote = { editingNote = it },
                    onTogglePin = onTogglePin,
                    onDeleteNote = onDeleteNote,
                    onOpenLesson = onOpenLessonById
                )
            }
            }
        }
    }

    editingNote?.let { note ->
        StudyNoteEditorBottomSheet(
            lessonTitleAr = note.lessonTitleAr,
            initialContent = note.content,
            initialPinned = note.isPinned,
            hasExistingNote = true,
            onSave = { content, pinned ->
                onUpdateNote(note, content, pinned)
            },
            onDelete = { onDeleteNote(note.lessonId) },
            onDismiss = { editingNote = null }
        )
    }
}

@Composable
private fun AnalyticsDashboardTab(
    analytics: StudyAnalyticsSummary,
    gamificationSummary: GamificationSummary,
    onOpenRecommendedLesson: (String) -> Unit,
    onCopyReport: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hero Readiness Gauge Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analytics_readiness_hero_card"),
                shape = RoundedCornerShape(24.dp),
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ReadinessRingGauge(
                            percent = analytics.overallReadinessPercent,
                            modifier = Modifier.size(92.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "مؤشر الجاهزية الشاملة",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = analytics.readinessTierAr,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(
                                    text = StudyAnalyticsEngine.formatStudyDurationAr(analytics.estimatedStudyMinutesCompleted),
                                    containerColor = Color.White.copy(alpha = 0.18f),
                                    contentColor = Color.White,
                                    icon = Icons.Default.Schedule
                                )
                                StatusBadge(
                                    text = "${gamificationSummary.totalXp} XP",
                                    containerColor = RawajGoldContainer.copy(alpha = 0.95f),
                                    contentColor = RawajGold,
                                    icon = Icons.Default.Bolt
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Smart Next Recommendation Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analytics_next_step_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = RawajCyanContainer.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, RawajCyan.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TipsAndUpdates,
                            contentDescription = null,
                            tint = RawajCyan
                        )
                        Text(
                            text = "خطوتك التالية الموصى بها",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = RawajCyan
                        )
                    }
                    Text(
                        text = analytics.nextRecommendedActionAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    analytics.nextRecommendedLessonId?.let { lessonId ->
                        Button(
                            onClick = { onOpenRecommendedLesson(lessonId) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("analytics_open_recommended_lesson_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("ابدأ الدرس الموصى به الآن")
                        }
                    }
                }
            }
        }

        // 3. Dart 3 Diploma Track Breakdown
        item {
            TrackBreakdownCard(
                title = "دبلوم Dart 3 الكامل",
                completedLessons = analytics.dartCompletedLessons,
                totalLessons = analytics.dartTotalLessons,
                levels = analytics.dartLevels,
                capstoneDone = analytics.dartCapstoneDone,
                accentColor = MaterialTheme.colorScheme.primary
            )
        }

        // 4. Flutter Diploma Track Breakdown
        item {
            TrackBreakdownCard(
                title = "دبلوم Flutter الاحترافي",
                completedLessons = analytics.flutterCompletedLessons,
                totalLessons = analytics.flutterTotalLessons,
                levels = analytics.flutterLevels,
                capstoneDone = analytics.flutterCapstoneDone,
                accentColor = RawajCyan
            )
        }

        // 5. Skill Mastery 2x2 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "توزيع المهارات والأدوات",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SkillStatTile(
                        title = "مقابلات العمل",
                        value = "${analytics.masteredInterviewsCount}/${analytics.totalInterviewsCount}",
                        subtitle = analytics.averageInterviewAiScore?.let {
                            "متوسط AI: ${"%.1f".format(it)}/10"
                        } ?: "ابدأ التقييم الذكي",
                        icon = Icons.Default.WorkOutline,
                        tint = RawajCyan,
                        containerColor = RawajCyanContainer,
                        modifier = Modifier.weight(1f)
                    )
                    SkillStatTile(
                        title = "بطاقات المراجعة",
                        value = "${analytics.masteredFlashcardsCount}/${analytics.totalFlashcardsCount}",
                        subtitle = "${analytics.dueFlashcardsCount} مستحقة اليوم",
                        icon = Icons.Default.Style,
                        tint = RawajPlum,
                        containerColor = RawajPlum.copy(alpha = 0.14f),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SkillStatTile(
                        title = "ملاحظاتي الشخصية",
                        value = "${analytics.notesCount}",
                        subtitle = "${analytics.pinnedNotesCount} ملاحظة مثبتة",
                        icon = Icons.Default.EditNote,
                        tint = RawajGold,
                        containerColor = RawajGoldContainer,
                        modifier = Modifier.weight(1f)
                    )
                    SkillStatTile(
                        title = "مرجع Flutter",
                        value = "${analytics.bookmarkedCheatSheetsCount}/${FlutterCheatSheetCatalog.allItems.size}",
                        subtitle = "عناصر محفوظة بالمفضلة",
                        icon = Icons.Default.Bookmark,
                        tint = RawajSuccess,
                        containerColor = RawajSuccessContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 6. Export / Copy Progress Summary
        item {
            FilledTonalButton(
                onClick = onCopyReport,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("analytics_copy_report_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("نسخ تقرير التقدم الدراسي للمشاركة")
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun ReadinessRingGauge(
    percent: Int,
    modifier: Modifier = Modifier
) {
    val clamped = percent.coerceIn(0, 100)
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 10.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = Color.White.copy(alpha = 0.22f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = RawajCyan,
                startAngle = -90f,
                sweepAngle = 360f * (clamped / 100f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$clamped%",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = "جاهزية",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun TrackBreakdownCard(
    title: String,
    completedLessons: Int,
    totalLessons: Int,
    levels: List<TrackLevelBreakdown>,
    capstoneDone: Boolean,
    accentColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                StatusBadge(
                    text = "$completedLessons / $totalLessons درس",
                    containerColor = accentColor.copy(alpha = 0.14f),
                    contentColor = accentColor
                )
            }

            levels.forEach { lv ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lv.levelId.titleAr,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${lv.completedLessons}/${lv.totalLessons}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (lv.quizPassed) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "اجتاز اختبار المستوى",
                                    tint = RawajSuccess,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { lv.progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = accentColor,
                        trackColor = accentColor.copy(alpha = 0.14f)
                    )
                }
            }

            if (capstoneDone) {
                StatusBadge(
                    text = "مشروع التخرج النهائي مكتمل ✓",
                    containerColor = RawajSuccessContainer,
                    contentColor = RawajSuccess,
                    icon = Icons.Default.CheckCircle
                )
            }
        }
    }
}

@Composable
private fun SkillStatTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = containerColor
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(18.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PersonalNotesTab(
    notes: List<LessonStudyNote>,
    totalNotesCount: Int,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    trackFilter: DiplomaTrack?,
    onTrackFilterChange: (DiplomaTrack?) -> Unit,
    onlyPinned: Boolean,
    onToggleOnlyPinned: () -> Unit,
    onEditNote: (LessonStudyNote) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onOpenLesson: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("notes_search_input"),
                placeholder = { Text("ابحث داخل ملاحظاتك الشخصية...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.testTag("notes_clear_search_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "مسح البحث")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = trackFilter == null && !onlyPinned,
                    onClick = {
                        onTrackFilterChange(null)
                        if (onlyPinned) onToggleOnlyPinned()
                    },
                    label = { Text("الكل ($totalNotesCount)") },
                    modifier = Modifier.testTag("notes_filter_all")
                )
                FilterChip(
                    selected = onlyPinned,
                    onClick = onToggleOnlyPinned,
                    label = { Text("المثبتة") },
                    leadingIcon = {
                        Icon(
                            imageVector = if (onlyPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("notes_filter_pinned")
                )
                FilterChip(
                    selected = trackFilter == DiplomaTrack.DART,
                    onClick = {
                        onTrackFilterChange(if (trackFilter == DiplomaTrack.DART) null else DiplomaTrack.DART)
                    },
                    label = { Text("Dart 3") },
                    modifier = Modifier.testTag("notes_filter_dart")
                )
                FilterChip(
                    selected = trackFilter == DiplomaTrack.FLUTTER,
                    onClick = {
                        onTrackFilterChange(if (trackFilter == DiplomaTrack.FLUTTER) null else DiplomaTrack.FLUTTER)
                    },
                    label = { Text("Flutter") },
                    modifier = Modifier.testTag("notes_filter_flutter")
                )
            }
        }

        if (notes.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notes_empty_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = if (totalNotesCount == 0) {
                                "دفتر ملاحظاتك فارغ حالياً"
                            } else {
                                "لا توجد ملاحظات مطابقة للبحث"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (totalNotesCount == 0) {
                                "افتح أي درس في Dart أو Flutter واضغط على أيقونة الملاحظة بالأعلى لتدوين ملخصاتك الشخصية وحفظها هنا."
                            } else {
                                "جرّب كلمة أخرى أو أزل الفلاتر لعرض جميع ملاحظاتك."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(notes, key = { it.lessonId }) { note ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEditNote(note) }
                        .testTag("study_note_card_${note.lessonId}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (note.isPinned) RawajGold.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatusBadge(
                                text = "${if (note.track == DiplomaTrack.FLUTTER) "Flutter" else "Dart"} • ${note.levelId.titleAr}",
                                containerColor = if (note.track == DiplomaTrack.FLUTTER) RawajCyanContainer else MaterialTheme.colorScheme.primaryContainer,
                                contentColor = if (note.track == DiplomaTrack.FLUTTER) RawajCyan else MaterialTheme.colorScheme.primary
                            )
                            Row {
                                IconButton(
                                    onClick = { onTogglePin(note.lessonId) },
                                    modifier = Modifier.testTag("study_note_pin_${note.lessonId}")
                                ) {
                                    Icon(
                                        imageVector = if (note.isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                                        contentDescription = if (note.isPinned) "إلغاء التثبيت" else "تثبيت الملاحظة",
                                        tint = if (note.isPinned) RawajGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteNote(note.lessonId) },
                                    modifier = Modifier.testTag("study_note_delete_${note.lessonId}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "حذف الملاحظة",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Text(
                            text = note.lessonTitleAr,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )

                        Text(
                            text = note.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = 8.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { onEditNote(note) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("study_note_edit_${note.lessonId}")
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("تعديل")
                            }
                            FilledTonalButton(
                                onClick = { onOpenLesson(note.lessonId) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("study_note_open_lesson_${note.lessonId}")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("افتح الدرس")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
