package app.satchel.core.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase

/** Version 2 adds `icon_overrides` (Phase 3); the migration only creates the new table. */
@Database(
    entities = [HomeItemEntity::class, TabEntity::class, IconOverrideEntity::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)]
)
abstract class SatchelDatabase : RoomDatabase() {
    abstract fun homeItemDao(): HomeItemDao

    abstract fun tabDao(): TabDao

    abstract fun iconOverrideDao(): IconOverrideDao

    companion object {
        const val NAME = "satchel.db"
    }
}
