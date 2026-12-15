package ru.vlasov.pddquiz.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.vlasov.pddquiz.data.repository.AuthRepository
import ru.vlasov.pddquiz.data.repository.ResultRepository
import ru.vlasov.pddquiz.domain.model.TestResult
import ru.vlasov.pddquiz.domain.model.TestStats

enum class HistoryFilter(val title: String) {
    ALL("Все"),
    PASSED("Сданные"),
    FAILED("Несданные")
}

data class HistoryUiState(
    val loading: Boolean = true,
    val filter: HistoryFilter = HistoryFilter.ALL,
    val items: List<TestResult> = emptyList(),
    val allCount: Int = 0,
    val averagePercent: Int = 0
)

class HistoryViewModel(
    private val resultRepository: ResultRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    private val filter = MutableStateFlow(HistoryFilter.ALL)

    init {
        viewModelScope.launch {
            val userId = authRepository.currentUserId.first()
            if (userId == null) {
                _uiState.update { it.copy(loading = false) }
                return@launch
            }
            combine(resultRepository.observeHistory(userId), filter) { all, currentFilter ->
                val filtered = when (currentFilter) {
                    HistoryFilter.ALL -> all
                    HistoryFilter.PASSED -> all.filter { it.passed }
                    HistoryFilter.FAILED -> all.filter { !it.passed }
                }
                HistoryUiState(
                    loading = false,
                    filter = currentFilter,
                    items = filtered,
                    allCount = all.size,
                    averagePercent = TestStats.fromResults(all).averagePercent
                )
            }.collect { newState -> _uiState.value = newState }
        }
    }

    fun setFilter(newFilter: HistoryFilter) {
        filter.value = newFilter
    }
}
