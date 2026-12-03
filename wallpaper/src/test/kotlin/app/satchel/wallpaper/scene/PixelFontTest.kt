package app.satchel.wallpaper.scene

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PixelFontTest {
    private val alphabet = ('A'..'Z') + ('a'..'z') + ('0'..'9') + ".,!?'\"-:&/()".toList()

    @Test
    fun hasEveryCharacterTheGateNeeds() {
        alphabet.forEach { assertThat(PixelFont.hasGlyph(it)).isTrue() }
        assertThat(PixelFont.hasGlyph(' ')).isTrue()
    }

    @Test
    fun glyphsStayInsideTheirCell() {
        alphabet.forEach { c ->
            var maxY = -1
            var maxX = -1
            PixelFont.forEachPixel(c.toString()) { x, y ->
                maxX = maxOf(maxX, x)
                maxY = maxOf(maxY, y)
            }
            assertThat(maxY).isLessThan(PixelFont.LINE_HEIGHT)
            assertThat(maxX).isLessThan(PixelFont.advance(c))
            assertThat(maxX).isAtLeast(0) // every glyph has ink
        }
    }

    @Test
    fun measureAddsAdvancesWithoutTrailingGap() {
        assertThat(PixelFont.measure("")).isEqualTo(0)
        assertThat(PixelFont.measure("A")).isEqualTo(5)
        assertThat(PixelFont.measure("AA")).isEqualTo(11)
        assertThat(PixelFont.measure("A A")).isEqualTo(14)
    }

    @Test
    fun unknownCharactersDrawAsQuestionMark() {
        assertThat(PixelFont.hasGlyph('é')).isFalse()
        assertThat(PixelFont.measure("é")).isEqualTo(PixelFont.measure("?"))
    }
}
