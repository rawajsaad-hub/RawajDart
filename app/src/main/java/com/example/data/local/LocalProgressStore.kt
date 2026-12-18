package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.curriculum.AiPersonalizedChallenge
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.FlashcardRating
import com.example.data.curriculum.FlashcardReviewState
import com.example.data.curriculum.LessonStudyNote
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.SpacedRepetitionEngine
import com.example.data.curriculum.StreakCalculator
import com.example.data.curriculum.StudyPace
import com.example.data.curriculum.StudyPlannerState
import com.example.notifications.DailyReminderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.progressDataStore by preferencesDataStore(name = "rawaj_dart_progress")
private val Context.savedCodesDataStore by preferencesDataStore(name = "rawaj_dart_saved_codes")
private val Context.aiChallengesDataStore by preferencesDataStore(name = "rawaj_dart_ai_challenges")
private val Context.studyNotesDataStore by preferencesDataStore(name = "rawaj_dart_study_notes")

data class SavedStudentCode(
    val entryId: String,
    val category: String,
    val targetId: String,
    val titleAr: String,
    val code: String,
    val passed: Boolean,
    val lastOutput: String,
    val updatedAtMillis: Long,
    val adminNote: String = ""
) {
    companion object {
        fun buildEntryId(category: String, targetId: String): String {
            val safeTarget = targetId.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            return "${category}_$safeTarget".take(128)
        }
    }
}

enum class AppThemeMode(val raw: String, val labelAr: String) {
    LIGHT("light", "فاتح"),
    DARK("dark", "داكن"),
    SYSTEM("system", "تلقائي");

    companion object {
        fun fromRaw(value: String?): AppThemeMode =
            entries.firstOrNull { it.raw == value } ?: LIGHT
    }
}

data class LocalProgressSnapshot(
    val completedLessons: Set<String> = emptySet(),
    val completedProjects: Set<String> = emptySet(),
    val passedLevelQuizzes: Set<String> = emptySet(),
    val completedChallenges: Set<String> = emptySet(),
    val streakDays: Int = 0,
    val lastActivityEpochDay: Long = 0L,
    val isGuestActive: Boolean = true
)

data class InterviewProgressSnapshot(
    val masteredQuestionIds: Set<String> = emptySet(),
    val bestScoresByQuestionId: Map<String, Int> = emptyMap()
)

class LocalProgressStore(private val context: Context) {

    private object Keys {
        val COMPLETED_LESSONS = stringSetPreferencesKey("completed_lessons")
        val COMPLETED_PROJECTS = stringSetPreferencesKey("completed_projects")
        val PASSED_LEVEL_QUIZZES = stringSetPreferencesKey("passed_level_quizzes")
        val COMPLETED_CHALLENGES = stringSetPreferencesKey("completed_challenges")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_ACTIVITY_EPOCH_DAY = longPreferencesKey("last_activity_epoch_day")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val REMINDER_ENABLED = booleanPreferencesKey("daily_reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("daily_reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("daily_reminder_minute")
        val REMINDER_STREAK_RESCUE = booleanPreferencesKey("daily_reminder_streak_rescue")
        val REMINDER_FLASHCARDS_ALERT = booleanPreferencesKey("daily_reminder_flashcards_alert")
        val READ_NOTIFICATION_IDS = stringSetPreferencesKey("read_notification_ids")
        val INTERVIEW_MASTERED_IDS = stringSetPreferencesKey("interview_mastered_ids")
        val INTERVIEW_SCORES_JSON = stringPreferencesKey("interview_best_scores_json")
        val FLASHCARD_REVIEWS_JSON = stringPreferencesKey("flashcard_reviews_json")
        val BOOKMARKED_CHEATSHEET_IDS = stringSetPreferencesKey("bookmarked_cheatsheet_ids")
        val STUDY_PACE_ID = stringPreferencesKey("study_pace_id")
        val FOCUS_TODAY_EPOCH_DAY = longPreferencesKey("focus_today_epoch_day")
        val FOCUS_TODAY_MINUTES = intPreferencesKey("focus_today_minutes")
        val FOCUS_TOTAL_MINUTES = intPreferencesKey("focus_total_minutes")
        val FOCUS_SESSIONS_COUNT = intPreferencesKey("focus_sessions_count")
    }

