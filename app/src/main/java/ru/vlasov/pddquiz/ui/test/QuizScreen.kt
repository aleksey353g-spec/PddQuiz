package ru.vlasov.pddquiz.ui.test

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.vlasov.pddquiz.ui.components.ErrorScreen
import ru.vlasov.pddquiz.ui.components.LoadingScreen
import ru.vlasov.pddquiz.ui.components.PddCard
import ru.vlasov.pddquiz.ui.components.PddTopBar
import ru.vlasov.pddquiz.ui.components.PrimaryButton
import ru.vlasov.pddquiz.ui.components.SignImage
import ru.vlasov.pddquiz.ui.util.formatDuration
import ru.vlasov.pddquiz.ui.util.rememberPddFactory

@Composable
fun QuizScreen(
    onFinished: (Long) -> Unit,
    onExit: () -> Unit
) {
    val viewModel: QuizViewModel = viewModel(factory = rememberPddFactory())
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showExitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.resultId) {
        state.resultId?.let(onFinished)
    }

    BackHandler(enabled = state.resultId == null) {
        showExitDialog = true
    }

    if (state.loading) {
        LoadingScreen("Подбираем вопросы…")
        return
    }

    val question = state.currentQuestion
    if (question == null) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { PddTopBar(title = "Тест", onBack = onExit) }
        ) { padding ->
            ErrorScreen(
                message = state.error ?: "Вопросы не найдены",
                modifier = Modifier.padding(padding)
            )
        }
        return
    }

    val optionShape = RoundedCornerShape(18.dp)
    val letters = listOf("А", "Б", "В", "Г")
    val isCorrectAnswer = state.answered && state.selectedIndex == question.correctIndex

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(start = 8.dp, end = 16.dp, top = 4.dp, bottom = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { showExitDialog = true }) {
                        Icon(Icons.Filled.Close, contentDescription = "Закрыть тест")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Вопрос ${state.currentIndex + 1} из ${state.total}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = question.question.category.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = formatDuration(state.elapsedSeconds),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        },
        bottomBar = {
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
                        text = when {
                            state.answered && state.isLast -> "Завершить тест"
                            state.answered -> "Продолжить"
                            else -> "Ответить"
                        },
                        onClick = {
                            if (state.answered) viewModel.next() else viewModel.submitAnswer()
                        },
                        enabled = if (state.answered) !state.saving else state.selectedIndex != null,
                        loading = state.saving,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            PddCard(modifier = Modifier.fillMaxWidth()) {
                if (question.question.imageName != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        SignImage(
                            imageName = question.question.imageName,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize().padding(8.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Text(
                    text = question.question.text,
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Spacer(Modifier.height(16.dp))

            question.options.forEachIndexed { index, option ->
                val isSelected = state.selectedIndex == index
                val isCorrectOption = question.correctIndex == index

                val containerColor = when {
                    state.answered && isCorrectOption -> MaterialTheme.colorScheme.tertiaryContainer
                    state.answered && isSelected -> MaterialTheme.colorScheme.errorContainer
                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderColor = when {
                    state.answered && isCorrectOption -> MaterialTheme.colorScheme.tertiary
                    state.answered && isSelected -> MaterialTheme.colorScheme.error
                    isSelected -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                val contentColor = when {
                    state.answered && isCorrectOption -> MaterialTheme.colorScheme.onTertiaryContainer
                    state.answered && isSelected -> MaterialTheme.colorScheme.onErrorContainer
                    isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> MaterialTheme.colorScheme.onSurface
                }
                val borderWidth = if (isSelected || (state.answered && isCorrectOption)) 2.dp else 1.dp

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(optionShape)
                        .clickable(enabled = !state.answered) { viewModel.selectOption(index) },
                    shape = optionShape,
                    color = containerColor,
                    border = BorderStroke(borderWidth, borderColor)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(borderColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letters.getOrElse(index) { (index + 1).toString() },
                                color = contentColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = option,
                            color = contentColor,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        if (state.answered && isCorrectOption) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        } else if (state.answered && isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Cancel,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            if (state.answered) {
                val feedbackContainer = if (isCorrectAnswer) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.errorContainer
                }
                val feedbackContent = if (isCorrectAnswer) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                    MaterialTheme.colorScheme.onErrorContainer
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = feedbackContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(16.dp)) {
                        Icon(
                            imageVector = if (isCorrectAnswer) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                            contentDescription = null,
                            tint = feedbackContent
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isCorrectAnswer) "Правильный ответ!" else "Неверный ответ!",
                                style = MaterialTheme.typography.titleMedium,
                                color = feedbackContent
                            )
                            if (!isCorrectAnswer) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Правильный вариант: ${question.options.getOrNull(question.correctIndex) ?: ""}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = feedbackContent
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = question.question.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = feedbackContent
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Прервать тест?") },
            text = { Text("Прогресс не сохранится, и попытка не попадёт в историю.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        onExit()
                    }
                ) {
                    Text("Выйти", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Продолжить")
                }
            }
        )
    }
}
