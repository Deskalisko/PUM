package pl.kuras.motolog.di

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import pl.kuras.motolog.data.local.MotoLogDatabase
import pl.kuras.motolog.data.repository.MotoLogRepository
import pl.kuras.motolog.data.repository.SettingsRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    val database: MotoLogDatabase = MotoLogDatabase.getInstance(appContext)

    val repository: MotoLogRepository = MotoLogRepository(database)

    val settings: SettingsRepository = SettingsRepository(
        PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { appContext.preferencesDataStoreFile("motolog_settings") }
        )
    )
}
