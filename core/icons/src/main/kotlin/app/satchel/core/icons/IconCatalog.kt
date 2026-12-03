package app.satchel.core.icons

import app.satchel.core.model.IconId
import org.json.JSONObject

/** One entry of `icons/catalog.json`. [file] is relative to the `icons/` assets folder. */
data class IconEntry(
    val id: IconId,
    val file: String,
    val label: String,
    val kind: Kind,
    val group: String,
    val version: Int,
    val suggestPackages: List<String> = emptyList(),
    val suggestCategories: List<String> = emptyList()
) {
    enum class Kind { ITEM, TAB }
}

object IconCatalog {
    const val ASSET_DIR = "icons"
    const val CATALOG = "$ASSET_DIR/catalog.json"
    const val PALETTE = "$ASSET_DIR/palette.gpl"

    /** Parses catalog JSON. Entries with an unknown kind or a bad id are skipped, not fatal. */
    fun parse(json: String): List<IconEntry> {
        val icons = JSONObject(json).getJSONArray("icons")
        return (0 until icons.length()).mapNotNull { i ->
            val o = icons.getJSONObject(i)
            val kind = when (o.optString("kind")) {
                "item" -> IconEntry.Kind.ITEM
                "tab" -> IconEntry.Kind.TAB
                else -> return@mapNotNull null
            }
            val id = runCatching { IconId(o.getString("id")) }.getOrNull() ?: return@mapNotNull null
            val suggest = o.optJSONObject("suggestFor")
            IconEntry(
                id = id,
                file = o.getString("file"),
                label = o.optString("label", id.value),
                kind = kind,
                group = o.optString("group"),
                version = o.optInt("version", 1),
                suggestPackages = suggest?.optJSONArray("packages").strings(),
                suggestCategories = suggest?.optJSONArray("intentCategories").strings()
            )
        }
    }

    private fun org.json.JSONArray?.strings(): List<String> =
        if (this == null) emptyList() else (0 until length()).map { getString(it) }
}
