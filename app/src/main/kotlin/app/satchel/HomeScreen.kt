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
import androidx.compose.runtime.CompositionLocalProvider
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
import app.satchel.core.designsystem.LocalSatchelFeedback
import app.satchel.core.designsystem.SatchelDimens
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.designsystem.StoneFrame
import app.satchel.core.designsystem.pixelScaleFor
import app.satchel.core.designsystem.rememberSatchelFeedback
import app.satchel.core.model.ActionId
import app.satchel.core.model.Bar
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.PanelId
import app.satchel.core.model.TabSlot
import app.satchel.feature.iconpicker.IconPickerScreen
import app.satchel.feature.iconpicker.ItemIconsScreen
import app.satchel.feature.inventory.InventoryScreen
import app.satchel.feature.onboarding.SetHomePrompt
import app.satchel.feature.panels.ComingSoonPanel
import app.satchel.feature.panels.SpellbookScreen
import app.satchel.feature.settings.SettingsScreen
import app.satchel.feature.settings.SystemActions
import app.satchel.feature.tabs.TabBar
import app.satchel.feature.tabs.TabCustomizeScreen
import app.satchel.feature.tabs.TabRef
import app.satchel.feature.tabs.panelLabel

/**
 * The launcher shell: top tab bar, the selected panel inside a stone frame, bottom tab bar.
 * [homePresses] increases each time Home is pressed while the launcher is already showing.
 */
@Suppress("LongMethod") // The shell wires the features together; panels and overlays are split out below.
@Composable
fun HomeScreen(
    homePresses: Int,
    system: SystemActions,
    host: HostActions,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val frameStyle by viewModel.frameStyle.collectAsStateWithLifecycle()
    val promptDismissed by viewModel.homePromptDismissed.collectAsStateWithLifecycle()
    val feedbackSettings by viewModel.feedback.collectAsStateWithLifecycle()
    val feedback = rememberSatchelFeedback(feedbackSettings.sounds, feedbackSettings.haptics)
    var panel by rememberSaveable { mutableStateOf(PanelId.INVENTORY) }
    var overlay by remember { mutableStateOf<HomeOverlay?>(null) }
    var searchRequests by remember { mutableIntStateOf(0) }

    LaunchedEffect(homePresses) {
        if (homePresses > 0) {
            overlay = null
            panel = PanelId.INVENTORY
        }
    }
    BackHandler(enabled = overlay != null || panel != PanelId.INVENTORY) {
        if (overlay != null) overlay = null else panel = PanelId.INVENTORY
    }

    val onAction: (ActionId) -> Unit = { action ->
        when (action) {
            ActionId.SEARCH -> {
                panel = PanelId.SPELLBOOK
                searchRequests++
            }
            ActionId.SETTINGS -> panel = PanelId.SETTINGS
            else -> runHostAction(action, host, viewModel)
        }
    }
    val onCustomize: (TabSlot) -> Unit = { overlay = HomeOverlay.CustomizeTab(TabRef(it.bar, it.index)) }
    val systemWithScreens = system.copy(
        onOpenItemIcons = { overlay = HomeOverlay.ItemIcons },
        onCustomizeTabs = { overlay = HomeOverlay.CustomizeTab(null) }
    )
    val close: () -> Unit = { overlay = null }
    val onPanelSelect: (PanelId) -> Unit = { panel = it }

    BoxWithConstraints(modifier.fillMaxSize()) {
        SatchelTheme(colors = SatchelTheme.colorsFor(frameStyle), pixelScale = pixelScaleFor(constraints.maxWidth)) {
            CompositionLocalProvider(LocalSatchelFeedback provides feedback) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(horizontal = SatchelDimens.Space1),
                    verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space1)
                ) {
                    TabBar(Bar.TOP, panel, onPanelSelect, onAction, onCustomize)
                    if (!system.isDefaultHome && !promptDismissed) {
                        SetHomePrompt(onSetHome = system.onSetHome, onDismiss = { viewModel.dismissHomePrompt() })
                    }
                    StoneFrame(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        background = SatchelTheme.colors.inventoryBg
                    ) {
                        val current = overlay
                        if (current != null) {
                            OverlayContent(current, onClose = close)
                        } else {
                            PanelContent(
                                panel = panel,
                                homePresses = homePresses,
                                searchRequests = searchRequests,
                                system = systemWithScreens,
                                onChangeIcon = { overlay = HomeOverlay.ChangeIcon(it) }
                            )
                        }
                    }
                    TabBar(Bar.BOTTOM, panel, onPanelSelect, onAction, onCustomize)
                }
            }
        }
    }
}

/** Tab actions the activity or settings carry out. */
private fun runHostAction(action: ActionId, host: HostActions, viewModel: HomeViewModel) {
    when (action) {
        ActionId.NOTIFICATIONS -> host.onExpandNotifications()
        ActionId.QUICK_SETTINGS -> host.onExpandQuickSettings()
        ActionId.WALLPAPER -> host.onPickWallpaper()
        ActionId.TOGGLE_LABELS -> viewModel.toggleLabels()
        ActionId.TOGGLE_LOCK_LAYOUT -> viewModel.toggleLockLayout()
        ActionId.GATE_SETUP -> host.onGateSetup()
        ActionId.SEARCH, ActionId.SETTINGS -> Unit // Handled by the shell (they switch panels).
    }
}

@Composable
private fun OverlayContent(overlay: HomeOverlay, onClose: () -> Unit) {
    when (overlay) {
        is HomeOverlay.ChangeIcon -> IconPickerScreen(overlay.component, onClose = onClose)
        HomeOverlay.ItemIcons -> ItemIconsScreen(onClose = onClose)
        is HomeOverlay.CustomizeTab -> TabCustomizeScreen(overlay.tab, onClose = onClose)
    }
}

@Composable
private fun PanelContent(
    panel: PanelId,
    homePresses: Int,
    searchRequests: Int,
    system: SystemActions,
    onChangeIcon: (ComponentKey) -> Unit
) {
    when (panel) {
        PanelId.INVENTORY -> InventoryScreen(resetSignal = homePresses, onChangeIcon = onChangeIcon)
        PanelId.SPELLBOOK -> SpellbookScreen(focusSearch = searchRequests)
        PanelId.SETTINGS -> SettingsScreen(system = system)
        else -> ComingSoonPanel(title = stringResource(panelLabel(panel)))
    }
}
