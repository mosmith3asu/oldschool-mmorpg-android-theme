package app.satchel.benchmarks

import android.content.Intent
import android.view.KeyEvent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.util.regex.Pattern
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Accessibility smoke run on the release build in the emulator (docs/research/a11y-audit.md).
 * TalkBack and Switch Access aren't on AOSP emulator images, so this checks what they rely
 * on instead: what the accessibility tree exposes, and that a keyboard (the same focus path
 * Switch Access uses) can reach the tabs and slots. The full passes still need a phone.
 */
@RunWith(AndroidJUnit4::class)
class AccessibilitySmokeTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(instrumentation)

    @Before
    fun startLauncher() {
        // Skip while the Baseline Profile is generated, which runs this module's tests too.
        val rules = InstrumentationRegistry.getArguments().getString(ENABLED_RULES).orEmpty()
        assumeFalse(rules.contains("baselineprofile", ignoreCase = true))
        val context = instrumentation.context
        val intent = checkNotNull(context.packageManager.getLaunchIntentForPackage(TARGET_PACKAGE))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        context.startActivity(intent)
        assertTrue(device.wait(Until.hasObject(By.desc(INVENTORY_TAB)), UI_TIMEOUT_MS))
    }

    @Test
    fun everySlotOnPageOneHasASpokenLabel() {
        device.wait(Until.hasObject(By.desc(EMPTY_ON_FIRST_PAGE)), UI_TIMEOUT_MS)
        val labelled = device.findObjects(By.desc(ANY_SLOT_ON_FIRST_PAGE)).size
        assertEquals("labelled slots on page 1", SLOTS, labelled)
    }

    @Test
    fun keyboardFocusReachesTabsAndSlots() {
        val seen = mutableSetOf<String>()
        repeat(MAX_PRESSES) {
            device.pressKeyCode(KeyEvent.KEYCODE_TAB)
            device.waitForIdle()
            // The Compose host view is focused too and has no label, so look at every focused node.
            device.findObjects(By.focused(true)).mapNotNullTo(seen) { it.contentDescription }
        }
        val (slots, others) = seen.partition { SLOT.matcher(it).find() }
        assertTrue("focus reached a slot: $seen", slots.isNotEmpty())
        assertTrue("focus reached a tab: $seen", others.isNotEmpty())
    }

    private companion object {
        const val ENABLED_RULES = "androidx.benchmark.enabledRules"
        const val SLOTS = 28
        const val MAX_PRESSES = 50
        val ANY_SLOT_ON_FIRST_PAGE: Pattern = Pattern.compile("^(.+, slot \\d+ of 28|Empty slot \\d+), page 1$")
        val SLOT: Pattern = Pattern.compile("slot \\d+")
    }
}
