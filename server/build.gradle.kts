import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import nu.studer.gradle.jooq.JooqGenerate
import org.jooq.meta.jaxb.ForcedType
import org.jooq.meta.jaxb.Logging

plugins {
    kotlin("jvm")
    id("io.ktor.plugin") version "3.3.1"
    alias(libs.plugins.serialization)
    alias(libs.plugins.jooq)
    alias(libs.plugins.flyway)
    alias(libs.plugins.shadowjar)
    alias(libs.plugins.ksp)
}

val dbUrl = "jdbc:sqlite:${buildDir.resolve("reference.db")}"
val migrationPath = "$projectDir/src/main/resources/db/migration"

flyway {
    url = dbUrl
    locations = arrayOf("filesystem:$migrationPath")
    buildDir.mkdir()
}

group = "com.ghn"
version = "0.0.1"

application {
    mainClass.set("io.ktor.server.netty.EngineMain")

    val isDevelopment: Boolean = project.ext.has("development")
    applicationDefaultJvmArgs = listOf("-Dio.ktor.development=$isDevelopment")
}

repositories {
    mavenCentral()
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

kotlin {
    jvmToolchain(libs.versions.jdk.get().toInt())
    compilerOptions {
        freeCompilerArgs.add("-opt-in=kotlin.time.ExperimentalTime")
    }
}

dependencies {
    implementation(project(":common"))
    implementation(project(":evaluator"))

    implementation(libs.ktor.server.content.negotiation.jvm)
    implementation(libs.ktor.server.core.jvm)
    implementation(libs.ktor.serialization.kotlinx.json.jvm)
    implementation(libs.ktor.server.call.logging.jvm)
    implementation(libs.ktor.server.cors.jvm)
    implementation(libs.ktor.server.auto.head.response.jvm)
    implementation(libs.ktor.server.sessions.jvm)
    implementation(libs.ktor.server.netty.jvm)
    implementation(libs.ktor.server.auth.jvm)
    implementation(libs.ktor.server.auth.jwt.jvm)
    implementation(libs.ktor.server.config.yaml)
    implementation("ch.qos.logback:logback-classic:${libs.versions.logbackVersion.get()}")

    implementation(libs.koin.core)
//    implementation(libs.koin.core.ktx)
    implementation(libs.koin.ktor)
    implementation(libs.koin.annotations)

    implementation(libs.bouncyCastle)
    implementation(libs.datetime)
    implementation(libs.flyway.core)
    implementation(libs.jooq)

    jooqGenerator(libs.jdbc.sqlite)
    jooqGenerator(projects.server.jooqGenerator)

    implementation(libs.jdbc.sqlite)
    implementation(libs.ktor.client.core.v203)
    implementation(libs.bundles.scrapeIt)
    implementation(libs.rssparser)

    testImplementation(libs.ktor.server.tests.jvm)
    testImplementation(libs.ktor.client.negotiation)
    testImplementation(libs.ktor.serialization.kotlinx.json.jvm)
    testImplementation(kotlin("test-junit5"))
    testImplementation(platform("org.junit:junit-bom:5.14.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotest.runner.junit5)
    testImplementation(libs.mockk)
    testImplementation(libs.coroutines.test)

    add("ksp", libs.koin.compiler)
}

kotlin.sourceSets.main {
    kotlin.srcDir("build/generated/ksp/main/kotlin")
}

tasks.test {
    useJUnitPlatform { excludeTags("performance") }
}

tasks.register<Test>("performanceTest") {
    description = "Run the evaluator timing budget separately from correctness tests."
    group = "verification"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform { includeTags("performance") }
    shouldRunAfter(tasks.test)
}

jooq {
    version.set(libs.versions.jooq.get())
    configurations {
        create("schema") {
            generateSchemaSourceOnCompilation.set(false)
            jooqConfiguration.apply {
                logging = Logging.DEBUG
                jdbc.apply {
                    driver = "org.sqlite.JDBC"
                    url = dbUrl
                }
                generator.apply {
                    name = "JooqGenerator"
                    database.apply {
                        name = "org.jooq.meta.sqlite.SQLiteDatabase"
                        excludes =
                            listOf(
                                // Exclude flyway migration tables
                                "flyway_.*",
                            ).joinToString("|")
                        forcedTypes.addAll(
                            listOf(
                                ForcedType().apply {
                                    includeTypes = "DATETIME"
                                    userType = "kotlin.time.Instant"
                                    binding = "com.ghn.database.JooqInstantBinding"
                                },
                                ForcedType().apply {
                                    includeTypes = "DATE"
                                    userType = "kotlinx.datetime.LocalDate"
                                    binding = "com.ghn.database.JooqLocalDateBinding"
                                },
                                ForcedType().apply {
                                    userType = "com.ghn.gizmodb.common.models.GameType"
                                    withEnumConverter(true)
                                    includeExpression = ".*\\.gameType"
                                },
                                ForcedType().apply {
                                    userType = "com.ghn.gizmodb.common.models.Venue"
                                    withEnumConverter(true)
                                    includeExpression = ".*\\.venue"
                                },
                                ForcedType().apply {
                                    userType = "com.ghn.gizmodb.common.models.NewsCategory"
                                    withEnumConverter(true)
                                    includeExpression = ".*\\.category"
                                },
                            )
                        )
                    }
                    generate.apply {
                        isDaos = false
                        isRecords = true
                        // Pojos as simple data classes
                        isSerializablePojos = false
                        isImmutablePojos = true
                        isPojosToString = false
                        isPojosEqualsAndHashCode = false
                        isPojosAsKotlinDataClasses = true
                        isKotlinNotNullPojoAttributes = true
                        isJavaTimeTypes = false
                    }
                    target.apply {
                        packageName = "com.ghn.gizmodb"
                    }
                    strategy.name = "JooqStrategy"
                }
            }
        }
    }
}

// Keep jOOQ's output intact. Each consumer owns a separate, replaceable source tree.
val generateSchema = tasks.named<JooqGenerate>("generateSchemaJooq") {
    launcher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(libs.versions.jdk.get().toInt())) })
    inputs.dir(migrationPath).withPathSensitivity(PathSensitivity.RELATIVE)
    allInputsDeclared.set(true)
    dependsOn("flywayMigrate")
}

val generateSharedModels by tasks.registering(Sync::class) {
    from(generateSchema)
    include("**/common/models/**")
    into(project(":common").layout.buildDirectory.dir("generated-src/jooq/main"))
}

val generateServerRecords by tasks.registering(Sync::class) {
    from(generateSchema)
    exclude("**/common/models/**")
    into(layout.buildDirectory.dir("generated-src/jooq/main"))
}

kotlin.sourceSets.main {
    kotlin.srcDir(generateServerRecords)
}

tasks.register("generateJooq") {
    group = "jooq"
    dependsOn(generateSharedModels, generateServerRecords)
}

tasks.getByName<JavaExec>("run") {
    environment(
        "DATABASE_URL",
        properties["databaseUrl"] ?: environment["DATABASE_URL"]
            ?: "sqlite:${rootDir.resolve("gizmopoker.db")}"
    )
    val localProperties = gradleLocalProperties(rootDir, providers)
    val secret = localProperties.getProperty("SECRET_JWT", "")
    environment("SECRET_JWT", secret ?: environment.getOrDefault("SECRET_JWT", ""))
}
