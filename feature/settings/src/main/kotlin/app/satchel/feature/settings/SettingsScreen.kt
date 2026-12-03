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
import androidx.compose.runtime.remember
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
import app.satchel.core.model.IconStyle
import app.satchel.core.model.LauncherSettings

/** The Options panel. */
@Composable
fun SettingsScreen(
    system: SystemActions,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.state.collectAsStateWithLifecycle()
    val actions = remember(viewModel) { object : SettingsActions by viewModel {} }
    SettingsContent(settings = settings, system = system, actions = actions, modifier = modifier)
}

/** Stateless Options panel, grouped as in DESIGN.md §5. */
@Composable
fun SettingsContent(
    settings: LauncherSettings,
    system: SystemActions,
    actions: SettingsActions,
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
        SetupSection(system)
        LayoutSection(settings, actions)
        IconsSection(settings, system, actions)
        TabsSection(system, actions)
        LookSection(settings, actions)
        SettingsSection(stringResource(R.string.section_about)) {
            BodyText(stringResource(R.string.privacy))
            LabelText(stringResource(R.string.version, system.versionName), color = SatchelTheme.colors.textMuted)
        }
    }
}

@Composable
private fun SetupSection(system: SystemActions) {
    SettingsSection(stringResource(R.string.section_setup)) {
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
    }
}

@Composable
private fun LayoutSection(settings: LauncherSettings, actions: SettingsActions) {
    SettingsSection(stringResource(R.string.section_layout)) {
        BodyText(stringResource(R.string.pages, settings.pageCount))
        Row(horizontalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
            StoneButton(stringResource(R.string.page_add), onClick = actions::addPage, modifier = Modifier.weight(1f))
            StoneButton(
                stringResource(R.string.page_remove),
                onClick = actions::removeLastPage,
                modifier = Modifier.weight(1f)
            )
        }
        LabelText(stringResource(R.string.page_remove_hint), color = SatchelTheme.colors.textMuted)
        if (settings.pageCount > 1) {
            BodyText(stringResource(R.string.default_page))
            repeat(settings.pageCount) { page ->
                ChoiceRow(
                    stringResource(R.string.page_number, page + 1),
                    selected = settings.defaultPage.coerceAtMost(settings.pageCount - 1) == page,
                    onSelect = { actions.setDefaultPage(page) }
                )
            }
        }
        ToggleRow(stringResource(R.string.labels), settings.showLabels, actions::setShowLabels)
        ToggleRow(stringResource(R.string.lock_layout), settings.lockLayout, actions::setLockLayout)
        ToggleRow(stringResource(R.string.left_handed), settings.leftHanded, actions::setLeftHanded)
    }
}

@Composable
private fun IconsSection(settings: LauncherSettings, system: SystemActions, actions: SettingsActions) {
    SettingsSection(stringResource(R.string.section_icons)) {
        BodyText(stringResource(R.string.icon_style))
        ICON_STYLES.forEach { (style, label) ->
            ChoiceRow(stringResource(label), selected = settings.iconStyle == style, onSelect = {
                actions.setIconStyle(style)
            })
        }
        ToggleRow(stringResource(R.string.auto_suggest_icons), settings.autoSuggestIcons, actions::setAutoSuggestIcons)
        LabelText(stringResource(R.string.icon_style_hint), color = SatchelTheme.colors.textMuted)
        StoneButton(
            stringResource(R.string.item_icons),
            onClick = system.onOpenItemIcons,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TabsSection(system: SystemActions, actions: SettingsActions) {
    SettingsSection(stringResource(R.string.section_tabs)) {
        StoneButton(
            stringResource(R.string.customize_tabs),
            onClick = system.onCustomizeTabs,
            modifier = Modifier.fillMaxWidth()
        )
        StoneButton(
            stringResource(R.string.reset_tabs),
            onClick = actions::resetTabs,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun LookSection(settings: LauncherSettings, actions: SettingsActions) {
    SettingsSection(stringResource(R.string.section_look)) {
        BodyText(stringResource(R.string.frame_style))
        FRAME_STYLES.forEach { (id, label) ->
            ChoiceRow(stringResource(label), selected = settings.frameStyle == id, onSelect = {
                actions.setFrameStyle(id)
            })
        }
        ToggleRow(stringResource(R.string.sound_effects), settings.soundEffects, actions::setSoundEffects)
        LabelText(stringResource(R.string.sound_effects_hint), color = SatchelTheme.colors.textMuted)
        ToggleRow(stringResource(R.string.haptics), settings.haptics, actions::setHaptics)
    }
}

private val FRAME_STYLES = listOf(
    "granite" to R.string.frame_granite,
    "sandstone" to R.string.frame_sandstone,
    "slate" to R.string.frame_slate
)

private val ICON_STYLES = listOf(
    IconStyle.ITEMS to R.string.icon_style_items,
    IconStyle.ITEMS_AND_RETRO to R.string.icon_style_items_retro,
    IconStyle.APP_ICONS to R.string.icon_style_app
)

@Preview
@Composable
private fun SettingsPreview() {
    SatchelTheme {
        SettingsContent(
            settings = LauncherSettings(),
            system = SystemActions(isDefaultHome = false, versionName = "0.1.0", onSetHome = {}, onSetWallpaper = {}),
            actions = SettingsActions.None
        )
    }
}
