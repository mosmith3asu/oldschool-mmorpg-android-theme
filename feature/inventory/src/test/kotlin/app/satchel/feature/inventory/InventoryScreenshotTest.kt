package app.satchel.feature.inventory

import android.graphics.Rect
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.designsystem.SlotIcon
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.HomeItem
import app.satchel.core.model.LauncherApp
import app.satchel.core.model.SlotPos
import app.satchel.core.model.UserKey
import app.satchel.feature.inventory.widget.WidgetChoice
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class InventoryScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val palette = listOf(0xFFC8352C, 0xFF3A7CD0, 0xFF3E9440, 0xFFD9A520, 0xFF52288A, 0xFFFF7A1A)

    private fun app(index: Int, label: String, work: Boolean = false, paused: Boolean = false): InventoryItemUi {
        val component = ComponentKey("pkg.$index", "Main", UserKey(if (work) 10 else 0))
        return InventoryItemUi(
            item = HomeItem.App(SlotPos(0, index), component),
            app = LauncherApp(component, label, isWorkProfile = work, isPaused = paused)
        )
    }

    private val state = InventoryUiState(
        loaded = true,
        pageCount = 2,
        items = listOf(
            app(0, "Phone"),
            app(1, "Messages"),
            app(2, "Camera"),
            app(5, "Browser"),
            app(6, "Mail", work = true),
            app(7, "Maps", paused = true),
            InventoryItemUi(
                HomeItem.Widget(SlotPos(0, 12), appWidgetId = 1, spanX = 4, spanY = 2),
                widgetLabel = "Clock"
            )
        ),
        showLabels = true
    )

    /** A flat square per app so the golden doesn't depend on installed icons. */
    private fun fakeIcon(component: ComponentKey, size: Int): SlotIcon {
        val bitmap = ImageBitmap(size, size)
        val color = Color(palette[component.packageName.removePrefix("pkg.").toInt() % palette.size])
        Canvas(bitmap).drawRect(0f, 0f, size.toFloat(), size.toFloat(), Paint().apply { this.color = color })
        return SlotIcon(bitmap, pixelArt = false)
    }

    private val noActions = object : InventoryActions {
        override fun open(component: ComponentKey, bounds: Rect?) = Unit

        override fun move(from: SlotPos, to: SlotPos) = Unit

        override fun remove(item: HomeItem) = Unit

        override fun examine(component: ComponentKey) = Unit

        override fun changeIcon(component: ComponentKey) = Unit

        override fun uninstall(component: ComponentKey) = Unit

        override fun addApp(slot: SlotPos, component: ComponentKey) = Unit

        override fun addWidget(choice: WidgetChoice, slot: SlotPos) = Unit

        override fun addPage() = Unit

        override fun removePage(page: Int) = Unit

        override fun notify(message: Int) = Unit
    }

    private val placeholderWidgets = object : WidgetRenderer {
        @Composable
        override fun Render(item: HomeItem.Widget, onLongPress: () -> Unit) {
            Box(Modifier.fillMaxSize().background(SatchelTheme.colors.inventorySlot))
        }
    }

    @Test
    fun inventoryWithAppsAndWidget() {
        composeRule.setContent {
            SatchelTheme(pixelScale = 4) {
                Box(Modifier.fillMaxSize().background(SatchelTheme.colors.inventoryBg)) {
                    InventoryContent(
                        state = state,
                        resetSignal = 0,
                        actions = noActions,
                        loadIcon = { component, _, size -> fakeIcon(component, size) },
                        loadWidgetChoices = { _, _ -> emptyList() },
                        widgets = placeholderWidgets
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage("src/test/screenshots/Inventory.png")
    }
}
