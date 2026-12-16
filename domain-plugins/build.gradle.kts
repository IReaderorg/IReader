plugins {
    id("ireader.kmp.library")
    kotlin("plugin.serialization")
}

kotlin {
    android {
        namespace = "ireader.domain.plugins"
    }

    if (BuildTargets.isIosEnabled(project)) {
        listOf(
            iosArm64(),
            iosSimulatorArm64()
        ).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = "domainPlugins"
                isStatic = true
            }
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                api(project(Modules.domainModels))
                implementation(project(Modules.commonResources))
                implementation(libs.compose.runtime)
                implementation(libs.ktor.core)
                implementation(libs.ktor.contentNegotiation)
                implementation(libs.ktor.contentNegotiation.kotlinx)
                implementation(libs.ksoup)
                implementation(libs.okio)
                implementation(kotlinx.datetime)
                implementation(kotlinx.serialization.json)
                api(libs.koin.core)
            }
        }

        androidMain {
            dependencies {
                implementation(libs.ktor.okhttp)
                implementation(androidx.core)
                implementation(androidx.work.runtime)
            }
        }

        getByName("desktopMain") {
            dependencies {
                implementation(libs.ktor.okhttp)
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
                dependencies {
                    implementation(libs.ktor.client.darwin)
                }
            }
        }
    }
}
