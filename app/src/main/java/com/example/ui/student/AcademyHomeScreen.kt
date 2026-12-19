package com.example.ui.student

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.CurriculumGate
import com.example.data.curriculum.DailyChallenge
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.DartLesson
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.GamificationSummary
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.MultiTrackCurriculum
import com.example.data.curriculum.PracticalProjectSpec
import com.example.data.curriculum.ProgrammingSymbolsCatalog
import com.example.data.curriculum.StudentWeaknessProfile
import com.example.data.local.SavedStudentCode
import com.example.data.model.AcademyAnnouncement
import com.example.data.model.AnnouncementActionType
import com.example.data.model.DiplomaStudent
import com.example.ui.components.AppAssetImage
import com.example.ui.components.AppImagePaths
import com.example.ui.components.assetImagePath
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajPlum
import com.example.ui.theme.RawajPlumDeep
import com.example.ui.theme.RawajSuccess
import kotlinx.coroutines.delay

private data class HeroAnnouncementSlide(
    val id: String,
    val tag: String,
    val title: String,
    val subtitle: String,
    val primaryLabel: String,
    val secondaryLabel: String,
    val icon: ImageVector,
    val onPrimary: () -> Unit,
    val onSecondary: () -> Unit
)

private sealed interface AcademyTileItem {
    val id: String
    val primaryTitle: String
    val secondarySubtitle: String
    val testTagName: String

    data class DiplomaTile(
        val track: DiplomaTrack,
        val doneLessons: Int,
        val totalLessons: Int
    ) : AcademyTileItem {
        override val id: String = "diploma_${track.id}"
        override val primaryTitle: String = track.cardTitleEn
        override val secondarySubtitle: String = track.cardSubtitleAr
        override val testTagName: String = "home_diploma_tile_${track.id}"
    }

    data class FeatureImageTile(
        override val id: String,
        override val primaryTitle: String,
        override val secondarySubtitle: String,
        val assetPath: String,
        override val testTagName: String,
        val onClick: () -> Unit
    ) : AcademyTileItem

    data class WebCabinTile(
        val doneLessons: Int,
        val totalLessons: Int,
        val onClick: () -> Unit
    ) : AcademyTileItem {
        override val id: String = "cabin_web_programming"
        override val primaryTitle: String = "برمجة الويب"
        override val secondarySubtitle: String = "HTML • CSS • BS5 • JS"
        override val testTagName: String = "home_tile_web_programming_cabin"
    }

    data class SymbolsCabinTile(
        val sectionsCount: Int,
        val symbolsCount: Int,
        val onClick: () -> Unit
    ) : AcademyTileItem {
        override val id: String = "cabin_programming_symbols"
        override val primaryTitle: String = "الرموز البرمجية"
        override val secondarySubtitle: String = "مرجع جميع الدبلومات"
        override val testTagName: String = "home_tile_programming_symbols_cabin"
    }

    data class FeatureIconTile(
        override val id: String,
        override val primaryTitle: String,
        override val secondarySubtitle: String,
        val icon: ImageVector,
        val iconTint: Color,
        val badgeBg: Color,
        override val testTagName: String,
        val onClick: () -> Unit
    ) : AcademyTileItem
}

enum class HomeGridSlot(val id: String) {
    DART("diploma_dart"),
    FLUTTER("diploma_flutter"),
    KOTLIN("diploma_kotlin"),
    WEB_CABIN("cabin_web_programming"),
    PYTHON("diploma_python"),
    SYMBOLS_CABIN("cabin_programming_symbols"),
    STUDENT_PROJECTS("tile_student_projects"),
    LIVE_WORKSHOPS("tile_live_workshops"),
    AI_TUTOR("tile_ai_tutor")
}

