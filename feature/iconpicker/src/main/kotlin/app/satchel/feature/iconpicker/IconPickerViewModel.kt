package app.satchel.feature.iconpicker

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.satchel.core.data.AppsRepository
import app.satchel.core.data.ResolvedIcon
import app.satchel.core.data.ThemedIcons
import app.satchel.core.designsystem.SlotIcon
import app.satchel.core.icons.IconRepository
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.IconChoice
import app.satchel.core.model.IconId
import app.satchel.core.model.LauncherApp
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** One item icon the user can pick. */
@Immutable
data class IconOption(val id: IconId, val label: String, val image: ImageBitmap)

/** Item icons of one catalog group ("tools", "scrolls", ...). */
@Immutable
data class IconGroup(val id: String, val icons: List<IconOption>)

/**
 * The picker for one app. [selected] is the live preview; nothing is saved until Apply.
 * [automatic] is what the app gets with no per-app choice (style setting + suggestion).
 */
@Immutable
data class IconPickerUiState(
    val app: LauncherApp? = null,
    val selected: IconChoice? = null,
    val automatic: IconChoice = IconChoice.AppIcon,
    val hasOwnChoice: Boolean = false,
    val preview: SlotIcon? = null,
    val suggested: List<IconOption> = emptyList(),
    val groups: List<IconGroup> = emptyList()
) {
    /** The choice that Apply would store (null = go back to automatic). */
    val effective: IconChoice get() = selected ?: automatic
}

/** An app row in Settings → Item icons. */
@Immutable
data class AppIconRow(val app: LauncherApp, val choice: IconChoice, val isOwnChoice: Boolean)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class IconPickerViewModel @Inject constructor(
    private val themed: ThemedIcons,
    private val icons: IconRepository,
    apps: AppsRepository
) : ViewModel() {

    private val target = MutableStateFlow<ComponentKey?>(null)

    /** Null = automatic; set when the user taps an option. Reset when the target changes. */
    private val selection = MutableStateFlow<IconChoice?>(null)
    private val touched = MutableStateFlow(false)

    /** Every item icon, loaded once. */
    private val options: StateFlow<List<IconOption>> = flow {
        val loaded = icons.items.mapNotNull { entry ->
            icons.bitmap(entry.id)?.let { IconOption(entry.id, entry.label, it.asImageBitmap()) }
        }
        emit(loaded)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val rows: StateFlow<List<AppIconRow>> = combine(apps.apps, themed.choices) { list, choices ->
        list.map { AppIconRow(it, choices.resolve(it.component), it.component in choices.overrides) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val state: StateFlow<IconPickerUiState> = combine(
        target,
        selection,
        touched,
        combine(apps.apps, themed.choices, options) { a, c, o -> Triple(a, c, o) }
    ) { component, selected, wasTouched, (appList, choices, all) ->
        if (component == null) return@combine IconPickerUiState()
        val own = choices.overrides[component]
        val automatic = choices.copy(overrides = choices.overrides - component).resolve(component)
        val suggestedIds = choices.suggestions(component)
        IconPickerUiState(
            app = appList.firstOrNull { it.component == component },
            selected = if (wasTouched) selected else own,
            automatic = automatic,
            hasOwnChoice = own != null,
            suggested = suggestedIds.mapNotNull { id -> all.firstOrNull { it.id == id } },
            groups = all.groupBy { option -> icons.entry(option.id)?.group.orEmpty() }
                .map { (group, list) -> IconGroup(group, list) }
        )
    }.mapLatest { ui ->
        val component = target.value
        if (component == null) ui else ui.copy(preview = themed.load(component, ui.effective, PREVIEW_PX)?.toSlotIcon())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), IconPickerUiState())

    /** Starts picking for [component], dropping any unsaved preview. */
    fun open(component: ComponentKey) {
        selection.value = null
        touched.value = false
        target.value = component
    }

    /** Previews [choice]; null previews the automatic icon. */
    fun select(choice: IconChoice?) {
        selection.value = choice
        touched.value = true
    }

    /** Saves the previewed choice (or clears the per-app choice for "Automatic"). */
    fun apply(onDone: () -> Unit) {
        val component = target.value ?: return
        val choice = state.value.selected
        viewModelScope.launch {
            themed.setChoice(component, choice)
            onDone()
        }
    }

    suspend fun iconFor(component: ComponentKey, choice: IconChoice, sizePx: Int): SlotIcon? =
        themed.load(component, choice, sizePx)?.toSlotIcon()

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
        const val PREVIEW_PX = 144
    }
}

internal fun ResolvedIcon.toSlotIcon() = SlotIcon(bitmap.asImageBitmap(), pixelArt)
