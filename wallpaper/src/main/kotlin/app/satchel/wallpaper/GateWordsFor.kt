package app.satchel.wallpaper

import android.content.Context
import android.provider.Settings
import app.satchel.wallpaper.scene.GateSettings
import app.satchel.wallpaper.scene.GateWords
import app.satchel.wallpaper.scene.SensorPreset

/**
 * The gate's text for [settings]: the user's gate title (or the default greeting), Play Now, our
 * wordmark, and "Swipe up to play" on phones whose sensor isn't under the screen.
 */
fun gateWords(context: Context, settings: GateSettings): GateWords = GateWords(
    greeting = settings.title.ifBlank { context.getString(R.string.gate_default_title) },
    playNow = context.getString(R.string.plaque_label),
    swipeUp = if (SensorPreset.byId(settings.presetId).sensorY == null) {
        context.getString(R.string.gate_swipe_up)
    } else {
        ""
    },
    wordmark = context.getString(R.string.gate_wordmark)
)

/** True when the user turned animations off (Settings → Accessibility → Remove animations). */
fun animationsRemoved(context: Context): Boolean =
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
