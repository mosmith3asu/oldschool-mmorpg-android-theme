package app.satchel.core.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity

/**
 * Pixel art drawn at a whole-number scale with nearest-neighbour sampling, so art pixels
 * stay square and crisp (DESIGN.md §2.2). Decorative by default; pass a description when
 * the image carries meaning on its own.
 */
@Composable
fun PixelImage(
    bitmap: ImageBitmap,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    scale: Int = SatchelTheme.pixelScale
) {
    val sizeDp = with(LocalDensity.current) { (bitmap.width * scale).toDp() }
    val heightDp = with(LocalDensity.current) { (bitmap.height * scale).toDp() }
    Image(
        bitmap = bitmap,
        contentDescription = contentDescription,
        modifier = modifier.size(sizeDp, heightDp),
        filterQuality = FilterQuality.None
    )
}
