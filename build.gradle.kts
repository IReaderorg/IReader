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
    alias(libs.plugins.composeHotReload) apply false
    id("com.gradleup.nmcp") version "1.6.2" apply false
}

// Skip grouping projects such as :feature, which have no build script or verification tasks.
val modules = subprojects.filter { it.isolated.projectDirectory.file("build.gradle.kts").asFile.isFile }
tasks.named("checkArchitecture") {
    dependsOn(modules.map { "${it.path}:checkArchitecture" })
}

// Detekt configuration (tasks skipped via SKIP_DETEKT env var / property in ireader.base)
detekt {
    source.setFrom(modules.map { module ->
        module.isolated.projectDirectory.dir("src").asFileTree.matching {
            include("**/*.kt", "**/*.kts")
        }
    })
    buildUponDefaultConfig = true
    allRules = false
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
}

tasks.withType<io.gitlab.arturbosch.detekt.Detekt>().configureEach {
    reports {
        html.required.set(true)
        xml.required.set(true)
        txt.required.set(false)
        sarif.required.set(false)
    }
}

tasks.register("delete", Delete::class) {
    delete(rootProject.layout.buildDirectory)
}
