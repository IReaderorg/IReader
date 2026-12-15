plugins {
    id("ireader.kmp.compose")
}

kotlin {
    android {
        namespace = "ireader.core.ui"
    }

    if (BuildTargets.isIosEnabled(project)) {
        listOf(
            iosArm64(),
            iosSimulatorArm64()
        ).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = "coreUi"
                isStatic = true
            }
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                api(project(Modules.domain))
                api(project(Modules.coreApi))
                api(project(Modules.coreIcons))
                api(project(Modules.commonResources))

                api(libs.compose.runtime)
                api(libs.compose.ui)
                api(libs.compose.material3)
                api(libs.compose.foundation)
                api(libs.compose.animation)
                api(libs.compose.components.resources)

                api(libs.koin.core)
                api(libs.koin.compose)
                api(libs.koin.compose.viewmodel)
                api(libs.kotlinx.collections.immutable)
                api(libs.coil.core)
                api(libs.coil.compose)
            }
        }

        androidMain {
            dependencies {
                implementation(androidx.core)
                api(composeLib.compose.activity)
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
