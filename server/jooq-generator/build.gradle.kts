plugins {
    kotlin("jvm")
}

kotlin {
    jvmToolchain(libs.versions.jdk.get().toInt())
}

dependencies {
    implementation(libs.jooq.codegen)
    compileOnly(libs.flyway.core)
}
