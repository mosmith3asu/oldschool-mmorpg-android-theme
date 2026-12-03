package app.satchel.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.satchel.core.data.LayoutRepository
import app.satchel.core.data.SettingsRepository
import app.satchel.core.data.TabsRepository
import app.satchel.core.model.IconStyle
import app.satchel.core.model.LauncherSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val layout: LayoutRepository,
    private val tabs: TabsRepository
) : ViewModel(),
    SettingsActions {
    val state: StateFlow<LauncherSettings> =
        settings.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), LauncherSettings())

    private fun update(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }

    override fun setShowLabels(value: Boolean) = update { settings.setShowLabels(value) }

    override fun setLockLayout(value: Boolean) = update { settings.setLockLayout(value) }

    override fun setFrameStyle(id: String) = update { settings.setFrameStyle(id) }

    override fun addPage() = update { settings.setPageCount(state.value.pageCount + 1) }

    /** Removes the last page if it's empty, keeping the default page in range. */
    override fun removeLastPage() = update {
        val count = state.value.pageCount
        if (count > 1 && layout.removePage(count - 1) && state.value.defaultPage >= count - 1) {
            settings.setDefaultPage(count - 2)
        }
    }

    override fun setDefaultPage(page: Int) = update { settings.setDefaultPage(page) }

    override fun setIconStyle(style: IconStyle) = update { settings.setIconStyle(style) }

    override fun setAutoSuggestIcons(value: Boolean) = update { settings.setAutoSuggestIcons(value) }

    override fun setLeftHanded(value: Boolean) = update { settings.setLeftHanded(value) }

    override fun setHaptics(value: Boolean) = update { settings.setHaptics(value) }

    override fun setSoundEffects(value: Boolean) = update { settings.setSoundEffects(value) }

    override fun resetTabs() = update { tabs.resetToDefaults() }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
