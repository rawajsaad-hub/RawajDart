package com.example

import com.example.data.registration.DiplomaSpecialization
import com.example.data.registration.DuplicateField
import com.example.data.registration.RegistrationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegistrationEngineTest {

    @Test
    fun arabicAndEnglishNameNormalizationDetectsEquivalentNames() {
        val a = RegistrationEngine.normalizeName("  أحمد   إبراهيم   عبدالله  الشميري ")
        val b = RegistrationEngine.normalizeName("احمد ابراهيم عبدالله الشميري")
        assertEquals(a, b)

        val enA = RegistrationEngine.normalizeName("  Ahmed   Mohammed  Ali  ")
        val enB = RegistrationEngine.normalizeName("ahmed mohammed ali")
        assertEquals(enA, enB)
    }

    @Test
    fun phoneNormalizationStripsSpacesPlusAndLeadingDoubleZero() {
        val p1 = RegistrationEngine.normalizePhone("+967 770-001-122")
        val p2 = RegistrationEngine.normalizePhone("00967770001122")
        val p3 = RegistrationEngine.normalizePhone("967 770001122")
        assertEquals("967770001122", p1)
        assertEquals(p1, p2)
        assertEquals(p1, p3)
    }

    @Test
    fun emailNormalizationLowercasesAndTrims() {
        assertEquals(
            "student@rawaj.dev",
            RegistrationEngine.normalizeEmail("  Student@Rawaj.DEV  ")
        )
    }

    @Test
    fun specializationPrefixAndUniqueUsernameFormatMatchSpec() {
        assertEquals("CS", RegistrationEngine.getSpecializationPrefix("علوم الحاسوب"))
        assertEquals("FL", RegistrationEngine.getSpecializationPrefix(DiplomaSpecialization.FLUTTER_DEV.titleAr))
        assertEquals("AI", RegistrationEngine.getSpecializationPrefix("الذكاء الاصطناعي"))
        assertEquals("DA", RegistrationEngine.getSpecializationPrefix("Data Science"))
        assertEquals("RD", RegistrationEngine.getSpecializationPrefix("تخصص جديد خاص"))

        assertEquals(
            "CS-2026-1001",
            RegistrationEngine.formatUniqueUsername("علوم الحاسوب", 1001L, 2026)
        )
        assertEquals(
            "FL-2026-1042",
            RegistrationEngine.formatUniqueUsername("تطوير تطبيقات Flutter", 1042L, 2026)
        )
    }

    @Test
    fun registryKeyIdIsDeterministicAndFirestoreSafe() {
        val key1 = RegistrationEngine.buildRegistryKeyId(
            DuplicateField.EMAIL,
            RegistrationEngine.normalizeEmail("Ahmed@Example.com")
        )
        val key2 = RegistrationEngine.buildRegistryKeyId(
            DuplicateField.EMAIL,
            RegistrationEngine.normalizeEmail("  ahmed@example.com ")
        )
        val keyOther = RegistrationEngine.buildRegistryKeyId(
            DuplicateField.EMAIL,
            RegistrationEngine.normalizeEmail("other@example.com")
        )

        assertNotNull(key1)
        assertEquals(key1, key2)
        assertNotEquals(key1, keyOther)
        assertTrue(key1!!.matches(Regex("^[a-zA-Z0-9_\\-]+$")))
        assertNull(RegistrationEngine.buildRegistryKeyId(DuplicateField.WHATSAPP, "   "))
    }

    @Test
    fun confirmationEmailContainsGreetingSpecializationAndUsername() {
        val body = RegistrationEngine.buildConfirmationEmailPlainBody(
            fullName = "سعد محمد",
            specialization = "تطوير تطبيقات Flutter",
            uniqueUsername = "FL-2026-1001"
        )
        assertTrue(body.contains("سعد محمد"))
        assertTrue(body.contains("تطوير تطبيقات Flutter"))
        assertTrue(body.contains("FL-2026-1001"))
    }
}
