package app.satchel.feature.inventory

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import app.satchel.core.designsystem.BodyText
import app.satchel.core.designsystem.LabelText
import app.satchel.core.designsystem.SatchelDimens
import app.satchel.core.designsystem.SatchelPalette
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.designsystem.SearchField
import app.satchel.core.designsystem.SlotIcon
import app.satchel.core.designsystem.SlotIconImage
import app.satchel.core.designsystem.StoneButton
import app.satchel.core.designsystem.StoneFrame
import app.satchel.core.designsystem.TitleText
import app.satchel.core.designsystem.focusRing
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.IconChoice
import app.satchel.core.model.LauncherApp
import app.satchel.feature.inventory.widget.WidgetChoice

/** A dim layer that closes the overlay on tap, with [content] placed at [anchor] and kept on screen. */
@Composable
internal fun AnchoredOverlay(
    anchor: Offset,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier
            .fillMaxSize()
            .background(SatchelPalette.UiScrim)
            .pointerInput(onDismiss) { detectTapGestures { onDismiss() } }
    ) {
        Layout(content = content, modifier = Modifier.fillMaxSize()) { measurables, constraints ->
            val loose = Constraints(maxWidth = constraints.maxWidth, maxHeight = constraints.maxHeight)
            val placeable = measurables.first().measure(loose)
            layout(constraints.maxWidth, constraints.maxHeight) {
                val x = anchor.x.toInt().coerceIn(0, (constraints.maxWidth - placeable.width).coerceAtLeast(0))
                val y = anchor.y.toInt().coerceIn(0, (constraints.maxHeight - placeable.height).coerceAtLeast(0))
                placeable.place(x, y)
            }
        }
    }
}

/** A full-panel chooser: title, optional search box, list, and a Cancel button. */
@Composable
internal fun ChooserPanel(
    title: String,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier
            .fillMaxSize()
            .background(SatchelPalette.UiScrim)
            .padding(SatchelDimens.Space3)
    ) {
        StoneFrame(Modifier.fillMaxSize(), background = SatchelTheme.colors.inventoryBg) {
            Column(
                Modifier.padding(SatchelDimens.Space2),
                verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)
            ) {
                TitleText(title)
                Box(Modifier.weight(1f)) { content() }
                StoneButton(
                    text = stringResource(R.string.menu_cancel),
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
internal fun AppChooser(
    apps: List<LauncherApp>,
    loadIcon: suspend (ComponentKey, IconChoice, Int) -> SlotIcon?,
    onChoose: (ComponentKey) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(apps, query) { apps.filter { it.label.contains(query.trim(), ignoreCase = true) } }
    ChooserPanel(title = stringResource(R.string.choose_app_title), onCancel = onCancel, modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
            SearchField(value = query, onValueChange = {
                query = it
            }, placeholder = stringResource(R.string.search_apps))
            LazyColumn {
                items(filtered, key = {
                    "${it.component.packageName}/${it.component.className}/${it.component.user.serial}"
                }) { app ->
                    AppRow(app, loadIcon, onClick = { onChoose(app.component) })
                }
            }
        }
    }
}

@Composable
private fun AppRow(
    app: LauncherApp,
    loadIcon: suspend (ComponentKey, IconChoice, Int) -> SlotIcon?,
    onClick: () -> Unit
) {
    val iconPx = with(LocalDensity.current) { RowIcon.roundToPx() }
    val icon by produceState<SlotIcon?>(null, app.component, loadIcon) {
        value = loadIcon(app.component, IconChoice.AppIcon, iconPx)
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
        Box(Modifier.size(RowIcon)) {
            icon?.let { SlotIconImage(it, RowIcon) }
        }
        BodyText(app.label, modifier = Modifier.weight(1f))
        if (app.isWorkProfile) LabelText(stringResource(R.string.work_badge))
    }
}

@Composable
internal fun WidgetChooser(
    choices: List<WidgetChoice>,
    onChoose: (WidgetChoice) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    ChooserPanel(title = stringResource(R.string.choose_widget_title), onCancel = onCancel, modifier = modifier) {
        if (choices.isEmpty()) {
            BodyText(stringResource(R.string.no_widgets))
        } else {
            LazyColumn {
                items(choices, key = { it.key }) { choice ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = SatchelDimens.TouchMin)
                            .focusRing(SatchelTheme.colors.focusRing, SatchelTheme.colors.frameOutline)
                            .clickable(role = Role.Button) { onChoose(choice) }
                            .padding(vertical = SatchelDimens.Space2)
                    ) {
                        BodyText(stringResource(R.string.widget_choice, choice.label, choice.spanX, choice.spanY))
                        LabelText(choice.appLabel, color = SatchelTheme.colors.textMuted)
                    }
                }
            }
        }
    }
}

/** A short message at the bottom of the inventory. */
@Composable
internal fun MessageBanner(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .padding(SatchelDimens.Space3)
            .background(SatchelTheme.colors.menuBg)
            .padding(SatchelDimens.Space3)
    ) {
        BodyText(text)
    }
}

private val RowIcon = 40.dp
