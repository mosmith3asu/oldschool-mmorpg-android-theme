package app.satchel.core.data

import app.satchel.core.database.IconOverrideEntity
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.IconChoice
import app.satchel.core.model.IconId
import app.satchel.core.model.IconStyle
import app.satchel.core.model.UserKey
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class IconChoicesTest {
    private val chat = ComponentKey("com.example.chat", "Main", UserKey(0))
    private val other = ComponentKey("com.example.other", "Main", UserKey(0))
    private val messaging = "android.intent.category.APP_MESSAGING"

    private val choices = IconChoices(
        categoriesByPackage = mapOf(chat.packageName to setOf(messaging)),
        suggest = { _, categories -> if (messaging in categories) listOf(IconId("sealed_letter")) else emptyList() }
    )

    @Test
    fun suggestedIconFollowsTheAppsCategory() {
        assertThat(choices.resolve(chat)).isEqualTo(IconChoice.Item(IconId("sealed_letter")))
        assertThat(choices.resolve(other)).isEqualTo(IconChoice.AppIcon)
        assertThat(choices.copy(style = IconStyle.ITEMS_AND_RETRO).resolve(other)).isEqualTo(IconChoice.Retro)
    }

    @Test
    fun perAppPickWins() {
        val picked = choices.copy(overrides = mapOf(chat to IconChoice.AppIcon))
        assertThat(picked.resolve(chat)).isEqualTo(IconChoice.AppIcon)
    }

    @Test
    fun overridesRoundTripThroughRows() {
        listOf(IconChoice.Item(IconId("hourglass")), IconChoice.AppIcon, IconChoice.Retro).forEach { choice ->
            val row = choice.toEntity(chat)
            assertThat(row.component()).isEqualTo(chat)
            assertThat(row.toChoice()).isEqualTo(choice)
        }
    }

    @Test
    fun badRowsAreSkipped() {
        val base = IconOverrideEntity("p", "c", 0, IconOverrideEntity.KIND_ITEM, "Not An Id")
        assertThat(base.toChoice()).isNull()
        assertThat(base.copy(kind = "hologram").toChoice()).isNull()
    }
}
