package app.satchel.core.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

/** An app's icon as drawn in a slot: one of our item icons, a retro-ized icon, or the app's own. */
@Immutable
data class SlotIcon(val image: ImageBitmap, val pixelArt: Boolean)

/**
 * Draws [icon] to fit in [maxSize]. Pixel art is drawn at the largest whole-number scale
 * that fits (never above the theme's pixel scale), nearest-neighbour; app icons fill
 * [maxSize] with smooth scaling.
 */
@Composable
fun SlotIconImage(icon: SlotIcon, maxSize: Dp, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    if (icon.pixelArt) {
        val maxPx = with(density) { maxSize.toPx() }
        val scale = (maxPx / icon.image.width).toInt().coerceIn(1, SatchelTheme.pixelScale)
        PixelImage(icon.image, modifier, scale = scale)
    } else {
        Image(icon.image, null, modifier.size(maxSize), filterQuality = FilterQuality.Medium)
    }
}
