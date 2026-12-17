import org.gradle.api.artifacts.component.ProjectComponentIdentifier
import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    id("ireader.base")
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
    alias(libs.plugins.composeHotReload)
    id("ireader.desktop.packaging")
}

composeCompiler {
    stabilityConfigurationFiles.add(isolated.rootProject.projectDirectory.file("compose_stability_config.conf"))
}

fun getConfigProperty(envVar: String, propertyKey: String): String {
    return providers.environmentVariable(envVar).orNull
        ?: rootFileProperty("local.properties", propertyKey)
        ?: rootFileProperty("config.properties", propertyKey)
        ?: providers.gradleProperty(propertyKey).orNull
        ?: ""
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

dependencies {
    implementation(project(Modules.coreApi))
    implementation(project(Modules.sourceApi))
    implementation(project(Modules.data))
    implementation(project(Modules.domain))
    implementation(project(Modules.presentation))
    implementation(project(Modules.featurePlugins))
    implementation(project(Modules.commonResources))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.navigation.compose)
    implementation(libs.kermit)

    testImplementation(kotlin("test"))
    testImplementation(kotlin("test-junit"))
    testImplementation(libs.coroutines.test)
    testImplementation(libs.compose.ui.test)
    testImplementation(libs.sqldelight.jvm)
    testImplementation(project(Modules.coreUi))
    testImplementation(project(Modules.coreIcons))
    testImplementation(project(Modules.featureReader))
}

val isPreview: Boolean
    get() = providers.gradleProperty("preview").isPresent

compose.desktop {
    application {
        mainClass = "ireader.desktop.MainKt"

        val supabaseAuthUrl = getConfigProperty("SUPABASE_AUTH_URL", "supabase.auth.url")
        val supabaseAuthKey = getConfigProperty("SUPABASE_AUTH_KEY", "supabase.auth.key")
        val supabaseReadingUrl = getConfigProperty("SUPABASE_READING_URL", "supabase.reading.url")
        val supabaseReadingKey = getConfigProperty("SUPABASE_READING_KEY", "supabase.reading.key")
        val supabaseLibraryUrl = getConfigProperty("SUPABASE_LIBRARY_URL", "supabase.library.url")
        val supabaseLibraryKey = getConfigProperty("SUPABASE_LIBRARY_KEY", "supabase.library.key")
        val supabaseBookReviewsUrl = getConfigProperty("SUPABASE_BOOK_REVIEWS_URL", "supabase.book_reviews.url")
        val supabaseBookReviewsKey = getConfigProperty("SUPABASE_BOOK_REVIEWS_KEY", "supabase.book_reviews.key")
        val supabaseChapterReviewsUrl = getConfigProperty("SUPABASE_CHAPTER_REVIEWS_URL", "supabase.chapter_reviews.url")
        val supabaseChapterReviewsKey = getConfigProperty("SUPABASE_CHAPTER_REVIEWS_KEY", "supabase.chapter_reviews.key")
        val supabaseBadgesUrl = getConfigProperty("SUPABASE_BADGES_URL", "supabase.badges.url")
        val supabaseBadgesKey = getConfigProperty("SUPABASE_BADGES_KEY", "supabase.badges.key")
        val supabaseAnalyticsUrl = getConfigProperty("SUPABASE_ANALYTICS_URL", "supabase.analytics.url")
        val supabaseAnalyticsKey = getConfigProperty("SUPABASE_ANALYTICS_KEY", "supabase.analytics.key")

        jvmArgs += listOf(
            "-Xmx2G",
            "-Dsupabase.auth.url=$supabaseAuthUrl",
            "-Dsupabase.auth.key=$supabaseAuthKey",
            "-Dsupabase.reading.url=$supabaseReadingUrl",
            "-Dsupabase.reading.key=$supabaseReadingKey",
            "-Dsupabase.library.url=$supabaseLibraryUrl",
            "-Dsupabase.library.key=$supabaseLibraryKey",
            "-Dsupabase.book_reviews.url=$supabaseBookReviewsUrl",
            "-Dsupabase.book_reviews.key=$supabaseBookReviewsKey",
            "-Dsupabase.chapter_reviews.url=$supabaseChapterReviewsUrl",
            "-Dsupabase.chapter_reviews.key=$supabaseChapterReviewsKey",
            "-Dsupabase.badges.url=$supabaseBadgesUrl",
            "-Dsupabase.badges.key=$supabaseBadgesKey",
            "-Dsupabase.analytics.url=$supabaseAnalyticsUrl",
            "-Dsupabase.analytics.key=$supabaseAnalyticsKey",
        )

        nativeDistributions {
            appResourcesRootDir.set(project.layout.projectDirectory.dir("src/main/resources"))

            targetFormats(
                TargetFormat.Msi,
                TargetFormat.Exe,
                TargetFormat.Deb,
                TargetFormat.Rpm,
                TargetFormat.Dmg,
            )

            packageName = if (!isPreview) "IReader" else "IReader-Preview"

            modules(
                "java.base",
                "java.desktop",
                "java.logging",
                "java.naming",
                "java.net.http",
                "java.prefs",
                "java.sql",
                "java.xml",
                "jdk.crypto.ec",
                "jdk.unsupported",
            )

            description = "IReader"
            copyright = "Mozilla Public License 2.0"
            vendor = "kazemcodes"
            packageVersion = ProjectConfig.versionName

            args(project.projectDir.absolutePath)
            buildTypes.release.proguard {
                version.set(libs.versions.proguard.get())
                configurationFiles.from("proguard-rules.pro")
            }

            windows {
                dirChooser = true
                upgradeUuid = if (!isPreview) {
                    "B2ED947E-81E4-4258-8388-2B1EDF5E0A30"
                } else {
                    "7869504A-DB4D-45E8-AC6C-60C0360EA2F0"
                }
                shortcut = true
                menu = true
                iconFile.set(layout.projectDirectory.file("src/main/resources/icon.ico"))
                menuGroup = "IReader"
                console = isPreview
            }
            macOS {
                bundleID = "ireaderorg.ireader"
                packageName = if (!isPreview) "IReader" else "IReader-Preview"
                iconFile.set(layout.projectDirectory.file("src/main/resources/icon.icns"))
            }
            linux {
                iconFile.set(layout.projectDirectory.file("src/main/resources/icon.png"))
            }
        }
    }
}

