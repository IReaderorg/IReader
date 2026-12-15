

plugins {
    kotlin("multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.dokka")
    kotlin("plugin.serialization")
    `maven-publish`
    signing
    id("com.gradleup.nmcp")
}

configurations.configureEach {
    exclude(group = "androidx.compose.runtime")
}

kotlin {
    androidLibrary {
        namespace = "ireader.source.api"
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
                baseName = "sourceApi"
                isStatic = true
            }
        }
    }

    // JS target for iOS JavaScriptCore runtime (auto-enabled in CI / publish, or pass -PenableJs=true)
    if (BuildTargets.isJsEnabled(project)) {
        js(IR) {
            browser {
                webpackTask {
                    mainOutputFileName = "source-api.js"
                }
            }
            binaries.library()

            // Generate TypeScript declarations for better interop
            generateTypeScriptDefinitions()
        }
    }

    sourceSets {
         commonMain {
            dependencies {
                api(kotlinx.coroutines.core)
                api(kotlinx.stdlib)
                api(kotlinx.datetime)
                api(kotlinx.serialization.json)
                api(libs.ktor.core)
                api(libs.ktor.contentNegotiation)
                api(libs.ktor.contentNegotiation.kotlinx)
                // Ksoup - KMP-compatible HTML parser (replaces Jsoup for iOS)
                api(libs.ksoup)
                api(libs.ksoup.network)
                // Kermit logging - exposed as API for consumers
                api(libs.kermit)
                // Koin for DI
                api(libs.koin.core)
            }
        }
         androidMain {
            dependencies {
                // Platform-specific Ktor engines and JVM-only serialization
                api(libs.ktor.okhttp)
                api(libs.ktor.core.android)
                api(libs.okhttp.brotli)
                api(libs.okhttp.zstd)
                implementation(libs.ktor.contentNegotiation.gson)
                
                implementation(androidx.core)
                
                // Tsundoku extension support
                implementation("io.reactivex:rxjava:1.3.8")
                implementation("com.github.mihonapp:injekt:91edab2317")
                implementation(libs.jsoup)
            }
        }
        
        val desktopMain by getting {
            kotlin.srcDir("./src/jvmMain/kotlin")
            dependencies {
                // Platform-specific Ktor engine and JVM-only serialization
                api(libs.ktor.okhttp)
                api(libs.okhttp.brotli)
                api(libs.okhttp.zstd)
                implementation(libs.ktor.contentNegotiation.gson)
                
                // android-compat provides Android API stubs for Desktop
                implementation(project(":android-compat"))
                
                // Tsundoku extension support
                implementation("io.reactivex:rxjava:1.3.8")
                implementation("com.github.mihonapp:injekt:91edab2317")
                implementation(libs.jsoup)
            }
        }
        
        val desktopTest by getting {
            dependencies {
                implementation(libs.mock)
            }
        }
        
        // JS source set for iOS JavaScriptCore runtime
        if (BuildTargets.isJsEnabled(project)) {
            getByName("jsMain") {
                dependencies {
                    api(libs.ktor.client.js)
                }
            }

            getByName("jsTest") {
                dependencies {
                    implementation(kotlin("test"))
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
                    api(libs.ktor.core)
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
        
        commonTest {
            dependencies {
                implementation(kotlin("test"))
                implementation(libs.coroutines.test)
                // Ktor mock engine for HTTP testing (matching project Ktor version 3.3.2)
                implementation(libs.ktor.client.mock.v333)
            }
        }
    }
}

// Version for the improved source-api with internal optimizations
val packageVersion = (findProperty("packageVersion") as String?) ?: "1.5.3"


// Create empty javadoc jar for Maven Central requirements
val javadocJar: TaskProvider<Jar> by tasks.registering(Jar::class) {
    archiveClassifier.set("javadoc")
    // Empty javadoc jar - documentation is in the source code
}

afterEvaluate {
    publishing {
        publications {
            withType<MavenPublication> {
                artifact(javadocJar)

                groupId = "io.github.ireaderorg"
                version = packageVersion

                pom {
                    name.set("IReader Source API")
                    description.set("Source API for IReader with improved error handling, validation, and performance")
                    url.set("https://github.com/IReaderorg/IReader")

                    licenses {
                        license {
                            name.set("Mozilla Public License 2.0")
                            url.set("https://www.mozilla.org/en-US/MPL/2.0/")
                        }
                    }

                    developers {
                        developer {
                            id.set("kazemcodes")
                            name.set("kazem.codes")
                            url.set("https://github.com/IReaderorg/IReader")
                        }
                    }

                    scm {
                        connection.set("scm:git:git://github.com/kazemcodes/IReader.git")
                        developerConnection.set("scm:git:ssh://github.com/kazemcodes/IReader.git")
                        url.set("https://github.com/IReaderorg/IReader")
                    }
                }
            }
        }

        repositories {
            // Only add OSSRH repository if credentials are available
            // Support multiple property name variations
            val ossrhUsername = System.getenv("MAVEN_USERNAME")
                ?: findProperty("ossrhUsername") as String?
                ?: findProperty("mavenUsername") as String?
                ?: findProperty("mavenCentralUsername") as String?

            val ossrhPassword = System.getenv("MAVEN_PASSWORD")
                ?: findProperty("ossrhPassword") as String?
                ?: findProperty("mavenPassword") as String?
                ?: findProperty("mavenCentralPassword") as String?

            // Maven Central via new portal (central.sonatype.com)
            // Note: The new portal still supports the legacy OSSRH endpoints
            // Make sure you're using the USER TOKEN from central.sonatype.com
            if (ossrhUsername != null && ossrhPassword != null) {
                maven {
                    name = "OSSRH"
                    val releasesRepoUrl = "https://s01.oss.sonatype.org/service/local/staging/deploy/maven2/"
                    val snapshotsRepoUrl = "https://s01.oss.sonatype.org/content/repositories/snapshots/"
                    setUrl(if (packageVersion.endsWith("SNAPSHOT")) snapshotsRepoUrl else releasesRepoUrl)

                    credentials {
                        username = ossrhUsername
                        password = ossrhPassword
                    }
                }
            }

            // Only add GitHub Packages repository if credentials are available
            // Support multiple property name variations
            val githubActor = System.getenv("GITHUB_ACTOR")
                ?: findProperty("gpr.user") as String?
                ?: findProperty("githubPackagesUsername") as String?

            val githubToken = System.getenv("GITHUB_TOKEN")
                ?: findProperty("gpr.token") as String?
                ?: findProperty("githubPackagesPassword") as String?

            if (githubActor != null && githubToken != null) {
                maven {
                    name = "GitHubPackages"
                    setUrl("https://maven.pkg.github.com/IReaderorg/ireader")
                    credentials {
                        username = githubActor
                        password = githubToken
                    }
                }
            }
        }
    }

    // Configure signing - REQUIRED for Maven Central
    signing {
        // Use GPG signing if available
        val signingKey = findProperty("signing.keyId") as String?
        val signingPassword = findProperty("signing.password") as String?

        if (signingKey != null && signingPassword != null) {
            // GPG signing configured
            sign(publishing.publications)
        } else {
            // Use in-memory signing (for CI/CD or if no GPG key)
            val signingKeyEnv = System.getenv("SIGNING_KEY")
            val signingPasswordEnv = System.getenv("SIGNING_PASSWORD")

            if (signingKeyEnv != null && signingPasswordEnv != null) {
                useInMemoryPgpKeys(signingKeyEnv, signingPasswordEnv)
                sign(publishing.publications)
            }
        }
    }
}

// NMCP publishing configuration for Maven Central Portal
nmcp {
    publishAllPublicationsToCentralPortal {
        username.set(
            (findProperty("mavenCentralUsername") as String?)
                ?: (findProperty("mavenUsername") as String?)
                ?: (findProperty("ossrhUsername") as String?)
                ?: System.getenv("MAVEN_USERNAME")
                ?: ""
        )
        password.set(
            (findProperty("mavenCentralPassword") as String?)
                ?: (findProperty("mavenPassword") as String?)
                ?: (findProperty("ossrhPassword") as String?)
                ?: System.getenv("MAVEN_PASSWORD")
                ?: ""
        )
        publishingType.set("AUTOMATIC")
    }
}

// Fix task dependencies: signing must happen before publishing
tasks.withType<AbstractPublishToMaven>().configureEach {
    dependsOn(tasks.withType<Sign>())
}
