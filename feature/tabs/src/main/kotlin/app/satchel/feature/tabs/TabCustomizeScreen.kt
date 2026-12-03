package app.satchel.feature.tabs

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.satchel.core.designsystem.BodyText
import app.satchel.core.designsystem.LabelText
import app.satchel.core.designsystem.SatchelDimens
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.designsystem.SearchField
import app.satchel.core.designsystem.StoneButton
import app.satchel.core.designsystem.TitleText
import app.satchel.core.designsystem.focusRing
import app.satchel.core.model.ActionId
import app.satchel.core.model.Bar
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.PanelId
import app.satchel.core.model.TabEdits
import app.satchel.core.model.TabSlot
import app.satchel.core.model.TabTarget

/** Which tab to edit: a bar and a 0-based index. */
@Immutable
data class TabRef(val bar: Bar, val index: Int)

/**
 * Tab customization (DESIGN.md §3.2, §5 Tabs). With [start] it opens straight on that tab
 * (long-press on a tab); without, it lists all 14 tabs (Settings → Tabs). Each tab can be
 * a panel, an app, an action or empty, and can move earlier / later, across both bars.
 */
@Composable
fun TabCustomizeScreen(
    start: TabRef?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TabsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var editingBar by rememberSaveable { mutableStateOf(start?.bar) }
    var editingIndex by rememberSaveable { mutableStateOf(start?.index ?: 0) }
    var choosingApp by rememberSaveable { mutableStateOf(false) }
    val bar = editingBar
    val editing = bar?.let { state.tab(it, editingIndex) }
    val closeEditor: () -> Unit = {
        if (start != null) onClose() else editingBar = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(SatchelDimens.Space2),
        verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)
    ) {
        when {
            bar == null -> TabList(
                tabs = state.all,
                onEdit = {
                    editingBar = it.bar
                    editingIndex = it.index
                },
                onReset = { viewModel.resetToDefaults() },
                onClose = onClose,
                modifier = Modifier.weight(1f)
            )
            choosingApp -> AppPicker(
                apps = state.apps.map { AppOption(it.component, it.label, it.isWorkProfile) },
                onChoose = { component ->
                    viewModel.assign(bar, editingIndex, TabTarget.LaunchApp(component))
                    choosingApp = false
                },
                onCancel = { choosingApp = false },
                modifier = Modifier.weight(1f)
            )
            editing != null -> TabEditor(
                tab = editing,
                onAssign = { viewModel.assign(bar, editingIndex, it) },
                onChooseApp = { choosingApp = true },
                onMove = { delta ->
                    val to = TabEdits.position(bar, editingIndex) + delta
                    if (to in 0 until TabEdits.TAB_COUNT) {
                        viewModel.move(bar, editingIndex, delta)
                        editingBar = if (to < TabSlot.TABS_PER_BAR) Bar.TOP else Bar.BOTTOM
                        editingIndex = to % TabSlot.TABS_PER_BAR
                    }
                },
                onFinish = closeEditor,
                modifier = Modifier.weight(1f)
            )
            else -> BodyText(stringResource(R.string.tab_empty))
        }
    }
}

@Composable
private fun TabList(
    tabs: List<TabUi>,
    onEdit: (TabSlot) -> Unit,
    onReset: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
        TitleText(stringResource(R.string.customize_tabs_title))
        LabelText(stringResource(R.string.customize_tabs_hint), color = SatchelTheme.colors.textMuted)
        LazyColumn(Modifier.weight(1f)) {
            items(tabs, key = { "${it.slot.bar}/${it.slot.index}" }) { tab ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = SatchelDimens.TouchMin)
                        .focusRing(SatchelTheme.colors.focusRing, SatchelTheme.colors.frameOutline)
                        .clickable(role = Role.Button) { onEdit(tab.slot) }
                        .padding(vertical = SatchelDimens.Space1),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SatchelDimens.Space3)
                ) {
                    TabIcon(tab)
                    Column(Modifier.weight(1f)) {
                        BodyText(tabLabel(tab))
                        LabelText(positionLabel(tab.slot), color = SatchelTheme.colors.textMuted)
                    }
                }
            }
        }
        StoneButton(stringResource(R.string.customize_reset), onReset, Modifier.fillMaxWidth(), danger = true)
        StoneButton(stringResource(R.string.customize_done), onClose, Modifier.fillMaxWidth())
    }
}

