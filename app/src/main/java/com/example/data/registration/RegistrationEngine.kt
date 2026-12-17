package com.example.data.registration

import java.security.MessageDigest
import java.util.Calendar
import java.util.Locale

enum class DiplomaSpecialization(
    val code: String,
    val titleAr: String,
    val titleEn: String
) {
    FLUTTER_DEV("FL", "تطوير تطبيقات Flutter", "Flutter Development"),
    DART_DEV("DT", "تطوير تطبيقات Dart", "Dart Development"),
    COMPUTER_SCIENCE("CS", "علوم الحاسوب", "Computer Science"),
    SOFTWARE_ENG("SE", "هندسة البرمجيات", "Software Engineering"),
    WEB_DEV("WB", "تطوير الويب", "Web Development"),
    AI_ML("AI", "الذكاء الاصطناعي", "Artificial Intelligence"),
    CYBERSECURITY("CY", "الأمن السيبراني", "Cybersecurity"),
    UI_UX("UX", "تصميم واجهات UI/UX", "UI/UX Design");

    companion object {
        fun fromTitle(raw: String?): DiplomaSpecialization? {
            val cleaned = raw?.trim().orEmpty()
            if (cleaned.isEmpty()) return null
            return entries.firstOrNull {
                it.titleAr.equals(cleaned, ignoreCase = true) ||
                    it.titleEn.equals(cleaned, ignoreCase = true) ||
                    it.code.equals(cleaned, ignoreCase = true)
            }
        }
    }
}

enum class DuplicateField(val keyPrefix: String, val labelAr: String) {
    EMAIL("email", "البريد الإلكتروني"),
    WHATSAPP("phone", "رقم الواتساب"),
    FULL_NAME_AR("namear", "الاسم الرباعي بالعربي"),
    FULL_NAME_EN("nameen", "الاسم الرباعي بالإنجليزي")
}

data class RegistrationSubmissionResult(
    val isDuplicate: Boolean,
    val duplicateField: DuplicateField? = null,
    val generatedUsername: String = "",
    val specialization: String = "",
    val fullNameAr: String = "",
    val email: String = ""
)

object RegistrationEngine {
    const val DEFAULT_PREFIX = "RD"
    const val START_SEQUENCE = 1001

    private val extraKeywordPrefixes = listOf(
        "علوم الحاسوب" to "CS",
        "computer" to "CS",
        "flutter" to "FL",
        "فلاتر" to "FL",
        "dart" to "DT",
        "دارت" to "DT",
        "ويب" to "WB",
        "web" to "WB",
        "الذكاء" to "AI",
        "سيبراني" to "CY",
        "أمن" to "CY",
        "security" to "CY",
        "واجهات" to "UX",
        "تصميم" to "UX",
        "برمجيات" to "SE",
        "software" to "SE"
    )

    fun normalizeName(value: String): String {
        return value
            .trim()
            .lowercase(Locale.ROOT)
            .replace(Regex("\\s+"), " ")
            .replace(Regex("[أإآ]"), "ا")
            .replace("ة", "ه")
            .replace("ى", "ي")
    }

    fun normalizePhone(value: String): String {
        val digitsOnly = value.replace(Regex("[^0-9]"), "")
        return digitsOnly.replaceFirst(Regex("^00"), "")
    }

    fun normalizeEmail(value: String): String {
        return value.trim().lowercase(Locale.ROOT)
    }

    fun getSpecializationPrefix(specialization: String): String {
        val cleaned = specialization.trim()
        DiplomaSpecialization.fromTitle(cleaned)?.let { return it.code }

        val lowered = cleaned.lowercase(Locale.ROOT)
        extraKeywordPrefixes.firstOrNull { (keyword, _) ->
            lowered.contains(keyword)
        }?.let { return it.second }

        val englishLetters = cleaned.replace(Regex("[^A-Za-z]"), "").uppercase(Locale.ROOT)
        if (englishLetters.length >= 2) {
            return englishLetters.substring(0, 2)
        }
        return DEFAULT_PREFIX
    }

    fun formatUniqueUsername(
        specialization: String,
        sequenceNumber: Long,
        year: Int = currentYear()
    ): String {
        val prefix = getSpecializationPrefix(specialization)
        val safeSeq = sequenceNumber.coerceAtLeast(START_SEQUENCE.toLong())
        return "$prefix-$year-$safeSeq"
    }

    fun previewUsernamePattern(specialization: String, year: Int = currentYear()): String {
        val prefix = getSpecializationPrefix(specialization)
        return "$prefix-$year-XXXX"
    }

    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    /**
     * Produces a Firestore-safe, zero-PII deterministic document ID for duplicate detection.
     */
    fun buildRegistryKeyId(field: DuplicateField, normalizedValue: String): String? {
        if (normalizedValue.isBlank()) return null
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("${field.keyPrefix}:$normalizedValue".toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }.take(40)
        return "${field.keyPrefix}_$hex"
    }

    fun buildConfirmationEmailSubject(brandName: String = "مؤسسة وتطبيق رواج Dart"): String {
        return "تأكيد القبول المبدئي في $brandName | اسم المستخدم الفريد"
    }

    fun buildConfirmationEmailPlainBody(
        fullName: String,
        specialization: String,
        uniqueUsername: String,
        brandName: String = "مؤسسة وتطبيق رواج Dart"
    ): String {
        val safeName = fullName.trim().ifBlank { "الطالب العزيز" }
        val safeSpec = specialization.trim().ifBlank { "دبلوم البرمجة" }
        return buildString {
            appendLine("مرحباً $safeName،")
            appendLine()
            appendLine("يسعدنا إبلاغك بأنه تم قبول طلب تسجيلك مبدئياً بنجاح في $brandName.")
            appendLine()
            appendLine("• التخصص المختار: $safeSpec")
            appendLine("• اسم المستخدم الفريد الخاص بك: $uniqueUsername")
            appendLine()
            appendLine("يرجى الاحتفاظ باسم المستخدم أعلاه لاستخدامه في الدخول إلى المنصة ومتابعة خطوات الاعتماد النهائي.")
            appendLine()
            append("مع أطيب التمنيات بالتوفيق والتميز،\nفريق $brandName")
        }
    }
}
