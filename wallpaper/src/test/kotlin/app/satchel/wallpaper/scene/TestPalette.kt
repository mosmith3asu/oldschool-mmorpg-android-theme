package app.satchel.wallpaper.scene

/** A palette with distinct opaque colours, independent of the generated tokens. */
internal fun testPalette(): GatePalette {
    var next = 0x101010
    fun ramp() = IntArray(GatePalette.RAMP_SIZE) {
        next = (next + 0x070503) and 0xFFFFFF
        next or 0xFF000000.toInt()
    }
    return GatePalette(
        ink = 0xFF000001.toInt(),
        wall = ramp(),
        warm = ramp(),
        slate = ramp(),
        iron = ramp(),
        ember = ramp(),
        red = ramp(),
        gold = ramp(),
        bone = ramp()
    )
}
