package app.satchel.feature.inventory.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.pm.LauncherApps
import android.os.Build
import app.satchel.core.model.Inventory
import kotlin.math.ceil

/** A widget provider the user can pick, with its default size in cells. */
data class WidgetChoice(val key: String, val label: String, val appLabel: String, val spanX: Int, val spanY: Int)

/** Lists widget providers and works out how many cells each one needs. */
internal object WidgetCatalog {
    /** Providers from every profile (main and work), sorted by label. */
    fun providers(context: Context): List<AppWidgetProviderInfo> {
        val manager = AppWidgetManager.getInstance(context)
        return context.getSystemService(LauncherApps::class.java).profiles
            .flatMap { runCatching { manager.getInstalledProvidersForProfile(it) }.getOrDefault(emptyList()) }
            .sortedBy { it.loadLabel(context.packageManager).lowercase() }
    }

    fun find(context: Context, key: String): AppWidgetProviderInfo? = providers(context).firstOrNull { key(it) == key }

    fun key(info: AppWidgetProviderInfo): String = "${info.provider.flattenToString()}#${info.profile.hashCode()}"

    /** Whether the provider needs its configure activity before the widget is placed. */
    fun needsConfigure(info: AppWidgetProviderInfo): Boolean {
        val optional = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            (info.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_CONFIGURATION_OPTIONAL) != 0 &&
            (info.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_RECONFIGURABLE) != 0
        return info.configure != null && !optional
    }

    /** Default span: the provider's target cells on Android 12+, else enough cells for its minimum size. */
    fun choice(context: Context, info: AppWidgetProviderInfo, cellWidthPx: Int, cellHeightPx: Int): WidgetChoice {
        val pm = context.packageManager
        val fromTarget = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            info.targetCellWidth > 0 &&
            info.targetCellHeight > 0
        val spanX = if (fromTarget) info.targetCellWidth else cells(info.minWidth, cellWidthPx)
        val spanY = if (fromTarget) info.targetCellHeight else cells(info.minHeight, cellHeightPx)
        val appLabel = runCatching {
            pm.getApplicationLabel(pm.getApplicationInfo(info.provider.packageName, 0)).toString()
        }.getOrDefault(info.provider.packageName)
        return WidgetChoice(
            key = key(info),
            label = info.loadLabel(pm),
            appLabel = appLabel,
            spanX = spanX.coerceIn(1, Inventory.COLUMNS),
            spanY = spanY.coerceIn(1, Inventory.ROWS)
        )
    }

    private fun cells(sizePx: Int, cellPx: Int) = ceil(sizePx / cellPx.coerceAtLeast(1).toFloat()).toInt()
}
