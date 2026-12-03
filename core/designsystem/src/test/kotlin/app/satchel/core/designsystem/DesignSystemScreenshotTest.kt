package app.satchel.core.designsystem

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Component catalogue screenshots, one per frame style. Goldens live in `src/test/screenshots/`.
 * Record: add the `record-screenshots` label to the PR (CI records on Linux), verify: `verifyRoborazziDebug`.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class DesignSystemScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun designSystemSample() {
        composeRule.setContent { DesignSystemSample() }
        composeRule.onRoot().captureRoboImage("src/test/screenshots/DesignSystemSample.png")
    }

    @Test
    fun sandstone() {
        composeRule.setContent { DesignSystemSample(colors = SatchelThemes.Sandstone) }
        composeRule.onRoot().captureRoboImage("src/test/screenshots/DesignSystemSample_sandstone.png")
    }

    @Test
    fun slate() {
        composeRule.setContent { DesignSystemSample(colors = SatchelThemes.Slate) }
        composeRule.onRoot().captureRoboImage("src/test/screenshots/DesignSystemSample_slate.png")
    }
}
