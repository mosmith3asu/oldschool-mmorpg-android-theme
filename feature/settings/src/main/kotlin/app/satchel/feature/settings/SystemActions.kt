package app.satchel.feature.settings

/** Things only the host can do: system dialogs, and screens that live in other features. */
data class SystemActions(
    val isDefaultHome: Boolean,
    val versionName: String,
    val onSetHome: () -> Unit,
    val onSetWallpaper: () -> Unit,
    /** Settings → Item icons (the icon picker feature). */
    val onOpenItemIcons: () -> Unit = {},
    /** Settings → Tabs → Customize (the tabs feature). */
    val onCustomizeTabs: () -> Unit = {}
)
