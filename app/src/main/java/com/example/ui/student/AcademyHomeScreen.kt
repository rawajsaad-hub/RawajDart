package com.example.ui.student

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.CurriculumGate
import com.example.data.curriculum.DailyChallenge
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.DartLesson
import com.example.data.curriculum.GamificationSummary
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.PracticalProjectSpec
import com.example.data.curriculum.StudentWeaknessProfile
import com.example.data.local.SavedStudentCode
import com.example.data.model.AcademyAnnouncement
import com.example.data.model.AnnouncementActionType
import com.example.data.model.DiplomaStudent
import com.example.data.model.SavedCodeCategory
import com.example.ui.components.ApprovalStatusBadge
import com.example.ui.components.LockChip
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

private data class AnnouncementSlide(
    val id: String,
    val tag: String,
    val title: String,
    val subtitle: String,
    val ctaLabel: String,
    @param:DrawableRes val imageRes: Int,
    val gradientStart: Color,
    val gradientEnd: Color,
    val icon: ImageVector,
    val onAction: (() -> Unit)?
)

private data class SlideStyle(
    val gradientStart: Color,
    val gradientEnd: Color,
    @param:DrawableRes val imageRes: Int,
    val icon: ImageVector
)

private sealed interface CabinEntry {
    data class LevelCabin(val level: LevelId) : CabinEntry
    data class CapstoneCabin(val project: PracticalProjectSpec) : CabinEntry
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
    val allLessons = remember(lessonsByLevel) { lessonsByLevel.values.flatten() }
    val introLesson = remember(allLessons) {
        allLessons.firstOrNull { it.id == "b0" } ?: allLessons.firstOrNull()
    }
    val totalLessons = allLessons.size
    val doneLessonsCount = completedLessons.count { id -> allLessons.any { it.id == id } }
    val overallProgress = if (totalLessons > 0) doneLessonsCount.toFloat() / totalLessons else 0f

    val isCapstoneUnlocked = CurriculumGate.isCapstoneUnlocked(
        completedLessons = completedLessons,
        completedProjects = completedProjects,
        lessonsByLevel = lessonsByLevel,
        levelProjects = DartCurriculum.levelProjects
    )

