package app.satchel.wallpaper

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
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
    private val dest = Rect()
    private var scene: GateScene? = null
    private var bitmap: Bitmap? = null
    private var runs: List<TextRun> = emptyList()
    private var settings = GateSettings()
    private var words = GateWords("", "", "")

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
        if (current != null && current.width == w && current.height == h && newScale == scale) return
        scale = newScale
        scene = GateScene(w, h, palette, seed, settings.sensorX, settings.sensorY)
        bitmap?.recycle()
        bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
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
        val out = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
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
        val p = run.pixel
        val shadow = (p / 2).coerceAtLeast(1)
        textPaint.color = run.shadow
        PixelFont.forEachPixel(run.text) { x, y -> plot(canvas, run, x, y, shadow) }
        textPaint.color = run.color
        PixelFont.forEachPixel(run.text) { x, y -> plot(canvas, run, x, y, 0) }
    }

    private fun plot(canvas: Canvas, run: TextRun, x: Int, y: Int, offset: Int) {
        val left = (run.left + x * run.pixel + offset).toFloat()
        val top = (run.top + y * run.pixel + offset).toFloat()
        canvas.drawRect(left, top, left + run.pixel, top + run.pixel, textPaint)
    }
}
