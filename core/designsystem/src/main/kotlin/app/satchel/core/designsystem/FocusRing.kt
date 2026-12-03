package app.satchel.core.designsystem

import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusEventModifierNode
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Draws a gold ring with a dark inner line while anything after this modifier has keyboard,
 * D-pad or switch focus (DESIGN.md §6). The two tones keep the ring visible on every
 * surface, including the light stone tab plates where gold alone is under 3:1.
 * Put it before the clickable or focusable it decorates.
 */
fun Modifier.focusRing(ring: Color, inner: Color, width: Dp = 3.dp): Modifier =
    this then FocusRingElement(ring, inner, width)

private data class FocusRingElement(val ring: Color, val inner: Color, val width: Dp) :
    ModifierNodeElement<FocusRingNode>() {
    override fun create() = FocusRingNode(ring, inner, width)

    override fun update(node: FocusRingNode) {
        node.ring = ring
        node.inner = inner
        node.width = width
        node.invalidateDraw()
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "focusRing"
        properties["ring"] = ring
        properties["inner"] = inner
        properties["width"] = width
    }
}

private class FocusRingNode(var ring: Color, var inner: Color, var width: Dp) :
    Modifier.Node(),
    FocusEventModifierNode,
    DrawModifierNode {
    private var focused = false

    override fun onFocusEvent(focusState: FocusState) {
        if (focused != focusState.hasFocus) {
            focused = focusState.hasFocus
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (!focused) return
        val outer = width.toPx()
        val line = outer / 2
        drawRect(
            ring,
            Offset(outer / 2, outer / 2),
            Size(size.width - outer, size.height - outer),
            style = Stroke(outer)
        )
        drawRect(
            inner,
            Offset(outer + line / 2, outer + line / 2),
            Size(size.width - 2 * outer - line, size.height - 2 * outer - line),
            style = Stroke(line)
        )
    }
}
