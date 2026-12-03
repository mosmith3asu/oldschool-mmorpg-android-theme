package app.satchel.core.model

/** User-facing launcher settings (DESIGN.md §5). Grows with each phase. */
data class LauncherSettings(val showLabels: Boolean = false, val pageCount: Int = 1, val lockLayout: Boolean = false) {
    companion object {
        const val MAX_PAGES = 9
    }
}