// A running JVM keeps an index of each open JAR. Rebuilding a module in place can
// make classes first used later (for example a profile cover) appear to be missing.
// Only a new desktop launch refreshes these copies. Packaging and hot reload are untouched.
val projectJars = files(tasks.jar, configurations.runtimeClasspath.map { runtime ->
    runtime.incoming.artifactView {
        componentFilter { it is ProjectComponentIdentifier }
    }.files
})
val runLibs = layout.buildDirectory.dir("desktopRun/lib")
val stageDesktopRunJars = tasks.register<Sync>("stageDesktopRunJars") {
    from(projectJars)
    into(runLibs)
    duplicatesStrategy = DuplicatesStrategy.FAIL
}

// Compose registers its JavaExec after the application DSL has been evaluated.
afterEvaluate {
    val original = files(tasks.jar, configurations.runtimeClasspath)
    val destination = runLibs.get()
    val runJars = original.elements.zip(projectJars.elements) { jars, local ->
        jars.filter { it.asFile.extension == "jar" }.map { jar ->
            if (jar in local) destination.file(jar.asFile.name).asFile else jar.asFile
        }
    }
    val staged = files(runJars).builtBy(stageDesktopRunJars)
    tasks.named<JavaExec>("run") {
        classpath = staged
    }
}

tasks.register<JavaExec>("verifyDatabase") {
    group = "database"
    description = "Verifies and repairs the IReader database"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("ireader.desktop.DatabaseVerifier")
}

// Render the shared Compose screens without a device or a visible desktop window.
tasks.register<Test>("uiPreviews") {
    group = "verification"
    description = "Render IReader UI screenshots and a local HTML gallery"
    val tests = sourceSets["test"]
    testClassesDirs = tests.output.classesDirs
    classpath = tests.runtimeClasspath
    filter { includeTestsMatching("ireader.desktop.ui.DesktopUiPreviewTest") }
    systemProperty("java.awt.headless", "true")
    maxParallelForks = 1

    val gallery = layout.projectDirectory.file("src/test/compose-ui/index.html")
    val report = layout.buildDirectory.dir("reports/compose-ui")
    inputs.file(gallery)
    outputs.dir(report)
    doLast {
        val index = gallery.asFile.copyTo(report.get().file("index.html").asFile, overwrite = true)
        logger.lifecycle("IReader previews at ${index.toURI()}")
    }
}

// Keep the full Koin graph's background database work out of other test classes.
tasks.withType<Test>().configureEach {
    forkEvery = 1
}
