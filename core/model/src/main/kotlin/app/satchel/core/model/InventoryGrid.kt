package app.satchel.core.model

/**
 * Pure placement rules for the inventory. Every operation returns a new item list, or
 * `null` when the change isn't allowed, so callers can persist the result atomically.
 *
 * Rules: one item per slot; widgets cover a rectangle of slots and must fit inside the
 * 4x7 page; dropping a 1x1 item on another 1x1 item swaps them (like moving items in an
 * inventory); widgets only move to an area that is free apart from themselves.
 */
class InventoryGrid(val items: List<HomeItem>) {

    /** The item covering a slot, if any. */
    fun itemAt(pos: SlotPos): HomeItem? = items.firstOrNull { it.covers(pos.page, pos.index) }

    /** Highest page that holds an item, or -1 when the inventory is empty. */
    val lastUsedPage: Int get() = items.maxOfOrNull { it.pos.page } ?: -1

    fun isPageEmpty(page: Int): Boolean = items.none { it.pos.page == page }

    /** True if a [spanX] x [spanY] rectangle anchored at [anchor] fits the page and overlaps nothing. */
    fun isAreaFree(anchor: SlotPos, spanX: Int = 1, spanY: Int = 1, ignoring: HomeItem? = null): Boolean {
        val fits = anchor.column + spanX <= Inventory.COLUMNS && anchor.row + spanY <= Inventory.ROWS
        return fits &&
            (anchor.row until anchor.row + spanY).all { row ->
                (anchor.column until anchor.column + spanX).all { column ->
                    itemAt(SlotPos.of(anchor.page, row, column)).let { it == null || it == ignoring }
                }
            }
    }

    /**
     * First free anchor for a [spanX] x [spanY] item, scanning row-major from [start]
     * through [pageCount] pages. Returns null if nothing fits.
     */
    fun firstFree(spanX: Int = 1, spanY: Int = 1, pageCount: Int, start: SlotPos = SlotPos(0, 0)): SlotPos? {
        for (page in start.page until pageCount) {
            val first = if (page == start.page) start.index else 0
            for (index in first until Inventory.SLOTS_PER_PAGE) {
                val pos = SlotPos(page, index)
                if (isAreaFree(pos, spanX, spanY)) return pos
            }
        }
        return null
    }

    /** Adds [item] at its own position if the area is free. */
    fun add(item: HomeItem): List<HomeItem>? = if (isAreaFree(item.pos, item.spanX, item.spanY)) items + item else null

    fun remove(item: HomeItem): List<HomeItem> = items - item

    /**
     * Moves the item covering [from] so it is anchored at [to].
     * - 1x1 onto an empty slot: move.
     * - 1x1 onto another 1x1: swap.
     * - Onto a widget, or a widget onto an area that isn't free: not allowed (null).
     */
    fun move(from: SlotPos, to: SlotPos): List<HomeItem>? {
        val moving = itemAt(from) ?: return null
        val occupant = itemAt(to)
        val allowed = when {
            moving.pos == to -> true
            !moving.isSingleSlot -> isAreaFree(to, moving.spanX, moving.spanY, ignoring = moving)
            else -> occupant == null || occupant.isSingleSlot
        }
        return if (allowed) {
            items.map {
                when (it) {
                    moving -> it.withPos(to)
                    occupant -> if (moving.isSingleSlot) it.withPos(moving.pos) else it
                    else -> it
                }
            }
        } else {
            null
        }
    }

    /** Removes an empty page and shifts every later page down by one. */
    fun removePage(page: Int): List<HomeItem>? {
        if (!isPageEmpty(page)) return null
        return items.map { if (it.pos.page > page) it.withPos(SlotPos(it.pos.page - 1, it.pos.index)) else it }
    }

    /** Fills free slots on page 0 onwards with [components], skipping ones already placed. */
    fun withAppsAdded(components: List<ComponentKey>, pageCount: Int): List<HomeItem> {
        val present = items.filterIsInstance<HomeItem.App>().map { it.component }.toSet()
        return components.distinct().filterNot { it in present }.fold(this) { grid, component ->
            val pos = grid.firstFree(pageCount = pageCount)
            if (pos == null) grid else InventoryGrid(grid.items + HomeItem.App(pos, component))
        }.items
    }
}

private val HomeItem.isSingleSlot: Boolean get() = spanX == 1 && spanY == 1
