package app.satchel.wallpaper

import com.google.common.truth.Truth.assertThat
import kotlin.random.Random
import org.junit.Test

class FlameFieldTest {
    @Test
    fun bottomRowStaysAtMaxHeat() {
        val field = FlameField(width = 7, height = 14, random = Random(42))
        repeat(50) { field.step() }
        for (x in 0 until field.width) assertThat(field.heatAt(x, field.height - 1)).isEqualTo(FlameField.MAX_HEAT)
    }

    @Test
    fun heatStaysInRange() {
        val field = FlameField(width = 7, height = 14, random = Random(7))
        repeat(200) { field.step() }
        assertThat(field.heat.all { it in 0..FlameField.MAX_HEAT }).isTrue()
    }

    @Test
    fun flamesRiseAboveTheBase() {
        val field = FlameField(width = 7, height = 14, random = Random(1))
        repeat(20) { field.step() }
        val secondRowHeat = (0 until field.width).sumOf { field.heatAt(it, field.height - 2) }
        assertThat(secondRowHeat).isGreaterThan(0)
    }

    @Test
    fun sceneRendersEveryPixel() {
        val scene = LoginGateScene(width = 108, height = 234)
        scene.step()
        scene.render()
        assertThat(scene.pixels.none { it == 0 }).isTrue()
    }
}
