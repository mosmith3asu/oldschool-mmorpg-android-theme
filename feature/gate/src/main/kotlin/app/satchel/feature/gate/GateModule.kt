package app.satchel.feature.gate

import android.content.Context
import app.satchel.wallpaper.GateSettingsSource
import app.satchel.wallpaper.GateSettingsStore
import app.satchel.wallpaper.LockScreenWallpaper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object GateModule {
    @Provides
    fun settingsSource(store: GateSettingsStore): GateSettingsSource = store

    @Provides
    fun stillImageApplier(@ApplicationContext context: Context): StillImageApplier =
        StillImageApplier { LockScreenWallpaper.applyStill(context, it) }
}
