package ru.vlasov.pddquiz.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.vlasov.pddquiz.data.repository.AuthRepository
import ru.vlasov.pddquiz.data.repository.AuthResult
import ru.vlasov.pddquiz.domain.validation.AuthValidator
import ru.vlasov.pddquiz.ui.util.asText

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val loginSuccess: Boolean = false
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, error = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, error = null) }
    }

    fun login() {
        val state = _uiState.value
        if (state.loading) return

        AuthValidator.validateEmail(state.email)?.let { error ->
            _uiState.update { it.copy(error = error.asText()) }
            return
        }
        if (state.password.isEmpty()) {
            _uiState.update { it.copy(error = "Введите пароль") }
            return
        }

        _uiState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val result = authRepository.login(state.email, state.password)) {
                is AuthResult.Success -> _uiState.update {
                    it.copy(loading = false, loginSuccess = true, error = null)
                }
                is AuthResult.Failure -> _uiState.update {
                    it.copy(loading = false, error = result.error.asText())
                }
            }
        }
    }
}

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmation: String = "",
    val acceptedTerms: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null,
    val termsError: String? = null,
    val generalError: String? = null,
    val loading: Boolean = false,
    val success: Boolean = false
)

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null, generalError = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, generalError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, generalError = null) }
    }

    fun onConfirmationChange(value: String) {
        _uiState.update { it.copy(confirmation = value, confirmError = null, generalError = null) }
    }

    fun toggleTerms() {
        _uiState.update { it.copy(acceptedTerms = !it.acceptedTerms, termsError = null) }
    }

    fun register() {
        val state = _uiState.value
        if (state.loading) return

        val nameError = AuthValidator.validateName(state.name)?.asText()
        val emailError = AuthValidator.validateEmail(state.email)?.asText()
        val passwordError = AuthValidator.validatePassword(state.password)?.asText()
        val confirmError = AuthValidator.validateConfirmation(state.password, state.confirmation)?.asText()
        val termsError = if (!state.acceptedTerms) "Необходимо принять условия использования" else null

        if (nameError != null || emailError != null || passwordError != null ||
            confirmError != null || termsError != null
        ) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmError = confirmError,
                    termsError = termsError,
                    generalError = null
                )
            }
            return
        }

        _uiState.update { it.copy(loading = true, generalError = null) }
        viewModelScope.launch {
            when (val result = authRepository.register(state.name, state.email, state.password)) {
                is AuthResult.Success -> _uiState.update {
                    it.copy(loading = false, success = true)
                }
                is AuthResult.Failure -> _uiState.update {
                    it.copy(loading = false, generalError = result.error.asText())
                }
            }
        }
    }
}
