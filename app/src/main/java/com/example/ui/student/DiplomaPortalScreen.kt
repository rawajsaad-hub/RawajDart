package com.example.ui.student

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.FlutterCurriculum
import com.example.data.curriculum.GamificationSummary
import com.example.data.firebase.GoogleSignInButton
import com.example.data.firebase.signOutFromApp
import com.example.data.local.AppThemeMode
import com.example.data.model.ApprovalStatus
import com.example.data.model.DiplomaStudent
import com.example.data.model.UiState
import com.example.data.registration.DiplomaCertificateSummary
import com.example.data.registration.DiplomaSpecialization
import com.example.data.registration.RegistrationEngine
import com.example.notifications.DailyReminderSettings
import com.example.ui.components.AppAssetImage
import com.example.ui.components.assetImagePath
import com.example.ui.components.ApprovalStatusBadge
import com.example.ui.components.DailyReminderSettingsCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AdminPrimary
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajErrorContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import com.example.ui.theme.RawajWarning
import com.example.ui.theme.RawajWarningContainer
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun DiplomaPortalScreen(
    isGuest: Boolean,
    diplomaProfileState: UiState<DiplomaStudent?>,
    completedLessonsCount: Int,
    totalLessonsCount: Int = DartCurriculum.allLessons.size,
    completedProjectsCount: Int,
    isCurriculumCompleted: Boolean,
    flutterCompletedLessonsCount: Int = 0,
    flutterTotalLessonsCount: Int = FlutterCurriculum.allLessons.size,
    flutterCompletedProjectsCount: Int = 0,
    isFlutterUnlocked: Boolean = false,
    isFlutterDiplomaCompleted: Boolean = false,
    gamificationSummary: GamificationSummary,
    actionLoading: Boolean,
    themeMode: AppThemeMode,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    reminderSettings: DailyReminderSettings = DailyReminderSettings(),
    onUpdateReminderSettings: (DailyReminderSettings) -> Unit = {},
    onFeedbackMessage: (String) -> Unit = {},
    onSubmitRegistration: (
        fullNameAr: String,
        fullNameEn: String,
        email: String,
        whatsapp: String,
        telegram: String,
        specialization: String,
        password: String
    ) -> Unit,
    onAuthError: (String) -> Unit,
    onOpenBadgesGallery: () -> Unit,
    onOpenLeaderboard: () -> Unit = {},
    onOpenCertificate: () -> Unit,
    onOpenFlutterCertificate: () -> Unit = {},
    allCertificateSummaries: List<DiplomaCertificateSummary> = emptyList(),
    onOpenCertificateForTrack: (DiplomaTrack) -> Unit = { track ->
        if (track == DiplomaTrack.FLUTTER) onOpenFlutterCertificate() else onOpenCertificate()
    },
    onOpenStudentIdCard: () -> Unit = {},
    onOpenPortfolio: () -> Unit = {},
    onOpenAdminPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isGuest) {
                item {
                    GuestDiplomaInviteCard(onAuthError = onAuthError)
                }
                if (allCertificateSummaries.isNotEmpty()) {
                    item(key = "guest_all_diplomas_certificates_hub") {
                        AllDiplomasCertificatesCard(
                            summaries = allCertificateSummaries,
                            isRegisteredStudent = false,
                            onOpenCertificate = onOpenCertificateForTrack
                        )
                    }
                }
            } else {
                when (diplomaProfileState) {
                    UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.errorContainer
                            ) {
                                Text(
                                    text = diplomaProfileState.message,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        val profile = diplomaProfileState.data
                        if (profile == null) {
                            item {
                                DiplomaRegistrationFormCard(
                                    initialEmail = Firebase.auth.currentUser?.email.orEmpty(),
                                    initialName = Firebase.auth.currentUser?.displayName.orEmpty(),
                                    isLoading = actionLoading,
                                    onSubmit = onSubmitRegistration
                                )
                            }
                        } else {
                            item {
                                DiplomaAccountStatusCard(
                                    profile = profile,
                                    completedLessonsCount = completedLessonsCount,
                                    totalLessonsCount = totalLessonsCount,
                                    completedProjectsCount = completedProjectsCount,
                                    onOpenStudentIdCard = onOpenStudentIdCard,
                                    onOpenPortfolio = onOpenPortfolio,
                                    onFeedbackMessage = onFeedbackMessage
                                )
                            }
                            if (allCertificateSummaries.isNotEmpty()) {
                                item(key = "all_diplomas_certificates_hub") {
                                    AllDiplomasCertificatesCard(
                                        summaries = allCertificateSummaries,
                                        isRegisteredStudent = true,
                                        onOpenCertificate = onOpenCertificateForTrack
                                    )
                                }
                            } else {
                                item {
                                    DiplomaCertificateSummaryCard(
                                        profile = profile,
                                        completedLessonsCount = completedLessonsCount,
                                        totalLessonsCount = totalLessonsCount,
                                        completedProjectsCount = completedProjectsCount,
                                        isCurriculumCompleted = isCurriculumCompleted,
                                        onOpenCertificate = onOpenCertificate
                                    )
                                }
                                item {
                                    FlutterDiplomaCertificateSummaryCard(
                                        profile = profile,
                                        isFlutterUnlocked = isFlutterUnlocked,
                                        completedLessonsCount = flutterCompletedLessonsCount,
                                        totalLessonsCount = flutterTotalLessonsCount,
                                        completedProjectsCount = flutterCompletedProjectsCount,
                                        isFlutterCompleted = isFlutterDiplomaCompleted,
                                        onOpenCertificate = onOpenFlutterCertificate
                                    )
                                }
                            }
                        }

                        item {
                            OutlinedButton(
                                onClick = { signOutFromApp(credentialManager, scope) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("sign_out_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("تسجيل الخروج والعودة لوضع الزائر")
                            }
                        }
                    }
                }
            }

            // Achievements & Gamification Summary Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, RawajGold.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = RawajGold
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "النقاط والشارات التحفيزية",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "المرتبة الحالية: ${gamificationSummary.rankTitleAr}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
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
                                contentColor = RawajSuccess
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenBadgesGallery,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("diploma_open_badges_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("استعراض لوحة الشارات والإنجازات")
                        }
                        Button(
                            onClick = onOpenLeaderboard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("diploma_open_leaderboard_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Leaderboard,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("لوحة المتصدرين والتحفيز")
                        }
                    }
                }
            }

            // Daily Streak Reminder & Notification Settings Card
            item {
                DailyReminderSettingsCard(
                    settings = reminderSettings,
                    gamificationSummary = gamificationSummary,
                    onUpdateSettings = onUpdateReminderSettings,
                    onFeedbackMessage = onFeedbackMessage
                )
            }

            // Theme Appearance Card (Light / Dark / System)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "مظهر التطبيق",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        val modes = AppThemeMode.entries
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            modes.forEachIndexed { idx, mode ->
                                val icon = when (mode) {
                                    AppThemeMode.LIGHT -> Icons.Default.LightMode
                                    AppThemeMode.DARK -> Icons.Default.DarkMode
                                    AppThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                                }
                                SegmentedButton(
                                    selected = themeMode == mode,
                                    onClick = { onSelectThemeMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = modes.size),
                                    icon = {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("theme_mode_${mode.raw}")
                                ) {
                                    Text(mode.labelAr)
                                }
                            }
                        }
                    }
                }
            }

            // Entry Point to the Completely Independent Admin Panel
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE9F3F3)),
                    border = BorderStroke(1.dp, AdminPrimary.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = AdminPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "بوابة إدارة التطبيق المستقلة",
                                style = MaterialTheme.typography.titleMedium,
                                color = AdminPrimary
                            )
                        }
                        Text(
                            text = "لوحة تحكم منفصلة تماماً عن التطبيق الرئيسي لاعتماد حسابات طلاب الدبلوم ومراجعة مشاريعهم.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF334155)
                        )
                        Button(
                            onClick = onOpenAdminPortal,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_independent_admin_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary)
                        ) {
                            Text("فتح لوحة الإدارة المستقلة", color = Color.White)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun GuestDiplomaInviteCard(onAuthError: (String) -> Unit) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_diploma_crest_1797067336855),
                contentDescription = "شعار دبلوم رواج كود",
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(22.dp)),
                contentScale = ContentScale.Crop
            )
            Text(
                text = "التسجيل في دبلوم رواج كود",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "يمكنك الاستمرار في تصفح الدروس كزائر مجاناً، أو إنشاء حساب دبلوم رسمي (مع البريد الإلكتروني والواتس آب والتليجرام) ليتم تفعيله بعد موافقة الإدارة والحصول على مساحة حفظ المشاريع السحابية.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            GoogleSignInButton(
                label = "المتابعة بحساب Google للتسجيل في الدبلوم",
                onAuthSuccess = {},
                onAuthError = onAuthError
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiplomaRegistrationFormCard(
    initialEmail: String,
    initialName: String,
    isLoading: Boolean,
    onSubmit: (
        fullNameAr: String,
        fullNameEn: String,
        email: String,
        whatsapp: String,
        telegram: String,
        specialization: String,
        password: String
    ) -> Unit
) {
    var fullNameAr by remember { mutableStateOf(initialName) }
    var fullNameEn by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(initialEmail) }
    var whatsapp by remember { mutableStateOf("") }
    var telegram by remember { mutableStateOf("") }
    var selectedSpec by remember { mutableStateOf(DiplomaSpecialization.FLUTTER_DEV.titleAr) }
    var isCustomSpec by remember { mutableStateOf(false) }
    var customSpecText by remember { mutableStateOf("") }
    var specMenuExpanded by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val effectiveSpec = if (isCustomSpec) customSpecText.trim() else selectedSpec
    val usernamePreview = remember(effectiveSpec) {
        RegistrationEngine.previewUsernamePattern(effectiveSpec.ifBlank { "RD" })
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "استمارة التسجيل الذكية — رواج Dart",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "يتم التحقق تلقائياً من عدم تكرار (الاسم الرباعي أو الواتساب أو البريد)، ثم توليد اسم مستخدم فريد وفرز الطلب حسب التخصص.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = fullNameAr,
                onValueChange = { fullNameAr = it; validationError = null },
                label = { Text("الاسم الرباعي بالعربي") },
                leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("reg_fullname_input")
            )

            OutlinedTextField(
                value = fullNameEn,
                onValueChange = { fullNameEn = it; validationError = null },
                label = { Text("الاسم الرباعي بالإنجليزي (Full Name)") },
                leadingIcon = { Icon(Icons.Default.Translate, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("reg_fullname_en_input")
            )

            OutlinedTextField(
                value = whatsapp,
                onValueChange = { whatsapp = it; validationError = null },
                label = { Text("رقم واتساب فعال مع رمز البلد (مثال: +967...)") },
                leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("reg_whatsapp_input")
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; validationError = null },
                label = { Text("البريد الإلكتروني") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("reg_email_input")
            )

            // Specialization dropdown selector
            ExposedDropdownMenuBox(
                expanded = specMenuExpanded,
                onExpandedChange = { specMenuExpanded = !specMenuExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = if (isCustomSpec) "تخصص آخر (كتابة يدوية)" else selectedSpec,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("التخصص") },
                    leadingIcon = { Icon(Icons.Default.School, contentDescription = null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = specMenuExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .testTag("reg_specialization_dropdown")
                )
                ExposedDropdownMenu(
                    expanded = specMenuExpanded,
                    onDismissRequest = { specMenuExpanded = false }
                ) {
                    DiplomaSpecialization.entries.forEach { spec ->
                        DropdownMenuItem(
                            text = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(spec.titleAr)
                                    Text(
                                        text = spec.code,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            },
                            onClick = {
                                selectedSpec = spec.titleAr
                                isCustomSpec = false
                                specMenuExpanded = false
                                validationError = null
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("تخصص آخر (كتابة يدوية)") },
                        onClick = {
                            isCustomSpec = true
                            specMenuExpanded = false
                            validationError = null
                        }
                    )
                }
            }

            if (isCustomSpec) {
                OutlinedTextField(
                    value = customSpecText,
                    onValueChange = { customSpecText = it; validationError = null },
                    label = { Text("اكتب اسم التخصص") },
                    leadingIcon = { Icon(Icons.Default.School, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("reg_custom_specialization_input")
                )
            }

            // Auto-generated unique username preview banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "توليد تلقائي لاسم المستخدم الفريد",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "سيُنشأ لك اسم مستخدم فريد تلقائياً بصيغة $usernamePreview عند قبول الطلب.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            OutlinedTextField(
                value = telegram,
                onValueChange = { telegram = it; validationError = null },
                label = { Text("معرف أو رقم التليجرام (اختياري)") },
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("reg_telegram_input")
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; validationError = null },
                label = { Text("كلمة المرور (6 أحرف على الأقل)") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "إظهار أو إخفاء كلمة المرور"
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("reg_password_input")
            )

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val cleanSpec = effectiveSpec.trim()
                    when {
                        fullNameAr.trim().length < 2 -> validationError = "يرجى إدخال الاسم الرباعي بالعربي"
                        fullNameEn.trim().length < 2 -> validationError = "يرجى إدخال الاسم الرباعي بالإنجليزي"
                        whatsapp.trim().length < 6 -> validationError = "يرجى إدخال رقم واتساب فعال مع رمز البلد"
                        !email.contains("@") || email.trim().length < 5 -> validationError = "يرجى إدخال بريد إلكتروني صحيح"
                        cleanSpec.length < 2 -> validationError = "يرجى اختيار أو كتابة التخصص"
                        password.length < 6 -> validationError = "كلمة المرور يجب أن تكون 6 أحرف على الأقل"
                        else -> onSubmit(
                            fullNameAr.trim(),
                            fullNameEn.trim(),
                            email.trim(),
                            whatsapp.trim(),
                            telegram.trim(),
                            cleanSpec,
                            password
                        )
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_diploma_registration_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("إرسال الطلب والتحقق التلقائي", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun DiplomaAccountStatusCard(
    profile: DiplomaStudent,
    completedLessonsCount: Int,
    totalLessonsCount: Int,
    completedProjectsCount: Int,
    onOpenStudentIdCard: () -> Unit,
    onOpenPortfolio: () -> Unit,
    onFeedbackMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val totalLessons = totalLessonsCount
    val isDuplicate = profile.statusEnum == ApprovalStatus.DUPLICATE

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDuplicate) Color(0xFFFDECEA) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isDuplicate) 1.5.dp else 1.dp,
            color = if (isDuplicate) RawajError.copy(alpha = 0.6f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.fullName,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isDuplicate) Color(0xFF5F1414) else MaterialTheme.colorScheme.onSurface
                    )
                    if (profile.fullNameEn.isNotBlank()) {
                        Text(
                            text = profile.fullNameEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDuplicate) Color(0xFF7F1D1D) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (profile.username.isNotBlank()) {
                        Text(
                            text = profile.username,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                ApprovalStatusBadge(status = profile.statusEnum)
            }

            when (profile.statusEnum) {
                ApprovalStatus.DUPLICATE -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RawajErrorContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = RawajError
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = buildString {
                                    append("تم رصد هذا الطلب كـ «مكرر» لتطابق ")
                                    append(profile.duplicateReason ?: "البيانات المدخلة")
                                    append(" مع تسجيل سابق. تم إيقاف توليد اسم المستخدم وإرسال بريد التأكيد تلقائياً. يرجى التواصل مع الإدارة للمراجعة.")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = RawajError
                            )
                        }
                    }
                }
                ApprovalStatus.PENDING -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RawajWarningContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.HourglassTop,
                                contentDescription = null,
                                tint = RawajWarning
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "تم قبول طلبك مبدئياً وتوليد اسم المستخدم الفريد الخاص بك وفرزك في تخصصك! حسابك الآن بانتظار التفعيل النهائي من إدارة التطبيق.",
                                style = MaterialTheme.typography.bodySmall,
                                color = RawajWarning
                            )
                        }
                    }
                }
                ApprovalStatus.APPROVED -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RawajSuccessContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = RawajSuccess
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "حسابك مفعل ومعتمد في دبلوم رواج كود! يمكنك حفظ ونشر مشاريعك في المعرض العام.",
                                style = MaterialTheme.typography.bodySmall,
                                color = RawajSuccess
                            )
                        }
                    }
                }
                ApprovalStatus.REJECTED -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = "تم رفض الطلب من الإدارة${profile.adminNote?.let { ": $it" } ?: "."}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // Unique username & acceptance confirmation card (for non-duplicate accepted students)
            if (!isDuplicate && profile.statusEnum != ApprovalStatus.REJECTED && profile.username.isNotBlank()) {
                val specLabel = profile.specialization.ifBlank { "دبلوم رواج كود" }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MarkEmailRead,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "بطاقة القبول المبدئي واسم المستخدم",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(profile.username))
                                    onFeedbackMessage("تم نسخ اسم المستخدم: ${profile.username}")
                                },
                                modifier = Modifier.testTag("copy_unique_username_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "نسخ اسم المستخدم الفريد",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = "مرحباً ${profile.fullName}، تم قبول تسجيلك مبدئياً في تخصص ($specLabel).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "اسم المستخدم الفريد:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                                Text(
                                    text = profile.username,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }

                        Button(
                            onClick = onOpenStudentIdCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_student_id_card_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCode2,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("عرض بطاقة الطالب الرقمية (QR)")
                        }

                        OutlinedButton(
                            onClick = onOpenPortfolio,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_student_portfolio_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("ملفي الأكاديمي وكشف الدرجات (PDF)")
                        }

                        OutlinedButton(
                            onClick = {
                                val subject = RegistrationEngine.buildConfirmationEmailSubject()
                                val body = RegistrationEngine.buildConfirmationEmailPlainBody(
                                    fullName = profile.fullName,
                                    specialization = specLabel,
                                    uniqueUsername = profile.username
                                )
                                val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse(
                                        "mailto:${Uri.encode(profile.email)}?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}"
                                    )
                                }
                                runCatching {
                                    context.startActivity(mailIntent)
                                }.onFailure {
                                    clipboardManager.setText(AnnotatedString("$subject\n\n$body"))
                                    onFeedbackMessage("تم نسخ رسالة التأكيد (لا يوجد تطبيق بريد مُعد على الجهاز)")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("send_confirmation_email_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("إرسال رسالة التأكيد بالبريد الإلكتروني")
                        }
                    }
                }
            }

            if (!profile.adminNote.isNullOrBlank() && profile.statusEnum != ApprovalStatus.REJECTED) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = "رسالة الإدارة: ${profile.adminNote}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (profile.specialization.isNotBlank()) {
                    Text(
                        text = "التخصص: ${profile.specialization}" +
                            if (profile.specializationCode.isNotBlank()) " (${profile.specializationCode})" else "",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text("البريد الإلكتروني: ${profile.email}", style = MaterialTheme.typography.bodyMedium)
                Text("الواتس آب: ${profile.whatsapp}", style = MaterialTheme.typography.bodyMedium)
                if (profile.telegram.isNotBlank()) {
                    Text("التليجرام: ${profile.telegram}", style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    text = "الإنجاز المسجل: $completedLessonsCount / $totalLessons درس • $completedProjectsCount / 4 مشاريع",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun DiplomaCertificateSummaryCard(
    profile: DiplomaStudent,
    completedLessonsCount: Int,
    totalLessonsCount: Int,
    completedProjectsCount: Int,
    isCurriculumCompleted: Boolean,
    onOpenCertificate: () -> Unit
) {
    val totalLessons = totalLessonsCount
    val isReady = isCurriculumCompleted && profile.statusEnum == ApprovalStatus.APPROVED
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isReady) {
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            1.2.dp,
            if (isReady) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "شهادة إتمام الدبلوم الرقمية",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isReady) {
                            "شهادتك المعتمدة جاهزة للعرض والمشاركة!"
                        } else {
                            "التقدم: $completedLessonsCount/$totalLessons دروس • $completedProjectsCount/4 مشاريع"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isReady) RawajSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onOpenCertificate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_diploma_certificate_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isReady) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isReady) "عرض ومشاركة الشهادة" else "معاينة الشهادة وشروط الاعتماد"
                )
            }
        }
    }
}

