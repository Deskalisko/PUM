package pl.kuras.motolog

import android.app.Application
import pl.kuras.motolog.di.AppContainer
import pl.kuras.motolog.notifications.Notifications

class MotoLogApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        Notifications.createChannel(this)
    }
}
