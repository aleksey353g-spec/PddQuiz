package ru.vlasov.pddquiz.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.vlasov.pddquiz.data.repository.AuthRepository
import ru.vlasov.pddquiz.data.repository.QuestionRepository
import ru.vlasov.pddquiz.domain.model.Question
import ru.vlasov.pddquiz.domain.model.UserRole
import ru.vlasov.pddquiz.ui.components.EmptyState
import ru.vlasov.pddquiz.ui.components.ErrorScreen
import ru.vlasov.pddquiz.ui.components.LoadingScreen
import ru.vlasov.pddquiz.ui.components.PddCard
import ru.vlasov.pddquiz.ui.components.PddTopBar
import ru.vlasov.pddquiz.ui.components.Pill
import ru.vlasov.pddquiz.ui.util.rememberPddFactory

data class AdminQuestionsUiState(
    val loading: Boolean = true,
    val allowed: Boolean = false,
    val questions: List<Question> = emptyList(),
    val error: String? = null
)

class AdminQuestionsViewModel(
    private val questionRepository: QuestionRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminQuestionsUiState())
    val uiState: StateFlow<AdminQuestionsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val user = runCatching { authRepository.currentUser() }.getOrNull()
            if (user?.role != UserRole.ADMIN) {
                _uiState.value = AdminQuestionsUiState(
                    loading = false,
                    allowed = false,
                    error = "Доступ только для администратора"
                )
                return@launch
            }
            _uiState.update { it.copy(allowed = true) }
            questionRepository.observeAll().collect { list ->
                _uiState.update { it.copy(questions = list, loading = false, error = null) }
            }
        }
    }

    fun delete(question: Question) {
        viewModelScope.launch {
            runCatching { questionRepository.delete(question) }
        }
    }
}

@Composable
fun AdminQuestionsScreen(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit
) {
    val viewModel: AdminQuestionsViewModel = viewModel(factory = rememberPddFactory())
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<Question?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PddTopBar(title = "Управление вопросами", onBack = onBack) },
        floatingActionButton = {
            if (state.allowed) {
                FloatingActionButton(
                    onClick = onAdd,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Добавить вопрос")
                }
            }
        }
    ) { padding ->
        when {
            state.loading -> LoadingScreen("Загружаем вопросы…")

            !state.allowed -> ErrorScreen(
                message = state.error ?: "Доступ запрещён",
                modifier = Modifier.padding(padding)
            )

            state.questions.isEmpty() -> EmptyState(
                icon = Icons.Filled.List,
                title = "Вопросов пока нет",
                text = "Добавьте первый вопрос, и он сразу появится в тестах.",
                modifier = Modifier.padding(padding),
                actionLabel = "Добавить вопрос",
                onAction = onAdd
            )

            else -> LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Всего вопросов: ${state.questions.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(state.questions, key = { it.id }) { question ->
                    AdminQuestionCard(
                        question = question,
                        onEdit = { onEdit(question.id) },
                        onDelete = { pendingDelete = question }
                    )
                }
            }
        }
    }

    pendingDelete?.let { question ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Удалить вопрос?") },
            text = { Text("Вопрос будет удалён из тестов. Уже сохранённая история попыток не изменится.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.delete(question)
                        pendingDelete = null
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun AdminQuestionCard(
    question: Question,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    PddCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Pill(text = question.category.title)
            Spacer(Modifier.weight(1f))
            Text(
                text = "ID ${question.id}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = question.text,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Правильный ответ: ${question.options.getOrNull(question.correctIndex) ?: "—"}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Изменить")
            }
            TextButton(
                onClick = onDelete,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Удалить")
            }
        }
    }
}
