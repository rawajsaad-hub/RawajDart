package com.example.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DiplomaStudent
import com.example.ui.theme.AdminAccent
import com.example.ui.theme.AdminPrimary
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajErrorContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer

@Composable
fun AdminSpecializationAnalyticsCard(
    summary: RosterAnalyticsSummary,
    onQuickExportSpecialization: (String) -> Unit,
    onOpenExportDialog: () -> Unit,
    onCopySummaryReport: () -> Unit,
    onOpenQrVerifier: () -> Unit
) {
    var expanded by remember { mutableStateOf(true) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_roster_analytics_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, AdminPrimary.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AdminPrimary.copy(alpha = 0.12f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TableChart,
                            contentDescription = null,
                            tint = AdminPrimary,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "إحصاءات التخصصات وتصدير الكشوف",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AdminPrimary
                        )
                        Text(
                            text = "تصدير CSV جاهز لـ Excel وGoogle Sheets",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.testTag("toggle_roster_analytics_expand")
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "طي إحصاءات التخصصات" else "عرض إحصاءات التخصصات",
                        tint = AdminPrimary
                    )
                }
            }

            // Summary KPI badges row (Accepted / Duplicates & Rate / Specializations)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RosterStatChip(
                    label = "المقبولون",
                    value = "${summary.acceptedCount}",
                    containerColor = RawajSuccessContainer,
                    contentColor = RawajSuccess,
                    modifier = Modifier.weight(1f)
                )
                RosterStatChip(
                    label = "المكرر (${summary.duplicateRatePercent}%)",
                    value = "${summary.duplicateCount}",
                    containerColor = if (summary.duplicateCount > 0) RawajErrorContainer else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (summary.duplicateCount > 0) RawajError else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                RosterStatChip(
                    label = "التخصصات",
                    value = "${summary.specializationBreakdown.size}",
                    containerColor = RawajGoldContainer,
                    contentColor = RawajGold,
                    modifier = Modifier.weight(1f)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (summary.specializationBreakdown.isEmpty()) {
                        Text(
                            text = "ستظهر إحصاءات التخصصات تلقائياً فور تسجيل أول طالب.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        val denominator = summary.acceptedCount.coerceAtLeast(1).toFloat()
                        summary.specializationBreakdown.forEach { item ->
                            val ratio = (item.totalCount / denominator).coerceIn(0f, 1f)
                            val percent = (ratio * 100).toInt()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = AdminPrimary.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = item.code,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = AdminPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.specialization,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "${item.totalCount} ($percent%)",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = AdminPrimary
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { ratio },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = AdminAccent,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    Text(
                                        text = "مفعل: ${item.approvedCount} • مراجعة: ${item.pendingCount}" +
                                            if (item.rejectedCount > 0) " • مرفوض: ${item.rejectedCount}" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onQuickExportSpecialization(item.specialization) },
                                    modifier = Modifier.testTag("quick_export_spec_${item.code}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FileDownload,
                                        contentDescription = "تصدير كشف ${item.specialization}",
                                        tint = AdminPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenExportDialog,
                            enabled = summary.totalRegistrations > 0,
                            colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.35f)
                                .height(48.dp)
                                .testTag("admin_open_export_dialog_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "تصدير CSV",
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = onCopySummaryReport,
                            enabled = summary.totalRegistrations > 0,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_copy_roster_summary_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "نسخ التقرير",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenQrVerifier,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AdminPrimary.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_open_qr_verifier_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = AdminPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "التحقق الفوري من بطاقة الطالب (مسح QR)",
                            color = AdminPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RosterStatChip(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AdminRosterExportDialog(
    allStudents: List<DiplomaStudent>,
    currentFilteredStudents: List<DiplomaStudent>,
    summary: RosterAnalyticsSummary,
    initialScope: RosterExportScope,
    onDismiss: () -> Unit,
    onShareCsv: (scope: RosterExportScope, rows: List<DiplomaStudent>, fileName: String) -> Unit,
    onSaveCsvToDevice: (scope: RosterExportScope, rows: List<DiplomaStudent>, fileName: String) -> Unit
) {
    var selectedScope by remember(initialScope) { mutableStateOf(initialScope) }

    val scopeOptions = remember(summary, currentFilteredStudents.size, allStudents.size) {
        buildList {
            add(RosterExportScope.AllAccepted)
            add(RosterExportScope.CurrentFilter)
            summary.specializationBreakdown.forEach { spec ->
                add(RosterExportScope.BySpecialization(spec.specialization))
            }
            if (summary.duplicateCount > 0) {
                add(RosterExportScope.DuplicatesOnly)
            }
            add(RosterExportScope.AllStudents)
        }
    }

    val selectedRows = remember(selectedScope, allStudents, currentFilteredStudents) {
        StudentRosterExporter.filterForExport(
            allStudents = allStudents,
            scope = selectedScope,
            currentFiltered = currentFilteredStudents
        )
    }
    val previewFileName = remember(selectedScope) {
        StudentRosterExporter.buildExportFileName(selectedScope)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Analytics,
                contentDescription = null,
                tint = AdminPrimary
            )
        },
        title = {
            Text(
                text = "تصدير كشوف الطلاب (CSV)",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 390.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "اختر النطاق المطلوب تصديره (ملف UTF-8 متوافق مع Excel وGoogle Sheets باللغة العربية):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                scopeOptions.forEach { option ->
                    val count = StudentRosterExporter.filterForExport(
                        allStudents = allStudents,
                        scope = option,
                        currentFiltered = currentFilteredStudents
                    ).size
                    val isSelected = selectedScope == option
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) AdminPrimary.copy(alpha = 0.1f) else Color.Transparent,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) AdminPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedScope = option }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedScope = option }
                            )
                            Text(
                                text = option.labelAr(),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = AdminPrimary
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "اسم الملف: $previewFileName",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "عدد السجلات المحددة: ${selectedRows.size} طالب",
                            style = MaterialTheme.typography.labelSmall,
                            color = AdminPrimary
                        )
                    }
                }

                if (selectedRows.isEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = RawajError,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "لا توجد سجلات في هذا النطاق للتصدير.",
                            style = MaterialTheme.typography.labelSmall,
                            color = RawajError
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = { onShareCsv(selectedScope, selectedRows, previewFileName) },
                    enabled = selectedRows.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("export_dialog_share_csv_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.IosShare,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("مشاركة / فتح في Sheets أو Excel", color = Color.White)
                }

                OutlinedButton(
                    onClick = { onSaveCsvToDevice(selectedScope, selectedRows, previewFileName) },
                    enabled = selectedRows.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("export_dialog_save_csv_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.FileDownload,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("حفظ ملف CSV على الجهاز")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("export_dialog_close_button")
            ) {
                Text("إغلاق")
            }
        }
    )
}
