package app.satchel.core.data

import app.satchel.core.database.HomeItemEntity
import app.satchel.core.database.TabEntity
import app.satchel.core.model.ActionId
import app.satchel.core.model.Bar
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.HomeItem
import app.satchel.core.model.Inventory
import app.satchel.core.model.PanelId
import app.satchel.core.model.SlotPos
import app.satchel.core.model.TabSlot
import app.satchel.core.model.TabTarget
import app.satchel.core.model.UserKey

/** Maps a row to a model item. Rows that are invalid (e.g. written by a newer version) are skipped. */
internal fun HomeItemEntity.toModel(): HomeItem? {
    if (page < 0 || slotIndex !in 0 until Inventory.SLOTS_PER_PAGE) return null
    val pos = SlotPos(page, slotIndex)
    return when (type) {
        HomeItemEntity.TYPE_APP -> component()?.let { HomeItem.App(pos, it) }
        HomeItemEntity.TYPE_SHORTCUT -> shortcut(pos)
        HomeItemEntity.TYPE_WIDGET -> appWidgetId?.let { id ->
            runCatching { HomeItem.Widget(pos, id, spanX, spanY) }.getOrNull()
        }
        HomeItemEntity.TYPE_POUCH -> HomeItem.Pouch(pos, title.orEmpty(), emptyList())
        else -> null
    }
}

private fun HomeItemEntity.component(): ComponentKey? = componentKey(packageName, className, userSerial)

private fun HomeItemEntity.shortcut(pos: SlotPos): HomeItem.Shortcut? {
    val pkg = packageName
    val id = shortcutId
    val serial = userSerial
    return if (pkg != null && id != null && serial != null) HomeItem.Shortcut(pos, pkg, id, UserKey(serial)) else null
}

private fun componentKey(pkg: String?, cls: String?, serial: Long?): ComponentKey? =
    if (pkg != null && cls != null && serial != null) ComponentKey(pkg, cls, UserKey(serial)) else null

internal fun HomeItem.toEntity(): HomeItemEntity {
    val base = HomeItemEntity(page = pos.page, slotIndex = pos.index, type = HomeItemEntity.TYPE_APP)
    return when (this) {
        is HomeItem.App -> base.copy(
            packageName = component.packageName,
            className = component.className,
            userSerial = component.user.serial
        )
        is HomeItem.Shortcut -> base.copy(
            type = HomeItemEntity.TYPE_SHORTCUT,
            packageName = packageName,
            shortcutId = id,
            userSerial = user.serial
        )
        is HomeItem.Widget -> base.copy(
            type = HomeItemEntity.TYPE_WIDGET,
            appWidgetId = appWidgetId,
            spanX = spanX,
            spanY = spanY
        )
        is HomeItem.Pouch -> base.copy(type = HomeItemEntity.TYPE_POUCH, title = title)
    }
}

internal fun TabEntity.toModel(): TabSlot? {
    val bar = Bar.entries.firstOrNull { it.name == bar }
    return if (bar != null && slotIndex in 0 until TabSlot.TABS_PER_BAR) TabSlot(bar, slotIndex, target()) else null
}

private fun TabEntity.target(): TabTarget = when (kind) {
    TabEntity.KIND_PANEL -> PanelId.entries.firstOrNull { it.name == value }?.let(TabTarget::Panel)
    TabEntity.KIND_ACTION -> ActionId.entries.firstOrNull { it.name == value }?.let(TabTarget::Action)
    TabEntity.KIND_APP -> componentKey(packageName, className, userSerial)?.let(TabTarget::LaunchApp)
    else -> null
} ?: TabTarget.Empty

internal fun TabSlot.toEntity(): TabEntity {
    val base = TabEntity(bar = bar.name, slotIndex = index, kind = TabEntity.KIND_EMPTY)
    return when (val target = target) {
        is TabTarget.Panel -> base.copy(kind = TabEntity.KIND_PANEL, value = target.id.name)
        is TabTarget.Action -> base.copy(kind = TabEntity.KIND_ACTION, value = target.id.name)
        is TabTarget.LaunchApp -> base.copy(
            kind = TabEntity.KIND_APP,
            packageName = target.component.packageName,
            className = target.component.className,
            userSerial = target.component.user.serial
        )
        TabTarget.Empty -> base
    }
}
