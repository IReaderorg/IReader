@file:OptIn(ExperimentalComposeLibrary::class)

import org.jetbrains.compose.ExperimentalComposeLibrary

plugins {
    kotlin("multiplatform")
    id("com.android.kotlin.multiplatform.library")
    alias(libs.plugins.jetbrainCompose)
    id("kotlinx-serialization")
    alias(kotlinx.plugins.compose.compiler)
}

// Compose Compiler Reports - Enable for performance debugging
// Run: ./gradlew :presentation:compileDebugKotlinAndroid -PcomposeCompilerReports=true
// Reports will be in: build/compose_compiler/
composeCompiler {
    // Enable stability configuration file for marking external classes as stable
    stabilityConfigurationFiles.add(rootProject.layout.projectDirectory.file("compose_stability_config.conf"))
    
    // Generate reports only when explicitly requested (to avoid slowing down normal builds)
    if (project.findProperty("composeCompilerReports") == "true") {
        reportsDestination = layout.buildDirectory.dir("compose_compiler")
        metricsDestination = layout.buildDirectory.dir("compose_compiler")
    }
}

kotlin {
    androidLibrary {
        namespace = "ireader.presentation"
        compileSdk {
            version = release(ProjectConfig.compileSdk) {
                minorApiLevel = ProjectConfig.compileSdkMinor
            }
        }
        minSdk = ProjectConfig.minSdk
        
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget(ProjectConfig.androidJvmTarget.toString()))
        }
    }
    
    jvm("desktop") {
        compilations {
            all {
                compileTaskProvider.configure {
                    compilerOptions {
                        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget(ProjectConfig.desktopJvmTarget.toString()))
                    }
                }
            }
        }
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
                implementation(project(Modules.sourceApi))
                implementation(project(Modules.data))
                api(project(Modules.commonResources))


                api(compose.foundation)
                api(compose.runtime)
                api(compose.animation)
                implementation(compose.animationGraphics)
                implementation(compose.materialIconsExtended)
                api(compose.ui)
                api(compose.components.resources)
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
                implementation(libs.ktor.core.android)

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
                implementation("com.google.guava:guava:33.8.0-android")
                
                // Preview only available on Android/Desktop
                api(compose.preview)
                @OptIn(org.jetbrains.compose.ExperimentalComposeLibrary::class)
                implementation(compose.uiTest)
            }
        }
        val desktopMain by getting {
            kotlin.srcDir("./src/jvmMain/kotlin")
            dependencies {
                api(compose.desktop.currentOs)
                api(libs.kotlinx.coroutines.swing)
                // Preview only available on Android/Desktop
                api(compose.preview)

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
                    // iOS-specific dependencies if needed
                }
            }
        }
    }
}




