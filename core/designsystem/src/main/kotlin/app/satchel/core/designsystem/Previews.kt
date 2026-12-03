package app.satchel.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** Component catalogue sample shared by previews and screenshot tests. */
@Composable
internal fun DesignSystemSample(modifier: Modifier = Modifier) {
    SatchelTheme {
        StoneFrame(modifier = modifier) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BasicText("Stone frame", style = TextStyle(color = SatchelTheme.colors.parchment))
                StoneButton(text = "Button", onClick = {})
            }
        }
    }
}

@Preview
@Composable
private fun DesignSystemSamplePreview() {
    DesignSystemSample()
}
