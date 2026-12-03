package app.satchel.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import app.satchel.core.designsystem.BodyText
import app.satchel.core.designsystem.SatchelDimens
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.designsystem.StoneButton
import app.satchel.core.designsystem.StoneFrame
import app.satchel.core.designsystem.TitleText

/** First-run card asking to become the Home app, with a one-line why (DESIGN.md §3.6 step 2). */
@Composable
fun SetHomePrompt(onSetHome: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    StoneFrame(modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
            TitleText(stringResource(R.string.set_home_title))
            BodyText(stringResource(R.string.set_home_body))
            Row(horizontalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
                StoneButton(stringResource(R.string.set_home_yes), onClick = onSetHome, modifier = Modifier.weight(1f))
                StoneButton(
                    stringResource(R.string.set_home_later),
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview
@Composable
private fun SetHomePromptPreview() {
    SatchelTheme { SetHomePrompt(onSetHome = {}, onDismiss = {}) }
}
