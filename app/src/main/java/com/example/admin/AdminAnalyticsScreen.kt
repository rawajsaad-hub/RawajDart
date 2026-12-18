package com.example.admin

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AdminAccent
import com.example.ui.theme.AdminPrimary
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAnalyticsScreen(
    report: AdminAcademyAnalyticsReport,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var exportingPdf by remember { mutableStateOf(false) }

    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                exportingPdf = true
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val bytes = AdminAnalyticsPdfRenderer.renderToBytes(context, report)
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(bytes)
                        } ?: error("تعذر فتح ملف التصدير")
                    }
                }
                exportingPdf = false
                if (result.isSuccess) {
                    snackbarHostState.showSnackbar("تم تصدير التقرير التنفيذي (PDF) بنجاح ✓")
                } else {
                    snackbarHostState.showSnackbar(
                        "تعذر تصدير التقرير: ${result.exceptionOrNull()?.localizedMessage ?: ""}"
                    )
                }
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
                            text = "تحليلات الأكاديمية وتقارير الأداء",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "بيانات حية محدثة • ${report.generatedDateLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("admin_analytics_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة للوحة الإدارة"
                        )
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
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .testTag("admin_analytics_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Hero Executive Health Score + Export Actions
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(AdminPrimary, AdminAccent)
                                    )
                                )
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                AcademyHealthRing(
                                    score = report.academyHealthScore,
                                    modifier = Modifier.size(86.dp)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "مؤشر صحة وأداء الأكاديمية",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "محسوب تلقائياً من نسب القبول، تقدم المنهج، سرعة الاستجابة للتذاكر، وإشغال الورش المباشرة.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        createPdfLauncher.launch(
                                            AdminAnalyticsEngine.buildReportPdfFileName(report.generatedDateLabel)
                                        )
                                    },
                                    enabled = !exportingPdf,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = AdminPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_export_analytics_pdf_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PictureAsPdf,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (exportingPdf) "جارٍ التجهيز..." else "تصدير تقرير PDF",
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        clipboard.setText(
                                            AnnotatedString(AdminAnalyticsEngine.buildExecutiveSummaryText(report))
                                        )
                                        scope.launch {
                                            snackbarHostState.showSnackbar("تم نسخ الملخص التنفيذي للحافظة ✓")
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_copy_analytics_summary_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "نسخ الملخص",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Enrollment Funnel Card
                item {
                    AnalyticsSectionCard(
                        title = "قمع التسجيل والاعتماد الأكاديمي",
                        icon = Icons.Default.Groups,
                        accent = AdminPrimary
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStatBox("إجمالي الطلاب", "${report.totalStudents}", AdminPrimary, Modifier.weight(1f))
                            MiniStatBox("معتمدون", "${report.approvedStudents}", RawajSuccess, Modifier.weight(1f))
                            MiniStatBox("قيد الانتظار", "${report.pendingStudents}", RawajGold, Modifier.weight(1f))
                            MiniStatBox("نسبة القبول", "${report.approvalRatePercent}%", AdminAccent, Modifier.weight(1f))
                        }

                        if (report.totalStudents > 0) {
                            Spacer(Modifier.height(6.dp))
                            StackedFunnelBar(
                                approved = report.approvedStudents,
                                pending = report.pendingStudents,
                                rejectedOrDup = report.rejectedOrDuplicateStudents
                            )
                            Text(
                                text = "مكرر أو مرفوض: ${report.rejectedOrDuplicateStudents} طالب • الطلاب النشطون (Streak): ${report.activeStreakStudentsCount} • المؤهلون للتخرج: ${report.graduationReadyCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 3. Curriculum Progress & Tiers
                item {
                    AnalyticsSectionCard(
                        title = "تقدم المنهج ومستويات الإنجاز",
                        icon = Icons.Default.School,
                        accent = AdminAccent
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStatBox(
                                "متوسط الدروس",
                                "${report.avgLessonsPerStudent}/${report.totalCurriculumLessons}",
                                AdminPrimary,
                                Modifier.weight(1f)
                            )
                            MiniStatBox(
                                "متوسط المشاريع",
                                "${report.avgProjectsPerStudent}",
                                RawajCyan,
                                Modifier.weight(1f)
                            )
                            MiniStatBox(
                                "مهام التقييم",
                                "${report.totalAssessmentsCount}",
                                RawajGold,
                                Modifier.weight(1f)
                            )
                        }

                        Spacer(Modifier.height(4.dp))
                        report.progressTiers.forEach { tier ->
                            ProgressBarRow(
                                label = tier.labelAr,
                                trailingText = "${tier.count} طالب (${tier.sharePercent}%)",
                                fraction = tier.sharePercent / 100f,
                                barColor = AdminAccent
                            )
                        }
                    }
                }

                // 4. Specializations Distribution
                item {
                    AnalyticsSectionCard(
                        title = "توزيع الطلاب حسب التخصصات",
                        icon = Icons.Default.Analytics,
                        accent = RawajCyan
                    ) {
                        if (report.specializations.isEmpty()) {
                            Text(
                                text = "لا توجد تسجيلات طلاب لعرض توزيع التخصصات بعد.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            report.specializations.forEach { spec ->
                                ProgressBarRow(
                                    label = spec.nameAr,
                                    trailingText = "${spec.count} (${spec.sharePercent}%)",
                                    fraction = spec.sharePercent / 100f,
                                    barColor = RawajCyan
                                )
                            }
                        }
                    }
                }

                // 5. Operations Pulse (Projects, Support Tickets, Live Workshops)
                item {
                    AnalyticsSectionCard(
                        title = "نبض التشغيل (المشاريع، الدعم، الورش)",
                        icon = Icons.Default.SupportAgent,
                        accent = RawajGold
                    ) {
                        OperationPulseRow(
                            icon = Icons.Default.FolderCopy,
                            tint = AdminPrimary,
                            title = "المشاريع التطبيقية (${report.totalProjects})",
                            subtitle = "متميزة: ${report.featuredProjects} • منشورة للعامة: ${report.publicProjects} • تحتاج تعديل: ${report.needsRevisionProjects}"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                        OperationPulseRow(
                            icon = Icons.Default.SupportAgent,
                            tint = RawajGold,
                            title = "تذاكر الدعم الأكاديمي (${report.totalTickets})",
                            subtitle = "مفتوحة: ${report.openTickets} • تمت الإجابة/الإغلاق: ${report.answeredOrClosedTickets} • نسبة الاستجابة: ${report.supportResolutionRatePercent}%"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                        OperationPulseRow(
                            icon = Icons.Default.CalendarMonth,
                            tint = AdminAccent,
                            title = "الورش المباشرة (${report.totalWorkshops})",
                            subtitle = "نشطة (قادمة/مباشرة): ${report.liveOrUpcomingWorkshops} • الحجوزات: ${report.totalWorkshopRsvps}/${report.totalWorkshopCapacity} (إشغال ${report.workshopOccupancyPercent}%)"
                        )
                    }
                }

                // 6. Top 5 Active Students
                item {
                    AnalyticsSectionCard(
                        title = "أبرز 5 طلاب نشاطاً وتقدماً",
                        icon = Icons.Default.EmojiEvents,
                        accent = RawajGold
                    ) {
                        if (report.topStudents.isEmpty()) {
                            Text(
                                text = "لا توجد بيانات نشاط طلابية حتى الآن.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            report.topStudents.forEachIndexed { idx, student ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (idx == 0) RawajGold else AdminPrimary.copy(alpha = 0.15f),
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "${idx + 1}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (idx == 0) Color.White else AdminPrimary
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = buildString {
                                                    append(student.fullName)
                                                    if (student.username.isNotBlank()) append(" (@${student.username})")
                                                },
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${student.completedLessons} درس • ${student.completedProjects} مشروع • ${student.specialization}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (student.streakDays > 0) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.LocalFireDepartment,
                                                    contentDescription = null,
                                                    tint = RawajGold,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                    text = "${student.streakDays}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = RawajGold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun AcademyHealthRing(
    score: Int,
    modifier: Modifier = Modifier
) {
    val clamped = score.coerceIn(0, 100)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = Color.White.copy(alpha = 0.22f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            drawArc(
                color = Color.White,
                startAngle = -90f,
                sweepAngle = (clamped / 100f) * 360f,
                useCenter = false,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$clamped%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = "الصحة",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun AnalyticsSectionCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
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
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier
                            .padding(7.dp)
                            .size(18.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = AdminPrimary
                )
            }
            content()
        }
    }
}

@Composable
private fun MiniStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.08f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StackedFunnelBar(
    approved: Int,
    pending: Int,
    rejectedOrDup: Int
) {
    val total = (approved + pending + rejectedOrDup).coerceAtLeast(1)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (approved > 0) {
            Box(
                modifier = Modifier
                    .weight(approved.toFloat() / total)
                    .fillMaxSize()
                    .background(RawajSuccess)
            )
        }
        if (pending > 0) {
            Box(
                modifier = Modifier
                    .weight(pending.toFloat() / total)
                    .fillMaxSize()
                    .background(RawajGold)
            )
        }
        if (rejectedOrDup > 0) {
            Box(
                modifier = Modifier
                    .weight(rejectedOrDup.toFloat() / total)
                    .fillMaxSize()
                    .background(RawajError)
            )
        }
    }
}

@Composable
private fun ProgressBarRow(
    label: String,
    trailingText: String,
    fraction: Float,
    barColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { fraction.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50)),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun OperationPulseRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = tint.copy(alpha = 0.12f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier
                    .padding(8.dp)
                    .size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = AdminPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
