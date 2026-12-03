package app.satchel.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class InventoryGridTest {
    private val user = UserKey(0)
    private fun app(name: String, page: Int = 0, index: Int) =
        HomeItem.App(SlotPos(page, index), ComponentKey("pkg.$name", "$name.Main", user))

    private fun widget(index: Int, spanX: Int, spanY: Int, page: Int = 0) =
        HomeItem.Widget(SlotPos(page, index), appWidgetId = 7, spanX = spanX, spanY = spanY)

    @Test
    fun moveToEmptySlotMovesTheItem() {
        val a = app("a", index = 0)
        val result = InventoryGrid(listOf(a)).move(SlotPos(0, 0), SlotPos(0, 5))
        assertThat(result).containsExactly(a.copy(pos = SlotPos(0, 5)))
    }

    @Test
    fun dropOnAnotherItemSwapsThem() {
        val a = app("a", index = 0)
        val b = app("b", index = 3)
        val result = InventoryGrid(listOf(a, b)).move(SlotPos(0, 0), SlotPos(0, 3))
        assertThat(result).containsExactly(a.copy(pos = SlotPos(0, 3)), b.copy(pos = SlotPos(0, 0)))
    }

    @Test
    fun moveAcrossPagesSwapsToo() {
        val a = app("a", index = 0)
        val b = app("b", page = 1, index = 27)
        val result = InventoryGrid(listOf(a, b)).move(SlotPos(0, 0), SlotPos(1, 27))
        assertThat(result).containsExactly(a.copy(pos = SlotPos(1, 27)), b.copy(pos = SlotPos(0, 0)))
    }

    @Test
    fun cannotDropAnAppOntoAWidget() {
        val a = app("a", index = 0)
        val w = widget(index = 8, spanX = 4, spanY = 2)
        assertThat(InventoryGrid(listOf(a, w)).move(SlotPos(0, 0), SlotPos(0, 13))).isNull()
    }

    @Test
    fun widgetCoversItsSpan() {
        val grid = InventoryGrid(listOf(widget(index = 8, spanX = 4, spanY = 2)))
        assertThat(grid.itemAt(SlotPos(0, 15))).isNotNull()
        assertThat(grid.itemAt(SlotPos(0, 16))).isNull()
        assertThat(grid.itemAt(SlotPos(0, 7))).isNull()
    }

    @Test
    fun widgetMovesOnlyIntoFreeAreaThatFits() {
        val w = widget(index = 0, spanX = 2, spanY = 2)
        val blocker = app("b", index = 10)
        val grid = InventoryGrid(listOf(w, blocker))
        // Overlapping its own old area is fine.
        assertThat(grid.move(SlotPos(0, 5), SlotPos(0, 4))).isNotNull()
        // Would cover slot 10.
        assertThat(grid.move(SlotPos(0, 0), SlotPos(0, 5))).isNull()
        // Would hang off the right edge.
        assertThat(grid.move(SlotPos(0, 0), SlotPos(0, 3))).isNull()
        // Would hang off the bottom.
        assertThat(grid.move(SlotPos(0, 0), SlotPos(0, 24))).isNull()
    }

    @Test
    fun firstFreeSkipsOccupiedAndWidgetSlots() {
        val grid = InventoryGrid(listOf(app("a", index = 0), widget(index = 4, spanX = 4, spanY = 1)))
        assertThat(grid.firstFree(pageCount = 1)).isEqualTo(SlotPos(0, 1))
        assertThat(grid.firstFree(spanX = 4, pageCount = 1)).isEqualTo(SlotPos(0, 8))
        assertThat(grid.firstFree(spanX = 4, spanY = 7, pageCount = 1)).isNull()
        assertThat(grid.firstFree(spanX = 4, spanY = 7, pageCount = 2)).isEqualTo(SlotPos(1, 0))
    }

    @Test
    fun addRejectsOverlap() {
        val grid = InventoryGrid(listOf(app("a", index = 5)))
        assertThat(grid.add(widget(index = 4, spanX = 2, spanY = 1))).isNull()
        assertThat(grid.add(app("b", index = 6))).hasSize(2)
    }

    @Test
    fun removePageShiftsLaterPagesAndRefusesNonEmpty() {
        val a = app("a", page = 0, index = 0)
        val c = app("c", page = 2, index = 4)
        val grid = InventoryGrid(listOf(a, c))
        assertThat(grid.removePage(0)).isNull()
        assertThat(grid.removePage(1)).containsExactly(a, c.copy(pos = SlotPos(1, 4)))
    }

    @Test
    fun withAppsAddedFillsFreeSlotsWithoutDuplicates() {
        val a = app("a", index = 0)
        val grid = InventoryGrid(listOf(a))
        val result = grid.withAppsAdded(listOf(a.component, app("b", index = 0).component), pageCount = 1)
        assertThat(result).containsExactly(a, app("b", index = 1))
    }

    @Test
    fun defaultTabsFollowTheReferenceLayout() {
        val tabs = DefaultTabs.resolve { null }
        assertThat(tabs).hasSize(TabSlot.TABS_PER_BAR * 2)
        assertThat(tabs.first { it.bar == Bar.TOP && it.index == 3 }.target)
            .isEqualTo(TabTarget.Panel(PanelId.INVENTORY))
        // Every default tab is a panel or action (reference layout), so none needs a default app.
        assertThat(tabs.map { it.target }).doesNotContain(TabTarget.Empty)
        assertThat(tabs.first { it.bar == Bar.BOTTOM && it.index == 3 }.target)
            .isEqualTo(TabTarget.Action(ActionId.GATE_SETUP))
    }
}
