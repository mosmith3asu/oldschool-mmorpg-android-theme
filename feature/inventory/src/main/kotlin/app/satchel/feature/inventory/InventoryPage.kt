package app.satchel.feature.inventory

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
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
import app.satchel.core.designsystem.SatchelColors
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.designsystem.SlotIcon
import app.satchel.core.designsystem.SlotIconImage
import app.satchel.core.designsystem.focusRing
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.HomeItem
import app.satchel.core.model.IconChoice
import app.satchel.core.model.Inventory
import app.satchel.core.model.SlotPos
import app.satchel.core.model.covers

/** Cell geometry shared by the page, the gesture detector and the overlays. */
internal data class CellSize(val width: Dp, val height: Dp)

/**
 * Accessibility and keyboard actions for one slot; the gesture detector covers touch.
 * Every gesture has one of these as a non-gesture alternative (DESIGN.md §6).
 */
internal class SlotA11y(
    val onActivate: (SlotPos) -> Unit,
    val onMenu: (SlotPos) -> Unit,
    val onMove: (SlotPos) -> Unit,
    val onRemove: (SlotPos) -> Unit,
    val onChangeIcon: (SlotPos) -> Unit
)

/**
 * One 4x7 page. Items are placed by slot; widgets span several cells. Slots are emitted in
 * row-major order so keyboard and switch focus walk the grid the way it reads.
 */
@Composable
internal fun InventoryPage(
    page: Int,
    items: List<InventoryItemUi>,
    cell: CellSize,
    showLabels: Boolean,
    hidden: HomeItem?,
    highlight: SlotPos?,
    a11y: SlotA11y,
    loadIcon: suspend (ComponentKey, IconChoice, Int) -> SlotIcon?,
    widgets: WidgetRenderer,
    onWidgetLongPress: (HomeItem.Widget) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = SatchelTheme.colors
    val labels = A11yLabels(
        open = stringResource(R.string.menu_open),
        menu = stringResource(R.string.action_open_menu),
        move = stringResource(R.string.menu_move),
        remove = stringResource(R.string.menu_remove),
        changeIcon = stringResource(R.string.menu_change_icon)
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
            val ui = items.firstOrNull { it.item.pos.index == index }
            when {
                ui != null -> key(ui.item) {
                    ItemNode(ui, cell, showLabels, hidden, labels, a11y, loadIcon, widgets, onWidgetLongPress)
                }
                items.none { it.item.covers(page, index) } -> EmptySlotNode(SlotPos(page, index), cell, labels, a11y)
            }
        }
    }
}

@Composable
private fun ItemNode(
    ui: InventoryItemUi,
    cell: CellSize,
    showLabels: Boolean,
    hidden: HomeItem?,
    labels: A11yLabels,
    a11y: SlotA11y,
    loadIcon: suspend (ComponentKey, IconChoice, Int) -> SlotIcon?,
    widgets: WidgetRenderer,
    onWidgetLongPress: (HomeItem.Widget) -> Unit
) {
    val pos = ui.item.pos
    val canChangeIcon = ui.item is HomeItem.App && ui.app != null
    Box(
        modifier = Modifier
            .offset(cell.width * pos.column, cell.height * pos.row)
            .size(cell.width * ui.item.spanX, cell.height * ui.item.spanY)
            .alpha(if (ui.item == hidden) HIDDEN_ALPHA else 1f)
            .slotSemantics(pos, slotDescription(ui), labels, a11y, canChangeIcon)
            .slotFocus(pos, a11y, SatchelTheme.colors),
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

@Composable
private fun EmptySlotNode(pos: SlotPos, cell: CellSize, labels: A11yLabels, a11y: SlotA11y) {
    val description = stringResource(R.string.slot_empty, pos.index + 1, pos.page + 1)
    Box(
        Modifier
            .offset(cell.width * pos.column, cell.height * pos.row)
            .size(cell.width, cell.height)
            .semantics {
                contentDescription = description
                onClick(labels.menu) {
                    a11y.onActivate(pos)
                    true
                }
            }
            .slotFocus(pos, a11y, SatchelTheme.colors)
    )
}

/** Action labels, resolved once per page. */
private class A11yLabels(
    val open: String,
    val menu: String,
    val move: String,
    val remove: String,
    val changeIcon: String
)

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

private fun Modifier.slotSemantics(
    pos: SlotPos,
    description: String,
    labels: A11yLabels,
    a11y: SlotA11y,
    canChangeIcon: Boolean
): Modifier = semantics {
    contentDescription = description
    onClick(labels.open) {
        a11y.onActivate(pos)
        true
    }
    onLongClick(labels.menu) {
        a11y.onMenu(pos)
        true
    }
    customActions = buildList {
        add(action(labels.menu) { a11y.onMenu(pos) })
        add(action(labels.move) { a11y.onMove(pos) })
        if (canChangeIcon) add(action(labels.changeIcon) { a11y.onChangeIcon(pos) })
        add(action(labels.remove) { a11y.onRemove(pos) })
    }
}

private fun action(label: String, run: () -> Unit) = CustomAccessibilityAction(label) {
    run()
    true
}

/**
 * Keyboard and D-pad support for a slot: it takes focus (with the gold ring), Enter opens
 * it and the Menu key (or Shift+F10) opens its menu. Pointer input stays with the grid's
 * gesture detector, so this adds no touch handling.
 */
private fun Modifier.slotFocus(pos: SlotPos, a11y: SlotA11y, colors: SatchelColors): Modifier = this
    .focusRing(colors.focusRing, colors.frameOutline)
    .onKeyEvent { event ->
        val menuKey = event.key == Key.Menu || (event.isShiftPressed && event.key == Key.F10)
        when {
            event.type != KeyEventType.KeyUp -> false
            event.key in ACTIVATE_KEYS -> {
                a11y.onActivate(pos)
                true
            }
            menuKey -> {
                a11y.onMenu(pos)
                true
            }
            else -> false
        }
    }
    .focusable()

private val ACTIVATE_KEYS = setOf(Key.Enter, Key.NumPadEnter, Key.DirectionCenter, Key.Spacebar)

@Composable
internal fun AppItem(
    ui: InventoryItemUi,
    component: ComponentKey,
    cell: CellSize,
    showLabels: Boolean,
    loadIcon: suspend (ComponentKey, IconChoice, Int) -> SlotIcon?,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val scale = SatchelTheme.pixelScale
    val iconDp = min(with(density) { (SatchelArt.ITEM_ICON * scale).toDp() }, min(cell.width, cell.height) * ICON_FILL)
    val iconPx = with(density) { iconDp.roundToPx() }
    val icon by produceState<SlotIcon?>(null, component, ui.icon, iconPx, loadIcon) {
        value = loadIcon(component, ui.icon, iconPx)
    }
    Column(
        modifier = modifier.alpha(if (ui.app?.isPaused == true) PAUSED_ALPHA else 1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon?.let { SlotIconImage(it, iconDp) }
        if (showLabels) LabelText(ui.label)
    }
}

private const val HIDDEN_ALPHA = 0.3f
private const val PAUSED_ALPHA = 0.45f
private const val ICON_FILL = 0.8f
