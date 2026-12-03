package app.satchel.core.model

/**
 * Stable id of an item icon, tied to its file name in `assets/icons` (e.g. "sealed_letter").
 * Never an `R.drawable` int, so art can be redrawn without breaking saved layouts (ADR 0005).
 */
@JvmInline
value class IconId(val value: String) {
    init {
        require(value.matches(PATTERN)) { "IconId must be lower_snake_case, was '$value'" }
    }

    private companion object {
        val PATTERN = Regex("[a-z][a-z0-9_]*")
    }
}

/** What an app is drawn with. */
sealed interface IconChoice {
    /** One of our pixel-art item icons. */
    data class Item(val id: IconId) : IconChoice

    /** The app's own (system) icon. */
    data object AppIcon : IconChoice

    /** The app's own icon run through the pixel "retro-ize" filter. */
    data object Retro : IconChoice
}

/** A per-app choice made in the icon picker. It always wins over the icon style setting. */
data class IconOverride(val component: ComponentKey, val choice: IconChoice)

/** Settings → Icons → Icon style (DESIGN.md §5). */
enum class IconStyle {
    /** Item icons where we have a suggestion, the app's own icon otherwise. */
    ITEMS,

    /** Item icons where we have a suggestion, pixel-filtered app icons otherwise. */
    ITEMS_AND_RETRO,

    /** The apps' own icons (per-app picks still apply). */
    APP_ICONS
}

/** How the launcher decides which icon an app gets (ADR 0012). */
object IconRules {
    /**
     * 1. A per-app [override] always wins.
     * 2. Otherwise, with [autoSuggest] on and a style other than [IconStyle.APP_ICONS], the best
     *    [suggestion] for the app is used.
     * 3. Otherwise [IconStyle.ITEMS_AND_RETRO] pixel-filters the app icon, and the other styles
     *    keep the app's own icon.
     */
    fun resolve(override: IconChoice?, suggestion: IconId?, style: IconStyle, autoSuggest: Boolean): IconChoice = when {
        override != null -> override
        suggestion != null && autoSuggest && style != IconStyle.APP_ICONS -> IconChoice.Item(suggestion)
        style == IconStyle.ITEMS_AND_RETRO -> IconChoice.Retro
        else -> IconChoice.AppIcon
    }
}
