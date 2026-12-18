package com.example.ui.student

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.AiPersonalizedChallenge
import com.example.data.curriculum.CurriculumMerger
import com.example.data.curriculum.DailyChallenge
import com.example.data.curriculum.DartAssessments
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.DartLesson
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.FlashcardRating
import com.example.data.curriculum.FlashcardReviewState
import com.example.data.curriculum.FlutterCurriculum
import com.example.data.curriculum.LessonStudyNote
import com.example.data.curriculum.LevelAssessmentQuiz
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.StudentWeaknessAnalyzer
import com.example.data.curriculum.StudentWeaknessProfile
import com.example.data.curriculum.StudyPace
import com.example.data.curriculum.StudyPlannerState
import com.example.data.firebase.RawajRepository
import com.example.data.local.InterviewProgressSnapshot
import com.example.data.local.LocalProgressStore
import com.example.data.local.SavedStudentCode
import com.example.notifications.DailyReminderSettings
import com.example.data.model.AcademyAnnouncement
import com.example.data.model.AcademyWorkshop
import com.example.data.model.ApprovalStatus
import com.example.data.model.CloudDailyChallenge
import com.example.data.model.CloudLesson
import com.example.data.model.CloudQuizQuestion
import com.example.data.model.DiplomaStudent
import com.example.data.model.LeaderboardEntry
import com.example.data.model.ProjectComment
import com.example.data.model.SavedCodeCategory
import com.example.data.model.StudentCodeSubmission
import com.example.data.model.StudentProject
import com.example.data.model.SupportTicket
import com.example.data.model.SupportTicketCategory
import com.example.data.model.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudentViewModel(
    private val localStore: LocalProgressStore,
    private val repository: RawajRepository,
    val currentUserId: String?
) : ViewModel() {

    val isGuest: Boolean get() = currentUserId.isNullOrBlank()

    private val _selectedLevel = MutableStateFlow(LevelId.BEGINNER)
    val selectedLevel: StateFlow<LevelId> = _selectedLevel.asStateFlow()

    private val _actionLoading = MutableStateFlow(false)
    val actionLoading: StateFlow<Boolean> = _actionLoading.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _likedProjectIds = MutableStateFlow<Set<String>>(emptySet())
    val likedProjectIds: StateFlow<Set<String>> = _likedProjectIds.asStateFlow()

    private val _cheeredUserIds = MutableStateFlow<Set<String>>(emptySet())
    val cheeredUserIds: StateFlow<Set<String>> = _cheeredUserIds.asStateFlow()

    private val _registeredWorkshopIds = MutableStateFlow<Set<String>>(emptySet())
    val registeredWorkshopIds: StateFlow<Set<String>> = _registeredWorkshopIds.asStateFlow()

    private val _isCurrentUserAdmin = MutableStateFlow(false)
    val isCurrentUserAdmin: StateFlow<Boolean> = _isCurrentUserAdmin.asStateFlow()

    val unrestrictedTrackIds: StateFlow<Set<String>> =
        if (currentUserId.isNullOrBlank()) {
            MutableStateFlow(emptySet())
        } else {
            repository.observeUnrestrictedTrackIds(currentUserId)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing track access configs", fsError ?: error)
                    emit(emptySet())
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = emptySet()
                )
        }

    val diplomaProfileState: StateFlow<UiState<DiplomaStudent?>> =
        if (currentUserId.isNullOrBlank()) {
            MutableStateFlow(UiState.Success(null))
        } else {
            repository.observeMyDiplomaProfile(currentUserId)
                .map<DiplomaStudent?, UiState<DiplomaStudent?>> { UiState.Success(it) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    Log.w(TAG, "Error observing diploma profile", root)
                    emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل ملف الدبلوم"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = UiState.Loading
                )
        }

    val myProjectsState: StateFlow<UiState<List<StudentProject>>> =
        if (currentUserId.isNullOrBlank()) {
            MutableStateFlow(UiState.Success(emptyList()))
        } else {
            repository.observeMyProjects(currentUserId)
                .map<List<StudentProject>, UiState<List<StudentProject>>> { UiState.Success(it) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    Log.w(TAG, "Error observing my projects", root)
                    emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل مشاريعك"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = UiState.Loading
                )
        }

    val mySupportTicketsState: StateFlow<UiState<List<SupportTicket>>> =
        if (currentUserId.isNullOrBlank()) {
            MutableStateFlow(UiState.Success(emptyList()))
        } else {
            repository.observeMySupportTickets(currentUserId)
                .map<List<SupportTicket>, UiState<List<SupportTicket>>> { UiState.Success(it) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    Log.w(TAG, "Error observing support tickets", root)
                    emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل تذاكر الدعم"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = UiState.Loading
                )
        }

    val publicProjectsState: StateFlow<UiState<List<StudentProject>>> =
        if (currentUserId.isNullOrBlank()) {
            MutableStateFlow(UiState.Success(emptyList()))
        } else {
            repository.observePublicProjects(currentUserId)
                .map<List<StudentProject>, UiState<List<StudentProject>>> { UiState.Success(it) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    Log.w(TAG, "Error observing public projects", root)
                    emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل معرض المشاريع"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = UiState.Loading
                )
        }

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        if (currentUserId.isNullOrBlank()) {
            MutableStateFlow(UiState.Success(emptyList()))
        } else {
            repository.observeLeaderboard(currentUserId)
                .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    Log.w(TAG, "Error observing leaderboard", root)
                    emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل لوحة المتصدرين"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = UiState.Loading
                )
        }

    val myLeaderboardEntryState: StateFlow<LeaderboardEntry?> =
        if (currentUserId.isNullOrBlank()) {
            MutableStateFlow(null)
        } else {
            repository.observeMyLeaderboardEntry(currentUserId)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing my leaderboard entry", fsError ?: error)
                    emit(null)
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = null
                )
        }

    val workshopsState: StateFlow<UiState<List<AcademyWorkshop>>> =
        if (currentUserId.isNullOrBlank()) {
            MutableStateFlow(UiState.Success(emptyList()))
        } else {
            repository.observeActiveWorkshops(currentUserId)
                .map<List<AcademyWorkshop>, UiState<List<AcademyWorkshop>>> { UiState.Success(it) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    Log.w(TAG, "Error observing workshops", root)
                    emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل جدول الورش المباشرة"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = UiState.Loading
                )
        }

    private data class LeaderboardSyncSnapshot(
        val displayName: String,
        val rankTitleAr: String,
        val totalXp: Int,
        val streakDays: Int,
        val unlockedBadgesCount: Int,
        val completedLessonsCount: Int,
        val completedChallengesCount: Int,
        val completedProjectsCount: Int,
        val approvedStudent: Boolean,
        val visible: Boolean
    )

    private var lastSyncedLeaderboardSnapshot: LeaderboardSyncSnapshot? = null

    init {
        if (!currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                _isCurrentUserAdmin.value = repository.isCurrentUserAuthorizedAdmin()
            }
            viewModelScope.launch {
                publicProjectsState.collect { state ->
                    if (state is UiState.Success) {
                        val ids = state.data.map { it.id }
                        _likedProjectIds.value = repository.fetchLikedProjectIds(currentUserId, ids)
                    }
                }
            }
            viewModelScope.launch {
                leaderboardState.collect { state ->
                    if (state is UiState.Success) {
                        val ids = state.data.map { it.userId }.filter { it != currentUserId }
                        _cheeredUserIds.value = repository.fetchCheeredUserIds(currentUserId, ids)
                    }
                }
            }
            viewModelScope.launch {
                workshopsState.collect { state ->
                    if (state is UiState.Success) {
                        val ids = state.data.map { it.id }
                        _registeredWorkshopIds.value = repository.fetchRegisteredWorkshopIds(currentUserId, ids)
                    }
                }
            }
            viewModelScope.launch {
                combine(
                    diplomaProfileState,
                    gamificationSummary,
                    combine(completedLessons, completedChallenges, completedProjects) { l, c, p ->
                        Triple(l.size, c.size, p.size)
                    },
                    myLeaderboardEntryState
                ) { profileState, summary, counts, myEntry ->
                    val profile = (profileState as? UiState.Success)?.data
                    if (profile == null && myEntry == null) {
                        null
                    } else {
                        val resolvedName = myEntry?.displayName?.takeIf { it.length >= 2 }
                            ?: profile?.username?.trim()?.takeIf { it.length >= 2 }
                            ?: profile?.fullName?.trim()?.takeIf { it.length >= 2 }
                            ?: "طالب_رواج"
                        LeaderboardSyncSnapshot(
                            displayName = resolvedName.take(40),
                            rankTitleAr = summary.rankTitleAr,
                            totalXp = summary.totalXp,
                            streakDays = summary.effectiveStreakDays,
                            unlockedBadgesCount = summary.unlockedBadgesCount,
                            completedLessonsCount = counts.first,
                            completedChallengesCount = counts.second,
                            completedProjectsCount = counts.third,
                            approvedStudent = profile?.statusEnum == ApprovalStatus.APPROVED,
                            visible = myEntry?.visible ?: true
                        ) to myEntry
                    }
                }.collect { pair ->
                    val (desired, existing) = pair ?: return@collect
                    val matchesExisting = existing != null &&
                        existing.displayName == desired.displayName &&
                        existing.rankTitleAr == desired.rankTitleAr &&
                        existing.totalXp.toInt() == desired.totalXp &&
                        existing.streakDays.toInt() == desired.streakDays &&
                        existing.unlockedBadgesCount.toInt() == desired.unlockedBadgesCount &&
                        existing.completedLessonsCount.toInt() == desired.completedLessonsCount &&
                        existing.completedChallengesCount.toInt() == desired.completedChallengesCount &&
                        existing.completedProjectsCount.toInt() == desired.completedProjectsCount &&
                        existing.approvedStudent == desired.approvedStudent &&
                        existing.visible == desired.visible
                    if (!matchesExisting && desired != lastSyncedLeaderboardSnapshot) {
                        lastSyncedLeaderboardSnapshot = desired
                        repository.upsertMyLeaderboardEntry(
                            displayName = desired.displayName,
                            rankTitleAr = desired.rankTitleAr,
                            totalXp = desired.totalXp,
                            streakDays = desired.streakDays,
                            unlockedBadgesCount = desired.unlockedBadgesCount,
                            completedLessonsCount = desired.completedLessonsCount,
                            completedChallengesCount = desired.completedChallengesCount,
                            completedProjectsCount = desired.completedProjectsCount,
                            approvedStudent = desired.approvedStudent,
                            visible = desired.visible
                        )
                    }
                }
            }
        }
    }

    val announcementsState: StateFlow<UiState<List<AcademyAnnouncement>>> =
        if (currentUserId.isNullOrBlank()) {
            MutableStateFlow(UiState.Success(emptyList()))
        } else {
            repository.observeActiveAnnouncements(currentUserId)
                .map<List<AcademyAnnouncement>, UiState<List<AcademyAnnouncement>>> { UiState.Success(it) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    Log.w(TAG, "Error observing announcements", root)
                    emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل الإعلانات"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = UiState.Loading
                )
        }

    private val activeCloudLessonsFlow: StateFlow<List<CloudLesson>> =
        if (currentUserId.isNullOrBlank()) {
            MutableStateFlow(emptyList())
        } else {
            repository.observeActiveLessons(currentUserId)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing active lessons", fsError ?: error)
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val lessonsByLevelState: StateFlow<Map<LevelId, List<DartLesson>>> =
        activeCloudLessonsFlow
            .map { cloudLessons ->
                CurriculumMerger.mergeLessons(
                    builtinByLevel = DartCurriculum.lessonsByLevel,
                    activeCloudLessons = cloudLessons
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DartCurriculum.lessonsByLevel)

    private val activeCloudChallengesFlow: StateFlow<List<CloudDailyChallenge>> =
        if (currentUserId.isNullOrBlank()) {
            MutableStateFlow(emptyList())
        } else {
            repository.observeActiveDailyChallenges(currentUserId)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing active daily challenges", fsError ?: error)
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val dailyChallengesState: StateFlow<List<DailyChallenge>> =
        activeCloudChallengesFlow
            .map { cloudChallenges ->
                CurriculumMerger.mergeDailyChallenges(
                    builtin = DartAssessments.dailyChallenges,
                    activeCloud = cloudChallenges
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DartAssessments.dailyChallenges)

    private val activeCloudQuizQuestionsFlow: StateFlow<List<CloudQuizQuestion>> =
        if (currentUserId.isNullOrBlank()) {
            MutableStateFlow(emptyList())
        } else {
            repository.observeActiveQuizQuestions(currentUserId)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing active quiz questions", fsError ?: error)
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val levelQuizzesState: StateFlow<Map<LevelId, LevelAssessmentQuiz>> =
        activeCloudQuizQuestionsFlow
            .map { cloudQuestions ->
                CurriculumMerger.mergeLevelQuizzes(
                    builtinQuizzes = DartAssessments.levelQuizzes,
                    activeCloudQuestions = cloudQuestions
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DartAssessments.levelQuizzes)

    val completedLessons: StateFlow<Set<String>> = combine(
        localStore.progressFlow,
        diplomaProfileState
    ) { local, remoteState ->
        val remote = (remoteState as? UiState.Success)?.data?.completedLessons?.toSet().orEmpty()
        local.completedLessons + remote
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val completedProjects: StateFlow<Set<String>> = combine(
        localStore.progressFlow,
        diplomaProfileState
    ) { local, remoteState ->
        val remote = (remoteState as? UiState.Success)?.data?.completedProjects?.toSet().orEmpty()
        local.completedProjects + remote
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val passedLevelQuizzes: StateFlow<Set<String>> = combine(
        localStore.progressFlow,
        diplomaProfileState
    ) { local, remoteState ->
        val remote = (remoteState as? UiState.Success)?.data?.passedLevelQuizzes?.toSet().orEmpty()
        local.passedLevelQuizzes + remote
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val completedChallenges: StateFlow<Set<String>> = combine(
        localStore.progressFlow,
        diplomaProfileState
    ) { local, remoteState ->
        val remote = (remoteState as? UiState.Success)?.data?.completedChallenges?.toSet().orEmpty()
        local.completedChallenges + remote
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    private val cloudSavedCodesFlow: StateFlow<List<StudentCodeSubmission>> =
        if (currentUserId.isNullOrBlank()) {
            MutableStateFlow(emptyList())
        } else {
            repository.observeMyCodeSubmissions(currentUserId)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing saved code submissions", fsError ?: error)
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val savedCodesState: StateFlow<Map<String, SavedStudentCode>> = combine(
        localStore.savedCodesFlow,
        cloudSavedCodesFlow
    ) { localMap, cloudList ->
        val merged = localMap.toMutableMap()
        for (remote in cloudList) {
            val remoteMillis = remote.updatedAt?.toDate()?.time ?: 0L
            val existing = merged[remote.entryId]
            val remoteItem = SavedStudentCode(
                entryId = remote.entryId,
                category = remote.category,
                targetId = remote.targetId,
                titleAr = remote.titleAr,
                code = remote.code,
                passed = remote.passed,
                lastOutput = remote.lastOutput,
                updatedAtMillis = remoteMillis,
                adminNote = remote.adminNote.orEmpty()
            )
            val resolvedNote = remoteItem.adminNote.ifBlank { existing?.adminNote.orEmpty() }
            if (existing == null || remoteMillis >= existing.updatedAtMillis) {
                merged[remote.entryId] = remoteItem.copy(
                    passed = remoteItem.passed || (existing?.passed == true),
                    adminNote = resolvedNote
                )
            } else {
                merged[remote.entryId] = existing.copy(
                    passed = existing.passed || remote.passed,
                    adminNote = resolvedNote
                )
            }
        }
        merged.toMap()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    private val streakState: StateFlow<Pair<Int, Long>> = combine(
        localStore.progressFlow,
        diplomaProfileState
    ) { local, remoteState ->
        val remote = (remoteState as? UiState.Success)?.data
        val remoteDay = remote?.lastActivityEpochDay ?: 0L
        val remoteStreak = remote?.streakDays?.toInt() ?: 0
        when {
            remoteDay > local.lastActivityEpochDay -> remoteStreak to remoteDay
            remoteDay == local.lastActivityEpochDay -> maxOf(local.streakDays, remoteStreak) to local.lastActivityEpochDay
            else -> local.streakDays to local.lastActivityEpochDay
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0 to 0L)

    val aiChallengesState: StateFlow<List<AiPersonalizedChallenge>> = localStore.aiChallengesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val reminderSettingsState: StateFlow<DailyReminderSettings> = localStore.reminderSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DailyReminderSettings())

    val readNotificationIdsState: StateFlow<Set<String>> = localStore.readNotificationIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            localStore.markNotificationRead(notificationId)
        }
    }

    fun markAllNotificationsRead(notificationIds: Collection<String>) {
        viewModelScope.launch {
            localStore.markAllNotificationsRead(notificationIds)
            if (notificationIds.isNotEmpty()) {
                _feedbackMessage.value = "تم تحديد جميع التنبيهات كمقروءة ✓"
            }
        }
    }

    val interviewProgressState: StateFlow<InterviewProgressSnapshot> = localStore.interviewProgressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), InterviewProgressSnapshot())

    fun toggleInterviewMastered(questionId: String) {
        viewModelScope.launch {
            localStore.toggleInterviewMastered(questionId)
        }
    }

    fun recordInterviewEvaluationScore(questionId: String, scoreOutOf10: Int) {
        viewModelScope.launch {
            localStore.recordInterviewScore(questionId, scoreOutOf10)
        }
    }

    val flashcardReviewsState: StateFlow<Map<String, FlashcardReviewState>> = localStore.flashcardReviewsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    fun rateFlashcard(cardId: String, rating: FlashcardRating) {
        viewModelScope.launch {
            localStore.recordFlashcardReview(cardId, rating)
        }
    }

    fun resetFlashcardReviews() {
        viewModelScope.launch {
            localStore.resetFlashcardReviews()
            _feedbackMessage.value = "تمت إعادة تعيين جدول بطاقات المراجعة"
        }
    }

    val bookmarkedCheatSheetIds: StateFlow<Set<String>> = localStore.bookmarkedCheatSheetIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    fun toggleCheatSheetBookmark(itemId: String) {
        viewModelScope.launch {
            localStore.toggleCheatSheetBookmark(itemId)
        }
    }

    val studyNotesState: StateFlow<Map<String, LessonStudyNote>> = localStore.studyNotesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    fun saveLessonNote(lesson: DartLesson, content: String, isPinned: Boolean) {
        viewModelScope.launch {
            localStore.saveLessonNote(
                lessonId = lesson.id,
                track = lesson.track,
                levelId = lesson.levelId,
                lessonTitleAr = lesson.title,
                content = content,
                isPinned = isPinned
            )
            _feedbackMessage.value = if (content.isBlank()) {
                "تم مسح الملاحظة."
            } else {
                "تم حفظ ملاحظتك على الدرس بنجاح ✓"
            }
        }
    }

    fun updateExistingLessonNote(note: LessonStudyNote, newContent: String, isPinned: Boolean) {
        viewModelScope.launch {
            localStore.saveLessonNote(
                lessonId = note.lessonId,
                track = note.track,
                levelId = note.levelId,
                lessonTitleAr = note.lessonTitleAr,
                content = newContent,
                isPinned = isPinned
            )
            _feedbackMessage.value = if (newContent.isBlank()) {
                "تم حذف الملاحظة."
            } else {
                "تم تحديث ملاحظتك بنجاح ✓"
            }
        }
    }

    fun toggleLessonNotePin(lessonId: String) {
        viewModelScope.launch {
            localStore.toggleLessonNotePin(lessonId)
        }
    }

    fun deleteLessonNote(lessonId: String) {
        viewModelScope.launch {
            localStore.deleteLessonNote(lessonId)
            _feedbackMessage.value = "تم حذف الملاحظة."
        }
    }

    val studyPlannerState: StateFlow<StudyPlannerState> = localStore.studyPlannerStateFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), StudyPlannerState())

    fun setStudyPace(pace: StudyPace) {
        viewModelScope.launch {
            localStore.setStudyPace(pace)
            _feedbackMessage.value = "تم تحديث وتيرة الدراسة إلى: ${pace.labelAr} (${pace.dailyTargetMinutes} د/يوم)"
        }
    }

    fun recordFocusSession(minutes: Int) {
        viewModelScope.launch {
            localStore.recordCompletedFocusSession(minutes)
            _feedbackMessage.value = "أحسنت! تم تسجيل جلسة تركيز مدتها $minutes دقيقة وحماية سلسلتك 🔥"
        }
    }

    val weaknessProfileState: StateFlow<StudentWeaknessProfile> = combine(
        combine(completedLessons, completedProjects, passedLevelQuizzes, completedChallenges) { l, p, q, c ->
            listOf(l, p, q, c)
        },
        savedCodesState,
        lessonsByLevelState
    ) { sets, codes, mergedLessons ->
        StudentWeaknessAnalyzer.analyze(
            completedLessons = sets[0],
            completedProjects = sets[1],
            passedLevelQuizzes = sets[2],
            completedChallenges = sets[3],
            savedCodes = codes,
            lessonsByLevel = mergedLessons
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = StudentWeaknessAnalyzer.analyze(
            completedLessons = emptySet(),
            completedProjects = emptySet(),
            passedLevelQuizzes = emptySet(),
            completedChallenges = emptySet(),
            savedCodes = emptyMap()
        )
    )

    val gamificationSummary: StateFlow<com.example.data.curriculum.GamificationSummary> = combine(
        combine(completedLessons, completedProjects, passedLevelQuizzes, completedChallenges) { l, p, q, c ->
            listOf(l, p, q, c)
        },
        streakState,
        combine(lessonsByLevelState, levelQuizzesState, dailyChallengesState, aiChallengesState) { l, q, d, ai ->
            arrayOf<Any>(l, q, d, ai)
        }
    ) { sets, streak, curriculum ->
        @Suppress("UNCHECKED_CAST")
        val mergedLessons = curriculum[0] as Map<LevelId, List<DartLesson>>
        @Suppress("UNCHECKED_CAST")
        val mergedQuizzes = curriculum[1] as Map<LevelId, LevelAssessmentQuiz>
        @Suppress("UNCHECKED_CAST")
        val mergedChallenges = curriculum[2] as List<DailyChallenge>
        @Suppress("UNCHECKED_CAST")
        val aiChallenges = curriculum[3] as List<AiPersonalizedChallenge>
        com.example.data.curriculum.GamificationEngine.evaluateSummary(
            completedLessons = sets[0],
            completedProjects = sets[1],
            passedLevelQuizzes = sets[2],
            completedChallenges = sets[3],
            storedStreakDays = streak.first,
            lastActivityEpochDay = streak.second,
            lessonsByLevel = mergedLessons,
            levelQuizzes = mergedQuizzes,
            dailyChallenges = mergedChallenges,
            aiChallenges = aiChallenges
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = com.example.data.curriculum.GamificationEngine.evaluateSummary(
            completedLessons = emptySet(),
            completedProjects = emptySet(),
            passedLevelQuizzes = emptySet(),
            completedChallenges = emptySet(),
            storedStreakDays = 0,
            lastActivityEpochDay = 0L
        )
    )

    fun selectLevel(levelId: LevelId) {
        _selectedLevel.value = levelId
    }

    fun saveGeneratedAiChallenge(challenge: AiPersonalizedChallenge) {
        viewModelScope.launch {
            localStore.saveAiChallenge(challenge)
            _feedbackMessage.value = "تم توليد تحدي مخصص لـ ${challenge.weaknessTopicAr} مع ${challenge.testCases.size} اختبارات تلقائية!"
        }
    }

    fun completeAiChallenge(challenge: AiPersonalizedChallenge, scorePercent: Int) {
        viewModelScope.launch {
            val alreadySolved = challenge.isSolved || challenge.id in completedChallenges.value
            localStore.markAiChallengeSolved(challenge.id, scorePercent)
            val (newStreak, activityDay) = localStore.markChallengeCompleted(challenge.id)
            val newChallenges = completedChallenges.value + challenge.id
            syncProfileIfSignedIn(
                lessons = completedLessons.value,
                projects = completedProjects.value,
                quizzes = passedLevelQuizzes.value,
                challenges = newChallenges,
                streakDays = maxOf(newStreak, streakState.value.first),
                lastActivityEpochDay = maxOf(activityDay, streakState.value.second)
            )
            _feedbackMessage.value = if (alreadySolved) {
                "ممتاز! اجتازت جميع الاختبارات التلقائية بنتيجة $scorePercent%."
            } else {
                "إنجاز رائع! اجتزت التحدي المخصص بنسبة $scorePercent% وكسبت +${challenge.xpReward} XP وحفظت سلسلتك!"
            }
        }
    }

    fun deleteAiChallenge(challengeId: String) {
        viewModelScope.launch {
            localStore.deleteAiChallenge(challengeId)
            _feedbackMessage.value = "تم حذف التحدي الإضافي."
        }
    }

    fun updateReminderSettings(settings: DailyReminderSettings) {
        viewModelScope.launch {
            localStore.updateReminderSettings(settings)
        }
    }

    fun clearMessages() {
        _feedbackMessage.value = null
        _errorMessage.value = null
    }

    private suspend fun syncProfileIfSignedIn(
        lessons: Set<String>,
        projects: Set<String>,
        quizzes: Set<String>,
        challenges: Set<String>,
        streakDays: Int,
        lastActivityEpochDay: Long
    ) {
        val profile = (diplomaProfileState.value as? UiState.Success)?.data
        if (!currentUserId.isNullOrBlank() && profile != null) {
            repository.syncCurriculumProgress(
                userId = currentUserId,
                completedLessons = lessons.toList(),
                completedProjects = projects.toList(),
                passedLevelQuizzes = quizzes.toList(),
                completedChallenges = challenges.toList(),
                streakDays = streakDays,
                lastActivityEpochDay = lastActivityEpochDay
            )
        }
    }

    fun completeLesson(lessonId: String) {
        viewModelScope.launch {
            val (newStreak, activityDay) = localStore.markLessonCompleted(lessonId)
            val newLessons = completedLessons.value + lessonId
            syncProfileIfSignedIn(
                lessons = newLessons,
                projects = completedProjects.value,
                quizzes = passedLevelQuizzes.value,
                challenges = completedChallenges.value,
                streakDays = maxOf(newStreak, streakState.value.first),
                lastActivityEpochDay = maxOf(activityDay, streakState.value.second)
            )
            _feedbackMessage.value = "أحسنت! تم إتمام الدرس وكسب +${com.example.data.curriculum.GamificationEngine.XP_PER_LESSON} نقطة XP."
        }
    }

    fun completePracticalProject(projectId: String) {
        viewModelScope.launch {
            val (newStreak, activityDay) = localStore.markProjectCompleted(projectId)
            val newProjects = completedProjects.value + projectId
            syncProfileIfSignedIn(
                lessons = completedLessons.value,
                projects = newProjects,
                quizzes = passedLevelQuizzes.value,
                challenges = completedChallenges.value,
                streakDays = maxOf(newStreak, streakState.value.first),
                lastActivityEpochDay = maxOf(activityDay, streakState.value.second)
            )
            _feedbackMessage.value = "تم تسجيل إنجاز المشروع العملي بنجاح!"
        }
    }

    fun passLevelQuiz(quizId: String, xpReward: Int) {
        viewModelScope.launch {
            val alreadyPassed = quizId in passedLevelQuizzes.value
            val (newStreak, activityDay) = localStore.markLevelQuizPassed(quizId)
            val newQuizzes = passedLevelQuizzes.value + quizId
            syncProfileIfSignedIn(
                lessons = completedLessons.value,
                projects = completedProjects.value,
                quizzes = newQuizzes,
                challenges = completedChallenges.value,
                streakDays = maxOf(newStreak, streakState.value.first),
                lastActivityEpochDay = maxOf(activityDay, streakState.value.second)
            )
            _feedbackMessage.value = if (alreadyPassed) {
                "ممتاز! أكدت إتقانك لهذا المستوى مجدداً."
            } else {
                "مبارك! اجتزت الاختبار التقييمي وكسبت +$xpReward نقطة XP وشارة المستوى."
            }
        }
    }

    fun completeDailyChallenge(challengeId: String, xpReward: Int) {
        viewModelScope.launch {
            val alreadyDone = challengeId in completedChallenges.value
            val (newStreak, activityDay) = localStore.markChallengeCompleted(challengeId)
            val newChallenges = completedChallenges.value + challengeId
            syncProfileIfSignedIn(
                lessons = completedLessons.value,
                projects = completedProjects.value,
                quizzes = passedLevelQuizzes.value,
                challenges = newChallenges,
                streakDays = maxOf(newStreak, streakState.value.first),
                lastActivityEpochDay = maxOf(activityDay, streakState.value.second)
            )
            _feedbackMessage.value = if (alreadyDone) {
                "إجابة صحيحة! أحسنت مراجعة هذا التحدي."
            } else {
                "رائع! حللت التحدي وكسبت +$xpReward نقطة XP."
            }
        }
    }

    fun submitDiplomaRegistration(
        fullNameAr: String,
        fullNameEn: String,
        email: String,
        whatsapp: String,
        telegram: String,
        specialization: String,
        password: String
    ) {
        if (currentUserId.isNullOrBlank()) {
            _errorMessage.value = "يرجى تسجيل الدخول عبر Google أولاً قبل إرسال طلب الدبلوم."
            return
        }
        viewModelScope.launch {
            _actionLoading.value = true
            _errorMessage.value = null
            val res = repository.submitDiplomaRegistration(
                fullNameAr = fullNameAr,
                fullNameEn = fullNameEn,
                email = email,
                whatsapp = whatsapp,
                telegram = telegram,
                specialization = specialization,
                password = password,
                initialLessons = completedLessons.value.toList(),
                initialProjects = completedProjects.value.toList(),
                initialPassedQuizzes = passedLevelQuizzes.value.toList(),
                initialChallenges = completedChallenges.value.toList(),
                streakDays = streakState.value.first,
                lastActivityEpochDay = streakState.value.second
            )
            _actionLoading.value = false
            res.onSuccess { submission ->
                if (submission.isDuplicate) {
                    val reason = submission.duplicateField?.labelAr ?: "بيانات مسجلة مسبقاً"
                    _errorMessage.value = "تم وسم الطلب كمكرر لتطابق ($reason) مع تسجيل سابق، ولم يتم توليد اسم مستخدم."
                } else {
                    _feedbackMessage.value = "تم قبول طلبك مبدئياً وتوليد اسم المستخدم الفريد: ${submission.generatedUsername}"
                }
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "تعذر إرسال طلب التسجيل"
            }
        }
    }

    fun saveStudentProject(
        title: String,
        description: String,
        levelId: String,
        projectType: String,
        codeSnippet: String,
        repoUrl: String?,
        publishToPublic: Boolean,
        targetProjectIdOverride: String? = null
    ) {
        val profile = (diplomaProfileState.value as? UiState.Success)?.data
        if (currentUserId.isNullOrBlank()) {
            _errorMessage.value = "سجّل الدخول بحساب الدبلوم لحفظ مشروعك في لوحة المشاريع السحابية."
            return
        }
        if (publishToPublic && profile?.statusEnum != ApprovalStatus.APPROVED) {
            _errorMessage.value = "النشر في المعرض العام متاح بعد اعتماد حسابك من الإدارة؛ يمكنك الحفظ كمسودة خاصة الآن."
            return
        }
        val authorUsername = profile?.username?.takeIf { it.isNotBlank() } ?: "طالب_رواج"
        viewModelScope.launch {
            _actionLoading.value = true
            _errorMessage.value = null
            val res = repository.saveProject(
                authorUsername = authorUsername,
                title = title,
                description = description,
                levelId = levelId,
                projectType = projectType,
                codeSnippet = codeSnippet,
                repoUrl = repoUrl,
                publishToPublic = publishToPublic
            )
            _actionLoading.value = false
            res.onSuccess {
                val looksLikeFlutter = targetProjectIdOverride?.startsWith("flutter_") == true ||
                    title.contains("flutter", ignoreCase = true) ||
                    title.contains("فلاتر") ||
                    codeSnippet.contains("StatelessWidget") ||
                    codeSnippet.contains("StatefulWidget") ||
                    codeSnippet.contains("Widget build")
                val targetProjectId = targetProjectIdOverride ?: if (looksLikeFlutter) {
                    when (levelId) {
                        LevelId.BEGINNER.id -> FlutterCurriculum.levelProjects[LevelId.BEGINNER]?.id
                        LevelId.INTERMEDIATE.id -> FlutterCurriculum.levelProjects[LevelId.INTERMEDIATE]?.id
                        LevelId.ADVANCED.id -> FlutterCurriculum.levelProjects[LevelId.ADVANCED]?.id
                        "capstone" -> FlutterCurriculum.diplomaCapstone.id
                        else -> null
                    }
                } else {
                    when (levelId) {
                        LevelId.BEGINNER.id -> DartCurriculum.levelProjects[LevelId.BEGINNER]?.id
                        LevelId.INTERMEDIATE.id -> DartCurriculum.levelProjects[LevelId.INTERMEDIATE]?.id
                        LevelId.ADVANCED.id -> DartCurriculum.levelProjects[LevelId.ADVANCED]?.id
                        "capstone" -> DartCurriculum.diplomaCapstone.id
                        else -> null
                    }
                }
                if (targetProjectId != null) {
                    val (newStreak, activityDay) = localStore.markProjectCompleted(targetProjectId)
                    syncProfileIfSignedIn(
                        lessons = completedLessons.value,
                        projects = completedProjects.value + targetProjectId,
                        quizzes = passedLevelQuizzes.value,
                        challenges = completedChallenges.value,
                        streakDays = maxOf(newStreak, streakState.value.first),
                        lastActivityEpochDay = maxOf(activityDay, streakState.value.second)
                    )
                }
                _feedbackMessage.value = if (publishToPublic) {
                    "تم حفظ ونشر مشروعك في لوحة مشاريع الطلاب!"
                } else {
                    "تم حفظ المشروع في مسوداتك الخاصة بنجاح."
                }
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "تعذر حفظ المشروع"
            }
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.deleteProject(projectId)
            _actionLoading.value = false
            res.onSuccess {
                _feedbackMessage.value = "تم حذف المشروع."
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "تعذر حذف المشروع"
            }
        }
    }

    fun toggleProjectLike(projectId: String) {
        if (currentUserId.isNullOrBlank()) {
            _errorMessage.value = "سجّل الدخول للتفاعل مع مشاريع الطلاب."
            return
        }
        viewModelScope.launch {
            val res = repository.toggleProjectLike(projectId)
            res.onSuccess { nowLiked ->
                _likedProjectIds.value = if (nowLiked) {
                    _likedProjectIds.value + projectId
                } else {
                    _likedProjectIds.value - projectId
                }
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "تعذر تحديث الإعجاب"
            }
        }
    }

    fun observeCommentsForProject(project: StudentProject): Flow<UiState<List<ProjectComment>>> {
        val uid = currentUserId
        if (uid.isNullOrBlank()) {
            return flowOf(UiState.Success(emptyList()))
        }
        return repository.observeProjectComments(
            projectId = project.id,
            projectVisibility = project.visibility,
            projectOwnerUid = project.userId,
            currentUserId = uid
        )
            .map<List<ProjectComment>, UiState<List<ProjectComment>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Error observing project comments", root)
                emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل التعليقات"))
            }
    }

    fun addProjectComment(project: StudentProject, text: String) {
        if (currentUserId.isNullOrBlank()) {
            _errorMessage.value = "سجّل الدخول لإضافة تعليق."
            return
        }
        val profile = (diplomaProfileState.value as? UiState.Success)?.data
        val authorName = profile?.username?.takeIf { it.isNotBlank() }
            ?: profile?.fullName?.takeIf { it.isNotBlank() }
            ?: "طالب_رواج"
        viewModelScope.launch {
            val res = repository.addProjectComment(project, authorName, text)
            res.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "تعذر إرسال التعليق"
            }
        }
    }

    fun deleteProjectComment(projectId: String, commentId: String) {
        viewModelScope.launch {
            val res = repository.deleteProjectComment(projectId, commentId)
            res.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "تعذر حذف التعليق"
            }
        }
    }

    fun saveCodeDraft(
        category: SavedCodeCategory,
        targetId: String,
        titleAr: String,
        code: String,
        passed: Boolean = false,
        lastOutput: String = "",
        syncCloud: Boolean = passed
    ) {
        val cleanCode = code.trimEnd()
        if (cleanCode.isBlank()) return
        val entryId = SavedStudentCode.buildEntryId(category.raw, targetId)
        val existing = savedCodesState.value[entryId]
        val mergedPassed = passed || (existing?.passed == true)
        val mergedOutput = lastOutput.ifBlank { existing?.lastOutput.orEmpty() }
        val nowMillis = System.currentTimeMillis()

        viewModelScope.launch {
            localStore.saveStudentCode(
                entryId = entryId,
                category = category.raw,
                targetId = targetId,
                titleAr = titleAr,
                code = cleanCode,
                passed = mergedPassed,
                lastOutput = mergedOutput,
                updatedAtMillis = nowMillis
            )
            if (syncCloud && !currentUserId.isNullOrBlank()) {
                repository.saveCodeSubmission(
                    entryId = entryId,
                    category = category.raw,
                    targetId = targetId,
                    titleAr = titleAr,
                    code = cleanCode,
                    passed = mergedPassed,
                    lastOutput = mergedOutput
                )
            }
        }
    }

    fun deleteSavedCode(entryId: String) {
        viewModelScope.launch {
            localStore.deleteStudentCode(entryId)
            if (!currentUserId.isNullOrBlank()) {
                repository.deleteCodeSubmission(entryId)
            }
            _feedbackMessage.value = "تم حذف الكود المحفوظ."
        }
    }

    fun joinOrUpdateLeaderboard(displayName: String, visible: Boolean) {
        if (currentUserId.isNullOrBlank()) {
            _errorMessage.value = "سجّل الدخول عبر Google أولاً للمشاركة في لوحة المتصدرين."
            return
        }
        val cleanName = displayName.trim()
        if (cleanName.length !in 2..40) {
            _errorMessage.value = "يرجى كتابة اسم عرض مناسب بين حرفين و40 حرفاً."
            return
        }
        val summary = gamificationSummary.value
        val profile = (diplomaProfileState.value as? UiState.Success)?.data
        val approved = profile?.statusEnum == ApprovalStatus.APPROVED
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.upsertMyLeaderboardEntry(
                displayName = cleanName,
                rankTitleAr = summary.rankTitleAr,
                totalXp = summary.totalXp,
                streakDays = summary.effectiveStreakDays,
                unlockedBadgesCount = summary.unlockedBadgesCount,
                completedLessonsCount = completedLessons.value.size,
                completedChallengesCount = completedChallenges.value.size,
                completedProjectsCount = completedProjects.value.size,
                approvedStudent = approved,
                visible = visible
            )
            _actionLoading.value = false
            res.onSuccess {
                _feedbackMessage.value = if (visible) {
                    "تم تحديث ترتيبك وظهورك في لوحة المتصدرين بنجاح!"
                } else {
                    "تم إخفاء بطاقتك من القائمة العامة مع حفظ تقدمك."
                }
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "تعذر تحديث بيانات لوحة المتصدرين"
            }
        }
    }

    fun togglePeerCheer(targetUserId: String) {
        if (currentUserId.isNullOrBlank()) {
            _errorMessage.value = "سجّل الدخول لتحفيز زملائك في الدبلوم."
            return
        }
        if (targetUserId == currentUserId) return
        viewModelScope.launch {
            val res = repository.togglePeerCheer(targetUserId)
            res.onSuccess { nowCheered ->
                _cheeredUserIds.value = if (nowCheered) {
                    _cheeredUserIds.value + targetUserId
                } else {
                    _cheeredUserIds.value - targetUserId
                }
                if (nowCheered) {
                    _feedbackMessage.value = "أرسلت تحفيزاً لزميلك 👏 واصلوا التقدم!"
                }
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "تعذر إرسال التحفيز"
            }
        }
    }

    fun submitSupportTicket(
        category: SupportTicketCategory,
        subject: String,
        message: String,
        onSuccess: () -> Unit = {}
    ) {
        if (currentUserId.isNullOrBlank()) {
            _errorMessage.value = "يرجى تسجيل الدخول بحساب Google لإرسال تذكرة دعم."
            return
        }
        val cleanSubject = subject.trim()
        val cleanMessage = message.trim()
        if (cleanSubject.length !in 3..120) {
            _errorMessage.value = "عنوان الطلب يجب أن يكون بين 3 و120 حرفاً."
            return
        }
        if (cleanMessage.length !in 10..1500) {
            _errorMessage.value = "تفاصيل الطلب يجب أن تكون بين 10 و1500 حرف."
            return
        }
        val profile = (diplomaProfileState.value as? UiState.Success)?.data
        val studentName = profile?.fullName?.trim()?.takeIf { it.length >= 2 } ?: "طالب Rawaj Dart"
        val studentUsername = profile?.username?.trim().orEmpty()
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.createSupportTicket(
                studentName = studentName,
                studentUsername = studentUsername,
                category = category,
                subject = cleanSubject,
                message = cleanMessage
            )
            _actionLoading.value = false
            res.onSuccess {
                _feedbackMessage.value = "تم إرسال تذكرتك للإدارة بنجاح ✓"
                onSuccess()
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "تعذر إرسال تذكرة الدعم"
            }
        }
    }

    fun addSupportTicketFollowUp(
        ticketId: String,
        followUp: String,
        onSuccess: () -> Unit = {}
    ) {
        if (currentUserId.isNullOrBlank()) {
            _errorMessage.value = "يرجى تسجيل الدخول أولاً."
            return
        }
        val cleanFollowUp = followUp.trim()
        if (cleanFollowUp.length !in 3..1000) {
            _errorMessage.value = "نص المتابعة يجب أن يكون بين 3 و1000 حرف."
            return
        }
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.addStudentTicketFollowUp(ticketId, cleanFollowUp)
            _actionLoading.value = false
            res.onSuccess {
                _feedbackMessage.value = "تم إرسال متابعتك وإعادة فتح التذكرة للمراجعة."
                onSuccess()
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "تعذر إرسال المتابعة"
            }
        }
    }

    fun closeSupportTicket(ticketId: String) {
        if (currentUserId.isNullOrBlank()) {
            _errorMessage.value = "يرجى تسجيل الدخول أولاً."
            return
        }
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.closeMySupportTicket(ticketId)
            _actionLoading.value = false
            res.onSuccess {
                _feedbackMessage.value = "تم إغلاق التذكرة بنجاح."
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "تعذر إغلاق التذكرة"
            }
        }
    }

    fun toggleWorkshopRsvp(workshopId: String) {
        if (currentUserId.isNullOrBlank()) {
            _errorMessage.value = "يرجى تسجيل الدخول بحساب Google لحجز مقعدك في الورش المباشرة."
            return
        }
        val profile = (diplomaProfileState.value as? UiState.Success)?.data
        val studentName = profile?.fullName?.trim()?.takeIf { it.length >= 2 } ?: "طالب Rawaj Dart"
        val studentUsername = profile?.username?.trim().orEmpty()
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.toggleWorkshopRsvp(
                workshopId = workshopId,
                studentName = studentName,
                studentUsername = studentUsername
            )
            _actionLoading.value = false
            res.onSuccess { nowRegistered ->
                _registeredWorkshopIds.value = if (nowRegistered) {
                    _registeredWorkshopIds.value + workshopId
                } else {
                    _registeredWorkshopIds.value - workshopId
                }
                _feedbackMessage.value = if (nowRegistered) {
                    "تم حجز مقعدك في الورشة بنجاح ✓ سيظهر تذكيرها في صندوق التنبيهات."
                } else {
                    "تم إلغاء حجز مقعدك وإتاحته لزميل آخر."
                }
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "تعذر تحديث حجز الورشة"
            }
        }
    }

    fun toggleTrackUnrestricted(track: DiplomaTrack) {
        if (currentUserId.isNullOrBlank() || !_isCurrentUserAdmin.value) {
            _errorMessage.value = "هذه الميزة مخصصة لحساب الإدارة المعتمد فقط."
            return
        }
        val currentlyOpen = track.id in unrestrictedTrackIds.value
        val nextOpen = !currentlyOpen
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.setTrackUnrestricted(
                trackId = track.id,
                unrestricted = nextOpen
            )
            _actionLoading.value = false
            res.onSuccess { isNowOpen ->
                _feedbackMessage.value = if (isNowOpen) {
                    "تم فتح ${track.titleAr} بالكامل دون قيود بنجاح."
                } else {
                    "تم إغلاق الوضع الحر لـ ${track.titleAr} وإعادة قيود التدرج المعتادة."
                }
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "تعذر تحديث صلاحية فتح المسار"
            }
        }
    }

    private companion object {
        const val TAG = "StudentViewModel"
    }
}
