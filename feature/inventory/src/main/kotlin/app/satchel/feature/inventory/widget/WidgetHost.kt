package app.satchel.feature.inventory.widget

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.os.Bundle
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

/**
 * The launcher's single [AppWidgetHost]. It creates [LongPressWidgetHostView]s, so a widget
 * can open the inventory menu even though it handles its own touches.
 */
@Singleton
class WidgetHost @Inject constructor(@param:ApplicationContext private val context: Context) {
    private val manager: AppWidgetManager = AppWidgetManager.getInstance(context)
    private val host = object : AppWidgetHost(context, HOST_ID) {
        override fun onCreateView(context: Context, appWidgetId: Int, appWidget: AppWidgetProviderInfo?) =
            LongPressWidgetHostView(context)
    }
    private val configured = MutableSharedFlow<Boolean>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    /**
     * Results of widget configure activities: true when the user finished configuring.
     * The configure activity can only report back through `Activity.onActivityResult`, so the
     * host activity forwards results with [onActivityResult].
     */
    val configureResults: SharedFlow<Boolean> = configured

    fun onActivityResult(requestCode: Int, resultCode: Int) {
        if (requestCode == CONFIGURE_REQUEST) configured.tryEmit(resultCode == Activity.RESULT_OK)
    }

    fun label(appWidgetId: Int): String? = manager.getAppWidgetInfo(appWidgetId)?.loadLabel(context.packageManager)

    fun allocate(): Int = host.allocateAppWidgetId()

    fun delete(appWidgetId: Int) = host.deleteAppWidgetId(appWidgetId)

    /** Binds without a prompt if the user already allowed this launcher to add widgets. */
    fun bindIfAllowed(appWidgetId: Int, info: AppWidgetProviderInfo): Boolean =
        runCatching { manager.bindAppWidgetIdIfAllowed(appWidgetId, info.profile, info.provider, null) }
            .getOrDefault(false)

    /** Starts the provider's configure activity; the result comes back through [onActivityResult]. */
    fun startConfigure(activity: Activity, appWidgetId: Int): Boolean = runCatching {
        host.startAppWidgetConfigureActivityForResult(activity, appWidgetId, 0, CONFIGURE_REQUEST, null)
    }.isSuccess

    fun createView(context: Context, appWidgetId: Int): LongPressWidgetHostView? {
        val info = manager.getAppWidgetInfo(appWidgetId) ?: return null
        return host.createView(context, appWidgetId, info) as? LongPressWidgetHostView
    }

    /** Tells the widget how big its cells are, in dp, so it can pick a layout. */
    fun updateSize(appWidgetId: Int, widthDp: Int, heightDp: Int) {
        val options = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, widthDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, widthDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, heightDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, heightDp)
        }
        runCatching { manager.updateAppWidgetOptions(appWidgetId, options) }
    }

    fun startListening() {
        runCatching { host.startListening() }
    }

    fun stopListening() {
        runCatching { host.stopListening() }
    }

    companion object {
        private const val HOST_ID = 0x5A7C

        /** Request code for widget configure activities; forward results with this code. */
        const val CONFIGURE_REQUEST = 0x5A7D
    }
}
