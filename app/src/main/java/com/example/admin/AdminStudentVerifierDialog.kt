package com.example.admin

import android.content.Intent
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.FlutterCurriculum
import com.example.data.curriculum.GamificationEngine
import com.example.data.curriculum.StudyAnalyticsEngine
import com.example.data.model.DiplomaStudent
import com.example.data.registration.AcademicTranscriptEngine
import com.example.data.registration.AcademicTranscriptPdfRenderer
import com.example.data.registration.StudentIdCardEngine
import com.example.data.registration.StudentIdQrCodec
import com.example.data.registration.StudentVerificationResult
import com.example.ui.theme.AdminPrimary
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajErrorContainer
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import com.example.ui.theme.RawajWarning
import com.example.ui.theme.RawajWarningContainer
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminStudentVerifierDialog(
    students: List<DiplomaStudent>,
    onDismiss: () -> Unit,
    onApproveStudent: (DiplomaStudent) -> Unit,
    onInspectCodes: (DiplomaStudent) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var inputQuery by remember { mutableStateOf("") }
    var verificationResult by remember { mutableStateOf<StudentVerificationResult?>(null) }
    var scannerMessage by remember { mutableStateOf<String?>(null) }

    fun runVerify(raw: String) {
        inputQuery = raw
        scannerMessage = null
        verificationResult = if (raw.isBlank()) {
            null
        } else {
            StudentIdCardEngine.verifyAgainstRoster(raw, students)
        }
    }

    // Zero-permission Photo Picker for decoding QR directly from a shared Student ID PNG
    val pickQrImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                scannerMessage = "جارٍ قراءة رمز QR من الصورة..."
                val decoded = withContext(Dispatchers.Default) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            val bmp = BitmapFactory.decodeStream(stream)
                            if (bmp != null) {
                                val text = StudentIdQrCodec.decodeQrFromBitmap(bmp)
                                bmp.recycle()
                                text
                            } else null
                        }
                    }.getOrNull()
                }
                if (!decoded.isNullOrBlank()) {
                    runVerify(decoded)
                } else {
                    scannerMessage = "لم يتم العثور على رمز QR واضح في هذه الصورة. جرّب صورة بطاقة أوضح أو أدخل اسم المستخدم يدوياً."
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = null,
                tint = AdminPrimary
            )
        },
        title = {
            Text(
                text = "التحقق من الهوية والشهادات (QR)",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "امسح رمز QR لبطاقة الطالب أو الشهادة أو كشف الدرجات PDF بالكاميرا أو من المعرض، أو أدخل اسم المستخدم الفريد (مثل FL-2026-1001).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Zero-permission Google Code Scanner & Photo Picker buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            scannerMessage = null
                            runCatching {
                                val options = GmsBarcodeScannerOptions.Builder()
                                    .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                                    .enableAutoZoom()
                                    .build()
                                GmsBarcodeScanning.getClient(context, options)
                                    .startScan()
                                    .addOnSuccessListener { barcode ->
                                        val value = barcode.rawValue.orEmpty()
                                        if (value.isNotBlank()) {
                                            runVerify(value)
                                        } else {
                                            scannerMessage = "لم يتم التقاط رمز صالح."
                                        }
                                    }
                                    .addOnCanceledListener {
                                        scannerMessage = "تم إلغاء المسح."
                                    }
                                    .addOnFailureListener {
                                        scannerMessage = "ماسح الكاميرا غير متاح على هذا الجهاز؛ يمكنك قراءة QR من صورة البطاقة أو إدخال الرمز يدوياً."
                                    }
                            }.onFailure {
                                scannerMessage = "ماسح الكاميرا غير متاح؛ استخدم اختيار صورة البطاقة أو التحقق اليدوي."
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_scan_qr_camera_button")
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("مسح QR", color = Color.White)
                    }

                    OutlinedButton(
                        onClick = {
                            pickQrImageLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_scan_qr_gallery_button")
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("من صورة")
                    }
                }

                OutlinedTextField(
                    value = inputQuery,
                    onValueChange = {
                        inputQuery = it
                        scannerMessage = null
                    },
                    label = { Text("اسم المستخدم الفريد أو رمز QR") },
                    placeholder = { Text("FL-2026-1001 أو RAWAJ-ID|...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_verify_qr_input")
                )

                Button(
                    onClick = { runVerify(inputQuery) },
                    enabled = inputQuery.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_verify_now_button")
                ) {
                    Text("تحقق الآن", color = Color.White)
                }

                scannerMessage?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                verificationResult?.let { result ->
                    VerificationResultCard(
                        result = result,
                        onApproveStudent = onApproveStudent,
                        onInspectCodes = onInspectCodes,
                        onExportTranscriptPdf = { student ->
                            scope.launch {
                                scannerMessage = "جارٍ تجهيز كشف الدرجات PDF للطالب ${student.fullName}..."
                                val pdfFile = withContext(Dispatchers.IO) {
                                    runCatching {
                                        val completedLessonsSet = student.completedLessons.toSet()
                                        val completedProjectsSet = student.completedProjects.toSet()
                                        val passedQuizzesSet = student.passedLevelQuizzes.toSet()
                                        val completedChallengesSet = student.completedChallenges.toSet()
                                        val gamification = GamificationEngine.evaluateSummary(
                                            completedLessons = completedLessonsSet,
                                            completedProjects = completedProjectsSet,
                                            passedLevelQuizzes = passedQuizzesSet,
                                            completedChallenges = completedChallengesSet,
                                            storedStreakDays = student.streakDays.toInt(),
                                            lastActivityEpochDay = student.lastActivityEpochDay
                                        )
                                        val analytics = StudyAnalyticsEngine.compute(
                                            completedLessons = completedLessonsSet,
                                            completedProjects = completedProjectsSet,
                                            passedLevelQuizzes = passedQuizzesSet
                                        )
                                        val dateLabel = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                                        val report = AcademicTranscriptEngine.buildReport(
                                            profile = student,
                                            completedLessons = completedLessonsSet,
                                            completedProjects = completedProjectsSet,
                                            passedLevelQuizzes = passedQuizzesSet,
                                            dartLessonsByLevel = DartCurriculum.lessonsByLevel,
                                            flutterLessonsByLevel = FlutterCurriculum.lessonsByLevel,
                                            gamificationSummary = gamification,
                                            analyticsSummary = analytics,
                                            masteredInterviewCount = 0,
                                            issueDateLabel = dateLabel
                                        )
                                        AcademicTranscriptPdfRenderer.writeToCacheFile(context, report)
                                    }.getOrNull()
                                }
                                if (pdfFile != null) {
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
                                            "كشف درجات الطالب ${student.fullName} — Rawaj Dart"
                                        )
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    runCatching {
                                        context.startActivity(
                                            Intent.createChooser(shareIntent, "مشاركة كشف الدرجات (PDF)")
                                        )
                                        scannerMessage = "تم تجهيز كشف الدرجات PDF بنجاح."
                                    }.onFailure {
                                        scannerMessage = "تعذّر فتح قائمة المشاركة على هذا الجهاز."
                                    }
                                } else {
                                    scannerMessage = "تعذّر إنشاء ملف كشف الدرجات PDF."
                                }
                            }
                        }
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("admin_verify_dialog_close_button")
            ) {
                Text("إغلاق")
            }
        }
    )
}

