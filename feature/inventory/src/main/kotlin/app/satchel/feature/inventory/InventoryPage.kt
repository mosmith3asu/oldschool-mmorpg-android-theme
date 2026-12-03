package app.satchel.feature.inventory

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.min
import app.satchel.core.designsystem.LabelText
import app.satchel.core.designsystem.SatchelArt
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.HomeItem
import app.satchel.core.model.Inventory
import app.satchel.core.model.SlotPos

/** Cell geometry shared by the page, the gesture detector and the overlays. */
internal data class CellSize(val width: Dp, val height: Dp)

/** Accessibility actions for one slot; the gesture detector covers touch. */
internal class SlotA11y(
    val onActivate: (SlotPos) -> Unit,
    val onMenu: (SlotPos) -> Unit,
    val onMove: (SlotPos) -> Unit,
    val onRemove: (SlotPos) -> Unit
)

/** One 4x7 page. Items are placed by slot; widgets span several cells. */
@Composable
internal fun InventoryPage(
    page: Int,
    items: List<InventoryItemUi>,
    cell: CellSize,
    showLabels: Boolean,
    hidden: HomeItem?,
    highlight: SlotPos?,
    a11y: SlotA11y,
    loadIcon: suspend (ComponentKey, Int) -> ImageBitmap?,
    widgets: WidgetRenderer,
    onWidgetLongPress: (HomeItem.Widget) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = SatchelTheme.colors
    val labels = A11yLabels(
        open = stringResource(R.string.menu_open),
        menu = stringResource(R.string.action_open_menu),
        move = stringResource(R.string.menu_move),
        remove = stringResource(R.string.menu_remove)
    )
    Box(modifier.fillMaxSize()) {
        if (highlight != null && highlight.page == page) {
            Box(
                Modifier
                    .offset(cell.width * highlight.column, cell.height * highlight.row)
                    .size(cell.width, cell.height)
                    .background(colors.slotHover)
            )
        }
        for (index in 0 until Inventory.SLOTS_PER_PAGE) {
            if (items.none { it.item.pos.page == page && it.item.covers(index) }) {
                EmptySlotNode(SlotPos(page, index), cell, labels.menu, a11y)
            }
        }
        items.forEach { ui ->
            val pos = ui.item.pos
            Box(
                modifier = Modifier
                    .offset(cell.width * pos.column, cell.height * pos.row)
                    .size(cell.width * ui.item.spanX, cell.height * ui.item.spanY)
                    .alpha(if (ui.item == hidden) HIDDEN_ALPHA else 1f)
                    .slotSemantics(pos, slotDescription(ui), labels, a11y),
                contentAlignment = Alignment.Center
            ) {
                when (val item = ui.item) {
                    is HomeItem.App -> if (ui.app != null) {
                        AppItem(ui, item.component, cell, showLabels, loadIcon)
                    }
                    is HomeItem.Widget -> widgets.Render(item) { onWidgetLongPress(item) }
                    else -> Unit
                }
            }
        }
    }
}

private fun HomeItem.covers(index: Int): Boolean = covers(pos.page, index)

@Composable
private fun EmptySlotNode(pos: SlotPos, cell: CellSize, menuLabel: String, a11y: SlotA11y) {
    val description = stringResource(R.string.slot_empty, pos.index + 1, pos.page + 1)
    Box(
        Modifier
            .offset(cell.width * pos.column, cell.height * pos.row)
            .size(cell.width, cell.height)
            .semantics {
                contentDescription = description
                onClick(menuLabel) {
                    a11y.onActivate(pos)
                    true
                }
            }
    )
}

/** Action labels, resolved once per page. */
private class A11yLabels(val open: String, val menu: String, val move: String, val remove: String)

@Composable
private fun slotDescription(ui: InventoryItemUi): String {
    val pos = ui.item.pos
    val app = ui.app
    val name = ui.label.ifEmpty { stringResource(R.string.widget_unnamed) }
    return when {
        ui.item is HomeItem.App && app == null -> stringResource(R.string.slot_missing, pos.index + 1, pos.page + 1)
        app?.isPaused == true -> stringResource(R.string.slot_item_paused, name, pos.index + 1, pos.page + 1)
        app?.isWorkProfile == true -> stringResource(R.string.slot_item_work, name, pos.index + 1, pos.page + 1)
        else -> stringResource(R.string.slot_item, name, pos.index + 1, pos.page + 1)
    }
}

private fun Modifier.slotSemantics(pos: SlotPos, description: String, labels: A11yLabels, a11y: SlotA11y): Modifier =
    semantics {
        contentDescription = description
        onClick(labels.open) {
            a11y.onActivate(pos)
            true
        }
        onLongClick(labels.menu) {
            a11y.onMenu(pos)
            true
        }
        customActions = listOf(
            CustomAccessibilityAction(labels.menu) {
                a11y.onMenu(pos)
                true
            },
            CustomAccessibilityAction(labels.move) {
                a11y.onMove(pos)
                true
            },
            CustomAccessibilityAction(labels.remove) {
                a11y.onRemove(pos)
                true
            }
        )
    }

@Composable
internal fun AppItem(
    ui: InventoryItemUi,
    component: ComponentKey,
    cell: CellSize,
    showLabels: Boolean,
    loadIcon: suspend (ComponentKey, Int) -> ImageBitmap?,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val scale = SatchelTheme.pixelScale
    val iconDp = min(with(density) { (SatchelArt.ITEM_ICON * scale).toDp() }, min(cell.width, cell.height) * ICON_FILL)
    val iconPx = with(density) { iconDp.roundToPx() }
    val bitmap by produceState<ImageBitmap?>(null, component, iconPx, loadIcon) { value = loadIcon(component, iconPx) }
    Column(
        modifier = modifier.alpha(if (ui.app?.isPaused == true) PAUSED_ALPHA else 1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                modifier = Modifier.size(iconDp),
                filterQuality = FilterQuality.Medium
            )
        }
        if (showLabels) LabelText(ui.label)
    }
}

private const val HIDDEN_ALPHA = 0.3f
private const val PAUSED_ALPHA = 0.45f
private const val ICON_FILL = 0.8f
