package ru.vlasov.pddquiz.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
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
import ru.vlasov.pddquiz.data.repository.SignRepository
import ru.vlasov.pddquiz.domain.model.Question
import ru.vlasov.pddquiz.domain.model.QuestionCategory
import ru.vlasov.pddquiz.domain.model.Sign
import ru.vlasov.pddquiz.domain.model.UserRole
import ru.vlasov.pddquiz.domain.validation.QuestionFormErrors
import ru.vlasov.pddquiz.domain.validation.QuestionValidator
import ru.vlasov.pddquiz.ui.components.ErrorScreen
import ru.vlasov.pddquiz.ui.components.LoadingScreen
import ru.vlasov.pddquiz.ui.components.PddTopBar
import ru.vlasov.pddquiz.ui.components.PrimaryButton
import ru.vlasov.pddquiz.ui.components.SignImage
import ru.vlasov.pddquiz.ui.util.rememberPddFactory

data class AdminQuestionEditUiState(
    val loading: Boolean = true,
    val allowed: Boolean = true,
    val isNew: Boolean = true,
    val text: String = "",
    val options: List<String> = listOf("", "", "", ""),
    val correctIndex: Int = 0,
    val explanation: String = "",
    val category: QuestionCategory = QuestionCategory.SIGNS,
    val imageName: String? = null,
    val signs: List<Sign> = emptyList(),
    val errors: QuestionFormErrors = QuestionFormErrors(),
    val saving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null
)

class AdminQuestionEditViewModel(
    private val questionRepository: QuestionRepository,
    private val signRepository: SignRepository,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val questionId: Long = savedStateHandle.get<Long>("questionId") ?: 0L
    private var editing: Question? = null

    private val _uiState = MutableStateFlow(AdminQuestionEditUiState())
    val uiState: StateFlow<AdminQuestionEditUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val user = runCatching { authRepository.currentUser() }.getOrNull()
            if (user?.role != UserRole.ADMIN) {
                _uiState.value = AdminQuestionEditUiState(
                    loading = false,
                    allowed = false,
                    error = "Доступ только для администратора"
                )
                return@launch
            }
            val signs = runCatching { signRepository.getAll() }.getOrDefault(emptyList())
            val existing = if (questionId > 0) {
                runCatching { questionRepository.getById(questionId) }.getOrNull()
            } else {
                null
            }
            editing = existing
            if (existing != null) {
                val options = existing.options.take(4).let { current ->
                    if (current.size < 4) current + List(4 - current.size) { "" } else current
                }
                _uiState.update {
                    it.copy(
                        loading = false,
                        allowed = true,
                        isNew = false,
                        text = existing.text,
                        options = options,
                        correctIndex = existing.correctIndex.coerceIn(0, 3),
                        explanation = existing.explanation,
                        category = existing.category,
                        imageName = existing.imageName,
                        signs = signs
                    )
                }
            } else {
                _uiState.update {
                    it.copy(loading = false, allowed = true, isNew = true, signs = signs)
                }
            }
        }
    }

    fun onTextChange(value: String) {
        _uiState.update { it.copy(text = value, errors = it.errors.copy(textError = false)) }
    }

    fun onOptionChange(index: Int, value: String) {
        _uiState.update { state ->
            val options = state.options.toMutableList()
            if (index in options.indices) options[index] = value
            state.copy(
                options = options,
                errors = state.errors.copy(optionErrors = state.errors.optionErrors - index)
            )
        }
    }

    fun setCorrectIndex(index: Int) {
        _uiState.update { it.copy(correctIndex = index, errors = it.errors.copy(correctError = false)) }
    }

    fun onExplanationChange(value: String) {
        _uiState.update { it.copy(explanation = value, errors = it.errors.copy(explanationError = false)) }
    }

    fun setCategory(category: QuestionCategory) {
        _uiState.update { it.copy(category = category) }
    }

    fun setImageName(imageName: String?) {
        _uiState.update { it.copy(imageName = imageName) }
    }

    fun save() {
        val state = _uiState.value
        if (state.saving) return

        val errors = QuestionValidator.validate(
            text = state.text,
            options = state.options,
            correctIndex = state.correctIndex,
            explanation = state.explanation
        )
        if (errors.hasErrors) {
            _uiState.update { it.copy(errors = errors, error = null) }
            return
        }

        _uiState.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            val current = editing
            val question = Question(
                id = current?.id ?: 0L,
                category = state.category,
                text = state.text.trim(),
                options = state.options.map { it.trim() },
                correctIndex = state.correctIndex,
                explanation = state.explanation.trim(),
                imageName = state.imageName,
                difficulty = current?.difficulty ?: 2
            )
            val result = runCatching {
                if (current == null) {
                    questionRepository.insert(question)
                } else {
                    questionRepository.update(question)
                }
            }
            result.onSuccess {
                _uiState.update { it.copy(saving = false, saved = true) }
            }.onFailure {
                _uiState.update { it.copy(saving = false, error = "Не удалось сохранить вопрос") }
            }
        }
    }
}

