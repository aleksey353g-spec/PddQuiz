package ru.vlasov.pddquiz.domain.validation

enum class AuthError {
    EMPTY_NAME,
    NAME_TOO_SHORT,
    EMPTY_EMAIL,
    INVALID_EMAIL,
    EMPTY_PASSWORD,
    SHORT_PASSWORD,
    PASSWORD_TOO_LONG,
    PASSWORD_NEED_LETTER,
    PASSWORD_NEED_DIGIT,
    PASSWORDS_MISMATCH,
    TERMS_NOT_ACCEPTED,
    EMAIL_TAKEN,
    INVALID_CREDENTIALS,
    UNKNOWN
}

/** Проверки данных учётной записи. Не зависят от Android и покрыты юнит-тестами. */
object AuthValidator {
    const val MIN_PASSWORD_LENGTH = 6
    const val MAX_PASSWORD_LENGTH = 64

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val LETTER_REGEX = Regex("[A-Za-zА-Яа-яЁё]")
    private val DIGIT_REGEX = Regex("\\d")
    private val SPACES_REGEX = Regex("\\s+")

    fun validateName(name: String): AuthError? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> AuthError.EMPTY_NAME
            trimmed.length < 2 -> AuthError.NAME_TOO_SHORT
            else -> null
        }
    }

    fun validateEmail(email: String): AuthError? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> AuthError.EMPTY_EMAIL
            !EMAIL_REGEX.matches(trimmed) -> AuthError.INVALID_EMAIL
            else -> null
        }
    }

    fun validatePassword(password: String): AuthError? = when {
        password.isEmpty() -> AuthError.EMPTY_PASSWORD
        password.length < MIN_PASSWORD_LENGTH -> AuthError.SHORT_PASSWORD
        password.length > MAX_PASSWORD_LENGTH -> AuthError.PASSWORD_TOO_LONG
        !LETTER_REGEX.containsMatchIn(password) -> AuthError.PASSWORD_NEED_LETTER
        !DIGIT_REGEX.containsMatchIn(password) -> AuthError.PASSWORD_NEED_DIGIT
        else -> null
    }

    fun validateConfirmation(password: String, confirmation: String): AuthError? =
        if (password != confirmation) AuthError.PASSWORDS_MISMATCH else null

    fun normalizeEmail(email: String): String = email.trim().lowercase()

    fun normalizeName(name: String): String = name.trim().replace(SPACES_REGEX, " ")
}
