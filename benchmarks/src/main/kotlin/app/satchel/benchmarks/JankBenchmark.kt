package app.satchel.benchmarks

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Frame timing for the interactions people repeat all day. Target: no janky frames while
 * dragging an item (docs/PLAN.md Phase 5); the scroll and panel-switch numbers are tracked
 * for trends.
 */
@RunWith(AndroidJUnit4::class)
class JankBenchmark {
    @get:Rule
    val rule = MacrobenchmarkRule()

    @Test
    fun inventoryDrag() = frames(setup = { showInventory() }) { dragInventoryItem() }

    /**
     * Opens the app list and flings it. Opening is measured too: an emulator has too few
     * apps to scroll, and a run with no frames fails instead of reporting zero jank.
     */
    @Test
    fun spellbookScroll() = frames(setup = { showInventory() }) {
        openSpellbook()
        scrollSpellbook()
    }

    @Test
    fun panelSwitch() = frames(setup = { showInventory() }) {
        openSpellbook()
        openOptions()
        showInventory()
    }

    private fun frames(setup: MacrobenchmarkScope.() -> Unit, measure: MacrobenchmarkScope.() -> Unit) =
        rule.measureRepeated(
            packageName = TARGET_PACKAGE,
            metrics = listOf(FrameTimingMetric()),
            compilationMode = CompilationMode.Partial(BaselineProfileMode.UseIfAvailable),
            startupMode = StartupMode.WARM,
            iterations = ITERATIONS,
            setupBlock = {
                pressHome()
                startLauncher()
                setup()
            },
            measureBlock = measure
        )

    private companion object {
        const val ITERATIONS = 5
    }
}
