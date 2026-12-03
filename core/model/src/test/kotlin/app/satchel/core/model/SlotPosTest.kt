package app.satchel.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

class SlotPosTest {
    @Test
    fun inventoryIsFourBySeven() {
        assertThat(Inventory.SLOTS_PER_PAGE).isEqualTo(28)
    }

    @Test
    fun indexMapsToRowAndColumnRowMajor() {
        val pos = SlotPos(page = 0, index = 9)
        assertThat(pos.row).isEqualTo(2)
        assertThat(pos.column).isEqualTo(1)
    }

    @Test
    fun ofRoundTripsEverySlot() {
        for (row in 0 until Inventory.ROWS) {
            for (column in 0 until Inventory.COLUMNS) {
                val pos = SlotPos.of(page = 1, row = row, column = column)
                assertThat(pos.row).isEqualTo(row)
                assertThat(pos.column).isEqualTo(column)
            }
        }
    }

    @Test
    fun rejectsOutOfRangeIndex() {
        assertThrows(IllegalArgumentException::class.java) { SlotPos(page = 0, index = 28) }
        assertThrows(IllegalArgumentException::class.java) { SlotPos(page = 0, index = -1) }
        assertThrows(IllegalArgumentException::class.java) { SlotPos(page = -1, index = 0) }
    }
}
