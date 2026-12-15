plugins {
    id("ireader.kmp.compose")
}

kotlin {
    android {
        namespace = "ireader.feature.settings"
    }

    if (BuildTargets.isIosEnabled(project)) {
        listOf(
            iosArm64(),
            iosSimulatorArm64()
        ).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = "featureSettings"
                isStatic = true
            }
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(project(Modules.coreUi))
                implementation(project(Modules.featureReader))
                implementation(project(Modules.featurePlugins))
                implementation(libs.bundles.filekit)
                implementation(libs.ktor.core)
            }
        }

        commonTest {
            dependencies {
                implementation(kotlin("test"))
                implementation(libs.coroutines.test)
            }
        }

        androidMain {
            dependencies {
                implementation(androidx.appCompat)
                implementation(androidx.biometric)
                implementation(androidx.work.runtime)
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
