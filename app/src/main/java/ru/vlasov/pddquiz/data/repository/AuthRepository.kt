package ru.vlasov.pddquiz.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import ru.vlasov.pddquiz.data.local.dao.UserDao
import ru.vlasov.pddquiz.data.local.entity.UserEntity
import ru.vlasov.pddquiz.data.local.toDomain
import ru.vlasov.pddquiz.data.security.PasswordHasher
import ru.vlasov.pddquiz.domain.model.User
import ru.vlasov.pddquiz.domain.model.UserRole
import ru.vlasov.pddquiz.domain.validation.AuthError
import ru.vlasov.pddquiz.domain.validation.AuthValidator

sealed interface AuthResult {
    data class Success(val user: User) : AuthResult
    data class Failure(val error: AuthError) : AuthResult
}

/** Регистрация, вход и текущая сессия. Пароли хранятся только в виде хешей. */
class AuthRepository(
    private val userDao: UserDao,
    private val settings: SettingsRepository,
    private val hasher: PasswordHasher
) {
    val currentUserId: Flow<Long?> = settings.userId

    suspend fun currentUser(): User? {
        val id = settings.userId.first() ?: return null
        return userDao.findById(id)?.toDomain()
    }

    suspend fun login(email: String, password: String): AuthResult {
        val normalizedEmail = AuthValidator.normalizeEmail(email)
        if (normalizedEmail.isEmpty() || password.isEmpty()) {
            return AuthResult.Failure(AuthError.INVALID_CREDENTIALS)
        }
        val entity = userDao.findByEmail(normalizedEmail)
            ?: return AuthResult.Failure(AuthError.INVALID_CREDENTIALS)
        val verified = withContext(Dispatchers.Default) {
            hasher.verify(password, entity.salt, entity.passwordHash)
        }
        if (!verified) {
            return AuthResult.Failure(AuthError.INVALID_CREDENTIALS)
        }
        settings.setUserId(entity.id)
        return AuthResult.Success(entity.toDomain())
    }

    suspend fun register(name: String, email: String, password: String): AuthResult {
        AuthValidator.validateName(name)?.let { return AuthResult.Failure(it) }
        AuthValidator.validateEmail(email)?.let { return AuthResult.Failure(it) }
        AuthValidator.validatePassword(password)?.let { return AuthResult.Failure(it) }

        val normalizedEmail = AuthValidator.normalizeEmail(email)
        if (userDao.findByEmail(normalizedEmail) != null) {
            return AuthResult.Failure(AuthError.EMAIL_TAKEN)
        }

        val (salt, passwordHash) = withContext(Dispatchers.Default) {
            val generatedSalt = hasher.generateSalt()
            generatedSalt to hasher.hash(password, generatedSalt)
        }
        val entity = UserEntity(
            name = AuthValidator.normalizeName(name),
            email = normalizedEmail,
            passwordHash = passwordHash,
            salt = salt,
            role = UserRole.USER.name,
            createdAt = System.currentTimeMillis()
        )
        val id = userDao.insert(entity)
        settings.setUserId(id)
        return AuthResult.Success(entity.copy(id = id).toDomain())
    }

    suspend fun logout() {
        settings.setUserId(null)
    }
}
