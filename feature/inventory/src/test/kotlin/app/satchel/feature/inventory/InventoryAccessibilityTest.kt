package app.satchel.feature.inventory

import android.graphics.Rect
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.tryPerformAccessibilityChecks
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.model.ComponentKey
import app.satchel.core.model.HomeItem
import app.satchel.core.model.LauncherApp
import app.satchel.core.model.SlotPos
import app.satchel.core.model.UserKey
import app.satchel.feature.inventory.widget.WidgetChoice
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** TalkBack and Switch Access contract for inventory slots (DESIGN.md §6, docs/research/a11y-audit.md). */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class InventoryAccessibilityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val phone = ComponentKey("pkg.phone", "Main", UserKey(0))
    private val calls = mutableListOf<String>()

    private val state = InventoryUiState(
        loaded = true,
        items = listOf(
            InventoryItemUi(HomeItem.App(SlotPos(0, 0), phone), app = LauncherApp(phone, "Phone"))
        )
    )

    private val recordingActions = object : InventoryActions {
        override fun open(component: ComponentKey, bounds: Rect?) {
            calls += "open ${component.packageName}"
        }

        override fun move(from: SlotPos, to: SlotPos) {
            calls += "move ${from.index}->${to.index}"
        }

        override fun remove(item: HomeItem) {
            calls += "remove ${item.pos.index}"
        }

        override fun examine(component: ComponentKey) = Unit

        override fun changeIcon(component: ComponentKey) {
            calls += "changeIcon ${component.packageName}"
        }

        override fun uninstall(component: ComponentKey) = Unit

        override fun addApp(slot: SlotPos, component: ComponentKey) = Unit

        override fun addWidget(choice: WidgetChoice, slot: SlotPos) = Unit

        override fun addPage() = Unit

        override fun removePage(page: Int) = Unit

        override fun notify(message: Int) = Unit
    }

    private val emptyWidgets = object : WidgetRenderer {
        @Composable
        override fun Render(item: HomeItem.Widget, onLongPress: () -> Unit) {
            Box(Modifier.fillMaxSize())
        }
    }

    private fun show() {
        composeRule.setContent {
            SatchelTheme(pixelScale = 4) {
                InventoryContent(
                    state = state,
                    resetSignal = 0,
                    actions = recordingActions,
                    loadIcon = { _, _, _ -> null },
                    loadWidgetChoices = { _, _ -> emptyList() },
                    widgets = emptyWidgets
                )
            }
        }
    }

    private fun SemanticsNodeInteraction.performCustomAction(label: String) {
        val action = fetchSemanticsNode().config[SemanticsActions.CustomActions].first { it.label == label }
        composeRule.runOnIdle { action.action() }
    }

    @Test
    fun slotsAnnounceNameSlotAndPage() {
        show()
        composeRule.onNodeWithContentDescription("Phone, slot 1 of 28, page 1").assertExists()
        composeRule.onNodeWithContentDescription("Empty slot 2, page 1").assertExists()
    }

    @Test
    fun appSlotOffersEveryGestureAsAnAction() {
        show()
        val slot = composeRule.onNodeWithContentDescription("Phone, slot 1 of 28, page 1")
        val labels = slot.fetchSemanticsNode().config[SemanticsActions.CustomActions].map { it.label }
        assertThat(labels).containsExactly("Open menu", "Move", "Change icon", "Remove").inOrder()

        slot.performCustomAction("Change icon")
        slot.performCustomAction("Remove")
        slot.performSemanticsAction(SemanticsActions.OnClick)
        assertThat(calls).containsExactly("changeIcon pkg.phone", "remove 0", "open pkg.phone").inOrder()
    }

    @Test
    fun moveActionThenTappingASlotMovesTheItem() {
        show()
        composeRule.onNodeWithContentDescription("Phone, slot 1 of 28, page 1")
            .performCustomAction("Move")
        composeRule.onNodeWithContentDescription("Empty slot 6, page 1")
            .performSemanticsAction(SemanticsActions.OnClick)
        assertThat(calls).containsExactly("move 0->5")
    }

    @Test
    fun slotsTakeKeyboardAndSwitchFocus() {
        show()
        composeRule.onNodeWithContentDescription("Phone, slot 1 of 28, page 1")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Focused))
        composeRule.onNodeWithContentDescription("Empty slot 2, page 1")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Focused))
    }

    /** Google's Accessibility Test Framework: labels, touch targets, traversal order (audit A16). */
    @Test
    fun inventoryPassesAccessibilityChecks() {
        show()
        composeRule.enableAccessibilityChecks()
        composeRule.onRoot().tryPerformAccessibilityChecks()
    }
}
