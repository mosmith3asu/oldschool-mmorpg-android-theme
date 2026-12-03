package app.satchel.core.model

/** Identifies a device user / profile (e.g. the work profile) by its serial number. */
@JvmInline
value class UserKey(val serial: Long)

/** A launchable activity for a given user. */
data class ComponentKey(val packageName: String, val className: String, val user: UserKey)

/** Something that occupies an inventory slot. */
sealed interface HomeItem {
    /** The top-left slot this item is anchored to. */
    val pos: SlotPos

    /** Width in slots. Everything except widgets is 1x1. */
    val spanX: Int get() = 1

    /** Height in slots. */
    val spanY: Int get() = 1

    data class App(override val pos: SlotPos, val component: ComponentKey) : HomeItem

    data class Shortcut(override val pos: SlotPos, val packageName: String, val id: String, val user: UserKey) :
        HomeItem

    data class Widget(
        override val pos: SlotPos,
        val appWidgetId: Int,
        override val spanX: Int,
        override val spanY: Int
    ) : HomeItem {
        init {
            require(spanX in 1..Inventory.COLUMNS) { "spanX must be in 1..4, was $spanX" }
            require(spanY in 1..Inventory.ROWS) { "spanY must be in 1..7, was $spanY" }
        }
    }

    /** A folder. */
    data class Pouch(override val pos: SlotPos, val title: String, val children: List<ComponentKey>) : HomeItem
}

/** A copy of this item anchored at [pos]. */
fun HomeItem.withPos(pos: SlotPos): HomeItem = when (this) {
    is HomeItem.App -> copy(pos = pos)
    is HomeItem.Shortcut -> copy(pos = pos)
    is HomeItem.Widget -> copy(pos = pos)
    is HomeItem.Pouch -> copy(pos = pos)
}

/** True if this item covers the slot at [page] / [index], taking its span into account. */
fun HomeItem.covers(page: Int, index: Int): Boolean {
    if (page != pos.page) return false
    val row = index / Inventory.COLUMNS
    val column = index % Inventory.COLUMNS
    return row in pos.row until pos.row + spanY && column in pos.column until pos.column + spanX
}
