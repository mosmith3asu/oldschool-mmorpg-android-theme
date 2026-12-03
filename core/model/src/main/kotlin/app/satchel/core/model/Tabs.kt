package app.satchel.core.model

enum class Bar { TOP, BOTTOM }

enum class PanelId { INVENTORY, SPELLBOOK, STATS, COMPANIONS, MUSIC, QUESTS, SETTINGS }

enum class ActionId { NOTIFICATIONS, SEARCH, SETTINGS }

/** One of the 7 tabs on the top or bottom bar. */
data class TabSlot(val bar: Bar, val index: Int, val target: TabTarget) {
    init {
        require(index in 0 until TABS_PER_BAR) { "index must be in 0..6, was $index" }
    }

    companion object {
        const val TABS_PER_BAR = 7
    }
}

sealed interface TabTarget {
    data class Panel(val id: PanelId) : TabTarget

    data class LaunchApp(val component: ComponentKey) : TabTarget

    data class Action(val id: ActionId) : TabTarget

    data object Empty : TabTarget
}
