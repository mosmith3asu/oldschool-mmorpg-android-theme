package app.satchel.feature.panels

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.satchel.core.designsystem.BodyText
import app.satchel.core.designsystem.ItemMenu
import app.satchel.core.designsystem.LabelText
import app.satchel.core.designsystem.MenuEntry
import app.satchel.core.designsystem.SatchelDimens
import app.satchel.core.designsystem.SatchelPalette
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.designsystem.SearchField
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.LauncherApp
import kotlinx.coroutines.delay

/** The Spellbook panel. [focusSearch] changes when the Search tab is pressed, focusing the search box. */
@Composable
fun SpellbookScreen(focusSearch: Int, modifier: Modifier = Modifier, viewModel: SpellbookViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var message by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(viewModel) {
        viewModel.messages.collect {
            message = it
            delay(MESSAGE_MS)
            message = null
        }
    }
    val actions = remember(viewModel) {
        object : SpellbookActions {
            override fun onQueryChange(query: String) = viewModel.setQuery(query)

            override fun open(app: LauncherApp) = viewModel.open(app)

            override fun addToInventory(app: LauncherApp) {
                viewModel.addToInventory(app)
            }

            override fun examine(app: LauncherApp) = viewModel.examine(app)

            override fun uninstall(app: LauncherApp) = viewModel.uninstall(app)
        }
    }
    SpellbookContent(
        state = state,
        focusSearch = focusSearch,
        actions = actions,
        loadIcon = viewModel::icon,
        modifier = modifier,
        message = message
    )
}

@Composable
fun SpellbookContent(
    state: SpellbookUiState,
    focusSearch: Int,
    actions: SpellbookActions,
    loadIcon: suspend (ComponentKey, Int) -> ImageBitmap?,
    modifier: Modifier = Modifier,
    message: String? = null
) {
    var menuFor by remember { mutableStateOf<LauncherApp?>(null) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(focusSearch) {
        if (focusSearch > 0) runCatching { focus.requestFocus() }
    }
    BackHandler(enabled = menuFor != null) { menuFor = null }
    Box(modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().padding(SatchelDimens.Space2),
            verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)
        ) {
            SearchField(
                value = state.query,
                onValueChange = actions::onQueryChange,
                placeholder = stringResource(R.string.search_apps),
                modifier = Modifier.focusRequester(focus)
            )
            if (state.loaded && state.apps.isEmpty() && state.query.isNotBlank()) {
                BodyText(stringResource(R.string.no_matches, state.query.trim()))
            }
            LazyVerticalGrid(columns = GridCells.Fixed(COLUMNS), modifier = Modifier.weight(1f)) {
                items(state.apps, key = { it.component.key() }) { app ->
                    SpellCell(app, loadIcon, onOpen = { actions.open(app) }, onMenu = { menuFor = app })
                }
            }
        }
        message?.let {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(SatchelDimens.Space3)
                    .background(SatchelTheme.colors.menuBg)
                    .padding(SatchelDimens.Space3)
            ) { BodyText(it) }
        }
        menuFor?.let { app -> SpellMenu(app, actions, close = { menuFor = null }) }
    }
}

@Composable
private fun SpellMenu(app: LauncherApp, actions: SpellbookActions, close: () -> Unit) {
    val open = stringResource(R.string.menu_open)
    val add = stringResource(R.string.menu_add_to_inventory)
    val examine = stringResource(R.string.menu_examine)
    val uninstall = stringResource(R.string.menu_uninstall)
    val cancel = stringResource(R.string.menu_cancel)
    fun entry(label: String, danger: Boolean = false, action: () -> Unit) = MenuEntry(label, danger) {
        close()
        action()
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(SatchelPalette.UiScrim)
            .pointerInput(Unit) { detectTapGestures { close() } },
        contentAlignment = Alignment.Center
    ) {
        ItemMenu(
            title = app.label,
            entries = listOf(
                entry(open) { actions.open(app) },
                entry(add) { actions.addToInventory(app) },
                entry(examine) { actions.examine(app) },
                entry(uninstall, danger = true) { actions.uninstall(app) },
                entry(cancel) {}
            )
        )
    }
}

@Composable
private fun SpellCell(
    app: LauncherApp,
    loadIcon: suspend (ComponentKey, Int) -> ImageBitmap?,
    onOpen: () -> Unit,
    onMenu: () -> Unit
) {
    val iconPx = with(LocalDensity.current) { IconSize.roundToPx() }
    val icon by produceState<ImageBitmap?>(null, app.component, loadIcon) { value = loadIcon(app.component, iconPx) }
    val description = when {
        app.isPaused -> stringResource(R.string.app_paused, app.label)
        app.isWorkProfile -> stringResource(R.string.app_work, app.label)
        else -> app.label
    }
    val menuLabel = stringResource(R.string.action_open_menu)
    Column(
        modifier = Modifier
            .heightIn(min = SatchelDimens.TouchMin)
            .alpha(if (app.isPaused) PAUSED_ALPHA else 1f)
            .pointerInput(app) { detectTapGestures(onTap = { onOpen() }, onLongPress = { onMenu() }) }
            .semantics(mergeDescendants = true) {
                contentDescription = description
                onClick {
                    onOpen()
                    true
                }
                onLongClick(menuLabel) {
                    onMenu()
                    true
                }
            }
            .padding(SatchelDimens.Space1),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(IconSize)) {
            icon?.let {
                Image(it, contentDescription = null, Modifier.fillMaxSize(), filterQuality = FilterQuality.Medium)
            }
        }
        LabelText(app.label, color = SatchelTheme.colors.textParchment)
        if (app.isWorkProfile) LabelText(stringResource(R.string.work_badge), color = SatchelTheme.colors.textGold)
    }
}

private fun ComponentKey.key() = "$packageName/$className/${user.serial}"

private const val COLUMNS = 4
private const val PAUSED_ALPHA = 0.45f
private const val MESSAGE_MS = 3_000L
private val IconSize = 44.dp
