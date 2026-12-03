package app.satchel.core.model

/** An app the launcher can show, from `LauncherApps` for the main or a work profile. */
data class LauncherApp(
    val component: ComponentKey,
    val label: String,
    /** True for apps in a work (or other managed) profile. */
    val isWorkProfile: Boolean = false,
    /** True while the app's profile is paused (quiet mode) or the app is suspended. */
    val isPaused: Boolean = false
)

/**
 * Standard phone functions, resolved to the user's default app at first run to fill the
 * default tabs and the starter inventory.
 */
enum class DefaultAppRole {
    PHONE,
    MESSAGES,
    CAMERA,
    BROWSER,
    GALLERY,
    MAPS,
    EMAIL,
    CALENDAR,
    CLOCK,
    CONTACTS,
    MUSIC,
    STORE,
    SETTINGS
}
