package app.satchel.feature.settings

/** Things only the host activity can do (system dialogs). */
data class SystemActions(
    val isDefaultHome: Boolean,
    val versionName: String,
    val onSetHome: () -> Unit,
    val onSetWallpaper: () -> Unit
)
