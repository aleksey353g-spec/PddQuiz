package ru.vlasov.pddquiz.ui.test

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.vlasov.pddquiz.domain.logic.TestScorer
import ru.vlasov.pddquiz.domain.model.AnswerRecord
import ru.vlasov.pddquiz.domain.model.TestResultDetail
import ru.vlasov.pddquiz.ui.components.ErrorScreen
import ru.vlasov.pddquiz.ui.components.LoadingScreen
import ru.vlasov.pddquiz.ui.components.PddCard
import ru.vlasov.pddquiz.ui.components.PddTopBar
import ru.vlasov.pddquiz.ui.components.PrimaryButton
import ru.vlasov.pddquiz.ui.components.SecondaryButton
import ru.vlasov.pddquiz.ui.components.StatCard
import ru.vlasov.pddquiz.ui.util.formatDateTime
import ru.vlasov.pddquiz.ui.util.formatDuration
import ru.vlasov.pddquiz.ui.util.rememberPddFactory

@Composable
fun ResultScreen(
    onBack: () -> Unit,
    onHome: () -> Unit,
    onRetake: () -> Unit
) {
    val viewModel: ResultViewModel = viewModel(factory = rememberPddFactory())
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val detail = state.detail

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PddTopBar(title = "Результат", onBack = onBack) }
    ) { padding ->
        when {
            state.loading -> LoadingScreen("Загружаем результат…")
            detail == null -> ErrorScreen(
                message = state.error ?: "Результат не найден",
                modifier = Modifier.padding(padding)
            )
            else -> ResultContent(
                detail = detail,
                onHome = onHome,
                onRetake = onRetake,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun ResultContent(
    detail: TestResultDetail,
    onHome: () -> Unit,
    onRetake: () -> Unit,
    modifier: Modifier = Modifier
) {
    val result = detail.result
    val accent = if (result.passed) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.error
    }
    val accentContainer = if (result.passed) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(accentContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (result.passed) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = if (result.passed) "Тест пройден успешно" else "Тест не пройден",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${result.percent}% • проходной балл ${TestScorer.PASS_PERCENT}%",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "${result.correct} из ${result.total}",
            style = MaterialTheme.typography.headlineMedium,
            color = accent,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)) {
            StatCard(
                value = result.correct.toString(),
                label = "Верно",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                value = (result.total - result.correct).toString(),
                label = "Ошибки",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                value = formatDuration(result.durationSec),
                label = "Время",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = "${result.category?.title ?: "Все темы"} • ${formatDateTime(result.createdAt)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))
        Text("Разбор ответов", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        if (detail.answers.isEmpty()) {
            Text(
                text = "Детали ответов недоступны",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            detail.answers.forEach { answer ->
                ReviewCard(answer = answer)
                Spacer(Modifier.height(10.dp))
            }
        }

        Spacer(Modifier.height(8.dp))
        PrimaryButton(
            text = "Пройти ещё раз",
            onClick = onRetake,
            icon = Icons.Filled.Refresh
        )
        Spacer(Modifier.height(10.dp))
        SecondaryButton(
            text = "На главную",
            onClick = onHome,
            icon = Icons.Filled.Home
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ReviewCard(answer: AnswerRecord) {
    val accent = if (answer.isCorrect) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.error
    }

    PddCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = if (answer.isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = answer.questionText,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Ваш ответ: ${answer.selectedAnswer}",
            style = MaterialTheme.typography.bodyMedium,
            color = if (answer.isCorrect) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error
        )
        if (!answer.isCorrect) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Правильный ответ: ${answer.correctAnswer}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.tertiary
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = answer.explanation,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
