plugins {
    id("ireader.kmp.compose")
}

kotlin {
    android {
        namespace = "ireader.feature.readinghub"
    }

    if (BuildTargets.isIosEnabled(project)) {
        listOf(
            iosArm64(),
            iosSimulatorArm64()
        ).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = "featureReadingHub"
                isStatic = true
            }
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(project(Modules.coreUi))
                implementation(project(Modules.featureReadingBuddy))
            }
        }

        commonTest {
            dependencies {
                implementation(kotlin("test"))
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
