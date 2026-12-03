package app.satchel.core.designsystem

/** One row of an [ItemMenu]. */
data class MenuEntry(val label: String, val danger: Boolean = false, val onClick: () -> Unit)
