package app.satchel.core.designsystem

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Touch targets and roles of the shared components (DESIGN.md §6). */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w320dp-h640dp-mdpi")
class AccessibilityTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun smallTabPlatesKeepA48dpTarget() {
        // Scale 1 draws a 36 dp plate on an mdpi phone; the target must still be 48 dp.
        composeRule.setContent {
            SatchelTheme(pixelScale = 1) {
                TabButton(icon = null, label = "Spellbook", selected = true, onClick = {})
            }
        }
        composeRule.onNodeWithContentDescription("Spellbook")
            .assertWidthIsAtLeast(SatchelDimens.TouchMin)
            .assertHeightIsAtLeast(SatchelDimens.TouchMin)
            .assertIsSelected()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
    }

    @Test
    fun stoneButtonIsAButtonWithA48dpTarget() {
        composeRule.setContent {
            SatchelTheme { StoneButton(text = "Ok", onClick = {}) }
        }
        composeRule.onNodeWithText("Ok", useUnmergedTree = false)
            .assertHeightIsAtLeast(SatchelDimens.TouchMin)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
    }

    @Test
    fun menuEntriesAreButtons() {
        composeRule.setContent {
            SatchelTheme { ItemMenu(title = "Camera", entries = listOf(MenuEntry("Open") {})) }
        }
        composeRule.onNodeWithText("Open")
            .assertHeightIsAtLeast(SatchelDimens.TouchMin)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
    }
}
