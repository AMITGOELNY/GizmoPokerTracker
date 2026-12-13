import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Convention plugin for Compose Multiplatform modules.
 * Adds Compose dependencies and configuration.
 */
class GizmoComposePlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("org.jetbrains.compose")
                apply("org.jetbrains.kotlin.plugin.compose")
            }

            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
            val compose = extensions.getByType<ComposeExtension>()

            // Studio renders previews with the library's classpath, independently of androidApp.
            dependencies.add("androidRuntimeClasspath", libs.findLibrary("compose-ui-tooling").get())

            extensions.configure<KotlinMultiplatformExtension> {
                sourceSets.all {
                    languageSettings {
                        optIn("org.jetbrains.compose.resources.ExperimentalResourceApi")
                        optIn("androidx.compose.material3.ExperimentalMaterial3Api")
                    }
                }

                sourceSets.named("commonMain") {
                    dependencies {
                        implementation(libs.findBundle("compose-common").get())
                    }
                }

                sourceSets.named("desktopMain") {
                    dependencies {
                        implementation(compose.dependencies.desktop.currentOs)
                    }
                }
            }
        }
    }
}
