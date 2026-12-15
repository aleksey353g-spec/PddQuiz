package ru.vlasov.pddquiz.domain.logic

/** Единая логика подсчёта результата теста. */
object TestScorer {
    const val PASS_PERCENT = 80

    fun percent(correct: Int, total: Int): Int =
        if (total <= 0) 0 else correct * 100 / total

    fun isPassed(correct: Int, total: Int): Boolean =
        total > 0 && correct * 100 >= PASS_PERCENT * total
}
