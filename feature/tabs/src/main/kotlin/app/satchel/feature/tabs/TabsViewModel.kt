package app.satchel.feature.tabs

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.satchel.core.data.AppLauncher
import app.satchel.core.data.AppsRepository
import app.satchel.core.data.IconChoices
import app.satchel.core.data.SettingsRepository
import app.satchel.core.data.TabsRepository
import app.satchel.core.data.ThemedIcons
import app.satchel.core.icons.IconRepository
import app.satchel.core.icons.TabIcons
import app.satchel.core.model.Bar
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.LauncherApp
import app.satchel.core.model.TabEdits
import app.satchel.core.model.TabSlot
import app.satchel.core.model.TabTarget
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** A tab ready to draw. [appLabel] is set for app tabs; panel and action labels come from resources. */
@Immutable
data class TabUi(
    val slot: TabSlot,
    val icon: ImageBitmap? = null,
    val appLabel: String? = null,
    val isPixelArt: Boolean = true
)

/** Both bars, plus the apps an App tab can launch. [leftHanded] mirrors the bars. */
@Immutable
data class TabsUiState(
    val top: List<TabUi> = emptyList(),
    val bottom: List<TabUi> = emptyList(),
    val apps: List<LauncherApp> = emptyList(),
    val leftHanded: Boolean = false
) {
    /** All 14 tabs, top bar first (the order "Move earlier / later" walks). */
    val all: List<TabUi> get() = top + bottom

    fun tab(bar: Bar, index: Int): TabUi? = all.firstOrNull { it.slot.bar == bar && it.slot.index == index }
}

@HiltViewModel
class TabsViewModel @Inject constructor(
    private val tabsRepository: TabsRepository,
    appsRepository: AppsRepository,
    settings: SettingsRepository,
    private val icons: IconRepository,
    private val themedIcons: ThemedIcons,
    private val launcher: AppLauncher
) : ViewModel() {

    private val editLock = Mutex()

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<TabsUiState> = combine(
        tabsRepository.tabs,
        appsRepository.apps,
        settings.settings,
        themedIcons.choices
    ) { tabs, apps, prefs, choices ->
        Snapshot(TabEdits.ordered(tabs), apps, prefs.leftHanded, choices)
    }.mapLatest { snapshot ->
        val choices = snapshot.choices
        val byComponent = snapshot.apps.associateBy { it.component }
        val ui = snapshot.tabs.map { slot ->
            when (val target = slot.target) {
                is TabTarget.Panel -> TabUi(slot, icons.bitmap(TabIcons.panel(target.id))?.asImageBitmap())
                is TabTarget.Action -> TabUi(slot, icons.bitmap(TabIcons.action(target.id))?.asImageBitmap())
                is TabTarget.LaunchApp -> {
                    val icon = themedIcons.load(target.component, choices.resolve(target.component), APP_ICON_PX)
                    TabUi(
                        slot = slot,
                        icon = icon?.bitmap?.asImageBitmap(),
                        appLabel = byComponent[target.component]?.label,
                        isPixelArt = icon?.pixelArt ?: false
                    )
                }
                TabTarget.Empty -> TabUi(slot)
            }
        }
        TabsUiState(
            top = ui.filter { it.slot.bar == Bar.TOP },
            bottom = ui.filter { it.slot.bar == Bar.BOTTOM },
            apps = snapshot.apps,
            leftHanded = snapshot.leftHanded
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), TabsUiState())

    private data class Snapshot(
        val tabs: List<TabSlot>,
        val apps: List<LauncherApp>,
        val leftHanded: Boolean,
        val choices: IconChoices
    )

    fun launch(component: ComponentKey) {
        launcher.launch(component)
    }

    /** Gives one tab a new panel, app, action or nothing. */
    fun assign(bar: Bar, index: Int, target: TabTarget) = edit { TabEdits.assign(it, bar, index, target) }

    /** Swaps a tab with its neighbour; -1 = earlier, +1 = later (top bar comes first). */
    fun move(bar: Bar, index: Int, delta: Int) = edit { TabEdits.move(it, bar, index, delta) }

    fun resetToDefaults() = viewModelScope.launch { tabsRepository.resetToDefaults() }

    private fun edit(change: (List<TabSlot>) -> List<TabSlot>?) = viewModelScope.launch {
        editLock.withLock {
            change(tabsRepository.tabs.first())?.let { tabsRepository.setTabs(it) }
        }
    }

    private companion object {
        const val APP_ICON_PX = 144
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
