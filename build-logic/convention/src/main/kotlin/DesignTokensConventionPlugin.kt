import app.satchel.buildlogic.tokens.GenerateDesignTokensTask
import com.android.build.api.variant.LibraryAndroidComponentsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.register

/**
 * Generates `DesignTokens.kt` (colours, frame styles, spacing, type, motion) from the
 * design tokens in `design/tokens/` and adds it to every variant's sources, so design
 * and code share one source of truth (ADR 0008).
 */
class DesignTokensConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        val tokensDir = rootProject.layout.projectDirectory.dir("design/tokens")
        val task = tasks.register<GenerateDesignTokensTask>("generateDesignTokens") {
            baseFile.set(tokensDir.file("base.json"))
            themeFiles.from(fileTree(tokensDir) { include("theme.*.json") })
        }
        extensions.getByType<LibraryAndroidComponentsExtension>().onVariants { variant ->
            variant.sources.java?.addGeneratedSourceDirectory(task, GenerateDesignTokensTask::outputDir)
        }
    }
}
