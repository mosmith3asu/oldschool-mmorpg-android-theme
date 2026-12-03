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
 * A chunky bevelled stone panel in the current frame style. Drawn with flat shapes on
 * the art-pixel grid; a 9-slice pixel-art frame can replace it without API changes.
 */
@Composable
fun StoneFrame(
    modifier: Modifier = Modifier,
    borderWidth: Dp = 6.dp,
    background: Color = SatchelTheme.colors.frameBody,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = SatchelTheme.colors
    Box(
        modifier =
        modifier
            .background(background)
            .drawBehind {
                drawBevel(borderWidth.toPx(), colors.frameEdge, colors.frameShadow, colors.frameOutline)
            }
            .padding(borderWidth),
        content = content
    )
}

/** Light top-left edge, dark bottom-right edge, ink outline: reads as raised stone. */
fun DrawScope.drawBevel(width: Float, light: Color, dark: Color, outline: Color) {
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

/** The inverse of [drawBevel]: dark top-left, light bottom-right. Reads as a recessed well or pressed tab. */
fun DrawScope.drawInset(width: Float, light: Color, dark: Color) {
    val edge = width / 2
    drawRect(dark, Offset.Zero, Size(size.width, edge))
    drawRect(dark, Offset.Zero, Size(edge, size.height))
    drawRect(light, Offset(0f, size.height - edge), Size(size.width, edge))
    drawRect(light, Offset(size.width - edge, 0f), Size(edge, size.height))
}
