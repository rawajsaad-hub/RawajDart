package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.GamificationSummary
import com.example.notifications.DailyReminderScheduler
import com.example.notifications.DailyReminderSettings
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import com.example.ui.theme.RawajWarning
import com.example.ui.theme.RawajWarningContainer

@Composable
fun DailyReminderSettingsCard(
    settings: DailyReminderSettings,
    gamificationSummary: GamificationSummary,
    onUpdateSettings: (DailyReminderSettings) -> Unit,
    onFeedbackMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var permissionDenied by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDenied = false
            val updated = settings.copy(enabled = true)
            onUpdateSettings(updated)
            DailyReminderScheduler.scheduleReminders(context, updated)
            onFeedbackMessage("تم تفعيل التنبيهات اليومية وحماية السلسلة بنجاح!")
        } else {
            permissionDenied = true
            onUpdateSettings(settings.copy(enabled = false))
            onFeedbackMessage("يتطلب تفعيل التنبيهات السماح بإذن الإشعارات أولاً.")
        }
    }

    val handleMasterToggle: (Boolean) -> Unit = { wantEnabled ->
        if (!wantEnabled) {
            permissionDenied = false
            val updated = settings.copy(enabled = false)
            onUpdateSettings(updated)
            DailyReminderScheduler.cancelReminders(context)
            onFeedbackMessage("تم إيقاف التنبيهات اليومية.")
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !DailyReminderScheduler.hasNotificationPermission(context)
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                permissionDenied = false
                val updated = settings.copy(enabled = true)
                onUpdateSettings(updated)
                DailyReminderScheduler.scheduleReminders(context, updated)
                onFeedbackMessage("تم تفعيل التذكير اليومي الساعة ${updated.formattedTimeAr}.")
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_reminder_settings_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (settings.enabled) RawajGold.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        shape = RoundedCornerShape(12.dp),
                        color = if (settings.enabled) RawajGoldContainer else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Icon(
                            imageVector = if (settings.enabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                            contentDescription = null,
                            tint = if (settings.enabled) RawajGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "التنبيهات اليومية وحماية السلسلة",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (settings.enabled) {
                                "مفعّلة • تذكير يومي الساعة ${settings.formattedTimeAr}"
                            } else {
                                "متوقفة • فعّلها للتذكير بالتحدي والحفاظ على الـ Streak"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (settings.enabled) RawajSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = settings.enabled,
                    onCheckedChange = handleMasterToggle,
                    modifier = Modifier.testTag("reminder_master_switch")
                )
            }

            // Live Streak Protection Status
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (gamificationSummary.isActiveToday) RawajSuccessContainer else RawajWarningContainer.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (gamificationSummary.isActiveToday) RawajSuccess else RawajWarning,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (gamificationSummary.isActiveToday) {
                            "سلسلتك اليوم محمية (${gamificationSummary.effectiveStreakDays} يوم) ✓"
                        } else if (gamificationSummary.effectiveStreakDays > 0) {
                            "سلسلتك (${gamificationSummary.effectiveStreakDays} يوم) بانتظار نشاطك قبل منتصف الليل!"
                        } else {
                            "أتمم تحدياً أو درساً اليوم لبدء سلسلة تعلم جديدة."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (gamificationSummary.isActiveToday) RawajSuccess else RawajWarning,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            AnimatedVisibility(visible = permissionDenied) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تم رفض إذن الإشعارات. يمكنك تفعيله من إعدادات النظام.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                }
                                runCatching { context.startActivity(intent) }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("الإعدادات")
                        }
                    }
                }
            }

            AnimatedVisibility(visible = settings.enabled) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HorizontalDivider()

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "وقت التذكير اليومي بالتحدي:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DailyReminderScheduler.timePresets.forEach { preset ->
                            val selected = settings.hour == preset.hour && settings.minute == preset.minute
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    val updated = settings.copy(hour = preset.hour, minute = preset.minute)
                                    onUpdateSettings(updated)
                                    DailyReminderScheduler.scheduleReminders(context, updated)
                                    onFeedbackMessage("تم ضبط موعد التذكير اليومي على ${preset.labelAr}.")
                                },
                                label = { Text(preset.labelAr) },
                                modifier = Modifier.testTag("reminder_preset_${preset.hour}_${preset.minute}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تذكير إنقاذ السلسلة قبل نهاية اليوم",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "تنبيه إضافي الساعة 10:30 مساءً فقط إذا لم تُكمل نشاطاً بعد",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = settings.streakRescueEnabled,
                            onCheckedChange = { rescueEnabled ->
                                val updated = settings.copy(streakRescueEnabled = rescueEnabled)
                                onUpdateSettings(updated)
                                DailyReminderScheduler.scheduleReminders(context, updated)
                            },
                            modifier = Modifier.testTag("reminder_streak_rescue_switch")
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val sent = DailyReminderScheduler.postTestNotification(
                                context = context,
                                effectiveStreakDays = gamificationSummary.effectiveStreakDays
                            )
                            if (sent) {
                                onFeedbackMessage("تم إرسال إشعار تجريبي الآن! تحقق من شريط الإشعارات.")
                            } else {
                                onFeedbackMessage("يرجى منح إذن الإشعارات أولاً لإرسال التنبيه.")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("reminder_send_test_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("إرسال إشعار تجريبي الآن")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyReminderSettingsSheet(
    settings: DailyReminderSettings,
    gamificationSummary: GamificationSummary,
    onUpdateSettings: (DailyReminderSettings) -> Unit,
    onFeedbackMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DailyReminderSettingsCard(
                settings = settings,
                gamificationSummary = gamificationSummary,
                onUpdateSettings = onUpdateSettings,
                onFeedbackMessage = onFeedbackMessage
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}
