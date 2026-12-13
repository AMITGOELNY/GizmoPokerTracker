plugins {
    alias(libs.plugins.serialization)
    alias(libs.plugins.kotlinMultiplatform)
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

kotlin {
    jvmToolchain(libs.versions.jdk.get().toInt())
    jvm()
    iosX64()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        all {
            languageSettings {
                optIn("kotlin.time.ExperimentalTime")
            }
        }

        val commonMain by getting {
            kotlin.srcDir(
                files(layout.buildDirectory.dir("generated-src/jooq/main"))
                    .builtBy(":server:generateSharedModels")
            )

            languageSettings {
                languageVersion = "2.2"
                apiVersion = "2.2"
            }

            dependencies {
                api(libs.datetime)
                implementation(libs.kotlinx.serialization.json)
            }
        }

        val jvmMain by getting {
        }
    }
}
