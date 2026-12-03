package app.satchel.feature.iconpicker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import app.satchel.core.model.IconChoice
import app.satchel.core.model.IconId
import app.satchel.core.model.LauncherApp
import app.satchel.core.model.UserKey
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class IconPickerScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    /** A flat 32 px square with a dark outline, standing in for item art. */
    private fun fakeItem(color: Long): ImageBitmap {
        val bitmap = ImageBitmap(32, 32)
        val canvas = Canvas(bitmap)
        canvas.drawRect(0f, 0f, 32f, 32f, Paint().apply { this.color = Color(0xFF120D09) })
        canvas.drawRect(2f, 2f, 30f, 30f, Paint().apply { this.color = Color(color) })
        return bitmap
    }

    private fun option(id: String, color: Long) = IconOption(IconId(id), id.replace('_', ' '), fakeItem(color))

    private val letter = option("sealed_letter", 0xFFF2E6C9)

    private val state = IconPickerUiState(
        app = LauncherApp(ComponentKey("com.example.chat", "Main", UserKey(0)), "Messages"),
        selected = IconChoice.Item(letter.id),
        automatic = IconChoice.Item(letter.id),
        preview = SlotIcon(letter.image, pixelArt = true),
        suggested = listOf(letter),
        groups = listOf(
            IconGroup("scrolls", listOf(letter, option("treasure_map", 0xFFD9A520))),
            IconGroup("potions", listOf(option("potion_red", 0xFFC8352C), option("potion_blue", 0xFF3A7CD0)))
        )
    )

    @Test
    fun pickerWithSuggestion() {
        composeRule.setContent {
            SatchelTheme(pixelScale = 4) {
                Box(Modifier.fillMaxSize().background(SatchelTheme.colors.inventoryBg)) {
                    IconPickerContent(state = state, onSelect = {}, onApply = {}, onCancel = {})
                }
            }
        }
        composeRule.onRoot().captureRoboImage("src/test/screenshots/IconPicker.png")
    }
}
