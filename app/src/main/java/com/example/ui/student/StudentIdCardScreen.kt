package com.example.ui.student

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.ApprovalStatus
import com.example.data.model.DiplomaStudent
import com.example.data.registration.RegistrationEngine
import com.example.data.registration.StudentIdCardEngine
import com.example.data.registration.StudentIdQrCodec
import com.example.ui.components.AppAssetBitmapLoader
import com.example.ui.components.AppAssetImage
import com.example.ui.components.AppImagePaths
import com.example.ui.components.ApprovalStatusBadge
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajPlum
import com.example.ui.theme.RawajSuccess
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentIdCardScreen(
    profile: DiplomaStudent,
    completedLessonsCount: Int,
    completedProjectsCount: Int,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val qrPayload = remember(profile) { StudentIdCardEngine.buildQrPayload(profile) }
    val qrMatrix = remember(qrPayload) { StudentIdQrCodec.encodeQrMatrix(qrPayload) }
    val specLabel = profile.specialization.trim().ifBlank { "دبلوم البرمجة Rawaj Dart" }
    val specCode = profile.specializationCode.trim().ifBlank {
        RegistrationEngine.getSpecializationPrefix(specLabel)
    }

    var isExporting by remember { mutableStateOf(false) }

    val savePngLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/png")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isExporting = true
                val result = withContext(Dispatchers.Default) {
                    runCatching {
                        val bmp = renderStudentIdCardBitmap(
                            context = context,
                            profile = profile,
                            qrPayload = qrPayload,
                            completedLessonsCount = completedLessonsCount,
                            completedProjectsCount = completedProjectsCount
                        )
                        val bytes = ByteArrayOutputStream().use { out ->
                            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                            out.toByteArray()
                        }
                        bmp.recycle()
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(bytes)
                        } ?: error("تعذر حفظ الصورة")
                    }
                }
                isExporting = false
                if (result.isSuccess) {
                    snackbarHostState.showSnackbar("تم حفظ بطاقة الطالب الرقمية بنجاح")
                } else {
                    snackbarHostState.showSnackbar("تعذر حفظ البطاقة: ${result.exceptionOrNull()?.localizedMessage ?: ""}")
                }
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "بطاقة الطالب الرقمية (QR)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("student_id_card_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Luxury Academic Digital ID Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("digital_student_id_card"),
                    shape = RoundedCornerShape(26.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    border = BorderStroke(1.5.dp, RawajGold.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF280B42),
                                        RawajPlum,
                                        Color(0xFF3E1463)
                                    )
                                )
                            )
                    ) {
                        // Top Brand Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.5.dp, RawajGold),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    AppAssetImage(
                                        assetPath = AppImagePaths.LOGO_MARK,
                                        contentDescription = "شعار رواج Dart",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(4.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "مؤسسة وأكاديمية رواج Dart",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "OFFICIAL DIGITAL STUDENT ID",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RawajGold,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }
                            ApprovalStatusBadge(status = profile.statusEnum)
                        }

                        HorizontalDivider(
                            thickness = 1.5.dp,
                            color = RawajGold.copy(alpha = 0.55f)
                        )

                        // Identity Details
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = profile.fullName,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            if (profile.fullNameEn.isNotBlank()) {
                                Text(
                                    text = profile.fullNameEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.82f),
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Specialization Pill
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, RawajGold.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.School,
                                        contentDescription = null,
                                        tint = RawajGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "$specLabel ($specCode)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }
                            }

                            // Highlighted Unique Username Pill
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = RawajGold.copy(alpha = 0.18f),
                                border = BorderStroke(1.2.dp, RawajGold)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "اسم المستخدم الفريد (ID)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RawajGold
                                    )
                                    Text(
                                        text = profile.username,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        letterSpacing = 1.5.sp
                                    )
                                }
                            }

                            Spacer(Modifier.height(4.dp))

                            // Crisp QR Code Frame
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White,
                                border = BorderStroke(2.dp, RawajGold.copy(alpha = 0.7f)),
                                shadowElevation = 4.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Canvas(
                                        modifier = Modifier
                                            .size(196.dp)
                                            .aspectRatio(1f)
                                            .testTag("student_id_qr_canvas")
                                    ) {
                                        val cols = qrMatrix.width.coerceAtLeast(1)
                                        val rows = qrMatrix.height.coerceAtLeast(1)
                                        val cellW = size.width / cols
                                        val cellH = size.height / rows
                                        val qrInk = Color(0xFF210A38)
                                        for (y in 0 until rows) {
                                            for (x in 0 until cols) {
                                                if (qrMatrix.get(x, y)) {
                                                    drawRect(
                                                        color = qrInk,
                                                        topLeft = Offset(x * cellW, y * cellH),
                                                        size = Size(cellW + 0.5f, cellH + 0.5f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (profile.statusEnum == ApprovalStatus.APPROVED) {
                                                Icons.Default.VerifiedUser
                                            } else {
                                                Icons.Default.QrCode2
                                            },
                                            contentDescription = null,
                                            tint = if (profile.statusEnum == ApprovalStatus.APPROVED) RawajSuccess else RawajPlum,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "امسح الرمز للتحقق الفوري من الهوية",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF311B4F),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            // Footer stats row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                IdFooterMetric("الدروس", "$completedLessonsCount")
                                IdFooterMetric("المشاريع", "$completedProjectsCount")
                                IdFooterMetric("السلسلة", "${profile.streakDays} يوم")
                            }
                        }
                    }
                }

                // Actions: Share PNG / Save PNG / Copy Verification Payload
                Button(
                    onClick = {
                        scope.launch {
                            isExporting = true
                            val shareRes = withContext(Dispatchers.Default) {
                                runCatching {
                                    val bmp = renderStudentIdCardBitmap(
                                        context = context,
                                        profile = profile,
                                        qrPayload = qrPayload,
                                        completedLessonsCount = completedLessonsCount,
                                        completedProjectsCount = completedProjectsCount
                                    )
                                    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                                    val outFile = File(dir, StudentIdCardEngine.buildIdCardFileName(profile.username))
                                    FileOutputStream(outFile).use { fos ->
                                        bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
                                    }
                                    bmp.recycle()
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        outFile
                                    )
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "image/png"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "بطاقة الطالب الرقمية — ${profile.fullName} (${profile.username})"
                                        )
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    Intent.createChooser(intent, "مشاركة بطاقة الطالب الرقمية").apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                }
                            }
                            isExporting = false
                            shareRes.onSuccess { chooser ->
                                context.startActivity(chooser)
                            }.onFailure { err ->
                                snackbarHostState.showSnackbar("تعذر مشاركة البطاقة: ${err.localizedMessage ?: ""}")
                            }
                        }
                    },
                    enabled = !isExporting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("share_student_id_card_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("مشاركة البطاقة الرقمية (PNG)")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            savePngLauncher.launch(StudentIdCardEngine.buildIdCardFileName(profile.username))
                        },
                        enabled = !isExporting,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_student_id_card_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("حفظ كصورة")
                    }

                    OutlinedButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(qrPayload))
                            scope.launch {
                                snackbarHostState.showSnackbar("تم نسخ رمز التحقق الرقمي للحافظة")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("copy_student_qr_payload_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("نسخ رمز QR")
                    }
                }
            }
        }
    }
}

