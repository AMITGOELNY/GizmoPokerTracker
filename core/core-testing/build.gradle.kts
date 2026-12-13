plugins {
    id("gizmo.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.kotlin.test)
            api(libs.coroutines.test)
        }
        androidMain.dependencies {
            api(libs.kotlin.test.junit)
        }
        desktopMain.dependencies {
            api(libs.kotlin.test.junit)
        }
    }
}
