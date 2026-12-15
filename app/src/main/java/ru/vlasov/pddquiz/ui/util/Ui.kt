package ru.vlasov.pddquiz.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import ru.vlasov.pddquiz.PddApplication
import ru.vlasov.pddquiz.di.PddViewModelFactory
import ru.vlasov.pddquiz.domain.validation.AuthError
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val RU_LOCALE: Locale = Locale.forLanguageTag("ru")

fun AuthError.asText(): String = when (this) {
    AuthError.EMPTY_NAME -> "Введите имя"
    AuthError.NAME_TOO_SHORT -> "Имя должно содержать минимум 2 символа"
    AuthError.EMPTY_EMAIL -> "Введите email"
    AuthError.INVALID_EMAIL -> "Введите корректный email"
    AuthError.EMPTY_PASSWORD -> "Введите пароль"
    AuthError.SHORT_PASSWORD -> "Пароль должен быть не короче 6 символов"
    AuthError.PASSWORD_TOO_LONG -> "Пароль слишком длинный"
    AuthError.PASSWORD_NEED_LETTER -> "Пароль должен содержать хотя бы одну букву"
    AuthError.PASSWORD_NEED_DIGIT -> "Пароль должен содержать хотя бы одну цифру"
    AuthError.PASSWORDS_MISMATCH -> "Пароли не совпадают"
    AuthError.TERMS_NOT_ACCEPTED -> "Необходимо принять условия использования"
    AuthError.EMAIL_TAKEN -> "Пользователь с таким email уже зарегистрирован"
    AuthError.INVALID_CREDENTIALS -> "Неверный email или пароль"
    AuthError.UNKNOWN -> "Не удалось выполнить операцию. Попробуйте ещё раз"
}

fun initials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return parts.take(2).joinToString("") { it.first().uppercase() }.ifEmpty { "?" }
}

fun formatDuration(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0)
    return "%02d:%02d".format(safe / 60, safe % 60)
}

fun formatDateTime(millis: Long): String {
    val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", RU_LOCALE)
    return formatter.format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))
}

fun formatDate(millis: Long): String {
    val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", RU_LOCALE)
    return formatter.format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))
}

fun formatRelativeDateTime(millis: Long): String {
    val zone = ZoneId.systemDefault()
    val date = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
    val today = LocalDate.now(zone)
    val time = DateTimeFormatter.ofPattern("HH:mm", RU_LOCALE)
        .format(Instant.ofEpochMilli(millis).atZone(zone))
    return when (date) {
        today -> "Сегодня, $time"
        today.minusDays(1) -> "Вчера, $time"
        else -> formatDateTime(millis)
    }
}

/** Единая фабрика ViewModel для всех экранов приложения. */
@Composable
fun rememberPddFactory(): PddViewModelFactory {
    val context = LocalContext.current
    val app = context.applicationContext as PddApplication
    return remember(app) { PddViewModelFactory(app.container) }
}
