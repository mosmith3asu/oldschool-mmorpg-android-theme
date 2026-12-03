package app.satchel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.satchel.core.data.LayoutRepository
import app.satchel.core.data.SettingsRepository
import app.satchel.core.model.LauncherSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The Look and sound settings the whole shell reacts to. */
data class FeedbackSettings(val sounds: Boolean = false, val haptics: Boolean = true)

/** App-level home state: first-run seeding, frame style and the "set as Home" prompt. */
@HiltViewModel
class HomeViewModel @Inject constructor(layout: LayoutRepository, private val settings: SettingsRepository) :
    ViewModel() {

    init {
        viewModelScope.launch { layout.seedIfNeeded() }
    }

    val frameStyle: StateFlow<String> = settings.settings
        .map { it.frameStyle }
        .stateIn(viewModelScope, SharingStarted.Eagerly, LauncherSettings.DEFAULT_FRAME_STYLE)

    /** Sound effects and haptics, for the shell's feedback player. */
    val feedback: StateFlow<FeedbackSettings> = settings.settings
        .map { FeedbackSettings(sounds = it.soundEffects, haptics = it.haptics) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, FeedbackSettings())

    /** Starts true so the prompt never flashes before the stored value loads. */
    val homePromptDismissed: StateFlow<Boolean> =
        settings.homePromptDismissed.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    fun dismissHomePrompt() = viewModelScope.launch { settings.dismissHomePrompt() }

    /** The "Show or hide labels" tab action. */
    fun toggleLabels() = viewModelScope.launch { settings.setShowLabels(!settings.settings.first().showLabels) }

    /** The "Lock or unlock layout" tab action. */
    fun toggleLockLayout() = viewModelScope.launch { settings.setLockLayout(!settings.settings.first().lockLayout) }
}
