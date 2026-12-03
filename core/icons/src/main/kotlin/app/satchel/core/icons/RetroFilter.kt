package app.satchel.core.icons

/**
 * The optional "retro-ize" filter (DESIGN.md §3.4, ADR 0012): turns an app's own icon into
 * something that sits with our pixel art. Pure Kotlin on ARGB ints so it is unit tested on
 * the JVM; [IconRepository] does the Bitmap scaling around it.
 *
 * 1. Alpha becomes binary (no soft edges, like hand-drawn sprites).
 * 2. Every opaque pixel snaps to the nearest colour of the art palette.
 * 3. A 1-pixel outline in the palette's darkest colour goes around the shape.
 */
object RetroFilter {
    private const val ALPHA_THRESHOLD = 128
    private const val OPAQUE = 0xFF shl 24
    private const val CHANNEL = 0xFF
    private const val RED_SHIFT = 16
    private const val GREEN_SHIFT = 8
    private const val RED_WEIGHT = 2
    private const val GREEN_WEIGHT = 4
    private const val BLUE_WEIGHT = 3
    private const val ALPHA_SHIFT = 24

    /**
     * [src] holds [srcSize] x [srcSize] ARGB pixels, already scaled down. The result is
     * ([srcSize] + 2) squared pixels: the image with room for its outline on every side.
     */
    fun apply(src: IntArray, srcSize: Int, palette: IntArray): IntArray {
        require(src.size == srcSize * srcSize) { "Expected ${srcSize * srcSize} pixels, got ${src.size}" }
        require(palette.isNotEmpty()) { "Palette is empty" }
        val size = srcSize + 2
        val out = IntArray(size * size)
        for (y in 0 until srcSize) {
            for (x in 0 until srcSize) {
                val pixel = src[y * srcSize + x]
                if (pixel ushr ALPHA_SHIFT >= ALPHA_THRESHOLD) {
                    out[(y + 1) * size + x + 1] = nearest(pixel, palette)
                }
            }
        }
        val outline = darkest(palette)
        val shape = out.map { it != 0 }
        for (y in 0 until size) {
            for (x in 0 until size) {
                if (!shape[y * size + x] && touches(shape, size, x, y)) out[y * size + x] = outline
            }
        }
        return out
    }

    private fun touches(shape: List<Boolean>, size: Int, x: Int, y: Int): Boolean =
        (x > 0 && shape[y * size + x - 1]) ||
            (x < size - 1 && shape[y * size + x + 1]) ||
            (y > 0 && shape[(y - 1) * size + x]) ||
            (y < size - 1 && shape[(y + 1) * size + x])

    /** The palette colour closest to [argb], weighted for how the eye sees green and red. */
    fun nearest(argb: Int, palette: IntArray): Int {
        var best = palette[0]
        var bestDistance = Int.MAX_VALUE
        for (candidate in palette) {
            val dr = red(argb) - red(candidate)
            val dg = green(argb) - green(candidate)
            val db = blue(argb) - blue(candidate)
            val distance = RED_WEIGHT * dr * dr + GREEN_WEIGHT * dg * dg + BLUE_WEIGHT * db * db
            if (distance < bestDistance) {
                bestDistance = distance
                best = candidate
            }
        }
        return best or OPAQUE
    }

    private fun darkest(palette: IntArray): Int =
        palette.minBy { RED_WEIGHT * red(it) + GREEN_WEIGHT * green(it) + BLUE_WEIGHT * blue(it) } or OPAQUE

    private fun red(c: Int) = (c shr RED_SHIFT) and CHANNEL

    private fun green(c: Int) = (c shr GREEN_SHIFT) and CHANNEL

    private fun blue(c: Int) = c and CHANNEL
}

/** Reads the art palette from a GIMP / Aseprite `.gpl` file (`design/palette.gpl`). */
object ArtPalette {
    private const val RGB_PARTS = 3
    private const val OPAQUE = 0xFF shl 24
    private const val RED_SHIFT = 16
    private const val GREEN_SHIFT = 8

    fun parseGpl(text: String): IntArray = text.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() && it.first().isDigit() }
        .mapNotNull { line ->
            val parts = line.split(Regex("\\s+")).take(RGB_PARTS).mapNotNull { it.toIntOrNull() }
            if (parts.size == RGB_PARTS) {
                OPAQUE or (parts[0] shl RED_SHIFT) or (parts[1] shl GREEN_SHIFT) or parts[2]
            } else {
                null
            }
        }
        .toList()
        .toIntArray()
}
