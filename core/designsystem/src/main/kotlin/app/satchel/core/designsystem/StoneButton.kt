package app.satchel.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** A raised stone button with a 48dp minimum touch target. [danger] uses the destructive fill. */
@Composable
fun StoneButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, danger: Boolean = false) {
    val colors = SatchelTheme.colors
    Box(
        modifier =
        modifier
            .defaultMinSize(minWidth = SatchelDimens.TouchMin, minHeight = SatchelDimens.TouchMin)
            .focusRing(colors.focusRing, colors.frameOutline)
            .clickable(role = Role.Button, onClick = onClick)
            .background(if (danger) colors.accentDanger else colors.frameBody)
            .drawBehind { drawBevel(4.dp.toPx(), colors.frameEdge, colors.frameShadow, colors.frameOutline) }
            .padding(horizontal = SatchelDimens.Space4, vertical = SatchelDimens.Space3),
        contentAlignment = Alignment.Center
    ) {
        BasicText(
            text = text,
            style = TextStyle(
                color = if (danger) colors.textOnDanger else colors.textParchment,
                fontSize = SatchelDimens.FontBody,
                textAlign = TextAlign.Center
            )
        )
    }
}
