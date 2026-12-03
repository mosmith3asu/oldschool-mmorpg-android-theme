package app.satchel.wallpaper

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.satchel.wallpaper.scene.FlameMode
import app.satchel.wallpaper.scene.GateSettings
import app.satchel.wallpaper.scene.SensorPreset
import com.google.common.truth.Truth.assertThat
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class GateSettingsStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    private fun TestScope.store() = GateSettingsStore(
        PreferenceDataStoreFactory.create(scope = backgroundScope) { File(folder.root, "gate.preferences_pb") }
    )

    @Test
    fun defaultsMatchDesign() = runTest {
        val settings = store().settings.first()
        assertThat(settings).isEqualTo(GateSettings())
        assertThat(settings.presetId).isEqualTo(SensorPreset.IN_DISPLAY_LOW.id)
        assertThat(settings.flames).isEqualTo(FlameMode.ON)
    }

    @Test
    fun savesAndClamps() = runTest {
        val store = store()
        store.save(
            GateSettings(sensorX = 0.4f, sensorY = 1.5f, presetId = "side", flames = FlameMode.LOW_POWER, title = "Hi")
        )
        val read = store.settings.first()
        assertThat(read.sensorX).isEqualTo(0.4f)
        assertThat(read.sensorY).isEqualTo(0.97f)
        assertThat(read.presetId).isEqualTo("side")
        assertThat(read.flames).isEqualTo(FlameMode.LOW_POWER)
        assertThat(read.title).isEqualTo("Hi")
    }
}