@Composable
fun AcademyHomeScreen(
    completedLessons: Set<String>,
    completedProjects: Set<String>,
    lessonsByLevel: Map<LevelId, List<DartLesson>> = DartCurriculum.lessonsByLevel,
    isGuest: Boolean,
    diplomaProfile: DiplomaStudent?,
    liveAnnouncements: List<AcademyAnnouncement>,
    gamificationSummary: GamificationSummary,
    todayChallenge: DailyChallenge,
    isTodayChallengeSolved: Boolean,
    onOpenDiplomaTrack: (DiplomaTrack) -> Unit = {},
    onOpenWebProgrammingCabin: () -> Unit = {},
    onOpenProgrammingSymbolsCabin: () -> Unit = {},
    onOpenLevelPage: (LevelId) -> Unit,
    onOpenLesson: (DartLesson) -> Unit = {},
    onOpenProjectSpec: (PracticalProjectSpec) -> Unit,
    onLockedFeedback: (String) -> Unit,
    onOpenDailyChallenges: () -> Unit,
    onOpenBadgesGallery: () -> Unit,
    savedCodes: Map<String, SavedStudentCode> = emptyMap(),
    savedCodesCount: Int = savedCodes.size,
    onOpenSavedCodes: () -> Unit = {},
    onOpenSavedCode: (SavedStudentCode) -> Unit = {},
    onOpenDartSandbox: () -> Unit = {},
    onOpenLeaderboard: () -> Unit = {},
    myLeaderboardRank: Int? = null,
    weaknessProfile: StudentWeaknessProfile? = null,
    aiChallengesCount: Int = 0,
    reminderEnabled: Boolean = false,
    onOpenAiChallenges: () -> Unit = {},
    onOpenAiTutor: () -> Unit = {},
    onOpenWorkshops: () -> Unit = {},
    onOpenReminderSettings: () -> Unit = {},
    onOpenFlutterLevelPage: (LevelId) -> Unit = {},
    onOpenFlutterProjectSpec: (PracticalProjectSpec) -> Unit = {},
    onOpenProjectsTab: () -> Unit,
    onOpenDiplomaTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reviewedCodes = remember(savedCodes) {
        savedCodes.values
            .filter { it.adminNote.isNotBlank() }
            .sortedByDescending { it.updatedAtMillis }
    }
    val latestSavedCode = remember(savedCodes) {
        savedCodes.values.maxByOrNull { it.updatedAtMillis }
    }
    val allDartLessons = remember(lessonsByLevel) { lessonsByLevel.values.flatten() }
    val introLesson = remember(allDartLessons) {
        allDartLessons.firstOrNull { it.id == "b0" } ?: allDartLessons.firstOrNull()
    }

    val totalAllTrackLessons = remember(lessonsByLevel) {
        DiplomaTrack.entries.sumOf { track ->
            MultiTrackCurriculum.allLessons(track, lessonsByLevel).size
        }
    }
    val doneAllTrackLessons = remember(completedLessons, lessonsByLevel) {
        val allIds = DiplomaTrack.entries.flatMap { track ->
            MultiTrackCurriculum.allLessons(track, lessonsByLevel).map { it.id }
        }.toSet()
        completedLessons.count { it in allIds }
    }
    val overallProgress = if (totalAllTrackLessons > 0) {
        (doneAllTrackLessons.toFloat() / totalAllTrackLessons).coerceIn(0f, 1f)
    } else 0f

    val latestUnlockedDartLevel = remember(completedLessons, completedProjects, lessonsByLevel) {
        DartCurriculum.levels.lastOrNull { level ->
            CurriculumGate.isLevelUnlocked(
                level = level,
                completedLessons = completedLessons,
                completedProjects = completedProjects,
                lessonsByLevel = lessonsByLevel,
                levelProjects = DartCurriculum.levelProjects
            )
        } ?: LevelId.BEGINNER
    }

    val defaultSlides = remember(latestUnlockedDartLevel, introLesson, isGuest) {
        buildList {
            add(
                HeroAnnouncementSlide(
                    id = "hero_welcome_academy",
                    tag = "أكاديمية رواج البرمجية",
                    title = "اختر مسار الدبلوم وابدأ رحلتك الاحترافية",
                    subtitle = "8 دبلومات برمجية متكاملة (Dart، Flutter، Kotlin، Python، وكبينة الويب: HTML، CSS، Bootstrap 5، JavaScript) بدروس ومشاريع عملية.",
                    primaryLabel = "افتح دبلوم Dart",
                    secondaryLabel = if (introLesson != null) "الدرس التعريفي" else "المعلّم الذكي",
                    icon = Icons.Default.School,
                    onPrimary = { onOpenDiplomaTrack(DiplomaTrack.DART) },
                    onSecondary = {
                        if (introLesson != null) onOpenLesson(introLesson) else onOpenAiTutor()
                    }
                )
            )
            add(
                HeroAnnouncementSlide(
                    id = "hero_flutter_track",
                    tag = "دبلوم تطبيقات الموبايل",
                    title = "ابنِ تطبيقات أندرويد و iOS مع Flutter",
                    subtitle = "تدرّب على Material 3 وإدارة الحالة و BLoC مع مرجع Widgets السريع ومشروع التخرج.",
                    primaryLabel = "افتح دبلوم Flutter",
                    secondaryLabel = "مشاريع الطلاب",
                    icon = Icons.Default.RocketLaunch,
                    onPrimary = { onOpenDiplomaTrack(DiplomaTrack.FLUTTER) },
                    onSecondary = onOpenProjectsTab
                )
            )
            add(
                HeroAnnouncementSlide(
                    id = "hero_diploma_portal",
                    tag = if (isGuest) "التسجيل والاعتماد" else "شهاداتك المعتمدة",
                    title = "بوابة الدبلوم والبطاقة الطلابية والشهادات",
                    subtitle = "وثّق قيدك الأكاديمي واحصل على بطاقة QR وكشف درجات رسمي وشهادة معتمدة.",
                    primaryLabel = "بوابة الدبلوم",
                    secondaryLabel = "الورش المباشرة",
                    icon = Icons.Default.WorkspacePremium,
                    onPrimary = onOpenDiplomaTab,
                    onSecondary = onOpenWorkshops
                )
            )
        }
    }

    val slides = remember(liveAnnouncements, defaultSlides) {
        val adminSlides = liveAnnouncements.map { ann ->
            val action = ann.actionEnum
            val primaryAction: () -> Unit = when (action) {
                AnnouncementActionType.NONE -> { { onOpenDiplomaTrack(DiplomaTrack.DART) } }
                AnnouncementActionType.OPEN_BEGINNER -> { { onOpenLevelPage(LevelId.BEGINNER) } }
                AnnouncementActionType.OPEN_INTERMEDIATE -> { { onOpenLevelPage(LevelId.INTERMEDIATE) } }
                AnnouncementActionType.OPEN_ADVANCED -> { { onOpenLevelPage(LevelId.ADVANCED) } }
                AnnouncementActionType.OPEN_DIPLOMA -> onOpenDiplomaTab
                AnnouncementActionType.OPEN_PROJECTS -> onOpenProjectsTab
            }
            HeroAnnouncementSlide(
                id = "admin_${ann.id}",
                tag = ann.tag.ifBlank { "إعلان الأكاديمية" },
                title = ann.title,
                subtitle = ann.subtitle,
                primaryLabel = ann.ctaLabel.ifBlank { action.defaultCtaAr.ifBlank { "استعراض المسار" } },
                secondaryLabel = "المعلّم الذكي",
                icon = when (action) {
                    AnnouncementActionType.OPEN_PROJECTS -> Icons.Default.FolderSpecial
                    AnnouncementActionType.OPEN_DIPLOMA -> Icons.Default.WorkspacePremium
                    AnnouncementActionType.NONE -> Icons.Default.Campaign
                    else -> Icons.Default.Build
                },
                onPrimary = primaryAction,
                onSecondary = onOpenAiTutor
            )
        }
        adminSlides + defaultSlides
    }

    // Top-level Academy Grid (RTL order — Python strictly at position #5, Symbols Cabin at #6):
    // Row 1: 1. Dart | 2. Flutter | 3. Kotlin
    // Row 2: 4. كبينة برمجة الويب | 5. Python (بايثون) | 6. كبينة الرموز البرمجية
    // Row 3: 7. مشاريع الطلاب | 8. الورش المباشرة | 9. المعلّم الذكي
    val gridTiles = remember(
        completedLessons,
        lessonsByLevel,
        onOpenWebProgrammingCabin,
        onOpenProgrammingSymbolsCabin
    ) {
        val webDoneLessons = WebProgrammingTracks.sumOf { track ->
            MultiTrackCurriculum.allLessons(track, lessonsByLevel).count { it.id in completedLessons }
        }
        val webTotalLessons = WebProgrammingTracks.sumOf { track ->
            MultiTrackCurriculum.allLessons(track, lessonsByLevel).size
        }
        fun diplomaTileFor(track: DiplomaTrack): AcademyTileItem.DiplomaTile {
            val trackLessons = MultiTrackCurriculum.allLessons(track, lessonsByLevel)
            val done = trackLessons.count { it.id in completedLessons }
            return AcademyTileItem.DiplomaTile(
                track = track,
                doneLessons = done,
                totalLessons = trackLessons.size
            )
        }
        HomeGridSlot.entries.map { slot ->
            when (slot) {
                HomeGridSlot.DART -> diplomaTileFor(DiplomaTrack.DART)
                HomeGridSlot.FLUTTER -> diplomaTileFor(DiplomaTrack.FLUTTER)
                HomeGridSlot.KOTLIN -> diplomaTileFor(DiplomaTrack.KOTLIN)
                HomeGridSlot.WEB_CABIN -> AcademyTileItem.WebCabinTile(
                    doneLessons = webDoneLessons,
                    totalLessons = webTotalLessons,
                    onClick = onOpenWebProgrammingCabin
                )
                HomeGridSlot.PYTHON -> diplomaTileFor(DiplomaTrack.PYTHON)
                HomeGridSlot.SYMBOLS_CABIN -> AcademyTileItem.SymbolsCabinTile(
                    sectionsCount = ProgrammingSymbolsCatalog.sections.size,
                    symbolsCount = ProgrammingSymbolsCatalog.allSymbols.size,
                    onClick = onOpenProgrammingSymbolsCabin
                )
                HomeGridSlot.STUDENT_PROJECTS -> AcademyTileItem.FeatureImageTile(
                    id = slot.id,
                    primaryTitle = "مشاريع الطلاب",
                    secondarySubtitle = "Student Projects",
                    assetPath = AppImagePaths.TILE_STUDENT_PROJECTS,
                    testTagName = "home_tile_student_projects",
                    onClick = onOpenProjectsTab
                )
                HomeGridSlot.LIVE_WORKSHOPS -> AcademyTileItem.FeatureIconTile(
                    id = slot.id,
                    primaryTitle = "الورش المباشرة",
                    secondarySubtitle = "Live Workshops",
                    icon = Icons.Default.CalendarMonth,
                    iconTint = RawajPlum,
                    badgeBg = Color(0xFFF3E4F8),
                    testTagName = "home_tile_live_workshops",
                    onClick = onOpenWorkshops
                )
                HomeGridSlot.AI_TUTOR -> AcademyTileItem.FeatureIconTile(
                    id = slot.id,
                    primaryTitle = "المعلّم الذكي",
                    secondarySubtitle = "AI Tutor",
                    icon = Icons.Default.AutoAwesome,
                    iconTint = RawajCyan,
                    badgeBg = Color(0xFFDDF5FF),
                    testTagName = "home_tile_ai_tutor",
                    onClick = onOpenAiTutor
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp)
                .testTag("academy_home_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Deep Royal Plum Rounded Hero Banner (matching the reference mockup silhouette)
            item {
                RoyalPlumHeroCarousel(
                    slides = slides,
                    doneLessons = doneAllTrackLessons,
                    totalLessons = totalAllTrackLessons,
                    progressRatio = overallProgress,
                    totalXp = gamificationSummary.totalXp,
                    streakDays = gamificationSummary.effectiveStreakDays
                )
            }

            // 2. Responsive Multi-Column Elevated White Card Grid (3 columns on phone, 4-5 on tablet)
            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = when {
                        maxWidth >= 900.dp -> 5
                        maxWidth >= 640.dp -> 4
                        maxWidth >= 300.dp -> 3
                        else -> 2
                    }
                    val spacing = if (columns >= 4) 14.dp else 12.dp
                    val rows = gridTiles.chunked(columns)

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(spacing)
                    ) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(spacing)
                            ) {
                                rowItems.forEach { tile ->
                                    when (tile) {
                                        is AcademyTileItem.DiplomaTile -> {
                                            DiplomaEmblemGridCard(
                                                tile = tile,
                                                onClick = { onOpenDiplomaTrack(tile.track) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        }
                                        is AcademyTileItem.WebCabinTile -> {
                                            WebCabinGridCard(
                                                tile = tile,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        }
                                        is AcademyTileItem.SymbolsCabinTile -> {
                                            SymbolsCabinGridCard(
                                                tile = tile,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        }
                                        is AcademyTileItem.FeatureImageTile -> {
                                            FeatureImageGridCard(
                                                tile = tile,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        }
                                        is AcademyTileItem.FeatureIconTile -> {
                                            FeatureIconGridCard(
                                                tile = tile,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        }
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

            // 3. Optional Trainer Feedback / Resume Last Saved Code Strip (only shown when relevant)
            if (reviewedCodes.isNotEmpty()) {
                item {
                    CompactTrainerFeedbackCard(
                        reviewedCode = reviewedCodes.first(),
                        totalCount = reviewedCodes.size,
                        onOpen = { onOpenSavedCode(reviewedCodes.first()) },
                        onOpenAll = onOpenSavedCodes
                    )
                }
            }

            if (latestSavedCode != null) {
                item {
                    CompactResumeCodeCard(
                        latestCode = latestSavedCode,
                        onResume = { onOpenSavedCode(latestSavedCode) },
                        onOpenAll = onOpenSavedCodes
                    )
                }
            }

            // 4. Direct Contact Icons Card (Email + Management & Customer Service WhatsApp)
            item {
                com.example.ui.components.RawajContactChannelsCard(
                    testTagPrefix = "home_contact"
                )
            }

            item { Spacer(Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun RoyalPlumHeroCarousel(
    slides: List<HeroAnnouncementSlide>,
    doneLessons: Int,
    totalLessons: Int,
    progressRatio: Float,
    totalXp: Int,
    streakDays: Int
) {
    val pagerState = rememberPagerState(pageCount = { slides.size.coerceAtLeast(1) })
    LaunchedEffect(slides.size) {
        if (slides.size > 1) {
            while (true) {
                delay(6500)
                val next = (pagerState.currentPage + 1) % slides.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    val progressPct = (progressRatio * 100).toInt()
    val heroGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF530966), Color(0xFF430454), Color(0xFF2D003A))
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_hero_carousel")
        ) { page ->
            val slide = slides[page]
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(heroGradient)
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Top Row: Rounded Translucent Icon Square (start/right in RTL) + Slide Tag & Title
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier.size(54.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = slide.icon,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = slide.tag,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFFCD34D),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = slide.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Middle Translucent Progress Pill (mirrors the sleek glass bar in the mockup)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.13f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "إنجازك العام: $doneLessons / $totalLessons درس • $totalXp XP",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.92f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (streakDays > 0) "🔥 $streakDays يوم • $progressPct%" else "$progressPct%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFFCD34D),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { progressRatio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = Color(0xFFFCD34D),
                                    trackColor = Color.White.copy(alpha = 0.20f)
                                )
                            }
                        }

                        Text(
                            text = slide.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.86f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Bottom Dual Action Pills (Solid White + Translucent Plum Glass — exact mockup layout)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = slide.onPrimary,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = RawajPlumDeep
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("hero_primary_cta_${slide.id}")
                            ) {
                                Text(
                                    text = slide.primaryLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                onClick = slide.onSecondary,
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("hero_secondary_cta_${slide.id}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                                ) {
                                    Text(
                                        text = slide.secondaryLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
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

        if (slides.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(slides.size) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(if (active) 22.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun DiplomaEmblemGridCard(
    tile: AcademyTileItem.DiplomaTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = if (tile.totalLessons > 0) tile.doneLessons.toFloat() / tile.totalLessons else 0f
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp, pressedElevation = 2.dp),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)),
        modifier = modifier.testTag(tile.testTagName)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.22f),
                contentAlignment = Alignment.Center
            ) {
                AppAssetImage(
                    assetPath = tile.track.assetImagePath(),
                    contentDescription = tile.track.titleAr,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp)
                )
            }

            Spacer(Modifier.height(6.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = tile.primaryTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.secondarySubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (tile.doneLessons > 0) {
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (tile.doneLessons >= tile.totalLessons) RawajSuccess else tile.track.accentColor(),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
private fun WebCabinGridCard(
    tile: AcademyTileItem.WebCabinTile,
    modifier: Modifier = Modifier
) {
    val progress = if (tile.totalLessons > 0) tile.doneLessons.toFloat() / tile.totalLessons else 0f
    val cabinGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFF6ECFA), Color(0xFFECE2F5))
    )
    Card(
        onClick = tile.onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp, pressedElevation = 2.dp),
        border = BorderStroke(1.2.dp, RawajPlum.copy(alpha = 0.28f)),
        modifier = modifier.testTag(tile.testTagName)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Cabin visual preview grouping the 4 web emblems (HTML, CSS, Bootstrap, JS) in a clean 2x2 grid
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.22f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(cabinGradient)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    WebProgrammingTracks.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            pair.forEach { webTrack ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White,
                                    shadowElevation = 1.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                ) {
                                    AppAssetImage(
                                        assetPath = webTrack.assetImagePath(),
                                        contentDescription = webTrack.titleAr,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(1.5.dp)
                                    )
                                }
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RawajPlumDeep
                    ) {
                        Text(
                            text = "كبينة • 4 دبلومات",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = tile.primaryTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.secondarySubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (tile.doneLessons > 0) {
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (tile.doneLessons >= tile.totalLessons) RawajSuccess else RawajPlum,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SymbolsCabinGridCard(
    tile: AcademyTileItem.SymbolsCabinTile,
    modifier: Modifier = Modifier
) {
    val codeBgGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF280B38), Color(0xFF430959))
    )
    val previewPairs = remember {
        listOf(
            listOf("{ }", "< >"),
            listOf("=>", ":=")
        )
    }
    Card(
        onClick = tile.onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp, pressedElevation = 2.dp),
        border = BorderStroke(1.2.dp, RawajPlum.copy(alpha = 0.28f)),
        modifier = modifier.testTag(tile.testTagName)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.22f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(codeBgGradient)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        previewPairs.forEach { pair ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(0.84f)
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                pair.forEach { sym ->
                                    Surface(
                                        shape = RoundedCornerShape(7.dp),
                                        color = Color.White.copy(alpha = 0.14f),
                                        border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.22f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = sym,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = RawajGold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RawajGold
                    ) {
                        Text(
                            text = "كبينة • ${tile.sectionsCount} دبلومات",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = RawajPlumDeep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = tile.primaryTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.secondarySubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FeatureImageGridCard(
    tile: AcademyTileItem.FeatureImageTile,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = tile.onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp, pressedElevation = 2.dp),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)),
        modifier = modifier.testTag(tile.testTagName)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.28f),
                contentAlignment = Alignment.Center
            ) {
                AppAssetImage(
                    assetPath = tile.assetPath,
                    contentDescription = tile.primaryTitle,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                )
            }

            Spacer(Modifier.height(4.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = tile.primaryTitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.secondarySubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FeatureIconGridCard(
    tile: AcademyTileItem.FeatureIconTile,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = tile.onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp, pressedElevation = 2.dp),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)),
        modifier = modifier.testTag(tile.testTagName)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.28f),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = tile.badgeBg,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = tile.icon,
                            contentDescription = tile.primaryTitle,
                            tint = tile.iconTint,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = tile.primaryTitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.secondarySubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CompactTrainerFeedbackCard(
    reviewedCode: SavedStudentCode,
    totalCount: Int,
    onOpen: () -> Unit,
    onOpenAll: () -> Unit
) {
    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, RawajGold.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_trainer_feedback_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = RawajGold.copy(alpha = 0.16f)
            ) {
                Icon(
                    imageVector = Icons.Default.RateReview,
                    contentDescription = null,
                    tint = RawajGold,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ملاحظة من المدرب ($totalCount) • ${reviewedCode.titleAr}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = reviewedCode.adminNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenAll)
            ) {
                Text(
                    text = "السجل",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactResumeCodeCard(
    latestCode: SavedStudentCode,
    onResume: () -> Unit,
    onOpenAll: () -> Unit
) {
    Card(
        onClick = onResume,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_quick_resume_code_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "متابعة آخر تطبيق عملي",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = latestCode.titleAr,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "فتح آخر كود",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(20.dp)
                    .clickable(onClick = onOpenAll)
            )
        }
    }
}