@Composable
private fun IdFooterMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = RawajGold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.78f)
        )
    }
}

private fun renderStudentIdCardBitmap(
    context: Context,
    profile: DiplomaStudent,
    qrPayload: String,
    completedLessonsCount: Int,
    completedProjectsCount: Int
): Bitmap {
    val width = 1080
    val height = 1520
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    // Outer card background gradient
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            intArrayOf(
                AndroidColor.parseColor("#24093C"),
                AndroidColor.parseColor("#4B1D78"),
                AndroidColor.parseColor("#351057")
            ),
            null,
            Shader.TileMode.CLAMP
        )
    }
    val cardRect = RectF(24f, 24f, width - 24f, height - 24f)
    canvas.drawColor(AndroidColor.parseColor("#180629"))
    canvas.drawRoundRect(cardRect, 52f, 52f, bgPaint)

    // Gold border
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = AndroidColor.parseColor("#D4A537")
    }
    canvas.drawRoundRect(cardRect, 52f, 52f, borderPaint)

    // Brand Logo (loaded from app/src/main/assets/images/logo/rawaj_logo_mark.png)
    runCatching {
        val logoRaw = AppAssetBitmapLoader.loadBitmap(context, AppImagePaths.LOGO_MARK)
        if (logoRaw != null) {
            val badgeSize = 140f
            val badgeLeft = (width - badgeSize) / 2f
            val badgeTop = 70f
            val badgeRect = RectF(badgeLeft, badgeTop, badgeLeft + badgeSize, badgeTop + badgeSize)
            val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(badgeRect, 28f, 28f, badgeBgPaint)
            val badgeStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.parseColor("#D4A537")
                style = Paint.Style.STROKE
                strokeWidth = 4f
            }
            canvas.drawRoundRect(badgeRect, 28f, 28f, badgeStrokePaint)

            val logoSize = 112
            val logoScaled = Bitmap.createScaledBitmap(logoRaw, logoSize, logoSize, true)
            canvas.drawBitmap(
                logoScaled,
                badgeLeft + (badgeSize - logoSize) / 2f,
                badgeTop + (badgeSize - logoSize) / 2f,
                null
            )
            if (logoScaled !== logoRaw) logoScaled.recycle()
            logoRaw.recycle()
        }
    }

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        textSize = 46f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("مؤسسة وأكاديمية رواج Dart", width / 2f, 266f, titlePaint)

    val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#E3B94F")
        textSize = 26f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("OFFICIAL DIGITAL STUDENT ID", width / 2f, 314f, subtitlePaint)

    // Divider
    val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#99D4A537")
        strokeWidth = 3f
    }
    canvas.drawLine(90f, 354f, width - 90f, 354f, dividerPaint)

    // Student Arabic & English Names
    val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        textSize = 54f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText(profile.fullName.take(36), width / 2f, 444f, namePaint)

    if (profile.fullNameEn.isNotBlank()) {
        val nameEnPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#E0D7EE")
            textSize = 34f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(profile.fullNameEn.take(40), width / 2f, 500f, nameEnPaint)
    }

    // Specialization & Status
    val specLabel = profile.specialization.trim().ifBlank { "دبلوم البرمجة Rawaj Dart" }
    val specCode = profile.specializationCode.trim().ifBlank {
        RegistrationEngine.getSpecializationPrefix(specLabel)
    }
    val specPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#F5DF9F")
        textSize = 34f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("$specLabel ($specCode)", width / 2f, 574f, specPaint)

    // Unique Username Box
    val idBoxRect = RectF(210f, 616f, width - 210f, 742f)
    val idBoxFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#33D4A537")
    }
    canvas.drawRoundRect(idBoxRect, 28f, 28f, idBoxFill)
    canvas.drawRoundRect(idBoxRect, 28f, 28f, borderPaint)

    val idTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        textSize = 56f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText(profile.username, width / 2f, 698f, idTextPaint)

    // White QR Frame + QR Bitmap
    val qrSize = 460
    val qrBoxLeft = (width - qrSize - 64) / 2f
    val qrBoxTop = 790f
    val qrFrameRect = RectF(qrBoxLeft, qrBoxTop, qrBoxLeft + qrSize + 64, qrBoxTop + qrSize + 64)
    val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.WHITE }
    canvas.drawRoundRect(qrFrameRect, 36f, 36f, whitePaint)

    val qrBitmap = StudentIdQrCodec.renderQrBitmap(qrPayload, sizePx = qrSize)
    canvas.drawBitmap(qrBitmap, qrBoxLeft + 32f, qrBoxTop + 32f, null)
    qrBitmap.recycle()

    // Status & Metrics Footer
    val statusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (profile.statusEnum == ApprovalStatus.APPROVED) {
            AndroidColor.parseColor("#7CE8A8")
        } else {
            AndroidColor.parseColor("#FFD166")
        }
        textSize = 32f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("الحالة: ${profile.statusEnum.labelAr}", width / 2f, 1372f, statusPaint)

    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#CCBFE0")
        textSize = 26f
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText(
        "الدروس: $completedLessonsCount  •  المشاريع: $completedProjectsCount  •  امسح رمز QR للتحقق",
        width / 2f,
        1434f,
        footerPaint
    )

    return bitmap
}
