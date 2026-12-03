package app.satchel.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.satchel.core.designsystem.BodyText
import app.satchel.core.designsystem.LabelText
import app.satchel.core.designsystem.SatchelDimens
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.designsystem.StoneButton
import app.satchel.core.designsystem.TitleText
import app.satchel.core.model.LauncherSettings

/** The Options panel. */
@Composable
fun SettingsScreen(
    system: SystemActions,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.state.collectAsStateWithLifecycle()
    SettingsContent(
        settings = settings,
        system = system,
        onShowLabels = { viewModel.setShowLabels(it) },
        onLockLayout = { viewModel.setLockLayout(it) },
        onFrameStyle = { viewModel.setFrameStyle(it) },
        onAddPage = { viewModel.addPage() },
        onRemovePage = { viewModel.removeLastPage() },
        onResetTabs = { viewModel.resetTabs() },
        modifier = modifier
    )
}

@Composable
fun SettingsContent(
    settings: LauncherSettings,
    system: SystemActions,
    onShowLabels: (Boolean) -> Unit,
    onLockLayout: (Boolean) -> Unit,
    onFrameStyle: (String) -> Unit,
    onAddPage: () -> Unit,
    onRemovePage: () -> Unit,
    onResetTabs: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(SatchelDimens.Space3),
        verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space3)
    ) {
        TitleText(stringResource(R.string.options_title))

        Section(stringResource(R.string.section_setup))
        if (system.isDefaultHome) {
            BodyText(stringResource(R.string.home_is_set))
        } else {
            StoneButton(
                stringResource(R.string.set_home),
                onClick = system.onSetHome,
                modifier = Modifier.fillMaxWidth()
            )
        }
        StoneButton(
            stringResource(R.string.set_wallpaper),
            onClick = system.onSetWallpaper,
            modifier = Modifier.fillMaxWidth()
        )

        Section(stringResource(R.string.section_layout))
        BodyText(stringResource(R.string.pages, settings.pageCount))
        Row(horizontalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
            StoneButton(stringResource(R.string.page_add), onClick = onAddPage, modifier = Modifier.weight(1f))
            StoneButton(stringResource(R.string.page_remove), onClick = onRemovePage, modifier = Modifier.weight(1f))
        }
        LabelText(stringResource(R.string.page_remove_hint), color = SatchelTheme.colors.textMuted)
        ToggleRow(stringResource(R.string.labels), settings.showLabels, onShowLabels)
        ToggleRow(stringResource(R.string.lock_layout), settings.lockLayout, onLockLayout)

        Section(stringResource(R.string.section_look))
        BodyText(stringResource(R.string.frame_style))
        FRAME_STYLES.forEach { (id, label) ->
            ChoiceRow(stringResource(label), selected = settings.frameStyle == id, onSelect = { onFrameStyle(id) })
        }

        Section(stringResource(R.string.section_tabs))
        StoneButton(stringResource(R.string.reset_tabs), onClick = onResetTabs, modifier = Modifier.fillMaxWidth())

        Section(stringResource(R.string.section_about))
        BodyText(stringResource(R.string.privacy))
        LabelText(stringResource(R.string.version, system.versionName), color = SatchelTheme.colors.textMuted)
    }
}

@Composable
private fun Section(title: String) {
    LabelText(title.uppercase(), modifier = Modifier.padding(top = SatchelDimens.Space2))
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = SatchelDimens.Space3),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BodyText(label, modifier = Modifier.weight(1f))
        BodyText(
            stringResource(if (checked) R.string.on else R.string.off),
            color = if (checked) SatchelTheme.colors.textGold else SatchelTheme.colors.textMuted
        )
    }
}

@Composable
private fun ChoiceRow(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .padding(vertical = SatchelDimens.Space3),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BodyText(if (selected) "◆" else "◇", color = SatchelTheme.colors.textGold)
        BodyText(label, modifier = Modifier.padding(start = SatchelDimens.Space3))
    }
}

private val FRAME_STYLES = listOf(
    "granite" to R.string.frame_granite,
    "sandstone" to R.string.frame_sandstone,
    "slate" to R.string.frame_slate
)

@Preview
@Composable
private fun SettingsPreview() {
    SatchelTheme {
        SettingsContent(
            settings = LauncherSettings(),
            system = SystemActions(isDefaultHome = false, versionName = "0.1.0", onSetHome = {}, onSetWallpaper = {}),
            onShowLabels = {},
            onLockLayout = {},
            onFrameStyle = {},
            onAddPage = {},
            onRemovePage = {},
            onResetTabs = {}
        )
    }
}