@Composable
private fun TabEditor(
    tab: TabUi,
    onAssign: (TabTarget) -> Unit,
    onChooseApp: () -> Unit,
    onMove: (Int) -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val current = tab.slot.target
    Column(modifier, verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
        TitleText(stringResource(R.string.customize_title))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SatchelDimens.Space3)
        ) {
            TabIcon(tab)
            Column {
                BodyText(stringResource(R.string.customize_now, tabLabel(tab)))
                LabelText(positionLabel(tab.slot), color = SatchelTheme.colors.textMuted)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
            StoneButton(stringResource(R.string.customize_move_earlier), { onMove(-1) }, Modifier.weight(1f))
            StoneButton(stringResource(R.string.customize_move_later), { onMove(1) }, Modifier.weight(1f))
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Section(stringResource(R.string.customize_panels))
            PanelId.entries.forEach { id ->
                val target = TabTarget.Panel(id)
                ChoiceRow(stringResource(panelLabel(id)), current == target) { onAssign(target) }
            }
            Section(stringResource(R.string.customize_actions))
            ActionId.entries.filter { it != ActionId.SETTINGS }.forEach { id ->
                val target = TabTarget.Action(id)
                ChoiceRow(stringResource(actionLabel(id)), current == target) { onAssign(target) }
            }
            Section(stringResource(R.string.customize_app).trimEnd('…'))
            val appText = if (current is TabTarget.LaunchApp) tabLabel(tab) else stringResource(R.string.customize_app)
            ChoiceRow(appText, current is TabTarget.LaunchApp, onChooseApp)
            ChoiceRow(stringResource(R.string.customize_empty), current == TabTarget.Empty) {
                onAssign(TabTarget.Empty)
            }
        }
        StoneButton(stringResource(R.string.customize_done), onFinish, Modifier.fillMaxWidth())
    }
}

/** An app an App tab can launch. */
@Immutable
internal data class AppOption(val component: ComponentKey, val label: String, val isWork: Boolean)

@Composable
private fun AppPicker(
    apps: List<AppOption>,
    onChoose: (ComponentKey) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(apps, query) { apps.filter { it.label.contains(query.trim(), ignoreCase = true) } }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
        TitleText(stringResource(R.string.customize_choose_app))
        SearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = stringResource(R.string.customize_search)
        )
        LazyColumn(Modifier.weight(1f)) {
            items(filtered, key = {
                it.component.let { c -> "${c.packageName}/${c.className}/${c.user.serial}" }
            }) { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = SatchelDimens.TouchMin)
                        .focusRing(SatchelTheme.colors.focusRing, SatchelTheme.colors.frameOutline)
                        .clickable(role = Role.Button) { onChoose(app.component) }
                        .padding(vertical = SatchelDimens.Space2),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BodyText(app.label, modifier = Modifier.weight(1f))
                    if (app.isWork) LabelText(stringResource(R.string.customize_work))
                }
            }
        }
        StoneButton(stringResource(R.string.customize_back), onCancel, Modifier.fillMaxWidth())
    }
}

@Composable
private fun TabIcon(tab: TabUi) {
    Box(Modifier.size(IconSize), contentAlignment = Alignment.Center) {
        tab.icon?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                modifier = Modifier.size(IconSize),
                filterQuality = if (tab.isPixelArt) FilterQuality.None else FilterQuality.Medium
            )
        }
    }
}

@Composable
private fun positionLabel(slot: TabSlot): String = stringResource(
    if (slot.bar == Bar.TOP) R.string.customize_position_top else R.string.customize_position_bottom,
    slot.index + 1
)

@Composable
private fun Section(title: String) {
    LabelText(title.uppercase(), modifier = Modifier.padding(top = SatchelDimens.Space3))
}

@Composable
private fun ChoiceRow(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = SatchelDimens.TouchMin)
            .focusRing(SatchelTheme.colors.focusRing, SatchelTheme.colors.frameOutline)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .padding(vertical = SatchelDimens.Space2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Decorative marker: the radio role announces "selected".
        BodyText(
            if (selected) "◆" else "◇",
            modifier = Modifier.clearAndSetSemantics { },
            color = SatchelTheme.colors.textGold
        )
        BodyText(label, modifier = Modifier.padding(start = SatchelDimens.Space3))
    }
}

private val IconSize = 40.dp
