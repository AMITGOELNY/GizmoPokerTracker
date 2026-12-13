plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(libs.versions.jdk.get().toInt()))
    }
}

android {
    namespace = "com.ghn.poker.tracker"
    compileSdk {
        version = release(libs.versions.android.compileSdk.major.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdk.minor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "com.ghn.poker.tracker"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies {
    implementation(projects.composeApp)
    implementation(libs.androidx.activity.compose)
    implementation(libs.cmp.runtime)
    implementation(libs.cmp.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.koin.core)
    constraints {
        implementation(libs.lifecycle.runtime.compose)
    }
    debugImplementation(libs.compose.ui.tooling)
}
