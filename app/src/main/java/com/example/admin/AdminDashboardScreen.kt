package com.example.admin

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.LevelId
import com.example.data.firebase.AdminRepository
import com.example.data.firebase.GoogleSignInButton
import com.example.data.firebase.signOutFromApp
import com.example.data.model.AcademyAnnouncement
import com.example.data.model.ApprovalStatus
import com.example.data.model.DiplomaStudent
import com.example.data.model.ProjectReviewStatus
import com.example.data.model.StudentProject
import com.example.data.model.SupportTicketStatus
import com.example.data.model.UiState
import com.example.data.model.WorkshopStatus
import com.example.data.registration.RegistrationEngine
import com.example.ui.components.ApprovalStatusBadge
import com.example.ui.components.DartCodeLab
import com.example.ui.components.ProjectReviewBadge
import com.example.ui.theme.AdminAccent
import com.example.ui.theme.AdminPrimary
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajErrorContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajSuccess
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUnauthenticatedScreen(
    onExitAdmin: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("لوحة الإدارة المستقلة") },
                navigationIcon = {
                    IconButton(onClick = onExitAdmin) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "العودة")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AdminPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.widthIn(max = 520.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = AdminPrimary.copy(alpha = 0.12f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = AdminPrimary,
                            modifier = Modifier
                                .padding(14.dp)
                                .size(38.dp)
                        )
                    }
                    Text(
                        text = "تسجيل دخول إدارة Rawaj Dart",
                        style = MaterialTheme.typography.headlineSmall,
                        color = AdminPrimary
                    )
                    Text(
                        text = "هذه البوابة مستقلة تماماً عن تطبيق الطلاب وتتيح للإدارة المعتمدة مراجعة طلبات الدبلوم وتفعيل الحسابات ومراقبة مشاريع الطلاب.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    GoogleSignInButton(
                        label = "دخول الإدارة بحساب Google",
                        onAuthSuccess = {},
                        onAuthError = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AdminViewModel,
    currentUserEmail: String?,
    onExitAdmin: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val accessState by viewModel.accessState.collectAsStateWithLifecycle()
    val studentsState by viewModel.studentsState.collectAsStateWithLifecycle()
    val projectsState by viewModel.projectsState.collectAsStateWithLifecycle()
    val announcementsState by viewModel.announcementsState.collectAsStateWithLifecycle()
    val lessonsState by viewModel.lessonsState.collectAsStateWithLifecycle()
    val dailyChallengesState by viewModel.dailyChallengesState.collectAsStateWithLifecycle()
    val quizQuestionsState by viewModel.quizQuestionsState.collectAsStateWithLifecycle()
    val supportTicketsState by viewModel.supportTicketsState.collectAsStateWithLifecycle()
    val workshopsState by viewModel.workshopsState.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val actionLoading by viewModel.actionLoading.collectAsStateWithLifecycle()

    LaunchedEffect(currentUserEmail) {
        viewModel.verifyAccess(currentUserEmail)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionMessage) {
        actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var studentFilter by remember { mutableStateOf("pending") }
    var studentSpecializationFilter by remember { mutableStateOf("all") }
    var studentSearch by remember { mutableStateOf("") }
    var projectSearch by remember { mutableStateOf("") }
    var projectReviewFilter by remember { mutableStateOf("all") }
    var lessonSearch by remember { mutableStateOf("") }
    var lessonLevelFilter by remember { mutableStateOf("all") }
    var assessmentSubTab by remember { mutableIntStateOf(0) }
    var assessmentSearch by remember { mutableStateOf("") }
    var assessmentLevelFilter by remember { mutableStateOf("all") }
    var studentNoteDialogTarget by remember { mutableStateOf<Pair<DiplomaStudent, ApprovalStatus>?>(null) }
    var inspectCodesTarget by remember { mutableStateOf<DiplomaStudent?>(null) }
    var projectReviewTarget by remember { mutableStateOf<StudentProject?>(null) }
    var showAnnouncementDialog by remember { mutableStateOf(false) }
    var editingAnnouncement by remember { mutableStateOf<AcademyAnnouncement?>(null) }
    var showLessonDialog by remember { mutableStateOf(false) }
    var lessonVideoMode by remember { mutableStateOf(false) }
    var editingLessonItem by remember { mutableStateOf<AdminLessonItem?>(null) }
    var lessonDefaultLevel by remember { mutableStateOf(LevelId.BEGINNER) }
    var lessonSuggestedOrder by remember { mutableIntStateOf(1) }
    var deleteConfirmLessonTarget by remember { mutableStateOf<AdminLessonItem?>(null) }
    var showChallengeDialog by remember { mutableStateOf(false) }
    var editingChallengeItem by remember { mutableStateOf<AdminChallengeItem?>(null) }
    var challengeDefaultLevel by remember { mutableStateOf(LevelId.BEGINNER) }
    var deleteConfirmChallengeTarget by remember { mutableStateOf<AdminChallengeItem?>(null) }
    var showQuizQuestionDialog by remember { mutableStateOf(false) }
    var editingQuizQuestionItem by remember { mutableStateOf<AdminQuizQuestionItem?>(null) }
    var quizDefaultLevel by remember { mutableStateOf(LevelId.BEGINNER) }
    var quizSuggestedOrder by remember { mutableIntStateOf(1) }
    var deleteConfirmQuizTarget by remember { mutableStateOf<AdminQuizQuestionItem?>(null) }
    var exportDialogInitialScope by remember { mutableStateOf<RosterExportScope?>(null) }
    var pendingSaveCsvContent by remember { mutableStateOf<String?>(null) }
    var showStudentQrVerifier by remember { mutableStateOf(false) }
    var showSupportCenter by remember { mutableStateOf(false) }
    var showWorkshopsCenter by remember { mutableStateOf(false) }
    var showAnalyticsScreen by remember { mutableStateOf(false) }

    val openSupportCount = remember(supportTicketsState) {
        (supportTicketsState as? UiState.Success)?.data
            ?.count { it.statusEnum == SupportTicketStatus.OPEN } ?: 0
    }
    val activeWorkshopsCount = remember(workshopsState) {
        (workshopsState as? UiState.Success)?.data
            ?.count { it.active && it.statusEnum != WorkshopStatus.COMPLETED } ?: 0
    }
    val analyticsReport = remember(
        studentsState,
        projectsState,
        supportTicketsState,
        workshopsState,
        lessonsState,
        announcementsState,
        dailyChallengesState,
        quizQuestionsState
    ) {
        val studentsList = (studentsState as? UiState.Success)?.data.orEmpty()
        val projectsList = (projectsState as? UiState.Success)?.data.orEmpty()
        val ticketsList = (supportTicketsState as? UiState.Success)?.data.orEmpty()
        val workshopsList = (workshopsState as? UiState.Success)?.data.orEmpty()
        val lessonsList = (lessonsState as? UiState.Success)?.data.orEmpty()
        val announcementsList = (announcementsState as? UiState.Success)?.data.orEmpty()
        val challengesList = (dailyChallengesState as? UiState.Success)?.data.orEmpty()
        val quizList = (quizQuestionsState as? UiState.Success)?.data.orEmpty()
        AdminAnalyticsEngine.compute(
            students = studentsList,
            projects = projectsList,
            tickets = ticketsList,
            workshops = workshopsList,
            totalLessonsCount = lessonsList.size,
            activeAnnouncementsCount = announcementsList.count { it.active },
            totalAssessmentsCount = challengesList.size + quizList.size
        )
    }

    if (showAnalyticsScreen && accessState is AdminAccessState.Authorized) {
        AdminAnalyticsScreen(
            report = analyticsReport,
            onBack = { showAnalyticsScreen = false }
        )
        return
    }

    if (showWorkshopsCenter && accessState is AdminAccessState.Authorized) {
        AdminWorkshopsScreen(
            workshopsState = workshopsState,
            actionLoading = actionLoading,
            observeRegistrations = viewModel::observeWorkshopRegistrations,
            onSaveWorkshop = viewModel::saveWorkshop,
            onToggleActive = viewModel::toggleWorkshopActive,
            onDeleteWorkshop = viewModel::deleteWorkshop,
            onBack = { showWorkshopsCenter = false }
        )
        return
    }

    if (showSupportCenter && accessState is AdminAccessState.Authorized) {
        AdminSupportScreen(
            ticketsState = supportTicketsState,
            actionLoading = actionLoading,
            onReplyTicket = viewModel::replyToSupportTicket,
            onDeleteTicket = viewModel::deleteSupportTicket,
            onBack = { showSupportCenter = false }
        )
        return
    }

    val clipboardManager = LocalClipboardManager.current
    val createCsvDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        val content = pendingSaveCsvContent
        pendingSaveCsvContent = null
        if (uri != null && content != null) {
            val saved = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(content.toByteArray(Charsets.UTF_8))
                } ?: error("تعذر فتح ملف الحفظ")
            }
            scope.launch {
                if (saved.isSuccess) {
                    snackbarHostState.showSnackbar("تم حفظ ملف CSV بنجاح وجاهز للفتح في Excel أو Google Sheets")
                } else {
                    snackbarHostState.showSnackbar("تعذر حفظ ملف CSV: ${saved.exceptionOrNull()?.localizedMessage ?: ""}")
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useAdminRail = maxWidth >= 840.dp
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "إدارة Rawaj Dart المستقلة",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = currentUserEmail ?: "جلسة إدارة",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onExitAdmin,
                        modifier = Modifier.testTag("admin_exit_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "العودة للتطبيق")
                    }
                },
                actions = {
                    if (accessState is AdminAccessState.Authorized) {
                        IconButton(
                            onClick = { showAnalyticsScreen = true },
                            modifier = Modifier.testTag("admin_open_analytics_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = "التحليلات التنفيذية وتقرير PDF",
                                tint = Color.White,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                        IconButton(
                            onClick = { showWorkshopsCenter = true },
                            modifier = Modifier.testTag("admin_open_workshops_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "إدارة الورش المباشرة",
                                tint = Color.White,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                        IconButton(
                            onClick = { showSupportCenter = true },
                            modifier = Modifier.testTag("admin_open_support_button")
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = Icons.Default.SupportAgent,
                                    contentDescription = if (openSupportCount > 0) "تذاكر الدعم ($openSupportCount مفتوحة)" else "تذاكر الدعم الأكاديمي",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                if (openSupportCount > 0) {
                                    Surface(
                                        shape = CircleShape,
                                        color = RawajGold
                                    ) {
                                        Text(
                                            text = if (openSupportCount > 9) "9+" else "$openSupportCount",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AdminPrimary,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    IconButton(onClick = { signOutFromApp(credentialManager, scope) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "خروج الإدارة",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AdminPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            if (accessState is AdminAccessState.Authorized && !useAdminRail) {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Groups, contentDescription = "الطلاب") },
                        label = { Text("الطلاب", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("admin_tab_students")
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.FolderCopy, contentDescription = "المشاريع") },
                        label = { Text("المشاريع", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("admin_tab_projects")
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.MenuBook, contentDescription = "الدروس") },
                        label = { Text("الدروس", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("admin_tab_lessons")
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Default.Quiz, contentDescription = "التقييمات") },
                        label = { Text("التقييمات", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("admin_tab_assessments")
                    )
                    NavigationBarItem(
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                        icon = { Icon(Icons.Default.Campaign, contentDescription = "الإعلانات") },
                        label = { Text("الإعلانات", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("admin_tab_announcements")
                    )
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (accessState is AdminAccessState.Authorized && useAdminRail) {
                NavigationRail(containerColor = Color.White) {
                    NavigationRailItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Groups, contentDescription = "الطلاب") },
                        label = { Text("الطلاب") }
                    )
                    NavigationRailItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.FolderCopy, contentDescription = "المشاريع") },
                        label = { Text("المشاريع") }
                    )
                    NavigationRailItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.MenuBook, contentDescription = "الدروس") },
                        label = { Text("الدروس") }
                    )
                    NavigationRailItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Default.Quiz, contentDescription = "التقييمات") },
                        label = { Text("التقييمات") }
                    )
                    NavigationRailItem(
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                        icon = { Icon(Icons.Default.Campaign, contentDescription = "الإعلانات") },
                        label = { Text("الإعلانات") }
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
            when (val access = accessState) {
                AdminAccessState.Checking -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is AdminAccessState.Denied -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                    Card(
                        modifier = Modifier
                            .padding(20.dp)
                            .widthIn(max = 520.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = RawajError,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "الحساب غير مخوّل بصلاحيات الإدارة",
                                style = MaterialTheme.typography.titleLarge,
                                color = RawajError
                            )
                            Text(
                                text = "البريد الحالي (${access.email ?: "غير معروف"}) لا يملك صلاحية الإدارة. سجل الدخول بحساب الإدارة المعتمد (${AdminRepository.BOOTSTRAPPED_ADMIN_EMAIL}) أو أضف معرف UID التالي إلى مجموعة admins:",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = access.uid,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(onClick = { signOutFromApp(credentialManager, scope) }) {
                                    Text("تبديل الحساب")
                                }
                                Button(onClick = onExitAdmin) {
                                    Text("العودة للتطبيق")
                                }
                            }
                        }
                    }
                    }
                }
                AdminAccessState.Authorized -> {
                    val students = (studentsState as? UiState.Success)?.data.orEmpty()
                    val projects = (projectsState as? UiState.Success)?.data.orEmpty()
                    val announcements = (announcementsState as? UiState.Success)?.data.orEmpty()
                    val lessons = (lessonsState as? UiState.Success)?.data.orEmpty()
                    val challenges = (dailyChallengesState as? UiState.Success)?.data.orEmpty()
                    val quizQuestions = (quizQuestionsState as? UiState.Success)?.data.orEmpty()

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // KPI Metrics Row
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AdminKpiCard(
                                    label = "بانتظار الموافقة",
                                    value = students.count { it.statusEnum == ApprovalStatus.PENDING }.toString(),
                                    accent = RawajGold,
                                    modifier = Modifier.weight(1f)
                                )
                                AdminKpiCard(
                                    label = "الطلاب المفعلون",
                                    value = students.count { it.statusEnum == ApprovalStatus.APPROVED }.toString(),
                                    accent = AdminAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                AdminKpiCard(
                                    label = "المشاريع",
                                    value = projects.size.toString(),
                                    accent = AdminPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                AdminKpiCard(
                                    label = when (selectedTab) {
                                        2 -> "دروس المنهج"
                                        3 -> "مهام التقييم"
                                        else -> "إعلانات نشطة"
                                    },
                                    value = when (selectedTab) {
                                        2 -> lessons.size.toString()
                                        3 -> (challenges.size + quizQuestions.size).toString()
                                        else -> announcements.count { it.active }.toString()
                                    },
                                    accent = RawajSuccess,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Support Center Quick Banner Card
                        item {
                            Card(
                                onClick = { showSupportCenter = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_support_banner_card"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (openSupportCount > 0) RawajGold else AdminPrimary.copy(alpha = 0.22f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (openSupportCount > 0) RawajGold.copy(alpha = 0.16f) else AdminPrimary.copy(alpha = 0.12f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SupportAgent,
                                            contentDescription = null,
                                            tint = if (openSupportCount > 0) RawajGold else AdminPrimary,
                                            modifier = Modifier
                                                .padding(10.dp)
                                                .size(22.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "مركز الدعم وتذاكر الطلاب",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = AdminPrimary
                                        )
                                        Text(
                                            text = if (openSupportCount > 0) {
                                                "لديك $openSupportCount تذكرة مفتوحة بانتظار رد الإدارة"
                                            } else {
                                                "استعرض جميع استفسارات الطلاب والردود الرسمية"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (openSupportCount > 0) RawajGold else AdminAccent.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = if (openSupportCount > 0) "$openSupportCount جديدة" else "فتح",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (openSupportCount > 0) Color.White else AdminAccent,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Live Workshops Quick Banner Card
                        item {
                            Card(
                                onClick = { showWorkshopsCenter = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_workshops_banner_card"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, AdminAccent.copy(alpha = 0.28f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = AdminAccent.copy(alpha = 0.14f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CalendarMonth,
                                            contentDescription = null,
                                            tint = AdminAccent,
                                            modifier = Modifier
                                                .padding(10.dp)
                                                .size(22.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "إدارة الورش المباشرة والفعاليات",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = AdminPrimary
                                        )
                                        Text(
                                            text = if (activeWorkshopsCount > 0) {
                                                "$activeWorkshopsCount ورشة نشطة (قادمة أو مباشرة) • إدارة الحجوزات"
                                            } else {
                                                "أنشئ ورشاً مباشرة للطلاب وتابع قائمة المسجلين"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = AdminAccent.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = "إدارة",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AdminAccent,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Executive Analytics & PDF Report Quick Banner Card
                        item {
                            Card(
                                onClick = { showAnalyticsScreen = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_analytics_banner_card"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, AdminPrimary.copy(alpha = 0.28f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = AdminPrimary.copy(alpha = 0.12f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Analytics,
                                            contentDescription = null,
                                            tint = AdminPrimary,
                                            modifier = Modifier
                                                .padding(10.dp)
                                                .size(22.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "تحليلات الأكاديمية والتقرير التنفيذي PDF",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = AdminPrimary
                                        )
                                        Text(
                                            text = "مؤشر صحة الأكاديمية ${analyticsReport.academyHealthScore}% • تصدير تقرير PDF رسمي",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = AdminPrimary.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = "${analyticsReport.academyHealthScore}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AdminPrimary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (selectedTab == 0) {
                            item {
                                val rosterSummary = remember(students) {
                                    StudentRosterExporter.computeAnalytics(students)
                                }
                                AdminSpecializationAnalyticsCard(
                                    summary = rosterSummary,
                                    onQuickExportSpecialization = { specName ->
                                        val specScope = RosterExportScope.BySpecialization(specName)
                                        val rows = StudentRosterExporter.filterForExport(
                                            allStudents = students,
                                            scope = specScope,
                                            currentFiltered = students
                                        )
                                        if (rows.isEmpty()) {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("لا توجد سجلات في هذا التخصص للتصدير")
                                            }
                                        } else {
                                            val csv = StudentRosterExporter.generateCsv(rows)
                                            val fileName = StudentRosterExporter.buildExportFileName(specScope)
                                            StudentRosterExporter.shareCsvViaFileProvider(
                                                context = context,
                                                csvContent = csv,
                                                fileName = fileName,
                                                chooserTitle = "مشاركة كشف $specName"
                                            ).onFailure { err ->
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("تعذر مشاركة الملف: ${err.localizedMessage ?: ""}")
                                                }
                                            }
                                        }
                                    },
                                    onOpenExportDialog = {
                                        exportDialogInitialScope = if (studentSpecializationFilter != "all") {
                                            RosterExportScope.BySpecialization(studentSpecializationFilter)
                                        } else {
                                            RosterExportScope.AllAccepted
                                        }
                                    },
                                    onCopySummaryReport = {
                                        val report = StudentRosterExporter.buildShareableAnalyticsSummary(rosterSummary)
                                        clipboardManager.setText(AnnotatedString(report))
                                        scope.launch {
                                            snackbarHostState.showSnackbar("تم نسخ التقرير الإحصائي للتخصصات بنجاح")
                                        }
                                    },
                                    onOpenQrVerifier = { showStudentQrVerifier = true }
                                )
                            }

                            item {
                                OutlinedTextField(
                                    value = studentSearch,
                                    onValueChange = { studentSearch = it },
                                    placeholder = { Text("ابحث بالاسم أو @المستخدم أو البريد أو الواتس...") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    trailingIcon = {
                                        if (studentSearch.isNotBlank()) {
                                            IconButton(
                                                onClick = { studentSearch = "" },
                                                modifier = Modifier.testTag("clear_admin_students_search")
                                            ) {
                                                Icon(Icons.Default.Clear, contentDescription = "مسح البحث")
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_students_search")
                                )
                            }

                            item {
                                val duplicateCount = students.count { it.statusEnum == ApprovalStatus.DUPLICATE }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val opts = listOf(
                                        "pending" to "قيد المراجعة",
                                        "approved" to "المفعلون",
                                        "duplicate" to if (duplicateCount > 0) "مكرر ($duplicateCount)" else "مكرر",
                                        "rejected" to "المرفوضون",
                                        "all" to "الكل"
                                    )
                                    items(opts) { (key, label) ->
                                        FilterChip(
                                            selected = studentFilter == key,
                                            onClick = { studentFilter = key },
                                            label = { Text(label) },
                                            modifier = Modifier.testTag("admin_student_filter_$key")
                                        )
                                    }
                                }
                            }

                            // Automatic Sorting Tabs by Specialization (mirrors auto-created specialization tabs)
                            item {
                                val specGroups = remember(students) {
                                    students
                                        .filter { it.statusEnum != ApprovalStatus.DUPLICATE && it.specialization.isNotBlank() }
                                        .groupBy { it.specialization.trim() }
                                        .entries
                                        .sortedByDescending { it.value.size }
                                }
                                if (specGroups.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.School,
                                                contentDescription = null,
                                                tint = AdminPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "الفرز التلقائي حسب التخصص (${specGroups.size})",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = AdminPrimary
                                            )
                                        }
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            item {
                                                FilterChip(
                                                    selected = studentSpecializationFilter == "all",
                                                    onClick = { studentSpecializationFilter = "all" },
                                                    label = { Text("كل التخصصات") },
                                                    modifier = Modifier.testTag("admin_spec_filter_all")
                                                )
                                            }
                                            items(specGroups) { (specName, groupStudents) ->
                                                FilterChip(
                                                    selected = studentSpecializationFilter == specName,
                                                    onClick = { studentSpecializationFilter = specName },
                                                    label = { Text("$specName (${groupStudents.size})") },
                                                    modifier = Modifier.testTag("admin_spec_filter_$specName")
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            when (val st = studentsState) {
                                UiState.Loading -> item {
                                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator()
                                    }
                                }
                                is UiState.Error -> item {
                                    Text(st.message, color = RawajError)
                                }
                                is UiState.Success -> {
                                    val q = studentSearch.trim().lowercase()
                                    val filtered = st.data.filter { student ->
                                        val matchesStatus = studentFilter == "all" || student.approvalStatus == studentFilter
                                        val matchesSpec = studentSpecializationFilter == "all" ||
                                            student.specialization.trim().equals(studentSpecializationFilter, ignoreCase = true)
                                        val matchesQuery = q.isBlank() ||
                                            student.fullName.lowercase().contains(q) ||
                                            student.fullNameEn.lowercase().contains(q) ||
                                            student.specialization.lowercase().contains(q) ||
                                            student.username.lowercase().contains(q) ||
                                            student.email.lowercase().contains(q) ||
                                            student.whatsapp.lowercase().contains(q) ||
                                            student.telegram.lowercase().contains(q)
                                        matchesStatus && matchesSpec && matchesQuery
                                    }
                                    if (filtered.isEmpty()) {
                                        item {
                                            Card(shape = RoundedCornerShape(16.dp)) {
                                                Text(
                                                    text = if (q.isNotBlank()) {
                                                        "لا توجد نتائج مطابقة للبحث في الطلاب."
                                                    } else {
                                                        "لا توجد طلبات طلاب في هذا التصنيف حالياً."
                                                    },
                                                    modifier = Modifier.padding(20.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        items(filtered, key = { it.id }) { student ->
                                            AdminStudentCard(
                                                student = student,
                                                onInspectCodes = { inspectCodesTarget = student },
                                                onSendConfirmationEmail = {
                                                    val specLabel = student.specialization.ifBlank { "دبلوم Rawaj Dart" }
                                                    val subject = RegistrationEngine.buildConfirmationEmailSubject()
                                                    val body = RegistrationEngine.buildConfirmationEmailPlainBody(
                                                        fullName = student.fullName,
                                                        specialization = specLabel,
                                                        uniqueUsername = student.username
                                                    )
                                                    val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                                        data = Uri.parse(
                                                            "mailto:${Uri.encode(student.email)}?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}"
                                                        )
                                                    }
                                                    runCatching {
                                                        context.startActivity(mailIntent)
                                                    }.onFailure {
                                                        scope.launch {
                                                            snackbarHostState.showSnackbar("لا يوجد تطبيق بريد إلكتروني متاح على الجهاز")
                                                        }
                                                    }
                                                },
                                                onApprove = {
                                                    studentNoteDialogTarget = student to ApprovalStatus.APPROVED
                                                },
                                                onReject = {
                                                    studentNoteDialogTarget = student to ApprovalStatus.REJECTED
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (selectedTab == 1) {
                            item {
                                OutlinedTextField(
                                    value = projectSearch,
                                    onValueChange = { projectSearch = it },
                                    placeholder = { Text("ابحث بعنوان المشروع أو @الطالب أو المستوى...") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    trailingIcon = {
                                        if (projectSearch.isNotBlank()) {
                                            IconButton(
                                                onClick = { projectSearch = "" },
                                                modifier = Modifier.testTag("clear_admin_projects_search")
                                            ) {
                                                Icon(Icons.Default.Clear, contentDescription = "مسح البحث")
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_projects_search")
                                )
                            }

                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val reviewOpts = listOf(
                                        "all" to "الكل",
                                        ProjectReviewStatus.SUBMITTED.raw to ProjectReviewStatus.SUBMITTED.labelAr,
                                        ProjectReviewStatus.FEATURED.raw to ProjectReviewStatus.FEATURED.labelAr,
                                        ProjectReviewStatus.NEEDS_REVISION.raw to ProjectReviewStatus.NEEDS_REVISION.labelAr
                                    )
                                    items(reviewOpts) { (key, label) ->
                                        FilterChip(
                                            selected = projectReviewFilter == key,
                                            onClick = { projectReviewFilter = key },
                                            label = { Text(label) },
                                            modifier = Modifier.testTag("admin_project_filter_$key")
                                        )
                                    }
                                }
                            }

                            when (val pt = projectsState) {
                                UiState.Loading -> item {
                                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator()
                                    }
                                }
                                is UiState.Error -> item {
                                    Text(pt.message, color = RawajError)
                                }
                                is UiState.Success -> {
                                    val q = projectSearch.trim().lowercase()
                                    val filteredProjects = pt.data.filter { proj ->
                                        val matchesFilter = projectReviewFilter == "all" || proj.reviewStatus == projectReviewFilter
                                        val matchesQuery = q.isBlank() ||
                                            proj.title.lowercase().contains(q) ||
                                            proj.description.lowercase().contains(q) ||
                                            proj.authorUsername.lowercase().contains(q) ||
                                            proj.levelId.lowercase().contains(q)
                                        matchesFilter && matchesQuery
                                    }
                                    if (filteredProjects.isEmpty()) {
                                        item {
                                            Card(shape = RoundedCornerShape(16.dp)) {
                                                Text(
                                                    text = if (q.isNotBlank() || projectReviewFilter != "all") {
                                                        "لا توجد مشاريع مطابقة للتصفية الحالية."
                                                    } else {
                                                        "لا توجد مشاريع مرفوعة من الطلاب حتى الآن."
                                                    },
                                                    modifier = Modifier.padding(20.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        items(filteredProjects, key = { it.id }) { proj ->
                                            AdminProjectCard(
                                                project = proj,
                                                onReview = { projectReviewTarget = proj }
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (selectedTab == 2) {
                            adminLessonsTabItems(
                                lessonsState = lessonsState,
                                lessonSearch = lessonSearch,
                                levelFilter = lessonLevelFilter,
                                actionLoading = actionLoading,
                                onSearchChange = { lessonSearch = it },
                                onLevelFilterChange = { lessonLevelFilter = it },
                                onCreateNew = { defaultLvl, nextOrd ->
                                    editingLessonItem = null
                                    lessonVideoMode = false
                                    lessonDefaultLevel = defaultLvl
                                    lessonSuggestedOrder = nextOrd
                                    showLessonDialog = true
                                },
                                onCreateNewVideo = { defaultLvl, nextOrd ->
                                    editingLessonItem = null
                                    lessonVideoMode = true
                                    lessonDefaultLevel = defaultLvl
                                    lessonSuggestedOrder = nextOrd
                                    showLessonDialog = true
                                },
                                onEdit = { item ->
                                    editingLessonItem = item
                                    lessonVideoMode = false
                                    lessonDefaultLevel = item.lesson.levelId
                                    lessonSuggestedOrder = item.lesson.orderInLevel
                                    showLessonDialog = true
                                },
                                onToggleCustomActive = viewModel::toggleCustomLessonActive,
                                onRequestDeleteOrRevert = { item ->
                                    deleteConfirmLessonTarget = item
                                }
                            )
                        } else if (selectedTab == 3) {
                            adminAssessmentsTabItems(
                                challengesState = dailyChallengesState,
                                quizQuestionsState = quizQuestionsState,
                                assessmentSubTab = assessmentSubTab,
                                searchQuery = assessmentSearch,
                                levelFilter = assessmentLevelFilter,
                                actionLoading = actionLoading,
                                onSubTabChange = { assessmentSubTab = it },
                                onSearchChange = { assessmentSearch = it },
                                onLevelFilterChange = { assessmentLevelFilter = it },
                                onCreateChallenge = { defaultLvl ->
                                    editingChallengeItem = null
                                    challengeDefaultLevel = defaultLvl
                                    showChallengeDialog = true
                                },
                                onEditChallenge = { item ->
                                    editingChallengeItem = item
                                    challengeDefaultLevel = item.challenge.levelId
                                    showChallengeDialog = true
                                },
                                onToggleChallengeActive = viewModel::toggleCustomChallengeActive,
                                onRequestDeleteOrRevertChallenge = { item ->
                                    deleteConfirmChallengeTarget = item
                                },
                                onCreateQuizQuestion = { defaultLvl, nextOrd ->
                                    editingQuizQuestionItem = null
                                    quizDefaultLevel = defaultLvl
                                    quizSuggestedOrder = nextOrd
                                    showQuizQuestionDialog = true
                                },
                                onEditQuizQuestion = { item ->
                                    editingQuizQuestionItem = item
                                    quizDefaultLevel = item.levelId
                                    quizSuggestedOrder = item.orderInLevel
                                    showQuizQuestionDialog = true
                                },
                                onToggleQuizQuestionActive = viewModel::toggleCustomQuizQuestionActive,
                                onRequestDeleteOrRevertQuizQuestion = { item ->
                                    deleteConfirmQuizTarget = item
                                }
                            )
                        } else {
                            adminAnnouncementsTabItems(
                                announcementsState = announcementsState,
                                actionLoading = actionLoading,
                                onCreateNew = {
                                    editingAnnouncement = null
                                    showAnnouncementDialog = true
                                },
                                onEdit = { item ->
                                    editingAnnouncement = item
                                    showAnnouncementDialog = true
                                },
                                onToggleActive = viewModel::toggleAnnouncementActive,
                                onDelete = { item -> viewModel.deleteAnnouncement(item.id) }
                            )
                        }
                    }
                }
            }
            }
        }
    }
    }

    studentNoteDialogTarget?.let { (student, targetStatus) ->
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { studentNoteDialogTarget = null },
            title = {
                Text(
                    text = if (targetStatus == ApprovalStatus.APPROVED) {
                        "تفعيل حساب ${student.fullName}"
                    } else {
                        "رفض طلب ${student.fullName}"
                    }
                )
            },
            text = {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("ملاحظة للطالب (اختياري)") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.approveOrRejectStudent(student.userId, targetStatus, note)
                        studentNoteDialogTarget = null
                    },
                    enabled = !actionLoading
                ) {
                    Text(if (targetStatus == ApprovalStatus.APPROVED) "تأكيد التفعيل" else "تأكيد الرفض")
                }
            },
            dismissButton = {
                TextButton(onClick = { studentNoteDialogTarget = null }) {
                    Text("إلغاء")
                }
            }
        )
    }

    inspectCodesTarget?.let { targetStudent ->
        AdminStudentCodeSheet(
            student = targetStudent,
            observeSubmissions = viewModel::observeStudentCodeSubmissions,
            isLoading = actionLoading,
            onSaveFeedback = { entryId, note ->
                viewModel.saveStudentCodeFeedback(targetStudent.userId, entryId, note)
            },
            onDismiss = { inspectCodesTarget = null }
        )
    }

    projectReviewTarget?.let { proj ->
        AdminProjectModerationDialog(
            project = proj,
            isLoading = actionLoading,
            onDismiss = { projectReviewTarget = null },
            onSaveReview = { status, vis, feedback ->
                viewModel.moderateProject(proj.id, status, vis, feedback)
                projectReviewTarget = null
            }
        )
    }

    if (showAnnouncementDialog) {
        AdminAnnouncementEditorDialog(
            existing = editingAnnouncement,
            isLoading = actionLoading,
            onDismiss = {
                showAnnouncementDialog = false
                editingAnnouncement = null
            },
            onSave = { editingId, tag, title, subtitle, ctaLabel, actionType, active, priority ->
                viewModel.saveAnnouncement(
                    editingId = editingId,
                    tag = tag,
                    title = title,
                    subtitle = subtitle,
                    ctaLabel = ctaLabel,
                    actionType = actionType,
                    active = active,
                    priority = priority
                )
                showAnnouncementDialog = false
                editingAnnouncement = null
            }
        )
    }

    if (showLessonDialog) {
        AdminLessonEditorDialog(
            editingItem = editingLessonItem,
            defaultLevelId = lessonDefaultLevel,
            suggestedOrder = lessonSuggestedOrder,
            initialVideoMode = lessonVideoMode,
            isLoading = actionLoading,
            onDismiss = {
                showLessonDialog = false
                lessonVideoMode = false
                editingLessonItem = null
            },
            onSave = { item, lvl, ord, title, sub, dur, concept, sections, code, out, q, opts, correctIdx, expl, active, videoUrl ->
                viewModel.saveLesson(
                    editingItem = item,
                    levelId = lvl,
                    orderInLevel = ord,
                    title = title,
                    subtitle = sub,
                    durationMinutes = dur,
                    coreConcept = concept,
                    deepDiveSections = sections,
                    codeExample = code,
                    expectedOutput = out,
                    quizQuestion = q,
                    quizOptions = opts,
                    quizCorrectIndex = correctIdx,
                    quizExplanationAr = expl,
                    active = active,
                    videoUrl = videoUrl
                )
                showLessonDialog = false
                lessonVideoMode = false
                editingLessonItem = null
            }
        )
    }

    deleteConfirmLessonTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteConfirmLessonTarget = null },
            title = {
                Text(if (target.isBuiltin) "استعادة النسخة الأصلية" else "حذف الدرس المضاف")
            },
            text = {
                Text(
                    if (target.isBuiltin) {
                        "سيتم حذف التعديلات السحابية على درس \"${target.lesson.title}\" واستعادة محتواه الأصلي في المنهج."
                    } else {
                        "هل أنت متأكد من حذف درس \"${target.lesson.title}\" نهائياً من المنهج؟"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteOrRevertLesson(target)
                        deleteConfirmLessonTarget = null
                    },
                    enabled = !actionLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (target.isBuiltin) RawajGold else RawajError
                    )
                ) {
                    Text(if (target.isBuiltin) "استعادة الأصلي" else "حذف نهائياً")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmLessonTarget = null }) {
                    Text("إلغاء")
                }
            }
        )
    }

    if (showChallengeDialog) {
        AdminDailyChallengeEditorDialog(
            editingItem = editingChallengeItem,
            defaultLevelId = challengeDefaultLevel,
            isLoading = actionLoading,
            onDismiss = {
                showChallengeDialog = false
                editingChallengeItem = null
            },
            onSave = { item, titleAr, lvl, diff, xp, promptAr, codeSnippet, hintAr, explAr, active ->
                viewModel.saveDailyChallenge(
                    editingItem = item,
                    titleAr = titleAr,
                    levelId = lvl,
                    difficultyAr = diff,
                    xpReward = xp,
                    promptAr = promptAr,
                    codeSnippet = codeSnippet,
                    hintAr = hintAr,
                    explanationAr = explAr,
                    active = active
                )
                showChallengeDialog = false
                editingChallengeItem = null
            }
        )
    }

    deleteConfirmChallengeTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteConfirmChallengeTarget = null },
            title = {
                Text(if (target.isBuiltin) "استعادة التحدي الأصلي" else "حذف التحدي المضاف")
            },
            text = {
                Text(
                    if (target.isBuiltin) {
                        "سيتم حذف التعديلات السحابية على تحدي \"${target.challenge.titleAr}\" واستعادة نسخته الأصلية."
                    } else {
                        "هل أنت متأكد من حذف تحدي \"${target.challenge.titleAr}\" نهائياً؟"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteOrRevertChallenge(target)
                        deleteConfirmChallengeTarget = null
                    },
                    enabled = !actionLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (target.isBuiltin) RawajGold else RawajError
                    )
                ) {
                    Text(if (target.isBuiltin) "استعادة الأصلي" else "حذف نهائياً")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmChallengeTarget = null }) {
                    Text("إلغاء")
                }
            }
        )
    }

    if (showQuizQuestionDialog) {
        AdminQuizQuestionEditorDialog(
            editingItem = editingQuizQuestionItem,
            defaultLevelId = quizDefaultLevel,
            suggestedOrder = quizSuggestedOrder,
            isLoading = actionLoading,
            onDismiss = {
                showQuizQuestionDialog = false
                editingQuizQuestionItem = null
            },
            onSave = { item, lvl, ord, qAr, codeSnippet, explAr, active ->
                viewModel.saveQuizQuestion(
                    editingItem = item,
                    levelId = lvl,
                    orderInLevel = ord,
                    questionAr = qAr,
                    codeSnippet = codeSnippet,
                    explanationAr = explAr,
                    active = active
                )
                showQuizQuestionDialog = false
                editingQuizQuestionItem = null
            }
        )
    }

    deleteConfirmQuizTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteConfirmQuizTarget = null },
            title = {
                Text(if (target.isBuiltin) "استعادة مهمة الاختبار الأصلية" else "حذف مهمة الاختبار")
            },
            text = {
                Text(
                    if (target.isBuiltin) {
                        "سيتم حذف التعديلات السحابية على هذه المهمة واستعادة نسختها الأصلية في اختبار ${target.levelId.titleAr}."
                    } else {
                        "هل أنت متأكد من حذف هذه المهمة نهائياً من اختبار ${target.levelId.titleAr}؟"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteOrRevertQuizQuestion(target)
                        deleteConfirmQuizTarget = null
                    },
                    enabled = !actionLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (target.isBuiltin) RawajGold else RawajError
                    )
                ) {
                    Text(if (target.isBuiltin) "استعادة الأصلية" else "حذف نهائياً")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmQuizTarget = null }) {
                    Text("إلغاء")
                }
            }
        )
    }

    exportDialogInitialScope?.let { initialScope ->
        val allStudentsList = (studentsState as? UiState.Success)?.data.orEmpty()
        val q = studentSearch.trim().lowercase()
        val currentFilteredList = allStudentsList.filter { student ->
            val matchesStatus = studentFilter == "all" || student.approvalStatus == studentFilter
            val matchesSpec = studentSpecializationFilter == "all" ||
                student.specialization.trim().equals(studentSpecializationFilter, ignoreCase = true)
            val matchesQuery = q.isBlank() ||
                student.fullName.lowercase().contains(q) ||
                student.fullNameEn.lowercase().contains(q) ||
                student.specialization.lowercase().contains(q) ||
                student.username.lowercase().contains(q) ||
                student.email.lowercase().contains(q) ||
                student.whatsapp.lowercase().contains(q) ||
                student.telegram.lowercase().contains(q)
            matchesStatus && matchesSpec && matchesQuery
        }
        val summary = remember(allStudentsList) {
            StudentRosterExporter.computeAnalytics(allStudentsList)
        }
        AdminRosterExportDialog(
            allStudents = allStudentsList,
            currentFilteredStudents = currentFilteredList,
            summary = summary,
            initialScope = initialScope,
            onDismiss = { exportDialogInitialScope = null },
            onShareCsv = { scopeChoice, rows, fileName ->
                exportDialogInitialScope = null
                val csv = StudentRosterExporter.generateCsv(rows)
                StudentRosterExporter.shareCsvViaFileProvider(
                    context = context,
                    csvContent = csv,
                    fileName = fileName,
                    chooserTitle = "مشاركة ${scopeChoice.labelAr()}"
                ).onFailure { err ->
                    scope.launch {
                        snackbarHostState.showSnackbar("تعذر مشاركة ملف CSV: ${err.localizedMessage ?: ""}")
                    }
                }
            },
            onSaveCsvToDevice = { _, rows, fileName ->
                exportDialogInitialScope = null
                pendingSaveCsvContent = StudentRosterExporter.generateCsv(rows)
                createCsvDocumentLauncher.launch(fileName)
            }
        )
    }

    if (showStudentQrVerifier) {
        val allStudentsList = (studentsState as? UiState.Success)?.data.orEmpty()
        AdminStudentVerifierDialog(
            students = allStudentsList,
            onDismiss = { showStudentQrVerifier = false },
            onApproveStudent = { student ->
                showStudentQrVerifier = false
                studentNoteDialogTarget = student to ApprovalStatus.APPROVED
            },
            onInspectCodes = { student ->
                showStudentQrVerifier = false
                inspectCodesTarget = student
            }
        )
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = value, style = MaterialTheme.typography.headlineMedium, color = accent)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AdminStudentCard(
    student: DiplomaStudent,
    onInspectCodes: () -> Unit,
    onSendConfirmationEmail: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val isDuplicate = student.statusEnum == ApprovalStatus.DUPLICATE
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDuplicate) Color(0xFFFDECEA) else Color.White
        ),
        border = BorderStroke(
            width = if (isDuplicate) 1.5.dp else 1.dp,
            color = if (isDuplicate) RawajError.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(student.fullName, style = MaterialTheme.typography.titleMedium)
                    if (student.fullNameEn.isNotBlank()) {
                        Text(
                            student.fullNameEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = if (student.username.isNotBlank()) student.username else "بدون اسم مستخدم (طلب مكرر)",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isDuplicate) RawajError else AdminPrimary
                    )
                }
                ApprovalStatusBadge(status = student.statusEnum)
            }

            if (isDuplicate) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RawajErrorContainer
                ) {
                    Text(
                        text = "طلب مكرر — سبب التكرار: ${student.duplicateReason ?: "تطابق مع تسجيل سابق"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = RawajError,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (student.specialization.isNotBlank()) {
                Text(
                    text = "التخصص: ${student.specialization}" +
                        if (student.specializationCode.isNotBlank()) " (${student.specializationCode})" else "",
                    style = MaterialTheme.typography.labelMedium,
                    color = AdminPrimary
                )
            }
            Text("البريد: ${student.email}", style = MaterialTheme.typography.bodySmall)
            Text("الواتس آب: ${student.whatsapp}", style = MaterialTheme.typography.bodySmall)
            if (student.telegram.isNotBlank()) {
                Text("التليجرام: ${student.telegram}", style = MaterialTheme.typography.bodySmall)
            }
            Text(
                text = "التقدم: ${student.completedLessons.size} دروس • ${student.completedProjects.size} مشاريع • ${student.passedLevelQuizzes.size} اختبارات • ${student.completedChallenges.size} تحديات" +
                    if (student.streakDays > 0L) " • سلسلة ${student.streakDays} يوم" else "",
                style = MaterialTheme.typography.labelSmall,
                color = AdminPrimary
            )

            OutlinedButton(
                onClick = onInspectCodes,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("inspect_student_codes_${student.userId}")
            ) {
                Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("استعراض أكواد الطالب وإرسال ملاحظات")
            }

            if (!isDuplicate && student.username.isNotBlank() && student.email.isNotBlank()) {
                OutlinedButton(
                    onClick = onSendConfirmationEmail,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_send_email_${student.userId}")
                ) {
                    Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("إرسال بريد التأكيد (${student.username})")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (student.statusEnum != ApprovalStatus.APPROVED) {
                    Button(
                        onClick = onApprove,
                        modifier = Modifier.weight(1f).testTag("approve_student_${student.userId}"),
                        colors = ButtonDefaults.buttonColors(containerColor = RawajSuccess),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("تفعيل الحساب")
                    }
                }
                if (student.statusEnum != ApprovalStatus.REJECTED) {
                    OutlinedButton(
                        onClick = onReject,
                        modifier = Modifier.weight(1f).testTag("reject_student_${student.userId}"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp), tint = RawajError)
                        Spacer(Modifier.width(4.dp))
                        Text("رفض", color = RawajError)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminProjectCard(
    project: StudentProject,
    onReview: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onReview),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(project.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                ProjectReviewBadge(status = project.reviewEnum)
            }
            Text(
                text = "الطالب: @${project.authorUsername} • المستوى: ${project.levelId}",
                style = MaterialTheme.typography.labelMedium,
                color = AdminPrimary
            )
            Text(project.description, style = MaterialTheme.typography.bodySmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "♥ ${project.likesCount} إعجاب • ${if (project.visibility == "public") "عام" else "خاص"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AdminPrimary
                )
                Text(
                    text = "اضغط لمعاينة كود Dart واعتماد التقييم",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun AdminProjectModerationDialog(
    project: StudentProject,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSaveReview: (ProjectReviewStatus, String, String?) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(project.reviewEnum) }
    var visibility by remember { mutableStateOf(project.visibility) }
    var feedback by remember { mutableStateOf(project.adminFeedback.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("مراجعة: ${project.title}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DartCodeLab(code = project.codeSnippet)
                Text("حالة التقييم:", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ProjectReviewStatus.entries) { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = {
                                selectedStatus = st
                                if (st == ProjectReviewStatus.FEATURED) visibility = "public"
                            },
                            label = { Text(st.labelAr) },
                            leadingIcon = if (st == ProjectReviewStatus.FEATURED) {
                                { Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(14.dp)) }
                            } else null
                        )
                    }
                }
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    label = { Text("ملاحظات الإدارة للطالب") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveReview(selectedStatus, visibility, feedback) },
                enabled = !isLoading
            ) {
                Text("حفظ التقييم")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
