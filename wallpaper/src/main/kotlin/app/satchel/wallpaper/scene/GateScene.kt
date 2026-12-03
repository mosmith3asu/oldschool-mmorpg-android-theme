package app.satchel.wallpaper.scene

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * The login gate, drawn into a small ARGB buffer ([pixels], [width] x [height] art pixels) that
 * callers upscale with nearest-neighbour filtering. Pure Kotlin so it can be unit tested and so
 * the live wallpaper, the still lock-screen image and the calibration preview draw the same art.
 *
 * Layers, back to front: brick wall, arched passage with light at the far end, stone columns,
 * flagstone floor, title tablet, braziers on iron stands, login panel with the Play Now box.
 * The static layers are painted twice, in the normal and the fire-lit palette; each frame
 * dithers between the two near the braziers (flickering torchlight), then adds flames and sparks.
 * Text is not drawn here; [layout] says where it goes.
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
    private val flameW = (width * FLAME_WIDTH).toInt().coerceAtLeast(MIN_FLAME_W)
    private val flameH = (layout.bowlTop - layout.flameTop + FLAME_OVERLAP).coerceAtLeast(MIN_FLAME_H)
    private val leftFlame = FlameField(flameW, flameH, random)
    private val rightFlame = FlameField(flameW, flameH, random)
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
        require(width >= MIN_WIDTH && height >= width) { "Gate scene needs a portrait size of at least $MIN_WIDTH px" }
        paintBackground()
        paintGlowMasks()
        repeat(WARM_UP_STEPS) { step() }
        render()
    }

    /** Moves the login panel so the Play Now box is centred on the sensor (fractions of the screen). */
    fun moveSensor(sensorX: Float, sensorY: Float) {
        layout = GateLayout(width, height, sensorX, sensorY)
        paintBackground()
        render()
    }

    /** Advances the flames, sparks and torchlight by one frame. */
    fun step() {
        leftFlame.step()
        rightFlame.step()
        val top = layout.bowlTop - flameH / 2
        leftEmbers.step(layout.leftBowlX, top, flameW / 3)
        rightEmbers.step(layout.rightBowlX, top, flameW / 3)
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
                pixels[i] = if (light * BAYER_LEVELS > BAYER[(y and 3) * 4 + (x and 3)] + 0.5f) lit[i] else base[i]
            }
        }
        drawFlame(leftFlame, layout.leftBowlX)
        drawFlame(rightFlame, layout.rightBowlX)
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
        val cy = layout.bowlTop - flameH / 3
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

        fun paintAll() {
            paintWall()
            paintPassage()
            paintFloor()
            paintColumn(l.leftColumn)
            paintColumn(l.rightColumn)
            paintTitleTablet()
            paintBrazier(l.leftBowlX)
            paintBrazier(l.rightBowlX)
            paintPanel()
        }

        fun set(x: Int, y: Int, c: Int) {
            if (x in 0 until width && y in 0 until height) buf[y * width + x] = c
        }

        fun fill(left: Int, top: Int, right: Int, bottom: Int, c: Int) {
            for (y in top.coerceAtLeast(0) until bottom.coerceAtMost(height)) {
                buf.fill(c, y * width + left.coerceIn(0, width), y * width + right.coerceIn(0, width))
            }
        }

        fun wall(level: Int) = p.wall[level.coerceIn(0, GatePalette.RAMP_SIZE - 1)]

        /** 0 or 1 extra steps of shade, ordered-dithered from a 0..1 [amount]. */
        fun shade(x: Int, y: Int, amount: Float): Int {
            val scaled = amount * 2 * BAYER_LEVELS
            val t = BAYER[(y and 3) * 4 + (x and 3)]
            return when {
                scaled > BAYER_LEVELS + t -> 2
                scaled > t -> 1
                else -> 0
            }
        }

        fun paintWall() {
            val cx = width / 2f
            for (row in 0..height / BRICK_H) {
                val top = row * BRICK_H
                val offset = if (row % 2 == 0) 0 else BRICK_W / 2
                var x = -offset
                while (x < width) {
                    // Whole bricks get darker toward the sides and the top, so the wall reads as
                    // lit from the passage without per-pixel noise.
                    val edge = abs(x + BRICK_W / 2f - cx) / cx
                    val vignette = edge * edge * VIGNETTE_SIDE + (1f - top.toFloat() / height) * VIGNETTE_TOP
                    val tone = WALL_TONES[rng.nextInt(WALL_TONES.size)] - (vignette + rng.nextFloat() * VIGNETTE_JITTER).toInt()
                    for (y in top until top + BRICK_H) {
                        for (bx in x until x + BRICK_W) {
                            val level = when {
                                y == top || bx == x -> MORTAR
                                y == top + 1 && bx < x + BRICK_W - 1 -> tone + 1
                                y == top + BRICK_H - 1 || bx == x + BRICK_W - 1 -> tone - 1
                                else -> tone
                            }
                            set(bx, y, if (level == MORTAR) wall(0) else wall(level.coerceAtLeast(1)))
                        }
                    }
                    // chips and cracks
                    repeat(rng.nextInt(CHIPS + 1)) {
                        set(x + 2 + rng.nextInt(BRICK_W - 4), top + 2 + rng.nextInt(BRICK_H - 3), wall(tone - 1))
                    }
                    x += BRICK_W
                }
            }
        }

        private val span = l.archRight - l.archLeft
        private val rise = (l.archSpring - l.archApex).toFloat()
        private val radius = (rise * rise + span * span / 4f) / span

        fun inArch(x: Int, y: Int, grow: Float): Boolean {
            if (x < l.archLeft - grow || x >= l.archRight + grow || y >= l.floor || y < l.archApex - grow) return false
            if (y >= l.archSpring) return true
            val d1 = hypot(x + 0.5f - (l.archLeft + radius), y + 0.5f - l.archSpring)
            val d2 = hypot(x + 0.5f - (l.archRight - radius), y + 0.5f - l.archSpring)
            return d1 <= radius + grow && d2 <= radius + grow
        }

        fun paintPassage() {
            val mid = (l.archLeft + l.archRight) / 2f
            val farTop = l.archSpring + (l.floor - l.archSpring) / 4
            val farBottom = l.floor - (l.floor - l.archSpring) / 5
            val farHalf = span * FAR_OPENING / 2
            // voussoir ring around the pointed arch
            for (y in l.archApex - RING - 1 until l.archSpring + RING) {
                for (x in l.archLeft - RING - 1 until l.archRight + RING + 1) {
                    if (inArch(x, y, RING.toFloat()) && !inArch(x, y, 0f)) {
                        val outer = !inArch(x, y, RING - 1f)
                        val angle = kotlin.math.atan2(y - l.archSpring.toFloat(), x - mid)
                        val block = ((angle * VOUSSOIRS).toInt() + 64) % 2
                        val litSide = x < mid
                        val level = if (litSide) 3 + block else 2 + block
                        set(x, y, if (outer) p.ink else wall(level))
                    }
                }
            }
            // the passage: dark near us, pale misty light at the far end
            val lx = mid
            val ly = farBottom - (farBottom - farTop) * LIGHT_HEIGHT
            val reach = hypot(span / 2f, (l.floor - l.archApex).toFloat())
            for (y in l.archApex until l.floor) {
                for (x in l.archLeft until l.archRight) {
                    if (!inArch(x, y, 0f)) continue
                    val inFar = y in farTop until farBottom && abs(x + 0.5f - mid) < farHalf &&
                        (y - farTop) >= farArchRise(x + 0.5f - mid, farHalf, farBottom - farTop)
                    val onFloor = y >= farBottom
                    val near = 1f - (hypot(x - lx, (y - ly) * PASSAGE_SQUASH) / reach).coerceIn(0f, 1f)
                    val light = when {
                        inFar -> FAR_LIGHT_MIN + (1 - FAR_LIGHT_MIN) * (y - farTop).toFloat() / (farBottom - farTop) *
                            (1f - abs(x + 0.5f - mid) / farHalf * FAR_EDGE_DIM)
                        onFloor -> FLOOR_LIGHT * (1f - (y - farBottom).toFloat() / (l.floor - farBottom)) + near * FLOOR_LIFT
                        else -> near * near * PASSAGE_LIGHT
                    }
                    set(x, y, passageColor(x, y, light))
                }
            }
            // floor seams converging on the far opening
            for (k in -2..2) {
                val farX = mid + k * farHalf / 2
                val nearX = mid + k * span / 4f
                line(farX, farBottom.toFloat(), nearX, l.floor.toFloat(), p.mist[0])
            }
            for (x in l.archLeft until l.archRight) {
                if (abs(x + 0.5f - mid) < farHalf) set(x, farBottom, p.mist[1])
            }
        }

        private fun farArchRise(dx: Float, half: Float, tall: Int): Float {
            val u = abs(dx) / half
            return (tall * FAR_ARCH * u * u)
        }

        private fun passageColor(x: Int, y: Int, light: Float): Int {
            val ramp = intArrayOf(p.ink, wall(0), p.mist[0], p.mist[1], p.mist[2], p.mist[3], p.mist[4])
            val scaled = light.coerceIn(0f, 1f) * (ramp.size - 1)
            val low = scaled.toInt().coerceAtMost(ramp.size - 2)
            val frac = scaled - low
            val t = BAYER[(y and 3) * 4 + (x and 3)]
            return if (frac * BAYER_LEVELS > t + 0.5f) ramp[low + 1] else ramp[low]
        }

        fun line(x0: Float, y0: Float, x1: Float, y1: Float, c: Int) {
            val steps = maxOf(abs(x1 - x0), abs(y1 - y0)).toInt().coerceAtLeast(1)
            for (s in 0..steps) {
                val t = s.toFloat() / steps
                set((x0 + (x1 - x0) * t).toInt(), (y0 + (y1 - y0) * t).toInt(), c)
            }
        }

        fun paintFloor() {
            var y = l.floor
            var row = 0
            while (y < height) {
                val rowH = FLOOR_ROW + row * 2
                val stoneW = FLOOR_STONE + row * FLOOR_STONE_GROW
                val offset = (row * 7) % stoneW
                var x = -offset
                while (x < width) {
                    val tone = 1 + rng.nextInt(2)
                    for (yy in y until y + rowH) {
                        for (xx in x until x + stoneW) {
                            val seam = yy == y || xx == x
                            val level = when {
                                seam -> 0
                                yy == y + 1 -> tone + 1
                                else -> tone - shade(xx, yy, (1f - (yy - l.floor).toFloat() / (height - l.floor)) * FLOOR_FADE)
                            }
                            set(xx, yy, wall(level))
                        }
                    }
                    x += stoneW
                }
                y += rowH
                row++
            }
            fill(0, l.floor, width, l.floor + 1, p.ink)
        }

        fun paintColumn(columnX: IntRange) {
            val left = columnX.first
            val right = columnX.last + 1
            val w = right - left
            // shaft: a lit cylinder with fluting and drum joints
            for (y in l.capitalBottom until l.baseTop) {
                val joint = (y - l.capitalBottom) % (height / DRUMS) == 0
                for (x in left until right) {
                    val u = (x - left + 0.5f) / w
                    var level = SHAFT_LEVELS[(u * SHAFT_LEVELS.size).toInt().coerceAtMost(SHAFT_LEVELS.size - 1)]
                    if ((x - left) % FLUTE == FLUTE - 1 && level < 4) level--
                    if (joint) level--
                    set(x, y, if (x == left || x == right - 1) p.ink else wall(level))
                }
            }
            // capital: three stepped bands, widest on top
            val capH = l.capitalBottom - l.capitalTop
            for (y in l.capitalTop until l.capitalBottom) {
                val band = (y - l.capitalTop) * 3 / capH
                val grow = CAPITAL_GROW - band
                val edgeY = y == l.capitalTop || (y - l.capitalTop) * 3 % capH == 0
                for (x in left - grow until right + grow) {
                    val edge = x == left - grow || x == right + grow - 1 || y == l.capitalBottom - 1
                    val level = if (edgeY) 4 else 3 - band
                    set(x, y, if (edge) p.ink else wall(level))
                }
            }
            // base: two steps sitting on the floor
            for (y in l.baseTop until l.floor + 2) {
                val step = if (y < (l.baseTop + l.floor) / 2) 1 else 2
                val grow = step * 2
                for (x in left - grow until right + grow) {
                    val edge = x == left - grow || x == right + grow - 1 || y == l.baseTop
                    val top = y == l.baseTop + 1 || y == (l.baseTop + l.floor) / 2
                    set(x, y, if (edge) p.ink else wall(if (top) 4 else 2 + (x - left) % 2 * 0))
                }
            }
        }

        fun paintTitleTablet() {
            val t = l.titleTop
            val b = l.titleBottom
            fill(l.titleLeft, t, l.titleRight, b, p.ink)
            fill(l.titleLeft + 1, t + 1, l.titleRight - 1, b - 1, wall(2))
            fill(l.titleLeft + 1, t + 1, l.titleRight - 1, t + 2, wall(4))
            fill(l.titleLeft + 1, t + 1, l.titleLeft + 2, b - 1, wall(3))
            fill(l.titleLeft + 1, b - 2, l.titleRight - 1, b - 1, wall(0))
            fill(l.titleRight - 2, t + 1, l.titleRight - 1, b - 1, wall(1))
            fill(l.titleLeft + 3, t + 3, l.titleRight - 3, b - 3, wall(1))
            fill(l.titleLeft + 3, t + 3, l.titleRight - 3, t + 4, wall(0))
            for ((x, y) in listOf(l.titleLeft + 2 to t + 2, l.titleRight - 3 to t + 2, l.titleLeft + 2 to b - 3, l.titleRight - 3 to b - 3)) {
                set(x, y, p.iron[3])
            }
        }

        fun paintBrazier(cx: Int) {
            val top = l.bowlTop
            val bowlBottom = top + BOWL_ROWS.size
            // twisted iron stand
            for (y in bowlBottom until l.floor + 1) {
                for (dx in -1..1) {
                    val twist = Math.floorMod(y + dx * 2, 4)
                    set(cx + dx, y, if (dx == -1 && twist < 2) p.iron[3] else p.iron[1 + twist % 2])
                }
                set(cx - 2, y, p.ink)
                set(cx + 2, y, p.ink)
            }
            // collar and curled brackets under the bowl
            fill(cx - 3, bowlBottom + 2, cx + 4, bowlBottom + 4, p.iron[2])
            fill(cx - 3, bowlBottom + 2, cx + 4, bowlBottom + 3, p.iron[3])
            for (s in listOf(-1, 1)) {
                line(cx.toFloat(), bowlBottom + BRACKET_DROP.toFloat(), cx + s * BRACKET_REACH.toFloat(), bowlBottom.toFloat(), p.iron[2])
                set(cx + s * (BRACKET_REACH + 1), bowlBottom - 1, p.iron[3])
            }
            // tripod feet
            for (s in listOf(-1, 1)) {
                line(cx.toFloat(), l.floor - FOOT_RISE.toFloat(), cx + s * FOOT_REACH.toFloat(), l.floor + 1f, p.iron[1])
                set(cx + s * FOOT_REACH, l.floor + 1, p.iron[3])
            }
            fill(cx - 2, l.floor - 1, cx + 3, l.floor + 2, p.iron[1])
            // the bowl
            BOWL_ROWS.forEachIndexed { row, half ->
                val y = top + row
                for (x in cx - half - 1..cx + half + 1) {
                    val edge = x == cx - half - 1 || x == cx + half + 1 || row == BOWL_ROWS.lastIndex
                    val level = when {
                        row == 0 -> 3
                        row == 1 -> 2
                        x < cx - half / 2 -> 2
                        x > cx + half / 2 -> 0
                        else -> 1
                    }
                    set(x, y, if (edge) p.ink else p.iron[level])
                }
            }
            // glowing coals in the rim
            for (x in cx - BOWL_ROWS[0] + 1..cx + BOWL_ROWS[0] - 1) set(x, top - 1, if (x % 2 == 0) p.ember[1] else p.red[1])
        }

        fun paintPanel() {
            val left = l.panelLeft
            val top = l.panelTop
            val right = l.panelRight
            val bottom = l.panelBottom
            val noise = coarseNoise(right - left, bottom - top)
            for (y in top until bottom) {
                for (x in left until right) {
                    val inside = cornerInside(x - left, y - top, right - left, bottom - top, PANEL_RADIUS)
                    if (!inside) continue
                    val outline = !cornerInside(x - left - 1, y - top - 1, right - left - 2, bottom - top - 2, PANEL_RADIUS - 1) ||
                        x == left || y == top || x == right - 1 || y == bottom - 1
                    val bevelLight = !outline && !cornerInside(x - left - 2, y - top - 2, right - left - 4, bottom - top - 4, PANEL_RADIUS - 2)
                    val c = when {
                        outline -> p.ink
                        bevelLight && (y - top < (bottom - top) / 2 && x - left < (right - left) - (y - top)) -> wall(3)
                        bevelLight -> wall(0)
                        else -> {
                            val n = noise[(y - top) * (right - left) + (x - left)]
                            val t = BAYER[(y and 3) * 4 + (x and 3)]
                            wall(if (n * BAYER_LEVELS > t + 0.5f) 2 else 1)
                        }
                    }
                    set(x, y, c)
                }
            }
            // the framed Play Now box
            fill(l.boxLeft, l.boxTop, l.boxRight, l.boxBottom, p.ink)
            fill(l.boxLeft + 1, l.boxTop + 1, l.boxRight - 1, l.boxBottom - 1, wall(2))
            fill(l.boxLeft + 2, l.boxTop + 2, l.boxRight - 2, l.boxBottom - 2, p.ink)
            fill(l.boxLeft + 3, l.boxTop + 3, l.boxRight - 3, l.boxBottom - 3, wall(0))
        }

        /** Soft blotches (0..1) for the panel's marbled slate. */
        private fun coarseNoise(w: Int, h: Int): FloatArray {
            val gw = w / NOISE_CELL + 2
            val gh = h / NOISE_CELL + 2
            val grid = FloatArray(gw * gh) { rng.nextFloat() }
            return FloatArray(w * h) { i ->
                val x = (i % w).toFloat() / NOISE_CELL
                val y = (i / w).toFloat() / NOISE_CELL
                val x0 = x.toInt()
                val y0 = y.toInt()
                val fx = x - x0
                val fy = y - y0
                val a = grid[y0 * gw + x0] * (1 - fx) + grid[y0 * gw + x0 + 1] * fx
                val b = grid[(y0 + 1) * gw + x0] * (1 - fx) + grid[(y0 + 1) * gw + x0 + 1] * fx
                (a * (1 - fy) + b * fy) * NOISE_STRENGTH
            }
        }
    }

    // ---- per-frame layers ----

    private fun drawFlame(flame: FlameField, centerX: Int) {
        val left = centerX - flame.width / 2
        val top = layout.bowlTop - flame.height
        val colors = flameColors
        for (y in 0 until flame.height) {
            for (x in 0 until flame.width) {
                val h = flame.heatAt(x, y)
                if (h < FLAME_CUTOFF) continue
                val idx = (h - FLAME_CUTOFF) * colors.size / (FlameField.MAX_HEAT - FLAME_CUTOFF + 1)
                val px = left + x
                val py = top + y
                if (px in 0 until width && py in 0 until height) pixels[py * width + px] = colors[idx]
            }
        }
    }

    private fun drawEmbers(embers: Embers) {
        embers.forEach { x, y, life ->
            if (x in 0 until width && y in 0 until height) {
                pixels[y * width + x] = when {
                    life > EMBER_HOT -> palette.ember[4]
                    life > EMBER_WARM -> palette.ember[2]
                    else -> palette.red[2]
                }
            }
        }
    }

    companion object {
        /** Art pixels across the screen; each art pixel becomes width / ART_WIDTH device pixels. */
        const val ART_WIDTH = 120
        const val MIN_WIDTH = 60
        const val DEFAULT_SEED = 7
        const val DEFAULT_SENSOR_X = 0.5f
        const val DEFAULT_SENSOR_Y = 0.875f

        private const val WARM_UP_STEPS = 48
        private const val FLAME_WIDTH = 0.19f
        private const val MIN_FLAME_W = 10
        private const val MIN_FLAME_H = 12
        private const val FLAME_OVERLAP = 2
        private const val FLAME_CUTOFF = 9
        private const val EMBER_HOT = 18
        private const val EMBER_WARM = 9

        private const val FLICKER_MIN = 0.55f
        private const val FLICKER_EASE = 0.5f
        private const val FULL_FLAME_SHARE = 0.32f
        private const val GLOW_RADIUS = 0.36f
        private const val GLOW_SQUASH = 0.8f
        private const val GLOW_STRENGTH = 1.1f

        private const val BRICK_W = 16
        private const val BRICK_H = 8
        private const val CHIPS = 2
        private val WALL_TONES = intArrayOf(2, 3, 3, 3, 2, 4)
        private const val MORTAR = -1
        private const val VIGNETTE_SIDE = 1.3f
        private const val VIGNETTE_TOP = 0.9f
        private const val VIGNETTE_JITTER = 0.6f

        private const val RING = 4
        private const val VOUSSOIRS = 5f
        private const val FAR_OPENING = 0.56f
        private const val FAR_ARCH = 0.3f
        private const val LIGHT_HEIGHT = 0.1f
        private const val PASSAGE_SQUASH = 0.9f
        private const val PASSAGE_LIGHT = 0.5f
        private const val FAR_LIGHT_MIN = 0.5f
        private const val FAR_EDGE_DIM = 0.4f
        private const val FLOOR_LIGHT = 0.62f
        private const val FLOOR_LIFT = 0.2f

        private const val FLOOR_ROW = 3
        private const val FLOOR_STONE = 14
        private const val FLOOR_STONE_GROW = 4
        private const val FLOOR_FADE = 0.9f

        private val SHAFT_LEVELS = intArrayOf(1, 2, 3, 4, 3, 3, 2, 2, 1, 1)
        private const val FLUTE = 4
        private const val DRUMS = 11
        private const val CAPITAL_GROW = 3

        private val BOWL_ROWS = intArrayOf(11, 11, 10, 9, 7, 5)
        private const val BRACKET_DROP = 7
        private const val BRACKET_REACH = 8
        private const val FOOT_RISE = 6
        private const val FOOT_REACH = 6

        private const val PANEL_RADIUS = 5
        private const val NOISE_CELL = 7
        private const val NOISE_STRENGTH = 0.9f

        private const val BAYER_LEVELS = 16f

        /** 4x4 ordered-dither thresholds, 0..15. */
        private val BAYER = floatArrayOf(0f, 8f, 2f, 10f, 12f, 4f, 14f, 6f, 3f, 11f, 1f, 9f, 15f, 7f, 13f, 5f)

        /** True if (x, y) lies inside a w x h rectangle whose corners are rounded by [r]. */
        internal fun cornerInside(x: Int, y: Int, w: Int, h: Int, r: Int): Boolean {
            if (x < 0 || y < 0 || x >= w || y >= h) return false
            val cx = when {
                x < r -> r
                x >= w - r -> w - r - 1
                else -> return true
            }
            val cy = when {
                y < r -> r
                y >= h - r -> h - r - 1
                else -> return true
            }
            val dx = (x - cx).toFloat()
            val dy = (y - cy).toFloat()
            return sqrt(dx * dx + dy * dy) <= r + 0.3f
        }
    }
}
