@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package ru.vlasov.pddquiz.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.vlasov.pddquiz.domain.model.TestResult
import ru.vlasov.pddquiz.ui.components.EmptyState
import ru.vlasov.pddquiz.ui.components.PddCard
import ru.vlasov.pddquiz.ui.components.PddTopBar
import ru.vlasov.pddquiz.ui.components.Pill
import ru.vlasov.pddquiz.ui.components.StatCard
import ru.vlasov.pddquiz.ui.util.formatDuration
import ru.vlasov.pddquiz.ui.util.formatRelativeDateTime
import ru.vlasov.pddquiz.ui.util.rememberPddFactory

@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onOpenResult: (Long) -> Unit,
    onStartTest: () -> Unit
) {
    val viewModel: HistoryViewModel = viewModel(factory = rememberPddFactory())
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PddTopBar(title = "История тестов", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        value = state.allCount.toString(),
                        label = "Всего попыток",
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = "${state.averagePercent}%",
                        label = "Средний балл",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HistoryFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = state.filter == filter,
                            onClick = { viewModel.setFilter(filter) },
                            label = { Text(filter.title) }
                        )
                    }
                }
            }

            when {
                state.loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                state.items.isEmpty() -> {
                    item {
                        EmptyState(
                            icon = Icons.Filled.History,
                            title = if (state.allCount == 0) "История пока пуста" else "Нет подходящих попыток",
                            text = if (state.allCount == 0) {
                                "Пройдите первый тест — здесь появятся результаты и разбор ошибок."
                            } else {
                                "Попробуйте выбрать другой фильтр."
                            },
                            actionLabel = if (state.allCount == 0) "Начать тест" else null,
                            onAction = if (state.allCount == 0) onStartTest else null
                        )
                    }
                }

                else -> {
                    items(state.items, key = { it.id }) { result ->
                        HistoryCard(
                            result = result,
                            onClick = { onOpenResult(result.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryCard(result: TestResult, onClick: () -> Unit) {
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

    PddCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(accentContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${result.percent}%",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = result.category?.title ?: "Все темы",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = formatRelativeDateTime(result.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${result.correct} из ${result.total} • ${formatDuration(result.durationSec)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Pill(
                text = if (result.passed) "Сдан" else "Не сдан",
                containerColor = accentContainer,
                contentColor = if (result.passed) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                    MaterialTheme.colorScheme.onErrorContainer
                }
            )
        }
    }
}
