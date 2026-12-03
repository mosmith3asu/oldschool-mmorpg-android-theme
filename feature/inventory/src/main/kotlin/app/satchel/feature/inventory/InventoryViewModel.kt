package app.satchel.feature.inventory

import android.appwidget.AppWidgetProviderInfo
import android.graphics.Rect
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.satchel.core.data.AppLauncher
import app.satchel.core.data.AppsRepository
import app.satchel.core.data.LayoutRepository
import app.satchel.core.data.SettingsRepository
import app.satchel.core.data.ThemedIcons
import app.satchel.core.designsystem.SlotIcon
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.HomeItem
import app.satchel.core.model.IconChoice
import app.satchel.core.model.InventoryGrid
import app.satchel.core.model.LauncherSettings
import app.satchel.core.model.SlotPos
import app.satchel.feature.inventory.widget.WidgetHost
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** A widget that has been allocated and is waiting for the bind / configure steps. */
data class PendingWidget(
    val appWidgetId: Int,
    val info: AppWidgetProviderInfo,
    val anchor: SlotPos,
    val spanX: Int,
    val spanY: Int
)

@Suppress("TooManyFunctions") // One function per user intent (UDF events).
@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val layout: LayoutRepository,
    private val settings: SettingsRepository,
    appsRepository: AppsRepository,
    private val launcher: AppLauncher,
    private val themedIcons: ThemedIcons,
    val widgets: WidgetHost
) : ViewModel() {

    val state: StateFlow<InventoryUiState> = combine(
        layout.items,
        appsRepository.apps,
        settings.settings,
        themedIcons.choices
    ) { items, apps, prefs, icons ->
        val byComponent = apps.associateBy { it.component }
        InventoryUiState(
            loaded = true,
            pageCount = maxOf(prefs.pageCount, InventoryGrid(items).lastUsedPage + 1),
            items = items.map { item ->
                when (item) {
                    is HomeItem.App -> InventoryItemUi(
                        item,
                        app = byComponent[item.component],
                        icon = icons.resolve(item.component)
                    )
                    is HomeItem.Widget -> InventoryItemUi(item, widgetLabel = widgets.label(item.appWidgetId))
                    else -> InventoryItemUi(item)
                }
            },
            apps = apps,
            showLabels = prefs.showLabels,
            lockLayout = prefs.lockLayout,
            defaultPage = prefs.defaultPage,
            haptics = prefs.haptics
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), InventoryUiState())

    private val messageChannel = Channel<Int>(Channel.CONFLATED)

    /** One-off messages (string resources) such as "No room for that widget here". */
    val messages: Flow<Int> = messageChannel.receiveAsFlow()

    private var pendingWidget: PendingWidget? = null

    init {
        viewModelScope.launch {
            widgets.configureResults.collect { ok -> if (ok) finishWidget() else cancelWidget() }
        }
    }

    private fun say(@StringRes message: Int) {
        messageChannel.trySend(message)
    }

    fun notify(@StringRes message: Int) = say(message)

    suspend fun icon(component: ComponentKey, choice: IconChoice, sizePx: Int): SlotIcon? =
        themedIcons.load(component, choice, sizePx)?.let { SlotIcon(it.bitmap.asImageBitmap(), it.pixelArt) }

    fun open(component: ComponentKey, bounds: Rect?) {
        if (!launcher.launch(component, bounds)) say(R.string.message_cannot_open)
    }

    fun examine(component: ComponentKey) {
        launcher.openAppInfo(component)
    }

    fun uninstall(component: ComponentKey) {
        if (!launcher.requestUninstall(component)) say(R.string.message_cannot_uninstall)
    }

    fun move(from: SlotPos, to: SlotPos) = viewModelScope.launch {
        if (!layout.move(from, to)) say(R.string.message_no_room)
    }

    fun remove(item: HomeItem) = viewModelScope.launch {
        layout.remove(item)
        if (item is HomeItem.Widget) widgets.delete(item.appWidgetId)
    }

    fun addApp(slot: SlotPos, component: ComponentKey) = viewModelScope.launch {
        if (!layout.add(HomeItem.App(slot, component))) {
            if (layout.addToFirstFree(component, slot) == null) say(R.string.message_inventory_full)
        }
    }

    fun addPage() = viewModelScope.launch {
        val count = state.value.pageCount
        if (count >= LauncherSettings.MAX_PAGES) say(R.string.message_max_pages) else settings.setPageCount(count + 1)
    }

    fun removePage(page: Int) = viewModelScope.launch {
        if (state.value.pageCount <= 1 || !layout.removePage(page)) say(R.string.message_page_not_empty)
    }

    /**
     * Step 1 of adding a widget: allocate an id and try to bind silently.
     * Returns the pending widget; the screen then asks for bind permission and/or runs the
     * configure activity as needed, and finally calls [finishWidget] or [cancelWidget].
     */
    fun startWidget(info: AppWidgetProviderInfo, slot: SlotPos, spanX: Int, spanY: Int): PendingWidget? {
        val grid = InventoryGrid(state.value.items.map { it.item })
        val anchor = if (grid.isAreaFree(slot, spanX, spanY)) {
            slot
        } else {
            grid.firstFree(spanX, spanY, state.value.pageCount, slot)
                ?: grid.firstFree(spanX, spanY, state.value.pageCount)
        }
        if (anchor == null) {
            say(R.string.message_no_room_widget)
            return null
        }
        return PendingWidget(widgets.allocate(), info, anchor, spanX, spanY).also { pendingWidget = it }
    }

    val pending: PendingWidget? get() = pendingWidget

    fun finishWidget() = viewModelScope.launch {
        val pending = pendingWidget ?: return@launch
        pendingWidget = null
        val added = layout.add(HomeItem.Widget(pending.anchor, pending.appWidgetId, pending.spanX, pending.spanY))
        if (!added) {
            widgets.delete(pending.appWidgetId)
            say(R.string.message_no_room_widget)
        }
    }

    fun cancelWidget() {
        pendingWidget?.let { widgets.delete(it.appWidgetId) }
        pendingWidget = null
        say(R.string.message_widget_not_added)
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
