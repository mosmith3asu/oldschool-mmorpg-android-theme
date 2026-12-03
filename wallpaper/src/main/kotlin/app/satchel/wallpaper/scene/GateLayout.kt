package app.satchel.wallpaper.scene

import kotlin.math.roundToInt

/**
 * Where everything in the portrait gate sits, in art pixels, for a scene [width] x [height].
 * The geometry is the design's (DESIGN.md §3.5, `GATE` in design/wireframes/prototype/gate.js):
 * x in art px on a canvas [GateScene.ART_WIDTH] wide, y as a fraction of screen height. The
 * login panel is fixed-size art that follows the fingerprint sensor at ([sensorX], [sensorY])
 * (fractions of the screen), so the system fingerprint icon lands in the Play Now box, under
 * the words, where the reference screen shows its second yellow line.
 */
class GateLayout(val width: Int, val height: Int, sensorX: Float, sensorY: Float) {
    private fun x(artX: Int) = (artX * width / GateScene.ART_WIDTH.toFloat()).roundToInt()

    private fun y(f: Float) = (height * f).roundToInt()

    /** Nothing important above this: the system clock and notifications draw here. */
    val safeZoneBottom = y(0.28f)
    val floor = y(0.86f)

    val leftColumn = x(20) until x(40)
    val rightColumn = x(80) until x(100)
    val plinthTop = y(0.80f)

    val archLeft = x(44)
    val archRight = x(76)
    val archSpring = y(0.47f)

    val leftBowlX = x(10)
    val rightBowlX = x(110)
    val bowlTop = y(0.60f)

    /**
     * The sensor in art px, kept where the whole panel stays on screen and below the clock. On
     * a scene narrower than the panel, the panel is centred.
     */
    val sensorArtX: Int = if (width < PANEL_W) {
        width / 2
    } else {
        (width * sensorX.coerceIn(MIN_X, MAX_X)).roundToInt()
            .coerceIn(PANEL_ANCHOR_X, width - (PANEL_W - PANEL_ANCHOR_X))
    }
    val sensorArtY: Int = (height * sensorY.coerceIn(MIN_Y, MAX_Y)).roundToInt()
        .coerceIn(safeZoneBottom + PANEL_ANCHOR_Y, height - (PANEL_H - PANEL_ANCHOR_Y))

    val panelLeft = sensorArtX - PANEL_ANCHOR_X
    val panelTop = sensorArtY - PANEL_ANCHOR_Y
    val panelRight = panelLeft + PANEL_W
    val panelBottom = panelTop + PANEL_H

    val boxLeft = panelLeft + BOX_X
    val boxTop = panelTop + BOX_Y
    val boxRight = boxLeft + BOX_W
    val boxBottom = boxTop + BOX_H

    /** Tops of the panel's text lines, in art px (may be fractional). */
    val greetingTop = panelTop + GREETING_TOP
    val playNowTop = panelTop + PLAY_NOW_TOP

    /** "Swipe up to play", shown where the fingerprint icon would be on phones without one. */
    val swipeUpTop = panelTop + SWIPE_UP_TOP

    /** Centre line of the gold wordmark, below the clock and notifications. */
    val wordmarkCenterY = y(WORDMARK_Y)

    companion object {
        /** The login panel in art px; (anchor x, anchor y) is where the sensor sits inside it. */
        const val PANEL_W = 104
        const val PANEL_H = 60
        const val PANEL_ANCHOR_X = 52
        const val PANEL_ANCHOR_Y = 38
        const val BOX_X = 16
        const val BOX_Y = 17
        const val BOX_W = 72
        const val BOX_H = 31
        const val GREETING_TOP = 7f
        const val PLAY_NOW_TOP = 20f
        const val SWIPE_UP_TOP = 33f
        const val TEXT_INSET = 4

        /** The wordmark's centre as a fraction of the screen height (`GATE.wordmark`). */
        const val WORDMARK_Y = 0.32f

        /** Calibration limits (fractions of the screen) so the panel never leaves the art. */
        const val MIN_X = 0.2f
        const val MAX_X = 0.8f
        const val MIN_Y = 0.45f
        const val MAX_Y = 0.97f
    }
}
