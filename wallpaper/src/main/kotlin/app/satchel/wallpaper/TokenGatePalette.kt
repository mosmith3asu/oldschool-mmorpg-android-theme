package app.satchel.wallpaper

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import app.satchel.core.designsystem.SatchelPalette
import app.satchel.wallpaper.scene.GatePalette

/**
 * The gate palette built from the generated design tokens (design/tokens/base.json, ADR 0008),
 * so restyling the ramps restyles the gate. Scene roles map onto ramps here and nowhere else.
 */
fun tokenGatePalette(): GatePalette = with(SatchelPalette) {
    GatePalette(
        ink = RampInk0.toArgb(),
        wall = ramp(listOf(RampFieldstone0, RampFieldstone1, RampFieldstone2, RampFieldstone3, RampFieldstone4)),
        warm = ramp(listOf(RampStone0, RampStone1, RampStone2, RampStone3, RampStone4)),
        slate = ramp(listOf(RampGranite0, RampGranite1, RampGranite2, RampGranite3, RampGranite4)),
        iron = ramp(listOf(RampIron0, RampIron1, RampIron2, RampIron3, RampIron4)),
        ember = ramp(listOf(RampEmber0, RampEmber1, RampEmber2, RampEmber3, RampEmber4)),
        red = ramp(listOf(RampRed0, RampRed1, RampRed2, RampRed3, RampRed4)),
        gold = ramp(listOf(RampGold0, RampGold1, RampGold2, RampGold3, RampGold4)),
        bone = ramp(listOf(RampBone0, RampBone1, RampBone2, RampBone3, RampBone4))
    )
}

/** Colour is a value class, so it can't be a vararg; the five steps come as a list. */
private fun ramp(colors: List<Color>): IntArray = IntArray(colors.size) { colors[it].toArgb() }
