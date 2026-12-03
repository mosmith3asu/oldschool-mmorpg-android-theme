package app.satchel.wallpaper

import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.util.Log
import android.view.SurfaceHolder
import app.satchel.core.designsystem.SatchelMotion
import app.satchel.wallpaper.scene.FlameMode
import app.satchel.wallpaper.scene.GateSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * The login gate as a live wallpaper (ADR 0003, ADR 0010): torch-lit stone gate, procedural
 * flames, and a Play Now panel centred on the calibrated fingerprint position. It never touches
 * the keyguard; the system draws the clock, notifications and fingerprint icon on top.
 *
 * Battery: the scene is ~120 px wide, drawn at 12 fps (8 in low power), and nothing runs while
 * the wallpaper isn't visible. With flames off or system animations removed it draws one frame.
 */
class LoginGateWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = LoginGateEngine()

    private inner class LoginGateEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private val drawRunnable = Runnable { drawFrame(advance = true) }
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        private val renderer = GateRenderer(tokenGatePalette())
        private val debuggable = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        private val debugPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(0xB0, 0xFF, 0xFF, 0xFF) }
        private var settings = GateSettings()
        private var visible = false
        private var animationsOff = false
        private var lastLoggedSurface: String? = null

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            renderer.update(settings, gateWords(this@LoginGateWallpaperService, settings))
            scope.launch {
                GateSettingsStore(applicationContext).settings.distinctUntilChanged().collect {
                    settings = it
                    renderer.update(it, gateWords(this@LoginGateWallpaperService, it))
                    drawFrame(advance = false)
                }
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            renderer.resize(width, height)
            debugPaint.textSize = 4f * renderer.scale
            drawFrame(advance = false)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            if (visible) animationsOff = animationsRemoved(this@LoginGateWallpaperService)
            if (visible) drawFrame(advance = false) else handler.removeCallbacks(drawRunnable)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            handler.removeCallbacks(drawRunnable)
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            handler.removeCallbacks(drawRunnable)
            scope.cancel()
            renderer.release()
            super.onDestroy()
        }

        /** Tells the system the gate is dark, so the lock-screen clock stays light. */
        override fun onComputeColors(): WallpaperColors =
            WallpaperColors(Color.valueOf(DARK_STONE), Color.valueOf(EMBER), Color.valueOf(PASSAGE))

        private fun frameMillis(): Long? = when {
            animationsOff -> null
            settings.flames == FlameMode.OFF -> null
            settings.flames == FlameMode.LOW_POWER -> MILLIS_PER_SECOND / SatchelMotion.FLAMES_FPS_LOW_POWER
            else -> MILLIS_PER_SECOND / SatchelMotion.FLAMES_FPS_NORMAL
        }

        private fun drawFrame(advance: Boolean) {
            handler.removeCallbacks(drawRunnable)
            if (advance) renderer.step()
            val holder = surfaceHolder
            val canvas = try {
                holder.lockCanvas()
            } catch (e: IllegalStateException) {
                Log.w(TAG, "Surface not ready", e)
                null
            } ?: return
            try {
                renderer.draw(canvas)
                if (debuggable) drawDebugSurface(canvas)
            } finally {
                holder.unlockCanvasAndPost(canvas)
            }
            val delay = frameMillis()
            if (visible && delay != null) handler.postDelayed(drawRunnable, delay)
        }

        /** Debug builds only: which surface the engine is on, for the lock-screen spike. */
        private fun drawDebugSurface(canvas: android.graphics.Canvas) {
            val surface = describeSurface()
            canvas.drawText(surface, 4f * renderer.scale, 8f * renderer.scale, debugPaint)
            if (surface != lastLoggedSurface) {
                Log.i(TAG, "surface=$surface size=${canvas.width}x${canvas.height} scale=${renderer.scale}")
                lastLoggedSurface = surface
            }
        }

        private fun describeSurface(): String = when {
            isPreview -> "preview"
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> describeFlags(wallpaperFlags)
            else -> "unknown (API ${Build.VERSION.SDK_INT} < 34)"
        }
    }

    private companion object {
        const val TAG = "LoginGate"
        const val MILLIS_PER_SECOND = 1000L
        const val DARK_STONE = 0xFF2B2620.toInt()
        const val EMBER = 0xFFD2520E.toInt()
        const val PASSAGE = 0xFF79808A.toInt()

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
