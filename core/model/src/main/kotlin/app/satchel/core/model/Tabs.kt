package app.satchel.core.model

enum class Bar { TOP, BOTTOM }

enum class PanelId { INVENTORY, SPELLBOOK, STATS, COMPANIONS, MUSIC, QUESTS, SETTINGS }

/** System or launcher actions a tab can run (DESIGN.md §3.2). Stored by name, so only append. */
enum class ActionId {
    NOTIFICATIONS,
    SEARCH,
    SETTINGS,
    QUICK_SETTINGS,
    WALLPAPER,
    TOGGLE_LABELS,
    TOGGLE_LOCK_LAYOUT,
    GATE_SETUP
}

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

/** What a tab starts as on first run, before default apps are resolved. */
sealed interface TabDefault {
    data class Panel(val id: PanelId) : TabDefault

    data class App(val role: DefaultAppRole) : TabDefault

    data class Action(val id: ActionId) : TabDefault
}

/** Default tab bars (DESIGN.md §3.2). Inventory sits top centre; Options bottom. */
object DefaultTabs {
    val top: List<TabDefault> = listOf(
        TabDefault.Action(ActionId.QUICK_SETTINGS),
        TabDefault.Panel(PanelId.STATS),
        TabDefault.Panel(PanelId.QUESTS),
        TabDefault.Panel(PanelId.INVENTORY),
        TabDefault.Action(ActionId.WALLPAPER),
        TabDefault.Action(ActionId.NOTIFICATIONS),
        TabDefault.Panel(PanelId.SPELLBOOK)
    )

    val bottom: List<TabDefault> = listOf(
        TabDefault.Panel(PanelId.COMPANIONS),
        TabDefault.Action(ActionId.SEARCH),
        TabDefault.Action(ActionId.TOGGLE_LOCK_LAYOUT),
        TabDefault.Action(ActionId.GATE_SETUP),
        TabDefault.Panel(PanelId.SETTINGS),
        TabDefault.Action(ActionId.TOGGLE_LABELS),
        TabDefault.Panel(PanelId.MUSIC)
    )

    /** Resolves defaults into tab slots; roles without a default app become empty tabs. */
    fun resolve(resolveApp: (DefaultAppRole) -> ComponentKey?): List<TabSlot> =
        listOf(Bar.TOP to top, Bar.BOTTOM to bottom).flatMap { (bar, defaults) ->
            defaults.mapIndexed { index, default ->
                val target = when (default) {
                    is TabDefault.Panel -> TabTarget.Panel(default.id)
                    is TabDefault.Action -> TabTarget.Action(default.id)
                    is TabDefault.App -> resolveApp(default.role)?.let(TabTarget::LaunchApp) ?: TabTarget.Empty
                }
                TabSlot(bar, index, target)
            }
        }

    /** Apps placed on the first inventory page on first run ("Classic" starter layout). */
    val starterInventory: List<DefaultAppRole> = listOf(
        DefaultAppRole.PHONE,
        DefaultAppRole.MESSAGES,
        DefaultAppRole.CAMERA,
        DefaultAppRole.BROWSER,
        DefaultAppRole.GALLERY,
        DefaultAppRole.MAPS,
        DefaultAppRole.EMAIL,
        DefaultAppRole.CALENDAR,
        DefaultAppRole.CLOCK,
        DefaultAppRole.CONTACTS,
        DefaultAppRole.MUSIC,
        DefaultAppRole.STORE,
        DefaultAppRole.SETTINGS
    )
}

/**
 * Pure edits for tab customization (Phase 3). The 14 tabs form one list, top bar first
 * (top 0..6, then bottom 0..6), so "move" can carry a tab from one bar to the other.
 */
object TabEdits {
    const val TAB_COUNT = TabSlot.TABS_PER_BAR * 2

    /** All 14 tabs in order. Missing slots (e.g. before seeding) are filled with empty tabs. */
    fun ordered(tabs: List<TabSlot>): List<TabSlot> {
        val byKey = tabs.associateBy { it.bar to it.index }
        return (0 until TAB_COUNT).map { position ->
            val (bar, index) = slotAt(position)
            byKey[bar to index] ?: TabSlot(bar, index, TabTarget.Empty)
        }
    }

    /** Position 0..13 of a tab in the combined order. */
    fun position(bar: Bar, index: Int): Int = if (bar == Bar.TOP) index else TabSlot.TABS_PER_BAR + index

    private fun slotAt(position: Int): Pair<Bar, Int> = if (position < TabSlot.TABS_PER_BAR) {
        Bar.TOP to position
    } else {
        Bar.BOTTOM to position - TabSlot.TABS_PER_BAR
    }

    /** Gives the tab at [bar] / [index] a new [target]. */
    fun assign(tabs: List<TabSlot>, bar: Bar, index: Int, target: TabTarget): List<TabSlot> =
        ordered(tabs).map { if (it.bar == bar && it.index == index) it.copy(target = target) else it }

    /**
     * Swaps the tab at [bar] / [index] with the one [delta] places later (negative = earlier)
     * in the combined order. Returns null when that would leave the 14 tabs.
     */
    fun move(tabs: List<TabSlot>, bar: Bar, index: Int, delta: Int): List<TabSlot>? {
        val from = position(bar, index)
        val to = from + delta
        if (to !in 0 until TAB_COUNT) return null
        val all = ordered(tabs)
        return all.mapIndexed { i, slot ->
            when (i) {
                from -> slot.copy(target = all[to].target)
                to -> slot.copy(target = all[from].target)
                else -> slot
            }
        }
    }
}
