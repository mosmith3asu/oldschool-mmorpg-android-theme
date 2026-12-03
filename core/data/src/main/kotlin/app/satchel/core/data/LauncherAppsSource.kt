package app.satchel.core.data

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.Rect
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import android.util.LruCache
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.DefaultAppRole
import app.satchel.core.model.LauncherApp
import app.satchel.core.model.UserKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.withContext

/**
 * Apps from [LauncherApps] for every profile this launcher can see (main + work).
 * A [LauncherApps.Callback] plus profile broadcasts trigger a reload, so installs,
 * removals, updates, suspensions and work-profile pause/resume show up live.
 */
@Singleton
class LauncherAppsSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @ApplicationScope scope: CoroutineScope
) : AppsRepository,
    AppLauncher,
    AppIconLoader {

    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)
    private val resolver = DefaultAppResolver(context)
    private val iconCache = object : LruCache<String, Bitmap>(ICON_CACHE_BYTES) {
        override fun sizeOf(key: String, value: Bitmap) = value.allocationByteCount
    }

    private sealed interface Event {
        data object Changed : Event

        data class Removed(val packageName: String, val user: UserHandle) : Event
    }

    private val events: SharedFlow<Event> = callbackFlow {
        val callback = object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String, user: UserHandle) {
                trySend(Event.Removed(packageName, user))
                trySend(Event.Changed)
            }

            override fun onPackageAdded(packageName: String, user: UserHandle) {
                trySend(Event.Changed)
            }

            override fun onPackageChanged(packageName: String, user: UserHandle) {
                trySend(Event.Changed)
            }

            override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
                trySend(Event.Changed)
            }

            override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
                trySend(Event.Changed)
            }

            override fun onPackagesSuspended(packageNames: Array<out String>, user: UserHandle) {
                trySend(Event.Changed)
            }

            override fun onPackagesUnsuspended(packageNames: Array<out String>, user: UserHandle) {
                trySend(Event.Changed)
            }
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(Event.Changed)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_MANAGED_PROFILE_ADDED)
            addAction(Intent.ACTION_MANAGED_PROFILE_REMOVED)
            addAction(Intent.ACTION_MANAGED_PROFILE_AVAILABLE)
            addAction(Intent.ACTION_MANAGED_PROFILE_UNAVAILABLE)
            addAction(Intent.ACTION_MANAGED_PROFILE_UNLOCKED)
            addAction(Intent.ACTION_LOCALE_CHANGED)
        }
        launcherApps.registerCallback(callback, Handler(Looper.getMainLooper()))
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        awaitClose {
            launcherApps.unregisterCallback(callback)
            context.unregisterReceiver(receiver)
        }
    }.shareIn(scope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS))

    override val apps: Flow<List<LauncherApp>> = events
        .filterIsInstance<Event.Changed>()
        .onStart { emit(Event.Changed) }
        .conflate()
        .map {
            iconCache.evictAll()
            loadApps()
        }
        .flowOn(Dispatchers.IO)
        .shareIn(scope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), replay = 1)

    override val removedPackages: Flow<RemovedPackage> = events
        .filterIsInstance<Event.Removed>()
        .map { RemovedPackage(it.packageName, userManager.getSerialNumberForUser(it.user)) }

    private fun loadApps(): List<LauncherApp> {
        val mainUser = Process.myUserHandle()
        return launcherApps.profiles.flatMap { user ->
            val isOtherProfile = user != mainUser
            val paused = isOtherProfile && userManager.isQuietModeEnabled(user)
            val serial = userManager.getSerialNumberForUser(user)
            runCatching { launcherApps.getActivityList(null, user) }.getOrDefault(emptyList()).map { info ->
                val suspended = (info.applicationInfo.flags and ApplicationInfo.FLAG_SUSPENDED) != 0
                LauncherApp(
                    component = ComponentKey(
                        info.componentName.packageName,
                        info.componentName.className,
                        UserKey(serial)
                    ),
                    label = info.label.toString(),
                    isWorkProfile = isOtherProfile,
                    isPaused = paused || suspended
                )
            }
        }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
    }

    override suspend fun resolveDefault(role: DefaultAppRole): ComponentKey? = withContext(Dispatchers.IO) {
        val packageName = resolver.packageFor(role) ?: return@withContext null
        val user = Process.myUserHandle()
        val info = launcherApps.getActivityList(packageName, user).firstOrNull() ?: return@withContext null
        ComponentKey(
            info.componentName.packageName,
            info.componentName.className,
            UserKey(userManager.getSerialNumberForUser(user))
        )
    }

    override suspend fun packagesByCategory(categories: Set<String>): Map<String, Set<String>> =
        withContext(Dispatchers.IO) { categories.associateWith { resolver.packagesFor(it) } }

    private fun ComponentKey.userHandle(): UserHandle? = userManager.getUserForSerialNumber(user.serial)

    private fun ComponentKey.componentName() = ComponentName(packageName, className)

    override fun launch(component: ComponentKey, sourceBounds: Rect?): Boolean {
        val user = component.userHandle() ?: return false
        return runCatching {
            launcherApps.startMainActivity(component.componentName(), user, sourceBounds, null)
        }.isSuccess
    }

    override fun openAppInfo(component: ComponentKey): Boolean {
        val user = component.userHandle() ?: return false
        return runCatching {
            launcherApps.startAppDetailsActivity(component.componentName(), user, null, null)
        }.isSuccess
    }

    override fun requestUninstall(component: ComponentKey): Boolean {
        val user = component.userHandle() ?: return false
        val intent = Intent(Intent.ACTION_DELETE, Uri.fromParts("package", component.packageName, null))
            .putExtra(Intent.EXTRA_USER, user)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    override suspend fun load(component: ComponentKey, sizePx: Int): Bitmap? = withContext(Dispatchers.IO) {
        val key = "${component.packageName}/${component.className}/${component.user.serial}/$sizePx"
        iconCache.get(key)?.let { return@withContext it }
        val user = component.userHandle() ?: return@withContext null
        val info = runCatching {
            launcherApps.resolveActivity(Intent().setComponent(component.componentName()), user)
        }.getOrNull() ?: return@withContext null
        info.getBadgedIcon(0).toBitmap(sizePx, sizePx).also { iconCache.put(key, it) }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
        val ICON_CACHE_BYTES = (Runtime.getRuntime().maxMemory() / 16).toInt()
    }
}
