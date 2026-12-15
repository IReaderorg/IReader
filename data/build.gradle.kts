plugins {
    id("ireader.kmp.library")
    kotlin("plugin.serialization")
    id(libs.plugins.sqldelight.get().pluginId)
    id(libs.plugins.buildkonfig.get().pluginId)
}

kotlin {
    android {
        namespace = "ireader.data"
        
        packaging {
            resources.excludes.addAll(
                listOf(
                    "LICENSE.txt",
                    "META-INF/LICENSE",
                    "META-INF/LICENSE.txt",
                    "META-INF/README.md",
                    "META-INF/AL2.0",
                    "META-INF/LGPL2.1",
                    "**/attach_hotspot_windows.dll",
                    "META-INF/licenses/ASM",
                    "META-INF/*",
                    "META-INF/gradle/incremental.annotation.processors"
                )
            )
        }
    }
    
    // iOS targets (auto-enabled on macOS / publish, or pass -PenableIos=true)
    if (BuildTargets.isIosEnabled(project)) {
        listOf(
            iosArm64(),
            iosSimulatorArm64()
        ).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = "data"
                isStatic = true
            }
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(project(Modules.coreApi))
                implementation(project(Modules.sourceApi))
                implementation(project(Modules.domain))
                implementation(project(Modules.commonResources))
                implementation(kotlinx.serialization.json)
                implementation(libs.sqldelight.runtime)
                implementation(libs.sqldelight.coroutines)

                implementation(libs.koin.core)
                implementation(libs.ksoup)
                implementation(kotlinx.datetime)
                // Common Ktor dependencies (platform-agnostic)
                implementation(libs.ktor.core)
                implementation(libs.ktor.contentNegotiation)
                implementation(libs.ktor.contentNegotiation.kotlinx)
                // Ktor compression for network optimization
                implementation(libs.ktor.client.encoding)
                
                // Supabase
                implementation(libs.bundles.supabase)
            }
        }
        
        commonTest {
            dependencies {
                implementation(kotlin("test"))
                implementation(libs.sqldelight.runtime)
                implementation(libs.coroutines.test)
                implementation(libs.test.truth)
                implementation(libs.mock)
                implementation(project(Modules.coreApi))
            }
        }
        
        androidMain {
            dependencies {
                // Platform-specific Ktor engine (OkHttp)
                implementation(libs.ktor.okhttp)
                
                // SQLDelight Android-specific dependencies
                implementation(libs.sqldelight.android.paging)
                
                // APK parser (for Tsundoku icon extraction from local APKs)
                implementation(libs.apk.parser)
                
                implementation(androidx.core)
                implementation(libs.requerySqlite)
                implementation(libs.sqldelight.android)
                implementation(libs.androidSqlite)
                implementation(androidx.biometric)
                
                // Encrypted SharedPreferences for secure token storage
                implementation(androidx.security.crypto)
                
                // Google Sign-In for Google Drive OAuth
                implementation(libs.play.services.auth)
                implementation(libs.google.api.client.android.get().toString()) {
                    exclude(group = "org.apache.httpcomponents")
                }
                implementation(libs.google.api.services.drive.get().toString()) {
                    exclude(group = "org.apache.httpcomponents")
                }
                
                // OkHttp TLS for lightweight self-signed X.509 certificate generation (~50KB vs ~10MB BouncyCastle)
                implementation(libs.okhttp.tls)
                
                // Tsundoku extensions rely on the host to supply the JSON/Okio bridge.
                runtimeOnly(kotlinx.serialization.okio)
                implementation(libs.injekt)
            }
        }
        
        getByName("desktopMain") {
            kotlin.srcDir("./src/jvmMain/kotlin")
            dependencies {
                // android-compat provides: Android stubs, source-api, Injekt bridge, OkHttp, Jsoup, RxJava
                implementation(project(":android-compat"))
                
                // Same runtime contract as the Android extension loader.
                runtimeOnly(kotlinx.serialization.okio)
                implementation(libs.injekt)
                
                // Platform-specific Ktor engine
                implementation(libs.ktor.okhttp)
                
                implementation(libs.sqldelight.jvm)
                implementation(libs.apk.parser)

                implementation(libs.dex2jar.translator)
                implementation(libs.dex2jar.tools)
                
                // JmDNS for mDNS service discovery on Desktop
                implementation(libs.jmdns)
                
                // OkHttp TLS for lightweight self-signed X.509 certificate generation (~50KB vs ~10MB BouncyCastle)
                implementation(libs.okhttp.tls)
            }
        }
        
        getByName("desktopTest") {
            dependencies {
                implementation(kotlin("test"))
                implementation(libs.sqldelight.jvm)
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
                    // Platform-specific Ktor engine
                    implementation(libs.ktor.client.darwin)

                    implementation(libs.sqldelight.native)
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

sqldelight {
    databases {
        create("Database") {
            packageName.set("ir.kazemcodes.infinityreader")
            schemaOutputDirectory = file("src/commonMain/sqldelight/databases")
            dialect("app.cash.sqldelight:sqlite-3-24-dialect:${libs.versions.sqldelight.get()}")
            verifyMigrations = false
            migrationOutputDirectory = file("src/commonMain/sqldelight/migrations")
            deriveSchemaFromMigrations = false
            srcDirs(file("src/commonMain/sqldelight"))
        }
    }
}




buildkonfig {
    packageName = "ireader.data"
    exposeObjectWithName = "BuildConfig"
    
    defaultConfigs {
        // Debug flag - true for debug builds, false for release
        buildConfigField(com.codingfeline.buildkonfig.compiler.FieldSpec.Type.BOOLEAN, "DEBUG", "${!gradle.startParameter.taskNames.any { it.contains("release", ignoreCase = true) }}")
    }
}
