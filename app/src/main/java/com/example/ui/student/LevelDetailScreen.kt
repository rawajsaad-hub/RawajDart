package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumGate
import com.example.data.curriculum.DartAssessments
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.DartLesson
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.LevelAssessmentQuiz
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.PracticalProjectSpec
import com.example.data.curriculum.YouTubeLinkHelper
import com.example.data.local.SavedStudentCode
import com.example.data.model.SavedCodeCategory
import com.example.ui.components.LockChip
import com.example.ui.components.StatusBadge
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajErrorContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelDetailScreen(
    level: LevelId,
    completedLessons: Set<String>,
    completedProjects: Set<String>,
    passedLevelQuizzes: Set<String>,
    savedCodes: Map<String, SavedStudentCode> = emptyMap(),
    lessonsByLevel: Map<LevelId, List<DartLesson>> = DartCurriculum.lessonsByLevel,
    levelProjects: Map<LevelId, PracticalProjectSpec> = DartCurriculum.levelProjects,
    levelQuizzes: Map<LevelId, LevelAssessmentQuiz> = DartAssessments.levelQuizzes,
    track: DiplomaTrack = DiplomaTrack.DART,
    prerequisiteUnlocked: Boolean = true,
    adminBypass: Boolean = false,
    onBack: () -> Unit,
    onOpenLesson: (DartLesson) -> Unit,
    onOpenProjectSpec: (PracticalProjectSpec) -> Unit,
    onOpenLevelQuiz: (LevelAssessmentQuiz) -> Unit
) {
    BackHandler { onBack() }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboardManager.current

    val isFlutterTrack = track == DiplomaTrack.FLUTTER
    val trackBadge = level.badgeForTrack(track)
    val trackSubtitle = level.subtitleForTrack(track)

    val isLevelUnlocked = CurriculumGate.isLevelUnlocked(
        level = level,
        completedLessons = completedLessons,
        completedProjects = completedProjects,
        lessonsByLevel = lessonsByLevel,
        levelProjects = levelProjects,
        prerequisiteUnlocked = prerequisiteUnlocked,
        adminBypass = adminBypass
    )
    val levelLessons = lessonsByLevel[level].orEmpty().sortedBy { it.orderInLevel }
    val doneInLevel = levelLessons.count { it.id in completedLessons }
    val levelProject = levelProjects[level]
    val isLevelProjectUnlocked = CurriculumGate.isLevelProjectUnlocked(
        level = level,
        completedLessons = completedLessons,
        completedProjects = completedProjects,
        lessonsByLevel = lessonsByLevel,
        levelProjects = levelProjects,
        prerequisiteUnlocked = prerequisiteUnlocked,
        adminBypass = adminBypass
    )
    val isProjectDone = levelProject?.id?.let { it in completedProjects } == true
    val levelQuiz = levelQuizzes[level]
    val isQuizPassed = levelQuiz?.id?.let { it in passedLevelQuizzes } == true
    val totalSteps = levelLessons.size + if (levelProject != null) 1 else 0
    val doneSteps = doneInLevel + if (isProjectDone) 1 else 0
    val levelProgress = if (totalSteps > 0) doneSteps.toFloat() / totalSteps else 0f

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "${track.shortTitleAr} • $trackBadge",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = level.titleAr,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("level_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة إلى الرئيسية"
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Level Summary & Progress Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isLevelUnlocked) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ) {
                                        Icon(
                                            imageVector = when {
                                                !isLevelUnlocked -> Icons.Default.Lock
                                                isFlutterTrack -> Icons.Default.Widgets
                                                else -> Icons.Default.Code
                                            },
                                            contentDescription = null,
                                            tint = if (isLevelUnlocked) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = if (isFlutterTrack) "Flutter • ${level.titleAr}" else level.titleAr,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = trackSubtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                StatusBadge(
                                    text = trackBadge,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "إنجاز المستوى: $doneInLevel/${levelLessons.size} دروس" +
                                            if (isProjectDone) " • المشروع منجز ✓" else "",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${(levelProgress * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { levelProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }

                            if (!isLevelUnlocked) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (isFlutterTrack && !prerequisiteUnlocked) {
                                                "دبلوم Flutter مغلق حالياً. أكمل دبلوم لغة Dart بالكامل (الدروس والمشاريع والمشروع الختامي) لفتح هذا المستوى."
                                            } else {
                                                "هذا المستوى مغلق حالياً. يجب إتمام جميع دروس ومشروع المستوى السابق لفتح الدروس."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Lessons Section Header
                item {
                    Text(
                        text = "دروس ${level.titleAr} (${levelLessons.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Sequential Lessons
                items(levelLessons, key = { it.id }) { lesson ->
                    val isCompleted = lesson.id in completedLessons
                    val isUnlocked = CurriculumGate.isLessonUnlocked(
                        lesson = lesson,
                        completedLessons = completedLessons,
                        completedProjects = completedProjects,
                        lessonsByLevel = lessonsByLevel,
                        levelProjects = levelProjects,
                        prerequisiteUnlocked = prerequisiteUnlocked,
                        adminBypass = adminBypass
                    )
                    val lessonSaved = savedCodes[
                        SavedStudentCode.buildEntryId(SavedCodeCategory.LESSON.raw, lesson.id)
                    ]
                    LevelLessonCard(
                        lesson = lesson,
                        isUnlocked = isUnlocked,
                        isCompleted = isCompleted,
                        hasSavedDraft = !isCompleted && lessonSaved != null,
                        hasTrainerNote = lessonSaved?.adminNote?.isNotBlank() == true,
                        onOpenVideo = { videoUrl ->
                            if (YouTubeLinkHelper.isValidYouTubeUrl(videoUrl)) {
                                runCatching {
                                    uriHandler.openUri(videoUrl)
                                }.onFailure {
                                    clipboard.setText(AnnotatedString(videoUrl))
                                    scope.launch {
                                        snackbarHostState.showSnackbar("تعذر فتح يوتيوب مباشرة، تم نسخ الرابط: $videoUrl")
                                    }
                                }
                            }
                        },
                        onClick = {
                            if (isUnlocked) {
                                onOpenLesson(lesson)
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (isFlutterTrack && !prerequisiteUnlocked) {
                                            "أكمل دبلوم لغة Dart بالكامل أولاً لفتح دروس دبلوم Flutter."
                                        } else {
                                            "يجب إتمام الدرس السابق والمستوى الحالي بالترتيب لفتح هذا الدرس."
                                        }
                                    )
                                }
                            }
                        }
                    )
                }

                // End-of-Level Practical Project
                if (levelProject != null) {
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "مشروع نهاية ${level.titleAr}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    item {
                        val projectSaved = savedCodes[
                            SavedStudentCode.buildEntryId(SavedCodeCategory.PROJECT.raw, levelProject.id)
                        ]
                        PracticalProjectBannerCard(
                            project = levelProject,
                            isUnlocked = isLevelProjectUnlocked,
                            isCompleted = isProjectDone,
                            hasSavedDraft = !isProjectDone && projectSaved != null,
                            hasTrainerNote = projectSaved?.adminNote?.isNotBlank() == true,
                            badgeLabel = "مشروع نهاية ${level.titleAr}",
                            onClick = {
                                if (isLevelProjectUnlocked) {
                                    onOpenProjectSpec(levelProject)
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "أكمل جميع دروس ${level.titleAr} أولاً لفتح مشروع نهاية المستوى."
                                        )
                                    }
                                }
                            }
                        )
                    }
                }

                // Level Assessment Quiz
                if (levelQuiz != null) {
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "الاختبار التقييمي للمستوى",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    item {
                        val quizSavedEntries = levelQuiz.questions.mapNotNull { q ->
                            savedCodes[SavedStudentCode.buildEntryId(SavedCodeCategory.QUIZ.raw, q.id)]
                        }
                        val quizSavedPassedCount = quizSavedEntries.count { it.passed }
                        val quizHasTrainerNote = quizSavedEntries.any { it.adminNote.isNotBlank() }
                        LevelAssessmentBannerCard(
                            quiz = levelQuiz,
                            isUnlocked = isLevelUnlocked,
                            isPassed = isQuizPassed,
                            savedSolvedCount = quizSavedPassedCount,
                            hasTrainerNote = quizHasTrainerNote,
                            onClick = {
                                if (isLevelUnlocked) {
                                    onOpenLevelQuiz(levelQuiz)
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (isFlutterTrack && !prerequisiteUnlocked) {
                                                "أكمل دبلوم لغة Dart بالكامل أولاً لفتح اختبارات دبلوم Flutter."
                                            } else {
                                                "افتح هذا المستوى أولاً بالانتهاء من المستوى السابق."
                                            }
                                        )
                                    }
                                }
                            }
                        )
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LevelLessonCard(
    lesson: DartLesson,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    hasSavedDraft: Boolean = false,
    hasTrainerNote: Boolean = false,
    onOpenVideo: (String) -> Unit = {},
    onClick: () -> Unit
) {
    val validVideoUrl = lesson.videoUrl?.takeIf { YouTubeLinkHelper.isValidYouTubeUrl(it) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("lesson_card_${lesson.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isCompleted -> RawajSuccess.copy(alpha = 0.45f)
                isUnlocked -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            }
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            color = when {
                                isCompleted -> RawajSuccess.copy(alpha = 0.14f)
                                validVideoUrl != null && isUnlocked -> RawajErrorContainer
                                isUnlocked -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            isCompleted -> Icons.Default.CheckCircle
                            validVideoUrl != null && isUnlocked -> Icons.Default.OndemandVideo
                            isUnlocked -> Icons.Default.PlayCircleFilled
                            else -> Icons.Default.Lock
                        },
                        contentDescription = null,
                        tint = when {
                            isCompleted -> RawajSuccess
                            validVideoUrl != null && isUnlocked -> RawajError
                            isUnlocked -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "الدرس ${lesson.orderInLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        LockChip(isUnlocked = isUnlocked, isCompleted = isCompleted)
                        if (validVideoUrl != null) {
                            StatusBadge(
                                text = "فيديو يوتيوب",
                                containerColor = RawajErrorContainer,
                                contentColor = RawajError,
                                icon = Icons.Default.OndemandVideo
                            )
                        }
                    }

                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = lesson.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (hasSavedDraft || hasTrainerNote) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (hasSavedDraft) {
                                StatusBadge(
                                    text = "مسودة محفوظة",
                                    containerColor = RawajCyanContainer,
                                    contentColor = RawajCyan,
                                    icon = Icons.Default.Edit
                                )
                            }
                            if (hasTrainerNote) {
                                StatusBadge(
                                    text = "ملاحظة مدرب",
                                    containerColor = RawajGoldContainer,
                                    contentColor = RawajGold,
                                    icon = Icons.Default.RateReview
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (validVideoUrl != null) {
                                "${lesson.durationMinutes} دقيقة • فيديو يوتيوب + مختبر كود"
                            } else {
                                "${lesson.durationMinutes} دقيقة • شرح موسع + مختبر كود"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (validVideoUrl != null && isUnlocked) {
                Surface(
                    onClick = { onOpenVideo(validVideoUrl) },
                    shape = RoundedCornerShape(12.dp),
                    color = RawajErrorContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, RawajError.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("level_open_youtube_${lesson.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayCircleFilled,
                            contentDescription = null,
                            tint = RawajError,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "مشاهدة الدرس على يوتيوب",
                            style = MaterialTheme.typography.labelLarge,
                            color = RawajError,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.weight(1f))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = YouTubeLinkHelper.displayLabel(validVideoUrl),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = RawajError.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "فتح على يوتيوب",
                            tint = RawajError,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PracticalProjectBannerCard(
    project: PracticalProjectSpec,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    hasSavedDraft: Boolean = false,
    hasTrainerNote: Boolean = false,
    badgeLabel: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("project_card_${project.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) {
                RawajCyanContainer.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            }
        ),
        border = BorderStroke(
            1.dp,
            if (isUnlocked) RawajCyan.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isUnlocked) RawajCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Default.RocketLaunch else Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUnlocked) RawajCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    LockChip(isUnlocked = isUnlocked, isCompleted = isCompleted)
                }
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = project.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (hasSavedDraft || hasTrainerNote) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (hasSavedDraft) {
                            StatusBadge(
                                text = "مسودة محفوظة",
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = RawajCyan,
                                icon = Icons.Default.Edit
                            )
                        }
                        if (hasTrainerNote) {
                            StatusBadge(
                                text = "ملاحظة مدرب",
                                containerColor = RawajGoldContainer,
                                contentColor = RawajGold,
                                icon = Icons.Default.RateReview
                            )
                        }
                    }
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LevelAssessmentBannerCard(
    quiz: LevelAssessmentQuiz,
    isUnlocked: Boolean,
    isPassed: Boolean,
    savedSolvedCount: Int = 0,
    hasTrainerNote: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("level_quiz_card_${quiz.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isPassed -> RawajSuccessContainer.copy(alpha = 0.65f)
                isUnlocked -> RawajGoldContainer.copy(alpha = 0.72f)
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            }
        ),
        border = BorderStroke(
            1.dp,
            when {
                isPassed -> RawajSuccess.copy(alpha = 0.5f)
                isUnlocked -> RawajGold.copy(alpha = 0.55f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = when {
                    isPassed -> RawajSuccess
                    isUnlocked -> RawajGold
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                }
            ) {
                Icon(
                    imageVector = when {
                        isPassed -> Icons.Default.CheckCircle
                        isUnlocked -> Icons.Default.Quiz
                        else -> Icons.Default.Lock
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusBadge(
                        text = if (isPassed) "تم الاجتياز ✓" else "+${quiz.xpReward} XP",
                        containerColor = if (isPassed) RawajSuccessContainer else MaterialTheme.colorScheme.surface,
                        contentColor = if (isPassed) RawajSuccess else RawajGold,
                        icon = if (isPassed) Icons.Default.CheckCircle else Icons.Default.Bolt
                    )
                    Text(
                        text = "${quiz.questions.size} مهام برمجية",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    if (!isPassed && savedSolvedCount > 0) {
                        StatusBadge(
                            text = "محلول $savedSolvedCount/${quiz.questions.size}",
                            containerColor = RawajCyanContainer,
                            contentColor = RawajCyan,
                            icon = Icons.Default.Edit
                        )
                    }
                    if (hasTrainerNote) {
                        StatusBadge(
                            text = "ملاحظة مدرب",
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = RawajGold,
                            icon = Icons.Default.RateReview
                        )
                    }
                }
                Text(
                    text = quiz.titleAr,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = quiz.descriptionAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