@Composable
private fun VerificationResultCard(
    result: StudentVerificationResult,
    onApproveStudent: (DiplomaStudent) -> Unit,
    onInspectCodes: (DiplomaStudent) -> Unit,
    onExportTranscriptPdf: (DiplomaStudent) -> Unit
) {
    when (result) {
        is StudentVerificationResult.VerifiedApproved -> {
            val s = result.student
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = RawajSuccessContainer,
                border = BorderStroke(1.2.dp, RawajSuccess)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = RawajSuccess)
                        Text(
                            text = when {
                                result.verifiedCredentialLabelAr != null ->
                                    "${result.verifiedCredentialLabelAr} — أصلية ومعتمدة ✓"
                                result.verifiedViaSignedQr ->
                                    "بطاقة أصلية ومعتمدة ✓ (توقيع QR سليم)"
                                else ->
                                    "طالب مفعل ومعتمد ✓"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = RawajSuccess
                        )
                    }
                    result.verifiedSerial?.let { serial ->
                        Text(
                            text = "الرقم التسلسلي للوثيقة: $serial",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = RawajSuccess
                        )
                    }
                    Text("${s.fullName} (${s.username})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (s.fullNameEn.isNotBlank()) {
                        Text(s.fullNameEn, style = MaterialTheme.typography.bodySmall)
                    }
                    if (s.specialization.isNotBlank()) {
                        Text("التخصص: ${s.specialization}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        text = "التقدم: ${s.completedLessons.size} دروس • ${s.completedProjects.size} مشاريع",
                        style = MaterialTheme.typography.labelSmall,
                        color = AdminPrimary
                    )
                    OutlinedButton(
                        onClick = { onInspectCodes(s) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("verifier_inspect_codes_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("استعراض أكواد الطالب")
                    }
                    Button(
                        onClick = { onExportTranscriptPdf(s) },
                        colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("verifier_export_transcript_pdf_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تصدير كشف الدرجات (PDF)", color = Color.White)
                    }
                }
            }
        }
        is StudentVerificationResult.VerifiedPending -> {
            val s = result.student
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = RawajWarningContainer,
                border = BorderStroke(1.2.dp, RawajWarning)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.HourglassTop, contentDescription = null, tint = RawajWarning)
                        Text(
                            text = "طالب مسجل — بانتظار التفعيل النهائي",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = RawajWarning
                        )
                    }
                    Text("${s.fullName} (${s.username})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (s.specialization.isNotBlank()) {
                        Text("التخصص: ${s.specialization}", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = { onApproveStudent(s) },
                        colors = ButtonDefaults.buttonColors(containerColor = RawajSuccess),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("verifier_approve_now_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تفعيل واعتماد الحساب الآن", color = Color.White)
                    }
                }
            }
        }
        is StudentVerificationResult.FlaggedStudent -> {
            val s = result.student
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = RawajErrorContainer,
                border = BorderStroke(1.2.dp, RawajError)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = RawajError)
                        Text(
                            text = "تنبيه: حالة الطالب غير معتمدة (${s.statusEnum.labelAr})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = RawajError
                        )
                    }
                    Text(s.fullName, style = MaterialTheme.typography.titleSmall)
                    Text(result.reasonAr, style = MaterialTheme.typography.bodySmall, color = RawajError)
                }
            }
        }
        is StudentVerificationResult.TamperedQr -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = RawajErrorContainer,
                border = BorderStroke(1.2.dp, RawajError)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = RawajError)
                    Text(
                        text = "رمز QR غير صالح أو تم التلاعب بتوقيعه الرقمي (${result.rawUsername}).",
                        style = MaterialTheme.typography.bodySmall,
                        color = RawajError
                    )
                }
            }
        }
        is StudentVerificationResult.NotFound -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = RawajErrorContainer,
                border = BorderStroke(1.2.dp, RawajError)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = RawajError)
                    Text(
                        text = "لم يُعثر على طالب مسجل مطابق للرمز «${result.query}».",
                        style = MaterialTheme.typography.bodySmall,
                        color = RawajError
                    )
                }
            }
        }
    }
}