@Composable
fun AdminQuestionEditScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val viewModel: AdminQuestionEditViewModel = viewModel(factory = rememberPddFactory())
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) {
        if (state.saved) onSaved()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PddTopBar(
                title = if (state.isNew) "Новый вопрос" else "Редактирование вопроса",
                onBack = onBack
            )
        },
        bottomBar = {
            if (state.allowed && !state.loading) {
                Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                    Column(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        state.error?.let { errorText ->
                            Text(
                                text = errorText,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        PrimaryButton(
                            text = if (state.isNew) "Добавить вопрос" else "Сохранить изменения",
                            onClick = viewModel::save,
                            loading = state.saving,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    ) { padding ->
        when {
            state.loading -> LoadingScreen("Загружаем вопрос…")

            !state.allowed -> ErrorScreen(
                message = state.error ?: "Доступ запрещён",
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

                Text("Тема", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                CategorySelector(category = state.category, onSelect = viewModel::setCategory)

                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = state.text,
                    onValueChange = viewModel::onTextChange,
                    label = { Text("Текст вопроса") },
                    minLines = 3,
                    isError = state.errors.textError,
                    supportingText = {
                        if (state.errors.textError) {
                            Text("Введите вопрос (от 5 до 400 символов)")
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(14.dp))
                Text("Варианты ответов", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))

                state.options.forEachIndexed { index, option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = state.correctIndex == index,
                            onClick = { viewModel.setCorrectIndex(index) }
                        )
                        OutlinedTextField(
                            value = option,
                            onValueChange = { value -> viewModel.onOptionChange(index, value) },
                            label = { Text("Вариант ${index + 1}") },
                            singleLine = true,
                            isError = index in state.errors.optionErrors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (index in state.errors.optionErrors) {
                        Text(
                            text = "Заполните вариант ответа",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 48.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }

                Text(
                    text = "Правильный ответ: вариант ${state.correctIndex + 1}. Отметьте его переключателем слева.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(16.dp))
                Text("Изображение знака (необязательно)", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                ImageSelector(
                    signs = state.signs,
                    imageName = state.imageName,
                    onSelect = viewModel::setImageName
                )
                if (state.imageName != null) {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        SignImage(
                            imageName = state.imageName,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize().padding(4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = state.explanation,
                    onValueChange = viewModel::onExplanationChange,
                    label = { Text("Пояснение к ответу") },
                    minLines = 3,
                    isError = state.errors.explanationError,
                    supportingText = {
                        if (state.errors.explanationError) {
                            Text("Добавьте пояснение (минимум 5 символов)")
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun CategorySelector(
    category: QuestionCategory,
    onSelect: (QuestionCategory) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = category.title,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            QuestionCategory.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.title) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ImageSelector(
    signs: List<Sign>,
    imageName: String?,
    onSelect: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val currentName = signs.firstOrNull { it.imageName == imageName }?.name ?: "Без изображения"
    Box {
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = currentName,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Без изображения") },
                onClick = {
                    onSelect(null)
                    expanded = false
                }
            )
            signs.forEach { sign ->
                DropdownMenuItem(
                    text = { Text(sign.name) },
                    onClick = {
                        onSelect(sign.imageName)
                        expanded = false
                    }
                )
            }
        }
    }
}
