plugins {
    id("ireader.kmp.compose")
}

kotlin {
    android {
        namespace = "ireader.feature.plugins"
    }

    if (BuildTargets.isIosEnabled(project)) {
        listOf(
            iosArm64(),
            iosSimulatorArm64()
        ).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = "featurePlugins"
                isStatic = true
            }
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(project(Modules.coreUi))
                implementation(libs.navigation.compose)
            }
        }

        commonTest {
            dependencies {
                implementation(kotlin("test"))
                implementation(libs.coroutines.test)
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
