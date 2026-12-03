package app.satchel.core.designsystem

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow

/** Gold heading text, announced as a heading. */
@Composable
fun TitleText(text: String, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        modifier = modifier.semantics { heading() },
        style = TextStyle(
            color = SatchelTheme.colors.textGold,
            fontSize = SatchelDimens.FontTitle,
            fontWeight = FontWeight.Bold
        )
    )
}

/** Parchment body text. */
@Composable
fun BodyText(text: String, modifier: Modifier = Modifier, color: Color = SatchelTheme.colors.textParchment) {
    BasicText(text = text, modifier = modifier, style = TextStyle(color = color, fontSize = SatchelDimens.FontBody))
}

/** Small single-line label, e.g. under an inventory item. */
@Composable
fun LabelText(text: String, modifier: Modifier = Modifier, color: Color = SatchelTheme.colors.textGold) {
    BasicText(
        text = text,
        modifier = modifier,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(color = color, fontSize = SatchelDimens.FontLabel)
    )
}
