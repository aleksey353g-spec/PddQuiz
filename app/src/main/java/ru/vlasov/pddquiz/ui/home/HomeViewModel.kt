package ru.vlasov.pddquiz.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.vlasov.pddquiz.data.repository.AuthRepository
import ru.vlasov.pddquiz.data.repository.ResultRepository
import ru.vlasov.pddquiz.domain.model.TestStats
import ru.vlasov.pddquiz.domain.model.UserRole

data class HomeUiState(
    val userName: String = "",
    val stats: TestStats = TestStats(),
    val isAdmin: Boolean = false,
    val loading: Boolean = true
)

class HomeViewModel(
    private val authRepository: AuthRepository,
    private val resultRepository: ResultRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val user = authRepository.currentUser()
            if (user == null) {
                _uiState.update { it.copy(loading = false) }
                return@launch
            }
            resultRepository.observeHistory(user.id).collect { results ->
                _uiState.update {
                    it.copy(
                        userName = user.name,
                        stats = TestStats.fromResults(results),
                        isAdmin = user.role == UserRole.ADMIN,
                        loading = false
                    )
                }
            }
        }
    }
}
