package app.satchel.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity

/** One of the 14 tabs. [kind] + [value] encode the target; app targets use the component columns. */
@Entity(tableName = "tabs", primaryKeys = ["bar", "slot_index"])
data class TabEntity(
    val bar: String,
    @ColumnInfo(name = "slot_index") val slotIndex: Int,
    val kind: String,
    val value: String? = null,
    @ColumnInfo(name = "package_name") val packageName: String? = null,
    @ColumnInfo(name = "class_name") val className: String? = null,
    @ColumnInfo(name = "user_serial") val userSerial: Long? = null
) {
    companion object {
        const val KIND_PANEL = "panel"
        const val KIND_APP = "app"
        const val KIND_ACTION = "action"
        const val KIND_EMPTY = "empty"
    }
}
