package app.satchel.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

/** A recessed single-line search box with a placeholder. */
@Composable
fun SearchField(value: String, onValueChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    val colors = SatchelTheme.colors
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(color = colors.textParchment, fontSize = SatchelDimens.FontBody),
        cursorBrush = SolidColor(colors.textGold),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = SatchelDimens.TouchMin)
            .semantics { contentDescription = placeholder },
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .background(colors.inventorySlot)
                    .border(1.dp, colors.frameShadow)
                    .padding(horizontal = SatchelDimens.Space3, vertical = SatchelDimens.Space3),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) BodyText(placeholder, color = colors.textMuted)
                inner()
            }
        }
    )
}
