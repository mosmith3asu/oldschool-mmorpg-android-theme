package app.satchel.benchmarks

import android.graphics.Point
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import java.util.regex.Pattern

/**
 * User journeys shared by the Baseline Profile generator and the Macrobenchmarks. They find
 * views by the same content descriptions TalkBack reads (DESIGN.md §6), so they need no test
 * tags and break only if the spoken labels change.
 */
internal const val TARGET_PACKAGE = "app.satchel.launcher"

internal const val UI_TIMEOUT_MS = 5_000L

/** A swipe step is about 5 ms, so this holds the finger still past the 400 ms long-press timeout. */
private const val LONG_PRESS_STEPS = 100

internal val INVENTORY_TAB = Pattern.compile("Inventory")
private val SPELLBOOK_TAB = Pattern.compile("Spellbook|Search apps")
private val OPTIONS_TAB = Pattern.compile("Options")
private val ITEM_ON_FIRST_PAGE = Pattern.compile("^(?!Missing app).+, slot \\d+ of 28, page 1$")
internal val EMPTY_ON_FIRST_PAGE = Pattern.compile("^Empty slot \\d+, page 1$")

/** Starts (or brings back) the launcher and waits for the tab bars. */
internal fun MacrobenchmarkScope.startLauncher() {
    startActivityAndWait()
    device.wait(Until.hasObject(By.desc(INVENTORY_TAB)), UI_TIMEOUT_MS)
}

internal fun MacrobenchmarkScope.showInventory() {
    device.findObject(By.desc(INVENTORY_TAB))?.click()
    device.wait(Until.hasObject(By.desc(EMPTY_ON_FIRST_PAGE)), UI_TIMEOUT_MS)
}

/** Long-presses the first item on page 1 and drags it onto an empty slot (move + drop). */
internal fun MacrobenchmarkScope.dragInventoryItem() {
    val item = device.findObject(By.desc(ITEM_ON_FIRST_PAGE)) ?: return
    val empty = device.findObject(By.desc(EMPTY_ON_FIRST_PAGE)) ?: return
    val from = item.visibleCenter
    val to = empty.visibleCenter
    val midway = Point((from.x + to.x) / 2, (from.y + to.y) / 2)
    device.swipe(arrayOf(from, from, midway, to), LONG_PRESS_STEPS)
    device.waitForIdle()
}

internal fun MacrobenchmarkScope.openSpellbook() {
    device.findObject(By.desc(SPELLBOOK_TAB))?.click()
    device.wait(Until.hasObject(By.scrollable(true)), UI_TIMEOUT_MS)
}

/** Flings the app list down and back up. */
internal fun MacrobenchmarkScope.scrollSpellbook() {
    val list = device.findObject(By.scrollable(true)) ?: return
    // Keep flings away from the screen edges so they aren't read as system back gestures.
    list.setGestureMargin(device.displayWidth / GESTURE_MARGIN_DIVISOR)
    list.fling(Direction.DOWN)
    device.waitForIdle()
    list.fling(Direction.UP)
    device.waitForIdle()
}

internal fun MacrobenchmarkScope.openOptions() {
    device.findObject(By.desc(OPTIONS_TAB))?.click()
    device.waitForIdle()
}

private const val GESTURE_MARGIN_DIVISOR = 5
