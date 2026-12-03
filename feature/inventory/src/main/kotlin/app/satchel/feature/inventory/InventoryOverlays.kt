package app.satchel.feature.inventory

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import app.satchel.core.designsystem.ItemMenu
import app.satchel.core.designsystem.MenuEntry
import app.satchel.core.designsystem.SlotIcon
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.HomeItem
import app.satchel.core.model.IconChoice
import app.satchel.core.model.Inventory
import app.satchel.feature.inventory.widget.WidgetChoice

/** Whichever menu or chooser is open, drawn over the grid. */
@Composable
internal fun InventoryOverlays(
    controller: InventoryController,
    loadIcon: suspend (ComponentKey, IconChoice, Int) -> SlotIcon?,
    loadWidgetChoices: (cellWidthPx: Int, cellHeightPx: Int) -> List<WidgetChoice>
) {
    val close = { controller.overlay = null }
    when (val current = controller.overlay) {
        is Overlay.ItemActions -> AnchoredOverlay(current.anchor, onDismiss = close) {
            ItemMenu(
                title = current.item.label.ifEmpty { stringResource(R.string.widget_unnamed) },
                entries = itemMenuEntries(controller, current.item)
            )
        }
        is Overlay.EmptyMenu -> AnchoredOverlay(current.anchor, onDismiss = close) {
            ItemMenu(title = stringResource(R.string.menu_empty_title), entries = emptyMenuEntries(controller, current))
        }
        is Overlay.ChooseApp -> AppChooser(
            apps = controller.state.apps,
            loadIcon = loadIcon,
            onChoose = { component ->
                close()
                controller.actions.addApp(current.slot, component)
            },
            onCancel = close
        )
        is Overlay.ChooseWidget -> {
            val size = controller.gridSize
            val choices = remember(size) {
                loadWidgetChoices(size.width / Inventory.COLUMNS, size.height / Inventory.ROWS)
            }
            WidgetChooser(
                choices = choices,
                onChoose = { choice ->
                    close()
                    controller.actions.addWidget(choice, current.slot)
                },
                onCancel = close
            )
        }
        null -> Unit
    }
}

/**
 * Open · Move · Change icon · Examine · Remove · Uninstall · Cancel (DESIGN.md §3.3);
 * app-only entries are skipped for widgets.
 */
@Composable
private fun itemMenuEntries(controller: InventoryController, item: InventoryItemUi): List<MenuEntry> {
    val labels = listOf(
        R.string.menu_open,
        R.string.menu_move,
        R.string.menu_change_icon,
        R.string.menu_examine,
        R.string.menu_remove,
        R.string.menu_uninstall,
        R.string.menu_cancel
    ).map { stringResource(it) }
    val actions = controller.actions
    fun entry(index: Int, danger: Boolean = false, action: () -> Unit) = MenuEntry(labels[index], danger) {
        controller.overlay = null
        action()
    }
    val app = (item.item as? HomeItem.App)?.takeIf { item.app != null }
    return buildList {
        app?.let { add(entry(OPEN) { actions.open(it.component, controller.slotBounds(it.pos)) }) }
        add(entry(MOVE) { controller.startMove(item) })
        app?.let { add(entry(CHANGE_ICON) { actions.changeIcon(it.component) }) }
        app?.let { add(entry(EXAMINE) { actions.examine(it.component) }) }
        add(entry(REMOVE) { actions.remove(item.item) })
        app?.let { add(entry(UNINSTALL, danger = true) { actions.uninstall(it.component) }) }
        add(entry(CANCEL) {})
    }
}

/** Add app · Add widget · Add page · Remove this page (if empty) · Cancel. */
@Composable
private fun emptyMenuEntries(controller: InventoryController, menu: Overlay.EmptyMenu): List<MenuEntry> {
    val addApp = stringResource(R.string.menu_add_app)
    val addWidget = stringResource(R.string.menu_add_widget)
    val addPage = stringResource(R.string.menu_add_page)
    val removePage = stringResource(R.string.menu_remove_page)
    val cancel = stringResource(R.string.menu_cancel)
    val page = menu.slot.page
    val canRemovePage = controller.state.pageCount > 1 && controller.grid.isPageEmpty(page)
    fun entry(label: String, danger: Boolean = false, action: () -> Unit) = MenuEntry(label, danger) {
        controller.overlay = null
        action()
    }
    return buildList {
        add(MenuEntry(addApp) { controller.overlay = Overlay.ChooseApp(menu.slot) })
        add(MenuEntry(addWidget) { controller.overlay = Overlay.ChooseWidget(menu.slot) })
        add(entry(addPage) { controller.actions.addPage() })
        if (canRemovePage) add(entry(removePage, danger = true) { controller.actions.removePage(page) })
        add(entry(cancel) {})
    }
}

private const val OPEN = 0
private const val MOVE = 1
private const val CHANGE_ICON = 2
private const val EXAMINE = 3
private const val REMOVE = 4
private const val UNINSTALL = 5
private const val CANCEL = 6
