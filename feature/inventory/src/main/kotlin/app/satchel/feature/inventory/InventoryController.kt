package app.satchel.feature.inventory

import android.graphics.Rect
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import app.satchel.core.designsystem.Cue
import app.satchel.core.designsystem.SatchelFeedback
import app.satchel.core.model.HomeItem
import app.satchel.core.model.Inventory
import app.satchel.core.model.InventoryGrid
import app.satchel.core.model.SlotPos

internal sealed interface Overlay {
    data class ItemActions(val item: InventoryItemUi, val anchor: Offset) : Overlay

    data class EmptyMenu(val slot: SlotPos, val anchor: Offset) : Overlay

    data class ChooseApp(val slot: SlotPos) : Overlay

    data class ChooseWidget(val slot: SlotPos) : Overlay
}

internal data class DragState(val item: InventoryItemUi, val position: Offset)

/**
 * UI state of the inventory panel that isn't persisted: open menus, move mode, the item
 * being dragged and the grid geometry. Turns gestures into [InventoryActions].
 */
@Suppress("TooManyFunctions") // One function per gesture or menu intent.
@Stable
internal class InventoryController(
    val pager: PagerState,
    private val feedback: SatchelFeedback,
    var actions: InventoryActions
) : InventoryGestureCallbacks {
    var state by mutableStateOf(InventoryUiState())
    var overlay by mutableStateOf<Overlay?>(null)
    var moving by mutableStateOf<InventoryItemUi?>(null)
        private set
    var drag by mutableStateOf<DragState?>(null)
        private set
    var gridSize by mutableStateOf(IntSize.Zero)
    private var pressed: InventoryItemUi? = null

    val grid by derivedStateOf { InventoryGrid(state.items.map { it.item }) }

    /** Slot under the dragged item, highlighted while dragging. */
    val dropTarget: SlotPos? by derivedStateOf { drag?.let { slotAt(it.position) } }

    val a11y = SlotA11y(
        onActivate = { activate(it, slotCenter(it)) },
        onMenu = { openMenu(it, slotCenter(it)) },
        onMove = { slot -> itemAt(slot)?.let(::startMove) },
        onRemove = { slot -> itemAt(slot)?.let(::remove) },
        onChangeIcon = { slot -> (itemAt(slot)?.item as? HomeItem.App)?.let { actions.changeIcon(it.component) } }
    )

    fun itemAt(slot: SlotPos): InventoryItemUi? =
        grid.itemAt(slot)?.let { found -> state.items.firstOrNull { it.item == found } }

    fun slotAt(position: Offset): SlotPos? {
        val inside = gridSize.width > 0 && position.y >= 0 && position.y < gridSize.height
        if (!inside) return null
        val column = (position.x * Inventory.COLUMNS / gridSize.width).toInt().coerceIn(0, Inventory.COLUMNS - 1)
        val row = (position.y * Inventory.ROWS / gridSize.height).toInt().coerceIn(0, Inventory.ROWS - 1)
        return SlotPos.of(pager.currentPage, row, column)
    }

    fun slotCenter(slot: SlotPos) = Offset(
        (slot.column + HALF) * gridSize.width / Inventory.COLUMNS,
        (slot.row + HALF) * gridSize.height / Inventory.ROWS
    )

    fun slotBounds(slot: SlotPos): Rect {
        val w = gridSize.width / Inventory.COLUMNS
        val h = gridSize.height / Inventory.ROWS
        return Rect(slot.column * w, slot.row * h, (slot.column + 1) * w, (slot.row + 1) * h)
    }

    /** -1 / +1 while a dragged item is held at the left / right edge, else 0. */
    fun dragEdge(marginPx: Float): Int {
        val x = drag?.position?.x ?: return 0
        return when {
            x < marginPx -> -1
            x > gridSize.width - marginPx -> 1
            else -> 0
        }
    }

    fun dismiss() {
        overlay = null
        moving = null
    }

    fun reset() {
        dismiss()
        drag = null
        pressed = null
    }

    fun startMove(item: InventoryItemUi) {
        if (state.lockLayout) actions.notify(R.string.message_layout_locked) else moving = item
    }

    fun openMenu(slot: SlotPos, anchor: Offset) {
        val ui = itemAt(slot)
        overlay = if (ui != null) Overlay.ItemActions(ui, anchor) else Overlay.EmptyMenu(slot, anchor)
    }

    /** A tap (or accessibility click): finish a move, open an app, or offer to fill an empty slot. */
    fun activate(slot: SlotPos, anchor: Offset) {
        val mover = moving
        val ui = itemAt(slot)
        val app = ui?.item as? HomeItem.App
        when {
            mover != null -> {
                moving = null
                drop(mover, slot)
            }
            app != null && ui.app != null -> {
                feedback.perform(Cue.USE)
                actions.open(app.component, slotBounds(slot))
            }
            ui == null -> overlay = Overlay.EmptyMenu(slot, anchor)
        }
    }

    override fun onTap(position: Offset) {
        slotAt(position)?.let { activate(it, position) }
    }

    override fun onLongPress(position: Offset) {
        val slot = slotAt(position) ?: return
        feedback.perform(Cue.MENU)
        pressed = itemAt(slot)
        if (pressed == null) overlay = Overlay.EmptyMenu(slot, position)
    }

    override fun onDragStart(position: Offset) {
        val item = pressed ?: return
        when {
            state.lockLayout -> actions.notify(R.string.message_layout_locked)
            item.item is HomeItem.App -> drag = DragState(item, position)
        }
    }

    override fun onDrag(position: Offset) {
        val before = dropTarget
        drag = drag?.copy(position = position) ?: return
        val now = slotAt(position)
        if (now != null && now != before) feedback.perform(Cue.SNAP)
    }

    override fun onRelease(position: Offset, dragged: Boolean) {
        val item = pressed ?: return
        pressed = null
        val wasDragging = drag != null
        drag = null
        val target = slotAt(position)
        when {
            !dragged -> overlay = Overlay.ItemActions(item, position)
            !wasDragging -> Unit
            position.y >= gridSize.height -> remove(item)
            target != null && target != item.item.pos -> drop(item, target)
        }
    }

    private fun drop(item: InventoryItemUi, target: SlotPos) {
        feedback.perform(Cue.DROP)
        actions.move(item.item.pos, target)
    }

    fun remove(item: InventoryItemUi) {
        feedback.perform(Cue.REMOVE)
        actions.remove(item.item)
    }

    private companion object {
        const val HALF = 0.5f
    }
}
