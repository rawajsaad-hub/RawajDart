package com.example.admin

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.model.ApprovalStatus
import com.example.data.model.DiplomaStudent
import com.example.data.registration.RegistrationEngine
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface RosterExportScope {
    data object CurrentFilter : RosterExportScope
    data object AllAccepted : RosterExportScope
    data class BySpecialization(val specialization: String) : RosterExportScope
    data object DuplicatesOnly : RosterExportScope
    data object AllStudents : RosterExportScope

    fun labelAr(): String = when (this) {
        CurrentFilter -> "الكشف حسب التصفية الحالية"
        AllAccepted -> "جميع المقبولين (بدون المكرر)"
        is BySpecialization -> "تخصص: $specialization"
        DuplicatesOnly -> "سجل الطلبات المكررة فقط"
        AllStudents -> "السجل الكامل (شامل المكرر)"
    }
}

data class SpecializationBreakdownItem(
    val specialization: String,
    val code: String,
    val totalCount: Int,
    val approvedCount: Int,
    val pendingCount: Int,
    val rejectedCount: Int
)

data class RosterAnalyticsSummary(
    val totalRegistrations: Int,
    val acceptedCount: Int,
    val approvedCount: Int,
    val pendingCount: Int,
    val duplicateCount: Int,
    val rejectedCount: Int,
    val duplicateRatePercent: Int,
    val specializationBreakdown: List<SpecializationBreakdownItem>
)

object StudentRosterExporter {

    private val csvHeaders = listOf(
        "م",
        "الاسم الرباعي بالعربي",
        "الاسم الرباعي بالإنجليزي",
        "رقم واتس اب فعال مع مرمز البلد",
        "البريد الإلكتروني",
        "التليجرام",
        "التخصص",
        "رمز التخصص",
        "اسم المستخدم الفريد",
        "حالة التسجيل",
        "سبب التكرار",
        "الدروس المكتملة",
        "المشاريع المكتملة",
        "الاختبارات المجتازة",
        "سلسلة الأيام",
        "تاريخ التسجيل",
        "ملاحظة الإدارة"
    )

    fun computeAnalytics(students: List<DiplomaStudent>): RosterAnalyticsSummary {
        val total = students.size
        val duplicateCount = students.count { it.statusEnum == ApprovalStatus.DUPLICATE }
        val approvedCount = students.count { it.statusEnum == ApprovalStatus.APPROVED }
        val pendingCount = students.count { it.statusEnum == ApprovalStatus.PENDING }
        val rejectedCount = students.count { it.statusEnum == ApprovalStatus.REJECTED }
        val acceptedCount = total - duplicateCount
        val duplicateRate = if (total > 0) ((duplicateCount * 100.0) / total).toInt() else 0

        val breakdown = students
            .filter { it.statusEnum != ApprovalStatus.DUPLICATE }
            .groupBy { it.specialization.trim().ifBlank { "غير محدد" } }
            .map { (spec, group) ->
                val resolvedCode = group.firstNotNullOfOrNull { s ->
                    s.specializationCode.trim().takeIf { it.isNotEmpty() }
                } ?: if (spec == "غير محدد") "RD" else RegistrationEngine.getSpecializationPrefix(spec)
                SpecializationBreakdownItem(
                    specialization = spec,
                    code = resolvedCode,
                    totalCount = group.size,
                    approvedCount = group.count { it.statusEnum == ApprovalStatus.APPROVED },
                    pendingCount = group.count { it.statusEnum == ApprovalStatus.PENDING },
                    rejectedCount = group.count { it.statusEnum == ApprovalStatus.REJECTED }
                )
            }
            .sortedByDescending { it.totalCount }

        return RosterAnalyticsSummary(
            totalRegistrations = total,
            acceptedCount = acceptedCount,
            approvedCount = approvedCount,
            pendingCount = pendingCount,
            duplicateCount = duplicateCount,
            rejectedCount = rejectedCount,
            duplicateRatePercent = duplicateRate,
            specializationBreakdown = breakdown
        )
    }

    fun filterForExport(
        allStudents: List<DiplomaStudent>,
        scope: RosterExportScope,
        currentFiltered: List<DiplomaStudent>
    ): List<DiplomaStudent> {
        return when (scope) {
            RosterExportScope.CurrentFilter -> currentFiltered
            RosterExportScope.AllAccepted -> allStudents.filter { it.statusEnum != ApprovalStatus.DUPLICATE }
            is RosterExportScope.BySpecialization -> allStudents.filter {
                it.statusEnum != ApprovalStatus.DUPLICATE &&
                    it.specialization.trim().ifBlank { "غير محدد" }.equals(scope.specialization.trim(), ignoreCase = true)
            }
            RosterExportScope.DuplicatesOnly -> allStudents.filter { it.statusEnum == ApprovalStatus.DUPLICATE }
            RosterExportScope.AllStudents -> allStudents
        }
    }

