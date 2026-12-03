package app.satchel.core.data

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** A scope that lives as long as the app process, for work that outlives a screen. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {
    @Binds
    abstract fun appsRepository(source: LauncherAppsSource): AppsRepository

    @Binds
    abstract fun appLauncher(source: LauncherAppsSource): AppLauncher

    @Binds
    abstract fun appIconLoader(source: LauncherAppsSource): AppIconLoader

    @Binds
    abstract fun layoutRepository(repository: RoomLayoutRepository): LayoutRepository

    @Binds
    abstract fun tabsRepository(repository: RoomTabsRepository): TabsRepository

    @Binds
    abstract fun iconOverridesRepository(repository: RoomIconOverridesRepository): IconOverridesRepository

    companion object {
        @Provides
        @Singleton
        @ApplicationScope
        fun applicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }
}
