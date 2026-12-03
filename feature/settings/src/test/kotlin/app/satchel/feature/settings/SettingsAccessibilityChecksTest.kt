package app.satchel.feature.settings

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.tryPerformAccessibilityChecks
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.model.LauncherSettings
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Accessibility Test Framework checks on the Options screen (docs/research/a11y-audit.md A16). */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class SettingsAccessibilityChecksTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun optionsPassAccessibilityChecks() {
        composeRule.setContent {
            SatchelTheme {
                SettingsContent(
                    settings = LauncherSettings(),
                    system = SystemActions(
                        isDefaultHome = false,
                        versionName = "1.0",
                        onSetHome = {},
                        onSetWallpaper = {}
                    ),
                    actions = SettingsActions.None
                )
            }
        }
        composeRule.enableAccessibilityChecks()
        composeRule.onRoot().tryPerformAccessibilityChecks()
    }
}
