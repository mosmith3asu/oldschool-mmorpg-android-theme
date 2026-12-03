package app.satchel

import app.satchel.core.model.ComponentKey
import app.satchel.feature.tabs.TabRef

/** Things only the activity can do for tab actions (system panels and pickers). */
class HostActions(
    val onExpandNotifications: () -> Unit,
    val onExpandQuickSettings: () -> Unit,
    val onPickWallpaper: () -> Unit,
    /** Lock-screen setup: align the Play Now plaque and apply the gate. */
    val onGateSetup: () -> Unit
)

/** A screen shown in the stone frame on top of the current panel. Features stay independent; :app wires them. */
internal sealed interface HomeOverlay {
    data class ChangeIcon(val component: ComponentKey) : HomeOverlay

    data object ItemIcons : HomeOverlay

    data class CustomizeTab(val tab: TabRef?) : HomeOverlay
}