    val latestUnlockedLevel = remember(completedLessons, completedProjects, lessonsByLevel) {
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

    val defaultSlides = remember(latestUnlockedLevel, isCapstoneUnlocked, introLesson) {
        buildList {
            if (introLesson != null) {
                add(
                    AnnouncementSlide(
                        id = "slide_intro_setup",
                        tag = "الدرس التعريفي",
                        title = "الدرس التعريفي للدبلوم وتجهيز بيئة Flutter",
                        subtitle = "خطة الدبلوم وروابط تثبيت VS Code و Android Studio و Flutter و Dart و Java و Git.",
                        ctaLabel = "افتح الدرس والروابط",
                        imageRes = R.drawable.img_hero_academy_1797067335993,
                        gradientStart = Color(0xFF0E4D64),
                        gradientEnd = RawajPlumDeep,
                        icon = Icons.Default.Build,
                        onAction = { onOpenLesson(introLesson) }
                    )
                )
            }
            add(
                AnnouncementSlide(
                    id = "slide_academy",
                    tag = "إعلان الأكاديمية",
                    title = "مسار دبلوم Rawaj Dart التفاعلي",
                    subtitle = "تعلم Dart خطوة بخطوة مع شروحات موسعة ومختبر كود عملي لكل درس.",
                    ctaLabel = "ادخل ${latestUnlockedLevel.titleAr}",
                    imageRes = R.drawable.img_hero_academy_1797067335993,
                    gradientStart = RawajPlum,
                    gradientEnd = RawajPlumDeep,
                    icon = Icons.Default.School,
                    onAction = { onOpenLevelPage(latestUnlockedLevel) }
                )
            )
            add(
                AnnouncementSlide(
                    id = "slide_diploma",
                    tag = "التسجيل والاعتماد",
                    title = "سجّل حسابك في دبلوم Rawaj",
                    subtitle = "أدخل بيانات التواصل (واتساب وتليجرام) ليتم تفعيل حسابك من إدارة الأكاديمية.",
                    ctaLabel = "بوابة الدبلوم",
                    imageRes = R.drawable.img_hero_academy_1797067335993,
                    gradientStart = Color(0xFF3E105E),
                    gradientEnd = Color(0xFF1F0A36),
                    icon = Icons.Default.WorkspacePremium,
                    onAction = onOpenDiplomaTab
                )
            )
            add(
                AnnouncementSlide(
                    id = "slide_projects",
                    tag = "معرض الإنجازات",
                    title = "لوحة مشاريع طلاب الدبلوم",
                    subtitle = "احفظ مشاريعك العملية لكل مستوى وشارك إبداعاتك مع زملائك في المنصة.",
                    ctaLabel = "استعرض المشاريع",
                    imageRes = R.drawable.img_projects_banner_1797067336954,
                    gradientStart = Color(0xFF0B526E),
                    gradientEnd = Color(0xFF1E1340),
                    icon = Icons.Default.FolderSpecial,
                    onAction = onOpenProjectsTab
                )
            )
            add(
                AnnouncementSlide(
                    id = "slide_capstone",
                    tag = "مشروع التخرج",
                    title = "تحدي المشروع النهائي المتكامل",
                    subtitle = "أتمم المستويات الثلاثة ومشاريعها لفتح مشروع التخرج النهائي في دبلوم Dart.",
                    ctaLabel = if (isCapstoneUnlocked) "افتح المشروع النهائي" else "تفاصيل التحدي",
                    imageRes = R.drawable.img_diploma_crest_1797067336855,
                    gradientStart = Color(0xFF6B4200),
                    gradientEnd = RawajPlumDeep,
                    icon = Icons.Default.EmojiEvents,
                    onAction = {
                        if (isCapstoneUnlocked) {
                            onOpenProjectSpec(DartCurriculum.diplomaCapstone)
                        } else {
                            onLockedFeedback("يُفتح المشروع النهائي للدبلوم بعد إتمام المستويات الثلاثة ومشاريعها بالكامل.")
                        }
                    }
                )
            )
            add(
                AnnouncementSlide(
                    id = "slide_flutter_diploma",
                    tag = "المرحلة الثانية • Flutter",
                    title = "قسم دبلوم تعلم Flutter بجميع المستويات",
                    subtitle = "يُفتح تلقائياً بعد إتمام دبلوم Dart: واجهات Material 3، إدارة الحالة، BLoC ومشروع متجر متكامل.",
                    ctaLabel = "استعرض منهج Flutter",
                    imageRes = R.drawable.img_projects_banner_1797067336954,
                    gradientStart = Color(0xFF005C97),
                    gradientEnd = Color(0xFF0B3259),
                    icon = Icons.Default.RocketLaunch,
                    onAction = { onOpenFlutterLevelPage(LevelId.BEGINNER) }
                )
            )
        }
    }

    val slides = remember(liveAnnouncements, defaultSlides) {
        val adminSlides = liveAnnouncements.map { ann ->
            val action = ann.actionEnum
            val callback: (() -> Unit)? = when (action) {
                AnnouncementActionType.NONE -> null
                AnnouncementActionType.OPEN_BEGINNER -> { { onOpenLevelPage(LevelId.BEGINNER) } }
                AnnouncementActionType.OPEN_INTERMEDIATE -> { { onOpenLevelPage(LevelId.INTERMEDIATE) } }
                AnnouncementActionType.OPEN_ADVANCED -> { { onOpenLevelPage(LevelId.ADVANCED) } }
                AnnouncementActionType.OPEN_DIPLOMA -> onOpenDiplomaTab
                AnnouncementActionType.OPEN_PROJECTS -> onOpenProjectsTab
            }
            val style = when (action) {
                AnnouncementActionType.OPEN_PROJECTS -> SlideStyle(
                    Color(0xFF0B526E),
                    Color(0xFF1E1340),
                    R.drawable.img_projects_banner_1797067336954,
                    Icons.Default.FolderSpecial
                )
                AnnouncementActionType.OPEN_DIPLOMA -> SlideStyle(
                    Color(0xFF4A0E5C),
                    RawajPlumDeep,
                    R.drawable.img_diploma_crest_1797067336855,
                    Icons.Default.WorkspacePremium
                )
                AnnouncementActionType.NONE -> SlideStyle(
                    Color(0xFF1A4D4E),
                    Color(0xFF0F2D3A),
                    R.drawable.img_hero_academy_1797067335993,
                    Icons.Default.Campaign
                )
                else -> SlideStyle(
                    RawajPlum,
                    RawajPlumDeep,
                    R.drawable.img_hero_academy_1797067335993,
                    Icons.Default.School
                )
            }
            AnnouncementSlide(
                id = "admin_${ann.id}",
                tag = ann.tag,
                title = ann.title,
                subtitle = ann.subtitle,
                ctaLabel = if (action == AnnouncementActionType.NONE) "" else ann.ctaLabel.ifBlank { action.defaultCtaAr },
                imageRes = style.imageRes,
                gradientStart = style.gradientStart,
                gradientEnd = style.gradientEnd,
                icon = style.icon,
                onAction = callback
            )
        }
        adminSlides + defaultSlides
    }

    val cabins = remember {
        DartCurriculum.levels.map { CabinEntry.LevelCabin(it) } +
            CabinEntry.CapstoneCabin(DartCurriculum.diplomaCapstone)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1.5 إشعار ملاحظات المدرب ومتابعة آخر كود محفوظ
            if (reviewedCodes.isNotEmpty()) {
                item {
                    TrainerFeedbackHomeBanner(
                        reviewedCodes = reviewedCodes,
                        onOpenSubmission = onOpenSavedCode,
                        onOpenAllSavedCodes = onOpenSavedCodes
                    )
                }
            }

            if (latestSavedCode != null) {
                item {
                    QuickResumeCodeCard(
                        latestCode = latestSavedCode,
                        onResumeCode = { onOpenSavedCode(latestSavedCode) },
                        onOpenSavedCodes = onOpenSavedCodes
                    )
                }
            }

            // 2. سلايد عرض الإعلانات (Announcements Slider)
            item {
                AnnouncementsSliderSection(slides = slides)
            }

            // 3. عنوان المرحلة الأولى: دبلوم لغة Dart
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(
                        text = "المرحلة الأولى • دبلوم لغة Dart",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary,
                        icon = Icons.Default.School
                    )
                    Text(
                        text = "محطات ومستويات دبلوم Dart",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "اختر أي مستوى لفتح صفحته واستعراض الدروس والمشروع العملي",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 4. جسم التطبيق: كبائن متجاوبة للمستويات (Responsive Cabins Grid)
            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = when {
                        maxWidth >= 820.dp -> 4
                        maxWidth >= 340.dp -> 2
                        else -> 1
                    }
                    val rows = cabins.chunked(columns)

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { rowEntries ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowEntries.forEach { entry ->
                                    when (entry) {
                                        is CabinEntry.LevelCabin -> {
                                            val level = entry.level
                                            val unlocked = CurriculumGate.isLevelUnlocked(
                                                level = level,
                                                completedLessons = completedLessons,
                                                completedProjects = completedProjects,
                                                lessonsByLevel = lessonsByLevel,
                                                levelProjects = DartCurriculum.levelProjects
                                            )
                                            val lessonsInLvl = lessonsByLevel[level].orEmpty()
                                            val doneInLvl = lessonsInLvl.count { it.id in completedLessons }
                                            val projDone = DartCurriculum.levelProjects[level]?.id?.let {
                                                it in completedProjects
                                            } == true

                                            LevelCabinCard(
                                                level = level,
                                                isUnlocked = unlocked,
                                                doneCount = doneInLvl,
                                                totalCount = lessonsInLvl.size,
                                                projectDone = projDone,
                                                onClick = { onOpenLevelPage(level) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        }
                                        is CabinEntry.CapstoneCabin -> {
                                            val capstone = entry.project
                                            val isCapstoneDone = capstone.id in completedProjects
                                            CapstoneCabinCard(
                                                project = capstone,
                                                isUnlocked = isCapstoneUnlocked,
                                                isCompleted = isCapstoneDone,
                                                onClick = {
                                                    if (isCapstoneUnlocked) {
                                                        onOpenProjectSpec(capstone)
                                                    } else {
                                                        onLockedFeedback(
                                                            "يُفتح المشروع النهائي للدبلوم بعد إتمام المستويات الثلاثة ومشاريعها بالكامل."
                                                        )
                                                    }
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        }
                                    }
                                }
                                repeat(columns - rowEntries.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // 5. المرحلة الثانية: قسم دبلوم تعلم Flutter بجميع المستويات (يُفتح بعد الانتهاء من دبلوم Dart)
            item {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                )
            }

            item {
                FlutterDiplomaHomeSection(
                    completedLessons = completedLessons,
                    completedProjects = completedProjects,
                    dartLessonsByLevel = lessonsByLevel,
                    onOpenFlutterLevelPage = onOpenFlutterLevelPage,
                    onOpenFlutterProjectSpec = onOpenFlutterProjectSpec,
                    onContinueDartTrack = {
                        if (isCapstoneUnlocked && DartCurriculum.diplomaCapstone.id !in completedProjects) {
                            onOpenProjectSpec(DartCurriculum.diplomaCapstone)
                        } else {
                            onOpenLevelPage(latestUnlockedLevel)
                        }
                    },
                    onLockedFeedback = onLockedFeedback
                )
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun AcademyHeaderCard(
    doneLessonsCount: Int,
    totalLessons: Int,
    overallProgress: Float,
    isGuest: Boolean,
    diplomaProfile: DiplomaStudent?,
    gamificationSummary: GamificationSummary,
    todayChallenge: DailyChallenge,
    isTodayChallengeSolved: Boolean,
    onOpenDailyChallenges: () -> Unit,
    onOpenBadgesGallery: () -> Unit,
    savedCodesCount: Int = 0,
    onOpenSavedCodes: () -> Unit = {},
    onOpenDartSandbox: () -> Unit = {},
    onOpenLeaderboard: () -> Unit = {},
    myLeaderboardRank: Int? = null,
    weaknessProfile: StudentWeaknessProfile? = null,
    reminderEnabled: Boolean = false,
    onOpenAiChallenges: () -> Unit = {},
    onOpenReminderSettings: () -> Unit = {},
    onOpenDiplomaTab: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("academy_header_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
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
                Box(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { menuExpanded = true }
                            .heightIn(min = 48.dp)
                            .padding(end = 4.dp)
                            .testTag("header_gamification_menu_button")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = RawajPlum
                        ) {
                            Icon(
                                imageVector = Icons.Default.Code,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "أكاديمية Rawaj Dart",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "قائمة النقاط والتحدي اليومي والشارات",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .padding(3.dp)
                                            .size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = "منهج متدرج من الصفر حتى الاحتراف",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier
                            .widthIn(min = 276.dp, max = 336.dp)
                            .testTag("header_gamification_dropdown")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "نقاطك وسلسلة إنجازاتك",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(
                                    text = "${gamificationSummary.effectiveStreakDays} يوم Streak",
                                    containerColor = RawajGoldContainer,
                                    contentColor = RawajGold,
                                    icon = Icons.Default.LocalFireDepartment
                                )
                                StatusBadge(
                                    text = "${gamificationSummary.totalXp} XP",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary,
                                    icon = Icons.Default.Bolt
                                )
                                StatusBadge(
                                    text = "${gamificationSummary.unlockedBadgesCount}/${gamificationSummary.totalBadgesCount} شارات",
                                    containerColor = RawajSuccessContainer,
                                    contentColor = RawajSuccess,
                                    icon = Icons.Default.MilitaryTech
                                )
                            }
                        }

                        HorizontalDivider()

                        DropdownMenuItem(
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "تحدي اليوم البرمجي • ${todayChallenge.difficultyAr}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isTodayChallengeSolved) RawajSuccess else RawajGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = todayChallenge.titleAr,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isTodayChallengeSolved) {
                                            "تم الإنجاز ✓ • تصفح التحديات اليومية"
                                        } else {
                                            "اكسب +${todayChallenge.xpReward} XP وحافظ على سلسلتك"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            leadingIcon = {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isTodayChallengeSolved) RawajSuccess else RawajGold
                                ) {
                                    Icon(
                                        imageVector = if (isTodayChallengeSolved) Icons.Default.CheckCircle else Icons.Default.Star,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .size(18.dp)
                                    )
                                }
                            },
                            onClick = {
                                menuExpanded = false
                                onOpenDailyChallenges()
                            },
                            modifier = Modifier.testTag("menu_daily_challenge_item")
                        )

                        DropdownMenuItem(
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "معرض الشارات والإنجازات",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${gamificationSummary.unlockedBadgesCount} من ${gamificationSummary.totalBadgesCount} شارة مفتوحة",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            leadingIcon = {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .size(18.dp)
                                    )
                                }
                            },
                            onClick = {
                                menuExpanded = false
                                onOpenBadgesGallery()
                            },
                            modifier = Modifier.testTag("menu_badges_gallery_item")
                        )

                        DropdownMenuItem(
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "لوحة المتصدرين والتحفيز",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (myLeaderboardRank != null) {
                                            "مركزك الحالي #$myLeaderboardRank • شجّع زملاءك 👏"
                                        } else {
                                            "نافس طلاب الدبلوم بالـ XP والسلسلة"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            leadingIcon = {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = RawajGoldContainer
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Leaderboard,
                                        contentDescription = null,
                                        tint = RawajGold,
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .size(18.dp)
                                    )
                                }
                            },
                            onClick = {
                                menuExpanded = false
                                onOpenLeaderboard()
                            },
                            modifier = Modifier.testTag("menu_leaderboard_item")
                        )

                        DropdownMenuItem(
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "سجل أكوادي وحلولي المحفوظة",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (savedCodesCount > 0) {
                                            "$savedCodesCount أكواد محفوظة للمراجعة والمتابعة"
                                        } else {
                                            "تُحفظ أكوادك تلقائياً لمراجعتها لاحقاً"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            leadingIcon = {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = RawajCyan.copy(alpha = 0.14f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = null,
                                        tint = RawajCyan,
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .size(18.dp)
                                    )
                                }
                            },
                            onClick = {
                                menuExpanded = false
                                onOpenSavedCodes()
                            },
                            modifier = Modifier.testTag("menu_saved_codes_item")
                        )

                        DropdownMenuItem(
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "مختبر Dart الحر",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "جرّب واكتب أي كود Dart بحرية مع AI",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            leadingIcon = {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = RawajPlum.copy(alpha = 0.14f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Terminal,
                                        contentDescription = null,
                                        tint = RawajPlum,
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .size(18.dp)
                                    )
                                }
                            },
                            onClick = {
                                menuExpanded = false
                                onOpenDartSandbox()
                            },
                            modifier = Modifier.testTag("menu_dart_sandbox_item")
                        )

                        DropdownMenuItem(
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "التنبيهات اليومية وحماية السلسلة",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (reminderEnabled) "مفعّلة يومياً لحماية الـ Streak ✓" else "فعّل التذكير قبل انتهاء اليوم",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (reminderEnabled) RawajSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            leadingIcon = {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = RawajGoldContainer
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = null,
                                        tint = RawajGold,
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .size(18.dp)
                                    )
                                }
                            },
                            onClick = {
                                menuExpanded = false
                                onOpenReminderSettings()
                            },
                            modifier = Modifier.testTag("menu_reminder_settings_item")
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                when {
                    isGuest -> Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .clickable(onClick = onOpenDiplomaTab)
                            .testTag("guest_status_pill")
                    ) {
                        Text(
                            text = "زائر • سجل للدبلوم",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                    diplomaProfile != null -> ApprovalStatusBadge(status = diplomaProfile.statusEnum)
                    else -> Surface(
                        shape = RoundedCornerShape(50),
                        color = RawajGoldContainer,
                        modifier = Modifier.clickable(onClick = onOpenDiplomaTab)
                    ) {
                        Text(
                            text = "أكمل تسجيل الدبلوم",
                            style = MaterialTheme.typography.labelSmall,
                            color = RawajGold,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "التقدم العام ($doneLessonsCount من $totalLessons دروس)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${(overallProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { overallProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenLeaderboard,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("home_leaderboard_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Leaderboard,
                        contentDescription = null,
                        tint = RawajGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (myLeaderboardRank != null) "المتصدرون (#$myLeaderboardRank)" else "لوحة المتصدرين",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onOpenDailyChallenges,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("home_daily_challenge_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (isTodayChallengeSolved) RawajSuccess else RawajGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isTodayChallengeSolved) "تحدي اليوم ✓" else "تحدي اليوم",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AnnouncementsSliderSection(
    slides: List<AnnouncementSlide>
) {
    val pagerState = rememberPagerState(pageCount = { slides.size })

    LaunchedEffect(pagerState) {
        while (true) {
            delay(5000L)
            if (!pagerState.isScrollInProgress && slides.isNotEmpty()) {
                val nextPage = (pagerState.currentPage + 1) % slides.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("announcements_slider"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Campaign,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "إعلانات الأكاديمية",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val slide = slides[page]
            val clickModifier = if (slide.onAction != null) {
                Modifier.clickable(onClick = slide.onAction)
            } else {
                Modifier
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(clickModifier)
                    .testTag("announcement_slide_$page"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = slide.gradientEnd)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                ) {
                    Image(
                        painter = painterResource(id = slide.imageRes),
                        contentDescription = slide.title,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(0.30f),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        slide.gradientStart.copy(alpha = 0.90f),
                                        slide.gradientEnd.copy(alpha = 0.96f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = slide.icon,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = slide.tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                            Text(
                                text = "${page + 1} / ${slides.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = slide.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = slide.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (slide.ctaLabel.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = slide.ctaLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = slide.gradientEnd,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = slide.gradientEnd,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Slider Indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(slides.size) { index ->
                val selected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(7.dp)
                        .width(if (selected) 22.dp else 7.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            }
                        )
                        .animateContentSize()
                )
            }
        }
    }
}

@Composable
private fun LevelCabinCard(
    level: LevelId,
    isUnlocked: Boolean,
    doneCount: Int,
    totalCount: Int,
    projectDone: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = when (level) {
        LevelId.BEGINNER -> MaterialTheme.colorScheme.primary
        LevelId.INTERMEDIATE -> RawajCyan
        LevelId.ADVANCED -> RawajPlumVibrant
    }
    val levelCompleted = doneCount >= totalCount && projectDone
    val progress = if (totalCount > 0) doneCount.toFloat() / totalCount else 0f

    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("cabin_level_${level.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            }
        ),
        border = BorderStroke(
            width = 1.2.dp,
            color = when {
                levelCompleted -> RawajSuccess.copy(alpha = 0.55f)
                isUnlocked -> accentColor.copy(alpha = 0.42f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUnlocked) 2.dp else 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isUnlocked) accentColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Icon(
                            imageVector = when {
                                levelCompleted -> Icons.Default.CheckCircle
                                isUnlocked -> Icons.Default.Layers
                                else -> Icons.Default.Lock
                            },
                            contentDescription = null,
                            tint = when {
                                levelCompleted -> RawajSuccess
                                isUnlocked -> accentColor
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier
                                .padding(9.dp)
                                .size(20.dp)
                        )
                    }

                    LockChip(isUnlocked = isUnlocked, isCompleted = levelCompleted)
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = level.badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUnlocked) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = level.titleAr,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = level.subtitleAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$doneCount/$totalCount دروس",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (projectDone) "مشروع منجز ✓" else "+ مشروع عملي",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (projectDone) RawajSuccess else accentColor
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (levelCompleted) RawajSuccess else accentColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isUnlocked) "دخول المستوى" else "استعراض الخطة",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isUnlocked) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = if (isUnlocked) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CapstoneCabinCard(
    project: PracticalProjectSpec,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goldColor = MaterialTheme.colorScheme.tertiary
    val goldContainer = MaterialTheme.colorScheme.tertiaryContainer
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("cabin_capstone"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = goldContainer.copy(alpha = if (isUnlocked) 0.92f else 0.55f)
        ),
        border = BorderStroke(1.2.dp, goldColor.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = goldColor.copy(alpha = 0.18f)
                    ) {
                        Icon(
                            imageVector = if (isUnlocked) Icons.Default.EmojiEvents else Icons.Default.RocketLaunch,
                            contentDescription = null,
                            tint = goldColor,
                            modifier = Modifier
                                .padding(9.dp)
                                .size(20.dp)
                        )
                    }
                    LockChip(isUnlocked = isUnlocked, isCompleted = isCompleted)
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "التخرج النهائي",
                        style = MaterialTheme.typography.labelSmall,
                        color = goldColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = project.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isUnlocked) "فتح مشروع التخرج" else "مغلق حتى الإتمام",
                    style = MaterialTheme.typography.labelMedium,
                    color = goldColor,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = goldColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun TrainerFeedbackHomeBanner(
    reviewedCodes: List<SavedStudentCode>,
    onOpenSubmission: (SavedStudentCode) -> Unit,
    onOpenAllSavedCodes: () -> Unit
) {
    val latestReviewed = reviewedCodes.first()
    val cat = SavedCodeCategory.fromRaw(latestReviewed.category)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_trainer_feedback_banner"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = RawajGoldContainer.copy(alpha = 0.78f)),
        border = BorderStroke(1.2.dp, RawajGold.copy(alpha = 0.55f))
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = RawajGold.copy(alpha = 0.18f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RateReview,
                            contentDescription = null,
                            tint = RawajGold,
                            modifier = Modifier
                                .padding(7.dp)
                                .size(18.dp)
                        )
                    }
                    Text(
                        text = if (reviewedCodes.size == 1) {
                            "ملاحظة جديدة من المدرب"
                        } else {
                            "${reviewedCodes.size} ملاحظات من المدرب على أكوادك"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = RawajGold,
                        fontWeight = FontWeight.Bold
                    )
                }

                StatusBadge(
                    text = cat.labelAr,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = RawajGold
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = latestReviewed.titleAr.ifBlank { latestReviewed.targetId },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = latestReviewed.adminNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { onOpenSubmission(latestReviewed) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("home_open_latest_feedback_button")
                ) {
                    Text("مراجعة الكود والملاحظة")
                }

                OutlinedButton(
                    onClick = onOpenAllSavedCodes,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("home_view_all_feedback_button")
                ) {
                    Text("السجل (${reviewedCodes.size})")
                }
            }
        }
    }
}

@Composable
private fun QuickResumeCodeCard(
    latestCode: SavedStudentCode,
    onResumeCode: () -> Unit,
    onOpenSavedCodes: () -> Unit
) {
    val cat = SavedCodeCategory.fromRaw(latestCode.category)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_quick_resume_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (latestCode.passed) RawajSuccess.copy(alpha = 0.42f) else RawajCyan.copy(alpha = 0.35f)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = RawajCyanContainer
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = RawajCyan,
                            modifier = Modifier
                                .padding(7.dp)
                                .size(18.dp)
                        )
                    }
                    Text(
                        text = "متابعة آخر كود كتبته",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(
                        text = cat.labelAr,
                        containerColor = RawajCyanContainer,
                        contentColor = RawajCyan
                    )
                    StatusBadge(
                        text = if (latestCode.passed) "معتمد ✓" else "مسودة",
                        containerColor = if (latestCode.passed) RawajSuccessContainer else RawajGoldContainer,
                        contentColor = if (latestCode.passed) RawajSuccess else RawajGold
                    )
                }
            }

            Text(
                text = latestCode.titleAr.ifBlank { latestCode.targetId },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onResumeCode,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("home_quick_resume_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("متابعة التحرير")
                }

                OutlinedButton(
                    onClick = onOpenSavedCodes,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("home_open_saved_codes_button")
                ) {
                    Text("سجل الأكواد")
                }
            }
        }
    }
}
