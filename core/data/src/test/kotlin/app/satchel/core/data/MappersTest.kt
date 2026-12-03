package app.satchel.core.data

import app.satchel.core.database.HomeItemEntity
import app.satchel.core.database.TabEntity
import app.satchel.core.model.ActionId
import app.satchel.core.model.Bar
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.HomeItem
import app.satchel.core.model.PanelId
import app.satchel.core.model.SlotPos
import app.satchel.core.model.TabSlot
import app.satchel.core.model.TabTarget
import app.satchel.core.model.UserKey
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MappersTest {
    private val component = ComponentKey("com.example", "com.example.Main", UserKey(10))

    @Test
    fun homeItemsRoundTrip() {
        val items = listOf(
            HomeItem.App(SlotPos(0, 3), component),
            HomeItem.Widget(SlotPos(1, 8), appWidgetId = 42, spanX = 4, spanY = 2),
            HomeItem.Shortcut(SlotPos(2, 0), "com.example", "compose", UserKey(0))
        )
        items.forEach { assertThat(it.toEntity().toModel()).isEqualTo(it) }
    }

    @Test
    fun invalidRowsAreSkippedNotFatal() {
        assertThat(HomeItemEntity(page = 0, slotIndex = 99, type = HomeItemEntity.TYPE_APP).toModel()).isNull()
        assertThat(HomeItemEntity(page = 0, slotIndex = 0, type = "from_the_future").toModel()).isNull()
        assertThat(HomeItemEntity(page = 0, slotIndex = 0, type = HomeItemEntity.TYPE_APP).toModel()).isNull()
        val badSpan = HomeItemEntity(0, 0, HomeItemEntity.TYPE_WIDGET, appWidgetId = 1, spanX = 9, spanY = 1)
        assertThat(badSpan.toModel()).isNull()
    }

    @Test
    fun tabsRoundTrip() {
        val tabs = listOf(
            TabSlot(Bar.TOP, 3, TabTarget.Panel(PanelId.INVENTORY)),
            TabSlot(Bar.TOP, 4, TabTarget.Action(ActionId.SEARCH)),
            TabSlot(Bar.BOTTOM, 1, TabTarget.LaunchApp(component)),
            TabSlot(Bar.BOTTOM, 6, TabTarget.Empty)
        )
        tabs.forEach { assertThat(it.toEntity().toModel()).isEqualTo(it) }
    }

    @Test
    fun unknownPanelBecomesEmptyTab() {
        val row = TabEntity("TOP", 0, TabEntity.KIND_PANEL, value = "DRAGONS")
        assertThat(row.toModel()?.target).isEqualTo(TabTarget.Empty)
        assertThat(TabEntity("SIDE", 0, TabEntity.KIND_EMPTY).toModel()).isNull()
    }
}
