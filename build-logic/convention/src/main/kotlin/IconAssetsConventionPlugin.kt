import com.android.build.api.variant.LibraryAndroidComponentsExtension
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.ConfigurableFileTree
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.FileSystemOperations
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.register

/**
 * Ships the icon PNGs and `catalog.json` from `art/icons/` as assets under `icons/`
 * (ADR 0005, amended by ADR 0008). Only the PNGs and the catalog are copied; the Python
 * sources next to them stay out of the APK. The art palette (`design/palette.gpl`) ships
 * too, for the retro-ize filter (ADR 0012).
 */
class IconAssetsConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        val task = tasks.register<CopyIconAssetsTask>("copyIconAssets") {
            source = fileTree(rootProject.layout.projectDirectory.dir("art/icons")) {
                include("catalog.json", "items/*.png", "tabs/*.png")
            }
            palette.set(rootProject.layout.projectDirectory.file("design/palette.gpl"))
        }
        extensions.getByType<LibraryAndroidComponentsExtension>().onVariants { variant ->
            variant.sources.assets?.addGeneratedSourceDirectory(task, CopyIconAssetsTask::outputDir)
        }
    }
}

abstract class CopyIconAssetsTask @Inject constructor(private val fs: FileSystemOperations) : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    lateinit var source: ConfigurableFileTree

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val palette: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun copy() {
        fs.sync {
            from(source)
            from(palette)
            into(outputDir.dir("icons"))
        }
    }
}