    val progressFlow: Flow<LocalProgressSnapshot> = context.progressDataStore.data.map { prefs ->
        LocalProgressSnapshot(
            completedLessons = prefs[Keys.COMPLETED_LESSONS] ?: emptySet(),
            completedProjects = prefs[Keys.COMPLETED_PROJECTS] ?: emptySet(),
            passedLevelQuizzes = prefs[Keys.PASSED_LEVEL_QUIZZES] ?: emptySet(),
            completedChallenges = prefs[Keys.COMPLETED_CHALLENGES] ?: emptySet(),
            streakDays = prefs[Keys.STREAK_DAYS] ?: 0,
            lastActivityEpochDay = prefs[Keys.LAST_ACTIVITY_EPOCH_DAY] ?: 0L
        )
    }

    val themeModeFlow: Flow<AppThemeMode> = context.progressDataStore.data.map { prefs ->
        AppThemeMode.fromRaw(prefs[Keys.THEME_MODE])
    }

    val reminderSettingsFlow: Flow<DailyReminderSettings> = context.progressDataStore.data.map { prefs ->
        DailyReminderSettings(
            enabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            hour = (prefs[Keys.REMINDER_HOUR] ?: 20).coerceIn(0, 23),
            minute = (prefs[Keys.REMINDER_MINUTE] ?: 0).coerceIn(0, 59),
            streakRescueEnabled = prefs[Keys.REMINDER_STREAK_RESCUE] ?: true,
            flashcardsAlertEnabled = prefs[Keys.REMINDER_FLASHCARDS_ALERT] ?: true
        )
    }

    val readNotificationIdsFlow: Flow<Set<String>> = context.progressDataStore.data.map { prefs ->
        prefs[Keys.READ_NOTIFICATION_IDS] ?: emptySet()
    }

    val interviewProgressFlow: Flow<InterviewProgressSnapshot> = context.progressDataStore.data.map { prefs ->
        val mastered = prefs[Keys.INTERVIEW_MASTERED_IDS] ?: emptySet()
        val scoresMap = buildMap<String, Int> {
            val raw = prefs[Keys.INTERVIEW_SCORES_JSON]
            if (!raw.isNullOrBlank()) {
                runCatching {
                    val obj = JSONObject(raw)
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val qId = keys.next()
                        put(qId, obj.optInt(qId, 0).coerceIn(0, 10))
                    }
                }
            }
        }
        InterviewProgressSnapshot(
            masteredQuestionIds = mastered,
            bestScoresByQuestionId = scoresMap
        )
    }

    suspend fun toggleInterviewMastered(questionId: String) {
        context.progressDataStore.edit { prefs ->
            val current = prefs[Keys.INTERVIEW_MASTERED_IDS] ?: emptySet()
            prefs[Keys.INTERVIEW_MASTERED_IDS] = if (questionId in current) {
                current - questionId
            } else {
                current + questionId
            }
        }
    }

    suspend fun recordInterviewScore(questionId: String, scoreOutOf10: Int) {
        val clamped = scoreOutOf10.coerceIn(0, 10)
        context.progressDataStore.edit { prefs ->
            val existingObj = runCatching {
                JSONObject(prefs[Keys.INTERVIEW_SCORES_JSON] ?: "{}")
            }.getOrElse { JSONObject() }
            val previous = existingObj.optInt(questionId, -1)
            if (clamped > previous) {
                existingObj.put(questionId, clamped)
                prefs[Keys.INTERVIEW_SCORES_JSON] = existingObj.toString()
            }
            if (clamped >= 7) {
                val mastered = prefs[Keys.INTERVIEW_MASTERED_IDS] ?: emptySet()
                prefs[Keys.INTERVIEW_MASTERED_IDS] = mastered + questionId
            }
        }
    }

