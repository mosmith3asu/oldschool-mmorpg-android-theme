package app.satchel.benchmarks

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Time to first frame of the launcher. Target: warm start under 500 ms on a mid-range phone
 * (docs/PLAN.md Phase 5). Comparing `None` with `BaselineProfile` shows what the profile buys.
 */
@RunWith(AndroidJUnit4::class)
class StartupBenchmark {
    @get:Rule
    val rule = MacrobenchmarkRule()

    @Test
    fun coldNoCompilation() = startup(StartupMode.COLD, CompilationMode.None())

    @Test
    fun coldBaselineProfile() = startup(StartupMode.COLD, baselineProfile())

    @Test
    fun warmBaselineProfile() = startup(StartupMode.WARM, baselineProfile())

    private fun baselineProfile() = CompilationMode.Partial(BaselineProfileMode.UseIfAvailable)

    private fun startup(mode: StartupMode, compilation: CompilationMode) = rule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(StartupTimingMetric()),
        compilationMode = compilation,
        startupMode = mode,
        iterations = ITERATIONS,
        setupBlock = { pressHome() }
    ) {
        startLauncher()
    }

    private companion object {
        const val ITERATIONS = 10
    }
}
