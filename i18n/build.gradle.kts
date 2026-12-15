
import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.BOOLEAN
import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.INT
import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone

@Suppress("DSL_SCOPE_VIOLATION")
plugins {
    kotlin("multiplatform")
    id("com.android.kotlin.multiplatform.library")
    alias(libs.plugins.jetbrainCompose)
    id(libs.plugins.buildkonfig.get().pluginId)
    alias(kotlinx.plugins.compose.compiler)
}
kotlin {
    androidLibrary {
        namespace = "ireader.i18n"
        compileSdk {
            version = release(ProjectConfig.compileSdk) {
                minorApiLevel = ProjectConfig.compileSdkMinor
            }
        }
        minSdk = ProjectConfig.minSdk
        androidResources.enable = true

        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget(ProjectConfig.androidJvmTarget.toString()))
        }
    }

    jvm("desktop") {
        compilations.all {
            compileTaskProvider.configure {
                compilerOptions {
                    jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
                }
            }
        }
    }

    // iOS targets (auto-enabled on macOS / publish, or pass -PenableIos=true)
    if (BuildTargets.isIosEnabled(project)) {
        listOf(
            iosArm64(),
            iosSimulatorArm64()
        ).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = "i18n"
                isStatic = true
            }
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.compose.runtime)
                implementation(libs.compose.ui)
                api(libs.compose.components.resources)
            }
        }
        androidMain {
            dependencies {
                implementation(compose.animationGraphics)
            }
        }
        val desktopMain by getting {
            dependencies {
                api(libs.compose.components.resources)
            }
        }

        if (BuildTargets.isIosEnabled(project)) {
            val iosArm64Main = getByName("iosArm64Main")
            val iosSimulatorArm64Main = getByName("iosSimulatorArm64Main")
            create("iosMain") {
                dependsOn(commonMain.get())
                iosArm64Main.dependsOn(this)
                iosSimulatorArm64Main.dependsOn(this)
            }
        }
    }

}



// Git is needed in your system PATH for these commands to work.
// If it's not installed, you can return a random value as a workaround
// Cached to avoid running git commands on every configuration
// IMPORTANT: Only compute these for release builds to avoid cache invalidation
val commitCount: Provider<String> = providers.exec {
    commandLine("git", "rev-list", "--count", "HEAD")
    isIgnoreExitValue = true
}.standardOutput.asText.map { it.trim().takeIf { it.isNotEmpty() } ?: "unknown" }
    .orElse("unknown")

val gitSha: Provider<String> = providers.exec {
    commandLine("git", "rev-parse", "--short", "HEAD")
    isIgnoreExitValue = true
}.standardOutput.asText.map { it.trim().takeIf { it.isNotEmpty() } ?: "unknown" }
    .orElse("unknown")

// Detect if this is a release build based on Gradle task names
val isReleaseBuild: Boolean = gradle.startParameter.taskNames.any { taskName ->
    taskName.contains("release", ignoreCase = true) || 
    taskName.contains("Release") ||
    taskName.contains("assemble") && !taskName.contains("debug", ignoreCase = true)
}

// Only compute build time for release builds to avoid cache invalidation
val buildTime: Provider<String> = provider {
    if (isReleaseBuild) {
        val df: java.text.SimpleDateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm'Z'")
        df.timeZone = TimeZone.getTimeZone("UTC")
        df.format(Date())
    } else {
        "dev-build"
    }
}

buildkonfig {
    packageName = "ireader.i18n"
    exposeObjectWithName = "BuildKonfig"
    defaultConfigs {
        buildConfigField(BOOLEAN, "DEBUG", isReleaseBuild.not().toString())
        // Only include dynamic values for release builds
        if (isReleaseBuild) {
            buildConfigField(STRING, "COMMIT_COUNT", "\"${commitCount.get()}\"")
            buildConfigField(STRING, "COMMIT_SHA", "\"${gitSha.get()}\"")
            buildConfigField(STRING, "BUILD_TIME", "\"${buildTime.get()}\"")
        } else {
            // Use static values for debug builds to enable caching
            buildConfigField(STRING, "COMMIT_COUNT", "\"dev\"")
            buildConfigField(STRING, "COMMIT_SHA", "\"dev\"")
            buildConfigField(STRING, "BUILD_TIME", "\"dev-build\"")
        }
        buildConfigField(BOOLEAN, "INCLUDE_UPDATER", "false")
        buildConfigField(BOOLEAN, "PREVIEW", "false")
        buildConfigField(STRING, "VERSION_NAME", "\"${ProjectConfig.versionName}\"")
        buildConfigField(INT, "VERSION_CODE", "${ProjectConfig.versionCode}")
    }
}

// Configure Compose Multiplatform Resources
compose.resources {
    publicResClass = true
    packageOfResClass = "ireader.i18n.resources"
    // Only generate resource accessors when needed (skip during fast development builds)
    generateResClass = when {
        project.hasProperty("skipI18n") -> org.jetbrains.compose.resources.ResourcesExtension.ResourceClassGeneration.Never
        else -> org.jetbrains.compose.resources.ResourcesExtension.ResourceClassGeneration.Auto
    }
}
