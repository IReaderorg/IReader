plugins {
    id("ireader.kmp.library")
}

kotlin {
    android {
        namespace = "ireader.core.icons"
    }

    if (BuildTargets.isIosEnabled(project)) {
        listOf(
            iosArm64(),
            iosSimulatorArm64()
        ).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = "coreIcons"
                isStatic = true
            }
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                // Only plain compose-ui types (ImageVector/PathBuilder); no Compose compiler plugin needed.
                api(libs.compose.ui)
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
