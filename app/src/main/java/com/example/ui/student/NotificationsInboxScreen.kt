package com.example.ui.student

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.GamificationSummary
import com.example.notifications.AcademyNotificationItem
import com.example.notifications.AcademyNotificationsEngine
import com.example.notifications.DailyReminderScheduler
import com.example.notifications.DailyReminderSettings
import com.example.notifications.InboxFilter
import com.example.notifications.NotificationActionTarget
import com.example.notifications.NotificationCategory
import com.example.notifications.NotificationUrgency
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajPlum
import com.example.ui.theme.RawajPlumDeep
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsInboxScreen(
    notifications: List<AcademyNotificationItem>,
    reminderSettings: DailyReminderSettings,
    gamificationSummary: GamificationSummary,
    dueFlashcardsCount: Int,
    initialTab: Int = 0,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: (List<String>) -> Unit,
    onNotificationAction: (AcademyNotificationItem) -> Unit,
    onUpdateReminderSettings: (DailyReminderSettings) -> Unit,
    onFeedbackMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var selectedFilter by remember { mutableStateOf(InboxFilter.ALL) }
    var pendingSettingsAfterPermission by remember { mutableStateOf<DailyReminderSettings?>(null) }
    var pendingTestAfterPermission by remember { mutableStateOf(false) }

    val unreadCount = remember(notifications) { AcademyNotificationsEngine.unreadCount(notifications) }
    val filteredNotifications = remember(notifications, selectedFilter) {
        AcademyNotificationsEngine.filterItems(notifications, selectedFilter)
    }

    fun applyReminderSettings(updated: DailyReminderSettings, showMessage: Boolean = true) {
        onUpdateReminderSettings(updated)
        if (updated.enabled) {
            DailyReminderScheduler.scheduleReminders(context, updated)
            if (showMessage) {
                onFeedbackMessage("تم حفظ التذكير اليومي الساعة ${updated.formattedTimeAr} ✓")
            }
        } else {
            DailyReminderScheduler.cancelReminders(context)
            if (showMessage) {
                onFeedbackMessage("تم إيقاف التذكيرات اليومية")
            }
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingSettingsAfterPermission?.let { applyReminderSettings(it) }
            if (pendingTestAfterPermission) {
                val posted = DailyReminderScheduler.postTestNotification(
                    context = context,
                    effectiveStreakDays = gamificationSummary.effectiveStreakDays
                )
                onFeedbackMessage(
                    if (posted) "تم إرسال تنبيه تجريبي بنجاح ✓" else "تعذر إرسال التنبيه التجريبي"
                )
            }
        } else {
            onFeedbackMessage("يرجى السماح بإذن الإشعارات لتلقي تذكيرات الدراسة اليومية.")
        }
        pendingSettingsAfterPermission = null
        pendingTestAfterPermission = false
    }

    fun requestEnableOrApply(target: DailyReminderSettings) {
        if (!target.enabled || DailyReminderScheduler.hasNotificationPermission(context)) {
            applyReminderSettings(target)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingSettingsAfterPermission = target
            pendingTestAfterPermission = false
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            applyReminderSettings(target)
        }
    }

    fun triggerTestNotification() {
        if (DailyReminderScheduler.hasNotificationPermission(context)) {
            val posted = DailyReminderScheduler.postTestNotification(
                context = context,
                effectiveStreakDays = gamificationSummary.effectiveStreakDays
            )
            onFeedbackMessage(
                if (posted) "تم إرسال تنبيه تجريبي الآن — تحقق من شريط الإشعارات ✓" else "تعذر إرسال التنبيه التجريبي"
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingSettingsAfterPermission = null
            pendingTestAfterPermission = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "التنبيهات وتذكيرات الدراسة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (unreadCount > 0) "$unreadCount تنبيه غير مقروء" else "كل التنبيهات مقروءة ✓",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("notifications_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة"
                        )
                    }
                },
                actions = {
                    if (selectedTab == 0 && unreadCount > 0) {
                        TextButton(
                            onClick = { onMarkAllRead(notifications.map { it.id }) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("notifications_mark_all_read_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DoneAll,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("قراءة الكل")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .widthIn(max = 680.dp)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.testTag("notifications_tab_inbox"),
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("صندوق التنبيهات")
                            if (unreadCount > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = if (unreadCount > 9) "9+" else "$unreadCount",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.testTag("notifications_tab_reminders"),
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("التذكيرات الذكية")
                            if (reminderSettings.enabled) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(RawajSuccess)
                                )
                            }
                        }
                    }
                )
            }

            if (selectedTab == 0) {
                NotificationsInboxTab(
                    notifications = filteredNotifications,
                    selectedFilter = selectedFilter,
                    onSelectFilter = { selectedFilter = it },
                    onMarkRead = onMarkRead,
                    onNotificationAction = onNotificationAction,
                    onOpenReminderTab = { selectedTab = 1 },
                    reminderEnabled = reminderSettings.enabled,
                    reminderTimeAr = reminderSettings.formattedTimeAr
                )
            } else {
                SmartRemindersTab(
                    settings = reminderSettings,
                    gamificationSummary = gamificationSummary,
                    dueFlashcardsCount = dueFlashcardsCount,
                    onToggleEnabled = { enabled ->
                        requestEnableOrApply(reminderSettings.copy(enabled = enabled))
                    },
                    onToggleStreakRescue = { rescue ->
                        applyReminderSettings(reminderSettings.copy(streakRescueEnabled = rescue), showMessage = false)
                    },
                    onToggleFlashcardsAlert = { alert ->
                        applyReminderSettings(reminderSettings.copy(flashcardsAlertEnabled = alert), showMessage = false)
                    },
                    onSelectTime = { hour, minute ->
                        requestEnableOrApply(reminderSettings.copy(enabled = true, hour = hour, minute = minute))
                    },
                    onAdjustMinutes = { delta ->
                        requestEnableOrApply(reminderSettings.adjustByMinutes(delta).copy(enabled = true))
                    },
                    onSendTestNotification = ::triggerTestNotification
                )
            }
        }
    }
}

