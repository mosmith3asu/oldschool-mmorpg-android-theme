package app.satchel.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [HomeItemEntity::class, TabEntity::class], version = 1, exportSchema = true)
abstract class SatchelDatabase : RoomDatabase() {
    abstract fun homeItemDao(): HomeItemDao

    abstract fun tabDao(): TabDao

    companion object {
        const val NAME = "satchel.db"
    }
}
