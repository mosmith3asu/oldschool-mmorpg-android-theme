package app.satchel.feature.inventory

import androidx.compose.runtime.Immutable
import app.satchel.core.model.HomeItem
import app.satchel.core.model.LauncherApp

/** An inventory item ready to draw. [app] is null when an app item's app isn't installed (anymore). */
@Immutable
data class InventoryItemUi(val item: HomeItem, val app: LauncherApp? = null, val widgetLabel: String? = null) {
    val label: String get() = app?.label ?: widgetLabel.orEmpty()
}

@Immutable
data class InventoryUiState(
    val loaded: Boolean = false,
    val pageCount: Int = 1,
    val items: List<InventoryItemUi> = emptyList(),
    val apps: List<LauncherApp> = emptyList(),
    val showLabels: Boolean = false,
    val lockLayout: Boolean = false
)
