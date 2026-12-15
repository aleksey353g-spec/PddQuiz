package ru.vlasov.pddquiz

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.vlasov.pddquiz.data.security.PasswordHasher
import ru.vlasov.pddquiz.domain.validation.AuthError
import ru.vlasov.pddquiz.domain.validation.AuthValidator

class AuthValidatorTest {

    @Test
    fun validNamePasses() {
        assertNull(AuthValidator.validateName("Иван"))
    }

    @Test
    fun blankNameIsRejected() {
        assertEquals(AuthError.EMPTY_NAME, AuthValidator.validateName("   "))
    }

    @Test
    fun tooShortNameIsRejected() {
        assertEquals(AuthError.NAME_TOO_SHORT, AuthValidator.validateName("Я"))
    }

    @Test
    fun validEmailPasses() {
        assertNull(AuthValidator.validateEmail("student@example.com"))
    }

    @Test
    fun invalidEmailIsRejected() {
        assertEquals(AuthError.INVALID_EMAIL, AuthValidator.validateEmail("student@"))
    }

    @Test
    fun emptyEmailIsRejected() {
        assertEquals(AuthError.EMPTY_EMAIL, AuthValidator.validateEmail(""))
    }

    @Test
    fun validPasswordPasses() {
        assertNull(AuthValidator.validatePassword("Test123"))
    }

    @Test
    fun shortPasswordIsRejected() {
        assertEquals(AuthError.SHORT_PASSWORD, AuthValidator.validatePassword("Ab1"))
    }

    @Test
    fun passwordWithoutDigitIsRejected() {
        assertEquals(AuthError.PASSWORD_NEED_DIGIT, AuthValidator.validatePassword("abcdef"))
    }

    @Test
    fun passwordWithoutLetterIsRejected() {
        assertEquals(AuthError.PASSWORD_NEED_LETTER, AuthValidator.validatePassword("123456"))
    }

    @Test
    fun mismatchedConfirmationIsRejected() {
        assertEquals(
            AuthError.PASSWORDS_MISMATCH,
            AuthValidator.validateConfirmation("Test123", "Test124")
        )
    }

    @Test
    fun matchingConfirmationPasses() {
        assertNull(AuthValidator.validateConfirmation("Test123", "Test123"))
    }

    @Test
    fun emailIsNormalized() {
        assertEquals(
            "student@example.com",
            AuthValidator.normalizeEmail("  Student@Example.com ")
        )
    }

    @Test
    fun nameIsNormalized() {
        assertEquals("Иван Петров", AuthValidator.normalizeName("  Иван   Петров "))
    }
}

class PasswordHasherTest {

    private val hasher = PasswordHasher()

    @Test
    fun hashIsNotPlainText() {
        val salt = hasher.generateSalt()
        val hash = hasher.hash("Secret123", salt)
        assertNotEquals("Secret123", hash)
        assertTrue(hash.isNotEmpty())
    }

    @Test
    fun samePasswordAndSaltProduceSameHash() {
        val salt = hasher.generateSalt()
        assertEquals(hasher.hash("Secret123", salt), hasher.hash("Secret123", salt))
    }

    @Test
    fun differentSaltsProduceDifferentHashes() {
        val first = hasher.hash("Secret123", hasher.generateSalt())
        val second = hasher.hash("Secret123", hasher.generateSalt())
        assertNotEquals(first, second)
    }

    @Test
    fun verifyAcceptsCorrectPassword() {
        val salt = hasher.generateSalt()
        val hash = hasher.hash("Secret123", salt)
        assertTrue(hasher.verify("Secret123", salt, hash))
    }

    @Test
    fun verifyRejectsWrongPassword() {
        val salt = hasher.generateSalt()
        val hash = hasher.hash("Secret123", salt)
        assertFalse(hasher.verify("Secret124", salt, hash))
    }

    @Test
    fun verifyRejectsMalformedHash() {
        val salt = hasher.generateSalt()
        assertFalse(hasher.verify("Secret123", salt, "not-base64"))
    }
}
