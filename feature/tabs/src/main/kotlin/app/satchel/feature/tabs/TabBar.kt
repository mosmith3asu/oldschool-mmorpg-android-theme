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
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.designsystem.TabButton
import app.satchel.core.model.ActionId
import app.satchel.core.model.Bar
import app.satchel.core.model.PanelId
import app.satchel.core.model.TabSlot
import app.satchel.core.model.TabTarget

/**
 * One of the two 7-tab bars. Panel tabs report [onPanelSelect], action tabs [onAction];
 * app tabs launch the app directly.
 */
@Composable
fun TabBar(
    bar: Bar,
    selectedPanel: PanelId,
    onPanelSelect: (PanelId) -> Unit,
    onAction: (ActionId) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TabsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    TabBarContent(
        tabs = if (bar == Bar.TOP) state.top else state.bottom,
        selectedPanel = selectedPanel,
        onTabClick = { target ->
            when (target) {
                is TabTarget.Panel -> onPanelSelect(target.id)
                is TabTarget.Action -> onAction(target.id)
                is TabTarget.LaunchApp -> viewModel.launch(target.component)
                TabTarget.Empty -> Unit
            }
        },
        modifier = modifier
    )
}

/** Stateless bar, used by previews and screenshot tests. */
@Composable
fun TabBarContent(
    tabs: List<TabUi>,
    selectedPanel: PanelId,
    onTabClick: (TabTarget) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        tabs.forEach { tab ->
            val target = tab.slot.target
            TabButton(
                icon = tab.icon,
                label = tabLabel(tab),
                selected = target is TabTarget.Panel && target.id == selectedPanel,
                onClick = { onTabClick(target) },
                pixelArt = tab.isPixelArt
            )
        }
    }
}

@Composable
private fun tabLabel(tab: TabUi): String = when (val target = tab.slot.target) {
    is TabTarget.Panel -> stringResource(panelLabel(target.id))
    is TabTarget.Action -> stringResource(actionLabel(target.id))
    is TabTarget.LaunchApp -> tab.appLabel ?: stringResource(R.string.tab_app_missing)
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

private fun actionLabel(id: ActionId): Int = when (id) {
    ActionId.NOTIFICATIONS -> R.string.action_notifications
    ActionId.SEARCH -> R.string.action_search
    ActionId.SETTINGS -> R.string.panel_options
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
