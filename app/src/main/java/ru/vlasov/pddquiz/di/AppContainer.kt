package ru.vlasov.pddquiz.di

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.vlasov.pddquiz.data.local.AppDatabase
import ru.vlasov.pddquiz.data.local.entity.UserEntity
import ru.vlasov.pddquiz.data.repository.AuthRepository
import ru.vlasov.pddquiz.data.repository.QuestionRepository
import ru.vlasov.pddquiz.data.repository.ResultRepository
import ru.vlasov.pddquiz.data.repository.SettingsRepository
import ru.vlasov.pddquiz.data.repository.SignRepository
import ru.vlasov.pddquiz.data.repository.dataStore
import ru.vlasov.pddquiz.data.security.PasswordHasher
import ru.vlasov.pddquiz.data.seed.SeedData
import ru.vlasov.pddquiz.domain.model.UserRole
import ru.vlasov.pddquiz.worker.ReminderScheduler

/**
 * Ручной контейнер зависимостей: база, репозитории, планировщик напоминаний.
 * Создаётся один раз в PddApplication.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val database: AppDatabase = Room.databaseBuilder(
        appContext,
        AppDatabase::class.java,
        AppDatabase.NAME
    ).build()

    private val passwordHasher = PasswordHasher()

    val settingsRepository = SettingsRepository(appContext.dataStore)
    val authRepository = AuthRepository(database.userDao(), settingsRepository, passwordHasher)
    val questionRepository = QuestionRepository(database.questionDao())
    val signRepository = SignRepository(database.signDao())
    val resultRepository = ResultRepository(database.resultDao())
    val reminderScheduler = ReminderScheduler(appContext)

    private val seedMutex = Mutex()

    @Volatile
    private var seeded = false

    /** Загружает банк вопросов, знаки и демо-аккаунты один раз при первом запуске. */
    suspend fun ensureSeeded() {
        if (seeded) return
        seedMutex.withLock {
            if (!seeded) {
                if (database.signDao().count() == 0) {
                    database.signDao().insertAll(SeedData.signs)
                }
                if (database.questionDao().count() == 0) {
                    database.questionDao().insertAll(SeedData.questions)
                }
                createUserIfMissing(
                    name = SeedData.ADMIN_NAME,
                    email = SeedData.ADMIN_EMAIL,
                    password = SeedData.ADMIN_PASSWORD,
                    role = UserRole.ADMIN
                )
                createUserIfMissing(
                    name = SeedData.DEMO_NAME,
                    email = SeedData.DEMO_EMAIL,
                    password = SeedData.DEMO_PASSWORD,
                    role = UserRole.USER
                )
                seeded = true
            }
        }
    }

    private suspend fun createUserIfMissing(name: String, email: String, password: String, role: UserRole) {
        if (database.userDao().findByEmail(email) != null) return
        val salt = passwordHasher.generateSalt()
        database.userDao().insert(
            UserEntity(
                name = name,
                email = email,
                passwordHash = passwordHasher.hash(password, salt),
                salt = salt,
                role = role.name,
                createdAt = System.currentTimeMillis()
            )
        )
    }
}
