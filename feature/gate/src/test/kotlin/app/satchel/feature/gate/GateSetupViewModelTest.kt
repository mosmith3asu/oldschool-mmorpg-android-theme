package app.satchel.feature.gate

import app.satchel.core.testing.MainDispatcherRule
import app.satchel.wallpaper.GateSettingsSource
import app.satchel.wallpaper.scene.FlameMode
import app.satchel.wallpaper.scene.GateSettings
import app.satchel.wallpaper.scene.SensorPreset
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class GateSetupViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private class FakeSource(initial: GateSettings = GateSettings()) : GateSettingsSource {
        override val settings = MutableStateFlow(initial)

        override suspend fun save(settings: GateSettings) {
            this.settings.value = settings
        }
    }

    @Test
    fun loadsSavedSettings() = runTest {
        val vm = GateSetupViewModel(FakeSource(GateSettings(sensorY = 0.8f))) { true }
        assertThat(vm.state.value.loaded).isTrue()
        assertThat(vm.state.value.settings.sensorY).isEqualTo(0.8f)
    }

    @Test
    fun editsStayInTheDraftUntilSaved() = runTest {
        val source = FakeSource()
        val vm = GateSetupViewModel(source) { true }
        vm.moveBy(0f, -0.1f)
        vm.setFlames(FlameMode.LOW_POWER)
        assertThat(source.settings.value).isEqualTo(GateSettings())
        vm.save()
        assertThat(source.settings.value.sensorY).isWithin(1e-4f).of(0.775f)
        assertThat(source.settings.value.flames).isEqualTo(FlameMode.LOW_POWER)
        assertThat(vm.state.value.message).isEqualTo(GateMessage.SAVED)
    }

    @Test
    fun dragIsClampedToTheDrawableRange() = runTest {
        val vm = GateSetupViewModel(FakeSource()) { true }
        vm.moveBy(-5f, 5f)
        assertThat(vm.state.value.settings.sensorX).isEqualTo(0.2f)
        assertThat(vm.state.value.settings.sensorY).isEqualTo(0.97f)
    }

    @Test
    fun presetMovesThePanelToItsSpot() = runTest {
        val vm = GateSetupViewModel(FakeSource()) { true }
        vm.moveBy(0.1f, -0.2f)
        vm.pickPreset(SensorPreset.IN_DISPLAY_HIGH)
        assertThat(vm.state.value.settings.sensorX).isEqualTo(0.5f)
        assertThat(vm.state.value.settings.sensorY).isEqualTo(0.80f)
        vm.pickPreset(SensorPreset.NO_IN_DISPLAY)
        assertThat(vm.state.value.settings.sensorY).isEqualTo(SensorPreset.DECORATIVE_Y)
    }

    @Test
    fun stillImageSavesThenReportsTheResult() = runTest {
        val source = FakeSource()
        var applied: GateSettings? = null
        val vm = GateSetupViewModel(source) {
            applied = it
            false
        }
        vm.setTitle("Welcome, Mason")
        vm.applyStill()
        assertThat(source.settings.value.title).isEqualTo("Welcome, Mason")
        assertThat(applied?.title).isEqualTo("Welcome, Mason")
        assertThat(vm.state.value.message).isEqualTo(GateMessage.STILL_FAILED)
        assertThat(vm.state.value.busy).isFalse()
    }
}
