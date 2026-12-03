package app.satchel.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface HomeItemDao {
    @Query("SELECT * FROM home_items ORDER BY page, slot_index")
    fun observeAll(): Flow<List<HomeItemEntity>>

    @Query("SELECT * FROM home_items ORDER BY page, slot_index")
    suspend fun getAll(): List<HomeItemEntity>

    @Insert
    suspend fun insertAll(items: List<HomeItemEntity>)

    @Query("DELETE FROM home_items")
    suspend fun deleteAll()

    /** Layout edits are computed in memory (InventoryGrid) and written back in one transaction. */
    @Transaction
    suspend fun replaceAll(items: List<HomeItemEntity>) {
        deleteAll()
        insertAll(items)
    }
}
