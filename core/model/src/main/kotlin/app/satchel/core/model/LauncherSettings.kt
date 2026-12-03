package app.satchel.core.model

/** User-facing launcher settings (DESIGN.md §5). Grows with each phase. */
data class LauncherSettings(
    val showLabels: Boolean = false,
    val pageCount: Int = 1,
    val lockLayout: Boolean = false,
    val frameStyle: String = DEFAULT_FRAME_STYLE,
    /** Page shown on start and when Home is pressed (0-based). */
    val defaultPage: Int = 0,
    val iconStyle: IconStyle = IconStyle.ITEMS,
    /** Use suggested item icons for apps without a per-app choice, including newly installed ones. */
    val autoSuggestIcons: Boolean = true,
    /** Mirrors both tab bars for left-handed use. */
    val leftHanded: Boolean = false,
    val haptics: Boolean = true,
    /** Short original sound effects. Off by default, and never in silent or vibrate mode. */
    val soundEffects: Boolean = false
) {
    companion object {
        const val MAX_PAGES = 9
        const val DEFAULT_FRAME_STYLE = "granite"
    }
}
