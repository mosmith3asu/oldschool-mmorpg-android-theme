package app.satchel.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

/** Default frame style. Colours come from the generated `SatchelThemes` (design/tokens). */
val DefaultSatchelColors: SatchelColors get() = SatchelThemes.Granite

val LocalSatchelColors = staticCompositionLocalOf { SatchelThemes.Granite }

/** Device pixels per art pixel. Always a whole number so pixel art never blurs (DESIGN.md §2.2). */
val LocalPixelScale = staticCompositionLocalOf { 3 }

/** Root of the custom design system. Not Material-styled (ADR 0004). */
@Composable
fun SatchelTheme(
    colors: SatchelColors = SatchelThemes.Granite,
    pixelScale: Int = LocalPixelScale.current,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalSatchelColors provides colors,
        LocalPixelScale provides pixelScale.coerceAtLeast(1),
        content = content
    )
}

object SatchelTheme {
    val colors: SatchelColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSatchelColors.current

    val pixelScale: Int
        @Composable
        @ReadOnlyComposable
        get() = LocalPixelScale.current

    /** Frame style for a stored id ("granite", "sandstone", "slate"), falling back to Granite. */
    fun colorsFor(styleId: String): SatchelColors = SatchelThemes.all[styleId] ?: SatchelThemes.Granite
}

/**
 * The largest whole art-pixel scale at which [artWidth] art pixels fit in [availablePx].
 * The home screen uses the tab bar (7 plates) as the reference width.
 */
fun pixelScaleFor(availablePx: Int, artWidth: Int = SatchelArt.BAR_TABS * SatchelArt.TAB_PLATE): Int =
    (availablePx / artWidth).coerceAtLeast(1)
