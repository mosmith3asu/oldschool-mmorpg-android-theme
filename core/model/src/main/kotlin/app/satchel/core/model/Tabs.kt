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

/** What a tab starts as on first run, before default apps are resolved. */
sealed interface TabDefault {
    data class Panel(val id: PanelId) : TabDefault

    data class App(val role: DefaultAppRole) : TabDefault

    data class Action(val id: ActionId) : TabDefault
}

/** Default tab bars (DESIGN.md §3.2). Inventory sits top centre; Options bottom. */
object DefaultTabs {
    val top: List<TabDefault> = listOf(
        TabDefault.Panel(PanelId.STATS),
        TabDefault.Panel(PanelId.QUESTS),
        TabDefault.Panel(PanelId.SPELLBOOK),
        TabDefault.Panel(PanelId.INVENTORY),
        TabDefault.Action(ActionId.SEARCH),
        TabDefault.App(DefaultAppRole.MAPS),
        TabDefault.App(DefaultAppRole.CALENDAR)
    )

    val bottom: List<TabDefault> = listOf(
        TabDefault.Panel(PanelId.COMPANIONS),
        TabDefault.App(DefaultAppRole.PHONE),
        TabDefault.App(DefaultAppRole.MESSAGES),
        TabDefault.App(DefaultAppRole.CAMERA),
        TabDefault.App(DefaultAppRole.BROWSER),
        TabDefault.Panel(PanelId.SETTINGS),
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
