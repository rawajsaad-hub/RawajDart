package com.example.data.registration

import com.example.data.model.ApprovalStatus
import com.example.data.model.DiplomaStudent
import java.security.MessageDigest
import java.util.Locale

data class StudentIdQrPayload(
    val version: Int,
    val username: String,
    val specializationCode: String,
    val statusRaw: String,
    val checksum: String
)

data class CertificateQrPayload(
    val version: Int,
    val serial: String,
    val username: String,
    val trackCode: String,
    val checksum: String
)

sealed interface ParsedQrInput {
    data class SignedQr(val payload: StudentIdQrPayload, val checksumValid: Boolean) : ParsedQrInput
    data class SignedCertificateQr(val payload: CertificateQrPayload, val checksumValid: Boolean) : ParsedQrInput
    data class DirectUsername(val username: String) : ParsedQrInput
    data object Empty : ParsedQrInput
}

sealed interface StudentVerificationResult {
    data class VerifiedApproved(
        val student: DiplomaStudent,
        val verifiedViaSignedQr: Boolean,
        val verifiedCredentialLabelAr: String? = null,
        val verifiedSerial: String? = null
    ) : StudentVerificationResult

    data class VerifiedPending(
        val student: DiplomaStudent,
        val verifiedViaSignedQr: Boolean,
        val verifiedCredentialLabelAr: String? = null
    ) : StudentVerificationResult

    data class FlaggedStudent(
        val student: DiplomaStudent,
        val reasonAr: String
    ) : StudentVerificationResult

    data class TamperedQr(
        val rawUsername: String
    ) : StudentVerificationResult

    data class NotFound(
        val query: String
    ) : StudentVerificationResult
}

object StudentIdCardEngine {

    private const val QR_HEADER = "RAWAJ-ID"
    private const val CERT_QR_HEADER = "RAWAJ-CERT"
    private const val QR_VERSION = "v1"
    private const val CHECKSUM_SALT = "RAWAJ_DART_ACADEMY_ID_2026"
    private const val CERT_CHECKSUM_SALT = "RAWAJ_DART_ACADEMY_CERT_2026"

    fun computeChecksum(
        username: String,
        specializationCode: String,
        statusRaw: String
    ): String {
        val canonical = "${username.trim().uppercase(Locale.ROOT)}|${specializationCode.trim().uppercase(Locale.ROOT)}|${statusRaw.trim().lowercase(Locale.ROOT)}|$CHECKSUM_SALT"
        val digest = MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02X".format(it) }.take(8)
    }

    fun computeCertificateChecksum(
        serial: String,
        username: String,
        trackCode: String
    ): String {
        val canonical = "${serial.trim().uppercase(Locale.ROOT)}|${username.trim().uppercase(Locale.ROOT)}|${trackCode.trim().uppercase(Locale.ROOT)}|$CERT_CHECKSUM_SALT"
        val digest = MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02X".format(it) }.take(8)
    }

    fun buildQrPayload(student: DiplomaStudent): String {
        val cleanUsername = student.username.trim().uppercase(Locale.ROOT)
        val cleanCode = student.specializationCode.trim().ifBlank {
            RegistrationEngine.getSpecializationPrefix(student.specialization)
        }.uppercase(Locale.ROOT)
        val cleanStatus = student.statusEnum.raw
        val checksum = computeChecksum(cleanUsername, cleanCode, cleanStatus)
        return "$QR_HEADER|$QR_VERSION|$cleanUsername|$cleanCode|$cleanStatus|$checksum"
    }

    fun buildCertificateQrPayload(
        serial: String,
        username: String,
        trackCode: String
    ): String {
        val cleanSerial = serial.trim().uppercase(Locale.ROOT)
        val cleanUsername = username.trim().uppercase(Locale.ROOT)
        val cleanTrack = trackCode.trim().uppercase(Locale.ROOT).ifBlank { "DART" }
        val checksum = computeCertificateChecksum(cleanSerial, cleanUsername, cleanTrack)
        return "$CERT_QR_HEADER|$QR_VERSION|$cleanSerial|$cleanUsername|$cleanTrack|$checksum"
    }

    fun parseQrInput(rawInput: String): ParsedQrInput {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return ParsedQrInput.Empty

        if (trimmed.startsWith("$QR_HEADER|", ignoreCase = true)) {
            val parts = trimmed.split("|")
            if (parts.size >= 6) {
                val versionNum = parts[1].removePrefix("v").removePrefix("V").toIntOrNull() ?: 1
                val username = parts[2].trim().uppercase(Locale.ROOT)
                val specCode = parts[3].trim().uppercase(Locale.ROOT)
                val statusRaw = parts[4].trim().lowercase(Locale.ROOT)
                val providedChecksum = parts[5].trim().uppercase(Locale.ROOT)
                val expectedChecksum = computeChecksum(username, specCode, statusRaw)
                val payload = StudentIdQrPayload(
                    version = versionNum,
                    username = username,
                    specializationCode = specCode,
                    statusRaw = statusRaw,
                    checksum = providedChecksum
                )
                return ParsedQrInput.SignedQr(
                    payload = payload,
                    checksumValid = providedChecksum == expectedChecksum && username.isNotBlank()
                )
            }
        }

        if (trimmed.startsWith("$CERT_QR_HEADER|", ignoreCase = true)) {
            val parts = trimmed.split("|")
            if (parts.size >= 6) {
                val versionNum = parts[1].removePrefix("v").removePrefix("V").toIntOrNull() ?: 1
                val serial = parts[2].trim().uppercase(Locale.ROOT)
                val username = parts[3].trim().uppercase(Locale.ROOT)
                val trackCode = parts[4].trim().uppercase(Locale.ROOT)
                val providedChecksum = parts[5].trim().uppercase(Locale.ROOT)
                val expectedChecksum = computeCertificateChecksum(serial, username, trackCode)
                val payload = CertificateQrPayload(
                    version = versionNum,
                    serial = serial,
                    username = username,
                    trackCode = trackCode,
                    checksum = providedChecksum
                )
                return ParsedQrInput.SignedCertificateQr(
                    payload = payload,
                    checksumValid = providedChecksum == expectedChecksum && serial.isNotBlank() && username.isNotBlank()
                )
            }
        }

        val cleanedQuery = trimmed.removePrefix("@").trim()
        return ParsedQrInput.DirectUsername(cleanedQuery)
    }

