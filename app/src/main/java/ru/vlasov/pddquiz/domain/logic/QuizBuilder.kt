package ru.vlasov.pddquiz.domain.logic

import ru.vlasov.pddquiz.domain.model.Question
import ru.vlasov.pddquiz.domain.model.QuestionCategory
import ru.vlasov.pddquiz.domain.model.QuizQuestion
import kotlin.random.Random

/**
 * Формирует тест: отбирает вопросы выбранной темы в случайном порядке
 * и перемешивает варианты ответа, сохраняя привязку правильного ответа.
 */
class QuizBuilder(private val random: Random = Random.Default) {

    fun build(questions: List<Question>, category: QuestionCategory?, count: Int): List<QuizQuestion> {
        if (count <= 0) return emptyList()
        val pool = if (category == null) questions else questions.filter { it.category == category }
        return pool.shuffled(random).take(count).map { question -> prepare(question) }
    }

    fun availableCount(questions: List<Question>, category: QuestionCategory?): Int =
        if (category == null) questions.size else questions.count { it.category == category }

    private fun prepare(question: Question): QuizQuestion {
        val original = question.options
        if (original.size < 2 || question.correctIndex !in original.indices) {
            return QuizQuestion(
                question = question,
                options = original,
                correctIndex = question.correctIndex.coerceIn(0, (original.size - 1).coerceAtLeast(0))
            )
        }
        val order = original.indices.shuffled(random)
        return QuizQuestion(
            question = question,
            options = order.map { original[it] },
            correctIndex = order.indexOf(question.correctIndex)
        )
    }
}
