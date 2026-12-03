package app.satchel.wallpaper.scene

import kotlin.math.roundToInt

/** A copy of a [TextRun] drawn [offset] device px down and right, behind the text. */
data class TextShadow(val color: Int, val offset: Int)

/**
 * One line of pixel-font text placed in device pixels. [pixel] is the size of one font pixel.
 * [shadows] go nearest first and are drawn farthest first, like the prototype's text shadows.
 * When [pixelFont] is false the text has characters [PixelFont] can't draw (another script,
 * accents), so the renderer draws it in the system font instead, centred on the same spot,
 * with the same cap height and no wider than [maxWidth].
 */
data class TextRun(
    val text: String,
    val left: Int,
    val top: Int,
    val pixel: Int,
    val color: Int,
    val shadows: List<TextShadow>,
    val pixelFont: Boolean = true,
    val maxWidth: Int = Int.MAX_VALUE
) {
    /** Horizontal centre in device px. */
    val centreX: Int get() = left + PixelFont.measure(text) * pixel / 2
}

/**
 * The gate's words, already localised by the caller. [swipeUp] shows under Play Now on phones
 * without an in-display sensor; [wordmark] is our own gold title above the panel. Blank skips.
 */
data class GateWords(val greeting: String, val playNow: String, val swipeUp: String = "", val wordmark: String = "")

/**
 * Places the gate's text for a scene drawn at [scale] device pixels per art pixel. Text is
 * drawn at device resolution (not into the art buffer) so it can use fractional art-pixel sizes
 * and stay sharp, while still being made of square pixels.
 */
object GateText {
    fun runs(layout: GateLayout, scale: Int, words: GateWords, palette: GatePalette): List<TextRun> {
        val panelWidth = (GateLayout.PANEL_W - 2 * GateLayout.TEXT_INSET) * scale
        val panelShadow = listOf(TextShadow(palette.ink, offset(scale, SHADOW)))
        val centreX = layout.sensorArtX * scale
        fun line(text: String, top: Float, size: Float, color: Int): TextRun? {
            val clean = text.trim()
            if (clean.isEmpty()) return null
            val pixel = fitPixel(clean, panelWidth, (scale * size).roundToInt())
            return TextRun(
                text = clean,
                left = centreX - PixelFont.measure(clean) * pixel / 2,
                top = (top * scale).roundToInt(),
                pixel = pixel,
                color = color,
                shadows = panelShadow,
                pixelFont = PixelFont.canDraw(clean),
                maxWidth = panelWidth
            )
        }
        return listOfNotNull(
            wordmark(layout, scale, words.wordmark, palette),
            line(words.greeting, layout.greetingTop, GREETING_SIZE, palette.gold[3]),
            line(words.playNow, layout.playNowTop, PLAY_NOW_SIZE, palette.bone[4]),
            line(words.swipeUp, layout.swipeUpTop, GREETING_SIZE, palette.gold[3])
        )
    }

    /** Our own gold wordmark, centred on the screen at [GateLayout.wordmarkCenterY]. */
    private fun wordmark(layout: GateLayout, scale: Int, text: String, palette: GatePalette): TextRun? {
        val clean = text.trim()
        if (clean.isEmpty()) return null
        val maxWidth = (layout.width - 2 * GateLayout.TEXT_INSET) * scale
        val pixel = fitPixel(clean, maxWidth, (scale * WORDMARK_HEIGHT / PixelFont.CAP_HEIGHT).roundToInt())
        return TextRun(
            text = clean,
            left = layout.width * scale / 2 - PixelFont.measure(clean) * pixel / 2,
            top = layout.wordmarkCenterY * scale - PixelFont.CAP_HEIGHT * pixel / 2,
            pixel = pixel,
            color = palette.gold[3],
            shadows = listOf(
                TextShadow(palette.gold[0], offset(scale, WORDMARK_SHADOW)),
                TextShadow(palette.ink, offset(scale, 2 * WORDMARK_SHADOW))
            ),
            pixelFont = PixelFont.canDraw(clean),
            maxWidth = maxWidth
        )
    }

    /** Largest whole font-pixel size up to [maxPixel] at which [text] fits in [maxWidth]. */
    fun fitPixel(text: String, maxWidth: Int, maxPixel: Int): Int {
        val w = PixelFont.measure(text).coerceAtLeast(1)
        return (maxWidth / w).coerceIn(1, maxPixel.coerceAtLeast(1))
    }

    private fun offset(scale: Int, artPx: Float) = (scale * artPx).roundToInt().coerceAtLeast(1)

    /** Font pixel sizes in art px: greeting cap height ~4 art px, Play Now ~5.5. */
    private const val GREETING_SIZE = 0.6f
    private const val PLAY_NOW_SIZE = 0.8f
    private const val SHADOW = 0.7f

    /**
     * The wordmark's cap height in art px, and its shadow step. The prototype sets it at a
     * 15 art px font size, which draws capitals about 11 art px tall.
     */
    const val WORDMARK_HEIGHT = 11f
    private const val WORDMARK_SHADOW = 0.8f
}
