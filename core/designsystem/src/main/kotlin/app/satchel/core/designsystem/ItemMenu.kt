package app.satchel.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * The long-press "right-click" menu (DESIGN.md §3.3): dark leather body, parchment border,
 * a muted title, first action in gold and destructive actions in red. Positioning is up to
 * the caller.
 */
@Composable
fun ItemMenu(title: String, entries: List<MenuEntry>, modifier: Modifier = Modifier) {
    val colors = SatchelTheme.colors
    Column(
        modifier = modifier
            .width(IntrinsicSize.Max)
            .widthIn(min = 160.dp, max = 280.dp)
            .background(colors.menuBg)
            .border(2.dp, colors.menuBorder)
            .padding(vertical = SatchelDimens.Space1)
            .semantics { paneTitle = title },
        horizontalAlignment = Alignment.Start
    ) {
        BasicText(
            text = title,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = SatchelDimens.Space3, vertical = SatchelDimens.Space1),
            style = TextStyle(color = colors.menuTitle, fontSize = SatchelDimens.FontLabel)
        )
        entries.forEachIndexed { index, entry ->
            val color = when {
                entry.danger -> colors.textDanger
                index == 0 -> colors.textGold
                else -> colors.textParchment
            }
            BasicText(
                text = entry.label,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = SatchelDimens.TouchMin)
                    .focusRing(colors.focusRing, colors.frameOutline)
                    .clickable(role = Role.Button, onClick = entry.onClick)
                    .padding(horizontal = SatchelDimens.Space3, vertical = SatchelDimens.Space3),
                style = TextStyle(
                    color = color,
                    fontSize = SatchelDimens.FontBody,
                    fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Normal
                )
            )
        }
    }
}
