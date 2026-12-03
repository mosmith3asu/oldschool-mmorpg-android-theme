package app.satchel.core.icons

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import app.satchel.core.model.ActionId
import app.satchel.core.model.IconId
import app.satchel.core.model.PanelId
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Loads catalog icons from assets by their stable [IconId] (never a resource int, ADR 0005). */
@Singleton
class IconRepository @Inject constructor(@param:ApplicationContext private val context: Context) {

    private val cache = LruCache<IconId, Bitmap>(CACHE_ENTRIES)

    val catalog: List<IconEntry> by lazy {
        context.assets.open(IconCatalog.CATALOG).bufferedReader().use { IconCatalog.parse(it.readText()) }
    }

    private val byId: Map<IconId, IconEntry> by lazy { catalog.associateBy { it.id } }

    fun entry(id: IconId): IconEntry? = byId[id]

    /** The icon at its native art size (32 or 26 px), or null if the id isn't in the catalog. */
    suspend fun bitmap(id: IconId): Bitmap? = withContext(Dispatchers.IO) {
        cache.get(id)?.let { return@withContext it }
        val entry = byId[id] ?: return@withContext null
        val options = BitmapFactory.Options().apply { inScaled = false }
        context.assets.open("${IconCatalog.ASSET_DIR}/${entry.file}").use {
            BitmapFactory.decodeStream(it, null, options)
        }?.also { cache.put(id, it) }
    }

    private companion object {
        const val CACHE_ENTRIES = 96
    }
}

/** Tab icon for each built-in panel and action. */
object TabIcons {
    fun panel(id: PanelId): IconId = IconId(
        when (id) {
            PanelId.INVENTORY -> "tab_inventory"
            PanelId.SPELLBOOK -> "tab_spellbook"
            PanelId.STATS -> "tab_stats"
            PanelId.COMPANIONS -> "tab_companions"
            PanelId.MUSIC -> "tab_music"
            PanelId.QUESTS -> "tab_quests"
            PanelId.SETTINGS -> "tab_options"
        }
    )

    fun action(id: ActionId): IconId = IconId(
        when (id) {
            ActionId.NOTIFICATIONS -> "tab_notifications"
            ActionId.SEARCH -> "tab_search"
            ActionId.SETTINGS -> "tab_options"
        }
    )
}
