package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.admin.AdminActivity
import com.example.data.curriculum.CurriculumGate
import com.example.data.curriculum.DartAssessments
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.DartLesson
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.FlashcardDeck
import com.example.data.curriculum.FlutterCurriculum
import com.example.data.curriculum.LeaderboardRankingEngine
import com.example.data.curriculum.LeaderboardSortMode
import com.example.data.curriculum.LevelAssessmentQuiz
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.PracticalProjectSpec
import com.example.data.curriculum.SpacedRepetitionEngine
import com.example.data.curriculum.StreakCalculator
import com.example.data.curriculum.StudyAnalyticsEngine
import com.example.data.curriculum.StudyPlannerEngine
import com.example.data.firebase.RawajRepository
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.configureAppCheck
import com.example.data.local.AppThemeMode
import com.example.data.local.LocalProgressStore
import com.example.data.local.SavedStudentCode
import com.example.data.model.ApprovalStatus
import com.example.data.model.SavedCodeCategory
import com.example.data.model.UiState
import com.example.data.registration.AcademicTranscriptEngine
import com.example.data.tutor.TutorLessonContext
import com.example.data.tutor.TutorStudentSnapshot
import com.example.notifications.DailyReminderScheduler
import com.example.ui.components.BadgesGallerySheet
import com.example.ui.components.DailyReminderSettingsSheet
import com.example.ui.components.RawajAppHeader
import com.example.ui.student.AcademyHomeScreen
import com.example.ui.student.AiPersonalizedChallengesScreen
import com.example.ui.student.AiTutorScreen
import com.example.ui.student.CurriculumSearchScreen
import com.example.ui.student.DailyChallengesScreen
import com.example.ui.student.DartSandboxScreen
import com.example.ui.student.DiplomaCertificateScreen
import com.example.ui.student.DiplomaPortalScreen
import com.example.ui.student.StudentIdCardScreen
import com.example.ui.student.StudentPortfolioScreen
import com.example.ui.student.FlashcardsReviewScreen
import com.example.ui.student.FlutterCheatSheetScreen
import com.example.ui.student.InterviewPrepScreen
import com.example.ui.student.LeaderboardScreen
import com.example.ui.student.LessonDetailScreen
import com.example.ui.student.LevelDetailScreen
import com.example.ui.student.LevelProjectScreen
import com.example.ui.student.LevelQuizScreen
import com.example.ui.student.MoreMenuBottomSheet
import com.example.ui.student.ProjectsBoardScreen
import com.example.ui.student.SavedCodeHistoryScreen
import com.example.ui.student.StudentViewModel
import com.example.ui.student.StudyNotesAndAnalyticsScreen
import com.example.ui.student.StudyPlannerFocusScreen
import com.example.ui.theme.RawajDartTheme
import com.example.ui.theme.RawajGold
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val pendingNotificationDestination = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        DailyReminderScheduler.ensureNotificationChannel(this)
        pendingNotificationDestination.value = intent?.getStringExtra(DailyReminderScheduler.EXTRA_OPEN_DESTINATION)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val store = remember(context) { LocalProgressStore(context.applicationContext) }
            val themeMode by store.themeModeFlow.collectAsStateWithLifecycle(initialValue = AppThemeMode.LIGHT)
            val scope = rememberCoroutineScope()
            val notifDest by pendingNotificationDestination

            RawajDartTheme(themeMode = themeMode) {
                RawajStudentRoot(
                    themeMode = themeMode,
                    onSelectThemeMode = { mode ->
                        scope.launch { store.setThemeMode(mode) }
                    },
                    pendingNotificationDestination = notifDest,
                    onConsumeNotificationDestination = {
                        pendingNotificationDestination.value = null
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val dest = intent.getStringExtra(DailyReminderScheduler.EXTRA_OPEN_DESTINATION)
        if (!dest.isNullOrBlank()) {
            pendingNotificationDestination.value = dest
        }
    }
}

@Composable
private fun RawajStudentRoot(
    themeMode: AppThemeMode,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    pendingNotificationDestination: String? = null,
    onConsumeNotificationDestination: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        val credentialManager = CredentialManager.create(context)
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
    }

    val sessionKey = currentUser?.uid ?: "guest"
    key(sessionKey) {
        val studentViewModel: StudentViewModel = viewModel(
            key = sessionKey,
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    val dbId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(dbId)
                    StudentViewModel(
                        localStore = LocalProgressStore(app.applicationContext),
                        repository = RawajRepository(db),
                        currentUserId = currentUser?.uid
                    )
                }
            }
        )

        RawajMainScaffold(
            viewModel = studentViewModel,
            themeMode = themeMode,
            onSelectThemeMode = onSelectThemeMode,
            pendingNotificationDestination = pendingNotificationDestination,
            onConsumeNotificationDestination = onConsumeNotificationDestination,
            onOpenAdminPortal = {
                context.startActivity(Intent(context, AdminActivity::class.java))
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RawajMainScaffold(
    viewModel: StudentViewModel,
    themeMode: AppThemeMode,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    pendingNotificationDestination: String? = null,
    onConsumeNotificationDestination: () -> Unit = {},
    onOpenAdminPortal: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeLevel by remember { mutableStateOf<LevelId?>(null) }
    var activeLevelTrack by remember { mutableStateOf(DiplomaTrack.DART) }
    var activeLesson by remember { mutableStateOf<DartLesson?>(null) }
    var activeProjectSpec by remember { mutableStateOf<PracticalProjectSpec?>(null) }
    var activeLevelQuiz by remember { mutableStateOf<LevelAssessmentQuiz?>(null) }
    var activeQuizQuestionId by remember { mutableStateOf<String?>(null) }
    var showDailyChallenges by remember { mutableStateOf(false) }
    var activeChallengeId by remember { mutableStateOf<String?>(null) }
    var showAiChallengesScreen by remember { mutableStateOf(false) }
    var showInterviewPrepScreen by remember { mutableStateOf(false) }
    var initialInterviewQuestionId by remember { mutableStateOf<String?>(null) }
    var showFlashcardsScreen by remember { mutableStateOf(false) }
    var initialFlashcardId by remember { mutableStateOf<String?>(null) }
    var showCheatSheetScreen by remember { mutableStateOf(false) }
    var initialCheatSheetId by remember { mutableStateOf<String?>(null) }
    var showNotesAnalyticsScreen by remember { mutableStateOf(false) }
    var initialNotesAnalyticsTab by remember { mutableIntStateOf(0) }
    var showStudyPlannerScreen by remember { mutableStateOf(false) }
    var showCurriculumSearch by remember { mutableStateOf(false) }
    var showReminderSettingsSheet by remember { mutableStateOf(false) }
    var showSavedCodesScreen by remember { mutableStateOf(false) }
    var showDartSandbox by remember { mutableStateOf(false) }
    var sandboxPrefillCode by remember { mutableStateOf<String?>(null) }
    var showAiTutorScreen by remember { mutableStateOf(false) }
    var aiTutorLessonContext by remember { mutableStateOf<TutorLessonContext?>(null) }
    var showLeaderboardScreen by remember { mutableStateOf(false) }
    var showBadgesSheet by remember { mutableStateOf(false) }
    var showMoreBottomSheet by remember { mutableStateOf(false) }
    var activeCertificateTrack by remember { mutableStateOf<DiplomaTrack?>(null) }
    var prefillProjectForBoard by remember { mutableStateOf<PracticalProjectSpec?>(null) }
    var prefillProjectCodeForBoard by remember { mutableStateOf<String?>(null) }
    var showStudentIdCard by remember { mutableStateOf(false) }
    var showStudentPortfolio by remember { mutableStateOf(false) }

    val completedLessons by viewModel.completedLessons.collectAsStateWithLifecycle()
    val completedProjects by viewModel.completedProjects.collectAsStateWithLifecycle()
    val passedLevelQuizzes by viewModel.passedLevelQuizzes.collectAsStateWithLifecycle()
    val completedChallenges by viewModel.completedChallenges.collectAsStateWithLifecycle()
    val aiChallenges by viewModel.aiChallengesState.collectAsStateWithLifecycle()
    val weaknessProfile by viewModel.weaknessProfileState.collectAsStateWithLifecycle()
    val reminderSettings by viewModel.reminderSettingsState.collectAsStateWithLifecycle()
    val interviewProgress by viewModel.interviewProgressState.collectAsStateWithLifecycle()
    val flashcardReviews by viewModel.flashcardReviewsState.collectAsStateWithLifecycle()
    val bookmarkedCheatSheetIds by viewModel.bookmarkedCheatSheetIds.collectAsStateWithLifecycle()
    val studyNotes by viewModel.studyNotesState.collectAsStateWithLifecycle()
    val studyPlannerState by viewModel.studyPlannerState.collectAsStateWithLifecycle()
    val savedCodes by viewModel.savedCodesState.collectAsStateWithLifecycle()
    val gamificationSummary by viewModel.gamificationSummary.collectAsStateWithLifecycle()
    val diplomaProfileState by viewModel.diplomaProfileState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val myLeaderboardEntry by viewModel.myLeaderboardEntryState.collectAsStateWithLifecycle()
    val cheeredUserIds by viewModel.cheeredUserIds.collectAsStateWithLifecycle()
    val myProjectsState by viewModel.myProjectsState.collectAsStateWithLifecycle()
    val publicProjectsState by viewModel.publicProjectsState.collectAsStateWithLifecycle()
    val likedProjectIds by viewModel.likedProjectIds.collectAsStateWithLifecycle()
    val announcementsState by viewModel.announcementsState.collectAsStateWithLifecycle()
    val lessonsByLevel by viewModel.lessonsByLevelState.collectAsStateWithLifecycle()
    val dailyChallenges by viewModel.dailyChallengesState.collectAsStateWithLifecycle()
    val levelQuizzes by viewModel.levelQuizzesState.collectAsStateWithLifecycle()
    val actionLoading by viewModel.actionLoading.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(pendingNotificationDestination) {
        if (pendingNotificationDestination == DailyReminderScheduler.DESTINATION_DAILY_CHALLENGES) {
            activeChallengeId = null
            showAiChallengesScreen = false
            showDailyChallenges = true
            onConsumeNotificationDestination()
        }
    }

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    val diplomaProfile = (diplomaProfileState as? UiState.Success)?.data
    val liveAnnouncements = (announcementsState as? UiState.Success)?.data.orEmpty()
    val myLeaderboardRank = remember(leaderboardState, viewModel.currentUserId) {
        val entries = (leaderboardState as? UiState.Success)?.data.orEmpty()
        val uid = viewModel.currentUserId
        if (uid.isNullOrBlank()) null
        else LeaderboardRankingEngine.sortAndRank(entries, LeaderboardSortMode.XP)
            .firstOrNull { it.entry.userId == uid }?.rank
    }
    val dueFlashcardsCount = remember(flashcardReviews) {
        val today = StreakCalculator.localEpochDay()
        FlashcardDeck.allCards.count { card ->
            SpacedRepetitionEngine.isDueToday(flashcardReviews[card.id], today)
        }
    }
    val studyAnalyticsSummary = remember(
        completedLessons,
        completedProjects,
        passedLevelQuizzes,
        lessonsByLevel,
        interviewProgress,
        flashcardReviews,
        studyNotes,
        bookmarkedCheatSheetIds
    ) {
        StudyAnalyticsEngine.compute(
            completedLessons = completedLessons,
            completedProjects = completedProjects,
            passedLevelQuizzes = passedLevelQuizzes,
            dartLessonsByLevel = lessonsByLevel,
            flutterLessonsByLevel = FlutterCurriculum.lessonsByLevel,
            masteredInterviewIds = interviewProgress.masteredQuestionIds,
            interviewAiScores = interviewProgress.bestScoresByQuestionId,
            flashcardReviews = flashcardReviews,
            notes = studyNotes.values,
            bookmarkedCheatSheetIds = bookmarkedCheatSheetIds
        )
    }
    val smartStudyPlan = remember(studyPlannerState, completedLessons, lessonsByLevel) {
        StudyPlannerEngine.buildPlan(
            plannerState = studyPlannerState,
            completedLessons = completedLessons,
            dartLessonsByLevel = lessonsByLevel,
            flutterLessonsByLevel = FlutterCurriculum.lessonsByLevel
        )
    }
    val allLessonsCount = remember(lessonsByLevel) { lessonsByLevel.values.sumOf { it.size } }
    val doneLessonsCount = remember(completedLessons, lessonsByLevel) {
        val activeIds = lessonsByLevel.values.flatten().map { it.id }.toSet()
        completedLessons.count { it in activeIds }
    }
    val dartCompletedProjectsCount = remember(completedProjects) {
        val dartProjectIds = (DartCurriculum.levelProjects.values.map { it.id } + DartCurriculum.diplomaCapstone.id).toSet()
        completedProjects.count { it in dartProjectIds }
    }
    val isCurriculumCompleted = remember(completedLessons, completedProjects, lessonsByLevel) {
        CurriculumGate.isDiplomaCompleted(
            completedLessons = completedLessons,
            completedProjects = completedProjects,
            lessonsByLevel = lessonsByLevel,
            levelProjects = DartCurriculum.levelProjects,
            capstoneId = DartCurriculum.diplomaCapstone.id
        )
    }
    val isFlutterDiplomaUnlocked = remember(completedLessons, completedProjects, lessonsByLevel) {
        CurriculumGate.isFlutterDiplomaUnlocked(
            completedLessons = completedLessons,
            completedProjects = completedProjects,
            dartLessonsByLevel = lessonsByLevel
        )
    }
    val flutterTotalLessonsCount = FlutterCurriculum.allLessons.size
    val flutterDoneLessonsCount = remember(completedLessons) {
        val flutterIds = FlutterCurriculum.allLessons.map { it.id }.toSet()
        completedLessons.count { it in flutterIds }
    }
    val flutterCompletedProjectsCount = remember(completedProjects) {
        val flutterProjectIds = (FlutterCurriculum.levelProjects.values.map { it.id } + FlutterCurriculum.diplomaCapstone.id).toSet()
        completedProjects.count { it in flutterProjectIds }
    }
    val isFlutterCurriculumCompleted = remember(completedLessons, completedProjects, isFlutterDiplomaUnlocked) {
        CurriculumGate.isDiplomaCompleted(
            completedLessons = completedLessons,
            completedProjects = completedProjects,
            lessonsByLevel = FlutterCurriculum.lessonsByLevel,
            levelProjects = FlutterCurriculum.levelProjects,
            capstoneId = FlutterCurriculum.diplomaCapstone.id,
            prerequisiteUnlocked = isFlutterDiplomaUnlocked
        )
    }

    val openSavedCodeEntry: (SavedStudentCode) -> Unit = { entry ->
        when (SavedCodeCategory.fromRaw(entry.category)) {
            SavedCodeCategory.LESSON -> {
                val lesson = lessonsByLevel.values.asSequence().flatten()
                    .firstOrNull { it.id == entry.targetId }
                    ?: FlutterCurriculum.findLesson(entry.targetId)
                if (lesson != null) {
                    showSavedCodesScreen = false
                    activeLesson = lesson
                } else {
                    showSavedCodesScreen = false
                    scope.launch {
                        snackbarHostState.showSnackbar("هذا الدرس لم يعد متاحاً حالياً")
                    }
                }
            }
            SavedCodeCategory.CHALLENGE -> {
                showSavedCodesScreen = false
                if (entry.targetId.startsWith("ai_ch_")) {
                    showAiChallengesScreen = true
                } else {
                    activeChallengeId = entry.targetId
                    showDailyChallenges = true
                }
            }
            SavedCodeCategory.QUIZ -> {
                val quiz = levelQuizzes.values
                    .firstOrNull { q -> q.questions.any { it.id == entry.targetId } }
                    ?: FlutterCurriculum.findQuizByQuestionId(entry.targetId)
                if (quiz != null) {
                    showSavedCodesScreen = false
                    activeQuizQuestionId = entry.targetId
                    activeLevelQuiz = quiz
                } else {
                    showSavedCodesScreen = false
                    scope.launch {
                        snackbarHostState.showSnackbar("هذا الاختبار لم يعد متاحاً حالياً")
                    }
                }
            }
            SavedCodeCategory.PROJECT -> {
                val projectSpec = (DartCurriculum.levelProjects.values + DartCurriculum.diplomaCapstone)
                    .firstOrNull { it.id == entry.targetId }
                    ?: FlutterCurriculum.findProject(entry.targetId)
                if (projectSpec != null) {
                    showSavedCodesScreen = false
                    activeProjectSpec = projectSpec
                } else {
                    showSavedCodesScreen = false
                    scope.launch {
                        snackbarHostState.showSnackbar("هذا المشروع لم يعد متاحاً حالياً")
                    }
                }
            }
            SavedCodeCategory.SANDBOX -> {
                showSavedCodesScreen = false
                showDartSandbox = true
            }
        }
    }

    // Sub-screen: Digital Diploma Certificate (Dart or Flutter)
    if (activeCertificateTrack != null && diplomaProfile != null) {
        val certTrack = activeCertificateTrack!!
        val isFlutterCert = certTrack == DiplomaTrack.FLUTTER
        val issueDate = remember(diplomaProfile.updatedAt) {
            SimpleDateFormat("yyyy/MM/dd", Locale.US).format(
                diplomaProfile.updatedAt?.toDate() ?: Date()
            )
        }
        DiplomaCertificateScreen(
            studentName = diplomaProfile.fullName,
            username = diplomaProfile.username,
            certificateSerial = "${if (isFlutterCert) "RF" else "RD"}-${diplomaProfile.userId.take(8).uppercase(Locale.US)}",
            completedLessonsCount = if (isFlutterCert) flutterDoneLessonsCount else doneLessonsCount,
            totalLessonsCount = if (isFlutterCert) flutterTotalLessonsCount else allLessonsCount,
            completedProjectsCount = if (isFlutterCert) flutterCompletedProjectsCount else dartCompletedProjectsCount,
            isAdminApproved = diplomaProfile.statusEnum == ApprovalStatus.APPROVED,
            isCurriculumCompleted = if (isFlutterCert) isFlutterCurriculumCompleted else isCurriculumCompleted,
            issueDateLabel = issueDate,
            track = certTrack,
            onBack = { activeCertificateTrack = null }
        )
        return
    }

    // Sub-screen: Digital Student ID Card (QR)
    if (showStudentIdCard && diplomaProfile != null && diplomaProfile.username.isNotBlank()) {
        StudentIdCardScreen(
            profile = diplomaProfile,
            completedLessonsCount = doneLessonsCount + flutterDoneLessonsCount,
            completedProjectsCount = dartCompletedProjectsCount + flutterCompletedProjectsCount,
            onBack = { showStudentIdCard = false }
        )
        return
    }

    // Sub-screen: Academic Portfolio & Official PDF Transcript
    if (showStudentPortfolio) {
        val issueDate = remember {
            SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date())
        }
        val transcriptReport = remember(
            diplomaProfile,
            completedLessons,
            completedProjects,
            passedLevelQuizzes,
            lessonsByLevel,
            gamificationSummary,
            studyAnalyticsSummary,
            interviewProgress.masteredQuestionIds.size
        ) {
            AcademicTranscriptEngine.buildReport(
                profile = diplomaProfile,
                completedLessons = completedLessons,
                completedProjects = completedProjects,
                passedLevelQuizzes = passedLevelQuizzes,
                dartLessonsByLevel = lessonsByLevel,
                gamificationSummary = gamificationSummary,
                analyticsSummary = studyAnalyticsSummary,
                masteredInterviewCount = interviewProgress.masteredQuestionIds.size,
                issueDateLabel = issueDate
            )
        }
        StudentPortfolioScreen(
            report = transcriptReport,
            onBack = { showStudentPortfolio = false }
        )
        return
    }

    // Sub-screen: Free Dart Sandbox launched with AI Tutor code snippet (returns to AI Tutor on Back)
    if (showDartSandbox && sandboxPrefillCode != null) {
        val sandboxEntryId = remember {
            SavedStudentCode.buildEntryId(SavedCodeCategory.SANDBOX.raw, "free_playground")
        }
        DartSandboxScreen(
            savedCode = savedCodes[sandboxEntryId],
            initialCodeOverride = sandboxPrefillCode,
            onSaveCodeDraft = { code, passed, output, syncCloud ->
                viewModel.saveCodeDraft(
                    category = SavedCodeCategory.SANDBOX,
                    targetId = "free_playground",
                    titleAr = "مختبر Dart الحر",
                    code = code,
                    passed = passed,
                    lastOutput = output,
                    syncCloud = syncCloud
                )
            },
            onBack = {
                showDartSandbox = false
                sandboxPrefillCode = null
            }
        )
        return
    }

    // Sub-screen: Interactive AI Dart & Flutter Tutor
    if (showAiTutorScreen) {
        val tutorSnapshot = remember(
            diplomaProfile,
            doneLessonsCount,
            flutterDoneLessonsCount,
            allLessonsCount,
            flutterTotalLessonsCount,
            weaknessProfile
        ) {
            TutorStudentSnapshot(
                displayName = diplomaProfile?.fullName.orEmpty(),
                specialization = diplomaProfile?.specialization.orEmpty(),
                completedLessonsCount = doneLessonsCount + flutterDoneLessonsCount,
                totalLessonsCount = allLessonsCount + flutterTotalLessonsCount,
                activeLevel = weaknessProfile.activeLevel,
                focusTopicAr = weaknessProfile.primaryWeakTopic.shortLabelAr
            )
        }
        AiTutorScreen(
            studentSnapshot = tutorSnapshot,
            initialLessonContext = aiTutorLessonContext,
            onTryCodeInSandbox = { code ->
                sandboxPrefillCode = code
                showDartSandbox = true
            },
            onBack = {
                showAiTutorScreen = false
                aiTutorLessonContext = null
            }
        )
        return
    }

    // Sub-screen: Interactive Lesson
    activeLesson?.let { lesson ->
        val liveLesson = remember(lesson.id, lesson.track, lessonsByLevel) {
            if (lesson.track == DiplomaTrack.FLUTTER) {
                FlutterCurriculum.findLesson(lesson.id) ?: lesson
            } else {
                lessonsByLevel.values.asSequence().flatten().firstOrNull { it.id == lesson.id } ?: lesson
            }
        }
        val lessonEntryId = remember(liveLesson.id) {
            SavedStudentCode.buildEntryId(SavedCodeCategory.LESSON.raw, liveLesson.id)
        }
        LessonDetailScreen(
            lesson = liveLesson,
            isCompleted = liveLesson.id in completedLessons,
            savedCode = savedCodes[lessonEntryId],
            studyNote = studyNotes[liveLesson.id],
            onSaveCodeDraft = { code, passed, output, syncCloud ->
                viewModel.saveCodeDraft(
                    category = SavedCodeCategory.LESSON,
                    targetId = liveLesson.id,
                    titleAr = liveLesson.title,
                    code = code,
                    passed = passed,
                    lastOutput = output,
                    syncCloud = syncCloud
                )
            },
            onSaveStudyNote = { content, isPinned ->
                viewModel.saveLessonNote(liveLesson, content, isPinned)
            },
            onDeleteStudyNote = {
                viewModel.deleteLessonNote(liveLesson.id)
            },
            onAskAiTutor = { targetLesson ->
                aiTutorLessonContext = TutorLessonContext.fromLesson(targetLesson)
                showAiTutorScreen = true
            },
            onBack = { activeLesson = null },
            onCompleteLesson = { viewModel.completeLesson(liveLesson.id) }
        )
        return
    }

    // Sub-screen: Practical Level Project or Final Capstone
    activeProjectSpec?.let { spec ->
        val projectEntryId = remember(spec.id) {
            SavedStudentCode.buildEntryId(SavedCodeCategory.PROJECT.raw, spec.id)
        }
        LevelProjectScreen(
            project = spec,
            isCompleted = spec.id in completedProjects,
            savedCode = savedCodes[projectEntryId],
            onSaveCodeDraft = { code, passed, output, syncCloud ->
                viewModel.saveCodeDraft(
                    category = SavedCodeCategory.PROJECT,
                    targetId = spec.id,
                    titleAr = spec.title,
                    code = code,
                    passed = passed,
                    lastOutput = output,
                    syncCloud = syncCloud
                )
            },
            onBack = { activeProjectSpec = null },
            onMarkCompletedLocally = { viewModel.completePracticalProject(spec.id) },
            onOpenSubmitToBoard = { projectSpec, studentCode ->
                activeProjectSpec = null
                activeLevel = null
                if (viewModel.isGuest) {
                    selectedTab = 2
                } else {
                    prefillProjectForBoard = projectSpec
                    prefillProjectCodeForBoard = studentCode
                    selectedTab = 1
                }
            }
        )
        return
    }

    // Sub-screen: Flutter & Dart Interview Prep & AI Mock Interview
    if (showInterviewPrepScreen) {
        InterviewPrepScreen(
            progress = interviewProgress,
            initialQuestionId = initialInterviewQuestionId,
            onToggleMastered = viewModel::toggleInterviewMastered,
            onRecordAiScore = viewModel::recordInterviewEvaluationScore,
            onBack = {
                showInterviewPrepScreen = false
                initialInterviewQuestionId = null
            }
        )
        return
    }

    // Sub-screen: Spaced Repetition Flashcards Review
    if (showFlashcardsScreen) {
        FlashcardsReviewScreen(
            reviews = flashcardReviews,
            initialCardId = initialFlashcardId,
            onRateCard = viewModel::rateFlashcard,
            onResetReviews = viewModel::resetFlashcardReviews,
            onOpenLinkedLesson = { lessonId ->
                val lesson = lessonsByLevel.values.asSequence().flatten()
                    .firstOrNull { it.id == lessonId }
                    ?: FlutterCurriculum.findLesson(lessonId)
                if (lesson != null) {
                    activeLesson = lesson
                } else {
                    scope.launch {
                        snackbarHostState.showSnackbar("الدرس المرتبط غير متاح حالياً")
                    }
                }
            },
            onBack = {
                showFlashcardsScreen = false
                initialFlashcardId = null
            }
        )
        return
    }

    // Sub-screen: Flutter Widget Cheat Sheet
    if (showCheatSheetScreen) {
        FlutterCheatSheetScreen(
            bookmarkedIds = bookmarkedCheatSheetIds,
            initialItemId = initialCheatSheetId,
            onToggleBookmark = viewModel::toggleCheatSheetBookmark,
            onOpenLinkedLesson = { lessonId ->
                val lesson = FlutterCurriculum.findLesson(lessonId)
                    ?: lessonsByLevel.values.asSequence().flatten().firstOrNull { it.id == lessonId }
                if (lesson != null) {
                    activeLesson = lesson
                } else {
                    scope.launch {
                        snackbarHostState.showSnackbar("الدرس المرتبط غير متاح حالياً")
                    }
                }
            },
            onBack = {
                showCheatSheetScreen = false
                initialCheatSheetId = null
            }
        )
        return
    }

    // Sub-screen: Personal Study Notes & Progress Analytics
    if (showNotesAnalyticsScreen) {
        StudyNotesAndAnalyticsScreen(
            analytics = studyAnalyticsSummary,
            gamificationSummary = gamificationSummary,
            notes = studyNotes.values.toList(),
            initialTab = initialNotesAnalyticsTab,
            onUpdateNote = viewModel::updateExistingLessonNote,
            onTogglePin = viewModel::toggleLessonNotePin,
            onDeleteNote = viewModel::deleteLessonNote,
            onOpenLessonById = { lessonId ->
                val lesson = lessonsByLevel.values.asSequence().flatten()
                    .firstOrNull { it.id == lessonId }
                    ?: FlutterCurriculum.findLesson(lessonId)
                if (lesson != null) {
                    activeLesson = lesson
                } else {
                    scope.launch {
                        snackbarHostState.showSnackbar("هذا الدرس غير متاح حالياً")
                    }
                }
            },
            onBack = { showNotesAnalyticsScreen = false }
        )
        return
    }

    // Sub-screen: Smart Study Planner & Pomodoro Focus Timer
    if (showStudyPlannerScreen) {
        StudyPlannerFocusScreen(
            plannerState = studyPlannerState,
            studyPlan = smartStudyPlan,
            onSelectPace = viewModel::setStudyPace,
            onRecordFocusSession = viewModel::recordFocusSession,
            onOpenLesson = { lesson ->
                activeLesson = lesson
            },
            onBack = { showStudyPlannerScreen = false }
        )
        return
    }

    // Sub-screen: Global Curriculum Search
    if (showCurriculumSearch) {
        CurriculumSearchScreen(
            dartLessonsByLevel = lessonsByLevel,
            studyNotes = studyNotes.values,
            onOpenLesson = { lesson ->
                activeLesson = lesson
            },
            onOpenInterviewQuestion = { questionId ->
                showCurriculumSearch = false
                initialInterviewQuestionId = questionId
                showInterviewPrepScreen = true
            },
            onOpenFlashcard = { cardId ->
                showCurriculumSearch = false
                initialFlashcardId = cardId
                showFlashcardsScreen = true
            },
            onOpenCheatSheet = { itemId ->
                showCurriculumSearch = false
                initialCheatSheetId = itemId
                showCheatSheetScreen = true
            },
            onOpenNoteLesson = { lessonId ->
                val lesson = lessonsByLevel.values.asSequence().flatten()
                    .firstOrNull { it.id == lessonId }
                    ?: FlutterCurriculum.findLesson(lessonId)
                if (lesson != null) {
                    activeLesson = lesson
                } else {
                    showCurriculumSearch = false
                    initialNotesAnalyticsTab = 1
                    showNotesAnalyticsScreen = true
                }
            },
            onBack = { showCurriculumSearch = false }
        )
        return
    }

    // Sub-screen: AI Personalized Extra Coding Challenges with Automated Testing
    if (showAiChallengesScreen) {
        AiPersonalizedChallengesScreen(
            weaknessProfile = weaknessProfile,
            aiChallenges = aiChallenges,
            completedChallenges = completedChallenges,
            savedCodes = savedCodes,
            onChallengeGenerated = viewModel::saveGeneratedAiChallenge,
            onChallengePassed = viewModel::completeAiChallenge,
            onDeleteAiChallenge = viewModel::deleteAiChallenge,
            onSaveCodeDraft = { challenge, code, passed, output, syncCloud ->
                viewModel.saveCodeDraft(
                    category = SavedCodeCategory.CHALLENGE,
                    targetId = challenge.id,
                    titleAr = "AI • ${challenge.titleAr}",
                    code = code,
                    passed = passed,
                    lastOutput = output,
                    syncCloud = syncCloud
                )
            },
            onBack = { showAiChallengesScreen = false }
        )
        return
    }

    // Sub-screen: Daily Challenges
    if (showDailyChallenges) {
        DailyChallengesScreen(
            completedChallenges = completedChallenges,
            summary = gamificationSummary,
            savedCodes = savedCodes,
            dailyChallenges = dailyChallenges,
            initialChallengeId = activeChallengeId,
            weaknessProfile = weaknessProfile,
            aiChallengesCount = aiChallenges.size,
            reminderEnabled = reminderSettings.enabled,
            onOpenAiChallenges = {
                showDailyChallenges = false
                showAiChallengesScreen = true
            },
            onOpenReminderSettings = { showReminderSettingsSheet = true },
            onSaveCodeDraft = { challenge, code, passed, output, syncCloud ->
                viewModel.saveCodeDraft(
                    category = SavedCodeCategory.CHALLENGE,
                    targetId = challenge.id,
                    titleAr = challenge.titleAr,
                    code = code,
                    passed = passed,
                    lastOutput = output,
                    syncCloud = syncCloud
                )
            },
            onBack = {
                showDailyChallenges = false
                activeChallengeId = null
            },
            onChallengeSolved = { challenge ->
                viewModel.completeDailyChallenge(challenge.id, challenge.xpReward)
            }
        )
        if (showReminderSettingsSheet) {
            DailyReminderSettingsSheet(
                settings = reminderSettings,
                gamificationSummary = gamificationSummary,
                onUpdateSettings = viewModel::updateReminderSettings,
                onFeedbackMessage = { msg ->
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                },
                onDismiss = { showReminderSettingsSheet = false }
            )
        }
        return
    }

    // Sub-screen: Level Assessment Quiz
    activeLevelQuiz?.let { quiz ->
        val liveQuiz = remember(quiz.id, quiz.track, quiz.levelId, levelQuizzes) {
            if (quiz.track == DiplomaTrack.FLUTTER) {
                FlutterCurriculum.levelQuizzes[quiz.levelId] ?: quiz
            } else {
                levelQuizzes[quiz.levelId] ?: quiz
            }
        }
        LevelQuizScreen(
            quiz = liveQuiz,
            alreadyPassed = liveQuiz.id in passedLevelQuizzes,
            savedCodes = savedCodes,
            initialQuestionId = activeQuizQuestionId,
            onSaveCodeDraft = { question, code, passed, output, syncCloud ->
                viewModel.saveCodeDraft(
                    category = SavedCodeCategory.QUIZ,
                    targetId = question.id,
                    titleAr = "${liveQuiz.titleAr} • ${question.questionAr}",
                    code = code,
                    passed = passed,
                    lastOutput = output,
                    syncCloud = syncCloud
                )
            },
            onBack = {
                activeLevelQuiz = null
                activeQuizQuestionId = null
            },
            onQuizPassed = { viewModel.passLevelQuiz(liveQuiz.id, liveQuiz.xpReward) }
        )
        return
    }

    // Sub-screen: Free Dart Sandbox
    if (showDartSandbox) {
        val sandboxEntryId = remember {
            SavedStudentCode.buildEntryId(SavedCodeCategory.SANDBOX.raw, "free_playground")
        }
        DartSandboxScreen(
            savedCode = savedCodes[sandboxEntryId],
            onSaveCodeDraft = { code, passed, output, syncCloud ->
                viewModel.saveCodeDraft(
                    category = SavedCodeCategory.SANDBOX,
                    targetId = "free_playground",
                    titleAr = "مختبر Dart الحر",
                    code = code,
                    passed = passed,
                    lastOutput = output,
                    syncCloud = syncCloud
                )
            },
            onBack = { showDartSandbox = false }
        )
        return
    }

    // Sub-screen: Saved Code History
    if (showSavedCodesScreen) {
        SavedCodeHistoryScreen(
            savedCodes = savedCodes.values.toList(),
            onBack = { showSavedCodesScreen = false },
            onOpenSavedCode = openSavedCodeEntry,
            onDeleteSavedCode = viewModel::deleteSavedCode
        )
        return
    }

    // Sub-screen: Diploma Leaderboard & Peer Motivation
    if (showLeaderboardScreen) {
        LeaderboardScreen(
            isGuest = viewModel.isGuest,
            currentUserId = viewModel.currentUserId,
            diplomaProfile = diplomaProfile,
            gamificationSummary = gamificationSummary,
            leaderboardState = leaderboardState,
            myEntry = myLeaderboardEntry,
            cheeredUserIds = cheeredUserIds,
            actionLoading = actionLoading,
            onBack = { showLeaderboardScreen = false },
            onGoToDiploma = {
                showLeaderboardScreen = false
                selectedTab = 2
            },
            onJoinOrUpdate = viewModel::joinOrUpdateLeaderboard,
            onToggleCheer = viewModel::togglePeerCheer
        )
        return
    }

    // Sub-screen: Level Page (Lessons & Practical Project for Selected Level Cabin)
    activeLevel?.let { level ->
        val isFlutterActive = activeLevelTrack == DiplomaTrack.FLUTTER
        LevelDetailScreen(
            level = level,
            completedLessons = completedLessons,
            completedProjects = completedProjects,
            passedLevelQuizzes = passedLevelQuizzes,
            savedCodes = savedCodes,
            lessonsByLevel = if (isFlutterActive) FlutterCurriculum.lessonsByLevel else lessonsByLevel,
            levelProjects = if (isFlutterActive) FlutterCurriculum.levelProjects else DartCurriculum.levelProjects,
            levelQuizzes = if (isFlutterActive) FlutterCurriculum.levelQuizzes else levelQuizzes,
            track = activeLevelTrack,
            prerequisiteUnlocked = if (isFlutterActive) isFlutterDiplomaUnlocked else true,
            onBack = { activeLevel = null },
            onOpenLesson = { activeLesson = it },
            onOpenProjectSpec = { activeProjectSpec = it },
            onOpenLevelQuiz = {
                activeQuizQuestionId = null
                activeLevelQuiz = it
            }
        )
        return
    }

    val todayChallenge = remember(dailyChallenges) {
        DartAssessments.challengeForDay(challenges = dailyChallenges)
    }
    val isTodayChallengeSolved = todayChallenge.id in completedChallenges

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            RawajAppHeader(
                sectionSubtitle = when (selectedTab) {
                    0 -> "أكاديمية Dart & Flutter"
                    1 -> "لوحة المشاريع التطبيقية"
                    else -> "بوابة الدبلوم والشهادات"
                },
                doneLessonsCount = doneLessonsCount,
                totalLessonsCount = allLessonsCount,
                isGuest = viewModel.isGuest,
                diplomaProfile = diplomaProfile,
                gamificationSummary = gamificationSummary,
                isTodayChallengeSolved = isTodayChallengeSolved,
                themeMode = themeMode,
                reminderSettings = reminderSettings,
                dueFlashcardsCount = dueFlashcardsCount,
                studyNotesCount = studyNotes.size,
                readinessPercent = studyAnalyticsSummary.overallReadinessPercent,
                todayFocusMinutes = smartStudyPlan.todayFocusMinutes,
                dailyFocusTargetMinutes = smartStudyPlan.pace.dailyTargetMinutes,
                savedCodesCount = savedCodes.size,
                onOpenDailyChallenges = {
                    activeChallengeId = null
                    showDailyChallenges = true
                },
                onOpenLeaderboard = { showLeaderboardScreen = true },
                onOpenGlobalSearch = { showCurriculumSearch = true },
                onOpenAiTutor = {
                    aiTutorLessonContext = null
                    showAiTutorScreen = true
                },
                onOpenPortfolio = { showStudentPortfolio = true },
                onOpenDiplomaTab = { selectedTab = 2 },
                onOpenInterviewPrep = {
                    initialInterviewQuestionId = null
                    showInterviewPrepScreen = true
                },
                onOpenFlashcards = {
                    initialFlashcardId = null
                    showFlashcardsScreen = true
                },
                onOpenCheatSheet = {
                    initialCheatSheetId = null
                    showCheatSheetScreen = true
                },
                onOpenNotesAndAnalytics = {
                    initialNotesAnalyticsTab = 0
                    showNotesAnalyticsScreen = true
                },
                onOpenStudyPlanner = { showStudyPlannerScreen = true },
                onOpenDartSandbox = { showDartSandbox = true },
                onOpenAiChallenges = { showAiChallengesScreen = true },
                onOpenSavedCodes = { showSavedCodesScreen = true },
                onOpenBadgesGallery = { showBadgesSheet = true },
                onToggleTheme = {
                    val isCurrentlyLight = themeMode == AppThemeMode.LIGHT
                    onSelectThemeMode(if (isCurrentlyLight) AppThemeMode.DARK else AppThemeMode.LIGHT)
                },
                onOpenReminderSettings = { showReminderSettingsSheet = true },
                onOpenAdminPortal = onOpenAdminPortal
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { _, dragAmount ->
                            if (dragAmount < -24f) {
                                showMoreBottomSheet = true
                            }
                        }
                    }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f),
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .width(36.dp)
                            .height(4.dp)
                    ) {}
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        NavigationBarItem(
                            selected = selectedTab == 0 && !showMoreBottomSheet,
                            onClick = {
                                showMoreBottomSheet = false
                                selectedTab = 0
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == 0 && !showMoreBottomSheet) Icons.Filled.School else Icons.Outlined.School,
                                    contentDescription = "الأكاديمية"
                                )
                            },
                            label = { Text("الأكاديمية") },
                            modifier = Modifier.testTag("bottom_nav_academy")
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1 && !showMoreBottomSheet,
                            onClick = {
                                showMoreBottomSheet = false
                                selectedTab = 1
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == 1 && !showMoreBottomSheet) Icons.Filled.FolderSpecial else Icons.Outlined.FolderSpecial,
                                    contentDescription = "المشاريع"
                                )
                            },
                            label = { Text("المشاريع") },
                            modifier = Modifier.testTag("bottom_nav_projects")
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2 && !showMoreBottomSheet,
                            onClick = {
                                showMoreBottomSheet = false
                                selectedTab = 2
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == 2 && !showMoreBottomSheet) Icons.Filled.WorkspacePremium else Icons.Outlined.WorkspacePremium,
                                    contentDescription = "الدبلوم"
                                )
                            },
                            label = { Text("الدبلوم") },
                            modifier = Modifier.testTag("bottom_nav_diploma")
                        )
                        NavigationBarItem(
                            selected = showMoreBottomSheet,
                            onClick = { showMoreBottomSheet = true },
                            icon = {
                                Icon(
                                    imageVector = if (showMoreBottomSheet) Icons.Filled.MoreHoriz else Icons.Outlined.MoreHoriz,
                                    contentDescription = "المزيد"
                                )
                            },
                            label = { Text("المزيد") },
                            modifier = Modifier.testTag("bottom_nav_more")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> {
                    AcademyHomeScreen(
                        completedLessons = completedLessons,
                        completedProjects = completedProjects,
                        lessonsByLevel = lessonsByLevel,
                        isGuest = viewModel.isGuest,
                        diplomaProfile = diplomaProfile,
                        liveAnnouncements = liveAnnouncements,
                        gamificationSummary = gamificationSummary,
                        todayChallenge = todayChallenge,
                        isTodayChallengeSolved = isTodayChallengeSolved,
                        onOpenLevelPage = { level ->
                            viewModel.selectLevel(level)
                            activeLevelTrack = DiplomaTrack.DART
                            activeLevel = level
                        },
                        onOpenFlutterLevelPage = { level ->
                            activeLevelTrack = DiplomaTrack.FLUTTER
                            activeLevel = level
                        },
                        onOpenLesson = { activeLesson = it },
                        onOpenProjectSpec = { activeProjectSpec = it },
                        onOpenFlutterProjectSpec = { activeProjectSpec = it },
                        onLockedFeedback = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        },
                        onOpenDailyChallenges = {
                            activeChallengeId = null
                            showDailyChallenges = true
                        },
                        onOpenBadgesGallery = { showBadgesSheet = true },
                        savedCodes = savedCodes,
                        savedCodesCount = savedCodes.size,
                        onOpenSavedCodes = { showSavedCodesScreen = true },
                        onOpenSavedCode = openSavedCodeEntry,
                        onOpenDartSandbox = { showDartSandbox = true },
                        onOpenLeaderboard = { showLeaderboardScreen = true },
                        myLeaderboardRank = myLeaderboardRank,
                        weaknessProfile = weaknessProfile,
                        aiChallengesCount = aiChallenges.size,
                        reminderEnabled = reminderSettings.enabled,
                        onOpenAiChallenges = { showAiChallengesScreen = true },
                        onOpenReminderSettings = { showReminderSettingsSheet = true },
                        onOpenProjectsTab = { selectedTab = 1 },
                        onOpenDiplomaTab = { selectedTab = 2 }
                    )
                }
                1 -> ProjectsBoardScreen(
                    isGuest = viewModel.isGuest,
                    currentUserId = viewModel.currentUserId,
                    diplomaProfile = diplomaProfile,
                    myProjectsState = myProjectsState,
                    publicProjectsState = publicProjectsState,
                    likedProjectIds = likedProjectIds,
                    actionLoading = actionLoading,
                    prefillProjectSpec = prefillProjectForBoard,
                    prefillProjectCode = prefillProjectCodeForBoard,
                    onClearPrefill = {
                        prefillProjectForBoard = null
                        prefillProjectCodeForBoard = null
                    },
                    onSaveProject = { title, desc, levelId, projType, code, url, isPublic ->
                        viewModel.saveStudentProject(
                            title = title,
                            description = desc,
                            levelId = levelId,
                            projectType = projType,
                            codeSnippet = code,
                            repoUrl = url,
                            publishToPublic = isPublic,
                            targetProjectIdOverride = prefillProjectForBoard?.id
                        )
                    },
                    onDeleteProject = viewModel::deleteProject,
                    onToggleLike = viewModel::toggleProjectLike,
                    observeComments = viewModel::observeCommentsForProject,
                    onAddComment = viewModel::addProjectComment,
                    onDeleteComment = viewModel::deleteProjectComment,
                    onGoToDiploma = { selectedTab = 2 }
                )
                else -> DiplomaPortalScreen(
                    isGuest = viewModel.isGuest,
                    diplomaProfileState = diplomaProfileState,
                    completedLessonsCount = doneLessonsCount,
                    totalLessonsCount = allLessonsCount,
                    completedProjectsCount = dartCompletedProjectsCount,
                    isCurriculumCompleted = isCurriculumCompleted,
                    flutterCompletedLessonsCount = flutterDoneLessonsCount,
                    flutterTotalLessonsCount = flutterTotalLessonsCount,
                    flutterCompletedProjectsCount = flutterCompletedProjectsCount,
                    isFlutterUnlocked = isFlutterDiplomaUnlocked,
                    isFlutterDiplomaCompleted = isFlutterCurriculumCompleted,
                    gamificationSummary = gamificationSummary,
                    actionLoading = actionLoading,
                    themeMode = themeMode,
                    onSelectThemeMode = onSelectThemeMode,
                    reminderSettings = reminderSettings,
                    onUpdateReminderSettings = viewModel::updateReminderSettings,
                    onFeedbackMessage = { msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    },
                    onSubmitRegistration = viewModel::submitDiplomaRegistration,
                    onAuthError = { msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    },
                    onOpenBadgesGallery = { showBadgesSheet = true },
                    onOpenLeaderboard = { showLeaderboardScreen = true },
                    onOpenCertificate = { activeCertificateTrack = DiplomaTrack.DART },
                    onOpenFlutterCertificate = { activeCertificateTrack = DiplomaTrack.FLUTTER },
                    onOpenStudentIdCard = { showStudentIdCard = true },
                    onOpenPortfolio = { showStudentPortfolio = true },
                    onOpenAdminPortal = onOpenAdminPortal
                )
            }
        }
    }

    if (showMoreBottomSheet) {
        MoreMenuBottomSheet(
            gamificationSummary = gamificationSummary,
            weaknessProfile = weaknessProfile,
            aiChallengesCount = aiChallenges.size,
            savedCodesCount = savedCodes.size,
            masteredInterviewCount = interviewProgress.masteredQuestionIds.size,
            dueFlashcardsCount = dueFlashcardsCount,
            bookmarkedCheatSheetCount = bookmarkedCheatSheetIds.size,
            studyNotesCount = studyNotes.size,
            readinessPercent = studyAnalyticsSummary.overallReadinessPercent,
            todayFocusMinutes = smartStudyPlan.todayFocusMinutes,
            dailyFocusTargetMinutes = smartStudyPlan.pace.dailyTargetMinutes,
            myLeaderboardRank = myLeaderboardRank,
            reminderSettings = reminderSettings,
            onOpenInterviewPrep = {
                initialInterviewQuestionId = null
                showInterviewPrepScreen = true
            },
            onOpenFlashcards = {
                initialFlashcardId = null
                showFlashcardsScreen = true
            },
            onOpenCheatSheet = {
                initialCheatSheetId = null
                showCheatSheetScreen = true
            },
            onOpenNotesAndAnalytics = {
                initialNotesAnalyticsTab = 0
                showNotesAnalyticsScreen = true
            },
            onOpenStudyPlanner = { showStudyPlannerScreen = true },
            onOpenGlobalSearch = { showCurriculumSearch = true },
            onOpenAiTutor = {
                aiTutorLessonContext = null
                showAiTutorScreen = true
            },
            onOpenPortfolio = { showStudentPortfolio = true },
            onOpenAiChallenges = { showAiChallengesScreen = true },
            onOpenDailyChallenges = {
                activeChallengeId = null
                showDailyChallenges = true
            },
            onOpenDartSandbox = { showDartSandbox = true },
            onOpenSavedCodes = { showSavedCodesScreen = true },
            onOpenLeaderboard = { showLeaderboardScreen = true },
            onOpenBadgesGallery = { showBadgesSheet = true },
            onOpenReminderSettings = { showReminderSettingsSheet = true },
            onOpenAdminPortal = onOpenAdminPortal,
            onDismiss = { showMoreBottomSheet = false }
        )
    }

    if (showBadgesSheet) {
        BadgesGallerySheet(
            summary = gamificationSummary,
            onDismiss = { showBadgesSheet = false }
        )
    }

    if (showReminderSettingsSheet) {
        DailyReminderSettingsSheet(
            settings = reminderSettings,
            gamificationSummary = gamificationSummary,
            onUpdateSettings = viewModel::updateReminderSettings,
            onFeedbackMessage = { msg ->
                scope.launch { snackbarHostState.showSnackbar(msg) }
            },
            onDismiss = { showReminderSettingsSheet = false }
        )
    }
}
