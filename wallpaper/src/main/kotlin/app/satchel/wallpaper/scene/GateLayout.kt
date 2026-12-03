package app.satchel.wallpaper.scene

import kotlin.math.roundToInt

/**
 * Where everything in the portrait gate sits, in art pixels, for a scene of [width] x [height].
 * Fractions come from the design (x = fraction of width, y = fraction of height); the login
 * panel follows the fingerprint sensor at ([sensorX], [sensorY]) so the framed Play Now box
 * is centred on it.
 */
class GateLayout(val width: Int, val height: Int, sensorX: Float, sensorY: Float) {
    private fun x(f: Float) = (width * f).roundToInt()

    private fun y(f: Float) = (height * f).roundToInt()

    /** Nothing important above this: the system clock and notifications draw here. */
    val safeZoneBottom = y(0.28f)

    val titleTop = y(0.29f)
    val titleBottom = y(0.35f)
    val titleLeft = x(0.10f)
    val titleRight = x(0.90f)

    val leftColumn = x(0.10f) until x(0.30f)
    val rightColumn = x(0.70f) until x(0.90f)
    val capitalTop = y(0.36f)
    val capitalBottom = y(0.40f)
    val baseTop = y(0.82f)
    val floor = y(0.86f)

    val archLeft = x(0.30f)
    val archRight = x(0.70f)
    val archApex = y(0.37f)
    val archSpring = y(0.47f)

    val leftBowlX = x(0.12f)
    val rightBowlX = x(0.88f)
    val bowlTop = y(0.60f)
    val flameTop = y(0.47f)

    val panelWidth = x(0.84f)
    val panelHeight = y(0.20f)
    val boxWidth = x(0.56f)
    val boxHeight = y(0.075f)

    /** Centre of the Play Now box: the sensor, kept so the whole panel stays on screen. */
    val boxCenterX: Int = x(sensorX.coerceIn(MIN_X, MAX_X))
        .coerceIn(panelWidth / 2, width - (panelWidth + 1) / 2)
    val boxCenterY: Int = y(sensorY.coerceIn(MIN_Y, MAX_Y))
        .coerceIn((panelHeight * BOX_AT).roundToInt(), height - (panelHeight * (1 - BOX_AT)).roundToInt())

    val panelTop = boxCenterY - (panelHeight * BOX_AT).roundToInt()
    val panelLeft = boxCenterX - panelWidth / 2
    val panelRight = panelLeft + panelWidth
    val panelBottom = panelTop + panelHeight
    val greetingY = panelTop + (panelHeight * GREETING_AT).roundToInt()

    val boxLeft = boxCenterX - boxWidth / 2
    val boxTop = boxCenterY - boxHeight / 2
    val boxRight = boxLeft + boxWidth
    val boxBottom = boxTop + boxHeight

    companion object {
        /** Vertical position of the Play Now box and greeting inside the panel. */
        const val BOX_AT = 0.66f
        const val GREETING_AT = 0.24f

        /** Calibration limits (fractions of the screen) so the panel never leaves the art. */
        const val MIN_X = 0.2f
        const val MAX_X = 0.8f
        const val MIN_Y = 0.45f
        const val MAX_Y = 0.97f
    }
}
