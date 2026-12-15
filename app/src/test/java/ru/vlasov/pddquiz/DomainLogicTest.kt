package ru.vlasov.pddquiz

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.vlasov.pddquiz.domain.logic.QuizBuilder
import ru.vlasov.pddquiz.domain.logic.TestScorer
import ru.vlasov.pddquiz.domain.model.Question
import ru.vlasov.pddquiz.domain.model.QuestionCategory
import ru.vlasov.pddquiz.domain.model.TestResult
import ru.vlasov.pddquiz.domain.model.TestStats
import ru.vlasov.pddquiz.domain.validation.QuestionValidator
import kotlin.random.Random

class TestScorerTest {

    @Test
    fun percentIsCalculated() {
        assertEquals(80, TestScorer.percent(8, 10))
        assertEquals(70, TestScorer.percent(7, 10))
        assertEquals(0, TestScorer.percent(0, 0))
    }

    @Test
    fun eightyPercentIsPassing() {
        assertTrue(TestScorer.isPassed(8, 10))
    }

    @Test
    fun belowThresholdFails() {
        assertFalse(TestScorer.isPassed(7, 10))
    }

    @Test
    fun boundaryForFiveQuestions() {
        assertTrue(TestScorer.isPassed(4, 5))
        assertFalse(TestScorer.isPassed(3, 5))
    }

    @Test
    fun emptyTestNeverPasses() {
        assertFalse(TestScorer.isPassed(0, 0))
    }

    @Test
    fun statsAreAggregated() {
        val results = listOf(result(1, 80, true), result(2, 60, false), result(3, 100, true))
        val stats = TestStats.fromResults(results)
        assertEquals(3, stats.completed)
        assertEquals(80, stats.averagePercent)
        assertEquals(100, stats.bestPercent)
        assertEquals(2, stats.passedCount)
    }

    @Test
    fun emptyStatsAreZero() {
        assertEquals(TestStats(), TestStats.fromResults(emptyList()))
    }

    private fun result(id: Long, percent: Int, passed: Boolean) = TestResult(
        id = id,
        userId = 1L,
        category = null,
        total = 10,
        correct = percent / 10,
        percent = percent,
        passed = passed,
        durationSec = 60L,
        createdAt = id
    )
}

class QuizBuilderTest {

    private val questions = listOf(
        question(1, QuestionCategory.SIGNS, 0),
        question(2, QuestionCategory.SIGNS, 1),
        question(3, QuestionCategory.SIGNS, 2),
        question(4, QuestionCategory.SAFETY, 3),
        question(5, QuestionCategory.SAFETY, 1)
    )

    private fun question(id: Long, category: QuestionCategory, correctIndex: Int) = Question(
        id = id,
        category = category,
        text = "Вопрос $id",
        options = listOf("A$id", "B$id", "C$id", "D$id"),
        correctIndex = correctIndex,
        explanation = "Пояснение"
    )

    @Test
    fun categoryFilterIsRespected() {
        val quiz = QuizBuilder(Random(7)).build(questions, QuestionCategory.SAFETY, 10)
        assertEquals(2, quiz.size)
        assertTrue(quiz.all { it.question.category == QuestionCategory.SAFETY })
    }

    @Test
    fun requestedCountIsRespected() {
        val quiz = QuizBuilder(Random(7)).build(questions, null, 3)
        assertEquals(3, quiz.size)
    }

    @Test
    fun countLargerThanPoolReturnsWholePool() {
        val quiz = QuizBuilder(Random(7)).build(questions, QuestionCategory.SIGNS, 50)
        assertEquals(3, quiz.size)
    }

    @Test
    fun optionShuffleKeepsCorrectAnswer() {
        val quiz = QuizBuilder(Random(42)).build(questions, null, 5)
        quiz.forEach { item ->
            val originalCorrect = item.question.options[item.question.correctIndex]
            assertEquals(originalCorrect, item.options[item.correctIndex])
            assertEquals(item.question.options.toSet(), item.options.toSet())
        }
    }

    @Test
    fun zeroCountReturnsEmptyList() {
        assertTrue(QuizBuilder(Random(1)).build(questions, null, 0).isEmpty())
    }

    @Test
    fun availableCountIsCalculated() {
        val builder = QuizBuilder(Random(1))
        assertEquals(5, builder.availableCount(questions, null))
        assertEquals(3, builder.availableCount(questions, QuestionCategory.SIGNS))
    }
}

class QuestionValidatorTest {

    private val options = listOf("A", "B", "C", "D")

    @Test
    fun validQuestionHasNoErrors() {
        val errors = QuestionValidator.validate("Вопрос?", options, 2, "Пояснение")
        assertFalse(errors.hasErrors)
    }

    @Test
    fun blankTextIsReported() {
        assertTrue(QuestionValidator.validate(" ", options, 0, "Пояснение").textError)
    }

    @Test
    fun emptyOptionIsReported() {
        val errors = QuestionValidator.validate("Вопрос?", listOf("A", "", "C", "D"), 0, "Пояснение")
        assertEquals(setOf(1), errors.optionErrors)
    }

    @Test
    fun emptyExplanationIsReported() {
        assertTrue(QuestionValidator.validate("Вопрос?", options, 0, "").explanationError)
    }

    @Test
    fun correctIndexOutOfRangeIsReported() {
        assertTrue(QuestionValidator.validate("Вопрос?", options, 5, "Пояснение").correctError)
    }
}
