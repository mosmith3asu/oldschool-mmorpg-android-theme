package app.satchel.feature.tabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.satchel.core.designsystem.Cue
import app.satchel.core.designsystem.LocalSatchelFeedback
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.designsystem.TabButton
import app.satchel.core.model.ActionId
import app.satchel.core.model.Bar
import app.satchel.core.model.PanelId
import app.satchel.core.model.TabSlot
import app.satchel.core.model.TabTarget

/**
 * One of the two 7-tab bars. Panel tabs report [onPanelSelect], action tabs [onAction];
 * app tabs launch the app directly. Long-press (or the accessibility action) on any tab
 * reports [onCustomize] (DESIGN.md §4).
 */
@Composable
fun TabBar(
    bar: Bar,
    selectedPanel: PanelId,
    onPanelSelect: (PanelId) -> Unit,
    onAction: (ActionId) -> Unit,
    onCustomize: (TabSlot) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TabsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val feedback = LocalSatchelFeedback.current
    TabBarContent(
        tabs = if (bar == Bar.TOP) state.top else state.bottom,
        selectedPanel = selectedPanel,
        mirrored = state.leftHanded,
        onTabClick = { slot ->
            when (val target = slot.target) {
                is TabTarget.Panel -> {
                    feedback.perform(Cue.TAB)
                    onPanelSelect(target.id)
                }
                is TabTarget.Action -> onAction(target.id)
                is TabTarget.LaunchApp -> {
                    feedback.perform(Cue.USE)
                    viewModel.launch(target.component)
                }
                TabTarget.Empty -> onCustomize(slot) // An empty tab offers to fill it.
            }
        },
        onTabLongClick = onCustomize,
        modifier = modifier
    )
}

/** Stateless bar, used by previews and screenshot tests. [mirrored] reverses the order (left-handed mode). */
@Composable
fun TabBarContent(
    tabs: List<TabUi>,
    selectedPanel: PanelId,
    onTabClick: (TabSlot) -> Unit,
    modifier: Modifier = Modifier,
    mirrored: Boolean = false,
    onTabLongClick: (TabSlot) -> Unit = {}
) {
    val customize = stringResource(R.string.tab_customize)
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        (if (mirrored) tabs.asReversed() else tabs).forEach { tab ->
            val target = tab.slot.target
            TabButton(
                icon = tab.icon,
                label = tabLabel(tab),
                selected = target is TabTarget.Panel && target.id == selectedPanel,
                onClick = { onTabClick(tab.slot) },
                pixelArt = tab.isPixelArt,
                onLongClick = { onTabLongClick(tab.slot) },
                longClickLabel = customize
            )
        }
    }
}

@Composable
internal fun tabLabel(tab: TabUi): String = targetLabel(tab.slot.target, tab.appLabel)

/** Name of a tab target for buttons and announcements. */
@Composable
internal fun targetLabel(target: TabTarget, appLabel: String?): String = when (target) {
    is TabTarget.Panel -> stringResource(panelLabel(target.id))
    is TabTarget.Action -> stringResource(actionLabel(target.id))
    is TabTarget.LaunchApp -> appLabel ?: stringResource(R.string.tab_app_missing)
    TabTarget.Empty -> stringResource(R.string.tab_empty)
}

fun panelLabel(id: PanelId): Int = when (id) {
    PanelId.INVENTORY -> R.string.panel_inventory
    PanelId.SPELLBOOK -> R.string.panel_spellbook
    PanelId.STATS -> R.string.panel_stats
    PanelId.COMPANIONS -> R.string.panel_companions
    PanelId.MUSIC -> R.string.panel_music
    PanelId.QUESTS -> R.string.panel_quests
    PanelId.SETTINGS -> R.string.panel_options
}

internal fun actionLabel(id: ActionId): Int = when (id) {
    ActionId.NOTIFICATIONS -> R.string.action_notifications
    ActionId.SEARCH -> R.string.action_search
    ActionId.SETTINGS -> R.string.panel_options
    ActionId.QUICK_SETTINGS -> R.string.action_quick_settings
    ActionId.WALLPAPER -> R.string.action_wallpaper
    ActionId.TOGGLE_LABELS -> R.string.action_toggle_labels
    ActionId.TOGGLE_LOCK_LAYOUT -> R.string.action_toggle_lock
    ActionId.GATE_SETUP -> R.string.action_gate_setup
}

@Preview
@Composable
private fun TabBarPreview() {
    SatchelTheme(pixelScale = 2) {
        TabBarContent(
            tabs = (0 until TabSlot.TABS_PER_BAR).map {
                TabUi(TabSlot(Bar.TOP, it, TabTarget.Panel(PanelId.entries[it])))
            },
            selectedPanel = PanelId.INVENTORY,
            onTabClick = {}
        )
    }
}
