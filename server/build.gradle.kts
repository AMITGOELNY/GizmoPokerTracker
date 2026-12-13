import nu.studer.gradle.jooq.JooqGenerate
import org.jooq.meta.jaxb.ForcedType
import org.jooq.meta.jaxb.Logging
import java.util.Properties

plugins {
    kotlin("jvm")
    alias(libs.plugins.ktor)
    alias(libs.plugins.serialization)
    alias(libs.plugins.jooq)
    alias(libs.plugins.shadowjar)
}

val referenceDb = layout.buildDirectory.file("reference.db")
val migrationPath = layout.projectDirectory.dir("src/main/resources/db/migration")
val migrationRunner = configurations.create("migrationRunner") {
    isCanBeConsumed = false
    attributes.attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
}

tasks.register<JavaExec>("flywayMigrate") {
    description = "Build the isolated SQLite reference database from all migrations."
    group = "jooq"
    classpath = migrationRunner
    mainClass.set("ReferenceDatabaseKt")
    inputs.dir(migrationPath).withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.file(referenceDb)
    args(referenceDb.get().asFile.absolutePath, migrationPath.asFile.absolutePath)
}

group = "com.ghn"
version = "0.0.1"

application {
    mainClass.set("io.ktor.server.netty.EngineMain")

    applicationDefaultJvmArgs = listOf("-Dio.ktor.development=false")
}

tasks.shadowJar {
    // Let Shadow's Kotlin metadata transformer see every contributing module.
    filesMatching("META-INF/*.kotlin_module") {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }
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
    implementation(libs.koin.ktor)

    implementation(libs.bouncyCastle)
    implementation(libs.datetime)
    implementation(libs.flyway.core)
    implementation(libs.jooq)

    migrationRunner(projects.server.jooqGenerator)
    migrationRunner(libs.jdbc.sqlite)
    migrationRunner(libs.flyway.core)

    jooqGenerator(libs.jdbc.sqlite)
    jooqGenerator(projects.server.jooqGenerator)

    implementation(libs.jdbc.sqlite)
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
}

tasks.test {
    useJUnitPlatform { excludeTags("performance") }
}

// Timing budgets must run independently, without coverage instrumentation.
kover {
    currentProject {
        instrumentation {
            disabledForTestTasks.add("performanceTest")
        }
    }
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
                    url = "jdbc:sqlite:${referenceDb.get().asFile}"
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

val generateSharedModels = tasks.register<Sync>("generateSharedModels") {
    from(generateSchema)
    include("**/common/models/**")
    into(project(":common").layout.buildDirectory.dir("generated-src/jooq/main"))
}

val generateServerRecords = tasks.register<Sync>("generateServerRecords") {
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
    systemProperty("io.ktor.development", providers.gradleProperty("development").getOrElse("false"))
    environment(
        "DATABASE_URL",
        providers.gradleProperty("databaseUrl").orNull ?: environment["DATABASE_URL"]
            ?: "sqlite:${rootDir.resolve("gizmopoker.db")}"
    )
    val localSecret = providers.fileContents(rootProject.layout.projectDirectory.file("local.properties"))
        .asText.map { text ->
            Properties().apply { text.reader().use { load(it) } }.getProperty("SECRET_JWT", "")
        }
    val secret = providers.environmentVariable("SECRET_JWT").orElse(localSecret)
    environment("SECRET_JWT", secret.getOrElse(""))
}
