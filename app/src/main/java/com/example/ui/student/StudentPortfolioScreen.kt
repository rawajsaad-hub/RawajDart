package com.example.ui.student

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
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
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.data.curriculum.DiplomaTrack
import com.example.data.registration.AcademicTranscriptEngine
import com.example.data.registration.AcademicTranscriptPdfRenderer
import com.example.data.registration.AcademicTranscriptReport
import com.example.data.registration.QrBitMatrix
import com.example.data.registration.StudentIdQrCodec
import com.example.data.registration.TranscriptLevelSummary
import com.example.ui.components.ApprovalStatusBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajPlum
import com.example.ui.theme.RawajPlumDeep
import com.example.ui.theme.RawajPlumVibrant
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentPortfolioScreen(
    report: AcademicTranscriptReport,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var exportingPdf by remember { mutableStateOf(false) }

    val qrMatrix = remember(report.verificationQrPayload) {
        runCatching { StudentIdQrCodec.encodeQrMatrix(report.verificationQrPayload) }.getOrNull()
    }

    // Zero-permission SAF PDF save launcher
    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                exportingPdf = true
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val bytes = AcademicTranscriptPdfRenderer.renderToBytes(context, report)
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(bytes)
                            stream.flush()
                        } ?: error("تعذر فتح ملف الحفظ")
                    }.isSuccess
                }
                exportingPdf = false
                snackbarHostState.showSnackbar(
                    if (ok) "تم حفظ كشف الدرجات PDF بنجاح ✓"
                    else "تعذر حفظ ملف PDF، يرجى المحاولة مرة أخرى."
                )
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "ملفي الأكاديمي وكشف الدرجات",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "كشف رسمي PDF موثّق برمز QR",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("portfolio_back_button")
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
                    .widthIn(max = 680.dp)
                    .testTag("student_portfolio_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Academic Honor Hero Card
                item {
                    PortfolioHonorHeroCard(report = report)
                }

                // 2. Primary PDF Export & CV Summary Actions
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = null,
                                    tint = RawajPlum
                                )
                                Text(
                                    text = "تصدير كشف الدرجات وملف السيرة الذاتية",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Button(
                                onClick = {
                                    scope.launch {
                                        exportingPdf = true
                                        val shareResult = withContext(Dispatchers.IO) {
                                            runCatching {
                                                AcademicTranscriptPdfRenderer.writeToCacheFile(context, report)
                                            }
                                        }
                                        exportingPdf = false
                                        shareResult.onSuccess { pdfFile ->
                                            val uri = FileProvider.getUriForFile(
                                                context,
                                                "${context.packageName}.fileprovider",
                                                pdfFile
                                            )
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "application/pdf"
                                                putExtra(Intent.EXTRA_STREAM, uri)
                                                putExtra(
                                                    Intent.EXTRA_SUBJECT,
                                                    "كشف الدرجات الأكاديمي — ${report.studentNameAr} (${report.username})"
                                                )
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    AcademicTranscriptEngine.buildPortfolioCvSummary(report)
                                                )
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(
                                                Intent.createChooser(shareIntent, "مشاركة كشف الدرجات PDF")
                                            )
                                        }.onFailure {
                                            snackbarHostState.showSnackbar("تعذر إنشاء ملف PDF للمشاركة.")
                                        }
                                    }
                                },
                                enabled = !exportingPdf,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RawajPlum),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("export_share_transcript_pdf_button")
                            ) {
                                if (exportingPdf) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text("تصدير ومشاركة كشف الدرجات (PDF)")
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        savePdfLauncher.launch(
                                            AcademicTranscriptEngine.buildTranscriptPdfFileName(report.username)
                                        )
                                    },
                                    enabled = !exportingPdf,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("save_transcript_pdf_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("حفظ PDF", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }

                                OutlinedButton(
                                    onClick = {
                                        val cvText = AcademicTranscriptEngine.buildPortfolioCvSummary(report)
                                        clipboard.setText(AnnotatedString(cvText))
                                        scope.launch {
                                            snackbarHostState.showSnackbar("تم نسخ ملخص السيرة الذاتية (CV) ✓")
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("copy_portfolio_cv_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("نسخ ملخص CV", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                // 3. Dart Track Breakdown
                item {
                    TrackTranscriptCard(
                        titleAr = "مسار دبلوم لغة Dart",
                        accentColor = RawajPlum,
                        levels = report.dartLevels,
                        capstoneDone = report.dartCapstoneCompleted
                    )
                }

                // 4. Flutter Track Breakdown
                item {
                    TrackTranscriptCard(
                        titleAr = "مسار دبلوم إطار عمل Flutter",
                        accentColor = RawajCyan,
                        levels = report.flutterLevels,
                        capstoneDone = report.flutterCapstoneCompleted
                    )
                }

                // 5. Scannable QR Verification Seal Card
                item {
                    TranscriptQrVerificationCard(
                        report = report,
                        qrMatrix = qrMatrix,
                        onCopyCode = {
                            clipboard.setText(AnnotatedString(report.verificationQrPayload))
                            scope.launch {
                                snackbarHostState.showSnackbar("تم نسخ رمز توثيق الكشف الرقمي ✓")
                            }
                        }
                    )
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun PortfolioHonorHeroCard(report: AcademicTranscriptReport) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(RawajPlumDeep, RawajPlum, RawajPlumVibrant)
                )
            )
            .padding(20.dp)
            .testTag("portfolio_honor_hero_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = RawajGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = report.honorStandingAr,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = RawajGold
                    )
                }
                ApprovalStatusBadge(status = report.approvalStatus)
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = report.studentNameAr,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                if (report.studentNameEn.isNotBlank()) {
                    Text(
                        text = report.studentNameEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
                Text(
                    text = "${report.username}  •  ${report.specialization}",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = RawajGold
                )
            }

            // Overall Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "التقدير الأكاديمي التراكمي",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.86f)
                    )
                    Text(
                        text = "${report.overallPercent}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = RawajGold
                    )
                }
                LinearProgressIndicator(
                    progress = { (report.overallPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = RawajGold,
                    trackColor = Color.White.copy(alpha = 0.18f)
                )
            }

            // KPI Pills Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PortfolioMetricTile(
                    label = "الدروس",
                    value = "${report.totalCompletedLessons}/${report.totalLessons}",
                    modifier = Modifier.weight(1f)
                )
                PortfolioMetricTile(
                    label = "المشاريع",
                    value = "${report.totalCompletedProjects}/${report.totalProjects}",
                    modifier = Modifier.weight(1f)
                )
                PortfolioMetricTile(
                    label = "الاختبارات",
                    value = "${report.passedQuizzesCount}/${report.totalQuizzesCount}",
                    modifier = Modifier.weight(1f)
                )
                PortfolioMetricTile(
                    label = "الجاهزية",
                    value = "${report.overallReadinessPercent}%",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PortfolioMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.13f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TrackTranscriptCard(
    titleAr: String,
    accentColor: Color,
    levels: List<TranscriptLevelSummary>,
    capstoneDone: Boolean
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = titleAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                StatusBadge(
                    text = if (capstoneDone) "مشروع التخرج ✓" else "مشروع التخرج قيد الإنجاز",
                    containerColor = if (capstoneDone) RawajSuccessContainer else RawajGoldContainer,
                    contentColor = if (capstoneDone) RawajSuccess else RawajGold,
                    icon = if (capstoneDone) Icons.Default.CheckCircle else Icons.Default.AssignmentTurnedIn
                )
            }

            levels.forEachIndexed { idx, level ->
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = level.titleAr,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${level.completedLessons}/${level.totalLessons} (${level.completionPercent}%)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (level.completionPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = accentColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = if (level.projectCompleted) "المشروع العملي: مكتمل ✓" else "المشروع العملي: قيد العمل",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (level.projectCompleted) RawajSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (level.quizPassed) "الاختبار: مجتاز ✓" else "الاختبار: لم يُجتز بعد",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (level.quizPassed) RawajSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (idx < levels.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                }
            }
        }
    }
}

@Composable
private fun TranscriptQrVerificationCard(
    report: AcademicTranscriptReport,
    qrMatrix: QrBitMatrix?,
    onCopyCode: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, RawajGold.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("transcript_qr_verification_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, RawajPlum.copy(alpha = 0.25f)),
                modifier = Modifier.size(104.dp)
            ) {
                if (qrMatrix != null) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    ) {
                        val cellW = size.width / qrMatrix.width
                        val cellH = size.height / qrMatrix.height
                        for (y in 0 until qrMatrix.height) {
                            for (x in 0 until qrMatrix.width) {
                                if (qrMatrix.get(x, y)) {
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
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = RawajSuccess,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "ختم التحقق الرقمي للكشف",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "الرقم التسلسلي: ${report.transcriptSerial}",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = RawajGold
                )
                Text(
                    text = "يمكن للإدارة أو جهات التوظيف مسح هذا الرمز للتحقق الفوري من صحة كشف الدرجات.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = onCopyCode,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("copy_transcript_qr_code_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("نسخ رمز التوثيق", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
