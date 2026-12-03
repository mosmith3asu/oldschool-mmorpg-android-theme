package app.satchel.core.data

import app.satchel.core.model.TabSlot
import kotlinx.coroutines.flow.Flow

interface TabsRepository {
    /** All 14 tabs. Empty until first-run seeding has run. */
    val tabs: Flow<List<TabSlot>>

    suspend fun setTabs(tabs: List<TabSlot>)

    /** Restores the default tabs (DESIGN.md §3.2). */
    suspend fun resetToDefaults()
}
