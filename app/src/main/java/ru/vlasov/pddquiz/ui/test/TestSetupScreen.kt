@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package ru.vlasov.pddquiz.ui.test

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.vlasov.pddquiz.domain.logic.TestScorer
import ru.vlasov.pddquiz.domain.model.QuestionCategory
import ru.vlasov.pddquiz.ui.components.LoadingScreen
import ru.vlasov.pddquiz.ui.components.PddCard
import ru.vlasov.pddquiz.ui.components.PddTopBar
import ru.vlasov.pddquiz.ui.components.PrimaryButton
import ru.vlasov.pddquiz.ui.util.rememberPddFactory
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info

@Composable
fun TestSetupScreen(
    onBack: () -> Unit,
    onStart: (category: String, count: Int) -> Unit
) {
    val viewModel: TestSetupViewModel = viewModel(factory = rememberPddFactory())
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PddTopBar(title = "Новый тест", onBack = onBack) },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                Box(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    PrimaryButton(
                        text = "Начать тест",
                        onClick = {
                            onStart(
                                state.selectedCategory?.name ?: ALL_CATEGORIES,
                                state.effectiveCount
                            )
                        },
                        enabled = state.canStart && !state.loading,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    ) { padding ->
        if (state.loading) {
            LoadingScreen("Загружаем вопросы…")
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Text("Выберите тему", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedCategory == null,
                    onClick = { viewModel.selectCategory(null) },
                    label = { Text("Все темы") }
                )
                QuestionCategory.entries.forEach { category ->
                    FilterChip(
                        selected = state.selectedCategory == category,
                        onClick = { viewModel.selectCategory(category) },
                        label = { Text(category.title) }
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            Text("Количество вопросов", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.countOptions.forEach { option ->
                    FilterChip(
                        selected = state.effectiveCount == option && option <= state.available,
                        onClick = { viewModel.selectCount(option) },
                        enabled = state.isCountEnabled(option),
                        label = { Text(option.toString()) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "В выбранной теме доступно вопросов: ${state.available}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(20.dp))
            PddCard(modifier = Modifier.fillMaxWidth()) {
                InfoRow(label = "Тема", value = state.selectedCategory?.title ?: "Все темы")
                DividerLine()
                InfoRow(label = "Вопросов в тесте", value = state.effectiveCount.toString())
                DividerLine()
                InfoRow(label = "Проходной балл", value = "${TestScorer.PASS_PERCENT}%")
                DividerLine()
                InfoRow(label = "Время", value = "Не ограничено")
            }

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Вопросы и варианты ответов перемешиваются. После каждого ответа вы увидите правильный вариант и пояснение.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(text = value, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun DividerLine() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 6.dp),
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

const val ALL_CATEGORIES = "ALL"
