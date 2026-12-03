package app.satchel.feature.inventory

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput

/** What the grid's single gesture detector reports, in the grid's own coordinates. */
interface InventoryGestureCallbacks {
    fun onTap(position: Offset)

    fun onLongPress(position: Offset)

    fun onDragStart(position: Offset)

    fun onDrag(position: Offset)

    /** The finger lifted after a long-press. [dragged] is false if it never moved past touch slop. */
    fun onRelease(position: Offset, dragged: Boolean)
}

/**
 * One gesture detector for the whole grid, so a long-press can turn into a drag that
 * crosses slots and pages (DESIGN.md §3.3: "drag starts after a long-press + move").
 * Before the long-press, the pager is free to take horizontal swipes. After it, every
 * move is consumed in the Initial pass so the pager can't scroll under the finger.
 */
internal fun Modifier.inventoryGestures(key: Any, callbacks: InventoryGestureCallbacks): Modifier = pointerInput(key) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = true)
        val longPress = awaitLongPressOrCancellation(down.id)
        if (longPress == null) {
            val up = currentEvent.changes.firstOrNull { it.id == down.id }
            if (up != null && up.changedToUp() && !up.isConsumed) {
                up.consume()
                callbacks.onTap(up.position)
            }
            return@awaitEachGesture
        }
        callbacks.onLongPress(longPress.position)
        var dragged = false
        var last = longPress.position
        var pressed = true
        while (pressed) {
            val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == longPress.id }
            pressed = change != null && change.pressed
            if (change != null) {
                last = change.position
                val moved = (change.position - longPress.position).getDistance() > viewConfiguration.touchSlop
                if (pressed && !dragged && moved) {
                    dragged = true
                    callbacks.onDragStart(longPress.position)
                }
                if (pressed && dragged) callbacks.onDrag(change.position)
                change.consume()
            }
        }
        callbacks.onRelease(last, dragged)
    }
}
