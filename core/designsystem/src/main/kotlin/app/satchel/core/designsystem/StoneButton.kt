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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** A raised stone button with a 48dp minimum touch target. */
@Composable
fun StoneButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = SatchelTheme.colors
    Box(
        modifier =
        modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .background(colors.stone)
            .drawBehind { drawBevel(4.dp.toPx(), colors.stoneLight, colors.stoneDark, colors.mortar) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicText(text = text, style = TextStyle(color = colors.parchment, fontSize = 16.sp))
    }
}
