package app.satchel.wallpaper.scene

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * The login gate, drawn into a small ARGB buffer ([pixels], [width] x [height] art pixels) that
 * callers upscale with nearest-neighbour filtering. Pure Kotlin so it can be unit tested and so
 * the live wallpaper, the still lock-screen image and the calibration preview draw the same art.
 *
 * A port of the design prototype's scene (design/wireframes/prototype/gate.js and the plaque in
 * sprites.js): a grey brick hall, two fluted columns framing an arched passage that opens onto
 * misty light, two iron braziers on twisted stands, and the slate login panel with its framed
 * Play Now box and socket ring. The static layers are painted twice, in the normal and the
 * fire-lit palette; each frame dithers between them near the braziers (flickering torchlight),
 * then adds the flames, bowls and sparks. Text is not drawn here; [layout] says where it goes.
 */
@Suppress("TooManyFunctions") // One small painter per layer keeps the scene readable.
class GateScene(
    val width: Int,
    val height: Int,
    private val palette: GatePalette,
    seed: Int = DEFAULT_SEED,
    sensorX: Float = DEFAULT_SENSOR_X,
    sensorY: Float = DEFAULT_SENSOR_Y
) {
    val pixels = IntArray(width * height)
    var layout = GateLayout(width, height, sensorX, sensorY)
        private set

    private val artSeed = seed
    private val random = Random(seed)
    private val base = IntArray(width * height)
    private val lit = IntArray(width * height)
    private val glowLeft = FloatArray(width * height)
    private val glowRight = FloatArray(width * height)
    private val litPalette = palette.lit()
    private val leftFlame = FlameField(FIRE_W, FIRE_H, random)
    private val rightFlame = FlameField(FIRE_W, FIRE_H, random)
    private val leftEmbers = Embers(random)
    private val rightEmbers = Embers(random)
    private var flickerLeft = 1f
    private var flickerRight = 1f
    private val flameColors = intArrayOf(
        palette.red[0],
        palette.red[1],
        palette.ember[0],
        palette.ember[1],
        palette.ember[2],
        palette.ember[3],
        palette.ember[4],
        palette.bone[4]
    )

    init {
        require(width >= MIN_WIDTH && height >= width) {
            "Gate scene needs a portrait size at least $MIN_WIDTH px wide"
        }
        paintBackground()
        paintGlowMasks()
        repeat(WARM_UP_STEPS) { step() }
        render()
    }

    /** Moves the login panel so its socket ring sits on the sensor (fractions of the screen). */
    fun moveSensor(sensorX: Float, sensorY: Float) {
        layout = GateLayout(width, height, sensorX, sensorY)
        paintBackground()
        render()
    }

    /** Advances the flames, sparks and torchlight by one frame. */
    fun step() {
        leftFlame.step()
        rightFlame.step()
        val top = layout.bowlTop - FIRE_H / 2
        leftEmbers.step(layout.leftBowlX, top, FIRE_W / 3)
        rightEmbers.step(layout.rightBowlX, top, FIRE_W / 3)
        flickerLeft = flicker(leftFlame, flickerLeft)
        flickerRight = flicker(rightFlame, flickerRight)
    }

    /** Composites the current frame into [pixels]. */
    fun render() {
        for (y in 0 until height) {
            val row = y * width
            for (x in 0 until width) {
                val i = row + x
                val light = glowLeft[i] * flickerLeft + glowRight[i] * flickerRight
                pixels[i] = if (light * BAYER_LEVELS > BAYER[(y and 3) * 4 + (x and 3)] + HALF) lit[i] else base[i]
            }
        }
        drawFlame(leftFlame, layout.leftBowlX)
        drawFlame(rightFlame, layout.rightBowlX)
        drawBowl(layout.leftBowlX)
        drawBowl(layout.rightBowlX)
        drawEmbers(leftEmbers)
        drawEmbers(rightEmbers)
    }

    private fun flicker(flame: FlameField, previous: Float): Float {
        val full = flame.width * flame.height * FlameField.MAX_HEAT * FULL_FLAME_SHARE
        val target = (FLICKER_MIN + (1 - FLICKER_MIN) * (flame.totalHeat() / full)).coerceIn(FLICKER_MIN, 1f)
        return previous + (target - previous) * FLICKER_EASE
    }

    // ---- static layers ----

    private fun paintBackground() {
        Painter(base, palette, Random(artSeed)).paintAll()
        Painter(lit, litPalette, Random(artSeed)).paintAll()
    }

    private fun paintGlowMasks() {
        val radius = width * GLOW_RADIUS
        val cy = layout.bowlTop - FIRE_H / 3
        for (y in 0 until height) {
            for (x in 0 until width) {
                glowLeft[y * width + x] = glow(x, y, layout.leftBowlX, cy, radius)
                glowRight[y * width + x] = glow(x, y, layout.rightBowlX, cy, radius)
            }
        }
    }

    private fun glow(x: Int, y: Int, cx: Int, cy: Int, radius: Float): Float {
        val d = hypot((x - cx).toFloat(), (y - cy) * GLOW_SQUASH) / radius
        return if (d >= 1f) 0f else (1f - d) * (1f - d) * GLOW_STRENGTH
    }

    private inner class Painter(val buf: IntArray, val p: GatePalette, val rng: Random) {
        private val l = layout
        private val mid = (l.archLeft + l.archRight) / 2f
        private val radius = (l.archRight - l.archLeft) / 2f

        fun paintAll() {
            paintWall()
            paintPassage()
            paintColumn(l.leftColumn, mirror = false)
            paintColumn(l.rightColumn, mirror = true)
            paintFloor()
            paintStand(l.leftBowlX)
            paintStand(l.rightBowlX)
            paintPanel()
        }

        fun set(x: Int, y: Int, c: Int) {
            if (x in 0 until width && y in 0 until height) buf[y * width + x] = c
        }

        fun fill(left: Int, top: Int, w: Int, h: Int, c: Int) {
            for (y in top.coerceAtLeast(0) until (top + h).coerceAtMost(height)) {
                buf.fill(c, y * width + left.coerceIn(0, width), y * width + (left + w).coerceIn(0, width))
            }
        }

        fun wall(level: Int) = p.wall[level.coerceIn(0, GatePalette.RAMP_SIZE - 1)]

        /** Ordered-dither [t] (0..1) across [tones]. */
        fun dither(x: Int, y: Int, t: Float, tones: IntArray): Int {
            val n = tones.size - 1
            val f = t.coerceIn(0f, ALMOST_ONE) * n
            val i = f.toInt()
            val up = if ((f - i) * BAYER_LEVELS > BAYER[(y and 3) * 4 + (x and 3)]) 1 else 0
            return tones[(i + up).coerceAtMost(n)]
        }

        fun paintWall() {
            fill(0, 0, width, height, wall(0))
            val fires = listOf(l.leftBowlX, l.rightBowlX).map { it to l.bowlTop - FIRE_WARMTH_ABOVE }
            var row = 0
            var y = 0
            while (y < l.floor) {
                var x = if (row % 2 == 1) -BRICK_W / 2 else 0
                while (x < width) {
                    paintBrick(x, y, fires)
                    x += BRICK_W
                }
                y += BRICK_H
                row++
            }
        }

        /** One wall brick; bricks near a brazier use the warm stone ramp. */
        private fun paintBrick(x: Int, y: Int, fires: List<Pair<Int, Int>>) {
            val cx = x + BRICK_W / 2f
            val cy = y + BRICK_H / 2f
            val heat = fires.minOf { (fx, fy) -> hypot(cx - fx, (cy - fy) * WARM_SQUASH) }
            val warm = heat < WARM_NEAR || (heat < WARM_FAR && rng.nextFloat() < HALF)
            val level = if (warm) {
                (
                    if (rng.nextFloat() <
                        HALF
                    ) {
                        2
                    } else {
                        1
                    }
                    )
            } else {
                BRICK_LEVELS[rng.nextInt(BRICK_LEVELS.size)]
            }
            val ramp = if (warm) p.warm else p.wall
            fill(x + 1, y + 1, BRICK_W - 1, BRICK_H - 1, ramp[level])
            fill(
                x + 1,
                y + 1,
                BRICK_W - 1,
                1,
                if (warm) {
                    p.warm[3]
                } else if (level == 1) {
                    wall(2)
                } else {
                    wall(3)
                }
            )
            fill(x + 1, y + BRICK_H - 1, BRICK_W - 1, 1, if (warm) p.warm[0] else wall(1))
            if (rng.nextFloat() < CHIP_CHANCE) set(x + 3 + rng.nextInt(CHIP_X), y + 3 + rng.nextInt(CHIP_Y), wall(0))
        }

        fun inArch(x: Int, y: Int, grow: Float): Boolean {
            val inSpan = x >= l.archLeft - grow && x <= l.archRight + grow && y <= l.floor
            return inSpan && (y >= l.archSpring || hypot(x - mid, (y - l.archSpring).toFloat()) <= radius + grow)
        }

        private val passageLeft = l.leftColumn.last + 1
        private val passageRight = l.rightColumn.first
        private val farTop = l.archSpring + (height * FAR_TOP).roundToInt()
        private val farBottom = l.floor - (height * FAR_BOTTOM).roundToInt()
        private val farLeft = mid - FAR_HALF
        private val farRight = mid + FAR_HALF

        fun paintPassage() {
            paintBackWall()
            val tones = intArrayOf(wall(0), wall(1), wall(2), wall(3), wall(4))
            for (y in 0 until l.floor) {
                for (x in passageLeft until passageRight) {
                    archPixel(x, y, tones)?.let { set(x, y, it) }
                }
            }
            paintPassageSeams()
        }

        /** Recessed back wall between the columns: smaller, darker courses. */
        private fun paintBackWall() {
            var row = 0
            var y = 0
            while (y < l.floor) {
                var x = passageLeft - if (row % 2 == 1) BACK_BRICK_W / 2 else 0
                val c = if (y.toFloat() / l.floor < HALF) wall(1) else wall(2)
                while (x < passageRight) {
                    val left = maxOf(passageLeft, x + 1)
                    fill(left, y + 1, minOf(BACK_BRICK_W - 1, passageRight - left), BACK_BRICK_H - 1, c)
                    x += BACK_BRICK_W
                }
                y += BACK_BRICK_H
                row++
            }
        }

        /** The round arch's voussoir ring, or misty light toward the far opening; null outside. */
        private fun archPixel(x: Int, y: Int, tones: IntArray): Int? = when {
            inArch(x, y, 0f) -> mistPixel(x, y, tones)
            inArch(x, y, RING) -> ringPixel(x, y)
            else -> null
        }

        private fun ringPixel(x: Int, y: Int): Int {
            val seg = ((atan2(y - l.archSpring.toFloat(), x - mid) + PI) * SEGMENTS).toInt()
            val litSide = x < mid
            return when {
                inArch(x, y, 1f) -> p.ink
                seg % 2 == 1 -> if (litSide) wall(3) else wall(2)
                else -> if (litSide) wall(2) else wall(1)
            }
        }

        private fun mistPixel(x: Int, y: Int, tones: IntArray): Int {
            val dx = maxOf(farLeft - x, 0f, x - farRight)
            val dy = maxOf(farTop - y, 0, y - farBottom).toFloat()
            val t = 1 - hypot(dx, dy * FAR_SQUASH) / FAR_REACH - if (y > farBottom) FLOOR_DARKER else 0f
            return dither(x, y, t, tones)
        }

        /** Receding floor seams in the passage. */
        private fun paintPassageSeams() {
            var y = farBottom + 2
            while (y < l.floor) {
                val k = (y - farBottom).toFloat() / (l.floor - farBottom)
                val left = (farLeft - k * (farLeft - l.archLeft)).roundToInt()
                val w = ((farRight - farLeft) + k * ((l.archRight - l.archLeft) - (farRight - farLeft))).roundToInt()
                fill(left, y, w, 1, wall(1))
                y += SEAM_STEP
            }
        }

        fun paintColumn(columnX: IntRange, mirror: Boolean) {
            val c0 = columnX.first
            val w = columnX.last + 1 - c0
            for (i in 0 until w) {
                val j = if (mirror) w - 1 - i else i // j = 0 on the side the brazier lights
                val tone = when {
                    j == 0 || j == w - 1 -> p.ink
                    j <= 3 -> wall(3)
                    j >= w - 3 -> wall(2)
                    j % 3 == 1 -> if (j > w * SHADED) wall(0) else wall(1)
                    else -> if (j > w * SHADED) wall(1) else wall(2)
                }
                fill(c0 + i, 0, 1, l.plinthTop, tone)
            }
            var y = DRUM_FIRST
            while (y < l.plinthTop - DRUM_MARGIN) {
                fill(c0 + 1, y, w - 2, 1, wall(1))
                fill(c0 + 1, y + 1, w - 2, 1, wall(3))
                y += DRUM_STEP
            }
            val middle = l.plinthTop + (l.floor - l.plinthTop + 1) / 2
            plinthStep(c0 - 2, c0 + w + 2, l.plinthTop, middle + 1)
            plinthStep(c0 - 4, c0 + w + 4, middle, l.floor + 2)
        }

        private fun plinthStep(x0: Int, x1: Int, y0: Int, y1: Int) {
            fill(x0, y0, x1 - x0, y1 - y0, p.ink)
            fill(x0 + 1, y0 + 1, x1 - x0 - 2, y1 - y0 - 1, wall(2))
            fill(x0 + 1, y0 + 1, x1 - x0 - 2, 1, wall(3))
            fill(x0 + 1, y1 - 1, x1 - x0 - 2, 1, wall(1))
        }

        fun paintFloor() {
            val tones = intArrayOf(wall(1), wall(2), wall(3))
            for (y in l.floor until height) {
                val rowH = FLOOR_ROW + (y - l.floor) / FLOOR_GROW
                val row = (y - l.floor) / rowH
                for (x in 0 until width) {
                    val w = FLOOR_STONE + row * 3
                    val seam = (x + row * 5) % w == 0 || (y - l.floor) % rowH == 0
                    val glow =
                        1 - abs(x - mid) / FLOOR_GLOW_REACH - (y - l.floor).toFloat() / (height - l.floor) * FLOOR_FADE
                    set(x, y, if (seam) wall(0) else dither(x, y, FLOOR_BASE + glow * HALF, tones))
                }
            }
            fill(0, l.floor, width, 1, p.ink)
        }

        fun paintStand(cx: Int) {
            val top = l.bowlTop + STAND_BELOW_BOWL
            for (y in top until l.floor - 4) {
                fill(cx - 3, y, 6, 1, p.ink)
                for (i in 0 until 4) set(cx - 2 + i, y, if ((y + i) % 4 < 2) p.iron[3] else p.iron[1])
            }
            val k = (top + l.floor) / 2
            fill(cx - 4, k - 1, 8, 4, p.ink)
            fill(cx - 3, k, 6, 2, p.iron[2])
            fill(cx - 3, k, 3, 1, p.iron[3])
            for (s in intArrayOf(-1, 1)) {
                for ((ax, ay) in ARM) set(cx + s * ax - (if (s < 0) 1 else 0), top + ay, p.iron[2])
            }
            for (i in 0 until FOOT_LENGTH) {
                val dy = (i * FOOT_SLOPE).toInt()
                set(cx - 3 - i, l.floor - 4 + dy, p.iron[2])
                set(cx + 2 + i, l.floor - 4 + dy, p.iron[2])
                set(cx - 3 - i, l.floor - 3 + dy, p.ink)
                set(cx + 2 + i, l.floor - 3 + dy, p.ink)
            }
            fill(cx - 1, l.floor - 4, 2, 4, p.iron[2])
        }

        fun paintPanel() {
            val w = GateLayout.PANEL_W
            val h = GateLayout.PANEL_H
            val coarse = NoiseGrid(rng, NOISE_COARSE_X, NOISE_COARSE_Y)
            val fine = NoiseGrid(rng, NOISE_FINE_X, NOISE_FINE_Y)
            for (y in 0 until h) {
                for (x in 0 until w) {
                    if (roundedInside(
                            x,
                            y,
                            w,
                            h,
                            0
                        )
                    ) {
                        set(l.panelLeft + x, l.panelTop + y, panelPixel(x, y, coarse, fine))
                    }
                }
            }
            paintBox()
            paintSocket()
        }

        private fun panelPixel(x: Int, y: Int, coarse: NoiseGrid, fine: NoiseGrid): Int {
            val w = GateLayout.PANEL_W
            val h = GateLayout.PANEL_H
            val s = p.slate
            return when {
                !roundedInside(x, y, w, h, 2) -> p.ink
                !roundedInside(x, y, w, h, 3) -> when {
                    x + y < (w + h) * BEVEL && (y < 4 || x < 4) -> s[4]
                    y > h - 5 || x > w - 5 -> s[0]
                    else -> s[3]
                }
                else -> {
                    val u = x.toFloat() / w
                    val v = y.toFloat() / h
                    val f = fine.sample(u, v)
                    val m = coarse.sample(u, v) * COARSE_WEIGHT + f * (1 - COARSE_WEIGHT)
                    when {
                        abs(f - HALF) < VEIN -> s[1]
                        m > MARBLE_LIGHT -> s[3]
                        m < MARBLE_DARK -> s[1]
                        else -> s[2]
                    }
                }
            }
        }

        /** Play Now box: ink frame, dark inset, faint speckle. */
        private fun paintBox() {
            val s = p.slate
            val bx = l.boxLeft
            val by = l.boxTop
            val bw = GateLayout.BOX_W
            val bh = GateLayout.BOX_H
            fill(bx, by, bw, bh, p.ink)
            fill(bx + 2, by + 2, bw - 4, bh - 4, s[1])
            fill(bx + 2, by + 2, bw - 4, 1, s[0])
            fill(bx + 2, by + 2, 1, bh - 4, s[0])
            fill(bx + 1, by + bh - 1, bw - 1, 1, s[3])
            fill(bx + bw - 1, by + 1, 1, bh - 1, s[3])
            repeat(SPECKLES) { set(bx + 3 + rng.nextInt(bw - 6), by + 3 + rng.nextInt(bh - 6), s[2]) }
        }

        /** The socket ring where the system fingerprint icon should sit. */
        private fun paintSocket() {
            val s = p.slate
            val cx = l.sensorArtX
            val cy = l.sensorArtY
            for (y in cy - SOCKET_SPAN..cy + SOCKET_SPAN) {
                for (x in cx - SOCKET_SPAN..cx + SOCKET_SPAN) {
                    val d = hypot(x + HALF - cx, y + HALF - cy)
                    when {
                        d <= SOCKET_OUTER && d > SOCKET_INNER -> set(x, y, if (y < cy) s[0] else s[3])
                        d <= SOCKET_INNER -> set(x, y, s[1])
                    }
                }
            }
        }
    }

    /** Value noise on a small random grid, bilinearly sampled at (u, v) in 0..1. */
    private class NoiseGrid(rng: Random, private val gw: Int, private val gh: Int) {
        private val values = FloatArray((gw + 1) * (gh + 1)) { rng.nextFloat() }

        fun sample(u: Float, v: Float): Float {
            val fx = u * gw
            val fy = v * gh
            val x0 = fx.toInt().coerceAtMost(gw - 1)
            val y0 = fy.toInt().coerceAtMost(gh - 1)
            val tx = fx - x0
            val ty = fy - y0
            val top = values[y0 * (gw + 1) + x0] * (1 - tx) + values[y0 * (gw + 1) + x0 + 1] * tx
            val bottom = values[(y0 + 1) * (gw + 1) + x0] * (1 - tx) + values[(y0 + 1) * (gw + 1) + x0 + 1] * tx
            return top * (1 - ty) + bottom * ty
        }
    }

    // ---- per-frame layers ----

    private fun put(x: Int, y: Int, c: Int) {
        if (x in 0 until width && y in 0 until height) pixels[y * width + x] = c
    }

    private fun putRow(x: Int, y: Int, w: Int, c: Int) {
        for (i in x until x + w) put(i, y, c)
    }

    private fun drawFlame(flame: FlameField, centerX: Int) {
        val left = centerX - flame.width / 2
        val top = layout.bowlTop - flame.height + 2
        for (y in 0 until flame.height) {
            for (x in 0 until flame.width) {
                val h = flame.heatAt(x, y)
                if (h < FLAME_CUTOFF) continue
                val idx = (h - FLAME_CUTOFF) * flameColors.size / (FlameField.MAX_HEAT - FLAME_CUTOFF + 1)
                put(left + x, top + y, flameColors[idx])
            }
        }
    }

    /** A wide shallow iron bowl, its rim lit from above by the coals. */
    private fun drawBowl(cx: Int) {
        val y = layout.bowlTop
        val iron = palette.iron
        BOWL_ROWS.forEachIndexed { i, half ->
            putRow(cx - half - 1, y - 1 + i, half * 2 + 2, palette.ink)
            val c = BOWL_TONES[i]
            if (c >= 0) putRow(cx - half, y - 1 + i, half * 2, iron[c])
        }
        putRow(cx - 10, y, 4, iron[4])
        putRow(cx - 9, y - 1, 18, palette.ember[3])
        putRow(cx - 7, y - 2, 3, palette.ember[2])
        putRow(cx + 2, y - 2, 4, palette.ember[2])
        putRow(cx - 9, y + 1, 2, iron[3])
    }

    private fun drawEmbers(embers: Embers) {
        embers.forEach { x, y, life ->
            val c = when {
                life > EMBER_HOT -> palette.ember[4]
                life > EMBER_WARM -> palette.ember[2]
                else -> palette.red[2]
            }
            put(x, y, c)
        }
    }

    companion object {
        /** Art pixels across the screen; each art pixel becomes width / ART_WIDTH device pixels. */
        const val ART_WIDTH = 120
        const val MIN_WIDTH = 100
        const val DEFAULT_SEED = 42
        const val DEFAULT_SENSOR_X = 0.5f
        const val DEFAULT_SENSOR_Y = 0.875f

        private const val HALF = 0.5f
        private const val ALMOST_ONE = 0.999f
        private const val WARM_UP_STEPS = 60
        private const val FIRE_W = 22
        private const val FIRE_H = 44
        private const val FLAME_CUTOFF = 9
        private const val EMBER_HOT = 18
        private const val EMBER_WARM = 9

        private const val FLICKER_MIN = 0.55f
        private const val FLICKER_EASE = 0.5f
        private const val FULL_FLAME_SHARE = 0.32f
        private const val GLOW_RADIUS = 0.26f
        private const val GLOW_SQUASH = 0.8f
        private const val GLOW_STRENGTH = 0.6f

        private const val BRICK_W = 16
        private const val BRICK_H = 8
        private val BRICK_LEVELS = intArrayOf(1, 2, 2)
        private const val FIRE_WARMTH_ABOVE = 16
        private const val WARM_SQUASH = 1.3f
        private const val WARM_NEAR = 20f
        private const val WARM_FAR = 30f
        private const val CHIP_CHANCE = 0.3f
        private const val CHIP_X = 10
        private const val CHIP_Y = 3

        private const val BACK_BRICK_W = 10
        private const val BACK_BRICK_H = 5
        private const val RING = 4f
        private const val SEGMENTS = 4f
        private const val FAR_TOP = 0.06f
        private const val FAR_BOTTOM = 0.05f
        private const val FAR_HALF = 6f
        private const val FAR_SQUASH = 0.8f
        private const val FAR_REACH = 15f
        private const val FLOOR_DARKER = 0.12f
        private const val SEAM_STEP = 3

        private const val SHADED = 0.6f
        private const val DRUM_FIRST = 30
        private const val DRUM_STEP = 34
        private const val DRUM_MARGIN = 6

        private const val FLOOR_ROW = 3
        private const val FLOOR_GROW = 6
        private const val FLOOR_STONE = 12
        private const val FLOOR_GLOW_REACH = 34f
        private const val FLOOR_FADE = 0.4f
        private const val FLOOR_BASE = 0.25f

        private const val STAND_BELOW_BOWL = 6
        private val ARM = listOf(3 to 0, 4 to 1, 5 to 2, 5 to 3, 4 to 4, 3 to 4)
        private const val FOOT_LENGTH = 6
        private const val FOOT_SLOPE = 0.8f
        private val BOWL_ROWS = intArrayOf(11, 11, 11, 10, 10, 9, 7, 5, 3)
        private val BOWL_TONES = intArrayOf(-1, 3, 2, 2, 1, 1, 0, 0, -1)

        private const val NOISE_COARSE_X = 8
        private const val NOISE_COARSE_Y = 6
        private const val NOISE_FINE_X = 18
        private const val NOISE_FINE_Y = 12
        private const val COARSE_WEIGHT = 0.65f
        private const val VEIN = 0.025f
        private const val MARBLE_LIGHT = 0.62f
        private const val MARBLE_DARK = 0.4f
        private const val BEVEL = 0.4f
        private const val SPECKLES = 40
        private const val SOCKET_SPAN = 9
        private const val SOCKET_OUTER = 8.6f
        private const val SOCKET_INNER = 7.4f
        private const val PANEL_RADIUS = 5f

        private const val BAYER_LEVELS = 16f

        /** 4x4 ordered-dither thresholds, 0..15. */
        private val BAYER = floatArrayOf(0f, 8f, 2f, 10f, 12f, 4f, 14f, 6f, 3f, 11f, 1f, 9f, 15f, 7f, 13f, 5f)

        /** True if (x, y) is inside a w x h rectangle with 5 px rounded corners, shrunk by [inset]. */
        internal fun roundedInside(x: Int, y: Int, w: Int, h: Int, inset: Int): Boolean {
            val inX = x >= inset && x < w - inset
            val inY = y >= inset && y < h - inset
            if (!inX || !inY) return false
            val cx = (x + HALF).coerceIn(PANEL_RADIUS + inset, w - PANEL_RADIUS - inset)
            val cy = (y + HALF).coerceIn(PANEL_RADIUS + inset, h - PANEL_RADIUS - inset)
            return hypot(x + HALF - cx, y + HALF - cy) <= PANEL_RADIUS - inset + 0.01f * inset
        }
    }
}
