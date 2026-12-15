

plugins {
    kotlin("multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.dokka")
    kotlin("plugin.serialization")
}

kotlin {
    androidLibrary {
        namespace = "ireader.core"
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
        compilations.all {
            compileTaskProvider.configure {
                compilerOptions {
                    jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget(ProjectConfig.desktopJvmTarget.toString()))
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
                baseName = "core"
                isStatic = true
            }
        }
    }

    sourceSets {
         commonMain {
            dependencies {
                api(project(Modules.commonResources))
                api(project(Modules.sourceApi))
                api(kotlinx.coroutines.core)
                api(kotlinx.stdlib)
                api(kotlinx.datetime)
                api(kotlinx.serialization.json)
                api(libs.ktor.core)
                api(libs.ktor.contentNegotiation)
                api(libs.ktor.contentNegotiation.kotlinx)
                api(libs.okio)
                api(libs.koin.core)
                api(libs.androidx.datastore.core)
                api(libs.androidx.datastore.preferences.core)
                
                // Immutable Collections - Critical for Compose performance (Mihon pattern)
                api(libs.kotlinx.collections.immutable)
                
                // Kermit logging - explicitly included for direct usage in core module
                api(libs.kermit)
            }
        }
        commonTest {
            dependencies {
                implementation(kotlin("test"))
                implementation(libs.coroutines.test)
                // Ktor mock engine for HTTP testing (matching project Ktor version 3.3.2)
                implementation(libs.ktor.client.mock)
            }
        }
         androidMain {
            kotlin.srcDir("./src/jvmMain/kotlin")
            dependencies {
                // JVM-only Ktor serialization
                implementation(libs.ktor.contentNegotiation.gson)
                
                api(androidx.activity) // PlatformFilePicker.setActivity takes a ComponentActivity.
                implementation(androidx.core)
                implementation(androidx.dataStore)
//                implementation(libs.quickjs.android)
                api(libs.ktor.okhttp)
            }
        }
        
        val desktopMain by getting {
            kotlin.srcDir("./src/jvmMain/kotlin")
            dependencies {
                // JVM-only Ktor serialization
                implementation(libs.ktor.contentNegotiation.gson)
                
//                implementation(libs.quickjs.jvm)
                api(libs.ktor.okhttp)
            }
        }
        
        val desktopTest by getting {
            dependencies {
                implementation(libs.mock)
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
                    implementation(libs.ktor.core)
                    implementation(libs.ktor.client.darwin.v333)
                }
            }

            val iosArm64Test = getByName("iosArm64Test")
            val iosSimulatorArm64Test = getByName("iosSimulatorArm64Test")
            create("iosTest") {
                dependsOn(commonTest.get())
                iosArm64Test.dependsOn(this)
                iosSimulatorArm64Test.dependsOn(this)
            }
        }
    }
}
