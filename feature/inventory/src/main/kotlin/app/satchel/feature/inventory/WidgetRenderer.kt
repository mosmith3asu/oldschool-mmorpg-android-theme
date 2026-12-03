package app.satchel.feature.inventory

import androidx.compose.runtime.Composable
import app.satchel.core.model.HomeItem

/** Draws a hosted widget. Swappable so previews and screenshot tests don't need a real widget host. */
interface WidgetRenderer {
    @Composable
    fun Render(item: HomeItem.Widget, onLongPress: () -> Unit)
}
