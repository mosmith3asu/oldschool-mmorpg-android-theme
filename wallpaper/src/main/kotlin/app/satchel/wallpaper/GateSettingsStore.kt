package app.satchel.wallpaper

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.satchel.wallpaper.scene.FlameMode
import app.satchel.wallpaper.scene.GateSettings
import app.satchel.wallpaper.scene.SensorPreset
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** One DataStore per process for the gate, shared by the wallpaper engine and the setup screen. */
private val Context.gateStore: DataStore<Preferences> by preferencesDataStore(name = "login_gate")

/** Where the gate's settings live. An interface so screens can be tested with a fake. */
interface GateSettingsSource {
    val settings: Flow<GateSettings>

    suspend fun save(settings: GateSettings)
}

/**
 * Reads and writes [GateSettings]. Lives in its own preferences file (not the launcher's)
 * because the wallpaper engine reads it too, and that engine must not depend on launcher code.
 */
@Singleton
class GateSettingsStore(private val store: DataStore<Preferences>) : GateSettingsSource {
    @Inject
    constructor(@ApplicationContext context: Context) : this(context.applicationContext.gateStore)

    override val settings: Flow<GateSettings> = store.data.map { prefs ->
        GateSettings(
            sensorX = prefs[SENSOR_X] ?: GateSettings().sensorX,
            sensorY = prefs[SENSOR_Y] ?: GateSettings().sensorY,
            presetId = SensorPreset.byId(prefs[PRESET]).id,
            flames = FlameMode.entries.firstOrNull { it.name == prefs[FLAMES] } ?: FlameMode.ON,
            title = prefs[TITLE] ?: ""
        ).clamped()
    }

    override suspend fun save(settings: GateSettings) {
        val clean = settings.clamped()
        store.edit {
            it[SENSOR_X] = clean.sensorX
            it[SENSOR_Y] = clean.sensorY
            it[PRESET] = clean.presetId
            it[FLAMES] = clean.flames.name
            it[TITLE] = clean.title
        }
    }

    private companion object {
        val SENSOR_X = floatPreferencesKey("sensor_x")
        val SENSOR_Y = floatPreferencesKey("sensor_y")
        val PRESET = stringPreferencesKey("preset")
        val FLAMES = stringPreferencesKey("flames")
        val TITLE = stringPreferencesKey("title")
    }
}
