package ru.vlasov.pddquiz.ui.signs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.vlasov.pddquiz.data.repository.SignRepository
import ru.vlasov.pddquiz.domain.model.Sign
import ru.vlasov.pddquiz.ui.components.ErrorScreen
import ru.vlasov.pddquiz.ui.components.LoadingScreen
import ru.vlasov.pddquiz.ui.components.PddCard
import ru.vlasov.pddquiz.ui.components.PddTopBar
import ru.vlasov.pddquiz.ui.components.Pill
import ru.vlasov.pddquiz.ui.components.SignImage
import ru.vlasov.pddquiz.ui.util.rememberPddFactory

data class SignDetailUiState(
    val loading: Boolean = true,
    val sign: Sign? = null,
    val error: String? = null
)

class SignDetailViewModel(
    private val signRepository: SignRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val signId: Long = savedStateHandle.get<Long>("signId") ?: 0L

    private val _uiState = MutableStateFlow(SignDetailUiState())
    val uiState: StateFlow<SignDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val sign = runCatching { signRepository.getById(signId) }.getOrNull()
            _uiState.value = if (sign == null) {
                SignDetailUiState(loading = false, error = "Знак не найден")
            } else {
                SignDetailUiState(loading = false, sign = sign)
            }
        }
    }
}

@Composable
fun SignDetailScreen(onBack: () -> Unit) {
    val viewModel: SignDetailViewModel = viewModel(factory = rememberPddFactory())
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sign = state.sign

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PddTopBar(title = "Дорожный знак", onBack = onBack) }
    ) { padding ->
        when {
            state.loading -> LoadingScreen("Загружаем знак…")

            sign == null -> ErrorScreen(
                message = state.error ?: "Знак не найден",
                modifier = Modifier.padding(padding)
            )

            else -> Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(8.dp))

                PddCard(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        SignImage(
                            imageName = sign.imageName,
                            contentDescription = sign.name,
                            modifier = Modifier.fillMaxSize().padding(8.dp)
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Pill(text = sign.category.title)
                Spacer(Modifier.height(10.dp))
                Text(text = sign.name, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = sign.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(20.dp))

                PddCard(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    borderColor = Color.Transparent
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Значение этого знака встречается в вопросах тестов. Закрепите материал в разделе «Приступить к тесту».",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
