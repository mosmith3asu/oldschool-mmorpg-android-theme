package app.satchel.wallpaper.scene

import kotlin.math.roundToInt

/**
 * One line of pixel-font text placed in device pixels. [pixel] is the size of one font pixel;
 * the [shadow] copy is drawn [shadowOffset] px down and right, like the prototype's text shadow.
 */
data class TextRun(
    val text: String,
    val left: Int,
    val top: Int,
    val pixel: Int,
    val color: Int,
    val shadow: Int,
    val shadowOffset: Int
)

/** The words on the login panel, already localised by the caller. */
data class GateWords(val greeting: String, val playNow: String)

/**
 * Places the panel's text for a scene drawn at [scale] device pixels per art pixel. Text is
 * drawn at device resolution (not into the art buffer) so it can use fractional art-pixel sizes
 * and stay sharp, while still being made of square pixels.
 */
object GateText {
    fun runs(layout: GateLayout, scale: Int, words: GateWords, palette: GatePalette): List<TextRun> {
        val maxWidth = (GateLayout.PANEL_W - 2 * GateLayout.TEXT_INSET) * scale
        val shadowOffset = (scale * SHADOW).roundToInt().coerceAtLeast(1)
        fun line(text: String, top: Float, size: Float, color: Int): TextRun? {
            val clean = text.trim()
            if (clean.isEmpty()) return null
            val pixel = fitPixel(clean, maxWidth, (scale * size).roundToInt())
            val w = PixelFont.measure(clean) * pixel
            return TextRun(
                text = clean,
                left = layout.sensorArtX * scale - w / 2,
                top = (top * scale).roundToInt(),
                pixel = pixel,
                color = color,
                shadow = palette.ink,
                shadowOffset = shadowOffset
            )
        }
        return listOfNotNull(
            line(words.greeting, layout.greetingTop, GREETING_SIZE, palette.gold[3]),
            line(words.playNow, layout.playNowTop, PLAY_NOW_SIZE, palette.bone[4])
        )
    }

    /** Largest whole font-pixel size up to [maxPixel] at which [text] fits in [maxWidth]. */
    fun fitPixel(text: String, maxWidth: Int, maxPixel: Int): Int {
        val w = PixelFont.measure(text).coerceAtLeast(1)
        return (maxWidth / w).coerceIn(1, maxPixel.coerceAtLeast(1))
    }

    /** Font pixel sizes in art px: greeting cap height ~4 art px, Play Now ~5.5. */
    private const val GREETING_SIZE = 0.6f
    private const val PLAY_NOW_SIZE = 0.8f
    private const val SHADOW = 0.7f
}
