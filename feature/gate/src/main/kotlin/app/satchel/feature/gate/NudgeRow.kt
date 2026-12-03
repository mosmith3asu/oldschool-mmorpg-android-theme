package app.satchel.feature.gate

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.satchel.core.designsystem.SatchelDimens
import app.satchel.core.designsystem.StoneButton

/** Moves the panel one dp at a time, for fine alignment without dragging. */
@Composable
internal fun NudgeRow(widthPx: Int, heightPx: Int, onMoveBy: (Float, Float) -> Unit) {
    val onePx = with(LocalDensity.current) { 1.dp.toPx() }
    val dx = onePx / widthPx
    val dy = onePx / heightPx
    Row(horizontalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
        Nudge("▲", stringResource(R.string.nudge_up), onClick = { onMoveBy(0f, -dy) }, modifier = Modifier.weight(1f))
        Nudge("▼", stringResource(R.string.nudge_down), onClick = { onMoveBy(0f, dy) }, modifier = Modifier.weight(1f))
        Nudge("◀", stringResource(R.string.nudge_left), onClick = { onMoveBy(-dx, 0f) }, modifier = Modifier.weight(1f))
        Nudge("▶", stringResource(R.string.nudge_right), onClick = { onMoveBy(dx, 0f) }, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun Nudge(symbol: String, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    StoneButton(symbol, onClick = onClick, modifier = modifier.semantics { contentDescription = description })
}
