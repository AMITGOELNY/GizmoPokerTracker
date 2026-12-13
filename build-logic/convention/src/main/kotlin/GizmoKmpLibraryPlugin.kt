import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Convention plugin for KMP library modules.
 * Sets up Android, iOS, and Desktop targets with common configuration.
 */
class GizmoKmpLibraryPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("org.jetbrains.kotlin.multiplatform")
                apply("com.android.kotlin.multiplatform.library")
            }

            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
            extensions.configure<KotlinMultiplatformExtension> {
                jvmToolchain(libs.findVersion("jdk").get().requiredVersion.toInt())
                applyDefaultHierarchyTemplate()

                (this as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
                    namespace = "com.ghn.poker." + target.name.replace('-', '.')
                    compileSdk {
                        version = release(libs.findVersion("android-compileSdk-major").get().requiredVersion.toInt()) {
                            minorApiLevel = libs.findVersion("android-compileSdk-minor").get().requiredVersion.toInt()
                        }
                    }
                    minSdk = libs.findVersion("android-minSdk").get().requiredVersion.toInt()
                    androidResources { enable = true }
                    withHostTest {}
                    compilerOptions {
                        jvmTarget.set(JvmTarget.JVM_21)
                    }
                }

                jvm("desktop")

                listOf(
                    iosArm64(),
                    iosSimulatorArm64()
                ).forEach { iosTarget ->
                    iosTarget.binaries.forEach { nativeBinary ->
                        nativeBinary.linkerOpts.add("-lsqlite3")
                    }
                }

                sourceSets.all {
                    languageSettings {
                        optIn("kotlin.time.ExperimentalTime")
                    }
                }

                compilerOptions {
                    freeCompilerArgs.add("-Xexpect-actual-classes")
                }
            }
        }
    }
}
