plugins {
    id("ireader.kmp.compose")
    id("kotlinx-serialization")
}

kotlin {
    android {
        namespace = "ireader.presentation"
    }
    
    // iOS targets (auto-enabled on macOS / publish, or pass -PenableIos=true)
    if (BuildTargets.isIosEnabled(project)) {
        listOf(
            iosArm64(),
            iosSimulatorArm64()
        ).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = "presentation"
                isStatic = true

                // Note: We don't export data module to avoid SQLDelight cinterop issues
                // The Main.kt entry point is self-contained for now
            }
        }
    }

    sourceSets {
         commonMain {
            dependencies {
                api(project(Modules.domain))
                implementation(project(Modules.coreApi))
                api(project(Modules.coreIcons))
                api(project(Modules.coreUi))
                api(project(Modules.featureSourceCreator))
                api(project(Modules.featureSync))
                api(project(Modules.featureDeveloperPortal))
                api(project(Modules.featurePluginRepository))
                api(project(Modules.featureReadingBuddy))
                api(project(Modules.featurePlugins))
                api(project(Modules.featureLeaderboard))
                api(project(Modules.featureCharacterArt))
                api(project(Modules.featureReadingHub))
                implementation(project(Modules.sourceApi))
                api(project(Modules.commonResources))


                api(libs.compose.foundation)
                api(libs.compose.runtime)
                api(libs.compose.animation)
                implementation(libs.compose.animation.graphics)
                api(libs.compose.ui)
                api(libs.compose.components.resources)
                api(libs.compose.material3)

                implementation(libs.navigation.compose)
                api(libs.koin.core)
                api(libs.koin.compose)
                api(libs.koin.compose.viewmodel)
                
                // Immutable Collections - Critical for Compose performance (Mihon pattern)
                api(libs.kotlinx.collections.immutable)

                api(libs.coil.core)
                api(libs.coil.compose)
                implementation(libs.coil.network.ktor)

                // Logging (was in presentation-core)
                implementation(libs.kermit)
                
                // FileKit - Modern KMP file picker
                implementation(libs.bundles.filekit)
            }
        }
        
        commonTest {
            dependencies {
                implementation(kotlin("test"))
                implementation(libs.coroutines.test)
                implementation(libs.test.truth)
            }
        }
        androidMain {
            dependencies {
                api(libs.koin.android)
                implementation(androidx.biometric)
                api(libs.core.splashscreen)
                api(composeLib.compose.googlFonts)
                api(composeLib.compose.activity)

                api(composeLib.material3.windowsizeclass)

                implementation(composeLib.compose.ui.util)
                implementation(composeLib.compose.constraintlayout)
                api(libs.permissions)
                api(androidx.appCompat)
                api(androidx.activity)
                implementation(androidx.webkit)
                api(androidx.media)
                api(androidx.emoji)
                implementation(androidx.work.runtime)
                
                // Guava ListenableFuture for WorkManager
                implementation(libs.guava.android)
                
                // Preview only available on Android/Desktop
                api(libs.compose.ui.tooling.preview)
                implementation(libs.compose.ui.test)
            }
        }
        getByName("desktopMain") {
            kotlin.srcDir("./src/jvmMain/kotlin")
            dependencies {
                api(compose.desktop.currentOs)
                api(libs.kotlinx.coroutines.swing)
                // Preview only available on Android/Desktop
                api(libs.compose.ui.tooling.preview)

                val lwjglVersion = "3.3.1"
                listOf("lwjgl", "lwjgl-nfd").forEach { lwjglDep ->
                    implementation("org.lwjgl:${lwjglDep}:${lwjglVersion}")
                    listOf(
                        "natives-windows", "natives-windows-x86", "natives-windows-arm64",
                        "natives-macos", "natives-macos-arm64",
                        "natives-linux", "natives-linux-arm64", "natives-linux-arm32"
                    ).forEach { native ->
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
                dependencies {
                    // Only iOS entry point (IosKoinInit.kt) wires data Koin modules here;
                    // commonMain, androidMain, and desktopMain are strictly decoupled from :data.
                    implementation(project(Modules.data))
                }
            }
        }
    }
}




