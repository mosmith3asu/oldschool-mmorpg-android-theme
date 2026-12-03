package app.satchel.core.model

/** User-facing launcher settings (DESIGN.md §5). Grows with each phase. */
data class LauncherSettings(
    val showLabels: Boolean = false,
    val pageCount: Int = 1,
    val lockLayout: Boolean = false,
    val frameStyle: String = DEFAULT_FRAME_STYLE
) {
    companion object {
        const val MAX_PAGES = 9
        const val DEFAULT_FRAME_STYLE = "granite"
    }
}
