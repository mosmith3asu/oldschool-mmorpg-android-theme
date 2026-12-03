package app.satchel.wallpaper.scene

import kotlin.random.Random

/**
 * Procedural pixel fire (DESIGN.md §7.3): a heat-propagation cellular automaton. Each step
 * the bottom row is re-lit with a little jitter (cooler at the edges, so the flame tapers),
 * then every cell's heat rises one row, drifts sideways at random and cools a bit.
 * [heat] values run 0 (no flame) to [MAX_HEAT].
 */
class FlameField(val width: Int, val height: Int, private val random: Random = Random.Default) {
    val heat = IntArray(width * height)

    init {
        require(width > EDGE * 2 && height > 1) { "FlameField needs width > ${EDGE * 2} and height > 1" }
    }

    fun step() {
        val base = (height - 1) * width
        for (x in 0 until width) {
            val edge = minOf(x, width - 1 - x)
            val falloff = if (edge < EDGE) (EDGE - edge) * EDGE_COOLING else 0
            heat[base + x] = (MAX_HEAT - falloff - random.nextInt(BASE_JITTER)).coerceAtLeast(0)
        }
        for (y in 1 until height) {
            for (x in 0 until width) {
                val src = heat[y * width + x]
                val r = random.nextInt(DRIFT)
                val dstX = (x - r + 1).coerceIn(0, width - 1)
                val cooling = (r and 1) + (if (random.nextInt(EXTRA) == 0) 1 else 0) +
                    if (random.nextInt(GUST) == 0) GUST_COOLING else 0
                heat[(y - 1) * width + dstX] = (src - cooling).coerceAtLeast(0)
            }
        }
    }

    fun heatAt(x: Int, y: Int): Int = heat[y * width + x]

    /** Sum of the heat in the field, used to make the torchlight follow the flame. */
    fun totalHeat(): Int = heat.sum()

    companion object {
        const val MAX_HEAT = 36
        private const val EDGE = 4
        private const val EDGE_COOLING = 5
        private const val BASE_JITTER = 6
        private const val DRIFT = 3
        private const val EXTRA = 3
        private const val GUST = 9
        private const val GUST_COOLING = 2
    }
}

/** A few sparks that float up out of a fire and fade. Fixed pool, no allocation per frame. */
class Embers(private val random: Random, private val capacity: Int = 10) {
    private val x = FloatArray(capacity)
    private val y = FloatArray(capacity)
    private val dx = FloatArray(capacity)
    private val life = IntArray(capacity)

    fun step(originX: Int, originY: Int, spread: Int) {
        for (i in 0 until capacity) {
            if (life[i] > 0) {
                life[i]--
                y[i] -= RISE
                x[i] += dx[i] + (random.nextFloat() - HALF) * WOBBLE
            } else if (random.nextInt(SPAWN_CHANCE) == 0) {
                life[i] = MIN_LIFE + random.nextInt(MAX_LIFE - MIN_LIFE)
                x[i] = originX + random.nextInt(-spread, spread + 1).toFloat()
                y[i] = originY.toFloat()
                dx[i] = (random.nextFloat() - HALF) * DRIFT
            }
        }
    }

    /** Calls [draw] with (x, y, life left) for each live spark. */
    inline fun forEach(draw: (Int, Int, Int) -> Unit) {
        for (i in 0 until size) {
            val left = lifeAt(i)
            if (left > 0) draw(xAt(i), yAt(i), left)
        }
    }

    val size: Int get() = capacity

    fun xAt(i: Int): Int = x[i].toInt()

    fun yAt(i: Int): Int = y[i].toInt()

    fun lifeAt(i: Int): Int = life[i]

    private companion object {
        const val RISE = 1.2f
        const val HALF = 0.5f
        const val WOBBLE = 0.8f
        const val DRIFT = 0.6f
        const val SPAWN_CHANCE = 14
        const val MIN_LIFE = 8
        const val MAX_LIFE = 26
    }
}
