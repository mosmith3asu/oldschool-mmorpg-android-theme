import app.satchel.buildlogic.configureKotlinAndroid
import app.satchel.buildlogic.libs
import app.satchel.buildlogic.version
import com.android.build.api.dsl.TestExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

/** A `com.android.test` module that instruments `:app` (Baseline Profile generator, Macrobenchmarks). */
class AndroidTestConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        apply(plugin = "com.android.test")
        apply(plugin = "org.jetbrains.kotlin.android")
        extensions.configure<TestExtension> {
            configureKotlinAndroid(this)
            defaultConfig.targetSdk = libs.version("targetSdk").toInt()
            targetProjectPath = ":app"
            // Macrobenchmarks drive the app from a separate process; they don't instrument it.
            experimentalProperties["android.experimental.self-instrumenting"] = true
        }
    }
}
