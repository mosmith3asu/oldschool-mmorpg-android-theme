package app.satchel.benchmarks

import android.content.Intent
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
 * on instead: that the accessibility tree exposes a spoken label for every slot. Keyboard
 * focus is checked on a phone (audit A17). The full passes still need a phone.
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

    private companion object {
        const val ENABLED_RULES = "androidx.benchmark.enabledRules"
        const val SLOTS = 28
        val ANY_SLOT_ON_FIRST_PAGE: Pattern = Pattern.compile("^(.+, slot \\d+ of 28|Empty slot \\d+), page 1$")
    }
}
