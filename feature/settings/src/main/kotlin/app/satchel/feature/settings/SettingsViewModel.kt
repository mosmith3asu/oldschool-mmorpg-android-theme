package app.satchel.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.satchel.core.data.LayoutRepository
import app.satchel.core.data.SettingsRepository
import app.satchel.core.data.TabsRepository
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
) : ViewModel() {
    val state: StateFlow<LauncherSettings> =
        settings.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), LauncherSettings())

    fun setShowLabels(value: Boolean) = viewModelScope.launch { settings.setShowLabels(value) }

    fun setLockLayout(value: Boolean) = viewModelScope.launch { settings.setLockLayout(value) }

    fun setFrameStyle(id: String) = viewModelScope.launch { settings.setFrameStyle(id) }

    fun addPage() = viewModelScope.launch {
        settings.setPageCount(state.value.pageCount + 1)
    }

    /** Removes the last page if it's empty. */
    fun removeLastPage() = viewModelScope.launch {
        val count = state.value.pageCount
        if (count > 1) layout.removePage(count - 1)
    }

    fun resetTabs() = viewModelScope.launch { tabs.resetToDefaults() }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
