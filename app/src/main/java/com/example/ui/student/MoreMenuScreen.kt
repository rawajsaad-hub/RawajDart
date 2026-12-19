package com.example.ui.student

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.FlashcardDeck
import com.example.data.curriculum.FlutterCheatSheetCatalog
import com.example.data.curriculum.GamificationSummary
import com.example.data.curriculum.InterviewQuestionBank
import com.example.data.curriculum.StudentWeaknessProfile
import com.example.notifications.DailyReminderSettings
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AdminPrimary
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajPlum
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreMenuBottomSheet(
    gamificationSummary: GamificationSummary,
    weaknessProfile: StudentWeaknessProfile,
    aiChallengesCount: Int,
    savedCodesCount: Int,
    masteredInterviewCount: Int = 0,
    dueFlashcardsCount: Int = 0,
    bookmarkedCheatSheetCount: Int = 0,
    studyNotesCount: Int = 0,
    readinessPercent: Int = 0,
    todayFocusMinutes: Int = 0,
    dailyFocusTargetMinutes: Int = 45,
    myLeaderboardRank: Int?,
    reminderSettings: DailyReminderSettings,
    unreadNotificationsCount: Int = 0,
    onOpenNotificationsInbox: () -> Unit = {},
    onOpenSupportCenter: () -> Unit = {},
    onOpenWorkshops: () -> Unit = {},
    onOpenInterviewPrep: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenCheatSheet: () -> Unit,
    onOpenNotesAndAnalytics: () -> Unit,
    onOpenStudyPlanner: () -> Unit,
    onOpenGlobalSearch: () -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenPortfolio: () -> Unit,
    onOpenAiChallenges: () -> Unit,
    onOpenDailyChallenges: () -> Unit,
    onOpenDartSandbox: () -> Unit,
    onOpenSavedCodes: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenBadgesGallery: () -> Unit,
    onOpenReminderSettings: () -> Unit,
    onOpenAdminPortal: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var aiGeneratorExpanded by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.testTag("more_menu_bottom_sheet")
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .navigationBarsPadding()
            ) {
            // Sheet Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "المزيد",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "الأدوات الإضافية ومولّد التحديات والإعدادات",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_more_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "إغلاق قائمة المزيد",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. ملخص سريع للتقدم والسلسلة
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("more_summary_card"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "المرتبة الحالية: ${gamificationSummary.rankTitleAr}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(
                                    text = "${gamificationSummary.totalXp} XP",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary,
                                    icon = Icons.Default.Bolt
                                )
                                StatusBadge(
                                    text = "${gamificationSummary.effectiveStreakDays} يوم Streak",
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
                    }
                }

                // 2. أدوات التدريب والمنافسة (مع إخفاء بطاقة مولّد التحديات الذكية AI داخلها)
                item {
                    Text(
                        text = "أدوات التدريب والمنافسة",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            MoreMenuRowItem(
                                title = "المعلّم الذكي التفاعلي (AI Tutor)",
                                subtitle = "محادثة فورية لشرح Dart وFlutter وتصحيح الأكواد والصور",
                                icon = Icons.Default.AutoAwesome,
                                iconContainerColor = RawajCyanContainer,
                                iconTint = RawajCyan,
                                onClick = {
                                    onDismiss()
                                    onOpenAiTutor()
                                },
                                testTag = "more_ai_tutor_item"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            MoreMenuRowItem(
                                title = "ملفي الأكاديمي وكشف الدرجات (PDF)",
                                subtitle = "تصدير كشف الدرجات الموثّق بـ QR وملخص السيرة الذاتية",
                                icon = Icons.Default.WorkspacePremium,
                                iconContainerColor = RawajGoldContainer,
                                iconTint = RawajGold,
                                onClick = {
                                    onDismiss()
                                    onOpenPortfolio()
                                },
                                testTag = "more_portfolio_item"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            MoreMenuRowItem(
                                title = "الورش المباشرة والفعاليات الأكاديمية",
                                subtitle = "احجز مقعدك في جلسات المراجعة والورش التطبيقية الحيّة",
                                icon = Icons.Default.CalendarMonth,
                                iconContainerColor = RawajGoldContainer,
                                iconTint = RawajGold,
                                onClick = {
                                    onDismiss()
                                    onOpenWorkshops()
                                },
                                testTag = "more_workshops_item"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            // بطاقة مولّد التحديات الذكية AI (مطوية ومخفية داخل المزيد حتى الضغط عليها)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("more_ai_challenge_generator_card")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { aiGeneratorExpanded = !aiGeneratorExpanded }
                                        .heightIn(min = 64.dp)
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                        .testTag("more_toggle_ai_generator_row"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Psychology,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .padding(10.dp)
                                                .size(20.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "مولّد التحديات الذكية AI",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (aiChallengesCount > 0) {
                                                StatusBadge(
                                                    text = "$aiChallengesCount",
                                                    containerColor = RawajCyanContainer,
                                                    contentColor = RawajCyan
                                                )
                                            }
                                        }
                                        Text(
                                            text = "نقطة التركيز: ${weaknessProfile.primaryWeakTopic.shortLabelAr} • ${weaknessProfile.activeLevel.titleAr}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = if (aiGeneratorExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (aiGeneratorExpanded) "إخفاء مولّد التحديات" else "عرض مولّد التحديات",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }

                                AnimatedVisibility(
                                    visible = aiGeneratorExpanded,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = weaknessProfile.diagnosticSummaryAr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Button(
                                                onClick = {
                                                    onDismiss()
                                                    onOpenAiChallenges()
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                                modifier = Modifier
                                                    .weight(1.35f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("more_open_ai_challenges_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.AutoAwesome,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = "ولّد تحدي مخصص",
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    onDismiss()
                                                    onOpenReminderSettings()
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("more_streak_reminder_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.NotificationsActive,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = "تذكير السلسلة",
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            MoreMenuRowItem(
                                title = "التحضير لمقابلات العمل AI",
                                subtitle = if (masteredInterviewCount > 0) {
                                    "أتقنت $masteredInterviewCount من ${InterviewQuestionBank.allQuestions.size} سؤال • مقابلة AI تفاعلية"
                                } else {
                                    "بنك ${InterviewQuestionBank.allQuestions.size} سؤال لجميع المسارات مع محاكاة مقابلة AI"
                                },
                                icon = Icons.Default.WorkOutline,
                                iconContainerColor = RawajCyanContainer,
                                iconTint = RawajCyan,
                                onClick = {
                                    onDismiss()
                                    onOpenInterviewPrep()
                                },
                                testTag = "more_interview_prep_item"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            MoreMenuRowItem(
                                title = "بطاقات المراجعة السريعة (Flashcards)",
                                subtitle = if (dueFlashcardsCount > 0) {
                                    "$dueFlashcardsCount بطاقة مستحقة اليوم • التكرار المتباعد لجميع المسارات"
                                } else {
                                    "أتممت مراجعة اليوم ✓ • ${FlashcardDeck.allCards.size} بطاقة لكل المسارات"
                                },
                                icon = Icons.Default.Style,
                                iconContainerColor = RawajPlum.copy(alpha = 0.14f),
                                iconTint = RawajPlum,
                                onClick = {
                                    onDismiss()
                                    onOpenFlashcards()
                                },
                                testTag = "more_flashcards_item"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            MoreMenuRowItem(
                                title = "مرجع Flutter السريع (Cheat Sheet)",
                                subtitle = if (bookmarkedCheatSheetCount > 0) {
                                    "${FlutterCheatSheetCatalog.allItems.size} مرجع Widget جاهز للنسخ • $bookmarkedCheatSheetCount في المفضلة"
                                } else {
                                    "${FlutterCheatSheetCatalog.allItems.size} مكوناً ونمطاً في Flutter بأكواد جاهزة ونصائح"
                                },
                                icon = Icons.Default.Widgets,
                                iconContainerColor = RawajCyanContainer,
                                iconTint = RawajCyan,
                                onClick = {
                                    onDismiss()
                                    onOpenCheatSheet()
                                },
                                testTag = "more_cheatsheet_item"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            MoreMenuRowItem(
                                title = "دفتر الملاحظات وتحليلات التقدم",
                                subtitle = "الجاهزية الشاملة $readinessPercent% • $studyNotesCount ملاحظة شخصية محفوظة",
                                icon = Icons.Default.Analytics,
                                iconContainerColor = RawajGoldContainer,
                                iconTint = RawajGold,
                                onClick = {
                                    onDismiss()
                                    onOpenNotesAndAnalytics()
                                },
                                testTag = "more_notes_analytics_item"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            MoreMenuRowItem(
                                title = "مخطط الدراسة ومؤقت التركيز",
                                subtitle = if (todayFocusMinutes >= dailyFocusTargetMinutes) {
                                    "أتممت هدف اليوم ($todayFocusMinutes د) ✓ • خطة 7 أيام"
                                } else {
                                    "$todayFocusMinutes / $dailyFocusTargetMinutes دقيقة تركيز اليوم • Pomodoro وخطة 7 أيام"
                                },
                                icon = Icons.Default.Timer,
                                iconContainerColor = RawajPlum.copy(alpha = 0.14f),
                                iconTint = RawajPlum,
                                onClick = {
                                    onDismiss()
                                    onOpenStudyPlanner()
                                },
                                testTag = "more_study_planner_item"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            MoreMenuRowItem(
                                title = "البحث الشامل في المنهج",
                                subtitle = "ابحث فوراً في دروس Dart و Flutter والمقابلات والبطاقات",
                                icon = Icons.Default.Search,
                                iconContainerColor = RawajSuccessContainer,
                                iconTint = RawajSuccess,
                                onClick = {
                                    onDismiss()
                                    onOpenGlobalSearch()
                                },
                                testTag = "more_global_search_item"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            MoreMenuRowItem(
                                title = "التحديات اليومية والـ Streak",
                                subtitle = if (gamificationSummary.isActiveToday) {
                                    "نشاط اليوم مسجل ✓ • تصفح بنك التحديات"
                                } else {
                                    "أتمم تحدي اليوم لحماية سلسلتك"
                                },
                                icon = Icons.Default.Star,
                                iconContainerColor = RawajGoldContainer,
                                iconTint = RawajGold,
                                onClick = {
                                    onDismiss()
                                    onOpenDailyChallenges()
                                },
                                testTag = "more_daily_challenges_item"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            MoreMenuRowItem(
                                title = "مختبر Dart الحر",
                                subtitle = "اكتب وجرّب أكواد Dart بحرية مع المراجعة الذكية",
                                icon = Icons.Default.Terminal,
                                iconContainerColor = RawajPlum.copy(alpha = 0.14f),
                                iconTint = RawajPlum,
                                onClick = {
                                    onDismiss()
                                    onOpenDartSandbox()
                                },
                                testTag = "more_dart_sandbox_item"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            MoreMenuRowItem(
                                title = "سجل أكوادي وحلولي المحفوظة",
                                subtitle = if (savedCodesCount > 0) {
                                    "$savedCodesCount أكواد محفوظة للمراجعة والمتابعة"
                                } else {
                                    "تُحفظ أكوادك ومسوداتك تلقائياً هنا"
                                },
                                icon = Icons.Default.History,
                                iconContainerColor = RawajCyanContainer,
                                iconTint = RawajCyan,
                                onClick = {
                                    onDismiss()
                                    onOpenSavedCodes()
                                },
                                testTag = "more_saved_codes_item"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            MoreMenuRowItem(
                                title = "لوحة المتصدرين والتحفيز",
                                subtitle = if (myLeaderboardRank != null) {
                                    "مركزك الحالي #$myLeaderboardRank • نافس زملاءك"
                                } else {
                                    "شاهد ترتيب طلاب الدبلوم بالـ XP والسلسلة"
                                },
                                icon = Icons.Default.Leaderboard,
                                iconContainerColor = RawajGoldContainer,
                                iconTint = RawajGold,
                                onClick = {
                                    onDismiss()
                                    onOpenLeaderboard()
                                },
                                testTag = "more_leaderboard_item"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            MoreMenuRowItem(
                                title = "معرض الشارات والإنجازات",
                                subtitle = "فتحت ${gamificationSummary.unlockedBadgesCount} من ${gamificationSummary.totalBadgesCount} شارة",
                                icon = Icons.Default.EmojiEvents,
                                iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                iconTint = MaterialTheme.colorScheme.primary,
                                onClick = {
                                    onDismiss()
                                    onOpenBadgesGallery()
                                },
                                testTag = "more_badges_item"
                            )
                        }
                    }
                }

                // 3. الإعدادات والتنبيهات والإدارة
                item {
                    Text(
                        text = "الإعدادات والتنبيهات",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            MoreMenuRowItem(
                                title = "صندوق التنبيهات وتحديثات الإدارة",
                                subtitle = if (unreadNotificationsCount > 0) {
                                    "$unreadNotificationsCount تنبيه جديد • حالة القبول، المشاريع والتذكيرات"
                                } else {
                                    "تحديثات الإدارة وملاحظات المشاريع وتنبيهات الدراسة"
                                },
                                icon = Icons.Default.NotificationsActive,
                                iconContainerColor = if (unreadNotificationsCount > 0) MaterialTheme.colorScheme.primaryContainer else RawajCyanContainer,
                                iconTint = if (unreadNotificationsCount > 0) MaterialTheme.colorScheme.primary else RawajCyan,
                                onClick = {
                                    onDismiss()
                                    onOpenNotificationsInbox()
                                },
                                testTag = "more_notifications_inbox_item"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            MoreMenuRowItem(
                                title = "مركز الدعم والتواصل الأكاديمي",
                                subtitle = "افتح تذكرة دعم أو تابع ردود الإدارة على استفساراتك",
                                icon = Icons.Default.SupportAgent,
                                iconContainerColor = RawajCyanContainer,
                                iconTint = RawajCyan,
                                onClick = {
                                    onDismiss()
                                    onOpenSupportCenter()
                                },
                                testTag = "more_support_center_item"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            MoreMenuRowItem(
                                title = "التنبيهات اليومية وحماية السلسلة",
                                subtitle = if (reminderSettings.enabled) {
                                    "مفعّلة يومياً الساعة ${reminderSettings.formattedTimeAr}"
                                } else {
                                    "متوقفة حالياً • اضغط للتفعيل وضبط الوقت"
                                },
                                icon = if (reminderSettings.enabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                                iconContainerColor = if (reminderSettings.enabled) RawajSuccessContainer else RawajGoldContainer,
                                iconTint = if (reminderSettings.enabled) RawajSuccess else RawajGold,
                                onClick = {
                                    onDismiss()
                                    onOpenReminderSettings()
                                },
                                testTag = "more_reminder_settings_item"
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            MoreMenuRowItem(
                                title = "بوابة إدارة التطبيق المستقلة",
                                subtitle = "لوحة تحكم الإدارة لاعتماد الطلاب ومراجعة المشاريع",
                                icon = Icons.Default.AdminPanelSettings,
                                iconContainerColor = AdminPrimary.copy(alpha = 0.14f),
                                iconTint = AdminPrimary,
                                onClick = {
                                    onDismiss()
                                    onOpenAdminPortal()
                                },
                                testTag = "more_admin_portal_item"
                            )
                        }
                    }
                }

                item {
                    com.example.ui.components.RawajContactChannelsCard(
                        testTagPrefix = "more_contact"
                    )
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
            }
        }
    }
}

@Composable
private fun MoreMenuRowItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconContainerColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = iconContainerColor
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier
                    .padding(10.dp)
                    .size(20.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
