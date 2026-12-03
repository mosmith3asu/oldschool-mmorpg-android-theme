package app.satchel.core.model

/** The home screen is an inventory of [COLUMNS] x [ROWS] slots per page. */
object Inventory {
    const val COLUMNS = 4
    const val ROWS = 7
    const val SLOTS_PER_PAGE = COLUMNS * ROWS
}

/** A slot on an inventory page. [index] is row-major, 0 until [Inventory.SLOTS_PER_PAGE]. */
data class SlotPos(val page: Int, val index: Int) {
    init {
        require(page >= 0) { "page must be >= 0, was $page" }
        require(index in 0 until Inventory.SLOTS_PER_PAGE) { "index must be in 0..27, was $index" }
    }

    val row: Int get() = index / Inventory.COLUMNS
    val column: Int get() = index % Inventory.COLUMNS

    companion object {
        fun of(page: Int, row: Int, column: Int): SlotPos {
            require(row in 0 until Inventory.ROWS) { "row must be in 0..6, was $row" }
            require(column in 0 until Inventory.COLUMNS) { "column must be in 0..3, was $column" }
            return SlotPos(page, row * Inventory.COLUMNS + column)
        }
    }
}
