package ru.vlasov.pddquiz

import android.app.Application
import ru.vlasov.pddquiz.di.AppContainer

class PddApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
