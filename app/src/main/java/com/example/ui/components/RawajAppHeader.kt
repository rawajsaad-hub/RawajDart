package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.data.curriculum.GamificationSummary
import com.example.data.local.AppThemeMode
import com.example.data.model.DiplomaStudent
import com.example.notifications.DailyReminderSettings
import com.example.ui.theme.AdminPrimary
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajPlum
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer

@Composable
fun RawajAppHeader(
    sectionSubtitle: String,
    doneLessonsCount: Int,
    totalLessonsCount: Int,
    isGuest: Boolean,
    diplomaProfile: DiplomaStudent?,
    gamificationSummary: GamificationSummary,
    isTodayChallengeSolved: Boolean,
    themeMode: AppThemeMode,
    reminderSettings: DailyReminderSettings,
    dueFlashcardsCount: Int,
    studyNotesCount: Int,
    readinessPercent: Int,
    todayFocusMinutes: Int,
    dailyFocusTargetMinutes: Int,
    savedCodesCount: Int,
    unreadNotificationsCount: Int = 0,
    onOpenNotificationsInbox: () -> Unit = {},
    onOpenSupportCenter: () -> Unit = {},
    onOpenWorkshops: () -> Unit = {},
    onOpenDailyChallenges: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenGlobalSearch: () -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenPortfolio: () -> Unit,
    onOpenDiplomaTab: () -> Unit,
    onOpenInterviewPrep: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenCheatSheet: () -> Unit,
    onOpenNotesAndAnalytics: () -> Unit,
    onOpenStudyPlanner: () -> Unit,
    onOpenDartSandbox: () -> Unit,
    onOpenAiChallenges: () -> Unit,
    onOpenSavedCodes: () -> Unit,
    onOpenBadgesGallery: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenReminderSettings: () -> Unit,
    onOpenAdminPortal: () -> Unit,
    showProgressStrip: Boolean = true
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val overallProgress = if (totalLessonsCount > 0) {
        (doneLessonsCount.toFloat() / totalLessonsCount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val progressPercent = (overallProgress * 100).toInt()
    val isCurrentlyLight = themeMode == AppThemeMode.LIGHT

    val headerBrush = Brush.horizontalGradient(
        colors = listOf(Color(0xFF340042), Color(0xFF520863), Color(0xFF3A004A))
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(headerBrush)
            .testTag("rawaj_app_header"),
        contentAlignment = Alignment.TopCenter
    ) {
        val showSecondaryHeaderIcons = maxWidth >= 400.dp
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 980.dp)
                .statusBarsPadding()
        ) {
            // Row 1: Deep Plum Header with White Rounded Rawaj Brand Mark + Action Icons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand Logo (White Rounded Square with Rawaj Winged Mark) + Title
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(44.dp)
                    ) {
                        AppAssetImage(
                            assetPath = AppImagePaths.LOGO_MARK,
                            contentDescription = "شعار أكاديمية رواج",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = "Rawaj Dart",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = sectionSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.80f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Header Action Icons (Notifications, Daily Challenge, Leaderboard, Search, Menu)
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenNotificationsInbox,
                        modifier = Modifier.testTag("header_notifications_inbox_button")
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = if (unreadNotificationsCount > 0) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                                contentDescription = if (unreadNotificationsCount > 0) "صندوق التنبيهات ($unreadNotificationsCount غير مقروء)" else "صندوق التنبيهات",
                                tint = Color.White,
                                modifier = Modifier.size(23.dp)
                            )
                            if (unreadNotificationsCount > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = RawajGold,
                                    modifier = Modifier.padding(start = 8.dp)
                                ) {
                                    Text(
                                        text = if (unreadNotificationsCount > 9) "9+" else "$unreadNotificationsCount",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF2D0438),
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (showSecondaryHeaderIcons) {
                        IconButton(
                            onClick = onOpenDailyChallenges,
                            modifier = Modifier.testTag("header_daily_challenge_button")
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = if (isTodayChallengeSolved) "تحدي اليوم مكتمل" else "تحدي اليوم",
                                    tint = if (isTodayChallengeSolved) Color(0xFF6EE7B7) else Color(0xFFFCD34D),
                                    modifier = Modifier.size(23.dp)
                                )
                                if (!isTodayChallengeSolved) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFCD34D))
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onOpenLeaderboard,
                            modifier = Modifier.testTag("header_leaderboard_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Leaderboard,
                                contentDescription = "لوحة المتصدرين",
                                tint = Color(0xFFFCD34D),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenGlobalSearch,
                        modifier = Modifier.testTag("open_global_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "البحث الشامل في المنهج",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.testTag("header_services_settings_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "قائمة الإعدادات والخدمات",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier
                                .widthIn(min = 278.dp, max = 330.dp)
                                .testTag("header_services_settings_dropdown")
                        ) {
                            // Summary strip inside dropdown
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "ملخص إنجازاتك",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadge(
                                        text = "${gamificationSummary.totalXp} XP",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.primary,
                                        icon = Icons.Default.Bolt
                                    )
                                    StatusBadge(
                                        text = "${gamificationSummary.effectiveStreakDays} يوم",
                                        containerColor = RawajGoldContainer,
                                        contentColor = RawajGold,
                                        icon = Icons.Default.LocalFireDepartment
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

                            // Section: Services
                            DropdownSectionLabel("الخدمات والأدوات التعليمية")

                            HeaderDropdownItem(
                                title = "تحدي اليوم البرمجي",
                                subtitle = if (isTodayChallengeSolved) "أتممت تحدي اليوم بنجاح ✓" else "حل التحدي اليومي واحمِ سلسلتك",
                                icon = Icons.Default.LocalFireDepartment,
                                iconContainer = RawajGoldContainer,
                                iconTint = RawajGold,
                                testTag = "header_menu_daily_challenge",
                                onClick = {
                                    menuExpanded = false
                                    onOpenDailyChallenges()
                                }
                            )
                            HeaderDropdownItem(
                                title = "لوحة المتصدرين",
                                subtitle = "نافس زملاءك وتابع ترتيبك في الأكاديمية",
                                icon = Icons.Default.Leaderboard,
                                iconContainer = RawajGoldContainer,
                                iconTint = RawajGold,
                                testTag = "header_menu_leaderboard",
                                onClick = {
                                    menuExpanded = false
                                    onOpenLeaderboard()
                                }
                            )
                            HeaderDropdownItem(
                                title = "المعلّم الذكي التفاعلي (AI Tutor)",
                                subtitle = "شرح فوري، تصحيح كود وتحليل صور Dart & Flutter",
                                icon = Icons.Default.AutoAwesome,
                                iconContainer = RawajCyanContainer,
                                iconTint = RawajCyan,
                                testTag = "header_menu_ai_tutor",
                                onClick = {
                                    menuExpanded = false
                                    onOpenAiTutor()
                                }
                            )
                            HeaderDropdownItem(
                                title = "ملفي الأكاديمي وكشف الدرجات PDF",
                                subtitle = "كشف موثق برمز QR وملخص جاهز للـ CV",
                                icon = Icons.Default.WorkspacePremium,
                                iconContainer = RawajGoldContainer,
                                iconTint = RawajGold,
                                testTag = "header_menu_portfolio",
                                onClick = {
                                    menuExpanded = false
                                    onOpenPortfolio()
                                }
                            )
                            HeaderDropdownItem(
                                title = "الورش المباشرة والفعاليات",
                                subtitle = "احجز مقعدك في جلسات Dart & Flutter المباشرة",
                                icon = Icons.Default.CalendarMonth,
                                iconContainer = RawajGoldContainer,
                                iconTint = RawajGold,
                                testTag = "header_menu_workshops",
                                onClick = {
                                    menuExpanded = false
                                    onOpenWorkshops()
                                }
                            )

                            HeaderDropdownItem(
                                title = "التحضير لمقابلات العمل AI",
                                subtitle = "بنك الأسئلة ومحاكاة مقابلة تفاعلية",
                                icon = Icons.Default.WorkOutline,
                                iconContainer = RawajCyanContainer,
                                iconTint = RawajCyan,
                                testTag = "header_menu_interview_prep",
                                onClick = {
                                    menuExpanded = false
                                    onOpenInterviewPrep()
                                }
                            )
                            HeaderDropdownItem(
                                title = "بطاقات المراجعة السريعة",
                                subtitle = if (dueFlashcardsCount > 0) "$dueFlashcardsCount بطاقة مستحقة اليوم" else "مراجعة اليوم مكتملة ✓",
                                icon = Icons.Default.Style,
                                iconContainer = RawajPlum.copy(alpha = 0.14f),
                                iconTint = RawajPlum,
                                testTag = "header_menu_flashcards",
                                onClick = {
                                    menuExpanded = false
                                    onOpenFlashcards()
                                }
                            )
                            HeaderDropdownItem(
                                title = "مرجع Flutter السريع",
                                subtitle = "24 مرجع Widget مع أكواد جاهزة للنسخ",
                                icon = Icons.Default.Widgets,
                                iconContainer = RawajCyanContainer,
                                iconTint = RawajCyan,
                                testTag = "header_menu_cheatsheet",
                                onClick = {
                                    menuExpanded = false
                                    onOpenCheatSheet()
                                }
                            )
                            HeaderDropdownItem(
                                title = "دفتر الملاحظات والتحليلات",
                                subtitle = "الجاهزية $readinessPercent% • $studyNotesCount ملاحظة",
                                icon = Icons.Default.Analytics,
                                iconContainer = RawajGoldContainer,
                                iconTint = RawajGold,
                                testTag = "header_menu_notes_analytics",
                                onClick = {
                                    menuExpanded = false
                                    onOpenNotesAndAnalytics()
                                }
                            )
                            HeaderDropdownItem(
                                title = "مخطط الدراسة ومؤقت التركيز",
                                subtitle = "$todayFocusMinutes / $dailyFocusTargetMinutes د اليوم • خطة 7 أيام",
                                icon = Icons.Default.Timer,
                                iconContainer = RawajPlum.copy(alpha = 0.14f),
                                iconTint = RawajPlum,
                                testTag = "header_menu_study_planner",
                                onClick = {
                                    menuExpanded = false
                                    onOpenStudyPlanner()
                                }
                            )
                            HeaderDropdownItem(
                                title = "مولّد التحديات الذكية AI",
                                subtitle = "تحديات برمجية مخصصة حسب مستواك",
                                icon = Icons.Default.AutoAwesome,
                                iconContainer = MaterialTheme.colorScheme.primaryContainer,
                                iconTint = MaterialTheme.colorScheme.primary,
                                testTag = "header_menu_ai_challenges",
                                onClick = {
                                    menuExpanded = false
                                    onOpenAiChallenges()
                                }
                            )
                            HeaderDropdownItem(
                                title = "مختبر Dart الحر",
                                subtitle = "جرّب واكتب أكواد Dart مع المراجعة الذكية",
                                icon = Icons.Default.Terminal,
                                iconContainer = RawajPlum.copy(alpha = 0.14f),
                                iconTint = RawajPlum,
                                testTag = "header_menu_sandbox",
                                onClick = {
                                    menuExpanded = false
                                    onOpenDartSandbox()
                                }
                            )
                            HeaderDropdownItem(
                                title = "سجل أكوادي المحفوظة",
                                subtitle = if (savedCodesCount > 0) "$savedCodesCount أكواد محفوظة" else "تُحفظ حلولك تلقائياً هنا",
                                icon = Icons.Default.History,
                                iconContainer = RawajCyanContainer,
                                iconTint = RawajCyan,
                                testTag = "header_menu_saved_codes",
                                onClick = {
                                    menuExpanded = false
                                    onOpenSavedCodes()
                                }
                            )
                            HeaderDropdownItem(
                                title = "معرض الشارات والإنجازات",
                                subtitle = "${gamificationSummary.unlockedBadgesCount} من ${gamificationSummary.totalBadgesCount} شارة مفتوحة",
                                icon = Icons.Default.EmojiEvents,
                                iconContainer = RawajGoldContainer,
                                iconTint = RawajGold,
                                testTag = "header_menu_badges",
                                onClick = {
                                    menuExpanded = false
                                    onOpenBadgesGallery()
                                }
                            )

                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                            // Section: Settings
                            DropdownSectionLabel("الإعدادات والحساب")

                            HeaderDropdownItem(
                                title = if (isCurrentlyLight) "التبديل إلى الوضع الداكن" else "التبديل إلى الوضع الفاتح",
                                subtitle = "المظهر الحالي: ${themeMode.labelAr}",
                                icon = if (isCurrentlyLight) Icons.Default.DarkMode else Icons.Default.LightMode,
                                iconContainer = MaterialTheme.colorScheme.primaryContainer,
                                iconTint = MaterialTheme.colorScheme.primary,
                                testTag = "toggle_theme_button",
                                onClick = {
                                    menuExpanded = false
                                    onToggleTheme()
                                }
                            )
                            HeaderDropdownItem(
                                title = "صندوق التنبيهات وتذكيرات الدراسة",
                                subtitle = when {
                                    unreadNotificationsCount > 0 -> "$unreadNotificationsCount تنبيه جديد • تذكير يومي ${if (reminderSettings.enabled) reminderSettings.formattedTimeAr else "متوقف"}"
                                    reminderSettings.enabled -> "التذكير مفعّل يومياً الساعة ${reminderSettings.formattedTimeAr}"
                                    else -> "مراجعة تحديثات الإدارة وضبط التذكيرات"
                                },
                                icon = if (unreadNotificationsCount > 0 || reminderSettings.enabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                                iconContainer = if (unreadNotificationsCount > 0) MaterialTheme.colorScheme.primaryContainer else if (reminderSettings.enabled) RawajSuccessContainer else RawajGoldContainer,
                                iconTint = if (unreadNotificationsCount > 0) MaterialTheme.colorScheme.primary else if (reminderSettings.enabled) RawajSuccess else RawajGold,
                                testTag = "open_reminder_settings_button",
                                onClick = {
                                    menuExpanded = false
                                    onOpenNotificationsInbox()
                                }
                            )
                            HeaderDropdownItem(
                                title = "مركز الدعم والتواصل الأكاديمي",
                                subtitle = "أرسل استفسارك وتابع ردود إدارة الأكاديمية",
                                icon = Icons.Default.SupportAgent,
                                iconContainer = RawajCyanContainer,
                                iconTint = RawajCyan,
                                testTag = "header_menu_support_center",
                                onClick = {
                                    menuExpanded = false
                                    onOpenSupportCenter()
                                }
                            )
                            HeaderDropdownItem(
                                title = "بوابة الدبلوم والتسجيل",
                                subtitle = if (isGuest) "زائر • سجّل لاعتمادك وشهادتك" else "متابعة الاعتماد والشهادات",
                                icon = Icons.Default.WorkspacePremium,
                                iconContainer = MaterialTheme.colorScheme.primaryContainer,
                                iconTint = MaterialTheme.colorScheme.primary,
                                testTag = "header_menu_diploma_portal",
                                onClick = {
                                    menuExpanded = false
                                    onOpenDiplomaTab()
                                }
                            )
                            HeaderDropdownItem(
                                title = "بوابة إدارة التطبيق",
                                subtitle = "لوحة تحكم الإدارة والمشرفين",
                                icon = Icons.Default.AdminPanelSettings,
                                iconContainer = AdminPrimary.copy(alpha = 0.14f),
                                iconTint = AdminPrimary,
                                testTag = "header_menu_admin_portal",
                                onClick = {
                                    menuExpanded = false
                                    onOpenAdminPortal()
                                }
                            )
                        }
                    }
                }
            }

            if (showProgressStrip) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "التقدم العام ($doneLessonsCount من $totalLessonsCount)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$progressPercent%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFCD34D)
                            )
                        }
                        LinearProgressIndicator(
                            progress = { overallProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Color(0xFFFCD34D),
                            trackColor = Color.White.copy(alpha = 0.22f)
                        )
                    }

                    when {
                        isGuest -> Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenDiplomaTab)
                                .testTag("guest_status_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = null,
                                    tint = Color(0xFFFCD34D),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "زائر • سجل للدبلوم",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                        diplomaProfile != null -> Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenDiplomaTab)
                        ) {
                            ApprovalStatusBadge(status = diplomaProfile.statusEnum)
                        }
                        else -> Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFFCD34D),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenDiplomaTab)
                                .testTag("complete_diploma_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF2D0438),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "أكمل التسجيل",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF2D0438),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DropdownSectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
    )
}

@Composable
private fun HeaderDropdownItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconContainer: Color,
    iconTint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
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
        },
        leadingIcon = {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = iconContainer
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier
                        .padding(6.dp)
                        .size(18.dp)
                )
            }
        },
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    )
}
