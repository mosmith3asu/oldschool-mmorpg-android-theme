import app.satchel.buildlogic.lib
import app.satchel.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

/**
 * A `:feature:*` module: Android library + Compose + Hilt ViewModels + the design system
 * and model. Features must not depend on each other (ADR 0004); `:app` wires them together.
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        apply(plugin = "satchel.android.library")
        apply(plugin = "satchel.android.compose")
        apply(plugin = "satchel.android.hilt")
        dependencies {
            add("implementation", project(":core:designsystem"))
            add("implementation", project(":core:model"))
            add("implementation", libs.lib("androidx-lifecycle-runtime-compose"))
            add("implementation", libs.lib("androidx-lifecycle-viewmodel-compose"))
            add("implementation", libs.lib("androidx-hilt-navigation-compose"))
            add("testImplementation", project(":core:testing"))
        }
        // Guard ADR 0004: a feature may not depend on another feature.
        afterEvaluate {
            configurations.forEach { configuration ->
                configuration.dependencies.withType(org.gradle.api.artifacts.ProjectDependency::class.java)
                    .forEach { dependency ->
                        check(dependency.path == path || !dependency.path.startsWith(":feature:")) {
                            "$path must not depend on ${dependency.path} (features are independent, ADR 0004)"
                        }
                    }
            }
        }
    }
}
