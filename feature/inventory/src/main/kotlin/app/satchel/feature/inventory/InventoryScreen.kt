package app.satchel.feature.inventory

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Rect
import android.view.View
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.HomeItem
import app.satchel.core.model.SlotPos
import app.satchel.feature.inventory.widget.LongPressWidgetHostView
import app.satchel.feature.inventory.widget.WidgetCatalog
import app.satchel.feature.inventory.widget.WidgetChoice
import app.satchel.feature.inventory.widget.WidgetHost
import kotlinx.coroutines.delay

/**
 * The Inventory panel, wired to its ViewModel and the widget host. [resetSignal] changes
 * when the user presses Home, which returns to page 1 and closes menus.
 */
// The ViewModel only reaches plain classes and helpers here, never another composable.
@Suppress("ViewModelForwarding")
@Composable
fun InventoryScreen(
    resetSignal: Int,
    onChangeIcon: (ComponentKey) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InventoryViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var message by remember { mutableStateOf<String?>(null) }

    WidgetHostLifecycle(viewModel.widgets)
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { res ->
            message = context.getString(res)
            delay(MESSAGE_MS)
            message = null
        }
    }

    val bindLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) continueWidget(context, viewModel) else viewModel.cancelWidget()
    }
    val currentOnChangeIcon by rememberUpdatedState(onChangeIcon)
    val actions = remember(viewModel, bindLauncher) {
        ViewModelActions(context, viewModel, bindLauncher) { currentOnChangeIcon(it) }
    }
    val host = viewModel.widgets
    val renderer = remember(host) {
        object : WidgetRenderer {
            @Composable
            override fun Render(item: HomeItem.Widget, onLongPress: () -> Unit) = HostedWidget(host, item, onLongPress)
        }
    }

    InventoryContent(
        state = state,
        resetSignal = resetSignal,
        actions = actions,
        loadIcon = viewModel::icon,
        loadWidgetChoices = { cellW, cellH ->
            WidgetCatalog.providers(context).map { WidgetCatalog.choice(context, it, cellW, cellH) }
        },
        widgets = renderer,
        modifier = modifier,
        message = message
    )
}

/** The widget host only receives updates while the launcher is started. */
@Composable
private fun WidgetHostLifecycle(widgets: WidgetHost) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, widgets) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> widgets.startListening()
                Lifecycle.Event.ON_STOP -> widgets.stopListening()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}

@Composable
private fun HostedWidget(widgets: WidgetHost, item: HomeItem.Widget, onLongPress: () -> Unit) {
    val density = LocalDensity.current
    AndroidView(
        factory = { ctx -> widgets.createView(ctx, item.appWidgetId) ?: View(ctx) },
        update = { view ->
            (view as? LongPressWidgetHostView)?.onLongPress = onLongPress
            if (view.width > 0) {
                with(density) {
                    widgets.updateSize(
                        item.appWidgetId,
                        view.width.toDp().value.toInt(),
                        view.height.toDp().value.toInt()
                    )
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

/** After binding: run the provider's configure activity if it has one, else place the widget. */
private fun continueWidget(context: Context, viewModel: InventoryViewModel) {
    val pending = viewModel.pending ?: return
    val activity = context.findActivity()
    when {
        !WidgetCatalog.needsConfigure(pending.info) -> viewModel.finishWidget()
        activity == null || !viewModel.widgets.startConfigure(activity, pending.appWidgetId) -> viewModel.cancelWidget()
        else -> Unit // The result arrives through WidgetHost.configureResults.
    }
}

private class ViewModelActions(
    private val context: Context,
    private val viewModel: InventoryViewModel,
    private val bindLauncher: ManagedActivityResultLauncher<Intent, ActivityResult>,
    private val onChangeIcon: (ComponentKey) -> Unit
) : InventoryActions {
    override fun open(component: ComponentKey, bounds: Rect?) = viewModel.open(component, bounds)

    override fun move(from: SlotPos, to: SlotPos) {
        viewModel.move(from, to)
    }

    override fun remove(item: HomeItem) {
        viewModel.remove(item)
    }

    override fun examine(component: ComponentKey) = viewModel.examine(component)

    override fun changeIcon(component: ComponentKey) = onChangeIcon(component)

    override fun uninstall(component: ComponentKey) = viewModel.uninstall(component)

    override fun addApp(slot: SlotPos, component: ComponentKey) {
        viewModel.addApp(slot, component)
    }

    override fun addWidget(choice: WidgetChoice, slot: SlotPos) {
        val info = WidgetCatalog.find(context, choice.key) ?: return
        val pending = viewModel.startWidget(info, slot, choice.spanX, choice.spanY) ?: return
        if (viewModel.widgets.bindIfAllowed(pending.appWidgetId, info)) {
            continueWidget(context, viewModel)
        } else {
            bindLauncher.launch(
                Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pending.appWidgetId)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE, info.profile)
            )
        }
    }

    override fun addPage() {
        viewModel.addPage()
    }

    override fun removePage(page: Int) {
        viewModel.removePage(page)
    }

    override fun notify(message: Int) = viewModel.notify(message)
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private const val MESSAGE_MS = 3_000L
