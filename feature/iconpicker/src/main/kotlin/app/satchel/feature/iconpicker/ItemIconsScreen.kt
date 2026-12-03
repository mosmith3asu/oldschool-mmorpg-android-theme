package app.satchel.feature.iconpicker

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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
import app.satchel.core.model.UserKey

/** Settings → Item icons: every app with its current icon; tapping one opens the picker. */
@Composable
fun ItemIconsScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: IconPickerViewModel = hiltViewModel()
) {
    var picking by rememberSaveable(stateSaver = ComponentSaver) { mutableStateOf<ComponentKey?>(null) }
    val rows by viewModel.rows.collectAsStateWithLifecycle()
    val current = picking
    if (current != null) {
        // Same ViewModelStoreOwner, so hiltViewModel() hands the picker this same instance.
        IconPickerScreen(component = current, onClose = { picking = null }, modifier = modifier)
    } else {
        AppList(rows, viewModel::iconFor, onPick = { picking = it }, onClose = onClose, modifier = modifier)
    }
}

@Composable
private fun AppList(
    rows: List<AppIconRow>,
    loadIcon: suspend (ComponentKey, IconChoice, Int) -> SlotIcon?,
    onPick: (ComponentKey) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(SatchelDimens.Space2),
        verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)
    ) {
        TitleText(stringResource(R.string.item_icons_title))
        LabelText(stringResource(R.string.item_icons_hint))
        LazyColumn(Modifier.weight(1f)) {
            items(rows, key = {
                it.app.component.let { c -> "${c.packageName}/${c.className}/${c.user.serial}" }
            }) { row ->
                AppIconRowItem(row, loadIcon) { onPick(row.app.component) }
            }
        }
        StoneButton(stringResource(R.string.item_icons_close), onClose, Modifier.fillMaxWidth())
    }
}

@Composable
private fun AppIconRowItem(
    row: AppIconRow,
    loadIcon: suspend (ComponentKey, IconChoice, Int) -> SlotIcon?,
    onClick: () -> Unit
) {
    val px = with(LocalDensity.current) { RowIcon.roundToPx() }
    val icon by produceState<SlotIcon?>(null, row.app.component, row.choice, loadIcon) {
        value = loadIcon(row.app.component, row.choice, px)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = SatchelDimens.TouchMin)
            .focusRing(SatchelTheme.colors.focusRing, SatchelTheme.colors.frameOutline)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = SatchelDimens.Space1),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SatchelDimens.Space3)
    ) {
        Box(Modifier.size(RowIcon), contentAlignment = Alignment.Center) {
            icon?.let { SlotIconImage(it, RowIcon) }
        }
        BodyText(row.app.label, modifier = Modifier.weight(1f))
        if (row.isOwnChoice) LabelText(stringResource(R.string.item_icons_own))
    }
}

/** Saves the app being picked across configuration changes. */
private val ComponentSaver = Saver<ComponentKey?, List<Any>>(
    save = { key -> key?.let { listOf(it.packageName, it.className, it.user.serial) } ?: emptyList() },
    restore = { list ->
        if (list.size ==
            SAVED_PARTS
        ) {
            ComponentKey(list[0] as String, list[1] as String, UserKey(list[2] as Long))
        } else {
            null
        }
    }
)

private const val SAVED_PARTS = 3
private val RowIcon = 40.dp
