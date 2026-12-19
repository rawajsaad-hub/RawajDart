package com.example

import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.MultiTrackCurriculum
import com.example.data.model.ApprovalStatus
import com.example.data.model.DiplomaStudent
import com.example.data.registration.DiplomaCertificateEngine
import com.example.data.registration.StudentIdCardEngine
import com.example.data.registration.StudentVerificationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DiplomaCertificateEngineTest {

    private fun approvedStudent(uid: String = "student99887766", username: String = "RAW_CODE_01") =
        DiplomaStudent(
            userId = uid,
            fullName = "سعد محمد",
            fullNameEn = "Saad Mohammed",
            username = username,
            email = "student@rawajcode.dev",
            specialization = "Python",
            specializationCode = "PY",
            approvalStatus = ApprovalStatus.APPROVED.raw
        )

    @Test
    fun allEightDiplomasHaveUniquePrefixesAndValidMetadata() {
        val student = approvedStudent()
        val summaries = DiplomaCertificateEngine.buildAllTrackSummaries(
            completedLessons = emptySet(),
            completedProjects = emptySet(),
            diplomaProfile = student
        )

        assertEquals(8, summaries.size)
        assertEquals(DiplomaTrack.entries.toSet(), summaries.map { it.track }.toSet())

        val prefixes = summaries.map { it.serialPrefix }
        assertEquals(8, prefixes.distinct().size)

        val pngFiles = summaries.map { it.pngFileName }
        assertEquals(8, pngFiles.distinct().size)

        summaries.forEach { summary ->
            assertTrue("Lessons count > 0 for ${summary.track}", summary.totalLessonsCount > 0)
            assertEquals("4 projects for ${summary.track}", 4, summary.totalProjectsCount)
            assertTrue(summary.certificateHeadingAr.isNotBlank())
            assertTrue(summary.certificateStatementAr.isNotBlank())
            assertTrue(summary.certificateSerial.startsWith("${summary.serialPrefix}-"))
            assertFalse(summary.isCurriculumCompleted)
            assertFalse(summary.isOfficialCertified)
        }
    }

    @Test
    fun completingSingleDiplomaCertifiesOnlyThatDiplomaIndependently() {
        val student = approvedStudent()
        val pythonLessons = MultiTrackCurriculum.allLessons(DiplomaTrack.PYTHON).map { it.id }.toSet()
        val pythonProjects = MultiTrackCurriculum.levelProjects(DiplomaTrack.PYTHON).values.map { it.id }.toSet() +
            MultiTrackCurriculum.diplomaCapstone(DiplomaTrack.PYTHON).id

        val summaries = DiplomaCertificateEngine.buildAllTrackSummaries(
            completedLessons = pythonLessons,
            completedProjects = pythonProjects,
            diplomaProfile = student
        )

        val pythonSummary = summaries.first { it.track == DiplomaTrack.PYTHON }
        assertTrue(pythonSummary.isCurriculumCompleted)
        assertTrue(pythonSummary.isOfficialCertified)
        assertEquals(100, pythonSummary.progressPercent)
        assertEquals("RP-STUDENT9", pythonSummary.certificateSerial)

        summaries.filter { it.track != DiplomaTrack.PYTHON }.forEach { other ->
            assertFalse("${other.track} should remain uncompleted", other.isCurriculumCompleted)
            assertFalse("${other.track} should remain uncertified", other.isOfficialCertified)
        }
    }

    @Test
    fun pendingOrGuestStudentCannotBeOfficiallyCertifiedEvenAfterCompletingCurriculum() {
        val bootstrapLessons = MultiTrackCurriculum.allLessons(DiplomaTrack.BOOTSTRAP).map { it.id }.toSet()
        val bootstrapProjects = MultiTrackCurriculum.levelProjects(DiplomaTrack.BOOTSTRAP).values.map { it.id }.toSet() +
            MultiTrackCurriculum.diplomaCapstone(DiplomaTrack.BOOTSTRAP).id

        val pendingStudent = approvedStudent().copy(approvalStatus = ApprovalStatus.PENDING.raw)
        val pendingSummary = DiplomaCertificateEngine.buildSummaryForTrack(
            track = DiplomaTrack.BOOTSTRAP,
            completedLessons = bootstrapLessons,
            completedProjects = bootstrapProjects,
            diplomaProfile = pendingStudent
        )
        assertTrue(pendingSummary.isCurriculumCompleted)
        assertFalse(pendingSummary.isOfficialCertified)

        val guestSummary = DiplomaCertificateEngine.buildSummaryForTrack(
            track = DiplomaTrack.BOOTSTRAP,
            completedLessons = bootstrapLessons,
            completedProjects = bootstrapProjects,
            diplomaProfile = null
        )
        assertTrue(guestSummary.isCurriculumCompleted)
        assertFalse(guestSummary.isOfficialCertified)
        assertEquals("RB-PREVIEW", guestSummary.certificateSerial)
    }

    @Test
    fun signedCertificateQrVerifiesCleanlyForAllEightDiplomasAndRejectsTampering() {
        val student = approvedStudent()
        val roster = listOf(student)

        DiplomaTrack.entries.forEach { track ->
            val serial = DiplomaCertificateEngine.buildCertificateSerial(track, student.userId)
            val qrPayload = StudentIdCardEngine.buildCertificateQrPayload(
                serial = serial,
                username = student.username,
                trackCode = track.name
            )
            val result = StudentIdCardEngine.verifyAgainstRoster(qrPayload, roster)
            assertTrue("Expected VerifiedApproved for $track", result is StudentVerificationResult.VerifiedApproved)
            val approved = result as StudentVerificationResult.VerifiedApproved
            assertTrue(approved.verifiedViaSignedQr)
            assertEquals(serial, approved.verifiedSerial)
            assertEquals(
                StudentIdCardEngine.credentialLabelForTrackCode(track.name),
                approved.verifiedCredentialLabelAr
            )
            assertFalse(
                "Track $track should have dedicated Arabic label, not generic fallback",
                approved.verifiedCredentialLabelAr.orEmpty().contains("وثيقة أكاديمية معتمدة")
            )
        }

        val tampered = StudentIdCardEngine.buildCertificateQrPayload(
            serial = "RP-STUDENT9",
            username = student.username,
            trackCode = DiplomaTrack.PYTHON.name
        ).dropLast(2) + "00"
        val tamperedResult = StudentIdCardEngine.verifyAgainstRoster(tampered, roster)
        assertTrue(tamperedResult is StudentVerificationResult.TamperedQr)
    }
}