    /**
     * Generates an Excel/Google Sheets compatible UTF-8 CSV (with optional UTF-8 BOM for Arabic text).
     */
    fun generateCsv(
        students: List<DiplomaStudent>,
        includeUtf8Bom: Boolean = true
    ): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val sb = StringBuilder()
        if (includeUtf8Bom) {
            sb.append('\uFEFF')
        }
        sb.appendLine(csvHeaders.joinToString(",") { escapeCsvCell(it, neutralizeFormula = false) })

        students.forEachIndexed { index, student ->
            val createdStr = student.createdAt?.toDate()?.let { dateFormat.format(it) }.orEmpty()
            val specTitle = student.specialization.trim().ifBlank { "غير محدد" }
            val specCode = student.specializationCode.trim().ifBlank {
                if (specTitle == "غير محدد") "RD" else RegistrationEngine.getSpecializationPrefix(specTitle)
            }
            val row = listOf(
                (index + 1).toString(),
                student.fullName.trim(),
                student.fullNameEn.trim(),
                student.whatsapp.trim(),
                student.email.trim(),
                student.telegram.trim(),
                specTitle,
                specCode,
                student.username.trim(),
                student.statusEnum.labelAr,
                student.duplicateReason.orEmpty().trim(),
                student.completedLessons.size.toString(),
                student.completedProjects.size.toString(),
                student.passedLevelQuizzes.size.toString(),
                student.streakDays.toString(),
                createdStr,
                student.adminNote.orEmpty().trim()
            )
            sb.appendLine(row.joinToString(",") { escapeCsvCell(it, neutralizeFormula = true) })
        }
        return sb.toString()
    }

    fun escapeCsvCell(raw: String, neutralizeFormula: Boolean = true): String {
        val cleaned = raw.replace("\r\n", "\n").replace("\r", "\n")
        val safe = if (
            neutralizeFormula &&
            cleaned.isNotEmpty() &&
            cleaned[0] in charArrayOf('=', '+', '-', '@', '\t')
        ) {
            "'$cleaned"
        } else {
            cleaned
        }
        val needsQuotes = safe.contains(',') || safe.contains('"') || safe.contains('\n')
        return if (needsQuotes) {
            "\"${safe.replace("\"", "\"\"")}\""
        } else {
            safe
        }
    }

    fun buildExportFileName(
        scope: RosterExportScope,
        timestampMillis: Long = System.currentTimeMillis()
    ): String {
        val dateStamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestampMillis))
        val suffix = when (scope) {
            RosterExportScope.CurrentFilter -> "filtered"
            RosterExportScope.AllAccepted -> "accepted"
            is RosterExportScope.BySpecialization -> {
                val code = RegistrationEngine.getSpecializationPrefix(scope.specialization)
                "spec_$code"
            }
            RosterExportScope.DuplicatesOnly -> "duplicates"
            RosterExportScope.AllStudents -> "all"
        }
        return "rawaj_dart_${suffix}_$dateStamp.csv"
    }

    fun buildShareableAnalyticsSummary(summary: RosterAnalyticsSummary): String {
        return buildString {
            appendLine("📊 تقرير تسجيلات دبلوم Rawaj Dart")
            appendLine("• إجمالي الطلبات: ${summary.totalRegistrations}")
            appendLine("• المقبولون (غير مكرر): ${summary.acceptedCount} (مفعل: ${summary.approvedCount} | قيد المراجعة: ${summary.pendingCount})")
            appendLine("• الطلبات المكررة: ${summary.duplicateCount} (${summary.duplicateRatePercent}%)")
            if (summary.rejectedCount > 0) {
                appendLine("• المرفوضون: ${summary.rejectedCount}")
            }
            if (summary.specializationBreakdown.isNotEmpty()) {
                appendLine()
                appendLine("🎓 توزيع التخصصات:")
                summary.specializationBreakdown.forEach { item ->
                    appendLine("- ${item.specialization} (${item.code}): ${item.totalCount} طالب (مفعل ${item.approvedCount} / مراجعة ${item.pendingCount})")
                }
            }
        }.trim()
    }

    fun shareCsvViaFileProvider(
        context: Context,
        csvContent: String,
        fileName: String,
        chooserTitle: String
    ): Result<Unit> {
        return runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, fileName)
            file.writeText(csvContent, Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, fileName)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }
}
