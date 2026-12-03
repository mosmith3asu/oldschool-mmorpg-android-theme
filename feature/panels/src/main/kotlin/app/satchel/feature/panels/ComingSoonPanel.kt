package app.satchel.feature.panels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.satchel.core.designsystem.BodyText
import app.satchel.core.designsystem.SatchelDimens
import app.satchel.core.designsystem.TitleText

/** Placeholder for panels that arrive in Phase 3 (Stats, Companions, Music, Quests). */
@Composable
fun ComingSoonPanel(title: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(SatchelDimens.Space4),
        verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space3, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TitleText(stringResource(R.string.coming_soon_title, title))
        BodyText(stringResource(R.string.coming_soon_body))
    }
}
