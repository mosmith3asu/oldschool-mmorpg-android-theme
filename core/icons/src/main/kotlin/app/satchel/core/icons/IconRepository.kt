package app.satchel.core.icons

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.core.graphics.scale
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

    /** Item icons only (the ones an app can wear), in catalog order. */
    val items: List<IconEntry> get() = catalog.filter { it.kind == IconEntry.Kind.ITEM }

    /** Intent categories that have at least one suggested icon. */
    val suggestionCategories: Set<String> by lazy { IconSuggester.categories(catalog) }

    /** The art palette shipped from `design/palette.gpl`; empty if it is missing. */
    private val palette: IntArray by lazy {
        runCatching {
            context.assets.open(IconCatalog.PALETTE).bufferedReader().use { ArtPalette.parseGpl(it.readText()) }
        }.getOrDefault(IntArray(0))
    }

    private val retroCache = LruCache<String, Bitmap>(CACHE_ENTRIES)

    fun suggestions(packageName: String, categories: Set<String>): List<IconId> =
        IconSuggester.suggest(catalog, packageName, categories)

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

    /**
     * The app icon [source] run through [RetroFilter] at item-icon size (32 art px), or null
     * if the palette is missing. [key] identifies the source for caching.
     */
    suspend fun retroize(key: String, source: Bitmap): Bitmap? = withContext(Dispatchers.Default) {
        retroCache.get(key)?.let { return@withContext it }
        if (palette.isEmpty()) return@withContext null
        val inner = ITEM_ART - 2
        val scaled = source.copy(Bitmap.Config.ARGB_8888, false).scale(inner, inner)
        val pixels = IntArray(inner * inner)
        scaled.getPixels(pixels, 0, inner, 0, 0, inner, inner)
        val out = RetroFilter.apply(pixels, inner, palette)
        Bitmap.createBitmap(out, ITEM_ART, ITEM_ART, Bitmap.Config.ARGB_8888).also { retroCache.put(key, it) }
    }

    private companion object {
        const val CACHE_ENTRIES = 96
        const val ITEM_ART = 32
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
            ActionId.QUICK_SETTINGS -> "tab_quick_settings"
            ActionId.WALLPAPER -> "tab_wallpaper"
            ActionId.TOGGLE_LABELS -> "tab_labels"
            ActionId.TOGGLE_LOCK_LAYOUT -> "tab_lock_layout"
            ActionId.GATE_SETUP -> "tab_align_plaque"
        }
    )
}
