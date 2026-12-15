package ru.vlasov.pddquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import ru.vlasov.pddquiz.domain.model.ThemeMode
import ru.vlasov.pddquiz.ui.navigation.PddNavGraph
import ru.vlasov.pddquiz.ui.theme.PddTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as PddApplication).container

        setContent {
            val themeMode by container.settingsRepository.themeMode
                .collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)

            PddTheme(themeMode = themeMode) {
                val navController = rememberNavController()
                PddNavGraph(navController = navController)
            }
        }
    }
}
