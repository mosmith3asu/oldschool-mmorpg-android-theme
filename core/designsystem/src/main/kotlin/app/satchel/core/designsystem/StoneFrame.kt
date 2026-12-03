package app.satchel.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A chunky bevelled stone panel. Phase 0 draws it with flat shapes; Phase 2 swaps in a
 * 9-slice pixel-art frame from `art/` at integer scale.
 */
@Composable
fun StoneFrame(modifier: Modifier = Modifier, borderWidth: Dp = 6.dp, content: @Composable BoxScope.() -> Unit) {
    val colors = SatchelTheme.colors
    Box(
        modifier =
        modifier
            .background(colors.stone)
            .drawBehind { drawBevel(borderWidth.toPx(), colors.stoneLight, colors.stoneDark, colors.mortar) }
            .padding(borderWidth),
        content = content
    )
}

/** Light top-left edge, dark bottom-right edge, mortar outline: reads as raised stone. */
internal fun DrawScope.drawBevel(width: Float, light: Color, dark: Color, outline: Color) {
    val edge = width / 2
    drawRect(light, Offset.Zero, Size(size.width, edge))
    drawRect(light, Offset.Zero, Size(edge, size.height))
    drawRect(dark, Offset(0f, size.height - edge), Size(size.width, edge))
    drawRect(dark, Offset(size.width - edge, 0f), Size(edge, size.height))
    val line = 1.dp.toPx()
    drawRect(outline, Offset.Zero, Size(size.width, line))
    drawRect(outline, Offset(0f, size.height - line), Size(size.width, line))
    drawRect(outline, Offset.Zero, Size(line, size.height))
    drawRect(outline, Offset(size.width - line, 0f), Size(line, size.height))
}
