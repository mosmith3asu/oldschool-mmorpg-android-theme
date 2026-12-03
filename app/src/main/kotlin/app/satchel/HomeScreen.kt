package app.satchel

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.satchel.core.designsystem.SatchelDimens
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.designsystem.StoneFrame
import app.satchel.core.designsystem.pixelScaleFor
import app.satchel.core.model.ActionId
import app.satchel.core.model.Bar
import app.satchel.core.model.PanelId
import app.satchel.feature.inventory.InventoryScreen
import app.satchel.feature.onboarding.SetHomePrompt
import app.satchel.feature.panels.ComingSoonPanel
import app.satchel.feature.panels.SpellbookScreen
import app.satchel.feature.settings.SettingsScreen
import app.satchel.feature.settings.SystemActions
import app.satchel.feature.tabs.TabBar
import app.satchel.feature.tabs.panelLabel

/**
 * The launcher shell: top tab bar, the selected panel inside a stone frame, bottom tab bar.
 * [homePresses] increases each time Home is pressed while the launcher is already showing.
 */
@Composable
fun HomeScreen(
    homePresses: Int,
    system: SystemActions,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val frameStyle by viewModel.frameStyle.collectAsStateWithLifecycle()
    val promptDismissed by viewModel.homePromptDismissed.collectAsStateWithLifecycle()
    var panel by rememberSaveable { mutableStateOf(PanelId.INVENTORY) }
    var searchRequests by remember { mutableIntStateOf(0) }

    LaunchedEffect(homePresses) {
        if (homePresses > 0) panel = PanelId.INVENTORY
    }
    BackHandler(enabled = panel != PanelId.INVENTORY) { panel = PanelId.INVENTORY }

    val onAction: (ActionId) -> Unit = { action ->
        when (action) {
            ActionId.SEARCH -> {
                panel = PanelId.SPELLBOOK
                searchRequests++
            }
            ActionId.SETTINGS -> panel = PanelId.SETTINGS
            ActionId.NOTIFICATIONS -> Unit // Needs a system API we don't use yet (Phase 3).
        }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        SatchelTheme(colors = SatchelTheme.colorsFor(frameStyle), pixelScale = pixelScaleFor(constraints.maxWidth)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = SatchelDimens.Space1),
                verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space1)
            ) {
                TabBar(Bar.TOP, selectedPanel = panel, onPanelSelect = { panel = it }, onAction = onAction)
                if (!system.isDefaultHome && !promptDismissed) {
                    SetHomePrompt(onSetHome = system.onSetHome, onDismiss = { viewModel.dismissHomePrompt() })
                }
                StoneFrame(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    background = SatchelTheme.colors.inventoryBg
                ) {
                    when (panel) {
                        PanelId.INVENTORY -> InventoryScreen(resetSignal = homePresses)
                        PanelId.SPELLBOOK -> SpellbookScreen(focusSearch = searchRequests)
                        PanelId.SETTINGS -> SettingsScreen(system = system)
                        else -> ComingSoonPanel(title = stringResource(panelLabel(panel)))
                    }
                }
                TabBar(Bar.BOTTOM, selectedPanel = panel, onPanelSelect = { panel = it }, onAction = onAction)
            }
        }
    }
}
