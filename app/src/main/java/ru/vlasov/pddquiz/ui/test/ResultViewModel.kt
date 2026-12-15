package ru.vlasov.pddquiz.ui.test

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.vlasov.pddquiz.data.repository.ResultRepository
import ru.vlasov.pddquiz.domain.model.TestResultDetail

data class ResultUiState(
    val loading: Boolean = true,
    val detail: TestResultDetail? = null,
    val error: String? = null
)

class ResultViewModel(
    private val resultRepository: ResultRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val resultId: Long = savedStateHandle.get<Long>("resultId") ?: 0L

    private val _uiState = MutableStateFlow(ResultUiState())
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val detail = runCatching { resultRepository.getDetail(resultId) }.getOrNull()
            _uiState.value = if (detail == null) {
                ResultUiState(loading = false, error = "Результат не найден")
            } else {
                ResultUiState(loading = false, detail = detail)
            }
        }
    }
}
