package app.satchel.feature.inventory

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.satchel.core.designsystem.BodyText
import app.satchel.core.designsystem.SatchelDimens
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.designsystem.SlotIcon
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.HomeItem
import app.satchel.core.model.IconChoice
import app.satchel.core.model.Inventory
import app.satchel.feature.inventory.widget.WidgetChoice
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/**
 * The inventory panel: a pager of 4x7 pages with one gesture detector on top for tap,
 * long-press menu and long-press-drag (move / swap / drop-to-remove / edge page flip).
 */
@Composable
fun InventoryContent(
    state: InventoryUiState,
    resetSignal: Int,
    actions: InventoryActions,
    loadIcon: suspend (ComponentKey, IconChoice, Int) -> SlotIcon?,
    loadWidgetChoices: (cellWidthPx: Int, cellHeightPx: Int) -> List<WidgetChoice>,
    widgets: WidgetRenderer,
    modifier: Modifier = Modifier,
    message: String? = null
) {
    val pager = rememberPagerState { state.pageCount }
    val systemHaptics = LocalHapticFeedback.current
    val haptics = if (state.haptics) systemHaptics else NoHaptics
    val controller = remember(pager, haptics) { InventoryController(pager, haptics, actions) }
    controller.actions = actions
    controller.state = state

    // Home press (and first load) returns to the default page.
    LaunchedEffect(resetSignal, state.loaded) {
        controller.reset()
        if (state.loaded && pager.pageCount > 0) {
            pager.animateScrollToPage(state.defaultPage.coerceIn(0, pager.pageCount - 1))
        }
    }
    BackHandler(enabled = controller.overlay != null || controller.moving != null) { controller.dismiss() }
    EdgePageFlip(controller)

    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            InventoryGrid(
                controller = controller,
                loadIcon = loadIcon,
                widgets = widgets,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
            BottomStrip(
                dragging = controller.drag != null,
                page = pager.currentPage,
                pageCount = state.pageCount,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(SatchelDimens.TouchMin)
            )
        }
        controller.moving?.let {
            MessageBanner(stringResource(R.string.move_banner, it.label), Modifier.align(Alignment.TopCenter))
        }
        message?.let { MessageBanner(it, Modifier.align(Alignment.BottomCenter)) }
        InventoryOverlays(controller, loadIcon, loadWidgetChoices)
    }
}

/** Holding a dragged item at the left or right edge flips pages. */
@Composable
private fun EdgePageFlip(controller: InventoryController) {
    val margin = with(LocalDensity.current) { EdgeDp.toPx() }
    val edge = controller.dragEdge(margin)
    LaunchedEffect(edge, controller) {
        while (edge != 0) {
            delay(EDGE_FLIP_MS)
            val pager = controller.pager
            val target = (pager.currentPage + edge).coerceIn(0, (pager.pageCount - 1).coerceAtLeast(0))
            if (target != pager.currentPage) pager.animateScrollToPage(target)
        }
    }
}

@Composable
private fun InventoryGrid(
    controller: InventoryController,
    loadIcon: suspend (ComponentKey, IconChoice, Int) -> SlotIcon?,
    widgets: WidgetRenderer,
    modifier: Modifier = Modifier
) {
    val state = controller.state
    BoxWithConstraints(
        modifier
            .onSizeChanged { controller.gridSize = it }
            .inventoryGestures(controller, controller)
    ) {
        val cell = CellSize(maxWidth / Inventory.COLUMNS, maxHeight / Inventory.ROWS)
        HorizontalPager(
            state = controller.pager,
            userScrollEnabled = controller.drag == null,
            modifier = Modifier.fillMaxSize(),
            key = { it }
        ) { page ->
            InventoryPage(
                page = page,
                items = state.items.filter { it.item.pos.page == page },
                cell = cell,
                showLabels = state.showLabels,
                hidden = controller.drag?.item?.item ?: controller.moving?.item,
                highlight = controller.dropTarget,
                a11y = controller.a11y,
                loadIcon = loadIcon,
                widgets = widgets,
                onWidgetLongPress = { widget -> controller.openMenu(widget.pos, controller.slotCenter(widget.pos)) }
            )
        }
        controller.drag?.let { drag ->
            val app = drag.item.item as? HomeItem.App
            if (app != null) {
                Box(
                    Modifier
                        .offset {
                            IntOffset(
                                (drag.position.x - cell.width.toPx() / 2).roundToInt(),
                                (drag.position.y - cell.height.toPx() / 2).roundToInt()
                            )
                        }
                        .size(cell.width, cell.height),
                    contentAlignment = Alignment.Center
                ) {
                    AppItem(drag.item, app.component, cell, showLabels = false, loadIcon = loadIcon)
                }
            }
        }
    }
}

/** Page dots, or the "drop to remove" strip while dragging. */
@Composable
private fun BottomStrip(dragging: Boolean, page: Int, pageCount: Int, modifier: Modifier = Modifier) {
    val colors = SatchelTheme.colors
    if (dragging) {
        Box(modifier.background(colors.accentDanger), contentAlignment = Alignment.Center) {
            BodyText(stringResource(R.string.drop_to_remove))
        }
    } else {
        val description = stringResource(R.string.page_indicator, page + 1, pageCount)
        Row(
            modifier = modifier.semantics { contentDescription = description },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (pageCount > 1) {
                repeat(pageCount) { index ->
                    Box(
                        Modifier
                            .padding(horizontal = SatchelDimens.Space1)
                            .size(Dot)
                            .background(if (index == page) colors.textGold else colors.frameShadow)
                    )
                }
            }
        }
    }
}

/** Used when the Haptics setting is off. */
private object NoHaptics : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

private val EdgeDp = 24.dp
private const val EDGE_FLIP_MS = 600L
private val Dot = 8.dp
