package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.MultiTrackCurriculum
import com.example.ui.components.AppAssetImage
import com.example.ui.components.assetImagePath
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajPlumDeep
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer

val WebProgrammingTracks: List<DiplomaTrack> = listOf(
    DiplomaTrack.HTML,
    DiplomaTrack.CSS,
    DiplomaTrack.BOOTSTRAP,
    DiplomaTrack.JAVASCRIPT
)

val PrimaryHomeDiplomaTracks: List<DiplomaTrack> = listOf(
    DiplomaTrack.DART,
    DiplomaTrack.FLUTTER,
    DiplomaTrack.KOTLIN,
    DiplomaTrack.PYTHON
)

private data class WebTrackSnapshot(
    val track: DiplomaTrack,
    val stepNumber: Int,
    val roleLabelAr: String,
    val doneLessons: Int,
    val totalLessons: Int,
    val doneProjects: Int,
    val totalProjects: Int,
    val passedQuizzes: Int,
    val totalQuizzes: Int,
    val isUnrestricted: Boolean
) {
    val totalSteps: Int = (totalLessons + totalProjects).coerceAtLeast(1)
    val progressRatio: Float = ((doneLessons + doneProjects).toFloat() / totalSteps).coerceIn(0f, 1f)
    val progressPercent: Int = (progressRatio * 100).toInt()
    val isCompleted: Boolean = totalLessons > 0 && doneLessons >= totalLessons && doneProjects >= totalProjects
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebProgrammingCabinScreen(
    completedLessons: Set<String>,
    completedProjects: Set<String>,
    passedLevelQuizzes: Set<String>,
    unrestrictedTrackIds: Set<String> = emptySet(),
    onOpenTrack: (DiplomaTrack) -> Unit,
    onOpenWebLivePreview: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val trackSnapshots = remember(completedLessons, completedProjects, passedLevelQuizzes, unrestrictedTrackIds) {
        WebProgrammingTracks.mapIndexed { index, track ->
            val lessons = MultiTrackCurriculum.allLessons(track)
            val levelProjects = MultiTrackCurriculum.levelProjects(track)
            val capstone = MultiTrackCurriculum.diplomaCapstone(track)
            val projectIds = levelProjects.values.map { it.id } + capstone.id
            val quizzes = MultiTrackCurriculum.levelQuizzes(track)
            val quizKeys = LevelId.entries.map { level ->
                if (track == DiplomaTrack.DART) level.id else "${track.id}_${level.id}"
            }
            val roleLabel = when (track) {
                DiplomaTrack.HTML -> "الهيكلة والبنية"
                DiplomaTrack.CSS -> "التصميم والتجاوب"
                DiplomaTrack.BOOTSTRAP -> "التصميم السريع و RTL"
                DiplomaTrack.JAVASCRIPT -> "التفاعل والمنطق"
                else -> "برمجة الويب"
            }
            WebTrackSnapshot(
                track = track,
                stepNumber = index + 1,
                roleLabelAr = roleLabel,
                doneLessons = lessons.count { it.id in completedLessons },
                totalLessons = lessons.size,
                doneProjects = projectIds.count { it in completedProjects },
                totalProjects = projectIds.size,
                passedQuizzes = quizKeys.count { it in passedLevelQuizzes },
                totalQuizzes = quizzes.size,
                isUnrestricted = track.id in unrestrictedTrackIds
            )
        }
    }

    val totalWebLessons = trackSnapshots.sumOf { it.totalLessons }
    val doneWebLessons = trackSnapshots.sumOf { it.doneLessons }
    val totalWebProjects = trackSnapshots.sumOf { it.totalProjects }
    val doneWebProjects = trackSnapshots.sumOf { it.doneProjects }
    val totalWebQuizzes = trackSnapshots.sumOf { it.totalQuizzes }
    val doneWebQuizzes = trackSnapshots.sumOf { it.passedQuizzes }
    val combinedSteps = (totalWebLessons + totalWebProjects).coerceAtLeast(1)
    val combinedProgress = ((doneWebLessons + doneWebProjects).toFloat() / combinedSteps).coerceIn(0f, 1f)

    val recommendedNextTrack = remember(trackSnapshots) {
        trackSnapshots.firstOrNull { !it.isCompleted }?.track ?: DiplomaTrack.HTML
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "كبينة برمجة الويب",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "HTML5 • CSS3 • Bootstrap 5 • JavaScript",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.84f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("web_cabin_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة إلى الرئيسية",
                            tint = Color.White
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
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 940.dp)
                    .testTag("web_cabin_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    WebCabinHeroBanner(
                        doneLessons = doneWebLessons,
                        totalLessons = totalWebLessons,
                        doneProjects = doneWebProjects,
                        totalProjects = totalWebProjects,
                        doneQuizzes = doneWebQuizzes,
                        totalQuizzes = totalWebQuizzes,
                        progressRatio = combinedProgress,
                        recommendedTrack = recommendedNextTrack,
                        onContinueRecommended = { onOpenTrack(recommendedNextTrack) }
                    )
                }

                // Live HTML / CSS / Bootstrap / JS Preview Lab Banner
                item(key = "web_live_preview_lab_card") {
                    Card(
                        onClick = onOpenWebLivePreview,
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, Color(0xFF7952B3).copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("web_cabin_open_live_preview_card")
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            val compact = maxWidth < 380.dp
                            val info: @Composable () -> Unit = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color(0xFF7952B3).copy(alpha = 0.14f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Visibility,
                                            contentDescription = "مختبر المعاينة الحية",
                                            tint = Color(0xFF7952B3),
                                            modifier = Modifier
                                                .padding(10.dp)
                                                .size(24.dp)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "مختبر المعاينة الحية للويب (Live Preview)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "اكتب HTML و CSS و Bootstrap 5 و JavaScript وشاهد التصميم يعمل فوراً!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            val btn: @Composable (Modifier) -> Unit = { mod ->
                                Button(
                                    onClick = onOpenWebLivePreview,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF7952B3),
                                        contentColor = Color.White
                                    ),
                                    modifier = mod
                                        .heightIn(min = 48.dp)
                                        .testTag("web_cabin_open_live_preview_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("افتح المختبر")
                                }
                            }
                            if (compact) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    info()
                                    btn(Modifier.fillMaxWidth())
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(modifier = Modifier.weight(1f)) { info() }
                                    btn(Modifier)
                                }
                            }
                        }
                    }
                }

                item {
                    WebPathRoadmapCard(
                        snapshots = trackSnapshots,
                        onOpenTrack = onOpenTrack
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "دبلومات كبينة الويب",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "انقر على أي دبلوم للدخول إلى جميع مستوياته ودروسه واختباراته ومشاريعه العملية",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val useMultiColumn = maxWidth >= 700.dp
                        if (useMultiColumn) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                trackSnapshots.chunked(2).forEach { rowSnapshots ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Max),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        rowSnapshots.forEach { snapshot ->
                                            WebTrackCompactGridCard(
                                                snapshot = snapshot,
                                                onClick = { onOpenTrack(snapshot.track) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        }
                                        repeat(2 - rowSnapshots.size) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                trackSnapshots.forEach { snapshot ->
                                    WebTrackRichCard(
                                        snapshot = snapshot,
                                        onClick = { onOpenTrack(snapshot.track) }
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun WebCabinHeroBanner(
    doneLessons: Int,
    totalLessons: Int,
    doneProjects: Int,
    totalProjects: Int,
    doneQuizzes: Int,
    totalQuizzes: Int,
    progressRatio: Float,
    recommendedTrack: DiplomaTrack,
    onContinueRecommended: () -> Unit
) {
    val progressPct = (progressRatio * 100).toInt()
    val heroGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF530966), Color(0xFF430454), Color(0xFF2D003A))
    )

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(heroGradient)
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = null,
                                tint = Color(0xFFFCD34D),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "كبينة برمجة الويب • 4 دبلومات متكاملة",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFCD34D),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "مسار مطوّر واجهات الويب الحديثة",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Quad authentic <R> web emblems arranged cleanly in 2x2 rows
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WebProgrammingTracks.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            pair.forEach { track ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        AppAssetImage(
                                            assetPath = track.assetImagePath(),
                                            contentDescription = track.titleAr,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = track.cardTitleEn,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = RawajPlumDeep,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Combined progress pill
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.13f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "إنجاز كبينة الويب: $doneLessons / $totalLessons درس",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.94f),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "$progressPct%",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFFCD34D),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progressRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Color(0xFFFCD34D),
                            trackColor = Color.White.copy(alpha = 0.22f)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "المشاريع: $doneProjects / $totalProjects",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.84f)
                            )
                            Text(
                                text = "الاختبارات المجتازة: $doneQuizzes / $totalQuizzes",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.84f)
                            )
                        }
                    }
                }

                Button(
                    onClick = onContinueRecommended,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = RawajPlumDeep
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("web_cabin_continue_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (doneLessons == 0) {
                            "ابدأ الآن مع ${recommendedTrack.shortTitleAr}"
                        } else {
                            "تابع المسار: ${recommendedTrack.shortTitleAr}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun WebPathRoadmapCard(
    snapshots: List<WebTrackSnapshot>,
    onOpenTrack: (DiplomaTrack) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "الترتيب المقترح للتعلّم داخل الكبينة",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                snapshots.chunked(2).forEach { rowSnaps ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowSnaps.forEach { snap ->
                            val accent = snap.track.accentColor()
                            Surface(
                                onClick = { onOpenTrack(snap.track) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (snap.isCompleted) RawajSuccessContainer else accent.copy(alpha = 0.10f),
                                border = BorderStroke(
                                    1.dp,
                                    if (snap.isCompleted) RawajSuccess.copy(alpha = 0.4f) else accent.copy(alpha = 0.28f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 54.dp)
                                    .testTag("web_cabin_roadmap_${snap.track.id}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (snap.isCompleted) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "مكتمل",
                                                tint = RawajSuccess,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Text(
                                            text = "${snap.stepNumber}. ${snap.track.cardTitleEn}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (snap.isCompleted) RawajSuccess else accent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = snap.roleLabelAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WebTrackRichCard(
    snapshot: WebTrackSnapshot,
    onClick: () -> Unit
) {
    val accent = snapshot.track.accentColor()
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp, pressedElevation = 2.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.26f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("web_cabin_track_${snapshot.track.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = accent.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.20f)),
                    modifier = Modifier.size(76.dp)
                ) {
                    AppAssetImage(
                        assetPath = snapshot.track.assetImagePath(),
                        contentDescription = snapshot.track.titleAr,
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "المرحلة ${snapshot.stepNumber} • ${snapshot.roleLabelAr}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (snapshot.isUnrestricted) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = RawajGold.copy(alpha = 0.20f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LockOpen,
                                        contentDescription = "مفتوح بالكامل",
                                        tint = RawajGold,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "مفتوح",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = RawajPlumDeep
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = snapshot.track.titleAr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = snapshot.track.subtitleAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Curriculum metrics strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WebMetricChip(
                    icon = Icons.Default.MenuBook,
                    label = "${snapshot.doneLessons}/${snapshot.totalLessons} درس",
                    tint = accent,
                    modifier = Modifier.weight(1f)
                )
                WebMetricChip(
                    icon = Icons.Default.FolderSpecial,
                    label = "${snapshot.doneProjects}/${snapshot.totalProjects} مشاريع",
                    tint = RawajPlumDeep,
                    modifier = Modifier.weight(1f)
                )
                WebMetricChip(
                    icon = Icons.Default.Quiz,
                    label = "${snapshot.passedQuizzes}/${snapshot.totalQuizzes} اختبارات",
                    tint = RawajSuccess,
                    modifier = Modifier.weight(1f)
                )
            }

            // Progress bar & Enter CTA row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (snapshot.isCompleted) "مكتمل بالكامل" else "نسبة الإنجاز",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (snapshot.isCompleted) RawajSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${snapshot.progressPercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (snapshot.isCompleted) RawajSuccess else accent
                        )
                    }
                    LinearProgressIndicator(
                        progress = { snapshot.progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (snapshot.isCompleted) RawajSuccess else accent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accent
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "افتح الدبلوم",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WebTrackCompactGridCard(
    snapshot: WebTrackSnapshot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = snapshot.track.accentColor()
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp, pressedElevation = 2.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.26f)),
        modifier = modifier.testTag("web_cabin_track_${snapshot.track.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "المرحلة ${snapshot.stepNumber} • ${snapshot.roleLabelAr}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = accent.copy(alpha = 0.08f),
                    modifier = Modifier.size(92.dp)
                ) {
                    AppAssetImage(
                        assetPath = snapshot.track.assetImagePath(),
                        contentDescription = snapshot.track.titleAr,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                }

                Text(
                    text = snapshot.track.titleAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = snapshot.track.subtitleAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${snapshot.doneLessons}/${snapshot.totalLessons} درس • ${snapshot.totalProjects} مشاريع • ${snapshot.totalQuizzes} اختبارات",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                LinearProgressIndicator(
                    progress = { snapshot.progressRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (snapshot.isCompleted) RawajSuccess else accent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "افتح ${snapshot.track.shortTitleAr}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WebMetricChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
