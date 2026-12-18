package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.curriculum.DartAssessments
import com.example.data.curriculum.FlashcardDeck
import com.example.data.curriculum.SpacedRepetitionEngine
import com.example.data.curriculum.StreakCalculator
import com.example.data.local.LocalProgressStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DailyStreakReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val store = LocalProgressStore(appContext)
                val settings = store.reminderSettingsFlow.first()
                if (!settings.enabled) {
                    DailyReminderScheduler.cancelReminders(appContext)
                    return@launch
                }

                when (action) {
                    Intent.ACTION_BOOT_COMPLETED -> {
                        DailyReminderScheduler.scheduleReminders(appContext, settings)
                    }
                    DailyReminderScheduler.ACTION_DAILY_REMINDER,
                    DailyReminderScheduler.ACTION_STREAK_RESCUE -> {
                        val isRescue = action == DailyReminderScheduler.ACTION_STREAK_RESCUE
                        val progress = store.progressFlow.first()
                        val flashcardReviews = store.flashcardReviewsFlow.first()
                        val todayDay = StreakCalculator.localEpochDay()
                        val effectiveStreak = StreakCalculator.effectiveStreak(
                            storedStreak = progress.streakDays,
                            lastActivityEpochDay = progress.lastActivityEpochDay,
                            todayEpochDay = todayDay
                        )
                        val isActiveToday = progress.lastActivityEpochDay == todayDay &&
                            progress.lastActivityEpochDay > 0L
                        val todayChallengeId = DartAssessments.challengeForDay(epochDay = todayDay).id
                        val isTodayChallengeSolved = todayChallengeId in progress.completedChallenges
                        val dueFlashcardsCount = FlashcardDeck.allCards.count { card ->
                            SpacedRepetitionEngine.isDueToday(flashcardReviews[card.id], todayDay)
                        }

                        val copy = DailyReminderScheduler.buildNotificationContent(
                            effectiveStreakDays = effectiveStreak,
                            isActiveToday = isActiveToday,
                            isTodayChallengeSolved = isTodayChallengeSolved,
                            isRescueReminder = isRescue,
                            dueFlashcardsCount = dueFlashcardsCount,
                            flashcardsAlertEnabled = settings.flashcardsAlertEnabled
                        )
                        if (copy != null) {
                            DailyReminderScheduler.postNotification(
                                context = appContext,
                                copy = copy,
                                isRescue = isRescue
                            )
                        }
                        // Schedule the next day's cycle
                        DailyReminderScheduler.scheduleReminders(appContext, settings)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed handling daily streak reminder broadcast ($action)", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private companion object {
        const val TAG = "DailyStreakReceiver"
    }
}
