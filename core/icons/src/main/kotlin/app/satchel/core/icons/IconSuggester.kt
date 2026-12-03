package app.satchel.core.icons

import app.satchel.core.model.IconId

/**
 * Picks item icons that fit an app, from the `suggestFor` rules in `catalog.json`
 * (DESIGN.md §7.1): package hints first (most specific), then standard intent categories
 * the app handles (e.g. `APP_MESSAGING` for the user's texting app).
 */
object IconSuggester {
    fun suggest(catalog: List<IconEntry>, packageName: String, categories: Set<String>): List<IconId> {
        val items = catalog.filter { it.kind == IconEntry.Kind.ITEM }
        val byPackage = items.filter { packageName in it.suggestPackages }
        val byCategory = items.filter { entry -> entry.suggestCategories.any { it in categories } }
        return (byPackage + byCategory).map { it.id }.distinct()
    }

    /** Every intent category the catalog has a suggestion for. */
    fun categories(catalog: List<IconEntry>): Set<String> = catalog.flatMap { it.suggestCategories }.toSet()
}