@Composable
private fun FlutterDiplomaCertificateSummaryCard(
    profile: DiplomaStudent,
    isFlutterUnlocked: Boolean,
    completedLessonsCount: Int,
    totalLessonsCount: Int,
    completedProjectsCount: Int,
    isFlutterCompleted: Boolean,
    onOpenCertificate: () -> Unit
) {
    val isReady = isFlutterCompleted && profile.statusEnum == ApprovalStatus.APPROVED
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isReady) {
                RawajSuccessContainer.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            1.2.dp,
            when {
                isReady -> RawajSuccess
                isFlutterUnlocked -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isFlutterUnlocked) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Icon(
                        imageVector = if (isFlutterUnlocked) Icons.Default.Widgets else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (isFlutterUnlocked) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "شهادة إتمام دبلوم Flutter الرقمية",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when {
                            isReady -> "شهادة دبلوم Flutter المعتمدة جاهزة للعرض والمشاركة!"
                            !isFlutterUnlocked -> "تُفتح المرحلة الثانية (دبلوم Flutter) بعد إتمام دبلوم Dart بالكامل"
                            else -> "التقدم في Flutter: $completedLessonsCount/$totalLessonsCount دروس • $completedProjectsCount/4 مشاريع"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isReady) RawajSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedButton(
                onClick = onOpenCertificate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_flutter_certificate_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isReady) "عرض ومشاركة شهادة Flutter" else "معاينة شهادة دبلوم Flutter"
                )
            }
        }
    }
}

