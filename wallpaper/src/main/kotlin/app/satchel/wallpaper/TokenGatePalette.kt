package app.satchel.wallpaper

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
        wall = ramp(RampFieldstone0, RampFieldstone1, RampFieldstone2, RampFieldstone3, RampFieldstone4),
        warm = ramp(RampStone0, RampStone1, RampStone2, RampStone3, RampStone4),
        slate = ramp(RampGranite0, RampGranite1, RampGranite2, RampGranite3, RampGranite4),
        iron = ramp(RampIron0, RampIron1, RampIron2, RampIron3, RampIron4),
        ember = ramp(RampEmber0, RampEmber1, RampEmber2, RampEmber3, RampEmber4),
        red = ramp(RampRed0, RampRed1, RampRed2, RampRed3, RampRed4),
        gold = ramp(RampGold0, RampGold1, RampGold2, RampGold3, RampGold4),
        bone = ramp(RampBone0, RampBone1, RampBone2, RampBone3, RampBone4)
    )
}

private fun ramp(vararg colors: androidx.compose.ui.graphics.Color): IntArray =
    IntArray(colors.size) { colors[it].toArgb() }
