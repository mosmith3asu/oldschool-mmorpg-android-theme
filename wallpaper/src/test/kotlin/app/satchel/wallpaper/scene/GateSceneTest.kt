package app.satchel.wallpaper.scene

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class GateSceneTest {
    private val palette = testPalette()

    @Test
    fun everyPixelIsOpaque() {
        listOf(120 to 267, 120 to 214, 120 to 240, 100 to 100).forEach { (w, h) ->
            val scene = GateScene(w, h, palette)
            scene.step()
            scene.render()
            assertThat(scene.pixels.all { it ushr 24 == 0xFF }).isTrue()
        }
    }

    @Test
    fun sameSeedDrawsTheSameFrame() {
        val a = GateScene(120, 267, palette, seed = 3).apply {
            repeat(5) { step() }
            render()
        }
        val b = GateScene(120, 267, palette, seed = 3).apply {
            repeat(5) { step() }
            render()
        }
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
    fun sensorSitsInThePlayNowBoxUnderTheWords() {
        val layout = GateLayout(120, 267, sensorX = 0.5f, sensorY = 0.875f)
        assertThat(layout.sensorArtX).isEqualTo(60)
        assertThat(layout.sensorArtY).isEqualTo(234)
        assertThat(layout.panelLeft).isEqualTo(60 - GateLayout.PANEL_ANCHOR_X)
        assertThat(layout.panelTop).isEqualTo(234 - GateLayout.PANEL_ANCHOR_Y)
        assertThat(layout.sensorArtY).isIn(layout.boxTop until layout.boxBottom)
        assertThat(layout.greetingTop).isLessThan(layout.boxTop.toFloat())
        assertThat(layout.playNowTop).isGreaterThan(layout.boxTop.toFloat())
        assertThat(layout.playNowTop + PixelFont.LINE_HEIGHT).isLessThan(layout.sensorArtY.toFloat())
        assertThat(layout.swipeUpTop.toInt()).isIn(layout.boxTop until layout.boxBottom)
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
    fun textFitsThePanel() {
        val layout = GateLayout(120, 267, 0.5f, 0.875f)
        val scale = 9
        val words = GateWords("Welcome to the realm of Satchel", "Play Now")
        val runs = GateText.runs(layout, scale, words, palette)
        assertThat(runs).hasSize(2)
        runs.forEach { run ->
            val w = PixelFont.measure(run.text) * run.pixel
            assertThat(run.left).isAtLeast(layout.panelLeft * scale)
            assertThat(run.left + w).isAtMost(layout.panelRight * scale)
        }
    }

    @Test
    fun wordmarkIsCentredBelowTheClock() {
        val layout = GateLayout(120, 267, 0.5f, 0.875f)
        val scale = 9
        val words = GateWords("Welcome to Satchel", "Play Now", wordmark = "Satchel")
        val mark = GateText.runs(layout, scale, words, palette).first { it.text == "Satchel" }
        val w = PixelFont.measure(mark.text) * mark.pixel
        val capHeight = PixelFont.CAP_HEIGHT * mark.pixel
        assertThat(mark.left + w / 2).isWithin(mark.pixel).of(60 * scale)
        assertThat(mark.top).isAtLeast(layout.safeZoneBottom * scale)
        assertThat(mark.top + capHeight).isLessThan(layout.panelTop * scale)
        assertThat(capHeight.toFloat() / scale).isWithin(1.5f).of(GateText.WORDMARK_HEIGHT)
        assertThat(mark.shadows.map { it.color }).containsExactly(palette.gold[0], palette.ink).inOrder()
    }

    @Test
    fun swipeUpShowsOnlyWhenGiven() {
        val layout = GateLayout(120, 267, 0.5f, 0.78f)
        val withLine = GateText.runs(layout, 9, GateWords("Hi", "Play Now", swipeUp = "Swipe up to play"), palette)
        val without = GateText.runs(layout, 9, GateWords("Hi", "Play Now"), palette)
        assertThat(withLine.map { it.text }).contains("Swipe up to play")
        assertThat(without.map { it.text }).containsExactly("Hi", "Play Now")
    }

    @Test
    fun narrowSceneCentresThePanel() {
        val layout = GateLayout(100, 100, 0.2f, 0.875f)
        assertThat(layout.sensorArtX).isEqualTo(50)
    }

    @Test
    fun blankGreetingIsSkipped() {
        val layout = GateLayout(120, 267, 0.5f, 0.875f)
        val runs = GateText.runs(layout, 9, GateWords(" ", "Play Now"), palette)
        assertThat(runs.map { it.text }).containsExactly("Play Now")
    }

    @Test
    fun litPaletteIsWarmer() {
        val lit = palette.lit()
        assertThat(lit.wall[2]).isEqualTo(palette.warm[3])
        assertThat(lit.slate).isEqualTo(palette.slate)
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
