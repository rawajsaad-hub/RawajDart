package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.CurriculumGate
import com.example.data.curriculum.DartLesson
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.LevelAssessmentQuiz
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.LiveLabMode
import com.example.data.curriculum.MultiTrackCurriculum
import com.example.data.curriculum.PracticalProjectSpec
import com.example.ui.components.AppAssetImage
import com.example.ui.components.StatusBadge
import com.example.ui.components.assetImagePath
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajPlum
import com.example.ui.theme.RawajPlumDeep
import com.example.ui.theme.RawajPlumVibrant
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import kotlinx.coroutines.launch

fun DiplomaTrack.accentColor(): Color = when (this) {
    DiplomaTrack.DART -> Color(0xFF0175C2)
    DiplomaTrack.FLUTTER -> Color(0xFF0288D1)
    DiplomaTrack.HTML -> Color(0xFFE34F26)
    DiplomaTrack.CSS -> Color(0xFF1572B6)
    DiplomaTrack.BOOTSTRAP -> Color(0xFF7952B3)
    DiplomaTrack.JAVASCRIPT -> Color(0xFFD99B00)
    DiplomaTrack.KOTLIN -> Color(0xFF7F52FF)
    DiplomaTrack.PYTHON -> Color(0xFF3776AB)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiplomaTrackHubScreen(
    track: DiplomaTrack,
    completedLessons: Set<String>,
    completedProjects: Set<String>,
    passedLevelQuizzes: Set<String>,
    liveDartLessons: Map<LevelId, List<DartLesson>>,
    liveDartQuizzes: Map<LevelId, LevelAssessmentQuiz>,
    onBack: () -> Unit,
    onOpenLevel: (LevelId) -> Unit,
    onOpenLesson: (DartLesson) -> Unit,
    onOpenProject: (PracticalProjectSpec) -> Unit,
    onOpenQuiz: (LevelAssessmentQuiz) -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenDartSandbox: () -> Unit,
    onOpenFlutterCheatSheet: () -> Unit,
    onOpenProjectsBoard: () -> Unit,
    onOpenCertificate: () -> Unit = {},
    onOpenLiveLab: (LiveLabMode) -> Unit = {},
    isAdmin: Boolean = false,
    isTrackUnrestricted: Boolean = false,
    adminToggleLoading: Boolean = false,
    onToggleTrackUnrestricted: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    BackHandler(onBack = onBack)

    val scope = rememberCoroutineScope()

    val lessonsByLevel = remember(track, liveDartLessons) {
        MultiTrackCurriculum.lessonsByLevel(track, liveDartLessons)
    }
    val levelProjects = remember(track) { MultiTrackCurriculum.levelProjects(track) }
    val capstone = remember(track) { MultiTrackCurriculum.diplomaCapstone(track) }
    val levelQuizzes = remember(track, liveDartQuizzes) {
        MultiTrackCurriculum.levelQuizzes(track, liveDartQuizzes)
    }
    val allLessons = remember(lessonsByLevel) {
        LevelId.entries.flatMap { lessonsByLevel[it].orEmpty() }
    }
    val totalLessons = allLessons.size
    val doneLessons = allLessons.count { it.id in completedLessons }
    val trackProjectIds = remember(levelProjects, capstone) {
        levelProjects.values.map { it.id } + capstone.id
    }
    val doneProjects = trackProjectIds.count { it in completedProjects }
    val totalSteps = (totalLessons + trackProjectIds.size).coerceAtLeast(1)
    val progressRatio = ((doneLessons + doneProjects).toFloat() / totalSteps).coerceIn(0f, 1f)
    val progressPercent = (progressRatio * 100).toInt()

    val nextLesson = remember(allLessons, completedLessons) {
        allLessons.firstOrNull { it.id !in completedLessons } ?: allLessons.firstOrNull()
    }
    val isCapstoneUnlocked = remember(
        completedLessons,
        completedProjects,
        lessonsByLevel,
        levelProjects,
        isTrackUnrestricted
    ) {
        CurriculumGate.isCapstoneUnlocked(
            completedLessons = completedLessons,
            completedProjects = completedProjects,
            lessonsByLevel = lessonsByLevel,
            levelProjects = levelProjects,
            prerequisiteUnlocked = true,
            adminBypass = isTrackUnrestricted
        )
    }
    val accent = track.accentColor()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = track.titleAr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${track.cardTitleEn} • $doneLessons من $totalLessons درس",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("diploma_hub_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة للرئيسية"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = RawajPlumDeep,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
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
                    .widthIn(max = 920.dp)
                    .testTag("diploma_hub_list_${track.id}"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Branded Diploma Hero Card
                item {
                    Card(
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(RawajPlumDeep, RawajPlum, Color(0xFF280333))
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = Color.White,
                                        shadowElevation = 4.dp,
                                        modifier = Modifier.size(76.dp)
                                    ) {
                                        AppAssetImage(
                                            assetPath = track.assetImagePath(),
                                            contentDescription = track.titleAr,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(6.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color.White.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = "${track.cardTitleEn} • ${track.cardSubtitleAr}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Text(
                                            text = track.titleAr,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = track.subtitleAr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.88f)
                                        )
                                    }
                                }

                                // Progress Strip
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White.copy(alpha = 0.12f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "تقدمك في الدبلوم: $doneLessons/$totalLessons درس • $doneProjects/${trackProjectIds.size} مشاريع",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "$progressPercent%",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = RawajGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { progressRatio },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(7.dp)
                                                .clip(RoundedCornerShape(50)),
                                            color = RawajGold,
                                            trackColor = Color.White.copy(alpha = 0.22f)
                                        )
                                    }
                                }

                                // Primary & Secondary Hero Action Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            if (nextLesson != null) onOpenLesson(nextLesson)
                                            else onOpenLevel(LevelId.BEGINNER)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = RawajPlumDeep
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("diploma_hub_start_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (doneLessons == 0) "ابدأ الدبلوم الآن" else "واصل التعلم",
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = onOpenAiTutor,
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("diploma_hub_ai_tutor_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "المعلّم الذكي",
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Admin Unrestricted Track Control (visible to authorized admins; subtle badge for students when open)
                if (isAdmin) {
                    item(key = "admin_track_access_control_${track.id}") {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isTrackUnrestricted) {
                                    RawajSuccessContainer.copy(alpha = 0.65f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                1.2.dp,
                                if (isTrackUnrestricted) RawajSuccess.copy(alpha = 0.5f) else RawajGold.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                val isCompact = maxWidth < 380.dp
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (isTrackUnrestricted) RawajSuccess.copy(alpha = 0.16f) else RawajPlum.copy(alpha = 0.12f),
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.AdminPanelSettings,
                                                    contentDescription = "تحكم الإدارة",
                                                    tint = if (isTrackUnrestricted) RawajSuccess else RawajPlum,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = if (isTrackUnrestricted) {
                                                    "المسار مفتوح بالكامل دون قيود"
                                                } else {
                                                    "تحكم الإدارة بفتح المسار"
                                                },
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = if (isTrackUnrestricted) {
                                                    "جميع المستويات والدروس والمشاريع والاختبارات متاحة الآن."
                                                } else {
                                                    "القيود التسلسلية مفعّلة حالياً حسب الترتيب المعتاد."
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (!isCompact) {
                                            Button(
                                                onClick = onToggleTrackUnrestricted,
                                                enabled = !adminToggleLoading,
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isTrackUnrestricted) RawajPlumDeep else RawajGold,
                                                    contentColor = if (isTrackUnrestricted) Color.White else RawajPlumDeep
                                                ),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("diploma_hub_admin_unlock_toggle")
                                            ) {
                                                if (adminToggleLoading) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(16.dp),
                                                        strokeWidth = 2.dp,
                                                        color = if (isTrackUnrestricted) Color.White else RawajPlumDeep
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = if (isTrackUnrestricted) Icons.Default.Lock else Icons.Default.LockOpen,
                                                        contentDescription = if (isTrackUnrestricted) "إغلاق المسار" else "فتح المسار بالكامل",
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = if (isTrackUnrestricted) "إغلاق المسار" else "فتح المسار",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }

                                    if (isCompact) {
                                        Button(
                                            onClick = onToggleTrackUnrestricted,
                                            enabled = !adminToggleLoading,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isTrackUnrestricted) RawajPlumDeep else RawajGold,
                                                contentColor = if (isTrackUnrestricted) Color.White else RawajPlumDeep
                                            ),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("diploma_hub_admin_unlock_toggle")
                                        ) {
                                            if (adminToggleLoading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp,
                                                    color = if (isTrackUnrestricted) Color.White else RawajPlumDeep
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = if (isTrackUnrestricted) Icons.Default.Lock else Icons.Default.LockOpen,
                                                    contentDescription = if (isTrackUnrestricted) "إغلاق المسار" else "فتح المسار بالكامل",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (isTrackUnrestricted) "إغلاق المسار واستعادة القيود" else "فتح المسار بالكامل دون قيود",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (isTrackUnrestricted) {
                    item(key = "track_unrestricted_banner_${track.id}") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = RawajSuccessContainer.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, RawajSuccess.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LockOpen,
                                    contentDescription = "المسار مفتوح بالكامل",
                                    tint = RawajSuccess,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "هذا المسار مفتوح بالكامل دون قيود حالياً بإذن الإدارة.",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // 2. Track Quick Tools Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (track == DiplomaTrack.DART) {
                            TrackToolChipCard(
                                title = "مختبر Dart الحر",
                                subtitle = "اكتب وجرّب الكود",
                                icon = Icons.Default.Terminal,
                                tint = RawajPlum,
                                onClick = onOpenDartSandbox,
                                modifier = Modifier.weight(1f)
                            )
                        } else if (track == DiplomaTrack.FLUTTER) {
                            TrackToolChipCard(
                                title = "مرجع Widgets السريع",
                                subtitle = "24 مكوّن جاهز",
                                icon = Icons.Default.Widgets,
                                tint = RawajCyan,
                                onClick = onOpenFlutterCheatSheet,
                                modifier = Modifier.weight(1f)
                            )
                        } else if (track == DiplomaTrack.HTML ||
                            track == DiplomaTrack.CSS ||
                            track == DiplomaTrack.BOOTSTRAP ||
                            track == DiplomaTrack.JAVASCRIPT
                        ) {
                            TrackToolChipCard(
                                title = "معاينة الويب الحية",
                                subtitle = "جرّب ${track.cardTitleEn} فوراً",
                                icon = Icons.Default.Visibility,
                                tint = accent,
                                onClick = { onOpenLiveLab(LiveLabMode.WEB_LIVE) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("diploma_hub_live_web_lab_${track.id}")
                            )
                        } else if (track == DiplomaTrack.PYTHON) {
                            TrackToolChipCard(
                                title = "مختبر بايثون الحي",
                                subtitle = "شغّل Python فوراً",
                                icon = Icons.Default.Terminal,
                                tint = accent,
                                onClick = { onOpenLiveLab(LiveLabMode.PYTHON_LAB) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("diploma_hub_live_python_lab")
                            )
                        } else {
                            TrackToolChipCard(
                                title = "اسأل المعلّم الذكي",
                                subtitle = "شرح وأمثلة ${track.cardTitleEn}",
                                icon = Icons.Default.AutoAwesome,
                                tint = accent,
                                onClick = onOpenAiTutor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        TrackToolChipCard(
                            title = "مشاريع الطلاب",
                            subtitle = "شارك وألهم زملاءك",
                            icon = Icons.Default.FolderSpecial,
                            tint = RawajGold,
                            onClick = onOpenProjectsBoard,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 3. Levels & Capstone Cabins Grid (Responsive)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "مستويات ومحطات ${track.shortTitleAr}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "اختر أي مستوى لاستعراض دروسه ومشروعه العملي واختباره التقييمي",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val columns = if (maxWidth >= 700.dp) 4 else 2
                        val entries: List<LevelId?> = listOf(
                            LevelId.BEGINNER,
                            LevelId.INTERMEDIATE,
                            LevelId.ADVANCED,
                            null // Capstone
                        )
                        val rows = entries.chunked(columns)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Max),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowItems.forEach { level ->
                                        if (level != null) {
                                            val levelLessons = lessonsByLevel[level].orEmpty()
                                            val doneInLevel = levelLessons.count { it.id in completedLessons }
                                            val unlocked = CurriculumGate.isLevelUnlocked(
                                                level = level,
                                                completedLessons = completedLessons,
                                                completedProjects = completedProjects,
                                                lessonsByLevel = lessonsByLevel,
                                                levelProjects = levelProjects,
                                                prerequisiteUnlocked = true,
                                                adminBypass = isTrackUnrestricted
                                            )
                                            val projectDone = levelProjects[level]?.id?.let { it in completedProjects } == true
                                            val quizPassed = levelQuizzes[level]?.id?.let { it in passedLevelQuizzes } == true
                                            TrackLevelCabinCard(
                                                track = track,
                                                level = level,
                                                isUnlocked = unlocked,
                                                doneLessons = doneInLevel,
                                                totalLessons = levelLessons.size,
                                                projectDone = projectDone,
                                                quizPassed = quizPassed,
                                                accent = accent,
                                                onClick = { onOpenLevel(level) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        } else {
                                            val capstoneDone = capstone.id in completedProjects
                                            TrackCapstoneCabinCard(
                                                project = capstone,
                                                isUnlocked = isCapstoneUnlocked,
                                                isCompleted = capstoneDone,
                                                onClick = {
                                                    if (isCapstoneUnlocked) {
                                                        onOpenProject(capstone)
                                                    } else {
                                                        scope.launch {
                                                            snackbarHostState.showSnackbar(
                                                                "أتمم مستويات ${track.shortTitleAr} الثلاثة ومشاريعها لفتح مشروع التخرج."
                                                            )
                                                        }
                                                    }
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        }
                                    }
                                    repeat(columns - rowItems.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // 3b. Independent Digital Certificate Card for this Diploma Track
                item(key = "track_certificate_banner_${track.id}") {
                    val isTrackCompleted = doneLessons >= totalLessons &&
                        totalLessons > 0 &&
                        doneProjects >= trackProjectIds.size
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isTrackCompleted) {
                                RawajSuccessContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            1.2.dp,
                            if (isTrackCompleted) RawajSuccess else RawajGold.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("diploma_hub_certificate_card_${track.id}")
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            val compact = maxWidth < 400.dp
                            val headerContent: @Composable () -> Unit = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isTrackCompleted) RawajSuccess.copy(alpha = 0.16f) else accent.copy(alpha = 0.14f)
                                    ) {
                                        Icon(
                                            imageVector = if (isTrackCompleted) Icons.Default.Verified else Icons.Default.WorkspacePremium,
                                            contentDescription = "شهادة ${track.shortTitleAr}",
                                            tint = if (isTrackCompleted) RawajSuccess else RawajGold,
                                            modifier = Modifier
                                                .padding(10.dp)
                                                .size(24.dp)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "شهادة ${track.shortTitleAr} الرقمية (QR)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (isTrackCompleted) {
                                                "أتممت كامل المسار! شهادتك الرقمية جاهزة للعرض والمشاركة."
                                            } else {
                                                "التقدم للشهادة: $doneLessons/$totalLessons درس • $doneProjects/${trackProjectIds.size} مشاريع ($progressPercent%)"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isTrackCompleted) RawajSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            val ctaButton: @Composable (Modifier) -> Unit = { btnMod ->
                                Button(
                                    onClick = onOpenCertificate,
                                    modifier = btnMod
                                        .height(48.dp)
                                        .testTag("diploma_hub_open_certificate_${track.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isTrackCompleted) RawajSuccess else accent,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WorkspacePremium,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isTrackCompleted) "عرض الشهادة" else "معاينة الشهادة")
                                }
                            }

                            if (compact) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    headerContent()
                                    ctaButton(Modifier.fillMaxWidth())
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        headerContent()
                                    }
                                    ctaButton(Modifier)
                                }
                            }
                        }
                    }
                }

                // 4. Full Curriculum Outline by Level (Direct access to every lesson, project, and quiz)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "محتويات المنهج الكامل",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "تصفح جميع الدروس والمشاريع والاختبارات الخاصة بهذا الدبلوم",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                LevelId.entries.forEach { level ->
                    val lvlLessons = lessonsByLevel[level].orEmpty().sortedBy { it.orderInLevel }
                    val lvlProject = levelProjects[level]
                    val lvlQuiz = levelQuizzes[level]
                    val lvlUnlocked = CurriculumGate.isLevelUnlocked(
                        level = level,
                        completedLessons = completedLessons,
                        completedProjects = completedProjects,
                        lessonsByLevel = lessonsByLevel,
                        levelProjects = levelProjects,
                        prerequisiteUnlocked = true,
                        adminBypass = isTrackUnrestricted
                    )

                    item(key = "outline_${track.id}_${level.id}") {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                1.dp,
                                if (lvlUnlocked) accent.copy(alpha = 0.25f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier.fillMaxWidth()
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${level.titleAr} • ${level.badgeForTrack(track)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = level.subtitleForTrack(track),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (lvlUnlocked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable { onOpenLevel(level) }
                                    ) {
                                        Text(
                                            text = "صفحة المستوى",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (lvlUnlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }

                                lvlLessons.forEachIndexed { idx, lesson ->
                                    val done = lesson.id in completedLessons
                                    val lessonUnlocked = CurriculumGate.isLessonUnlocked(
                                        lesson = lesson,
                                        completedLessons = completedLessons,
                                        completedProjects = completedProjects,
                                        lessonsByLevel = lessonsByLevel,
                                        levelProjects = levelProjects,
                                        prerequisiteUnlocked = true,
                                        adminBypass = isTrackUnrestricted
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (done) RawajSuccessContainer.copy(alpha = 0.55f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable {
                                                if (lessonUnlocked) {
                                                    onOpenLesson(lesson)
                                                } else {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar("أتمم الدرس السابق أولاً لفتح «${lesson.title}».")
                                                    }
                                                }
                                            }
                                            .testTag("hub_lesson_${lesson.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = when {
                                                    done -> RawajSuccess
                                                    lessonUnlocked -> accent
                                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                                },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    if (done) {
                                                        Icon(
                                                            imageVector = Icons.Default.CheckCircle,
                                                            contentDescription = "مكتمل",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    } else if (!lessonUnlocked) {
                                                        Icon(
                                                            imageVector = Icons.Default.Lock,
                                                            contentDescription = "مغلق",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    } else {
                                                        Text(
                                                            text = "${idx + 1}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = lesson.title,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${lesson.durationMinutes} دقيقة • ${lesson.subtitle}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                // Level Project & Quiz Quick Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (lvlProject != null) {
                                        val projUnlocked = CurriculumGate.isLevelProjectUnlocked(
                                            level = level,
                                            completedLessons = completedLessons,
                                            completedProjects = completedProjects,
                                            lessonsByLevel = lessonsByLevel,
                                            levelProjects = levelProjects,
                                            prerequisiteUnlocked = true,
                                            adminBypass = isTrackUnrestricted
                                        )
                                        val projDone = lvlProject.id in completedProjects
                                        OutlinedButton(
                                            onClick = {
                                                if (projUnlocked) onOpenProject(lvlProject)
                                                else scope.launch {
                                                    snackbarHostState.showSnackbar("أتمم دروس ${level.titleAr} أولاً لفتح المشروع العملي.")
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = if (projDone) Icons.Default.CheckCircle else Icons.Default.Code,
                                                contentDescription = null,
                                                tint = if (projDone) RawajSuccess else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = if (projDone) "المشروع ✓" else "المشروع العملي",
                                                style = MaterialTheme.typography.labelMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (lvlQuiz != null) {
                                        val quizPassed = lvlQuiz.id in passedLevelQuizzes
                                        OutlinedButton(
                                            onClick = {
                                                if (lvlUnlocked) onOpenQuiz(lvlQuiz)
                                                else scope.launch {
                                                    snackbarHostState.showSnackbar("افتح ${level.titleAr} أولاً لخوض الاختبار.")
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = if (quizPassed) Icons.Default.CheckCircle else Icons.Default.Quiz,
                                                contentDescription = null,
                                                tint = if (quizPassed) RawajSuccess else RawajGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = if (quizPassed) "الاختبار ✓" else "اختبار المستوى",
                                                style = MaterialTheme.typography.labelMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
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
private fun TrackToolChipCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = tint.copy(alpha = 0.14f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
}

@Composable
private fun TrackLevelCabinCard(
    track: DiplomaTrack,
    level: LevelId,
    isUnlocked: Boolean,
    doneLessons: Int,
    totalLessons: Int,
    projectDone: Boolean,
    quizPassed: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = if (totalLessons > 0) doneLessons.toFloat() / totalLessons else 0f
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isUnlocked) accent.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.testTag("hub_level_cabin_${track.id}_${level.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = level.badgeForTrack(track),
                        containerColor = if (isUnlocked) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isUnlocked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        icon = if (isUnlocked) Icons.Default.School else Icons.Default.Lock
                    )
                }
                Text(
                    text = level.titleAr,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = level.subtitleForTrack(track),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (doneLessons == totalLessons && totalLessons > 0) RawajSuccess else accent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    text = "$doneLessons/$totalLessons دروس${if (projectDone) " • مشروع ✓" else ""}${if (quizPassed) " • اختبار ✓" else ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TrackCapstoneCabinCard(
    project: PracticalProjectSpec,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) RawajSuccessContainer.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isUnlocked || isCompleted) RawajGold.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.testTag("hub_capstone_cabin_${project.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusBadge(
                    text = if (isCompleted) "مكتمل ✓" else "مشروع التخرج",
                    containerColor = RawajGold.copy(alpha = 0.18f),
                    contentColor = RawajGold,
                    icon = if (isUnlocked || isCompleted) Icons.Default.EmojiEvents else Icons.Default.Lock
                )
                Text(
                    text = "مشروع التخرج",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = project.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = if (isUnlocked) "اضغط للبدء والتسليم" else "يُفتح بعد إتمام المستويات",
                style = MaterialTheme.typography.labelSmall,
                color = if (isUnlocked) RawajPlumVibrant else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}
