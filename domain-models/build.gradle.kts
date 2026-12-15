plugins {
    id("ireader.kmp.library")
    kotlin("plugin.serialization")
}

kotlin {
    android {
        namespace = "ireader.domain.models"
    }

    if (BuildTargets.isIosEnabled(project)) {
        listOf(
            iosArm64(),
            iosSimulatorArm64()
        ).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = "domainModels"
                isStatic = true
            }
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(project(Modules.commonResources))
                api(project(Modules.coreApi))
                api(project(Modules.sourceApi))
                api(project(Modules.pluginApi))
                api(libs.compose.components.resources)
                implementation(libs.compose.runtime)
                api(kotlinx.coroutines.core)
                implementation(kotlinx.serialization.json)
                implementation(kotlinx.datetime)
                implementation(libs.okio)
                api(libs.kotlinx.collections.immutable)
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
