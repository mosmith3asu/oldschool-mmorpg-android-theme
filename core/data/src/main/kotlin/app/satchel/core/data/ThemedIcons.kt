package app.satchel.core.data

import android.graphics.Bitmap
import app.satchel.core.icons.IconRepository
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.IconChoice
import app.satchel.core.model.IconId
import app.satchel.core.model.IconRules
import app.satchel.core.model.IconStyle
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

/** An icon ready to draw. [pixelArt] icons are scaled nearest-neighbour, app icons smoothly. */
class ResolvedIcon(val bitmap: Bitmap, val pixelArt: Boolean)

/**
 * Everything that decides an app's icon at one moment: per-app picks, the icon style
 * settings and which standard categories (messaging, maps, ...) each package handles.
 */
data class IconChoices(
    val overrides: Map<ComponentKey, IconChoice> = emptyMap(),
    val style: IconStyle = IconStyle.ITEMS,
    val autoSuggest: Boolean = true,
    val categoriesByPackage: Map<String, Set<String>> = emptyMap(),
    private val suggest: (packageName: String, categories: Set<String>) -> List<IconId> = { _, _ -> emptyList() }
) {
    fun suggestions(component: ComponentKey): List<IconId> =
        suggest(component.packageName, categoriesByPackage[component.packageName].orEmpty())

    fun resolve(component: ComponentKey): IconChoice =
        IconRules.resolve(overrides[component], suggestions(component).firstOrNull(), style, autoSuggest)
}

/**
 * Turns apps into the icons the launcher draws: item icons (catalog), the app's own icon,
 * or the retro-ized app icon (ADR 0011). Shared by the inventory, tabs and icon picker.
 */
@Singleton
class ThemedIcons @Inject constructor(
    private val icons: IconRepository,
    private val appIcons: AppIconLoader,
    private val overrides: IconOverridesRepository,
    private val apps: AppsRepository,
    settings: SettingsRepository,
    @ApplicationScope scope: CoroutineScope
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    private val categories = apps.apps
        .map { list -> list.map { it.component.packageName }.toSet() }
        .distinctUntilChanged()
        .mapLatest { packages ->
            val byCategory = apps.packagesByCategory(icons.suggestionCategories)
            packages.associateWith { pkg -> byCategory.filterValues { pkg in it }.keys }
        }

    /** The current icon rules; changes whenever a pick, a setting or the installed apps change. */
    val choices: StateFlow<IconChoices> = combine(overrides.overrides, settings.settings, categories) { o, s, c ->
        IconChoices(o, s.iconStyle, s.autoSuggestIcons, c, icons::suggestions)
    }.stateIn(scope, SharingStarted.Eagerly, IconChoices(suggest = icons::suggestions))

    /** Loads [choice] for [component]. An item id missing from the catalog falls back to the app icon. */
    suspend fun load(component: ComponentKey, choice: IconChoice, sizePx: Int): ResolvedIcon? = when (choice) {
        is IconChoice.Item -> icons.bitmap(choice.id)?.let { ResolvedIcon(it, pixelArt = true) }
            ?: load(component, IconChoice.AppIcon, sizePx)
        IconChoice.AppIcon -> appIcons.load(component, sizePx)?.let { ResolvedIcon(it, pixelArt = false) }
        IconChoice.Retro -> appIcons.load(component, RETRO_SOURCE_PX)?.let { source ->
            icons.retroize(component.cacheKey(), source)?.let { ResolvedIcon(it, pixelArt = true) }
        } ?: load(component, IconChoice.AppIcon, sizePx)
    }

    suspend fun setChoice(component: ComponentKey, choice: IconChoice?) = overrides.set(component, choice)

    private fun ComponentKey.cacheKey() = "$packageName/$className/${user.serial}"

    private companion object {
        const val RETRO_SOURCE_PX = 96
    }
}
