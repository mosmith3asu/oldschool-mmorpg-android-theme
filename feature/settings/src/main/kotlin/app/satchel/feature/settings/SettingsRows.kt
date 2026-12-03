package app.satchel.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import app.satchel.core.designsystem.BodyText
import app.satchel.core.designsystem.LabelText
import app.satchel.core.designsystem.SatchelDimens
import app.satchel.core.designsystem.SatchelTheme

/** A titled group of settings rows. */
@Composable
internal fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space3)) {
        Section(title)
        content()
    }
}

@Composable
internal fun Section(title: String) {
    LabelText(title.uppercase(), modifier = Modifier.padding(top = SatchelDimens.Space2))
}

@Composable
internal fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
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
internal fun ChoiceRow(label: String, selected: Boolean, onSelect: () -> Unit) {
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
