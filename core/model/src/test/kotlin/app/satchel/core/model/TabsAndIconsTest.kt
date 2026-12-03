package app.satchel.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

class TabsAndIconsTest {
    @Test
    fun barHasSevenTabs() {
        val slot = TabSlot(Bar.TOP, index = 6, target = TabTarget.Empty)
        assertThat(slot.index).isEqualTo(6)
        assertThrows(IllegalArgumentException::class.java) {
            TabSlot(Bar.BOTTOM, index = 7, target = TabTarget.Empty)
        }
    }

    @Test
    fun iconIdMustBeSnakeCase() {
        assertThat(IconId("sealed_letter").value).isEqualTo("sealed_letter")
        assertThrows(IllegalArgumentException::class.java) { IconId("Sealed Letter") }
        assertThrows(IllegalArgumentException::class.java) { IconId("") }
    }

    @Test
    fun widgetSpanMustFitTheGrid() {
        assertThrows(IllegalArgumentException::class.java) {
            HomeItem.Widget(SlotPos(0, 0), appWidgetId = 1, spanX = 5, spanY = 1)
        }
    }
}
