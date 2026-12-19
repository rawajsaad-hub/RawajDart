package com.example.ui.student

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.curriculum.DiplomaTrack
import com.example.data.registration.DiplomaCertificateSummary
import com.example.data.registration.StudentIdCardEngine
import com.example.data.registration.StudentIdQrCodec
import com.example.ui.components.AppAssetImage
import com.example.ui.components.StatusBadge
import com.example.ui.components.assetImagePath
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajPlum
import com.example.ui.theme.RawajPlumDeep
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import com.example.ui.theme.RawajWarning
import com.example.ui.theme.RawajWarningContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiplomaCertificateScreen(
    studentName: String,
    username: String,
    isRegisteredStudent: Boolean,
    allTrackSummaries: List<DiplomaCertificateSummary>,
    selectedTrack: DiplomaTrack,
    issueDateLabel: String,
    onSelectTrack: (DiplomaTrack) -> Unit,
    onOpenDiplomaPortal: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var exportingImage by remember { mutableStateOf(false) }

    val currentSummary = remember(allTrackSummaries, selectedTrack) {
        allTrackSummaries.firstOrNull { it.track == selectedTrack } ?: allTrackSummaries.first()
    }
    val earnedCount = remember(allTrackSummaries) {
        allTrackSummaries.count { it.isOfficialCertified }
    }
    val isOfficialCertified = isRegisteredStudent && currentSummary.isOfficialCertified
    val trackAccent = Color(currentSummary.accentColorHex)

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "أكاديمية رواج كود • ${currentSummary.track.shortTitleAr}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "شهادات الدبلوم الرقمية ($earnedCount / ${allTrackSummaries.size} معتمدة)",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("certificate_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. All-Diplomas Horizontal Switcher Bar
                item(key = "certificate_track_switcher") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "اختر شهادة الدبلوم (${allTrackSummaries.size} مسارات متاحة)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("certificate_track_switcher_row")
                        ) {
                            items(allTrackSummaries, key = { it.track.id }) { item ->
                                val selected = item.track == currentSummary.track
                                val chipAccent = Color(item.accentColorHex)
                                val chipEarned = isRegisteredStudent && item.isOfficialCertified
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectTrack(item.track) },
                                    modifier = Modifier.testTag("certificate_track_chip_${item.track.id}"),
                                    leadingIcon = {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            AppAssetImage(
                                                assetPath = item.track.assetImagePath(),
                                                contentDescription = item.track.shortTitleAr,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(2.dp)
                                            )
                                        }
                                    },
                                    label = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = item.track.cardTitleEn,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1
                                            )
                                            if (chipEarned) {
                                                Icon(
                                                    imageVector = Icons.Default.Verified,
                                                    contentDescription = "شهادة معتمدة",
                                                    tint = RawajSuccess,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = "${item.progressPercent}%",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (selected) chipAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = chipAccent.copy(alpha = 0.14f),
                                        selectedLabelColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        selectedBorderColor = chipAccent,
                                        selectedBorderWidth = 1.4.dp
                                    )
                                )
                            }
                        }
                    }
                }

                // 2. Parchment Certificate Document Card
                item(key = "certificate_document_${currentSummary.track.id}") {
                    CertificateDocumentCard(
                        studentName = studentName,
                        username = username,
                        summary = currentSummary,
                        isOfficialCertified = isOfficialCertified,
                        issueDateLabel = issueDateLabel
                    )
                }

                // 3. Graduation Requirements Checklist (shown until officially certified)
                if (!isOfficialCertified) {
                    item(key = "certificate_requirements_${currentSummary.track.id}") {
                        CertificateRequirementsCard(
                            summary = currentSummary,
                            isRegisteredStudent = isRegisteredStudent,
                            onOpenDiplomaPortal = onOpenDiplomaPortal
                        )
                    }
                }

                // 4. Share PNG & Share Verification Text Actions
                item(key = "certificate_actions_${currentSummary.track.id}") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (!isOfficialCertified) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "تُفعّل مشاركة شهادة ${currentSummary.track.shortTitleAr} الرسمية بعد إتمام كامل المنهج والمشاريع واعتماد الحساب."
                                        )
                                    }
                                    return@Button
                                }
                                scope.launch {
                                    exportingImage = true
                                    val result = runCatching {
                                        shareCertificatePng(
                                            context = context,
                                            studentName = studentName,
                                            username = username,
                                            summary = currentSummary,
                                            issueDateLabel = issueDateLabel
                                        )
                                    }
                                    exportingImage = false
                                    result.onFailure {
                                        snackbarHostState.showSnackbar("تعذر تجهيز ملف الشهادة للمشاركة.")
                                    }
                                }
                            },
                            enabled = !exportingImage,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("share_certificate_image_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isOfficialCertified) trackAccent else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isOfficialCertified) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            if (exportingImage) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (isOfficialCertified) Icons.Default.Image else Icons.Default.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("مشاركة شهادة ${currentSummary.track.cardTitleEn} كصورة (PNG)")
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                if (!isOfficialCertified) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "أكمل متطلبات الاعتماد أولاً لمشاركة بيانات التحقق الرسمية."
                                        )
                                    }
                                    return@OutlinedButton
                                }
                                shareCertificateText(
                                    context = context,
                                    studentName = studentName,
                                    username = username,
                                    summary = currentSummary,
                                    issueDateLabel = issueDateLabel
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("share_certificate_text_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("مشاركة نص التحقق والرقم التسلسلي")
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun CertificateDocumentCard(
    studentName: String,
    username: String,
    summary: DiplomaCertificateSummary,
    isOfficialCertified: Boolean,
    issueDateLabel: String
) {
    val parchmentBg = Color(0xFFFFFCF5)
    val inkPrimary = Color(0xFF1D1023)
    val inkSecondary = Color(0xFF5A4563)
    val trackAccent = Color(summary.accentColorHex)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("diploma_certificate_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = parchmentBg),
        border = BorderStroke(2.5.dp, RawajGold)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            shape = RoundedCornerShape(18.dp),
            color = parchmentBg,
            border = BorderStroke(1.2.dp, trackAccent.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Track Medallion Emblem inside Gold Ring
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(2.dp, RawajGold),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(80.dp)
                ) {
                    AppAssetImage(
                        assetPath = summary.track.assetImagePath(),
                        contentDescription = "شعار ${summary.track.shortTitleAr}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = trackAccent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, trackAccent.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "أكاديمية رواج كود • ${summary.track.cardTitleEn}",
                        style = MaterialTheme.typography.labelLarge,
                        color = trackAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }

                Text(
                    text = summary.certificateHeadingAr,
                    style = MaterialTheme.typography.headlineSmall,
                    color = inkPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                StatusBadge(
                    text = if (isOfficialCertified) "شهادة معتمدة رسمياً ✓" else "معاينة تجريبية • غير معتمدة بعد",
                    containerColor = if (isOfficialCertified) RawajSuccessContainer else RawajWarningContainer,
                    contentColor = if (isOfficialCertified) RawajSuccess else RawajWarning,
                    icon = if (isOfficialCertified) Icons.Default.Verified else Icons.Default.WorkspacePremium
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = RawajGold.copy(alpha = 0.45f)
                )

                Text(
                    text = "تشهد إدارة أكاديمية رواج كود بأن الطالب/ـة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = inkSecondary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = studentName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = RawajPlumDeep,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "@$username",
                    style = MaterialTheme.typography.labelLarge,
                    color = RawajGold,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = summary.certificateStatementAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = inkSecondary,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CertificateMetricPill(
                        label = "الدروس المنجزة",
                        value = "${summary.completedLessonsCount} / ${summary.totalLessonsCount}",
                        modifier = Modifier.weight(1f)
                    )
                    CertificateMetricPill(
                        label = "المشاريع العملية",
                        value = "${summary.completedProjectsCount} / ${summary.totalProjectsCount}",
                        modifier = Modifier.weight(1f)
                    )
                    CertificateMetricPill(
                        label = "التقدير",
                        value = if (isOfficialCertified) "امتياز" else "${summary.progressPercent}%",
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = RawajPlum.copy(alpha = 0.2f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "الرقم التسلسلي",
                            style = MaterialTheme.typography.labelSmall,
                            color = inkSecondary
                        )
                        Text(
                            text = summary.certificateSerial,
                            style = MaterialTheme.typography.labelMedium,
                            color = inkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "تاريخ الإصدار",
                            style = MaterialTheme.typography.labelSmall,
                            color = inkSecondary
                        )
                        Text(
                            text = issueDateLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = inkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Signed QR Verification Seal on Certificate
                val certQrPayload = remember(summary.certificateSerial, username, summary.track) {
                    StudentIdCardEngine.buildCertificateQrPayload(
                        serial = summary.certificateSerial,
                        username = username,
                        trackCode = summary.track.name
                    )
                }
                val certQrMatrix = remember(certQrPayload) {
                    runCatching { StudentIdQrCodec.encodeQrMatrix(certQrPayload) }.getOrNull()
                }
                if (certQrMatrix != null) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 2.dp),
                        color = RawajGold.copy(alpha = 0.3f)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("certificate_qr_seal_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, trackAccent.copy(alpha = 0.35f)),
                            modifier = Modifier.size(72.dp)
                        ) {
                            ComposeCanvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp)
                            ) {
                                val cellW = size.width / certQrMatrix.width
                                val cellH = size.height / certQrMatrix.height
                                for (y in 0 until certQrMatrix.height) {
                                    for (x in 0 until certQrMatrix.width) {
                                        if (certQrMatrix.get(x, y)) {
                                            drawRect(
                                                color = RawajPlumDeep,
                                                topLeft = Offset(x * cellW, y * cellH),
                                                size = Size(cellW + 0.5f, cellH + 0.5f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "ختم التحقق الرقمي (QR) • ${summary.track.cardTitleEn}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = RawajPlumDeep
                            )
                            Text(
                                text = "امسح الرمز عبر بوابة إدارة رواج كود للتحقق الفوري من أصالة الشهادة.",
                                style = MaterialTheme.typography.labelSmall,
                                color = inkSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CertificateMetricPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = RawajGoldContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, RawajGold.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = RawajPlumDeep,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF5A4563),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CertificateRequirementsCard(
    summary: DiplomaCertificateSummary,
    isRegisteredStudent: Boolean,
    onOpenDiplomaPortal: (() -> Unit)?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "شروط اعتماد شهادة ${summary.track.shortTitleAr} الرسمية",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            RequirementRow(
                label = "إتمام جميع دروس المستويات (${summary.completedLessonsCount} / ${summary.totalLessonsCount})",
                satisfied = summary.completedLessonsCount >= summary.totalLessonsCount && summary.totalLessonsCount > 0
            )
            RequirementRow(
                label = "إنجاز مشاريع المستويات الثلاثة ومشروع التخرج (${summary.completedProjectsCount} / ${summary.totalProjectsCount})",
                satisfied = summary.isCurriculumCompleted
            )
            RequirementRow(
                label = "تسجيل وتفعيل حساب الدبلوم من إدارة أكاديمية رواج كود",
                satisfied = isRegisteredStudent && summary.isAdminApproved
            )

            if (!isRegisteredStudent && onOpenDiplomaPortal != null) {
                OutlinedButton(
                    onClick = onOpenDiplomaPortal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("certificate_go_to_registration_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("التسجيل في بوابة الدبلوم لاعتماد شهاداتك")
                }
            }
        }
    }
}

@Composable
private fun RequirementRow(
    label: String,
    satisfied: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(
                    color = if (satisfied) RawajSuccessContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (satisfied) Icons.Default.CheckCircle else Icons.Default.Lock,
                contentDescription = null,
                tint = if (satisfied) RawajSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (satisfied) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private suspend fun shareCertificatePng(
    context: Context,
    studentName: String,
    username: String,
    summary: DiplomaCertificateSummary,
    issueDateLabel: String
) {
    val accentInt = summary.accentColorHex.toInt()
    val file = withContext(Dispatchers.Default) {
        val width = 1600
        val height = 1060
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val cairoTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.cairo)
        }.getOrNull() ?: Typeface.DEFAULT_BOLD

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(0xFFFFFCF5.toInt(), 0xFFFBF3E4.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 16f
            color = 0xFFD98A1A.toInt()
        }
        canvas.drawRoundRect(RectF(28f, 28f, width - 28f, height - 28f), 36f, 36f, outerBorder)

        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4.5f
            color = accentInt
        }
        canvas.drawRoundRect(RectF(56f, 56f, width - 56f, height - 56f), 26f, 26f, innerBorder)

        // Track emblem from assets (fallback to academy crest drawable)
        val emblemBitmap = runCatching {
            context.assets.open(summary.track.assetImagePath()).use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.getOrNull() ?: runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.img_diploma_crest_1797067336855)
        }.getOrNull()

        if (emblemBitmap != null) {
            val circleBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
            val circleStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 5f
                color = 0xFFD98A1A.toInt()
            }
            val cx = width / 2f
            val cy = 165f
            canvas.drawCircle(cx, cy, 82f, circleBg)
            canvas.drawCircle(cx, cy, 82f, circleStroke)
            val scaled = Bitmap.createScaledBitmap(emblemBitmap, 126, 126, true)
            canvas.drawBitmap(scaled, cx - 63f, cy - 63f, null)
            if (scaled != emblemBitmap) scaled.recycle()
            emblemBitmap.recycle()
        }

        val plumTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentInt
            textSize = 42f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("أكاديمية رواج كود • ${summary.track.cardTitleEn}", width / 2f, 298f, plumTitlePaint)

        val mainHeadingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF1D1023.toInt()
            textSize = 54f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            summary.certificateHeadingAr,
            width / 2f,
            368f,
            mainHeadingPaint
        )

        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD98A1A.toInt()
            strokeWidth = 3f
        }
        canvas.drawLine(340f, 405f, width - 340f, 405f, dividerPaint)

        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF5A4563.toInt()
            textSize = 32f
            typeface = cairoTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("تشهد إدارة أكاديمية رواج كود بأن الطالب/ـة", width / 2f, 468f, subPaint)

        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF3A0B46.toInt()
            textSize = 68f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(studentName, width / 2f, 558f, namePaint)

        val userPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD98A1A.toInt()
            textSize = 34f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("@$username", width / 2f, 612f, userPaint)

        val bodyTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF3D2E46.toInt()
            textSize = 30f
            typeface = cairoTypeface
        }
        val bodyText = summary.pngBodyStatementAr
        val staticLayout = StaticLayout.Builder.obtain(bodyText, 0, bodyText.length, bodyTextPaint, 1180)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(8f, 1f)
            .build()
        canvas.save()
        canvas.translate((width - 1180) / 2f, 660f)
        staticLayout.draw(canvas)
        canvas.restore()

        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF1D1023.toInt()
            textSize = 28f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
        }
        canvas.drawText("الرقم التسلسلي: ${summary.certificateSerial}", 120f, 950f, metaPaint)
        metaPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("تاريخ الإصدار: $issueDateLabel", width - 120f, 950f, metaPaint)

        val sealPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF15805D.toInt()
            textSize = 30f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("✓ معتمد من إدارة أكاديمية رواج كود", width / 2f, 950f, sealPaint)

        // Draw Signed Verification QR Seal on bottom-left corner of exported PNG
        val certQrPayload = StudentIdCardEngine.buildCertificateQrPayload(
            serial = summary.certificateSerial,
            username = username,
            trackCode = summary.track.name
        )
        val qrBitmap = runCatching {
            StudentIdQrCodec.renderQrBitmap(
                content = certQrPayload,
                sizePx = 180,
                darkColor = 0xFF2A0F33.toInt(),
                lightColor = android.graphics.Color.WHITE
            )
        }.getOrNull()
        if (qrBitmap != null) {
            val qrBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
            val qrRect = RectF(110f, 770f, 250f, 910f)
            canvas.drawRoundRect(qrRect, 12f, 12f, qrBgPaint)
            canvas.drawBitmap(qrBitmap, null, RectF(120f, 780f, 240f, 900f), null)
            qrBitmap.recycle()
        }

        withContext(Dispatchers.IO) {
            val dir = File(context.cacheDir, "certificates").apply { mkdirs() }
            val outFile = File(dir, summary.pngFileName)
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            bitmap.recycle()
            outFile
        }
    }

    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(
            Intent.EXTRA_TEXT,
            "حصلت على شهادة إتمام ${summary.shareTrackTitleAr} المتكامل! الرقم التسلسلي: ${summary.certificateSerial}"
        )
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(shareIntent, "مشاركة شهادة ${summary.track.shortTitleAr}"))
}

private fun shareCertificateText(
    context: Context,
    studentName: String,
    username: String,
    summary: DiplomaCertificateSummary,
    issueDateLabel: String
) {
    val certQrCode = StudentIdCardEngine.buildCertificateQrPayload(
        serial = summary.certificateSerial,
        username = username,
        trackCode = summary.track.name
    )
    val text = buildString {
        appendLine("🎓 ${summary.certificateHeadingAr}")
        appendLine("الأكاديمية: ${summary.shareTrackTitleAr}")
        appendLine("الاسم: $studentName (@$username)")
        appendLine("الحالة: معتمدة من إدارة أكاديمية رواج كود")
        appendLine("الرقم التسلسلي: ${summary.certificateSerial}")
        appendLine("تاريخ الإصدار: $issueDateLabel")
        append("رمز التحقق الرقمي: $certQrCode")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "مشاركة بيانات الشهادة"))
}