    val flashcardReviewsFlow: Flow<Map<String, FlashcardReviewState>> = context.progressDataStore.data.map { prefs ->
        buildMap {
            val raw = prefs[Keys.FLASHCARD_REVIEWS_JSON]
            if (!raw.isNullOrBlank()) {
                runCatching {
                    val root = JSONObject(raw)
                    val keys = root.keys()
                    while (keys.hasNext()) {
                        val cardId = keys.next()
                        val item = root.optJSONObject(cardId) ?: continue
                        put(
                            cardId,
                            FlashcardReviewState(
                                cardId = cardId,
                                intervalDays = item.optInt("intervalDays", 0),
                                easeFactor = item.optDouble("easeFactor", 2.5),
                                repetitions = item.optInt("repetitions", 0),
                                nextReviewEpochDay = item.optLong("nextReviewEpochDay", 0L),
                                lastRating = FlashcardRating.fromId(item.optString("lastRating", ""))
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun recordFlashcardReview(cardId: String, rating: FlashcardRating) {
        val today = StreakCalculator.localEpochDay()
        context.progressDataStore.edit { prefs ->
            val root = runCatching {
                JSONObject(prefs[Keys.FLASHCARD_REVIEWS_JSON] ?: "{}")
            }.getOrElse { JSONObject() }

            val existing = root.optJSONObject(cardId)?.let { item ->
                FlashcardReviewState(
                    cardId = cardId,
                    intervalDays = item.optInt("intervalDays", 0),
                    easeFactor = item.optDouble("easeFactor", 2.5),
                    repetitions = item.optInt("repetitions", 0),
                    nextReviewEpochDay = item.optLong("nextReviewEpochDay", 0L),
                    lastRating = FlashcardRating.fromId(item.optString("lastRating", ""))
                )
            }

            val updated = SpacedRepetitionEngine.applyRating(
                cardId = cardId,
                current = existing,
                rating = rating,
                todayEpochDay = today
            )

            root.put(
                cardId,
                JSONObject().apply {
                    put("intervalDays", updated.intervalDays)
                    put("easeFactor", updated.easeFactor)
                    put("repetitions", updated.repetitions)
                    put("nextReviewEpochDay", updated.nextReviewEpochDay)
                    put("lastRating", updated.lastRating?.id ?: "")
                }
            )
            prefs[Keys.FLASHCARD_REVIEWS_JSON] = root.toString()
        }
    }

    suspend fun resetFlashcardReviews() {
        context.progressDataStore.edit { prefs ->
            prefs.remove(Keys.FLASHCARD_REVIEWS_JSON)
        }
    }

    val bookmarkedCheatSheetIdsFlow: Flow<Set<String>> = context.progressDataStore.data.map { prefs ->
        prefs[Keys.BOOKMARKED_CHEATSHEET_IDS] ?: emptySet()
    }

    suspend fun toggleCheatSheetBookmark(itemId: String) {
        context.progressDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_CHEATSHEET_IDS] ?: emptySet()
            prefs[Keys.BOOKMARKED_CHEATSHEET_IDS] = if (itemId in current) {
                current - itemId
            } else {
                current + itemId
            }
        }
    }

    val studyPlannerStateFlow: Flow<StudyPlannerState> = context.progressDataStore.data.map { prefs ->
        StudyPlannerState(
            pace = StudyPace.fromId(prefs[Keys.STUDY_PACE_ID]),
            todayEpochDay = prefs[Keys.FOCUS_TODAY_EPOCH_DAY] ?: 0L,
            todayFocusMinutes = prefs[Keys.FOCUS_TODAY_MINUTES] ?: 0,
            totalFocusMinutes = prefs[Keys.FOCUS_TOTAL_MINUTES] ?: 0,
            completedFocusSessions = prefs[Keys.FOCUS_SESSIONS_COUNT] ?: 0
        )
    }

    suspend fun setStudyPace(pace: StudyPace) {
        context.progressDataStore.edit { prefs ->
            prefs[Keys.STUDY_PACE_ID] = pace.id
        }
    }

    suspend fun recordCompletedFocusSession(minutes: Int) {
        val safeMinutes = minutes.coerceIn(1, 180)
        val today = StreakCalculator.localEpochDay()
        context.progressDataStore.edit { prefs ->
            val savedDay = prefs[Keys.FOCUS_TODAY_EPOCH_DAY] ?: 0L
            val existingToday = if (savedDay == today) (prefs[Keys.FOCUS_TODAY_MINUTES] ?: 0) else 0
            prefs[Keys.FOCUS_TODAY_EPOCH_DAY] = today
            prefs[Keys.FOCUS_TODAY_MINUTES] = existingToday + safeMinutes
            prefs[Keys.FOCUS_TOTAL_MINUTES] = (prefs[Keys.FOCUS_TOTAL_MINUTES] ?: 0) + safeMinutes
            prefs[Keys.FOCUS_SESSIONS_COUNT] = (prefs[Keys.FOCUS_SESSIONS_COUNT] ?: 0) + 1

            val updatedStreak = StreakCalculator.recordActivity(
                currentStreak = prefs[Keys.STREAK_DAYS] ?: 0,
                lastActivityEpochDay = prefs[Keys.LAST_ACTIVITY_EPOCH_DAY] ?: 0L,
                todayEpochDay = today
            )
            prefs[Keys.STREAK_DAYS] = updatedStreak.first
            prefs[Keys.LAST_ACTIVITY_EPOCH_DAY] = updatedStreak.second
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.progressDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.raw
        }
    }

    suspend fun updateReminderSettings(settings: DailyReminderSettings) {
        context.progressDataStore.edit { prefs ->
            prefs[Keys.REMINDER_ENABLED] = settings.enabled
            prefs[Keys.REMINDER_HOUR] = settings.hour.coerceIn(0, 23)
            prefs[Keys.REMINDER_MINUTE] = settings.minute.coerceIn(0, 59)
            prefs[Keys.REMINDER_STREAK_RESCUE] = settings.streakRescueEnabled
            prefs[Keys.REMINDER_FLASHCARDS_ALERT] = settings.flashcardsAlertEnabled
        }
    }

    suspend fun markNotificationRead(notificationId: String) {
        if (notificationId.isBlank()) return
        context.progressDataStore.edit { prefs ->
            val current = prefs[Keys.READ_NOTIFICATION_IDS] ?: emptySet()
            prefs[Keys.READ_NOTIFICATION_IDS] = (current + notificationId).toList().takeLast(120).toSet()
        }
    }

    suspend fun markAllNotificationsRead(notificationIds: Collection<String>) {
        if (notificationIds.isEmpty()) return
        context.progressDataStore.edit { prefs ->
            val current = prefs[Keys.READ_NOTIFICATION_IDS] ?: emptySet()
            prefs[Keys.READ_NOTIFICATION_IDS] = (current + notificationIds).toList().takeLast(120).toSet()
        }
    }

    suspend fun markLessonCompleted(lessonId: String): Pair<Int, Long> {
        var updatedStreak = 0 to 0L
        context.progressDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_LESSONS] ?: emptySet()
            prefs[Keys.COMPLETED_LESSONS] = current + lessonId
            updatedStreak = StreakCalculator.recordActivity(
                currentStreak = prefs[Keys.STREAK_DAYS] ?: 0,
                lastActivityEpochDay = prefs[Keys.LAST_ACTIVITY_EPOCH_DAY] ?: 0L,
                todayEpochDay = StreakCalculator.localEpochDay()
            )
            prefs[Keys.STREAK_DAYS] = updatedStreak.first
            prefs[Keys.LAST_ACTIVITY_EPOCH_DAY] = updatedStreak.second
        }
        return updatedStreak
    }

    suspend fun markProjectCompleted(projectId: String): Pair<Int, Long> {
        var updatedStreak = 0 to 0L
        context.progressDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_PROJECTS] ?: emptySet()
            prefs[Keys.COMPLETED_PROJECTS] = current + projectId
            updatedStreak = StreakCalculator.recordActivity(
                currentStreak = prefs[Keys.STREAK_DAYS] ?: 0,
                lastActivityEpochDay = prefs[Keys.LAST_ACTIVITY_EPOCH_DAY] ?: 0L,
                todayEpochDay = StreakCalculator.localEpochDay()
            )
            prefs[Keys.STREAK_DAYS] = updatedStreak.first
            prefs[Keys.LAST_ACTIVITY_EPOCH_DAY] = updatedStreak.second
        }
        return updatedStreak
    }

    suspend fun markLevelQuizPassed(quizId: String): Pair<Int, Long> {
        var updatedStreak = 0 to 0L
        context.progressDataStore.edit { prefs ->
            val current = prefs[Keys.PASSED_LEVEL_QUIZZES] ?: emptySet()
            prefs[Keys.PASSED_LEVEL_QUIZZES] = current + quizId
            updatedStreak = StreakCalculator.recordActivity(
                currentStreak = prefs[Keys.STREAK_DAYS] ?: 0,
                lastActivityEpochDay = prefs[Keys.LAST_ACTIVITY_EPOCH_DAY] ?: 0L,
                todayEpochDay = StreakCalculator.localEpochDay()
            )
            prefs[Keys.STREAK_DAYS] = updatedStreak.first
            prefs[Keys.LAST_ACTIVITY_EPOCH_DAY] = updatedStreak.second
        }
        return updatedStreak
    }

    suspend fun markChallengeCompleted(challengeId: String): Pair<Int, Long> {
        var updatedStreak = 0 to 0L
        context.progressDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_CHALLENGES] ?: emptySet()
            prefs[Keys.COMPLETED_CHALLENGES] = current + challengeId
            updatedStreak = StreakCalculator.recordActivity(
                currentStreak = prefs[Keys.STREAK_DAYS] ?: 0,
                lastActivityEpochDay = prefs[Keys.LAST_ACTIVITY_EPOCH_DAY] ?: 0L,
                todayEpochDay = StreakCalculator.localEpochDay()
            )
            prefs[Keys.STREAK_DAYS] = updatedStreak.first
            prefs[Keys.LAST_ACTIVITY_EPOCH_DAY] = updatedStreak.second
        }
        return updatedStreak
    }

    val savedCodesFlow: Flow<Map<String, SavedStudentCode>> = context.savedCodesDataStore.data.map { prefs ->
        buildMap {
            for ((key, value) in prefs.asMap()) {
                val rawJson = value as? String ?: continue
                runCatching {
                    val obj = JSONObject(rawJson)
                    val entryId = obj.optString("entryId").ifBlank { key.name }
                    val code = obj.optString("code")
                    if (code.isNotBlank()) {
                        put(
                            entryId,
                            SavedStudentCode(
                                entryId = entryId,
                                category = obj.optString("category", "lesson"),
                                targetId = obj.optString("targetId", ""),
                                titleAr = obj.optString("titleAr", ""),
                                code = code,
                                passed = obj.optBoolean("passed", false),
                                lastOutput = obj.optString("lastOutput", ""),
                                updatedAtMillis = obj.optLong("updatedAtMillis", 0L),
                                adminNote = obj.optString("adminNote", "")
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun saveStudentCode(
        entryId: String,
        category: String,
        targetId: String,
        titleAr: String,
        code: String,
        passed: Boolean,
        lastOutput: String,
        updatedAtMillis: Long = System.currentTimeMillis(),
        adminNote: String? = null
    ) {
        val cleanCode = code.take(6000)
        if (cleanCode.isBlank()) return
        val prefKey = stringPreferencesKey(entryId)
        context.savedCodesDataStore.edit { prefs ->
            val existingNote = prefs[prefKey]?.let { raw ->
                runCatching { JSONObject(raw).optString("adminNote", "") }.getOrNull()
            }.orEmpty()
            val resolvedAdminNote = (adminNote ?: existingNote).take(400)
            val payload = JSONObject().apply {
                put("entryId", entryId)
                put("category", category)
                put("targetId", targetId)
                put("titleAr", titleAr.take(160))
                put("code", cleanCode)
                put("passed", passed)
                put("lastOutput", lastOutput.take(1000))
                put("updatedAtMillis", updatedAtMillis)
                if (resolvedAdminNote.isNotBlank()) {
                    put("adminNote", resolvedAdminNote)
                }
            }.toString()
            prefs[prefKey] = payload
        }
    }

    suspend fun deleteStudentCode(entryId: String) {
        val prefKey = stringPreferencesKey(entryId)
        context.savedCodesDataStore.edit { prefs ->
            prefs.remove(prefKey)
        }
    }

    val aiChallengesFlow: Flow<List<AiPersonalizedChallenge>> = context.aiChallengesDataStore.data.map { prefs ->
        prefs.asMap().values
            .mapNotNull { raw ->
                val text = raw as? String ?: return@mapNotNull null
                runCatching { AiPersonalizedChallenge.fromJson(JSONObject(text)) }.getOrNull()
            }
            .sortedByDescending { it.createdAtMillis }
    }

    suspend fun saveAiChallenge(challenge: AiPersonalizedChallenge) {
        val prefKey = stringPreferencesKey(challenge.id)
        context.aiChallengesDataStore.edit { prefs ->
            prefs[prefKey] = challenge.toJson().toString()
            // Keep the most recent 30 personalized AI challenges to avoid unbounded growth.
            val allEntries = prefs.asMap().entries.mapNotNull { (key, value) ->
                val raw = value as? String ?: return@mapNotNull null
                val createdAt = runCatching { JSONObject(raw).optLong("createdAtMillis", 0L) }.getOrDefault(0L)
                key to createdAt
            }.sortedByDescending { it.second }
            if (allEntries.size > 30) {
                allEntries.drop(30).forEach { (oldKey, _) ->
                    prefs.remove(oldKey)
                }
            }
        }
    }

    suspend fun markAiChallengeSolved(challengeId: String, scorePercent: Int) {
        val prefKey = stringPreferencesKey(challengeId)
        context.aiChallengesDataStore.edit { prefs ->
            val raw = prefs[prefKey] ?: return@edit
            val existing = runCatching { AiPersonalizedChallenge.fromJson(JSONObject(raw)) }.getOrNull()
                ?: return@edit
            val updated = existing.copy(
                isSolved = true,
                lastScorePercent = maxOf(existing.lastScorePercent, scorePercent.coerceIn(0, 100))
            )
            prefs[prefKey] = updated.toJson().toString()
        }
    }

    suspend fun deleteAiChallenge(challengeId: String) {
        val prefKey = stringPreferencesKey(challengeId)
        context.aiChallengesDataStore.edit { prefs ->
            prefs.remove(prefKey)
        }
    }

    val studyNotesFlow: Flow<Map<String, LessonStudyNote>> = context.studyNotesDataStore.data.map { prefs ->
        buildMap {
            for ((key, value) in prefs.asMap()) {
                val rawJson = value as? String ?: continue
                runCatching {
                    val obj = JSONObject(rawJson)
                    val lessonId = obj.optString("lessonId").ifBlank { key.name }
                    val content = obj.optString("content").trim()
                    if (content.isNotBlank()) {
                        val track = DiplomaTrack.entries.firstOrNull { it.name == obj.optString("track") }
                            ?: DiplomaTrack.DART
                        val level = LevelId.entries.firstOrNull { it.name == obj.optString("levelId") }
                            ?: LevelId.BEGINNER
                        put(
                            lessonId,
                            LessonStudyNote(
                                lessonId = lessonId,
                                track = track,
                                levelId = level,
                                lessonTitleAr = obj.optString("lessonTitleAr", ""),
                                content = content,
                                isPinned = obj.optBoolean("isPinned", false),
                                updatedAtMillis = obj.optLong("updatedAtMillis", 0L)
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun saveLessonNote(
        lessonId: String,
        track: DiplomaTrack,
        levelId: LevelId,
        lessonTitleAr: String,
        content: String,
        isPinned: Boolean
    ) {
        val cleanContent = content.trim().take(4000)
        val prefKey = stringPreferencesKey(lessonId)
        context.studyNotesDataStore.edit { prefs ->
            if (cleanContent.isBlank()) {
                prefs.remove(prefKey)
            } else {
                val payload = JSONObject().apply {
                    put("lessonId", lessonId)
                    put("track", track.name)
                    put("levelId", levelId.name)
                    put("lessonTitleAr", lessonTitleAr.take(160))
                    put("content", cleanContent)
                    put("isPinned", isPinned)
                    put("updatedAtMillis", System.currentTimeMillis())
                }.toString()
                prefs[prefKey] = payload
            }
        }
    }

    suspend fun toggleLessonNotePin(lessonId: String) {
        val prefKey = stringPreferencesKey(lessonId)
        context.studyNotesDataStore.edit { prefs ->
            val raw = prefs[prefKey] ?: return@edit
            val obj = runCatching { JSONObject(raw) }.getOrNull() ?: return@edit
            obj.put("isPinned", !obj.optBoolean("isPinned", false))
            obj.put("updatedAtMillis", System.currentTimeMillis())
            prefs[prefKey] = obj.toString()
        }
    }

    suspend fun deleteLessonNote(lessonId: String) {
        val prefKey = stringPreferencesKey(lessonId)
        context.studyNotesDataStore.edit { prefs ->
            prefs.remove(prefKey)
        }
    }
}
