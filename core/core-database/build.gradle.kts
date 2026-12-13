plugins {
    id("gizmo.kmp.library")
    alias(libs.plugins.sqldelight)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:core-common"))
            implementation(project(":core:core-di"))
        }

        androidMain.dependencies {
            implementation(libs.android.sqldelight.driver)
        }

        iosMain.dependencies {
            implementation(libs.ios.sqldelight.driver)
        }

        getByName("desktopTest").dependencies {
            implementation(libs.kotlin.test.junit)
            implementation(libs.coroutines.test)
        }

        getByName("desktopMain").dependencies {
            implementation(libs.jvm.sqldelight.driver)
            implementation(libs.jdbc.sqlite)
        }
    }
}

sqldelight {
    databases {
        create("GizmoPokerDb") {
            packageName.set("com.ghn.poker.core.database")
            schemaOutputDirectory.set(file("src/commonMain/sqldelight/databases"))
            verifyMigrations.set(true)
        }
    }
    linkSqlite.set(true)
}
