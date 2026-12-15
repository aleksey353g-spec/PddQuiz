package ru.vlasov.pddquiz.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import ru.vlasov.pddquiz.ui.admin.AdminQuestionEditScreen
import ru.vlasov.pddquiz.ui.admin.AdminQuestionsScreen
import ru.vlasov.pddquiz.ui.auth.LoginScreen
import ru.vlasov.pddquiz.ui.auth.RegisterScreen
import ru.vlasov.pddquiz.ui.history.HistoryScreen
import ru.vlasov.pddquiz.ui.home.HomeScreen
import ru.vlasov.pddquiz.ui.profile.ProfileScreen
import ru.vlasov.pddquiz.ui.signs.SignDetailScreen
import ru.vlasov.pddquiz.ui.signs.SignsScreen
import ru.vlasov.pddquiz.ui.splash.SplashScreen
import ru.vlasov.pddquiz.ui.test.QuizScreen
import ru.vlasov.pddquiz.ui.test.ResultScreen
import ru.vlasov.pddquiz.ui.test.TestSetupScreen

@Composable
fun PddNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onDestination = { route ->
                    navController.navigate(route) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoggedIn = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegistered = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onBackToLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onStartTest = { navController.navigate(Routes.SETUP) },
                onSigns = { navController.navigate(Routes.SIGNS) },
                onHistory = { navController.navigate(Routes.HISTORY) },
                onProfile = { navController.navigate(Routes.PROFILE) },
                onAdmin = { navController.navigate(Routes.ADMIN_QUESTIONS) }
            )
        }

        composable(Routes.SETUP) {
            TestSetupScreen(
                onBack = { navController.popBackStack() },
                onStart = { category, count ->
                    navController.navigate(Routes.quiz(category, count))
                }
            )
        }

        composable(
            route = Routes.QUIZ,
            arguments = listOf(
                navArgument(Routes.ARG_CATEGORY) { type = NavType.StringType },
                navArgument(Routes.ARG_COUNT) { type = NavType.IntType }
            )
        ) {
            QuizScreen(
                onFinished = { resultId ->
                    navController.navigate(Routes.result(resultId)) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                },
                onExit = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.RESULT,
            arguments = listOf(
                navArgument(Routes.ARG_RESULT_ID) { type = NavType.LongType }
            )
        ) {
            ResultScreen(
                onBack = { navController.popBackStack() },
                onHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onRetake = {
                    navController.navigate(Routes.SETUP) {
                        popUpTo(Routes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.HISTORY) {
            HistoryScreen(
                onBack = { navController.popBackStack() },
                onOpenResult = { resultId ->
                    navController.navigate(Routes.result(resultId))
                },
                onStartTest = { navController.navigate(Routes.SETUP) }
            )
        }

        composable(Routes.SIGNS) {
            SignsScreen(
                onBack = { navController.popBackStack() },
                onOpenSign = { signId ->
                    navController.navigate(Routes.signDetail(signId))
                }
            )
        }

        composable(
            route = Routes.SIGN_DETAIL,
            arguments = listOf(
                navArgument(Routes.ARG_SIGN_ID) { type = NavType.LongType }
            )
        ) {
            SignDetailScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onAdmin = { navController.navigate(Routes.ADMIN_QUESTIONS) },
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.ADMIN_QUESTIONS) {
            AdminQuestionsScreen(
                onBack = { navController.popBackStack() },
                onAdd = { navController.navigate(Routes.questionEdit(0L)) },
                onEdit = { questionId ->
                    navController.navigate(Routes.questionEdit(questionId))
                }
            )
        }

        composable(
            route = Routes.QUESTION_EDIT,
            arguments = listOf(
                navArgument(Routes.ARG_QUESTION_ID) { type = NavType.LongType }
            )
        ) {
            AdminQuestionEditScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
