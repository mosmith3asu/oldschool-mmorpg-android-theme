package app.satchel.feature.gate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.satchel.wallpaper.GateSettingsSource
import app.satchel.wallpaper.scene.FlameMode
import app.satchel.wallpaper.scene.GateSettings
import app.satchel.wallpaper.scene.SensorPreset
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Feedback shown under the controls after an action. */
enum class GateMessage { SAVED, TEST, STILL_DONE, STILL_FAILED }

data class GateSetupUiState(
    val settings: GateSettings = GateSettings(),
    val loaded: Boolean = false,
    val message: GateMessage? = null,
    val busy: Boolean = false
)

/** Sets one still frame of the gate as the lock-screen picture; false if the system refused. */
fun interface StillImageApplier {
    suspend fun apply(settings: GateSettings): Boolean
}

/**
 * Edits a draft of the gate settings. Nothing reaches the wallpaper until Save (or an
 * apply action, which saves first); leaving without saving discards the draft.
 */
@HiltViewModel
class GateSetupViewModel @Inject constructor(
    private val store: GateSettingsSource,
    private val still: StillImageApplier
) : ViewModel() {
    private val _state = MutableStateFlow(GateSetupUiState())
    val state: StateFlow<GateSetupUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = store.settings.first()
            _state.update { it.copy(settings = saved, loaded = true) }
        }
    }

    /** Moves the Play Now box by a fraction of the screen. */
    fun moveBy(dx: Float, dy: Float) = edit {
        it.copy(sensorX = it.sensorX + dx, sensorY = it.sensorY + dy)
    }

    fun pickPreset(preset: SensorPreset) = edit {
        it.copy(presetId = preset.id, sensorX = DEFAULT_X, sensorY = preset.panelY)
    }

    fun setFlames(mode: FlameMode) = edit { it.copy(flames = mode) }

    fun setTitle(title: String) = edit { it.copy(title = title) }

    fun save(test: Boolean = false) = viewModelScope.launch {
        store.save(_state.value.settings)
        _state.update { it.copy(message = if (test) GateMessage.TEST else GateMessage.SAVED) }
    }

    /** Saves, then renders and sets the still lock-screen image. */
    fun applyStill() = viewModelScope.launch {
        val settings = _state.value.settings
        _state.update { it.copy(busy = true, message = null) }
        store.save(settings)
        val ok = still.apply(settings)
        _state.update { it.copy(busy = false, message = if (ok) GateMessage.STILL_DONE else GateMessage.STILL_FAILED) }
    }

    /** Saves before handing over to the system's live-wallpaper preview. */
    fun saveForLive() = viewModelScope.launch { store.save(_state.value.settings) }

    private fun edit(change: (GateSettings) -> GateSettings) {
        _state.update { it.copy(settings = change(it.settings).clamped(), message = null) }
    }

    private companion object {
        const val DEFAULT_X = 0.5f
    }
}
