package app.satchel.feature.tabs

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.satchel.core.data.AppIconLoader
import app.satchel.core.data.AppLauncher
import app.satchel.core.data.AppsRepository
import app.satchel.core.data.TabsRepository
import app.satchel.core.icons.IconRepository
import app.satchel.core.icons.TabIcons
import app.satchel.core.model.Bar
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.TabSlot
import app.satchel.core.model.TabTarget
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

/** A tab ready to draw. [appLabel] is set for app tabs; panel and action labels come from resources. */
@Immutable
data class TabUi(
    val slot: TabSlot,
    val icon: ImageBitmap? = null,
    val appLabel: String? = null,
    val isPixelArt: Boolean = true
)

@Immutable
data class TabsUiState(val top: List<TabUi> = emptyList(), val bottom: List<TabUi> = emptyList())

@HiltViewModel
class TabsViewModel @Inject constructor(
    tabsRepository: TabsRepository,
    appsRepository: AppsRepository,
    private val icons: IconRepository,
    private val appIcons: AppIconLoader,
    private val launcher: AppLauncher
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<TabsUiState> = combine(tabsRepository.tabs, appsRepository.apps) { tabs, apps ->
        tabs to apps.associateBy { it.component }
    }.mapLatest { (tabs, apps) ->
        val ui = tabs.sortedBy { it.index }.map { slot ->
            when (val target = slot.target) {
                is TabTarget.Panel -> TabUi(slot, icons.bitmap(TabIcons.panel(target.id))?.asImageBitmap())
                is TabTarget.Action -> TabUi(slot, icons.bitmap(TabIcons.action(target.id))?.asImageBitmap())
                is TabTarget.LaunchApp -> TabUi(
                    slot = slot,
                    icon = appIcons.load(target.component, APP_ICON_PX)?.asImageBitmap(),
                    appLabel = apps[target.component]?.label,
                    isPixelArt = false
                )
                TabTarget.Empty -> TabUi(slot)
            }
        }
        TabsUiState(top = ui.filter { it.slot.bar == Bar.TOP }, bottom = ui.filter { it.slot.bar == Bar.BOTTOM })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), TabsUiState())

    fun launch(component: ComponentKey) {
        launcher.launch(component)
    }

    private companion object {
        const val APP_ICON_PX = 144
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
