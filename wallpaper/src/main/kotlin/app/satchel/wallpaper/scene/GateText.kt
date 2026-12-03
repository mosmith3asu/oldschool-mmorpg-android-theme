package app.satchel.wallpaper.scene

/** One line of pixel-font text placed in device pixels. [pixel] is the size of one font pixel. */
data class TextRun(val text: String, val left: Int, val top: Int, val pixel: Int, val color: Int, val shadow: Int)

/** The words on the gate, already localised by the caller. */
data class GateWords(val title: String, val greeting: String, val playNow: String)

/**
 * Places the gate's text for a scene drawn at [scale] device pixels per art pixel. Text is
 * drawn at device resolution (not into the art buffer) so it can use half-art-pixel sizes
 * and stay sharp, while still being made of square pixels.
 */
object GateText {
    fun runs(layout: GateLayout, scale: Int, words: GateWords, palette: GatePalette): List<TextRun> {
        val shadow = palette.ink
        return listOfNotNull(
            centered(
                text = words.title,
                centerX = (layout.titleLeft + layout.titleRight) * scale / 2,
                centerY = (layout.titleTop + layout.titleBottom) * scale / 2,
                maxWidth = (layout.titleRight - layout.titleLeft - TITLE_PADDING) * scale,
                maxPixel = scale,
                color = palette.gold[3],
                shadow = shadow
            ),
            centered(
                text = words.greeting,
                centerX = layout.boxCenterX * scale,
                centerY = layout.greetingY * scale,
                maxWidth = (layout.panelWidth - PANEL_PADDING) * scale,
                maxPixel = (scale * GREETING_SIZE).toInt().coerceAtLeast(1),
                color = palette.gold[3],
                shadow = shadow
            ),
            centered(
                text = words.playNow,
                centerX = layout.boxCenterX * scale,
                centerY = layout.boxCenterY * scale,
                maxWidth = (layout.boxWidth - BOX_PADDING) * scale,
                maxPixel = scale,
                color = palette.bone[4],
                shadow = shadow
            )
        )
    }

    /** Largest whole font-pixel size up to [maxPixel] at which [text] fits in [maxWidth]. */
    fun fitPixel(text: String, maxWidth: Int, maxPixel: Int): Int {
        val w = PixelFont.measure(text).coerceAtLeast(1)
        return (maxWidth / w).coerceIn(1, maxPixel.coerceAtLeast(1))
    }

    private fun centered(
        text: String,
        centerX: Int,
        centerY: Int,
        maxWidth: Int,
        maxPixel: Int,
        color: Int,
        shadow: Int
    ): TextRun? {
        val clean = text.trim()
        if (clean.isEmpty()) return null
        val pixel = fitPixel(clean, maxWidth, maxPixel)
        val w = PixelFont.measure(clean) * pixel
        return TextRun(
            text = clean,
            left = centerX - w / 2,
            top = centerY - PixelFont.CAP_HEIGHT * pixel / 2,
            pixel = pixel,
            color = color,
            shadow = shadow
        )
    }

    private const val TITLE_PADDING = 6
    private const val PANEL_PADDING = 8
    private const val BOX_PADDING = 6
    private const val GREETING_SIZE = 0.6f
}
