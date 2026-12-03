package app.satchel.feature.gate

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.wallpaper.scene.GateSettings
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The lock-screen gate as the wallpaper draws it (same renderer), plus the Align Play Now
 * controls. Goldens live in `src/test/screenshots/`; record with the `record-screenshots` label.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class GateSetupScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val actions = GateSetupActions({ _, _ -> }, {}, {}, {}, {}, {}, {}, {}, {})

    private fun show(settings: GateSettings = GateSettings()) {
        composeRule.setContent {
            SatchelTheme {
                GateSetupContent(
                    state = GateSetupUiState(settings = settings, loaded = true),
                    animate = false,
                    liveActive = false,
                    actions = actions
                )
            }
        }
    }

    @Test
    fun alignControls() {
        show()
        composeRule.onRoot().captureRoboImage("src/test/screenshots/GateSetup_controls.png")
    }

    @Test
    fun gateOnly() {
        show()
        composeRule.onNodeWithText("Hide controls").performClick()
        composeRule.onRoot().captureRoboImage("src/test/screenshots/Gate_default.png")
    }

    @Test
    fun gateWithCustomTitleAndHigherSensor() {
        show(GateSettings(sensorY = 0.8f, presetId = "udfps_mid", title = "Welcome, Mason"))
        composeRule.onNodeWithText("Hide controls").performClick()
        composeRule.onRoot().captureRoboImage("src/test/screenshots/Gate_custom.png")
    }
}
