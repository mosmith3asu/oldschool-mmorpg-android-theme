package app.satchel.wallpaper.scene

/**
 * The colours the gate scene may use, as ARGB ints. Each ramp runs dark (0) to light (4),
 * exactly like the `ramp.*` design tokens it is built from (see `tokenGatePalette`), so a
 * palette change in `design/tokens/base.json` restyles the gate with no code change.
 */
@Suppress("LongParameterList") // One parameter per ramp the scene uses; grouping them would hide which is which.
class GatePalette(
    val ink: Int,
    /** Brick hall, columns, passage and floor (`fieldstone`). */
    val wall: IntArray,
    /** Bricks warmed by the braziers (`stone`). */
    val warm: IntArray,
    /** The login panel's marbled slate (`granite`). */
    val slate: IntArray,
    val iron: IntArray,
    val ember: IntArray,
    val red: IntArray,
    val gold: IntArray,
    val bone: IntArray
) {
    init {
        listOf(wall, warm, slate, iron, ember, red, gold, bone).forEach {
            require(it.size == RAMP_SIZE) { "Every ramp needs $RAMP_SIZE steps" }
        }
    }

    /**
     * The same palette as lit by fire: cool stone becomes warm stone and iron catches the glow.
     * The scene dithers between this and the normal palette to make the torchlight flicker.
     */
    fun lit(): GatePalette = GatePalette(
        ink = ink,
        wall = IntArray(RAMP_SIZE) { warm[(it + 1).coerceAtMost(RAMP_SIZE - 1)] },
        warm = IntArray(RAMP_SIZE) { warm[(it + 1).coerceAtMost(RAMP_SIZE - 1)] },
        slate = slate,
        iron = IntArray(RAMP_SIZE) { iron[(it + 1).coerceAtMost(RAMP_SIZE - 1)] },
        ember = ember,
        red = red,
        gold = gold,
        bone = bone
    )

    companion object {
        const val RAMP_SIZE = 5
    }
}
