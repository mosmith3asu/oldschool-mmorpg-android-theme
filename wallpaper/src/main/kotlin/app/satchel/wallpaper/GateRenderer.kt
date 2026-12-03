package app.satchel.wallpaper

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.core.graphics.createBitmap
import app.satchel.wallpaper.scene.GatePalette
import app.satchel.wallpaper.scene.GateScene
import app.satchel.wallpaper.scene.GateSettings
import app.satchel.wallpaper.scene.GateText
import app.satchel.wallpaper.scene.GateWords
import app.satchel.wallpaper.scene.PixelFont
import app.satchel.wallpaper.scene.TextRun

/**
 * Draws the gate onto an Android [Canvas]: the low-res [GateScene] scaled up with hard pixels,
 * then the pixel-font text at device resolution. The live wallpaper, the still lock-screen image
 * and the calibration preview all use this, so they always match.
 */
class GateRenderer(private val palette: GatePalette, private val seed: Int = GateScene.DEFAULT_SEED) {
    private val pixelPaint = Paint().apply { isFilterBitmap = false }
    private val textPaint = Paint()
    private val systemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    private val bounds = Rect()
    private val dest = Rect()
    private var scene: GateScene? = null
    private var bitmap: Bitmap? = null
    private var runs: List<TextRun> = emptyList()
    private var settings = GateSettings()
    private var words = GateWords("", "")

    /** Device pixels per art pixel for the current size. */
    var scale = 1
        private set

    val layout get() = scene?.layout

    /** Prepares buffers for a [widthPx] x [heightPx] surface. Cheap if the size is unchanged. */
    fun resize(widthPx: Int, heightPx: Int) {
        if (widthPx <= 0 || heightPx <= 0) return
        val newScale = (widthPx / GateScene.ART_WIDTH).coerceAtLeast(1)
        val w = (widthPx + newScale - 1) / newScale
        val h = maxOf((heightPx + newScale - 1) / newScale, w)
        val current = scene
        val sameSize = current?.width == w && current.height == h
        if (sameSize && newScale == scale) return
        scale = newScale
        scene = GateScene(w, h, palette, seed, settings.sensorX, settings.sensorY)
        bitmap?.recycle()
        bitmap = createBitmap(w, h)
        dest.set(0, 0, w * scale, h * scale)
        relayoutText()
    }

    fun update(settings: GateSettings, words: GateWords) {
        val moved = settings.sensorX != this.settings.sensorX || settings.sensorY != this.settings.sensorY
        this.settings = settings
        this.words = words
        if (moved) scene?.moveSensor(settings.sensorX, settings.sensorY)
        relayoutText()
    }

    /** Advances the animation one frame. */
    fun step() {
        scene?.step()
    }

    fun draw(canvas: Canvas) {
        val scene = scene ?: return
        val bitmap = bitmap ?: return
        scene.render()
        bitmap.setPixels(scene.pixels, 0, scene.width, 0, 0, scene.width, scene.height)
        canvas.drawBitmap(bitmap, null, dest, pixelPaint)
        runs.forEach { drawText(canvas, it) }
    }

    /** Renders one still frame into a new bitmap of exactly [widthPx] x [heightPx]. */
    fun renderStill(widthPx: Int, heightPx: Int): Bitmap {
        resize(widthPx, heightPx)
        val out = createBitmap(widthPx, heightPx)
        draw(Canvas(out))
        return out
    }

    fun release() {
        bitmap?.recycle()
        bitmap = null
        scene = null
    }

    private fun relayoutText() {
        val layout = scene?.layout ?: return
        runs = GateText.runs(layout, scale, words, palette)
    }

    private fun drawText(canvas: Canvas, run: TextRun) {
        if (!run.pixelFont) return drawSystemText(canvas, run)
        for (shadow in run.shadows.asReversed()) {
            textPaint.color = shadow.color
            PixelFont.forEachPixel(run.text) { x, y -> plot(canvas, run, x, y, shadow.offset) }
        }
        textPaint.color = run.color
        PixelFont.forEachPixel(run.text) { x, y -> plot(canvas, run, x, y, 0) }
    }

    /**
     * Text the pixel font can't draw (another script, accents) in the system font, so it
     * reads correctly instead of as '?' (a11y audit A14). Same centre, cap height and shadows.
     */
    private fun drawSystemText(canvas: Canvas, run: TextRun) {
        val capHeight = (PixelFont.CAP_HEIGHT * run.pixel).toFloat()
        systemPaint.textSize = capHeight
        systemPaint.getTextBounds(CAP_SAMPLE, 0, 1, bounds)
        if (bounds.height() > 0) systemPaint.textSize = capHeight * capHeight / bounds.height()
        val width = systemPaint.measureText(run.text)
        if (width > run.maxWidth) systemPaint.textSize *= run.maxWidth / width
        val x = run.centreX.toFloat()
        val baseline = run.top + capHeight
        for (shadow in run.shadows.asReversed()) {
            systemPaint.color = shadow.color
            canvas.drawText(run.text, x + shadow.offset, baseline + shadow.offset, systemPaint)
        }
        systemPaint.color = run.color
        canvas.drawText(run.text, x, baseline, systemPaint)
    }

    private fun plot(canvas: Canvas, run: TextRun, x: Int, y: Int, offset: Int) {
        val left = (run.left + x * run.pixel + offset).toFloat()
        val top = (run.top + y * run.pixel + offset).toFloat()
        canvas.drawRect(left, top, left + run.pixel, top + run.pixel, textPaint)
    }

    private companion object {
        const val CAP_SAMPLE = "H"
    }
}
