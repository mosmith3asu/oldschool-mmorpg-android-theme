package app.satchel.core.data

import app.satchel.core.datastore.SettingsDataSource
import app.satchel.core.model.LauncherSettings
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

/** Launcher settings. Thin wrapper so features don't depend on DataStore directly. */
@Singleton
class SettingsRepository @Inject constructor(private val source: SettingsDataSource) {
    val settings: Flow<LauncherSettings> = source.settings
    val homePromptDismissed: Flow<Boolean> = source.homePromptDismissed

    suspend fun setShowLabels(value: Boolean) {
        source.setShowLabels(value)
    }

    suspend fun setLockLayout(value: Boolean) {
        source.setLockLayout(value)
    }

    suspend fun setFrameStyle(value: String) {
        source.setFrameStyle(value)
    }

    suspend fun setPageCount(value: Int) {
        source.setPageCount(value)
    }

    suspend fun dismissHomePrompt() {
        source.dismissHomePrompt()
    }
}
