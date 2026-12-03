package app.satchel.wallpaper

import android.app.Activity
import android.app.WallpaperManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager
import app.satchel.wallpaper.scene.GateSettings
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Ways to put the gate on the lock screen (ADR 0003): the live wallpaper, or a still image. */
object LockScreenWallpaper {
    private fun component(context: Context) = ComponentName(context, LoginGateWallpaperService::class.java)

    /**
     * Opens the system's live-wallpaper preview for the gate, where the user picks home, lock
     * or both. Falls back to the generic live-wallpaper list on OEMs without the direct screen.
     */
    @Suppress("SwallowedException")
    fun openLivePicker(activity: Activity) {
        val direct = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)
            .putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component(activity))
        try {
            activity.startActivity(direct)
        } catch (e: ActivityNotFoundException) {
            activity.startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER))
        }
    }

    /** True if the animated gate is the current wallpaper (lock screen on API 34+, else home). */
    fun isLiveGateActive(context: Context): Boolean {
        val manager = WallpaperManager.getInstance(context)
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            manager.getWallpaperInfo(WallpaperManager.FLAG_LOCK) ?: manager.wallpaperInfo
        } else {
            manager.wallpaperInfo
        }
        return info?.component == component(context)
    }

    /**
     * The fallback for phones that can't show a live wallpaper on the lock screen: renders one
     * still frame of the same scene at the screen's full size and sets it as the lock-screen
     * image only (`FLAG_LOCK`). Returns false if the system refused.
     */
    suspend fun applyStill(context: Context, settings: GateSettings): Boolean {
        val (width, height) = screenSize(context)
        val bitmap = withContext(Dispatchers.Default) {
            GateRenderer(tokenGatePalette()).run {
                update(settings, gateWords(context, settings))
                renderStill(width, height).also { release() }
            }
        }
        return withContext(Dispatchers.IO) {
            try {
                WallpaperManager.getInstance(context).setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK) != 0
            } catch (e: IOException) {
                android.util.Log.w("LoginGate", "Could not set the lock-screen image", e)
                false
            } finally {
                bitmap.recycle()
            }
        }
    }

    /** The full display size in pixels, portrait, including system bar areas. */
    private fun screenSize(context: Context): Pair<Int, Int> {
        val windows = context.getSystemService(WindowManager::class.java)
        val (w, h) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windows.maximumWindowMetrics.bounds
            bounds.width() to bounds.height()
        } else {
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            windows.defaultDisplay.getRealMetrics(metrics)
            metrics.widthPixels to metrics.heightPixels
        }
        return minOf(w, h) to maxOf(w, h)
    }
}
