package ru.vlasov.pddquiz.data.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Хеширование паролей: PBKDF2-HMAC-SHA256 со случайной солью.
 * Пароль в открытом виде никогда не сохраняется.
 */
class PasswordHasher {

    fun generateSalt(): String {
        val bytes = ByteArray(SALT_LENGTH)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    fun hash(password: String, salt: String): String {
        val spec = PBEKeySpec(
            password.toCharArray(),
            Base64.getDecoder().decode(salt),
            ITERATIONS,
            KEY_LENGTH
        )
        return try {
            val secret = SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
            Base64.getEncoder().encodeToString(secret)
        } finally {
            spec.clearPassword()
        }
    }

    fun verify(password: String, salt: String, expectedHash: String): Boolean {
        val actual = runCatching { Base64.getDecoder().decode(hash(password, salt)) }.getOrNull()
            ?: return false
        val expected = runCatching { Base64.getDecoder().decode(expectedHash) }.getOrNull()
            ?: return false
        return MessageDigest.isEqual(actual, expected)
    }

    companion object {
        private const val ALGORITHM = "PBKDF2WithHmacSHA256"
        private const val ITERATIONS = 60_000
        private const val KEY_LENGTH = 256
        private const val SALT_LENGTH = 16
    }
}
