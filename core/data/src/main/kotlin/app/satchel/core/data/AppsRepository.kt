package app.satchel.core.data

import app.satchel.core.model.ComponentKey
import app.satchel.core.model.DefaultAppRole
import app.satchel.core.model.LauncherApp
import kotlinx.coroutines.flow.Flow

/** Launchable apps across the main and work profiles, updated live. */
interface AppsRepository {
    /** All launchable apps, sorted by label. Re-emits on install, removal, update and profile changes. */
    val apps: Flow<List<LauncherApp>>

    /** Emits the package name (and user) each time a package is uninstalled. */
    val removedPackages: Flow<RemovedPackage>

    /** The user's default app for a phone function, or the first match. */
    suspend fun resolveDefault(role: DefaultAppRole): ComponentKey?

    /** For each standard category (e.g. `APP_MESSAGING`), the packages that handle it. */
    suspend fun packagesByCategory(categories: Set<String>): Map<String, Set<String>>
}

data class RemovedPackage(val packageName: String, val userSerial: Long)
