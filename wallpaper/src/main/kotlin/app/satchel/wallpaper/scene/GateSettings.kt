package app.satchel.wallpaper.scene

/** How the gate's flames move. Off and reduced motion draw one still frame. */
enum class FlameMode { ON, LOW_POWER, OFF }

/**
 * The user's login-gate setup. ([sensorX], [sensorY]) is where the Play Now box is centred,
 * as fractions of the screen: the in-display fingerprint icon's position after calibration.
 * An empty [title] means "use the default title".
 */
data class GateSettings(
    val sensorX: Float = GateScene.DEFAULT_SENSOR_X,
    val sensorY: Float = GateScene.DEFAULT_SENSOR_Y,
    val presetId: String = SensorPreset.DEFAULT.id,
    val flames: FlameMode = FlameMode.ON,
    val title: String = ""
) {
    /** Same settings with the sensor kept inside the range the gate can draw. */
    fun clamped(): GateSettings = copy(
        sensorX = sensorX.coerceIn(GateLayout.MIN_X, GateLayout.MAX_X),
        sensorY = sensorY.coerceIn(GateLayout.MIN_Y, GateLayout.MAX_Y),
        title = title.take(MAX_TITLE)
    )

    companion object {
        const val MAX_TITLE = 28
    }
}

/**
 * Starting points for the calibration. Android has no public API for the fingerprint
 * sensor's position, so these are broad groups; the user fine-tunes by dragging.
 * Device-specific presets get added from the lock-screen spike results (docs/spikes).
 * [sensorY] is null for phones whose sensor isn't under the screen: the panel then
 * just sits at a pleasant default height as decoration.
 */
enum class SensorPreset(val id: String, val sensorY: Float?) {
    IN_DISPLAY_LOW("udfps_low", 0.875f),
    IN_DISPLAY_HIGH("udfps_mid", 0.80f),
    NO_IN_DISPLAY("side", null);

    /** Where the panel goes when this preset is picked (fraction of screen height). */
    val panelY: Float get() = sensorY ?: DECORATIVE_Y

    companion object {
        val DEFAULT = IN_DISPLAY_LOW
        const val DECORATIVE_Y = 0.78f

        fun byId(id: String?): SensorPreset = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}
