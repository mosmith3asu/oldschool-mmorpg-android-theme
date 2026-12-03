package app.satchel.wallpaper

import kotlin.random.Random

/**
 * Procedural pixel fire on a tiny heat grid. Each step, heat rises from the bottom row,
 * cools a little and drifts sideways at random. [heat] values run 0 (cold) to [MAX_HEAT].
 */
class FlameField(val width: Int, val height: Int, private val random: Random = Random.Default) {
    val heat = IntArray(width * height)

    init {
        require(width > 0 && height > 1) { "FlameField needs width > 0 and height > 1" }
        for (x in 0 until width) heat[(height - 1) * width + x] = MAX_HEAT
    }

    fun step() {
        for (y in 1 until height) {
            for (x in 0 until width) {
                val src = y * width + x
                val r = random.nextInt(DRIFT)
                val dstX = (x - r + 1).coerceIn(0, width - 1)
                heat[(y - 1) * width + dstX] = (heat[src] - (r and 1)).coerceAtLeast(0)
            }
        }
    }

    fun heatAt(x: Int, y: Int): Int = heat[y * width + x]

    companion object {
        const val MAX_HEAT = 7
        private const val DRIFT = 3
    }
}
