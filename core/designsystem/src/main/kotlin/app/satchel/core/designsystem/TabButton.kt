package app.satchel.core.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/**
 * A square stone tab plate (36 art px). Selected tabs glow ember *and* draw pressed-in,
 * so colour is never the only cue (DESIGN.md §6). [pixelArt] icons are drawn
 * nearest-neighbour; app icons are smoothly scaled.
 */
@Composable
fun TabButton(
    icon: ImageBitmap?,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    pixelArt: Boolean = true
) {
    val colors = SatchelTheme.colors
    val scale = SatchelTheme.pixelScale
    val density = LocalDensity.current
    val plate = with(density) { (SatchelArt.TAB_PLATE * scale).toDp() }
    val iconSize = with(density) { (SatchelArt.TAB_ICON * scale).toDp() }
    val bevel = with(density) { (2 * scale).toFloat() }
    Box(
        modifier = modifier
            .size(plate)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = label }
            .background(if (selected) colors.tabSelected else colors.tabPlate)
            .drawBehind {
                if (selected) {
                    drawInset(bevel, colors.frameEdge, colors.frameShadow)
                } else {
                    drawBevel(bevel, colors.frameEdge, colors.frameShadow, colors.frameOutline)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = null,
                modifier = Modifier.size(iconSize),
                filterQuality = if (pixelArt) FilterQuality.None else FilterQuality.Medium
            )
        }
    }
}
