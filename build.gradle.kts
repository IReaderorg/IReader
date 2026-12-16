buildscript {
    dependencies {
        val taskRequests = gradle.startParameter.taskRequests.toString()
        if (!taskRequests.contains("Fdroid", ignoreCase = true)) {
            classpath(libs.gradle.google)
            classpath(libs.gradle.firebaseCrashlytic)
        }
    }
}

@Suppress("DSL_SCOPE_VIOLATION")
plugins {
    base
    id("ireader.base")
    alias(kotlinx.plugins.kotlinSerilization) apply false
    alias(kotlinx.plugins.dokka) apply false
    alias(libs.plugins.sqldelight) apply false
    alias(libs.plugins.buildkonfig) apply false
    alias(libs.plugins.detekt)
    alias(libs.plugins.kover)
    alias(libs.plugins.spotless)
    alias(libs.plugins.composeHotReload) apply false
    id("com.gradleup.nmcp") version "1.6.2" apply false
}

// Skip grouping projects such as :feature, which have no build script or verification tasks.
val modules =
    subprojects.filter {
        it.isolated.projectDirectory
            .file("build.gradle.kts")
            .asFile.isFile
    }
tasks.named("checkArchitecture") {
    dependsOn(modules.map { "${it.path}:checkArchitecture" })
}

// Detekt configuration (tasks skipped via SKIP_DETEKT env var / property in ireader.base)
detekt {
    source.setFrom(
        modules.map { module ->
            module.isolated.projectDirectory.dir("src").asFileTree.matching {
                include("**/*.kt", "**/*.kts")
            }
        },
    )
    buildUponDefaultConfig = true
    failOnSeverity = dev.detekt.gradle.extensions.FailOnSeverity.Error
    config.setFrom(files("$rootDir/config/detekt.yml"))
    val baselineFile = file("$rootDir/config/detekt-baseline.xml")
    if (baselineFile.exists()) {
        baseline = baselineFile
    }
    parallel = true
    autoCorrect = false
}

dependencies {
    detektPlugins(libs.detekt.compose.rules)

    // Aggregate Kover coverage across KMP library modules
    listOf(
        ":core-utils",
        ":source-api",
        ":plugin-api",
        ":domain-models",
        ":domain-plugins",
        ":domain",
        ":data",
        ":feature:characterart",
        ":feature:developerportal",
        ":feature:leaderboard",
        ":feature:pluginrepository",
        ":feature:plugins",
        ":feature:reader",
        ":feature:readingbuddy",
        ":feature:readinghub",
        ":feature:settings",
        ":feature:sourcecreator",
        ":feature:sync",
        ":presentation",
    ).forEach { kover(project(it)) }
}

spotless {
    kotlin {
        target(
            "core-utils/src/**/*.kt",
            "core-ui/src/**/*.kt",
            "source-api/src/**/*.kt",
            "plugin-api/src/**/*.kt",
            "domain-models/src/**/*.kt",
            "domain-plugins/src/**/*.kt",
            "domain/src/**/*.kt",
            "data/src/**/*.kt",
            "feature/*/src/**/*.kt",
            "presentation/src/**/*.kt",
            "android/src/**/*.kt",
            "desktop/src/**/*.kt",
        )
        targetExclude("**/build/**", "**/generated/**")
        ktlint(libs.versions.ktlint.get())
            .setEditorConfigPath("$rootDir/.editorconfig")
            .editorConfigOverride(
                mapOf(
                    "ktlint_standard_function-naming" to "disabled",
                    "ktlint_standard_no-wildcard-imports" to "disabled",
                    "ktlint_standard_package-name" to "disabled",
                    "ktlint_standard_filename" to "disabled",
                    "ktlint_standard_max-line-length" to "disabled",
                ),
            )
    }
    kotlinGradle {
        target("*.gradle.kts", "build-logic/**/*.gradle.kts")
        targetExclude("**/build/**")
        ktlint(libs.versions.ktlint.get())
            .setEditorConfigPath("$rootDir/.editorconfig")
    }
}

kover {
    reports {
        filters {
            excludes {
                annotatedBy("androidx.compose.runtime.Composable")
                classes("*.BuildConfig", "*.BuildConfig\$*", "*_Factory", "ir.kazemcodes.infinityreader.*")
            }
        }
    }
}

tasks.withType<dev.detekt.gradle.Detekt>().configureEach {
    reports {
        html.required.set(true)
        checkstyle.required.set(true)
        markdown.required.set(false)
        sarif.required.set(false)
    }
}

tasks.register("delete", Delete::class) {
    delete(rootProject.layout.buildDirectory)
}
