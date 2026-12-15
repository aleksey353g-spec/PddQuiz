package ru.vlasov.pddquiz.ui.home

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Traffic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.vlasov.pddquiz.ui.components.InitialsAvatar
import ru.vlasov.pddquiz.ui.components.LoadingScreen
import ru.vlasov.pddquiz.ui.components.PddCard
import ru.vlasov.pddquiz.ui.components.PrimaryButton
import ru.vlasov.pddquiz.ui.components.SecondaryButton
import ru.vlasov.pddquiz.ui.components.SignImage
import ru.vlasov.pddquiz.ui.components.StatCard
import ru.vlasov.pddquiz.ui.util.rememberPddFactory

@Composable
fun HomeScreen(
    onStartTest: () -> Unit,
    onSigns: () -> Unit,
    onHistory: () -> Unit,
    onProfile: () -> Unit,
    onAdmin: () -> Unit
) {
    val viewModel: HomeViewModel = viewModel(factory = rememberPddFactory())
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.loading) {
        LoadingScreen("Подготовка приложения…")
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Тест ПДД", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Подготовка к экзамену",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            InitialsAvatar(
                name = state.userName,
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onProfile)
            )
        }

        Spacer(Modifier.height(20.dp))

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Проверьте знания",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "30 вопросов по 5 темам. Порог сдачи — 80%.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    )
                }
                Spacer(Modifier.width(8.dp))
                SignImage(
                    imageName = "sign_main_road",
                    contentDescription = null,
                    modifier = Modifier.size(92.dp)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        PrimaryButton(
            text = "Приступить к тесту",
            onClick = onStartTest,
            icon = Icons.Filled.PlayArrow
        )

        Spacer(Modifier.height(12.dp))

        SecondaryButton(
            text = "Коллекция знаков",
            onClick = onSigns,
            icon = Icons.Filled.Traffic
        )

        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(
                value = state.stats.completed.toString(),
                label = "Тестов",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                value = "${state.stats.averagePercent}%",
                label = "Средний балл",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                value = "${state.stats.bestPercent}%",
                label = "Лучший",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MenuCard(
                icon = Icons.Filled.History,
                title = "История",
                subtitle = if (state.stats.completed == 0) "Пока пуста" else "Попыток: ${state.stats.completed}",
                onClick = onHistory,
                modifier = Modifier.weight(1f)
            )
            MenuCard(
                icon = Icons.Filled.Person,
                title = "Профиль",
                subtitle = "Настройки и статистика",
                onClick = onProfile,
                modifier = Modifier.weight(1f)
            )
        }

        if (state.isAdmin) {
            Spacer(Modifier.height(12.dp))
            PddCard(
                onClick = onAdmin,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Управление вопросами", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Добавление, изменение и удаление вопросов",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        Text(
            text = "ПДД Тест • версия 1.0",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun MenuCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PddCard(
        onClick = onClick,
        modifier = modifier,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
