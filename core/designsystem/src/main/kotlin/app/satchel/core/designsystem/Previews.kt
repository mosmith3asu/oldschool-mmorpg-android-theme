package app.satchel.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** Component catalogue sample shared by previews and screenshot tests. */
@Composable
internal fun DesignSystemSample(modifier: Modifier = Modifier, colors: SatchelColors = SatchelThemes.Granite) {
    SatchelTheme(colors = colors, pixelScale = 2) {
        StoneFrame(modifier = modifier) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TitleText("Stone frame")
                BodyText("Body text on stone")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StoneButton(text = "Button", onClick = {})
                    StoneButton(text = "Remove", onClick = {}, danger = true)
                }
                Row {
                    TabButton(icon = null, label = "Tab", selected = false, onClick = {})
                    TabButton(icon = null, label = "Selected tab", selected = true, onClick = {})
                }
                ItemMenu(
                    title = "Camera",
                    entries = listOf(
                        MenuEntry("Open") {},
                        MenuEntry("Examine") {},
                        MenuEntry("Uninstall", danger = true) {}
                    )
                )
            }
        }
    }
}

@Preview
@Composable
private fun DesignSystemSamplePreview() {
    DesignSystemSample()
}

@Preview
@Composable
private fun DesignSystemSampleSlatePreview() {
    DesignSystemSample(colors = SatchelThemes.Slate)
}
