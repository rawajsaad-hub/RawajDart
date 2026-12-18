package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class DailyReminderSettings(
    val enabled: Boolean = false,
    val hour: Int = 20,
    val minute: Int = 0,
    val streakRescueEnabled: Boolean = true,
    val flashcardsAlertEnabled: Boolean = true
) {
    val formattedTimeAr: String
        get() = formatArabicTime(hour, minute)

    fun adjustByMinutes(deltaMinutes: Int): DailyReminderSettings {
        val total = ((hour * 60 + minute + deltaMinutes) % (24 * 60) + (24 * 60)) % (24 * 60)
        return copy(hour = total / 60, minute = total % 60)
    }

    companion object {
        fun formatArabicTime(hour24: Int, minute: Int): String {
            val h = hour24.coerceIn(0, 23)
            val m = minute.coerceIn(0, 59)
            val isPm = h >= 12
            val h12 = when {
                h == 0 -> 12
                h > 12 -> h - 12
                else -> h
            }
            val period = if (isPm) "مساءً" else "صباحاً"
            return String.format(Locale.US, "%d:%02d %s", h12, m, period)
        }
    }
}

data class ReminderTimePreset(
    val hour: Int,
    val minute: Int,
    val labelAr: String
)

data class ReminderNotificationCopy(
    val titleAr: String,
    val bodyAr: String,
    val destination: String = DailyReminderScheduler.DESTINATION_DAILY_CHALLENGES
)

object DailyReminderScheduler {

    const val CHANNEL_ID = "rawaj_daily_streak_reminders"
    const val ACTION_DAILY_REMINDER = "com.example.notifications.ACTION_DAILY_REMINDER"
    const val ACTION_STREAK_RESCUE = "com.example.notifications.ACTION_STREAK_RESCUE"
    const val EXTRA_OPEN_DESTINATION = "rawaj_open_destination"
    const val DESTINATION_DAILY_CHALLENGES = "daily_challenges"
    const val DESTINATION_NOTIFICATIONS_INBOX = "notifications_inbox"
    const val DESTINATION_FLASHCARDS = "flashcards"

    private const val REQUEST_CODE_DAILY = 4101
    private const val REQUEST_CODE_RESCUE = 4102
    private const val NOTIFICATION_ID_DAILY = 5101
    private const val NOTIFICATION_ID_RESCUE = 5102
    private const val NOTIFICATION_ID_TEST = 5103

    const val RESCUE_HOUR = 22
    const val RESCUE_MINUTE = 30

    val timePresets: List<ReminderTimePreset> = listOf(
        ReminderTimePreset(8, 30, "8:30 صباحاً"),
        ReminderTimePreset(13, 0, "1:00 مساءً"),
        ReminderTimePreset(18, 0, "6:00 مساءً"),
        ReminderTimePreset(20, 0, "8:00 مساءً"),
        ReminderTimePreset(21, 30, "9:30 مساءً"),
        ReminderTimePreset(22, 30, "10:30 مساءً")
    )

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_streak_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = context.getString(R.string.notification_channel_streak_desc)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun computeNextTriggerMillis(
        hour: Int,
        minute: Int,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= nowMillis + 15_000L) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    fun scheduleReminders(context: Context, settings: DailyReminderSettings) {
        val appContext = context.applicationContext
        ensureNotificationChannel(appContext)
        cancelReminders(appContext)
        if (!settings.enabled) return

        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val dailyTrigger = computeNextTriggerMillis(settings.hour, settings.minute)
        val dailyPi = buildAlarmPendingIntent(appContext, ACTION_DAILY_REMINDER, REQUEST_CODE_DAILY)
        scheduleInexactAllowedWhileIdle(alarmManager, dailyTrigger, dailyPi)

        // Schedule end-of-day streak rescue reminder if enabled and at a distinct time
        if (settings.streakRescueEnabled &&
            !(settings.hour == RESCUE_HOUR && settings.minute == RESCUE_MINUTE)
        ) {
            val rescueTrigger = computeNextTriggerMillis(RESCUE_HOUR, RESCUE_MINUTE)
            val rescuePi = buildAlarmPendingIntent(appContext, ACTION_STREAK_RESCUE, REQUEST_CODE_RESCUE)
            scheduleInexactAllowedWhileIdle(alarmManager, rescueTrigger, rescuePi)
        }
    }

    fun cancelReminders(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(buildAlarmPendingIntent(appContext, ACTION_DAILY_REMINDER, REQUEST_CODE_DAILY))
        alarmManager.cancel(buildAlarmPendingIntent(appContext, ACTION_STREAK_RESCUE, REQUEST_CODE_RESCUE))
    }

