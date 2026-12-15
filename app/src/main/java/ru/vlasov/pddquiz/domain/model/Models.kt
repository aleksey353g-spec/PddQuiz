package ru.vlasov.pddquiz.domain.model

enum class UserRole { USER, ADMIN }

data class User(
    val id: Long,
    val name: String,
    val email: String,
    val role: UserRole,
    val createdAt: Long
)

enum class QuestionCategory(val title: String) {
    SIGNS("Дорожные знаки"),
    PRIORITY("Приоритет"),
    SIGNALS("Сигналы и разметка"),
    STOPPING("Остановка и стоянка"),
    SAFETY("Безопасность");

    companion object {
        fun fromNameOrNull(name: String): QuestionCategory? =
            entries.firstOrNull { it.name == name }
    }
}

enum class SignCategory(val title: String) {
    WARNING("Предупреждающие"),
    PROHIBITORY("Запрещающие"),
    MANDATORY("Предписывающие"),
    PRIORITY("Приоритета"),
    INFO("Информационные");

    companion object {
        fun fromNameOrNull(name: String): SignCategory? =
            entries.firstOrNull { it.name == name }
    }
}

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class Question(
    val id: Long = 0,
    val category: QuestionCategory,
    val text: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val imageName: String? = null,
    val difficulty: Int = 2
)

data class Sign(
    val id: Long,
    val name: String,
    val category: SignCategory,
    val description: String,
    val imageName: String
)

/** Сохранённый результат попытки. */
data class TestResult(
    val id: Long,
    val userId: Long,
    val category: QuestionCategory?,
    val total: Int,
    val correct: Int,
    val percent: Int,
    val passed: Boolean,
    val durationSec: Long,
    val createdAt: Long
)

/** Снимок одного ответа: не зависит от последующих правок банка вопросов. */
data class AnswerRecord(
    val questionId: Long,
    val questionText: String,
    val category: QuestionCategory,
    val imageName: String?,
    val options: List<String>,
    val selectedIndex: Int,
    val correctIndex: Int,
    val explanation: String
) {
    val isCorrect: Boolean get() = selectedIndex == correctIndex

    val selectedAnswer: String get() = options.getOrNull(selectedIndex) ?: "—"

    val correctAnswer: String get() = options.getOrNull(correctIndex) ?: "—"
}

/** Вопрос, подготовленный к показу: варианты уже перемешаны. */
data class QuizQuestion(
    val question: Question,
    val options: List<String>,
    val correctIndex: Int
)

data class TestSummary(
    val category: QuestionCategory?,
    val total: Int,
    val correct: Int,
    val percent: Int,
    val passed: Boolean,
    val durationSec: Long,
    val answers: List<AnswerRecord>
)

data class TestResultDetail(
    val result: TestResult,
    val answers: List<AnswerRecord>
)

data class TestStats(
    val completed: Int = 0,
    val averagePercent: Int = 0,
    val bestPercent: Int = 0,
    val passedCount: Int = 0
) {
    companion object {
        fun fromResults(results: List<TestResult>): TestStats {
            if (results.isEmpty()) return TestStats()
            return TestStats(
                completed = results.size,
                averagePercent = results.sumOf { it.percent } / results.size,
                bestPercent = results.maxOf { it.percent },
                passedCount = results.count { it.passed }
            )
        }
    }
}
