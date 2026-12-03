package app.satchel.core.database

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): SatchelDatabase =
        Room.databaseBuilder(context, SatchelDatabase::class.java, SatchelDatabase.NAME).build()

    @Provides
    fun homeItemDao(database: SatchelDatabase): HomeItemDao = database.homeItemDao()

    @Provides
    fun tabDao(database: SatchelDatabase): TabDao = database.tabDao()

    @Provides
    fun iconOverrideDao(database: SatchelDatabase): IconOverrideDao = database.iconOverrideDao()
}
