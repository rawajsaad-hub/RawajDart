package com.example

import com.example.data.model.ApprovalStatus
import com.example.data.model.DiplomaStudent
import com.example.data.registration.ParsedQrInput
import com.example.data.registration.StudentIdCardEngine
import com.example.data.registration.StudentIdQrCodec
import com.example.data.registration.StudentVerificationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentIdCardEngineTest {

    private val approvedStudent = DiplomaStudent(
        id = "u1",
        userId = "u1",
        fullName = "أحمد محمد علي",
        fullNameEn = "Ahmed Mohammed Ali",
        email = "ahmed@rawaj.dev",
        whatsapp = "+967770001111",
        specialization = "تطوير تطبيقات Flutter",
        specializationCode = "FL",
        username = "FL-2026-1001",
        approvalStatus = ApprovalStatus.APPROVED.raw
    )

    private val pendingStudent = DiplomaStudent(
        id = "u2",
        userId = "u2",
        fullName = "سارة خالد",
        email = "sara@rawaj.dev",
        specialization = "علوم الحاسوب",
        specializationCode = "CS",
        username = "CS-2026-1002",
        approvalStatus = ApprovalStatus.PENDING.raw
    )

    private val duplicateStudent = DiplomaStudent(
        id = "u3",
        userId = "u3",
        fullName = "مكرر",
        email = "dup@rawaj.dev",
        username = "",
        approvalStatus = ApprovalStatus.DUPLICATE.raw,
        duplicateReason = "رقم الواتساب"
    )

    @Test
    fun signedQrPayloadRoundTripsAndDetectsTampering() {
        val qr = StudentIdCardEngine.buildQrPayload(approvedStudent)
        assertTrue(qr.startsWith("RAWAJ-ID|v1|FL-2026-1001|FL|approved|"))

        val parsed = StudentIdCardEngine.parseQrInput(qr)
        assertTrue(parsed is ParsedQrInput.SignedQr)
        val signed = parsed as ParsedQrInput.SignedQr
        assertTrue(signed.checksumValid)
        assertEquals("FL-2026-1001", signed.payload.username)

        // Tampering with checksum must be caught
        val tampered = qr.dropLast(2) + "00"
        val tamperedResult = StudentIdCardEngine.verifyAgainstRoster(tampered, listOf(approvedStudent))
        assertTrue(tamperedResult is StudentVerificationResult.TamperedQr)
    }

    @Test
    fun rosterVerificationClassifiesApprovedPendingFlaggedAndNotFound() {
        val roster = listOf(approvedStudent, pendingStudent, duplicateStudent)

        val qrApproved = StudentIdCardEngine.buildQrPayload(approvedStudent)
        val resApproved = StudentIdCardEngine.verifyAgainstRoster(qrApproved, roster)
        assertTrue(resApproved is StudentVerificationResult.VerifiedApproved)
        assertTrue((resApproved as StudentVerificationResult.VerifiedApproved).verifiedViaSignedQr)

        val resPendingByUsername = StudentIdCardEngine.verifyAgainstRoster("cs-2026-1002", roster)
        assertTrue(resPendingByUsername is StudentVerificationResult.VerifiedPending)
        assertFalse((resPendingByUsername as StudentVerificationResult.VerifiedPending).verifiedViaSignedQr)

        val resDup = StudentIdCardEngine.verifyAgainstRoster("dup@rawaj.dev", roster)
        assertTrue(resDup is StudentVerificationResult.FlaggedStudent)

        val resMissing = StudentIdCardEngine.verifyAgainstRoster("XX-2026-9999", roster)
        assertTrue(resMissing is StudentVerificationResult.NotFound)
    }

    @Test
    fun zxingQrEncoderProducesValidSquareBitMatrix() {
        val qr = StudentIdCardEngine.buildQrPayload(approvedStudent)
        val matrix = StudentIdQrCodec.encodeQrMatrix(qr)
        assertTrue(matrix.width >= 25)
        assertEquals(matrix.width, matrix.height)
        assertEquals(matrix.width * matrix.height, matrix.modules.size)
        // Ensure QR has both dark and light modules
        assertTrue(matrix.modules.any { it })
        assertTrue(matrix.modules.any { !it })
    }
}
