package app.satchel.feature.iconpicker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.satchel.core.designsystem.BodyText
import app.satchel.core.designsystem.LabelText
import app.satchel.core.designsystem.SatchelDimens
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.designsystem.SlotIcon
import app.satchel.core.designsystem.SlotIconImage
import app.satchel.core.designsystem.StoneButton
import app.satchel.core.designsystem.TitleText
import app.satchel.core.designsystem.focusRing
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.IconChoice
import app.satchel.core.model.IconId

/**
 * The icon picker for one app (DESIGN.md §3.4): live preview in a slot, Automatic /
 * App's own icon / Retro-ize, then Suggested and every item icon by group.
 */
@Composable
fun IconPickerScreen(
    component: ComponentKey,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: IconPickerViewModel = hiltViewModel()
) {
    LaunchedEffect(component) { viewModel.open(component) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    IconPickerContent(
        state = state,
        onSelect = { viewModel.select(it) },
        onApply = { viewModel.apply(onClose) },
        onCancel = onClose,
        modifier = modifier
    )
}

/** Stateless picker, used by the screen and screenshot tests. */
@Composable
fun IconPickerContent(
    state: IconPickerUiState,
    onSelect: (IconChoice?) -> Unit,
    onApply: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = state.app?.label.orEmpty()
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(SatchelDimens.Space2),
        verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)
    ) {
        TitleText(stringResource(R.string.picker_title))
        PreviewRow(state, label)
        Row(horizontalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
            StoneButton(stringResource(R.string.picker_automatic), { onSelect(null) }, Modifier.weight(1f))
            StoneButton(stringResource(R.string.picker_app_icon), { onSelect(IconChoice.AppIcon) }, Modifier.weight(1f))
            StoneButton(stringResource(R.string.picker_retro), { onSelect(IconChoice.Retro) }, Modifier.weight(1f))
        }
        val selectedItem = (state.effective as? IconChoice.Item)?.id
        LazyVerticalGrid(
            columns = GridCells.Adaptive(CellSize),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            header { stringResource(R.string.picker_suggested) }
            if (state.suggested.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LabelText(stringResource(R.string.picker_no_suggestions), color = SatchelTheme.colors.textMuted)
                }
            }
            options(state.suggested, selectedItem, onSelect, keyPrefix = "suggested")
            state.groups.forEach { group ->
                header { groupLabel(group.id) }
                options(group.icons, selectedItem, onSelect, keyPrefix = group.id)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
            StoneButton(stringResource(R.string.picker_apply), onApply, Modifier.weight(1f))
            StoneButton(stringResource(R.string.picker_cancel), onCancel, Modifier.weight(1f))
        }
    }
}

@Composable
private fun PreviewRow(state: IconPickerUiState, label: String) {
    val description = stringResource(R.string.picker_preview, label)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SatchelDimens.Space3)
    ) {
        Box(
            Modifier
                .size(PreviewSize)
                .background(SatchelTheme.colors.inventorySlot)
                .semantics { contentDescription = description },
            contentAlignment = Alignment.Center
        ) {
            state.preview?.let { SlotIconImage(it, PreviewSize * ICON_FILL) }
        }
        Column {
            BodyText(label)
            LabelText(choiceDescription(state), color = SatchelTheme.colors.textMuted)
        }
    }
}

@Composable
private fun choiceDescription(state: IconPickerUiState): String {
    val text = when (val choice = state.effective) {
        is IconChoice.Item -> stringResource(
            R.string.picker_shows_item,
            state.groups.flatMap { it.icons }.firstOrNull { it.id == choice.id }?.label ?: choice.id.value
        )
        IconChoice.AppIcon -> stringResource(R.string.picker_shows_app)
        IconChoice.Retro -> stringResource(R.string.picker_shows_retro)
    }
    return if (state.selected == null) stringResource(R.string.picker_shows_automatic, text) else text
}

private fun LazyGridScope.header(text: @Composable () -> String) {
    item(span = { GridItemSpan(maxLineSpan) }) {
        LabelText(text().uppercase(), modifier = Modifier.padding(top = SatchelDimens.Space2))
    }
}

private fun LazyGridScope.options(
    options: List<IconOption>,
    selected: IconId?,
    onSelect: (IconChoice?) -> Unit,
    keyPrefix: String
) {
    items(options, key = { "$keyPrefix/${it.id.value}" }) { option ->
        val isSelected = option.id == selected
        Box(
            Modifier
                .padding(SatchelDimens.Space1)
                .size(CellSize)
                .background(if (isSelected) SatchelTheme.colors.slotHover else SatchelTheme.colors.inventorySlot)
                .then(if (isSelected) Modifier.border(2.dp, SatchelTheme.colors.textGold) else Modifier)
                .focusRing(SatchelTheme.colors.focusRing, SatchelTheme.colors.frameOutline)
                .selectable(selected = isSelected, role = Role.RadioButton) { onSelect(IconChoice.Item(option.id)) }
                .semantics { contentDescription = option.label },
            contentAlignment = Alignment.Center
        ) {
            SlotIconImage(SlotIcon(option.image, pixelArt = true), CellSize * ICON_FILL)
        }
    }
}

@Composable
private fun groupLabel(id: String): String = stringResource(
    when (id) {
        "tools" -> R.string.group_tools
        "scrolls" -> R.string.group_scrolls
        "potions" -> R.string.group_potions
        "treasures" -> R.string.group_treasures
        "gear" -> R.string.group_gear
        else -> R.string.group_other
    }
)

private val CellSize = 56.dp
private val PreviewSize = 72.dp
private const val ICON_FILL = 0.85f
