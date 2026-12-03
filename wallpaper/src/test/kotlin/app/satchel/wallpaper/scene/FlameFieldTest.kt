package app.satchel.wallpaper.scene

import com.google.common.truth.Truth.assertThat
import kotlin.random.Random
import org.junit.Test

class FlameFieldTest {
    @Test
    fun heatStaysInRange() {
        val field = FlameField(width = 22, height = 36, random = Random(7))
        repeat(200) { field.step() }
        assertThat(field.heat.all { it in 0..FlameField.MAX_HEAT }).isTrue()
    }

    @Test
    fun flamesRiseHalfwayUp() {
        val field = FlameField(width = 22, height = 36, random = Random(1))
        repeat(60) { field.step() }
        val midRowHeat = (0 until field.width).sumOf { field.heatAt(it, field.height / 2) }
        assertThat(midRowHeat).isGreaterThan(0)
    }

    @Test
    fun flameTapersAtTheEdges() {
        val field = FlameField(width = 22, height = 36, random = Random(3))
        field.step()
        val base = field.height - 1
        assertThat(field.heatAt(0, base)).isLessThan(field.heatAt(field.width / 2, base))
    }

    @Test
    fun topRowStaysMostlyCold() {
        val field = FlameField(width = 22, height = 36, random = Random(5))
        repeat(100) { field.step() }
        val top = (0 until field.width).sumOf { field.heatAt(it, 0) }
        val base = (0 until field.width).sumOf { field.heatAt(it, field.height - 1) }
        assertThat(top).isLessThan(base / 4)
    }

    @Test
    fun embersStayNearTheFire() {
        val embers = Embers(Random(9))
        repeat(200) { embers.step(originX = 50, originY = 100, spread = 4) }
        embers.forEach { x, y, life ->
            assertThat(life).isGreaterThan(0)
            assertThat(y).isAtMost(100)
            assertThat(x).isIn(30..70)
        }
    }
}
