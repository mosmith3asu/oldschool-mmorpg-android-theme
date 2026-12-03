package app.satchel.wallpaper.scene

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class GateTextTest {
    private val layout = GateLayout(120, 267, sensorX = 0.5f, sensorY = 0.875f)
    private val scale = 9

    private fun runs(words: GateWords) = GateText.runs(layout, scale, words, testPalette())

    @Test
    fun latinTextUsesThePixelFont() {
        val runs = runs(GateWords("Welcome back", "Play Now", wordmark = "My Gate"))
        assertThat(runs).hasSize(3)
        runs.forEach { assertThat(it.pixelFont).isTrue() }
    }

    @Test
    fun textThePixelFontCantDrawFallsBackToTheSystemFont() {
        val runs = runs(GateWords("Bienvenue à vous", "Играть", wordmark = "門"))
        assertThat(runs).hasSize(3)
        runs.forEach { assertThat(it.pixelFont).isFalse() }
    }

    @Test
    fun fallbackKeepsTheSameCentreAndAWidthLimit() {
        val run = runs(GateWords("", "Играть")).single()
        assertThat(run.centreX).isEqualTo(layout.sensorArtX * scale)
        assertThat(run.maxWidth).isEqualTo((GateLayout.PANEL_W - 2 * GateLayout.TEXT_INSET) * scale)
    }
}
