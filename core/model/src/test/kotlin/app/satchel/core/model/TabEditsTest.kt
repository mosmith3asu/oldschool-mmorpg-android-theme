package app.satchel.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TabEditsTest {
    private val tabs = DefaultTabs.resolve { null }

    @Test
    fun orderedFillsMissingTabsWithEmpty() {
        val ordered = TabEdits.ordered(emptyList())
        assertThat(ordered).hasSize(TabEdits.TAB_COUNT)
        assertThat(ordered.map { it.target }.distinct()).containsExactly(TabTarget.Empty)
        assertThat(ordered.first().bar).isEqualTo(Bar.TOP)
        assertThat(ordered.last()).isEqualTo(TabSlot(Bar.BOTTOM, 6, TabTarget.Empty))
    }

    @Test
    fun assignChangesOnlyThatTab() {
        val result = TabEdits.assign(tabs, Bar.BOTTOM, 2, TabTarget.Action(ActionId.WALLPAPER))
        assertThat(result.single { it.bar == Bar.BOTTOM && it.index == 2 }.target)
            .isEqualTo(TabTarget.Action(ActionId.WALLPAPER))
        assertThat(result.filterNot { it.bar == Bar.BOTTOM && it.index == 2 })
            .isEqualTo(TabEdits.ordered(tabs).filterNot { it.bar == Bar.BOTTOM && it.index == 2 })
    }

    @Test
    fun moveSwapsWithNeighbour() {
        val result = TabEdits.move(tabs, Bar.TOP, 0, 1)!!
        assertThat(result[0].target).isEqualTo(TabTarget.Panel(PanelId.STATS))
        assertThat(result[1].target).isEqualTo(TabTarget.Action(ActionId.QUICK_SETTINGS))
    }

    @Test
    fun moveCrossesFromTopToBottomBar() {
        val result = TabEdits.move(tabs, Bar.TOP, 6, 1)!!
        assertThat(result.single { it.bar == Bar.BOTTOM && it.index == 0 }.target)
            .isEqualTo(TabEdits.ordered(tabs)[6].target)
        assertThat(result.single { it.bar == Bar.TOP && it.index == 6 }.target)
            .isEqualTo(TabTarget.Panel(PanelId.COMPANIONS))
    }

    @Test
    fun moveOffEitherEndIsRefused() {
        assertThat(TabEdits.move(tabs, Bar.TOP, 0, -1)).isNull()
        assertThat(TabEdits.move(tabs, Bar.BOTTOM, 6, 1)).isNull()
    }
}
