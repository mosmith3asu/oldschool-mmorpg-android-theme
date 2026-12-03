package app.satchel.feature.panels

import app.satchel.core.model.LauncherApp

/** Callbacks for the Spellbook (A to Z app drawer). */
interface SpellbookActions {
    fun onQueryChange(query: String)

    fun open(app: LauncherApp)

    fun addToInventory(app: LauncherApp)

    fun examine(app: LauncherApp)

    fun uninstall(app: LauncherApp)
}
