package app.satchel

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.designsystem.StoneButton
import app.satchel.core.designsystem.StoneFrame

/** Placeholder home for Phase 0: proves the design system wiring and launches the spike. */
@Composable
fun FoundationsScreen(onSetWallpaper: () -> Unit, modifier: Modifier = Modifier) {
    SatchelTheme {
        val colors = SatchelTheme.colors
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.background)
                .safeDrawingPadding()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            StoneFrame {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BasicText(
                        text = stringResource(R.string.foundations_title),
                        style = TextStyle(color = colors.parchment, fontSize = 24.sp),
                        modifier = Modifier.semantics { heading() }
                    )
                    BasicText(
                        text = stringResource(R.string.foundations_body),
                        style = TextStyle(color = colors.parchment, fontSize = 16.sp)
                    )
                    StoneButton(text = stringResource(R.string.set_wallpaper), onClick = onSetWallpaper)
                }
            }
        }
    }
}

@Preview
@Composable
private fun FoundationsScreenPreview() {
    FoundationsScreen(onSetWallpaper = {})
}
