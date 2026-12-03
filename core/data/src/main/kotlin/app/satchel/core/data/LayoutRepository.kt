package app.satchel.core.data

import app.satchel.core.model.ComponentKey
import app.satchel.core.model.HomeItem
import app.satchel.core.model.SlotPos
import kotlinx.coroutines.flow.Flow

/** The persisted inventory. All edits go through `InventoryGrid` rules and are written atomically. */
interface LayoutRepository {
    val items: Flow<List<HomeItem>>

    /** Moves (or swaps) the item covering [from] to [to]. Returns false if the move isn't allowed. */
    suspend fun move(from: SlotPos, to: SlotPos): Boolean

    /** Adds [item] at its position. Returns false if the area is taken. */
    suspend fun add(item: HomeItem): Boolean

    /** Puts [component] in the first free slot from [start]. Returns the slot, or null if full. */
    suspend fun addToFirstFree(component: ComponentKey, start: SlotPos = SlotPos(0, 0)): SlotPos?

    suspend fun remove(item: HomeItem)

    /** Removes every app item that belongs to an uninstalled package. */
    suspend fun removePackage(packageName: String, userSerial: Long)

    /** Removes an empty page, shifting later pages left. Returns false if the page holds items. */
    suspend fun removePage(page: Int): Boolean

    /** Writes the starter inventory and default tabs once, on first run. */
    suspend fun seedIfNeeded()
}