    private fun scheduleInexactAllowedWhileIdle(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        // Uses inexact setAndAllowWhileIdle (no SCHEDULE_EXACT_ALARM restricted permission required).
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    private fun buildAlarmPendingIntent(
        context: Context,
        action: String,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, DailyStreakReminderReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun buildNotificationContent(
        effectiveStreakDays: Int,
        isActiveToday: Boolean,
        isTodayChallengeSolved: Boolean,
        isRescueReminder: Boolean,
        dueFlashcardsCount: Int = 0,
        flashcardsAlertEnabled: Boolean = true
    ): ReminderNotificationCopy? {
        val flashcardsSuffix = if (flashcardsAlertEnabled && dueFlashcardsCount > 0) {
            " كما لديك $dueFlashcardsCount بطاقة مراجعة مستحقة اليوم."
        } else {
            ""
        }

        if (isRescueReminder) {
            // Rescue notification only fires if the student still hasn't recorded activity today
            if (isActiveToday) return null
            return if (effectiveStreakDays > 0) {
                ReminderNotificationCopy(
                    titleAr = "أنقذ سلسلتك ($effectiveStreakDays يوم) قبل نهاية اليوم 🔥",
                    bodyAr = "باقي وقت قصير قبل منتصف الليل! حلّ تحدي Dart السريع أو أتمم درساً للحفاظ على استمراريتك.$flashcardsSuffix"
                )
            } else {
                ReminderNotificationCopy(
                    titleAr = "لا تنهِ يومك بدون كود Dart ⚡",
                    bodyAr = "5 دقائق من التطبيق العملي قبل نهاية اليوم تكفي لبداية سلسلة تعلم قوية.$flashcardsSuffix"
                )
            }
        }

        return when {
            !isActiveToday && effectiveStreakDays > 0 -> ReminderNotificationCopy(
                titleAr = "حافظ على سلسلتك المتتالية ($effectiveStreakDays يوم) 🔥",
                bodyAr = "تحدي Dart اليومي بانتظارك! أتمم التحدي أو درساً اليوم لتحافظ على سلسلتك وتكسب XP إضافياً.$flashcardsSuffix"
            )
            !isActiveToday -> ReminderNotificationCopy(
                titleAr = "تحدي Rawaj Dart اليومي جاهز ⚡",
                bodyAr = "ابدأ سلسلة تعلم جديدة اليوم بحل التحدي البرمجي أو توليد تحدٍ مخصص بالذكاء الاصطناعي.$flashcardsSuffix"
            )
            !isTodayChallengeSolved -> ReminderNotificationCopy(
                titleAr = "أحسنت على نشاطك اليوم! جرّب تحدي اليوم 🎯",
                bodyAr = "سلسلتك محمية اليوم ✓ — أضف +50 XP إضافية بحل التحدي اليومي في Rawaj Dart.$flashcardsSuffix"
            )
            flashcardsAlertEnabled && dueFlashcardsCount > 0 -> ReminderNotificationCopy(
                titleAr = "لديك $dueFlashcardsCount بطاقة مراجعة مستحقة 🧠",
                bodyAr = "مراجعة 3 دقائق لبطاقات Dart و Flutter اليوم تحافظ على تثبيت المعلومات في ذاكرتك طويلة المدى.",
                destination = DESTINATION_FLASHCARDS
            )
            else -> null
        }
    }

    fun postNotification(
        context: Context,
        copy: ReminderNotificationCopy,
        isRescue: Boolean = false,
        isTest: Boolean = false
    ): Boolean {
        val appContext = context.applicationContext
        if (!hasNotificationPermission(appContext)) return false
        ensureNotificationChannel(appContext)

        val openIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_DESTINATION, copy.destination)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            appContext,
            if (isTest) 6103 else if (isRescue) 6102 else 6101,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(copy.titleAr)
            .setContentText(copy.bodyAr)
            .setStyle(NotificationCompat.BigTextStyle().bigText(copy.bodyAr))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        val id = when {
            isTest -> NOTIFICATION_ID_TEST
            isRescue -> NOTIFICATION_ID_RESCUE
            else -> NOTIFICATION_ID_DAILY
        }
        NotificationManagerCompat.from(appContext).notify(id, notification)
        return true
    }

    fun postTestNotification(context: Context, effectiveStreakDays: Int): Boolean {
        val copy = ReminderNotificationCopy(
            titleAr = "تذكير Rawaj Dart التجريبي 🔥",
            bodyAr = if (effectiveStreakDays > 0) {
                "التنبيهات مفعّلة بنجاح! سنذكّرك يومياً للحفاظ على سلسلتك ($effectiveStreakDays يوم) وإتمام تحدي Dart."
            } else {
                "التنبيهات مفعّلة بنجاح! سنذكّرك يومياً لإتمام تحدي Dart وبناء سلسلة تعلم مستمرة."
            }
        )
        return postNotification(context, copy, isTest = true)
    }
}
