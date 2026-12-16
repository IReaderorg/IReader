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
                implementation(project(Modules.featureSourceCreator))
                implementation(project(Modules.featureSync))
                implementation(project(Modules.featureDeveloperPortal))
                implementation(project(Modules.featurePluginRepository))
                implementation(project(Modules.featureReadingBuddy))
                implementation(project(Modules.featurePlugins))
                implementation(project(Modules.featureLeaderboard))
                implementation(project(Modules.featureCharacterArt))
                implementation(project(Modules.featureReadingHub))
                implementation(project(Modules.featureReader))
                // Public OAuth helpers and settings screens accept types from this feature.
                api(project(Modules.featureSettings))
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
                implementation(libs.koin.compose.viewmodel)
                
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
                implementation(libs.core.splashscreen)
                implementation(composeLib.compose.googlFonts)
                api(composeLib.compose.activity)

                implementation(composeLib.material3.windowsizeclass)

                implementation(composeLib.compose.ui.util)
                implementation(androidx.appCompat)
                api(androidx.activity)
                implementation(androidx.webkit)
                implementation(androidx.emoji)
                implementation(androidx.work.runtime)
                
                // Preview only available on Android/Desktop
                implementation(libs.compose.ui.tooling.preview)
            }
        }
        getByName("desktopMain") {
            kotlin.srcDir("./src/jvmMain/kotlin")
            dependencies {
                api(libs.compose.ui)
                api(libs.compose.foundation)
                api(libs.compose.material3)
                implementation(libs.kotlinx.coroutines.swing)
                // Preview only available on Android/Desktop
                implementation(libs.compose.ui.tooling.preview)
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




