package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
    onOpenAdminPortal: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val overallProgress = if (totalLessonsCount > 0) {
        (doneLessonsCount.toFloat() / totalLessonsCount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val progressPercent = (overallProgress * 100).toInt()
    val isCurrentlyLight = themeMode == AppThemeMode.LIGHT

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rawaj_app_header")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            // Row 1: App Logo + Brand Title + Screenshot Element Icons + Services & Settings Dropdown
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand Logo + Title
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.rawaj_icon_src_1797067336017),
                            contentDescription = "شعار تطبيق Rawaj Dart",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.clip(RoundedCornerShape(12.dp))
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
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = sectionSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Header Action Icons (Daily Challenge, Leaderboard, Global Search, Dropdown Menu)
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. Daily Challenge Icon (from screenshot)
                    IconButton(
                        onClick = onOpenDailyChallenges,
                        modifier = Modifier.testTag("header_daily_challenge_button")
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = if (isTodayChallengeSolved) "تحدي اليوم مكتمل" else "تحدي اليوم",
                                tint = if (isTodayChallengeSolved) RawajSuccess else RawajGold,
                                modifier = Modifier.size(23.dp)
                            )
                            if (!isTodayChallengeSolved) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(RawajGold)
                                )
                            }
                        }
                    }

                    // 2. Leaderboard Icon (from screenshot)
                    IconButton(
                        onClick = onOpenLeaderboard,
                        modifier = Modifier.testTag("header_leaderboard_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Leaderboard,
                            contentDescription = "لوحة المتصدرين",
                            tint = RawajGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // 3. Global Curriculum Search Icon
                    IconButton(
                        onClick = onOpenGlobalSearch,
                        modifier = Modifier.testTag("open_global_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "البحث الشامل في المنهج",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // 4. Dropdown Menu Icon for Services & Settings
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.testTag("header_services_settings_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "قائمة الإعدادات والخدمات",
                                tint = MaterialTheme.colorScheme.primary,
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
                                title = "التنبيهات اليومية وحماية السلسلة",
                                subtitle = if (reminderSettings.enabled) "مفعّلة يومياً الساعة ${reminderSettings.formattedTimeAr}" else "متوقفة • اضغط للضبط",
                                icon = if (reminderSettings.enabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                                iconContainer = if (reminderSettings.enabled) RawajSuccessContainer else RawajGoldContainer,
                                iconTint = if (reminderSettings.enabled) RawajSuccess else RawajGold,
                                testTag = "open_reminder_settings_button",
                                onClick = {
                                    menuExpanded = false
                                    onOpenReminderSettings()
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

            // Row 2: Compact Overall Progress + Diploma Status Strip (from screenshot)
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
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$progressPercent%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { overallProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }

                when {
                    isGuest -> Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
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
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "زائر • سجل للدبلوم",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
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
                        color = RawajGoldContainer,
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
                                tint = RawajGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "أكمل التسجيل",
                                style = MaterialTheme.typography.labelSmall,
                                color = RawajGold,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
            )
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
