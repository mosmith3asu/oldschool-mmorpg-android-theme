package app.satchel.wallpaper

import android.content.Context
import android.provider.Settings
import app.satchel.wallpaper.scene.GateSettings
import app.satchel.wallpaper.scene.GateWords
import app.satchel.wallpaper.scene.SensorPreset

/** The gate's text for [settings], from string resources. */
fun gateWords(context: Context, settings: GateSettings): GateWords = GateWords(
    title = settings.title.ifBlank { context.getString(R.string.gate_default_title) },
    greeting = context.getString(
        if (SensorPreset.byId(settings.presetId) == SensorPreset.NO_IN_DISPLAY) {
            R.string.gate_greeting_no_sensor
        } else {
            R.string.gate_greeting
        }
    ),
    playNow = context.getString(R.string.plaque_label)
)

/** True when the user turned animations off (Settings → Accessibility → Remove animations). */
fun animationsRemoved(context: Context): Boolean =
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
