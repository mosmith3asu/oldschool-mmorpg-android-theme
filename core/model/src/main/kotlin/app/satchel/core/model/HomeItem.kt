package app.satchel.core.model

/** Identifies a device user / profile (e.g. the work profile) by its serial number. */
@JvmInline
value class UserKey(val serial: Long)

/** A launchable activity for a given user. */
data class ComponentKey(val packageName: String, val className: String, val user: UserKey)

/** Something that occupies an inventory slot. */
sealed interface HomeItem {
    val pos: SlotPos

    data class App(override val pos: SlotPos, val component: ComponentKey) : HomeItem

    data class Shortcut(override val pos: SlotPos, val packageName: String, val id: String, val user: UserKey) :
        HomeItem

    data class Widget(override val pos: SlotPos, val appWidgetId: Int, val spanX: Int, val spanY: Int) : HomeItem {
        init {
            require(spanX in 1..Inventory.COLUMNS) { "spanX must be in 1..4, was $spanX" }
            require(spanY in 1..Inventory.ROWS) { "spanY must be in 1..7, was $spanY" }
        }
    }

    /** A folder. */
    data class Pouch(override val pos: SlotPos, val title: String, val children: List<ComponentKey>) : HomeItem
}
