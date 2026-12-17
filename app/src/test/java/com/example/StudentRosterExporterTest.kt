package com.example

import com.example.admin.RosterExportScope
import com.example.admin.StudentRosterExporter
import com.example.data.model.ApprovalStatus
import com.example.data.model.DiplomaStudent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentRosterExporterTest {

    private fun sampleStudents(): List<DiplomaStudent> = listOf(
        DiplomaStudent(
            id = "u1",
            userId = "u1",
            fullName = "أحمد محمد علي",
            fullNameEn = "Ahmed Mohammed Ali",
            email = "ahmed@rawaj.dev",
            whatsapp = "+967770001111",
            telegram = "@ahmed",
            specialization = "تطوير تطبيقات Flutter",
            specializationCode = "FL",
            username = "FL-2026-1001",
            approvalStatus = ApprovalStatus.APPROVED.raw,
            completedLessons = listOf("b1", "b2"),
            completedProjects = listOf("p1"),
            streakDays = 5L
        ),
        DiplomaStudent(
            id = "u2",
            userId = "u2",
            fullName = "سارة خالد",
            fullNameEn = "Sara Khalid",
            email = "sara@rawaj.dev",
            whatsapp = "+967770002222",
            specialization = "علوم الحاسوب",
            specializationCode = "CS",
            username = "CS-2026-1002",
            approvalStatus = ApprovalStatus.PENDING.raw
        ),
        DiplomaStudent(
            id = "u3",
            userId = "u3",
            fullName = "علي حسن",
            fullNameEn = "Ali Hasan",
            email = "ali@rawaj.dev",
            whatsapp = "+967770003333",
            specialization = "تطوير تطبيقات Flutter",
            specializationCode = "FL",
            username = "FL-2026-1003",
            approvalStatus = ApprovalStatus.PENDING.raw
        ),
        DiplomaStudent(
            id = "u4",
            userId = "u4",
            fullName = "أحمد محمد علي",
            fullNameEn = "Ahmed Mohammed Ali",
            email = "ahmed@rawaj.dev",
            whatsapp = "+967770001111",
            specialization = "تطوير تطبيقات Flutter",
            specializationCode = "FL",
            username = "",
            approvalStatus = ApprovalStatus.DUPLICATE.raw,
            duplicateReason = "البريد الإلكتروني"
        )
    )

    @Test
    fun analyticsComputesSpecializationCountsAndDuplicateRate() {
        val summary = StudentRosterExporter.computeAnalytics(sampleStudents())
        assertEquals(4, summary.totalRegistrations)
        assertEquals(3, summary.acceptedCount)
        assertEquals(1, summary.approvedCount)
        assertEquals(2, summary.pendingCount)
        assertEquals(1, summary.duplicateCount)
        assertEquals(25, summary.duplicateRatePercent)

        assertEquals(2, summary.specializationBreakdown.size)
        val flutterGroup = summary.specializationBreakdown.first()
        assertEquals("تطوير تطبيقات Flutter", flutterGroup.specialization)
        assertEquals("FL", flutterGroup.code)
        assertEquals(2, flutterGroup.totalCount)
        assertEquals(1, flutterGroup.approvedCount)
        assertEquals(1, flutterGroup.pendingCount)
    }

    @Test
    fun exportScopesFilterAccurately() {
        val all = sampleStudents()
        assertEquals(3, StudentRosterExporter.filterForExport(all, RosterExportScope.AllAccepted, emptyList()).size)
        assertEquals(1, StudentRosterExporter.filterForExport(all, RosterExportScope.DuplicatesOnly, emptyList()).size)
        assertEquals(4, StudentRosterExporter.filterForExport(all, RosterExportScope.AllStudents, emptyList()).size)
        assertEquals(
            2,
            StudentRosterExporter.filterForExport(
                all,
                RosterExportScope.BySpecialization("تطوير تطبيقات Flutter"),
                emptyList()
            ).size
        )
    }

    @Test
    fun csvGenerationIncludesUtf8BomEscapesQuotesAndNeutralizesFormulas() {
        val studentWithFormula = sampleStudents().first().copy(
            adminNote = "=SUM(A1:A2), \"ملاحظة مهمة\""
        )
        val csv = StudentRosterExporter.generateCsv(listOf(studentWithFormula), includeUtf8Bom = true)
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("الاسم الرباعي بالعربي"))
        assertTrue(csv.contains("FL-2026-1001"))
        // Phone starting with '+' and formula starting with '=' are neutralized with leading apostrophe
        assertTrue(csv.contains("'+967770001111"))
        assertTrue(csv.contains("\"'=SUM(A1:A2), \"\"ملاحظة مهمة\"\"\""))
        assertFalse(csv.contains("\"=SUM"))
    }

    @Test
    fun exportFileNameAndSummaryReportFormatCleanly() {
        val fileName = StudentRosterExporter.buildExportFileName(
            RosterExportScope.BySpecialization("علوم الحاسوب"),
            timestampMillis = 1797465600000L
        )
        assertTrue(fileName.startsWith("rawaj_dart_spec_CS_"))
        assertTrue(fileName.endsWith(".csv"))

        val report = StudentRosterExporter.buildShareableAnalyticsSummary(
            StudentRosterExporter.computeAnalytics(sampleStudents())
        )
        assertTrue(report.contains("تطوير تطبيقات Flutter"))
        assertTrue(report.contains("25%"))
    }
}
