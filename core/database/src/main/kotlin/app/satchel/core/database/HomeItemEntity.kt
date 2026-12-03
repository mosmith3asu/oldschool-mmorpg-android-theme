package app.satchel.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity

/**
 * One inventory item, keyed by the slot it is anchored to. Columns that don't apply to an
 * item's [type] are null. [type] is a stable string so rows survive enum renames.
 */
@Entity(tableName = "home_items", primaryKeys = ["page", "slot_index"])
data class HomeItemEntity(
    val page: Int,
    @ColumnInfo(name = "slot_index") val slotIndex: Int,
    val type: String,
    @ColumnInfo(name = "package_name") val packageName: String? = null,
    @ColumnInfo(name = "class_name") val className: String? = null,
    @ColumnInfo(name = "user_serial") val userSerial: Long? = null,
    @ColumnInfo(name = "shortcut_id") val shortcutId: String? = null,
    @ColumnInfo(name = "app_widget_id") val appWidgetId: Int? = null,
    @ColumnInfo(name = "span_x") val spanX: Int = 1,
    @ColumnInfo(name = "span_y") val spanY: Int = 1,
    val title: String? = null
) {
    companion object {
        const val TYPE_APP = "app"
        const val TYPE_SHORTCUT = "shortcut"
        const val TYPE_WIDGET = "widget"
        const val TYPE_POUCH = "pouch"
    }
}
