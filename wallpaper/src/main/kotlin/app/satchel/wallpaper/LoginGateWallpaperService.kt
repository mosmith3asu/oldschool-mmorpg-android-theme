package app.satchel.wallpaper

import android.app.WallpaperManager
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.util.Log
import android.view.SurfaceHolder

/**
 * Phase 0 lock-screen spike (ADR 0003): a live wallpaper with flickering torches and a
 * "Play Now" plaque. It logs which surface it's on (`adb logcat -s LoginGate`) and prints
 * it on screen so the spike in docs/spikes/lock-screen.md can be run on a real phone.
 */
class LoginGateWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = LoginGateEngine()

    private inner class LoginGateEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private val drawRunnable = Runnable { drawFrame() }
        private val pixelPaint = Paint().apply { isFilterBitmap = false }
        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(0xF8, 0xE8, 0xC0)
            textAlign = Paint.Align.CENTER
        }
        private val debugPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(0xB0, 0xFF, 0xFF, 0xFF) }
        private var scene: LoginGateScene? = null
        private var bitmap: Bitmap? = null
        private var scale = 1
        private var visible = false
        private var lastLoggedSurface: String? = null

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            scale = (width / TARGET_LOGICAL_WIDTH).coerceAtLeast(1)
            val w = (width + scale - 1) / scale
            val h = (height + scale - 1) / scale
            scene = LoginGateScene(w, h)
            bitmap?.recycle()
            bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            textPaint.textSize = (LoginGateScene.PLAQUE_H - 3) * scale.toFloat()
            debugPaint.textSize = 4f * scale
            drawFrame()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            if (visible) drawFrame() else handler.removeCallbacks(drawRunnable)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            handler.removeCallbacks(drawRunnable)
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            handler.removeCallbacks(drawRunnable)
            bitmap?.recycle()
            bitmap = null
            super.onDestroy()
        }

        private fun drawFrame() {
            handler.removeCallbacks(drawRunnable)
            val scene = scene
            val bitmap = bitmap
            if (scene == null || bitmap == null) return
            scene.step()
            scene.render()
            bitmap.setPixels(scene.pixels, 0, scene.width, 0, 0, scene.width, scene.height)
            val canvas = surfaceHolder.lockCanvas() ?: return
            try {
                canvas.drawBitmap(bitmap, null, Rect(0, 0, scene.width * scale, scene.height * scale), pixelPaint)
                val plaqueCenterY = (scene.plaqueTop + LoginGateScene.PLAQUE_H / 2f) * scale
                val textY = plaqueCenterY - (textPaint.descent() + textPaint.ascent()) / 2
                canvas.drawText(getString(R.string.plaque_label), canvas.width / 2f, textY, textPaint)
                val surface = describeSurface()
                canvas.drawText(surface, 4f * scale, 8f * scale, debugPaint)
                if (surface != lastLoggedSurface) {
                    Log.i(TAG, "surface=$surface size=${canvas.width}x${canvas.height} scale=$scale")
                    lastLoggedSurface = surface
                }
            } finally {
                surfaceHolder.unlockCanvasAndPost(canvas)
            }
            if (visible) handler.postDelayed(drawRunnable, FRAME_MILLIS)
        }

        private fun describeSurface(): String {
            val where = when {
                isPreview -> "preview"
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> describeFlags(wallpaperFlags)
                else -> "unknown (API ${Build.VERSION.SDK_INT} < 34)"
            }
            return "spike · $where"
        }
    }

    private companion object {
        const val TAG = "LoginGate"
        const val TARGET_LOGICAL_WIDTH = 108
        const val FRAME_MILLIS = 66L // ~15 fps

        fun describeFlags(flags: Int): String {
            val home = flags and WallpaperManager.FLAG_SYSTEM != 0
            val lock = flags and WallpaperManager.FLAG_LOCK != 0
            return when {
                home && lock -> "home+lock"
                lock -> "lock"
                home -> "home"
                else -> "flags=$flags"
            }
        }
    }
}
