package ru.vlasov.pddquiz.ui.test

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.vlasov.pddquiz.data.repository.QuestionRepository
import ru.vlasov.pddquiz.domain.model.QuestionCategory

data class TestSetupUiState(
    val loading: Boolean = true,
    val totalQuestions: Int = 0,
    val counts: Map<QuestionCategory, Int> = emptyMap(),
    val selectedCategory: QuestionCategory? = null,
    val selectedCount: Int = 5
) {
    val countOptions: List<Int> get() = listOf(5, 10, 15)

    val available: Int
        get() = selectedCategory?.let { counts[it] } ?: totalQuestions

    val effectiveCount: Int
        get() = minOf(selectedCount, available)

    val canStart: Boolean
        get() = available > 0

    fun isCountEnabled(count: Int): Boolean = count <= available
}

class TestSetupViewModel(private val questionRepository: QuestionRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(TestSetupUiState())
    val uiState: StateFlow<TestSetupUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val questions = runCatching { questionRepository.getAll() }.getOrDefault(emptyList())
            val counts = QuestionCategory.entries.associateWith { category ->
                questions.count { it.category == category }
            }
            _uiState.update {
                it.copy(
                    loading = false,
                    totalQuestions = questions.size,
                    counts = counts,
                    selectedCount = if (questions.size >= 5) 5 else questions.size.coerceAtLeast(1)
                )
            }
        }
    }

    fun selectCategory(category: QuestionCategory?) {
        _uiState.update { state ->
            val available = category?.let { state.counts[it] } ?: state.totalQuestions
            val largestFittingOption = state.countOptions.lastOrNull { it <= available }
            val newCount = when {
                state.selectedCount <= available -> state.selectedCount
                largestFittingOption != null -> largestFittingOption
                else -> available.coerceAtLeast(1)
            }
            state.copy(selectedCategory = category, selectedCount = newCount)
        }
    }

    fun selectCount(count: Int) {
        _uiState.update { state ->
            if (count <= state.available) state.copy(selectedCount = count) else state
        }
    }
}
