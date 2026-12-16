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
                implementation(libs.koin.compose.viewmodel)
                api(libs.kotlinx.collections.immutable)
                api(libs.coil.core)
                api(libs.coil.compose)
                api(libs.navigation.compose)
                api(libs.filekit.core)
                implementation(libs.filekit.dialogs)
                implementation(libs.filekit.dialogs.compose)
            }
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }

        androidMain {
            dependencies {
                implementation(androidx.core)
                api(composeLib.compose.activity)
                implementation(composeLib.compose.googlFonts)
                implementation(composeLib.compose.ui.util)
                implementation(composeLib.compose.constraintlayout)
                implementation(libs.compose.ui.tooling.preview)
            }
        }

        getByName("desktopMain") {
            dependencies {
                val lwjglVersion = "3.3.1"
                val osName = System.getProperty("os.name").lowercase()
                val osArch = System.getProperty("os.arch").lowercase()
                val packageAllNatives = providers.gradleProperty("packageAllDesktopNatives").orNull.equals("true", ignoreCase = true)
                    || gradle.startParameter.taskNames.any { it.contains("package", ignoreCase = true) || it.contains("createDistributable", ignoreCase = true) }

                val lwjglNatives = if (packageAllNatives) {
                    listOf(
                        "natives-windows", "natives-windows-x86", "natives-windows-arm64",
                        "natives-macos", "natives-macos-arm64",
                        "natives-linux", "natives-linux-arm64", "natives-linux-arm32"
                    )
                } else {
                    val hostNative = when {
                        osName.contains("win") -> if (osArch.contains("aarch64") || osArch.contains("arm64")) "natives-windows-arm64" else "natives-windows"
                        osName.contains("mac") -> if (osArch.contains("aarch64") || osArch.contains("arm64")) "natives-macos-arm64" else "natives-macos"
                        else -> if (osArch.contains("aarch64") || osArch.contains("arm64")) "natives-linux-arm64" else "natives-linux"
                    }
                    listOf(hostNative)
                }

                listOf("lwjgl", "lwjgl-nfd").forEach { lwjglDep ->
                    implementation("org.lwjgl:${lwjglDep}:${lwjglVersion}")
                    lwjglNatives.forEach { native ->
                        runtimeOnly("org.lwjgl:${lwjglDep}:${lwjglVersion}:${native}")
                    }
                }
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
