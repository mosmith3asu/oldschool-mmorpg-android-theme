package app.satchel.core.data

import app.satchel.core.database.HomeItemDao
import app.satchel.core.datastore.SettingsDataSource
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.DefaultTabs
import app.satchel.core.model.HomeItem
import app.satchel.core.model.InventoryGrid
import app.satchel.core.model.SlotPos
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class RoomLayoutRepository @Inject constructor(
    private val dao: HomeItemDao,
    private val settings: SettingsDataSource,
    private val apps: AppsRepository,
    private val tabs: TabsRepository,
    @ApplicationScope scope: CoroutineScope
) : LayoutRepository {

    private val mutex = Mutex()

    init {
        scope.launch { apps.removedPackages.collect { removePackage(it.packageName, it.userSerial) } }
    }

    override val items: Flow<List<HomeItem>> = dao.observeAll().map { rows -> rows.mapNotNull { it.toModel() } }

    /** Reads the layout, applies [change] and writes the result back, all under one lock. */
    private suspend fun edit(change: (grid: InventoryGrid, pageCount: Int) -> List<HomeItem>?): Boolean =
        mutex.withLock {
            val grid = InventoryGrid(dao.getAll().mapNotNull { it.toModel() })
            val pageCount = settings.settings.first().pageCount
            val result = change(grid, pageCount) ?: return@withLock false
            dao.replaceAll(result.map { it.toEntity() })
            true
        }

    override suspend fun move(from: SlotPos, to: SlotPos): Boolean = edit { grid, pageCount ->
        if (to.page < pageCount) grid.move(from, to) else null
    }

    override suspend fun add(item: HomeItem): Boolean = edit { grid, _ -> grid.add(item) }

    override suspend fun addToFirstFree(component: ComponentKey, start: SlotPos): SlotPos? {
        var placed: SlotPos? = null
        edit { grid, pageCount ->
            val pos = grid.firstFree(pageCount = pageCount, start = start)
                ?: grid.firstFree(pageCount = pageCount)
            placed = pos
            pos?.let { grid.add(HomeItem.App(it, component)) }
        }
        return placed
    }

    override suspend fun remove(item: HomeItem) {
        edit { grid, _ -> grid.remove(item) }
    }

    override suspend fun removePackage(packageName: String, userSerial: Long) {
        edit { grid, _ ->
            grid.items.filterNot {
                it is HomeItem.App && it.component.packageName == packageName && it.component.user.serial == userSerial
            }
        }
    }

    override suspend fun removePage(page: Int): Boolean {
        val removed = edit { grid, _ -> grid.removePage(page) }
        if (removed) {
            val count = settings.settings.first().pageCount
            settings.setPageCount(count - 1)
        }
        return removed
    }

    override suspend fun seedIfNeeded() {
        if (settings.isSeeded()) return
        tabs.resetToDefaults()
        val starter = DefaultTabs.starterInventory.mapNotNull { apps.resolveDefault(it) }
        edit { grid, pageCount -> if (grid.items.isEmpty()) grid.withAppsAdded(starter, pageCount) else null }
        settings.markSeeded()
    }
}
