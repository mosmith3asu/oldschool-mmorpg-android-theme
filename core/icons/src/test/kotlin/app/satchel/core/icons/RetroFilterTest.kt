package app.satchel.core.icons

import app.satchel.core.model.IconId
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RetroFilterTest {
    private val black = 0xFF000000.toInt()
    private val red = 0xFFC8352C.toInt()
    private val blue = 0xFF3A7CD0.toInt()
    private val palette = intArrayOf(black, red, blue)

    @Test
    fun snapsToPaletteAndOutlines() {
        val nearlyRed = 0xFFD03020.toInt()
        val out = RetroFilter.apply(intArrayOf(nearlyRed), srcSize = 1, palette = palette)
        assertThat(out).hasLength(9)
        assertThat(out[4]).isEqualTo(red)
        // Edge neighbours become the outline; corners stay transparent.
        listOf(1, 3, 5, 7).forEach { assertThat(out[it]).isEqualTo(black) }
        listOf(0, 2, 6, 8).forEach { assertThat(out[it]).isEqualTo(0) }
    }

    @Test
    fun softAlphaBecomesTransparent() {
        val faint = 0x40FFFFFF
        val out = RetroFilter.apply(intArrayOf(faint), srcSize = 1, palette = palette)
        assertThat(out.all { it == 0 }).isTrue()
    }

    @Test
    fun parsesGimpPalette() {
        val gpl = "GIMP Palette\nName: test\nColumns: 5\n#\n 18  13   9\tink.0\n255 0 0\tred\n"
        assertThat(ArtPalette.parseGpl(gpl).toList()).containsExactly(0xFF120D09.toInt(), 0xFFFF0000.toInt())
    }

    @Test
    fun packageHintsComeBeforeCategories() {
        val catalog = listOf(
            entry("by_category", categories = listOf("android.intent.category.APP_MESSAGING")),
            entry("by_package", packages = listOf("com.example.chat")),
            entry("unrelated")
        )
        val ids = IconSuggester.suggest(catalog, "com.example.chat", setOf("android.intent.category.APP_MESSAGING"))
        assertThat(ids).containsExactly(IconId("by_package"), IconId("by_category")).inOrder()
    }

    private fun entry(id: String, packages: List<String> = emptyList(), categories: List<String> = emptyList()) =
        IconEntry(IconId(id), "items/$id.png", id, IconEntry.Kind.ITEM, "tools", 1, packages, categories)
}
