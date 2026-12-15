package ru.vlasov.pddquiz.ui.test

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import ru.vlasov.pddquiz.data.repository.AuthRepository
import ru.vlasov.pddquiz.data.repository.QuestionRepository
import ru.vlasov.pddquiz.data.repository.ResultRepository
import ru.vlasov.pddquiz.domain.logic.QuizBuilder
import ru.vlasov.pddquiz.domain.logic.TestScorer
import ru.vlasov.pddquiz.domain.model.AnswerRecord
import ru.vlasov.pddquiz.domain.model.QuestionCategory
import ru.vlasov.pddquiz.domain.model.QuizQuestion
import ru.vlasov.pddquiz.domain.model.TestSummary

data class QuizUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedIndex: Int? = null,
    val answered: Boolean = false,
    val answers: List<AnswerRecord> = emptyList(),
    val elapsedSeconds: Long = 0,
    val saving: Boolean = false,
    val resultId: Long? = null
) {
    val currentQuestion: QuizQuestion? get() = questions.getOrNull(currentIndex)
    val total: Int get() = questions.size
    val isLast: Boolean get() = currentIndex == questions.lastIndex
    val progress: Float get() = if (total == 0) 0f else answers.size.toFloat() / total
}

class QuizViewModel(
    private val questionRepository: QuestionRepository,
    private val resultRepository: ResultRepository,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val categoryArg: String = savedStateHandle.get<String>("category") ?: ALL_CATEGORIES
    private val countArg: Int = savedStateHandle.get<Int>("count") ?: 5

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        loadQuestions()
        viewModelScope.launch {
            while (isActive) {
                delay(1000)
                val state = _uiState.value
                if (!state.loading && state.questions.isNotEmpty() && !state.saving && state.resultId == null) {
                    _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                }
            }
        }
    }

    private fun loadQuestions() {
        viewModelScope.launch {
            val category = QuestionCategory.fromNameOrNull(categoryArg)
            val quiz = runCatching {
                QuizBuilder().build(questionRepository.getAll(), category, countArg)
            }.getOrDefault(emptyList())

            if (quiz.isEmpty()) {
                _uiState.update {
                    it.copy(
                        loading = false,
                        error = "Не удалось загрузить вопросы. Попробуйте позже."
                    )
                }
            } else {
                _uiState.update { it.copy(loading = false, questions = quiz, error = null) }
            }
        }
    }

    fun selectOption(index: Int) {
        _uiState.update { state ->
            val options = state.currentQuestion?.options ?: emptyList()
            if (state.answered || index !in options.indices) {
                state
            } else {
                state.copy(selectedIndex = index)
            }
        }
    }

    fun submitAnswer() {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        val selected = state.selectedIndex ?: return
        if (state.answered) return

        val record = AnswerRecord(
            questionId = question.question.id,
            questionText = question.question.text,
            category = question.question.category,
            imageName = question.question.imageName,
            options = question.options,
            selectedIndex = selected,
            correctIndex = question.correctIndex,
            explanation = question.question.explanation
        )
        _uiState.update { it.copy(answers = it.answers + record, answered = true) }
    }

    fun next() {
        val state = _uiState.value
        if (!state.answered) return
        if (state.isLast) {
            finish()
        } else {
            _uiState.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    selectedIndex = null,
                    answered = false
                )
            }
        }
    }

    fun finish() {
        val state = _uiState.value
        if (state.saving || state.resultId != null) return

        _uiState.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            val userId = authRepository.currentUserId.first()
            if (userId == null) {
                _uiState.update {
                    it.copy(saving = false, error = "Сессия истекла. Войдите в аккаунт снова.")
                }
                return@launch
            }
            val total = state.questions.size
            val correct = state.answers.count { it.isCorrect }
            val summary = TestSummary(
                category = QuestionCategory.fromNameOrNull(categoryArg),
                total = total,
                correct = correct,
                percent = TestScorer.percent(correct, total),
                passed = TestScorer.isPassed(correct, total),
                durationSec = state.elapsedSeconds,
                answers = state.answers
            )
            val saved = runCatching { resultRepository.save(userId, summary) }
            saved.onSuccess { id ->
                _uiState.update { it.copy(saving = false, resultId = id) }
            }.onFailure {
                _uiState.update {
                    it.copy(saving = false, error = "Не удалось сохранить результат. Попробуйте ещё раз.")
                }
            }
        }
    }
}
