package app.satchel.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TabDao {
    @Query("SELECT * FROM tabs ORDER BY bar, slot_index")
    fun observeAll(): Flow<List<TabEntity>>

    @Query("SELECT COUNT(*) FROM tabs")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(tabs: List<TabEntity>)

    @Query("DELETE FROM tabs")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(tabs: List<TabEntity>) {
        deleteAll()
        upsertAll(tabs)
    }
}
