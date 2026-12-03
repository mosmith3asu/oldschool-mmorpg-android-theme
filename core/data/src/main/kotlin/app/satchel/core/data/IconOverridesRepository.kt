package app.satchel.core.data

import app.satchel.core.database.IconOverrideDao
import app.satchel.core.database.IconOverrideEntity
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.IconChoice
import app.satchel.core.model.IconId
import app.satchel.core.model.UserKey
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Per-app icon choices made in the icon picker (DESIGN.md §3.4). */
interface IconOverridesRepository {
    val overrides: Flow<Map<ComponentKey, IconChoice>>

    /** Stores [choice] for [component]; null goes back to the automatic choice. */
    suspend fun set(component: ComponentKey, choice: IconChoice?)
}

@Singleton
class RoomIconOverridesRepository @Inject constructor(
    private val dao: IconOverrideDao,
    apps: AppsRepository,
    @ApplicationScope scope: CoroutineScope
) : IconOverridesRepository {

    init {
        scope.launch { apps.removedPackages.collect { dao.deletePackage(it.packageName, it.userSerial) } }
    }

    override val overrides: Flow<Map<ComponentKey, IconChoice>> = dao.observeAll().map { rows ->
        rows.mapNotNull { row -> row.toChoice()?.let { row.component() to it } }.toMap()
    }

    override suspend fun set(component: ComponentKey, choice: IconChoice?) {
        if (choice == null) {
            dao.delete(component.packageName, component.className, component.user.serial)
        } else {
            dao.upsert(choice.toEntity(component))
        }
    }
}

internal fun IconOverrideEntity.component() = ComponentKey(packageName, className, UserKey(userSerial))

/** Unknown kinds or bad ids (e.g. from a newer version) are skipped, never fatal. */
internal fun IconOverrideEntity.toChoice(): IconChoice? = when (kind) {
    IconOverrideEntity.KIND_ITEM -> iconId?.let { runCatching { IconId(it) }.getOrNull() }?.let(IconChoice::Item)
    IconOverrideEntity.KIND_APP -> IconChoice.AppIcon
    IconOverrideEntity.KIND_RETRO -> IconChoice.Retro
    else -> null
}

internal fun IconChoice.toEntity(component: ComponentKey): IconOverrideEntity {
    val base = IconOverrideEntity(
        packageName = component.packageName,
        className = component.className,
        userSerial = component.user.serial,
        kind = IconOverrideEntity.KIND_APP
    )
    return when (this) {
        is IconChoice.Item -> base.copy(kind = IconOverrideEntity.KIND_ITEM, iconId = id.value)
        IconChoice.AppIcon -> base
        IconChoice.Retro -> base.copy(kind = IconOverrideEntity.KIND_RETRO)
    }
}
