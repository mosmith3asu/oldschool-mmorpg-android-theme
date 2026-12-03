package app.satchel.feature.panels

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.satchel.core.data.AppIconLoader
import app.satchel.core.data.AppLauncher
import app.satchel.core.data.AppsRepository
import app.satchel.core.data.LayoutRepository
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.LauncherApp
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class SpellbookUiState(
    val query: String = "",
    val apps: List<LauncherApp> = emptyList(),
    val loaded: Boolean = false
)

@HiltViewModel
class SpellbookViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    appsRepository: AppsRepository,
    private val launcher: AppLauncher,
    private val layout: LayoutRepository,
    private val appIcons: AppIconLoader
) : ViewModel() {
    private val query = MutableStateFlow("")

    val state: StateFlow<SpellbookUiState> = combine(appsRepository.apps, query) { apps, q ->
        val trimmed = q.trim()
        SpellbookUiState(
            query = q,
            apps = if (trimmed.isEmpty()) apps else apps.filter { it.label.contains(trimmed, ignoreCase = true) },
            loaded = true
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), SpellbookUiState())

    private val messageChannel = Channel<String>(Channel.CONFLATED)
    val messages: Flow<String> = messageChannel.receiveAsFlow()

    fun setQuery(value: String) {
        query.value = value
    }

    suspend fun icon(component: ComponentKey, sizePx: Int): ImageBitmap? =
        appIcons.load(component, sizePx)?.asImageBitmap()

    fun open(app: LauncherApp) {
        if (!launcher.launch(app.component)) messageChannel.trySend(context.getString(R.string.cannot_open))
    }

    fun examine(app: LauncherApp) {
        launcher.openAppInfo(app.component)
    }

    fun uninstall(app: LauncherApp) {
        launcher.requestUninstall(app.component)
    }

    fun addToInventory(app: LauncherApp) = viewModelScope.launch {
        val slot = layout.addToFirstFree(app.component)
        val text = if (slot == null) {
            context.getString(R.string.inventory_full)
        } else {
            context.getString(R.string.added_to_inventory, app.label, slot.page + 1, slot.index + 1)
        }
        messageChannel.trySend(text)
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
