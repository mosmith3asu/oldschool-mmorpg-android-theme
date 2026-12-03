package app.satchel.core.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics

/**
 * A square stone tab plate (36 art px). Selected tabs glow ember *and* draw pressed-in,
 * so colour is never the only cue (DESIGN.md §6). [pixelArt] icons are drawn
 * nearest-neighbour at their own art size (26 px tab icons, or a 32 px item icon on an app
 * tab); app icons are smoothly scaled to the tab icon size. [onLongClick] opens "Customize".
 */
@Composable
fun TabButton(
    icon: ImageBitmap?,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    pixelArt: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    longClickLabel: String? = null
) {
    val colors = SatchelTheme.colors
    val scale = SatchelTheme.pixelScale
    val density = LocalDensity.current
    val plate = with(density) { (SatchelArt.TAB_PLATE * scale).toDp() }
    val iconArt = if (pixelArt && icon != null) icon.width else SatchelArt.TAB_ICON
    val iconSize = with(density) { (iconArt * scale).toDp() }
    val bevel = with(density) { (2 * scale).toFloat() }
    // The plate can be under 48 dp on low-density phones; the touch target never is (DESIGN.md §6).
    Box(
        modifier = modifier
            .defaultMinSize(SatchelDimens.TouchMin, SatchelDimens.TouchMin)
            .focusRing(colors.focusRing, colors.frameOutline)
            .combinedClickable(
                role = Role.Tab,
                onClick = onClick,
                onLongClick = onLongClick,
                onLongClickLabel = longClickLabel
            )
            .semantics {
                contentDescription = label
                this.selected = selected
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(plate)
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
}
