package com.example

import com.example.data.curriculum.DartAssessments
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.FlutterCurriculum
import com.example.data.curriculum.GamificationSummary
import com.example.data.curriculum.StudyAnalyticsEngine
import com.example.data.model.ApprovalStatus
import com.example.data.model.DiplomaStudent
import com.example.data.registration.AcademicTranscriptEngine
import com.example.data.registration.ParsedQrInput
import com.example.data.registration.StudentIdCardEngine
import com.example.data.registration.StudentVerificationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AcademicTranscriptEngineTest {

    private fun sampleApprovedStudent(): DiplomaStudent = DiplomaStudent(
        id = "uid_100",
        userId = "uid_100",
        fullName = "سعد محمد الرواج",
        fullNameEn = "Saad Mohammed Al-Rawaj",
        email = "saad@example.com",
        whatsapp = "+967770000111",
        specialization = "Flutter",
        specializationCode = "FL",
        username = "FL-2026-1001",
        approvalStatus = ApprovalStatus.APPROVED.raw
    )

    @Test
    fun certificateQrPayload_roundTripsAndVerifiesAgainstRoster() {
        val student = sampleApprovedStudent()
        val payload = StudentIdCardEngine.buildCertificateQrPayload(
            serial = "RF-UID100",
            username = student.username,
            trackCode = "FLUTTER"
        )

        val parsed = StudentIdCardEngine.parseQrInput(payload)
        assertTrue(parsed is ParsedQrInput.SignedCertificateQr)
        val cert = parsed as ParsedQrInput.SignedCertificateQr
        assertTrue(cert.checksumValid)
        assertEquals("RF-UID100", cert.payload.serial)
        assertEquals("FL-2026-1001", cert.payload.username)
        assertEquals("FLUTTER", cert.payload.trackCode)

        val result = StudentIdCardEngine.verifyAgainstRoster(payload, listOf(student))
        assertTrue(result is StudentVerificationResult.VerifiedApproved)
        val approved = result as StudentVerificationResult.VerifiedApproved
        assertTrue(approved.verifiedViaSignedQr)
        assertEquals("RF-UID100", approved.verifiedSerial)
        assertTrue(approved.verifiedCredentialLabelAr.orEmpty().contains("Flutter"))
    }

    @Test
    fun certificateQrPayload_detectsTamperedChecksum() {
        val student = sampleApprovedStudent()
        val tampered = "RAWAJ-CERT|v1|RF-UID100|FL-2026-1001|FLUTTER|DEADBEEF"

        val parsed = StudentIdCardEngine.parseQrInput(tampered)
        assertTrue(parsed is ParsedQrInput.SignedCertificateQr)
        assertFalse((parsed as ParsedQrInput.SignedCertificateQr).checksumValid)

        val result = StudentIdCardEngine.verifyAgainstRoster(tampered, listOf(student))
        assertTrue(result is StudentVerificationResult.TamperedQr)
    }

    @Test
    fun buildReport_computesProgressHonorStandingAndSignedTranscriptQr() {
        val student = sampleApprovedStudent()
        val allDartLessons = DartCurriculum.allLessons.map { it.id }.toSet()
        val allFlutterLessons = FlutterCurriculum.allLessons.map { it.id }.toSet()
        val allProjects = (
            DartCurriculum.levelProjects.values.map { it.id } +
                DartCurriculum.diplomaCapstone.id +
                FlutterCurriculum.levelProjects.values.map { it.id } +
                FlutterCurriculum.diplomaCapstone.id
            ).toSet()
        val allQuizzes = (
            DartAssessments.levelQuizzes.values.map { it.id } +
                FlutterCurriculum.levelQuizzes.values.map { it.id }
            ).toSet()

        val analytics = StudyAnalyticsEngine.compute(
            completedLessons = allDartLessons + allFlutterLessons,
            completedProjects = allProjects,
            passedLevelQuizzes = allQuizzes,
            dartLessonsByLevel = DartCurriculum.lessonsByLevel,
            flutterLessonsByLevel = FlutterCurriculum.lessonsByLevel,
            masteredInterviewIds = setOf("iv_1", "iv_2"),
            interviewAiScores = emptyMap(),
            flashcardReviews = emptyMap(),
            notes = emptyList(),
            bookmarkedCheatSheetIds = emptySet()
        )
        val gamification = GamificationSummary(
            totalXp = 2400,
            rankTitleAr = "مهندس دبلوم",
            effectiveStreakDays = 14,
            storedStreakDays = 14,
            lastActivityEpochDay = 20800L,
            isActiveToday = true,
            unlockedBadgesCount = 8,
            totalBadgesCount = 10,
            badges = emptyList()
        )

        val report = AcademicTranscriptEngine.buildReport(
            profile = student,
            completedLessons = allDartLessons + allFlutterLessons,
            completedProjects = allProjects,
            passedLevelQuizzes = allQuizzes,
            dartLessonsByLevel = DartCurriculum.lessonsByLevel,
            gamificationSummary = gamification,
            analyticsSummary = analytics,
            masteredInterviewCount = 2,
            issueDateLabel = "2026/12/17"
        )

        assertEquals(100, report.overallPercent)
        assertEquals("امتياز مع مرتبة الشرف", report.honorStandingAr)
        assertTrue(report.dartCapstoneCompleted)
        assertTrue(report.flutterCapstoneCompleted)
        assertEquals(3, report.dartLevels.size)
        assertEquals(3, report.flutterLevels.size)

        val verifyResult = StudentIdCardEngine.verifyAgainstRoster(
            report.verificationQrPayload,
            listOf(student)
        )
        assertTrue(verifyResult is StudentVerificationResult.VerifiedApproved)
        val approved = verifyResult as StudentVerificationResult.VerifiedApproved
        assertTrue(approved.verifiedCredentialLabelAr.orEmpty().contains("كشف الدرجات"))

        val cv = AcademicTranscriptEngine.buildPortfolioCvSummary(report)
        assertTrue(cv.contains(student.username))
        assertTrue(cv.contains(report.transcriptSerial))
        assertTrue(cv.contains("RAWAJ-CERT|v1|"))

        assertEquals(
            "rawaj_transcript_fl-2026-1001.pdf",
            AcademicTranscriptEngine.buildTranscriptPdfFileName(student.username)
        )
    }
}
