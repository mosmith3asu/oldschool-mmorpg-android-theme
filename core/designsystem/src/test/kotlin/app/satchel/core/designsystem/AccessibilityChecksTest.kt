package app.satchel.core.designsystem

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.tryPerformAccessibilityChecks
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * Runs Google's Accessibility Test Framework over the component catalogue: labels, touch
 * target sizes, traversal order (docs/research/a11y-audit.md A16). Contrast is checked by
 * `design/tools/check_assets.py` from the tokens, since Robolectric doesn't capture pixels here.
 */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class AccessibilityChecksTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun designSystemSamplePassesAccessibilityChecks() {
        composeRule.setContent { DesignSystemSample() }
        composeRule.enableAccessibilityChecks()
        composeRule.onRoot().tryPerformAccessibilityChecks()
    }
}
