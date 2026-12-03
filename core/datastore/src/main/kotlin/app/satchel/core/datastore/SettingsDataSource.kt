package app.satchel.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import app.satchel.core.model.LauncherSettings
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Reads and writes [LauncherSettings] and first-run flags. */
@Singleton
class SettingsDataSource @Inject constructor(private val store: DataStore<Preferences>) {

    val settings: Flow<LauncherSettings> = store.data.map { prefs ->
        LauncherSettings(
            showLabels = prefs[SHOW_LABELS] ?: false,
            pageCount = (prefs[PAGE_COUNT] ?: 1).coerceIn(1, LauncherSettings.MAX_PAGES),
            lockLayout = prefs[LOCK_LAYOUT] ?: false,
            frameStyle = prefs[FRAME_STYLE] ?: LauncherSettings.DEFAULT_FRAME_STYLE
        )
    }

    suspend fun setShowLabels(value: Boolean) {
        store.edit { it[SHOW_LABELS] = value }
    }

    suspend fun setLockLayout(value: Boolean) {
        store.edit { it[LOCK_LAYOUT] = value }
    }

    suspend fun setFrameStyle(value: String) {
        store.edit { it[FRAME_STYLE] = value }
    }

    suspend fun setPageCount(value: Int) {
        store.edit { it[PAGE_COUNT] = value.coerceIn(1, LauncherSettings.MAX_PAGES) }
    }

    /** True once the starter inventory and default tabs have been written. */
    suspend fun isSeeded(): Boolean = store.data.first()[SEEDED] ?: false

    suspend fun markSeeded() {
        store.edit { it[SEEDED] = true }
    }

    val homePromptDismissed: Flow<Boolean> = store.data.map { it[HOME_PROMPT_DISMISSED] ?: false }

    suspend fun dismissHomePrompt() {
        store.edit { it[HOME_PROMPT_DISMISSED] = true }
    }

    private companion object {
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val PAGE_COUNT = intPreferencesKey("page_count")
        val LOCK_LAYOUT = booleanPreferencesKey("lock_layout")
        val FRAME_STYLE = stringPreferencesKey("frame_style")
        val SEEDED = booleanPreferencesKey("seeded")
        val HOME_PROMPT_DISMISSED = booleanPreferencesKey("home_prompt_dismissed")
    }
}
