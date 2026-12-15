package ru.vlasov.pddquiz.di

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import ru.vlasov.pddquiz.ui.admin.AdminQuestionEditViewModel
import ru.vlasov.pddquiz.ui.admin.AdminQuestionsViewModel
import ru.vlasov.pddquiz.ui.auth.LoginViewModel
import ru.vlasov.pddquiz.ui.auth.RegisterViewModel
import ru.vlasov.pddquiz.ui.history.HistoryViewModel
import ru.vlasov.pddquiz.ui.home.HomeViewModel
import ru.vlasov.pddquiz.ui.profile.ProfileViewModel
import ru.vlasov.pddquiz.ui.signs.SignDetailViewModel
import ru.vlasov.pddquiz.ui.signs.SignsViewModel
import ru.vlasov.pddquiz.ui.splash.SplashViewModel
import ru.vlasov.pddquiz.ui.test.QuizViewModel
import ru.vlasov.pddquiz.ui.test.ResultViewModel
import ru.vlasov.pddquiz.ui.test.TestSetupViewModel

/** Создаёт все ViewModel приложения, передавая зависимости из AppContainer. */
class PddViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val savedStateHandle: SavedStateHandle = extras.createSavedStateHandle()

        val viewModel: ViewModel = when {
            modelClass.isAssignableFrom(SplashViewModel::class.java) ->
                SplashViewModel(container)

            modelClass.isAssignableFrom(LoginViewModel::class.java) ->
                LoginViewModel(container.authRepository)

            modelClass.isAssignableFrom(RegisterViewModel::class.java) ->
                RegisterViewModel(container.authRepository)

            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(container.authRepository, container.resultRepository)

            modelClass.isAssignableFrom(TestSetupViewModel::class.java) ->
                TestSetupViewModel(container.questionRepository)

            modelClass.isAssignableFrom(QuizViewModel::class.java) ->
                QuizViewModel(
                    container.questionRepository,
                    container.resultRepository,
                    container.authRepository,
                    savedStateHandle
                )

            modelClass.isAssignableFrom(ResultViewModel::class.java) ->
                ResultViewModel(container.resultRepository, savedStateHandle)

            modelClass.isAssignableFrom(HistoryViewModel::class.java) ->
                HistoryViewModel(container.resultRepository, container.authRepository)

            modelClass.isAssignableFrom(SignsViewModel::class.java) ->
                SignsViewModel(container.signRepository)

            modelClass.isAssignableFrom(SignDetailViewModel::class.java) ->
                SignDetailViewModel(container.signRepository, savedStateHandle)

            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(
                    container.authRepository,
                    container.resultRepository,
                    container.settingsRepository,
                    container.reminderScheduler
                )

            modelClass.isAssignableFrom(AdminQuestionsViewModel::class.java) ->
                AdminQuestionsViewModel(container.questionRepository, container.authRepository)

            modelClass.isAssignableFrom(AdminQuestionEditViewModel::class.java) ->
                AdminQuestionEditViewModel(
                    container.questionRepository,
                    container.signRepository,
                    container.authRepository,
                    savedStateHandle
                )

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        return viewModel as T
    }
}
