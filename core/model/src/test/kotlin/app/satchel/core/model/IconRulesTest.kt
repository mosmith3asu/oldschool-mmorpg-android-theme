package app.satchel.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class IconRulesTest {
    private val letter = IconId("sealed_letter")

    @Test
    fun perAppChoiceAlwaysWins() {
        IconStyle.entries.forEach { style ->
            assertThat(IconRules.resolve(IconChoice.Retro, letter, style, autoSuggest = true))
                .isEqualTo(IconChoice.Retro)
        }
    }

    @Test
    fun suggestionUsedForItemStyles() {
        assertThat(IconRules.resolve(null, letter, IconStyle.ITEMS, autoSuggest = true))
            .isEqualTo(IconChoice.Item(letter))
        assertThat(IconRules.resolve(null, letter, IconStyle.ITEMS_AND_RETRO, autoSuggest = true))
            .isEqualTo(IconChoice.Item(letter))
    }

    @Test
    fun appIconStyleIgnoresSuggestions() {
        assertThat(IconRules.resolve(null, letter, IconStyle.APP_ICONS, autoSuggest = true))
            .isEqualTo(IconChoice.AppIcon)
    }

    @Test
    fun withoutSuggestionRetroStyleFiltersAppIcon() {
        assertThat(IconRules.resolve(null, null, IconStyle.ITEMS_AND_RETRO, autoSuggest = true))
            .isEqualTo(IconChoice.Retro)
        assertThat(IconRules.resolve(null, null, IconStyle.ITEMS, autoSuggest = true))
            .isEqualTo(IconChoice.AppIcon)
    }

    @Test
    fun autoSuggestOffKeepsAppIcons() {
        assertThat(IconRules.resolve(null, letter, IconStyle.ITEMS, autoSuggest = false))
            .isEqualTo(IconChoice.AppIcon)
        assertThat(IconRules.resolve(null, letter, IconStyle.ITEMS_AND_RETRO, autoSuggest = false))
            .isEqualTo(IconChoice.Retro)
    }
}
