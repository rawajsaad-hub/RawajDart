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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.curriculum.DiplomaTrack
import com.example.data.registration.StudentIdCardEngine
import com.example.data.registration.StudentIdQrCodec
import com.example.ui.components.StatusBadge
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
    certificateSerial: String,
    completedLessonsCount: Int,
    totalLessonsCount: Int,
    completedProjectsCount: Int,
    isAdminApproved: Boolean,
    isCurriculumCompleted: Boolean,
    issueDateLabel: String,
    track: DiplomaTrack = DiplomaTrack.DART,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var exportingImage by remember { mutableStateOf(false) }

    val isOfficialCertified = isAdminApproved && isCurriculumCompleted
    val isFlutter = track == DiplomaTrack.FLUTTER

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isFlutter) "أكاديمية Rawaj • دبلوم Flutter" else "أكاديمية Rawaj Dart",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isFlutter) "شهادة إتمام دبلوم Flutter الرقمية" else "شهادة إتمام الدبلوم الرقمية",
                            style = MaterialTheme.typography.titleMedium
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
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    CertificateDocumentCard(
                        studentName = studentName,
                        username = username,
                        certificateSerial = certificateSerial,
                        completedLessonsCount = completedLessonsCount,
                        totalLessonsCount = totalLessonsCount,
                        completedProjectsCount = completedProjectsCount,
                        isOfficialCertified = isOfficialCertified,
                        issueDateLabel = issueDateLabel,
                        track = track
                    )
                }

                if (!isOfficialCertified) {
                    item {
                        CertificateRequirementsCard(
                            completedLessonsCount = completedLessonsCount,
                            totalLessonsCount = totalLessonsCount,
                            completedProjectsCount = completedProjectsCount,
                            isAdminApproved = isAdminApproved,
                            isCurriculumCompleted = isCurriculumCompleted
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (!isOfficialCertified) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "تُفعّل مشاركة الشهادة الرسمية بعد إتمام كامل المنهج والمشاريع واعتماد الحساب."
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
                                            certificateSerial = certificateSerial,
                                            completedLessonsCount = completedLessonsCount,
                                            totalLessonsCount = totalLessonsCount,
                                            completedProjectsCount = completedProjectsCount,
                                            issueDateLabel = issueDateLabel,
                                            track = track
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
                                containerColor = if (isOfficialCertified) RawajPlum else MaterialTheme.colorScheme.surfaceVariant,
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
                                Text("مشاركة الشهادة كصورة (PNG)")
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
                                    certificateSerial = certificateSerial,
                                    issueDateLabel = issueDateLabel,
                                    track = track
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
    certificateSerial: String,
    completedLessonsCount: Int,
    totalLessonsCount: Int,
    completedProjectsCount: Int,
    isOfficialCertified: Boolean,
    issueDateLabel: String,
    track: DiplomaTrack = DiplomaTrack.DART
) {
    // Cream parchment document look across themes
    val parchmentBg = Color(0xFFFFFCF5)
    val inkPrimary = Color(0xFF1D1023)
    val inkSecondary = Color(0xFF5A4563)
    val isFlutter = track == DiplomaTrack.FLUTTER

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
            border = BorderStroke(1.dp, RawajPlum.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_diploma_crest_1797067336855),
                    contentDescription = "شعار دبلوم Rawaj Dart",
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                Text(
                    text = "أكاديمية Rawaj Dart",
                    style = MaterialTheme.typography.titleMedium,
                    color = RawajPlum,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (isFlutter) "شهادة إتمام الدبلوم المتكامل في Flutter" else "شهادة إتمام الدبلوم المتكامل في Dart",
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
                    text = "تشهد إدارة أكاديمية Rawaj Dart بأن الطالب/ـة",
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
                    text = if (isFlutter) {
                        "قد أتم بنجاح كامل متطلبات دبلوم إطار عمل Flutter لتطوير تطبيقات الموبايل شاملةً المستويات الثلاثة (المبتدئ، المتوسط، المتقدم) وكافة المشاريع العملية ومشروع التخرج المتكامل."
                    } else {
                        "قد أتم بنجاح كامل متطلبات دبلوم لغة البرمجة Dart شاملةً المستويات الثلاثة (المبتدئ، المتوسط، المتقدم) وكافة المشاريع العملية ومشروع التخرج المتكامل."
                    },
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
                        value = "$completedLessonsCount / $totalLessonsCount",
                        modifier = Modifier.weight(1f)
                    )
                    CertificateMetricPill(
                        label = "المشاريع العملية",
                        value = "$completedProjectsCount / 4",
                        modifier = Modifier.weight(1f)
                    )
                    CertificateMetricPill(
                        label = "التقدير",
                        value = if (isOfficialCertified) "امتياز" else "قيد التقدم",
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
                            text = certificateSerial,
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
                val certQrPayload = remember(certificateSerial, username, track) {
                    StudentIdCardEngine.buildCertificateQrPayload(
                        serial = certificateSerial,
                        username = username,
                        trackCode = track.name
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
                            border = BorderStroke(1.dp, RawajPlum.copy(alpha = 0.25f)),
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
                                text = "ختم التحقق الرقمي (QR)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = RawajPlumDeep
                            )
                            Text(
                                text = "امسح الرمز عبر بوابة إدارة Rawaj Dart للتحقق الفوري من أصالة الشهادة.",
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
    completedLessonsCount: Int,
    totalLessonsCount: Int,
    completedProjectsCount: Int,
    isAdminApproved: Boolean,
    isCurriculumCompleted: Boolean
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
                text = "شروط اعتماد الشهادة الرسمية",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            RequirementRow(
                label = "إتمام جميع دروس المستويات ($completedLessonsCount / $totalLessonsCount)",
                satisfied = completedLessonsCount >= totalLessonsCount
            )
            RequirementRow(
                label = "إنجاز مشاريع المستويات الثلاثة ومشروع التخرج ($completedProjectsCount / 4)",
                satisfied = isCurriculumCompleted
            )
            RequirementRow(
                label = "تفعيل واعتماد حساب الدبلوم من إدارة الأكاديمية",
                satisfied = isAdminApproved
            )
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
    certificateSerial: String,
    completedLessonsCount: Int,
    totalLessonsCount: Int,
    completedProjectsCount: Int,
    issueDateLabel: String,
    track: DiplomaTrack = DiplomaTrack.DART
) {
    val isFlutter = track == DiplomaTrack.FLUTTER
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
            strokeWidth = 4f
            color = 0xFF551465.toInt()
        }
        canvas.drawRoundRect(RectF(56f, 56f, width - 56f, height - 56f), 26f, 26f, innerBorder)

        // Crest emblem
        runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.img_diploma_crest_1797067336855)
        }.getOrNull()?.let { crest ->
            val scaled = Bitmap.createScaledBitmap(crest, 150, 150, true)
            canvas.drawBitmap(scaled, (width - 150) / 2f, 92f, null)
            if (scaled != crest) scaled.recycle()
            crest.recycle()
        }

        val plumTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF551465.toInt()
            textSize = 44f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("أكاديمية Rawaj Dart", width / 2f, 295f, plumTitlePaint)

        val mainHeadingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF1D1023.toInt()
            textSize = 56f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            if (isFlutter) "شهادة إتمام الدبلوم المتكامل في Flutter" else "شهادة إتمام الدبلوم المتكامل في Dart",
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
        canvas.drawText("تشهد إدارة أكاديمية Rawaj Dart بأن الطالب/ـة", width / 2f, 468f, subPaint)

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
        val bodyText =
            if (isFlutter) {
                "قد أتم بنجاح جميع متطلبات دبلوم Flutter عبر المستويات الثلاثة (المبتدئ، المتوسط، المتقدم) " +
                    "وأنجز $completedLessonsCount/$totalLessonsCount درساً و$completedProjectsCount/4 مشاريع عملية متكاملة."
            } else {
                "قد أتم بنجاح جميع متطلبات دبلوم Dart عبر المستويات الثلاثة (المبتدئ، المتوسط، المتقدم) " +
                    "وأنجز $completedLessonsCount/$totalLessonsCount درساً و$completedProjectsCount/4 مشاريع عملية متكاملة."
            }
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
        canvas.drawText("الرقم التسلسلي: $certificateSerial", 120f, 950f, metaPaint)
        metaPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("تاريخ الإصدار: $issueDateLabel", width - 120f, 950f, metaPaint)

        val sealPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF15805D.toInt()
            textSize = 30f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("✓ معتمد من إدارة أكاديمية Rawaj Dart", width / 2f, 950f, sealPaint)

        // Draw Signed Verification QR Seal on bottom-left corner of exported PNG
        val certQrPayload = StudentIdCardEngine.buildCertificateQrPayload(
            serial = certificateSerial,
            username = username,
            trackCode = track.name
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
            val fileName = if (isFlutter) "rawaj_flutter_certificate.png" else "rawaj_dart_certificate.png"
            val outFile = File(dir, fileName)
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
    val trackTitle = if (isFlutter) "Rawaj Flutter" else "Rawaj Dart"
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(
            Intent.EXTRA_TEXT,
            "حصلت على شهادة إتمام دبلوم $trackTitle المتكامل! الرقم التسلسلي: $certificateSerial"
        )
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(shareIntent, "مشاركة شهادة $trackTitle"))
}

private fun shareCertificateText(
    context: Context,
    studentName: String,
    username: String,
    certificateSerial: String,
    issueDateLabel: String,
    track: DiplomaTrack = DiplomaTrack.DART
) {
    val trackTitle = if (track == DiplomaTrack.FLUTTER) "Rawaj Flutter" else "Rawaj Dart"
    val certQrCode = StudentIdCardEngine.buildCertificateQrPayload(
        serial = certificateSerial,
        username = username,
        trackCode = track.name
    )
    val text = buildString {
        appendLine("🎓 شهادة إتمام دبلوم $trackTitle")
        appendLine("الاسم: $studentName (@$username)")
        appendLine("الحالة: معتمدة من إدارة أكاديمية Rawaj Dart")
        appendLine("الرقم التسلسلي: $certificateSerial")
        appendLine("تاريخ الإصدار: $issueDateLabel")
        append("رمز التحقق الرقمي: $certQrCode")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "مشاركة بيانات الشهادة"))
}
