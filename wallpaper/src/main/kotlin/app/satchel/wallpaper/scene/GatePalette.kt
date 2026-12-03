package app.satchel.wallpaper.scene

/**
 * The colours the gate scene may use, as ARGB ints. Each ramp runs dark (0) to light (4),
 * exactly like the `ramp.*` design tokens it is built from (see `TokenGatePalette`), so a
 * palette change in `design/tokens/base.json` restyles the gate with no code change.
 */
class GatePalette(
    val ink: Int,
    /** Brick wall, columns and the login panel. */
    val wall: IntArray,
    /** Warm stone: the wall where the braziers light it. */
    val warm: IntArray,
    val iron: IntArray,
    val ember: IntArray,
    val red: IntArray,
    val gold: IntArray,
    val bone: IntArray,
    /** Light at the far end of the passage. */
    val mist: IntArray
) {
    init {
        listOf(wall, warm, iron, ember, red, gold, bone, mist).forEach {
            require(it.size == RAMP_SIZE) { "Every ramp needs $RAMP_SIZE steps" }
        }
    }

    /**
     * The same palette as lit by fire: the wall and iron shift to warmer, lighter steps.
     * The scene dithers between this and the normal palette to fake flickering torchlight.
     */
    fun lit(): GatePalette = GatePalette(
        ink = warm[0],
        wall = IntArray(RAMP_SIZE) { warm[(it + 1).coerceAtMost(RAMP_SIZE - 1)] },
        warm = warm,
        iron = IntArray(RAMP_SIZE) { if (it < 2) warm[it + 1] else iron[it] },
        ember = ember,
        red = red,
        gold = gold,
        bone = bone,
        mist = mist
    )

    companion object {
        const val RAMP_SIZE = 5
    }
}
