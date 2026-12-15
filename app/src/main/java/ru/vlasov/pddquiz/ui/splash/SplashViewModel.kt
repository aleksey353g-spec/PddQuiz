package ru.vlasov.pddquiz.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.vlasov.pddquiz.di.AppContainer
import ru.vlasov.pddquiz.ui.navigation.Routes

class SplashViewModel(private val container: AppContainer) : ViewModel() {

    private val _destination = MutableStateFlow<String?>(null)
    val destination: StateFlow<String?> = _destination.asStateFlow()

    init {
        viewModelScope.launch {
            delay(700)
            val user = runCatching {
                withContext(Dispatchers.IO) { container.ensureSeeded() }
                val current = container.authRepository.currentUser()
                if (current == null) container.authRepository.logout()
                current
            }.getOrNull()
            _destination.value = if (user != null) Routes.HOME else Routes.LOGIN
        }
    }
}
