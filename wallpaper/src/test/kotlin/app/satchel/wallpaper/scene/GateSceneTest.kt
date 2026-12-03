package app.satchel.wallpaper.scene

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class GateSceneTest {
    private val palette = testPalette()

    @Test
    fun everyPixelIsOpaque() {
        listOf(120 to 267, 120 to 214, 120 to 240).forEach { (w, h) ->
            val scene = GateScene(w, h, palette)
            scene.step()
            scene.render()
            assertThat(scene.pixels.all { it ushr 24 == 0xFF }).isTrue()
        }
    }

    @Test
    fun sameSeedDrawsTheSameFrame() {
        val a = GateScene(120, 267, palette, seed = 3).apply { repeat(5) { step() }; render() }
        val b = GateScene(120, 267, palette, seed = 3).apply { repeat(5) { step() }; render() }
        assertThat(a.pixels).isEqualTo(b.pixels)
    }

    @Test
    fun flamesAnimate() {
        val scene = GateScene(120, 267, palette)
        val before = scene.pixels.copyOf()
        scene.step()
        scene.render()
        assertThat(scene.pixels).isNotEqualTo(before)
    }

    @Test
    fun playNowBoxIsCentredOnTheSensor() {
        val layout = GateLayout(120, 267, sensorX = 0.5f, sensorY = 0.875f)
        assertThat(layout.boxCenterY).isEqualTo(234)
        assertThat(layout.boxCenterX).isEqualTo(60)
        assertThat(layout.boxTop).isLessThan(layout.boxCenterY)
        assertThat(layout.boxBottom).isGreaterThan(layout.boxCenterY)
        assertThat(layout.panelTop).isLessThan(layout.greetingY)
        assertThat(layout.greetingY).isLessThan(layout.boxTop)
    }

    @Test
    fun panelNeverLeavesTheScreen() {
        listOf(0f to 0f, 1f to 1f, 0.5f to 0.99f, 0.05f to 0.6f).forEach { (x, y) ->
            val layout = GateLayout(120, 267, x, y)
            assertThat(layout.panelTop).isAtLeast(layout.safeZoneBottom)
            assertThat(layout.panelBottom).isAtMost(267)
            assertThat(layout.panelLeft).isAtLeast(0)
            assertThat(layout.panelRight).isAtMost(120)
        }
    }

    @Test
    fun movingTheSensorMovesThePanel() {
        val scene = GateScene(120, 267, palette, sensorY = 0.875f)
        val low = scene.layout.panelTop
        scene.moveSensor(0.5f, 0.7f)
        assertThat(scene.layout.panelTop).isLessThan(low)
    }

    @Test
    fun clockSafeZoneHasNoPanelOrTitle() {
        val layout = GateLayout(120, 267, 0.5f, GateLayout.MIN_Y)
        assertThat(layout.titleTop).isAtLeast(layout.safeZoneBottom)
        assertThat(layout.panelTop).isAtLeast(layout.safeZoneBottom)
    }

    @Test
    fun textFitsItsPlaces() {
        val layout = GateLayout(120, 267, 0.5f, 0.875f)
        val scale = 9
        val words = GateWords("Welcome, adventurer of the realm", "Touch the sensor to play", "Play Now")
        val runs = GateText.runs(layout, scale, words, palette)
        assertThat(runs).hasSize(3)
        runs.forEach { run ->
            val w = PixelFont.measure(run.text) * run.pixel
            assertThat(run.left).isAtLeast(0)
            assertThat(run.left + w).isAtMost(120 * scale)
        }
        val title = runs[0]
        assertThat(title.left).isAtLeast(layout.titleLeft * scale)
        assertThat(title.left + PixelFont.measure(title.text) * title.pixel).isAtMost(layout.titleRight * scale)
    }

    @Test
    fun blankTextIsSkipped() {
        val layout = GateLayout(120, 267, 0.5f, 0.875f)
        val runs = GateText.runs(layout, 9, GateWords(" ", "Hi", "Play Now"), palette)
        assertThat(runs.map { it.text }).containsExactly("Hi", "Play Now")
    }

    @Test
    fun litPaletteIsWarmer() {
        val lit = palette.lit()
        assertThat(lit.wall[2]).isEqualTo(palette.warm[3])
        assertThat(lit.ember).isEqualTo(palette.ember)
    }

    @Test
    fun settingsClampToDrawableRange() {
        val clamped = GateSettings(sensorX = -1f, sensorY = 2f, title = "x".repeat(99)).clamped()
        assertThat(clamped.sensorX).isEqualTo(GateLayout.MIN_X)
        assertThat(clamped.sensorY).isEqualTo(GateLayout.MAX_Y)
        assertThat(clamped.title).hasLength(GateSettings.MAX_TITLE)
        assertThat(SensorPreset.byId("nope")).isEqualTo(SensorPreset.DEFAULT)
    }
}
