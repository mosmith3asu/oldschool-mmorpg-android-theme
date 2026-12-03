package app.satchel.wallpaper.scene

/**
 * A tiny original bitmap font for the gate (5 px wide, 7 px cap height, 2 px descender),
 * drawn for this project so no third-party game font is involved (ADR 0002). Proportional:
 * each glyph advances by its inked width plus one pixel. Characters it doesn't have draw as '?'.
 */
object PixelFont {
    const val CAP_HEIGHT = 7
    const val LINE_HEIGHT = 9
    private const val SPACE_ADVANCE = 3
    private const val GAP = 1

    /** Each glyph: rows top to bottom, '#' = ink. */
    private val GLYPHS: Map<Char, List<String>> = mapOf(
        'A' to listOf(".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"),
        'B' to listOf("####.", "#...#", "#...#", "####.", "#...#", "#...#", "####."),
        'C' to listOf(".###.", "#...#", "#....", "#....", "#....", "#...#", ".###."),
        'D' to listOf("####.", "#...#", "#...#", "#...#", "#...#", "#...#", "####."),
        'E' to listOf("#####", "#....", "#....", "####.", "#....", "#....", "#####"),
        'F' to listOf("#####", "#....", "#....", "####.", "#....", "#....", "#...."),
        'G' to listOf(".###.", "#...#", "#....", "#.###", "#...#", "#...#", ".####"),
        'H' to listOf("#...#", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"),
        'I' to listOf("###", ".#.", ".#.", ".#.", ".#.", ".#.", "###"),
        'J' to listOf("..###", "...#.", "...#.", "...#.", "#..#.", "#..#.", ".##.."),
        'K' to listOf("#...#", "#..#.", "#.#..", "##...", "#.#..", "#..#.", "#...#"),
        'L' to listOf("#....", "#....", "#....", "#....", "#....", "#....", "#####"),
        'M' to listOf("#...#", "##.##", "#.#.#", "#.#.#", "#...#", "#...#", "#...#"),
        'N' to listOf("#...#", "##..#", "#.#.#", "#..##", "#...#", "#...#", "#...#"),
        'O' to listOf(".###.", "#...#", "#...#", "#...#", "#...#", "#...#", ".###."),
        'P' to listOf("####.", "#...#", "#...#", "####.", "#....", "#....", "#...."),
        'Q' to listOf(".###.", "#...#", "#...#", "#...#", "#.#.#", "#..#.", ".##.#"),
        'R' to listOf("####.", "#...#", "#...#", "####.", "#.#..", "#..#.", "#...#"),
        'S' to listOf(".####", "#....", "#....", ".###.", "....#", "....#", "####."),
        'T' to listOf("#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#.."),
        'U' to listOf("#...#", "#...#", "#...#", "#...#", "#...#", "#...#", ".###."),
        'V' to listOf("#...#", "#...#", "#...#", "#...#", "#...#", ".#.#.", "..#.."),
        'W' to listOf("#...#", "#...#", "#...#", "#.#.#", "#.#.#", "##.##", "#...#"),
        'X' to listOf("#...#", "#...#", ".#.#.", "..#..", ".#.#.", "#...#", "#...#"),
        'Y' to listOf("#...#", "#...#", ".#.#.", "..#..", "..#..", "..#..", "..#.."),
        'Z' to listOf("#####", "....#", "...#.", "..#..", ".#...", "#....", "#####"),
        'a' to listOf(".....", ".....", ".###.", "....#", ".####", "#...#", ".####"),
        'b' to listOf("#....", "#....", "####.", "#...#", "#...#", "#...#", "####."),
        'c' to listOf(".....", ".....", ".###.", "#....", "#....", "#....", ".###."),
        'd' to listOf("....#", "....#", ".####", "#...#", "#...#", "#...#", ".####"),
        'e' to listOf(".....", ".....", ".###.", "#...#", "#####", "#....", ".###."),
        'f' to listOf("..##", ".#..", "####", ".#..", ".#..", ".#..", ".#.."),
        'g' to listOf(".....", ".....", ".####", "#...#", "#...#", ".####", "....#", ".###."),
        'h' to listOf("#....", "#....", "####.", "#...#", "#...#", "#...#", "#...#"),
        'i' to listOf("#", ".", "#", "#", "#", "#", "#"),
        'j' to listOf("..#", "...", "..#", "..#", "..#", "..#", "..#", "##."),
        'k' to listOf("#...", "#...", "#..#", "#.#.", "##..", "#.#.", "#..#"),
        'l' to listOf("#.", "#.", "#.", "#.", "#.", "#.", ".#"),
        'm' to listOf(".....", ".....", "##.#.", "#.#.#", "#.#.#", "#.#.#", "#...#"),
        'n' to listOf(".....", ".....", "####.", "#...#", "#...#", "#...#", "#...#"),
        'o' to listOf(".....", ".....", ".###.", "#...#", "#...#", "#...#", ".###."),
        'p' to listOf(".....", ".....", "####.", "#...#", "#...#", "####.", "#....", "#...."),
        'q' to listOf(".....", ".....", ".####", "#...#", "#...#", ".####", "....#", "....#"),
        'r' to listOf("....", "....", "#.##", "##..", "#...", "#...", "#..."),
        's' to listOf(".....", ".....", ".####", "#....", ".###.", "....#", "####."),
        't' to listOf(".#..", ".#..", "####", ".#..", ".#..", ".#..", "..##"),
        'u' to listOf(".....", ".....", "#...#", "#...#", "#...#", "#...#", ".####"),
        'v' to listOf(".....", ".....", "#...#", "#...#", "#...#", ".#.#.", "..#.."),
        'w' to listOf(".....", ".....", "#...#", "#...#", "#.#.#", "#.#.#", ".#.#."),
        'x' to listOf(".....", ".....", "#...#", ".#.#.", "..#..", ".#.#.", "#...#"),
        'y' to listOf(".....", ".....", "#...#", "#...#", "#...#", ".####", "....#", ".###."),
        'z' to listOf(".....", ".....", "#####", "...#.", "..#..", ".#...", "#####"),
        '0' to listOf(".###.", "#...#", "#..##", "#.#.#", "##..#", "#...#", ".###."),
        '1' to listOf(".#.", "##.", ".#.", ".#.", ".#.", ".#.", "###"),
        '2' to listOf(".###.", "#...#", "....#", "...#.", "..#..", ".#...", "#####"),
        '3' to listOf("####.", "....#", "....#", ".###.", "....#", "....#", "####."),
        '4' to listOf("...#.", "..##.", ".#.#.", "#..#.", "#####", "...#.", "...#."),
        '5' to listOf("#####", "#....", "####.", "....#", "....#", "#...#", ".###."),
        '6' to listOf(".###.", "#....", "#....", "####.", "#...#", "#...#", ".###."),
        '7' to listOf("#####", "....#", "...#.", "..#..", ".#...", ".#...", ".#..."),
        '8' to listOf(".###.", "#...#", "#...#", ".###.", "#...#", "#...#", ".###."),
        '9' to listOf(".###.", "#...#", "#...#", ".####", "....#", "....#", ".###."),
        '.' to listOf(".", ".", ".", ".", ".", ".", "#"),
        ',' to listOf("..", "..", "..", "..", "..", ".#", ".#", "#."),
        '!' to listOf("#", "#", "#", "#", "#", ".", "#"),
        '?' to listOf(".###.", "#...#", "....#", "...#.", "..#..", ".....", "..#.."),
        '\'' to listOf("#", "#", ".", ".", ".", ".", "."),
        '"' to listOf("#.#", "#.#", "...", "...", "...", "...", "..."),
        '-' to listOf("....", "....", "....", "####", "....", "....", "...."),
        ':' to listOf(".", ".", "#", ".", ".", ".", "#"),
        '&' to listOf(".##..", "#..#.", "#.#..", ".#...", "#.#.#", "#..#.", ".##.#"),
        '/' to listOf("....#", "...#.", "...#.", "..#..", ".#...", ".#...", "#...."),
        '(' to listOf(".#", "#.", "#.", "#.", "#.", "#.", ".#"),
        ')' to listOf("#.", ".#", ".#", ".#", ".#", ".#", "#.")
    )

    private val fallback = GLYPHS.getValue('?')

    fun hasGlyph(c: Char): Boolean = c == ' ' || c in GLYPHS

    /** True if every character of [text] has its own glyph, so nothing would draw as '?'. */
    fun canDraw(text: String): Boolean = text.all(::hasGlyph)

    private fun glyph(c: Char): List<String> = GLYPHS[c] ?: fallback

    /** Width in font pixels, without trailing gap. */
    fun measure(text: String): Int {
        if (text.isEmpty()) return 0
        return text.sumOf { advance(it) } - GAP
    }

    fun advance(c: Char): Int = if (c == ' ') SPACE_ADVANCE else glyph(c)[0].length + GAP

    /** Inked pixels of each glyph, packed as (x shl 8) or y, computed once. */
    private val pixelCache = java.util.concurrent.ConcurrentHashMap<Char, IntArray>()

    @PublishedApi
    internal fun pixelsOf(c: Char): IntArray = pixelCache.getOrPut(c) {
        val rows = glyph(c)
        val out = ArrayList<Int>()
        rows.forEachIndexed { y, row -> row.forEachIndexed { x, ch -> if (ch == '#') out += (x shl BYTE) or y } }
        out.toIntArray()
    }

    /** Calls [plot] with every inked pixel of [text], top-left of the first glyph at (0, 0). */
    inline fun forEachPixel(text: String, plot: (Int, Int) -> Unit) {
        var penX = 0
        for (c in text) {
            if (c != ' ') for (packed in pixelsOf(c)) plot(penX + (packed shr BYTE), packed and LOW_BYTE)
            penX += advance(c)
        }
    }

    @PublishedApi
    internal const val BYTE = 8

    @PublishedApi
    internal const val LOW_BYTE = 0xFF
}
