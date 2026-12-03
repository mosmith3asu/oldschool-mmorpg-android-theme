package app.satchel.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import app.satchel.core.model.IconStyle
import app.satchel.core.model.LauncherSettings
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Reads and writes [LauncherSettings] and first-run flags. */
@Suppress("TooManyFunctions") // One setter per setting.
@Singleton
class SettingsDataSource @Inject constructor(private val store: DataStore<Preferences>) {

    val settings: Flow<LauncherSettings> = store.data.map { prefs ->
        LauncherSettings(
            showLabels = prefs[SHOW_LABELS] ?: false,
            pageCount = (prefs[PAGE_COUNT] ?: 1).coerceIn(1, LauncherSettings.MAX_PAGES),
            lockLayout = prefs[LOCK_LAYOUT] ?: false,
            frameStyle = prefs[FRAME_STYLE] ?: LauncherSettings.DEFAULT_FRAME_STYLE,
            defaultPage = (prefs[DEFAULT_PAGE] ?: 0).coerceIn(0, LauncherSettings.MAX_PAGES - 1),
            iconStyle = IconStyle.entries.firstOrNull { it.name == prefs[ICON_STYLE] } ?: IconStyle.ITEMS,
            autoSuggestIcons = prefs[AUTO_SUGGEST_ICONS] ?: true,
            leftHanded = prefs[LEFT_HANDED] ?: false,
            haptics = prefs[HAPTICS] ?: true,
            soundEffects = prefs[SOUND_EFFECTS] ?: false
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

    suspend fun setDefaultPage(value: Int) {
        store.edit { it[DEFAULT_PAGE] = value.coerceIn(0, LauncherSettings.MAX_PAGES - 1) }
    }

    suspend fun setIconStyle(value: IconStyle) {
        store.edit { it[ICON_STYLE] = value.name }
    }

    suspend fun setAutoSuggestIcons(value: Boolean) {
        store.edit { it[AUTO_SUGGEST_ICONS] = value }
    }

    suspend fun setLeftHanded(value: Boolean) {
        store.edit { it[LEFT_HANDED] = value }
    }

    suspend fun setHaptics(value: Boolean) {
        store.edit { it[HAPTICS] = value }
    }

    suspend fun setSoundEffects(value: Boolean) {
        store.edit { it[SOUND_EFFECTS] = value }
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
        val DEFAULT_PAGE = intPreferencesKey("default_page")
        val ICON_STYLE = stringPreferencesKey("icon_style")
        val AUTO_SUGGEST_ICONS = booleanPreferencesKey("auto_suggest_icons")
        val LEFT_HANDED = booleanPreferencesKey("left_handed")
        val HAPTICS = booleanPreferencesKey("haptics")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
    }
}