    fun credentialLabelForTrackCode(trackCode: String): String = when (trackCode.uppercase(Locale.ROOT)) {
        "DART" -> "شهادة دبلوم Dart الرسمية"
        "FLUTTER" -> "شهادة دبلوم Flutter الرسمية"
        "HTML" -> "شهادة دبلوم HTML5 الرسمية"
        "CSS" -> "شهادة دبلوم CSS3 الرسمية"
        "BOOTSTRAP" -> "شهادة دبلوم Bootstrap 5 الرسمية"
        "JAVASCRIPT" -> "شهادة دبلوم JavaScript الرسمية"
        "KOTLIN" -> "شهادة دبلوم Kotlin الرسمية"
        "PYTHON" -> "شهادة دبلوم Python الرسمية"
        "TRANSCRIPT" -> "كشف الدرجات الأكاديمي الرسمي"
        else -> "وثيقة أكاديمية معتمدة ($trackCode)"
    }

    fun verifyAgainstRoster(
        rawInput: String,
        students: List<DiplomaStudent>
    ): StudentVerificationResult {
        return when (val parsed = parseQrInput(rawInput)) {
            ParsedQrInput.Empty -> StudentVerificationResult.NotFound("")
            is ParsedQrInput.SignedQr -> {
                if (!parsed.checksumValid) {
                    return StudentVerificationResult.TamperedQr(parsed.payload.username)
                }
                val match = students.firstOrNull {
                    it.username.trim().equals(parsed.payload.username, ignoreCase = true)
                } ?: return StudentVerificationResult.NotFound(parsed.payload.username)
                classifyMatchedStudent(match, verifiedViaSignedQr = true)
            }
            is ParsedQrInput.SignedCertificateQr -> {
                if (!parsed.checksumValid) {
                    return StudentVerificationResult.TamperedQr(parsed.payload.serial.ifBlank { parsed.payload.username })
                }
                val match = students.firstOrNull {
                    it.username.trim().equals(parsed.payload.username, ignoreCase = true)
                } ?: return StudentVerificationResult.NotFound(parsed.payload.username)
                classifyMatchedStudent(
                    student = match,
                    verifiedViaSignedQr = true,
                    credentialLabelAr = credentialLabelForTrackCode(parsed.payload.trackCode),
                    serial = parsed.payload.serial
                )
            }
            is ParsedQrInput.DirectUsername -> {
                val query = parsed.username
                val match = students.firstOrNull {
                    it.username.trim().equals(query, ignoreCase = true) ||
                        it.email.trim().equals(query, ignoreCase = true)
                } ?: return StudentVerificationResult.NotFound(query)
                classifyMatchedStudent(match, verifiedViaSignedQr = false)
            }
        }
    }

    private fun classifyMatchedStudent(
        student: DiplomaStudent,
        verifiedViaSignedQr: Boolean,
        credentialLabelAr: String? = null,
        serial: String? = null
    ): StudentVerificationResult {
        return when (student.statusEnum) {
            ApprovalStatus.APPROVED -> StudentVerificationResult.VerifiedApproved(
                student = student,
                verifiedViaSignedQr = verifiedViaSignedQr,
                verifiedCredentialLabelAr = credentialLabelAr,
                verifiedSerial = serial
            )
            ApprovalStatus.PENDING -> StudentVerificationResult.VerifiedPending(
                student = student,
                verifiedViaSignedQr = verifiedViaSignedQr,
                verifiedCredentialLabelAr = credentialLabelAr
            )
            ApprovalStatus.REJECTED -> StudentVerificationResult.FlaggedStudent(
                student = student,
                reasonAr = "تم رفض طلب هذا الطالب من الإدارة${student.adminNote?.let { ": $it" } ?: "."}"
            )
            ApprovalStatus.DUPLICATE -> StudentVerificationResult.FlaggedStudent(
                student = student,
                reasonAr = "سجل مكرر (${student.duplicateReason ?: "تطابق مع تسجيل سابق"}) وغير مؤهل للبطاقة الرسمية."
            )
        }
    }

    fun buildIdCardFileName(username: String): String {
        val safe = username.trim().replace(Regex("[^A-Za-z0-9_\\-]"), "_").ifBlank { "student" }
        return "rawaj_id_card_$safe.png"
    }
}