@Composable
private fun NotificationsInboxTab(
    notifications: List<AcademyNotificationItem>,
    selectedFilter: InboxFilter,
    onSelectFilter: (InboxFilter) -> Unit,
    onMarkRead: (String) -> Unit,
    onNotificationAction: (AcademyNotificationItem) -> Unit,
    onOpenReminderTab: () -> Unit,
    reminderEnabled: Boolean,
    reminderTimeAr: String
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick Reminder Status Strip
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (reminderEnabled) RawajSuccessContainer else RawajGoldContainer,
                border = BorderStroke(
                    1.dp,
                    (if (reminderEnabled) RawajSuccess else RawajGold).copy(alpha = 0.35f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenReminderTab)
                    .testTag("inbox_reminder_status_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (reminderEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                        contentDescription = null,
                        tint = if (reminderEnabled) RawajSuccess else RawajGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (reminderEnabled) "التذكير اليومي مفعّل ($reminderTimeAr)" else "فعّل تذكيرات الدراسة الذكية",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (reminderEnabled) RawajSuccess else RawajPlumDeep
                        )
                        Text(
                            text = if (reminderEnabled) {
                                "حماية تلقائية لسلسلة التعلّم وتنبيه البطاقات المستحقة"
                            } else {
                                "اضغط لضبط وقت الدراسة وحماية سلسلة الأيام من الانقطاع"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InboxFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { onSelectFilter(filter) },
                        label = { Text(filter.labelAr) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("inbox_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (notifications.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = RawajSuccess,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "لا توجد تنبيهات في هذا القسم حالياً",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "ستظهر هنا فوراً تحديثات الإدارة، تقييمات مشاريعك، إعلانات الأكاديمية وتنبيهات الدراسة الذكية.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(notifications, key = { it.id }) { item ->
                NotificationInboxCard(
                    item = item,
                    onMarkRead = { onMarkRead(item.id) },
                    onActionClick = {
                        onMarkRead(item.id)
                        onNotificationAction(item)
                    }
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun NotificationInboxCard(
    item: AcademyNotificationItem,
    onMarkRead: () -> Unit,
    onActionClick: () -> Unit
) {
    val (accentColor, containerColor, icon) = when (item.category) {
        NotificationCategory.ADMIN_FEEDBACK -> Triple(
            if (item.urgency == NotificationUrgency.HIGH) RawajPlum else RawajCyan,
            if (item.urgency == NotificationUrgency.HIGH) MaterialTheme.colorScheme.primaryContainer else RawajCyanContainer,
            Icons.Default.Verified
        )
        NotificationCategory.STUDY_STREAK -> Triple(
            if (item.urgency == NotificationUrgency.HIGH) RawajGold else RawajCyan,
            if (item.urgency == NotificationUrgency.HIGH) RawajGoldContainer else RawajCyanContainer,
            Icons.Default.LocalFireDepartment
        )
        NotificationCategory.ANNOUNCEMENTS -> Triple(
            RawajPlum,
            MaterialTheme.colorScheme.primaryContainer,
            Icons.Default.Campaign
        )
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isRead) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        ),
        border = BorderStroke(
            width = if (item.isRead) 1.dp else 1.4.dp,
            color = if (item.isRead) {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
            } else {
                accentColor.copy(alpha = 0.45f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (!item.isRead) onMarkRead()
            }
            .testTag("notification_card_${item.id.take(24)}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = containerColor
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(18.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = containerColor
                    ) {
                        Text(
                            text = item.badgeAr,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                if (!item.isRead) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                        )
                        Text(
                            text = "جديد",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                }
            }

            Text(
                text = item.titleAr,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = item.bodyAr,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (item.actionLabelAr != null && item.actionTarget != NotificationActionTarget.None) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onActionClick,
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(item.actionLabelAr, color = Color.White)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmartRemindersTab(
    settings: DailyReminderSettings,
    gamificationSummary: GamificationSummary,
    dueFlashcardsCount: Int,
    onToggleEnabled: (Boolean) -> Unit,
    onToggleStreakRescue: (Boolean) -> Unit,
    onToggleFlashcardsAlert: (Boolean) -> Unit,
    onSelectTime: (Int, Int) -> Unit,
    onAdjustMinutes: (Int) -> Unit,
    onSendTestNotification: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Summary Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(RawajPlumDeep, RawajPlum)
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = RawajGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "مدرب الالتزام الذكي",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "حافظ على سلسلتك الحالية (${gamificationSummary.effectiveStreakDays} يوم) ومراجعة بطاقاتك المستحقة ($dueFlashcardsCount بطاقة) دون تفويت يوم واحد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }

        // Master Toggles Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ReminderToggleRow(
                        icon = Icons.Default.NotificationsActive,
                        iconTint = if (settings.enabled) RawajSuccess else RawajGold,
                        title = "تفعيل التذكير اليومي للدراسة",
                        subtitle = if (settings.enabled) "مجدول يومياً الساعة ${settings.formattedTimeAr}" else "متوقف حالياً",
                        checked = settings.enabled,
                        onCheckedChange = onToggleEnabled,
                        testTag = "smart_reminder_master_switch"
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    ReminderToggleRow(
                        icon = Icons.Default.LocalFireDepartment,
                        iconTint = RawajGold,
                        title = "إنقاذ السلسلة قبل نهاية اليوم (10:30 مساءً)",
                        subtitle = "يُرسل فقط إذا لم تسجل نشاطاً خلال اليوم",
                        checked = settings.streakRescueEnabled,
                        enabled = settings.enabled,
                        onCheckedChange = onToggleStreakRescue,
                        testTag = "smart_reminder_streak_rescue_switch"
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    ReminderToggleRow(
                        icon = Icons.Default.Style,
                        iconTint = RawajCyan,
                        title = "تضمين تنبيه بطاقات المراجعة المستحقة",
                        subtitle = "يُذكّرك بعدد بطاقات Flashcards المستحقة يومياً",
                        checked = settings.flashcardsAlertEnabled,
                        enabled = settings.enabled,
                        onCheckedChange = onToggleFlashcardsAlert,
                        testTag = "smart_reminder_flashcards_switch"
                    )
                }
            }
        }

        // Time Picker & Custom Stepper Card
        item {
            Card(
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "تخصيص وقت التذكير اليومي",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Fine-tune +/- 15 minutes stepper
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { onAdjustMinutes(-15) },
                                modifier = Modifier.testTag("reminder_time_minus_15")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "إنقاص 15 دقيقة",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = settings.formattedTimeAr,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "تعديل دقيق بفاصل 15 دقيقة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { onAdjustMinutes(15) },
                                modifier = Modifier.testTag("reminder_time_plus_15")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "زيادة 15 دقيقة",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Quick Time Presets
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DailyReminderScheduler.timePresets.forEach { preset ->
                            val isSelected = settings.hour == preset.hour && settings.minute == preset.minute
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectTime(preset.hour, preset.minute) },
                                label = { Text(preset.labelAr) },
                                modifier = Modifier.testTag("reminder_preset_${preset.hour}_${preset.minute}")
                            )
                        }
                    }
                }
            }
        }

        // Test Notification Action
        item {
            OutlinedButton(
                onClick = onSendTestNotification,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("smart_reminder_send_test_button")
            ) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("إرسال تنبيه تجريبي الآن")
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ReminderToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) iconTint else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
