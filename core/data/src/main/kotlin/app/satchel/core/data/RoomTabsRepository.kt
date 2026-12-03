package app.satchel.core.data

import app.satchel.core.database.TabDao
import app.satchel.core.model.DefaultAppRole
import app.satchel.core.model.DefaultTabs
import app.satchel.core.model.TabSlot
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomTabsRepository @Inject constructor(private val dao: TabDao, private val apps: AppsRepository) :
    TabsRepository {

    override val tabs: Flow<List<TabSlot>> = dao.observeAll().map { rows -> rows.mapNotNull { it.toModel() } }

    override suspend fun setTabs(tabs: List<TabSlot>) {
        dao.replaceAll(tabs.map { it.toEntity() })
    }

    override suspend fun resetToDefaults() {
        val resolved = DefaultAppRole.entries.associateWith { apps.resolveDefault(it) }
        setTabs(DefaultTabs.resolve { resolved[it] })
    }
}