@Composable
private fun AllDiplomasCertificatesCard(
    summaries: List<DiplomaCertificateSummary>,
    isRegisteredStudent: Boolean,
    onOpenCertificate: (DiplomaTrack) -> Unit
) {
    val earnedCount = remember(summaries, isRegisteredStudent) {
        if (!isRegisteredStudent) 0 else summaries.count { it.isOfficialCertified }
    }
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, RawajGold.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("all_diplomas_certificates_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RawajGold.copy(alpha = 0.16f)
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = RawajGold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "الشهادات الرقمية لجميع الدبلومات",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "شهادة تخرج مستقلة برمز QR لكل دبلوم • $earnedCount من ${summaries.size} معتمدة",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (earnedCount > 0) RawajSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                summaries.forEach { summary ->
                    val accent = Color(summary.accentColorHex)
                    val isEarned = isRegisteredStudent && summary.isOfficialCertified
                    Surface(
                        onClick = { onOpenCertificate(summary.track) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isEarned) {
                            RawajSuccessContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isEarned) RawajSuccess.copy(alpha = 0.55f) else accent.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("portal_certificate_row_${summary.track.id}")
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            val narrow = maxWidth < 340.dp
                            val infoRow: @Composable () -> Unit = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White,
                                        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        AppAssetImage(
                                            assetPath = summary.track.assetImagePath(),
                                            contentDescription = summary.track.shortTitleAr,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(4.dp)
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
                                                text = summary.track.shortTitleAr,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (isEarned) {
                                                Icon(
                                                    imageVector = Icons.Default.Verified,
                                                    contentDescription = "شهادة معتمدة",
                                                    tint = RawajSuccess,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (isEarned) {
                                                "معتمدة وجاهزة • ${summary.certificateSerial}"
                                            } else {
                                                "${summary.completedLessonsCount}/${summary.totalLessonsCount} درس • ${summary.completedProjectsCount}/${summary.totalProjectsCount} مشاريع (${summary.progressPercent}%)"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isEarned) RawajSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            val actionPill: @Composable () -> Unit = {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isEarned) RawajSuccess else accent.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = if (isEarned) "عرض ومشاركة" else "معاينة",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isEarned) Color.White else accent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            if (narrow) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    infoRow()
                                    Box(modifier = Modifier.align(Alignment.End)) {
                                        actionPill()
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        infoRow()
                                    }
                                    actionPill()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
