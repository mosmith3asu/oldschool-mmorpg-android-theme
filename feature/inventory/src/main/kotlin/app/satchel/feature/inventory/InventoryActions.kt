package app.satchel.feature.inventory

import android.graphics.Rect
import androidx.annotation.StringRes
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.HomeItem
import app.satchel.core.model.SlotPos
import app.satchel.feature.inventory.widget.WidgetChoice

/** Everything the inventory UI can ask its owner to do. */
@Suppress("TooManyFunctions") // One function per user intent (UDF events).
interface InventoryActions {
    fun open(component: ComponentKey, bounds: Rect?)

    fun move(from: SlotPos, to: SlotPos)

    fun remove(item: HomeItem)

    fun examine(component: ComponentKey)

    /** Opens the icon picker for this app ("Change icon"). */
    fun changeIcon(component: ComponentKey)

    fun uninstall(component: ComponentKey)

    fun addApp(slot: SlotPos, component: ComponentKey)

    fun addWidget(choice: WidgetChoice, slot: SlotPos)

    fun addPage()

    fun removePage(page: Int)

    /** Shows a short message, e.g. when the layout is locked. */
    fun notify(@StringRes message: Int)
}
