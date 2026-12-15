package ru.vlasov.pddquiz.domain.validation

data class QuestionFormErrors(
    val textError: Boolean = false,
    val optionErrors: Set<Int> = emptySet(),
    val explanationError: Boolean = false,
    val correctError: Boolean = false
) {
    val hasErrors: Boolean
        get() = textError || optionErrors.isNotEmpty() || explanationError || correctError
}

/** Проверка формы вопроса в административной панели. */
object QuestionValidator {
    private const val MIN_TEXT_LENGTH = 5
    private const val MAX_TEXT_LENGTH = 400

    fun validate(
        text: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String
    ): QuestionFormErrors {
        val trimmedText = text.trim()
        return QuestionFormErrors(
            textError = trimmedText.length < MIN_TEXT_LENGTH || trimmedText.length > MAX_TEXT_LENGTH,
            optionErrors = options.mapIndexedNotNull { index, option ->
                if (option.trim().isEmpty()) index else null
            }.toSet(),
            explanationError = explanation.trim().length < MIN_TEXT_LENGTH,
            correctError = correctIndex !in options.indices
        )
    }
}
