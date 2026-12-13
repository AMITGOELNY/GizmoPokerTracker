plugins {
    id("gizmo.kmp.library")
    id("gizmo.compose")
}

compose.resources {
    publicResClass = true
    generateResClass = always
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:core-common"))
            implementation(project(":core:core-resources"))
            api(libs.coil.core)
            api(libs.coil.network)
            api(libs.coil.compose)
            api(libs.coil.svg)
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
    }
}
