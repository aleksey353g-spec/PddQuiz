package ru.vlasov.pddquiz.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val SETUP = "setup"
    const val HISTORY = "history"
    const val SIGNS = "signs"
    const val PROFILE = "profile"
    const val ADMIN_QUESTIONS = "admin/questions"

    const val ARG_CATEGORY = "category"
    const val ARG_COUNT = "count"
    const val ARG_RESULT_ID = "resultId"
    const val ARG_SIGN_ID = "signId"
    const val ARG_QUESTION_ID = "questionId"

    const val QUIZ = "quiz/{category}/{count}"
    fun quiz(category: String, count: Int): String = "quiz/$category/$count"

    const val RESULT = "result/{resultId}"
    fun result(resultId: Long): String = "result/$resultId"

    const val SIGN_DETAIL = "sign/{signId}"
    fun signDetail(signId: Long): String = "sign/$signId"

    const val QUESTION_EDIT = "admin/question/{questionId}"
    fun questionEdit(questionId: Long): String = "admin/question/$questionId"
}
