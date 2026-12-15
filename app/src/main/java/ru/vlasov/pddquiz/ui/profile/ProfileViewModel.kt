package ru.vlasov.pddquiz.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.vlasov.pddquiz.data.repository.AuthRepository
import ru.vlasov.pddquiz.data.repository.ResultRepository
import ru.vlasov.pddquiz.data.repository.SettingsRepository
import ru.vlasov.pddquiz.domain.model.TestStats
import ru.vlasov.pddquiz.domain.model.ThemeMode
import ru.vlasov.pddquiz.domain.model.User
import ru.vlasov.pddquiz.worker.ReminderScheduler

data class ProfileUiState(
    val user: User? = null,
    val stats: TestStats = TestStats(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val remindersEnabled: Boolean = false,
    val loading: Boolean = true,
    val loggedOut: Boolean = false
)

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val resultRepository: ResultRepository,
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val user = runCatching { authRepository.currentUser() }.getOrNull()
            _uiState.update { it.copy(user = user, loading = false) }
            if (user != null) {
                resultRepository.observeHistory(user.id).collect { results ->
                    _uiState.update { it.copy(stats = TestStats.fromResults(results)) }
                }
            }
        }
        viewModelScope.launch {
            settingsRepository.themeMode.collect { mode ->
                _uiState.update { it.copy(themeMode = mode) }
            }
        }
        viewModelScope.launch {
            settingsRepository.remindersEnabled.collect { enabled ->
                _uiState.update { it.copy(remindersEnabled = enabled) }
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setRemindersEnabled(enabled)
            if (enabled) reminderScheduler.schedule() else reminderScheduler.cancel()
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { it.copy(loggedOut = true) }
        }
    }
}
