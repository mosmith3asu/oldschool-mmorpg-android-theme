package app.satchel.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IconOverrideDao {
    @Query("SELECT * FROM icon_overrides")
    fun observeAll(): Flow<List<IconOverrideEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(override: IconOverrideEntity)

    @Query(
        "DELETE FROM icon_overrides WHERE package_name = :packageName AND class_name = :className " +
            "AND user_serial = :userSerial"
    )
    suspend fun delete(packageName: String, className: String, userSerial: Long)

    @Query("DELETE FROM icon_overrides WHERE package_name = :packageName AND user_serial = :userSerial")
    suspend fun deletePackage(packageName: String, userSerial: Long)
}
