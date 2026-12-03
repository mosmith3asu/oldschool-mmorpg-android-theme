package app.satchel.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity

/**
 * A per-app icon choice from the icon picker. [kind] is a stable string; [iconId] holds the
 * item icon's string id (ADR 0005), never a resource int.
 */
@Entity(tableName = "icon_overrides", primaryKeys = ["package_name", "class_name", "user_serial"])
data class IconOverrideEntity(
    @ColumnInfo(name = "package_name") val packageName: String,
    @ColumnInfo(name = "class_name") val className: String,
    @ColumnInfo(name = "user_serial") val userSerial: Long,
    val kind: String,
    @ColumnInfo(name = "icon_id") val iconId: String? = null
) {
    companion object {
        const val KIND_ITEM = "item"
        const val KIND_APP = "app"
        const val KIND_RETRO = "retro"
    }
}
