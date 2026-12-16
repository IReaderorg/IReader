pluginManagement {
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
        mavenCentral()
        google()
        maven(url = "https://jitpack.io") {
            content {
                includeGroupByRegex("com\\.github\\..*")
            }
        }
        // JetBrains Compose dev repo excluded for F-Droid builds
        // F-Droid uses stable Compose versions from Maven Central
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

enableFeaturePreview("STABLE_CONFIGURATION_CACHE")
rootProject.name = "Infinity"

// Optional local dev filter: set `-PdevTarget=desktop` or `-PdevTarget=android` (e.g. in gradle.properties.local)
// to skip configuring the unused app entry modules during focused development.
val devTarget = providers.gradleProperty("devTarget").orNull?.lowercase() ?: "all"
val includeAndroidApps = devTarget == "all" || devTarget == "android"
val includeDesktopApp = devTarget == "all" || devTarget == "desktop"

if (includeAndroidApps) {
    include(":android")
    include(":benchmark")
}
include(":android-compat")
include(":data")
include(":domain-models")
include(":domain-plugins")
include(":domain")
include(":presentation")
include(":core-utils")
include(":core-icons")
include(":core-ui")
include(":feature:sourcecreator")
include(":feature:sync")
include(":feature:developerportal")
include(":feature:pluginrepository")
include(":feature:readingbuddy")
include(":feature:plugins")
include(":feature:leaderboard")
include(":feature:characterart")
include(":feature:readinghub")
include(":feature:reader")
include(":feature:settings")
include(":i18n")
if (includeDesktopApp) {
    include(":desktop")
}
include(":source-api")
include(":plugin-api")

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
        maven(url = "https://s01.oss.sonatype.org/content/repositories/snapshots/") {
            mavenContent {
                snapshotsOnly()
            }
        }
        maven(url = "https://jitpack.io") {
            content {
                includeGroupByRegex("com\\.github\\..*")
            }
        }
    }
    versionCatalogs {
        create("composeLib") {
            from(files("gradle/compose.versions.toml"))
        }
        create("kotlinx") {
            from(files("gradle/kotlinx.versions.toml"))
        }
        create("androidx") {
            from(files("gradle/androidx.versions.toml"))
        }
    }
}
