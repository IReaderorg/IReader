
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Properties
import java.util.TimeZone

plugins {
    id("ireader.base")
    id("com.android.application")
    kotlin("plugin.serialization")
    kotlin("plugin.parcelize")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

// Remove x86 and x86_64 if you don't need emulator/tablet support
// This significantly reduces APK size as QuickJS includes native libraries for each ABI
val SUPPORTED_ABIS = setOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
// For production, consider only: setOf("arm64-v8a") for modern devices
// Or: setOf("armeabi-v7a", "arm64-v8a") to support older devices

// Git is needed in your system PATH for these commands to work.
// If it's not installed, you can return a random value as a workaround
// Using providers for lazy evaluation to support configuration cache
fun getGitOutput(vararg command: String): Provider<String> {
    return providers.exec {
        commandLine(*command)
        isIgnoreExitValue = true
    }.standardOutput.asText.map { 
        it.trim().takeIf { text -> text.isNotEmpty() } ?: "unknown" 
    }.orElse("unknown")
}

val gitCommitCount: Provider<String> = getGitOutput("git", "rev-list", "--count", "HEAD")
val gitCommitSha: Provider<String> = getGitOutput("git", "rev-parse", "--short", "HEAD")

// Detect if this is a release or preview build
val isReleaseBuild: Boolean = gradle.startParameter.taskNames.any { taskName ->
    taskName.contains("release", ignoreCase = true) ||
    taskName.contains("preview", ignoreCase = true)
}

// Only compute build time for release builds to avoid cache invalidation on every debug build
val currentBuildTime: String by lazy {
    if (isReleaseBuild) {
        val df = SimpleDateFormat("yyyy-MM-dd'T'HH:mm'Z'")
        df.timeZone = TimeZone.getTimeZone("UTC")
        df.format(Date())
    } else {
        "dev-build"
    }
}

// Load local.properties for local development
val localProperties = Properties().apply {
    val localPropertiesFile = isolated.rootProject.projectDirectory.file("local.properties").asFile
    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use { load(it) }
    }
}

// Helper function to get property with fallback chain:
// 1. Environment variable
// 2. local.properties (for local dev)
// 3. gradle.properties (for CI/CD if needed)
// 4. Empty string
fun getConfigProperty(envVar: String, propertyKey: String): String {
    return System.getenv(envVar)
        ?: localProperties.getProperty(propertyKey)
        ?: project.findProperty(propertyKey) as? String
        ?: ""
}

// Build the independently installable E-Ink edition with :android:assembleFdroidDebug -Peink=true.
val eInkEdition = providers.gradleProperty("eink").orNull.toBoolean()
// Optional single-ABI filter for local debug builds: e.g. -PdevAbi=arm64-v8a or -PdevAbi=x86_64
val devAbi = providers.gradleProperty("devAbi").orNull?.trim().orEmpty()
val enableAbiSplits = isReleaseBuild || providers.gradleProperty("enableAbiSplits").orNull.equals("true", ignoreCase = true)

val googleFlavors = listOf("standard", "dev")

android {
    namespace = "org.ireader.app"
    compileSdk {
        version = release(ProjectConfig.compileSdk) {
            minorApiLevel = ProjectConfig.compileSdkMinor
        }
    }
    defaultConfig {
        applicationId = ProjectConfig.applicationId
        manifestPlaceholders["appLabel"] = "IReader"
        buildConfigField("boolean", "E_INK", "false")
        minSdk = ProjectConfig.minSdk
        targetSdk = ProjectConfig.targetSdk
        versionCode = ProjectConfig.versionCode
        versionName = ProjectConfig.versionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        // Native multidex is enabled automatically when minSdk >= 21 (minSdk = 26)
        // Only apply ndk.abiFilters when splits.abi is disabled (local debug builds with -PdevAbi=arm64-v8a)
        if (!enableAbiSplits && devAbi.isNotEmpty()) {
            ndk {
                abiFilters += devAbi.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            }
        }
    }
    packaging {
        resources.excludes.addAll(
            listOf(
                "META-INF/DEPENDENCIES",
                "LICENSE.txt",
                "META-INF/LICENSE*",
                "META-INF/license/**",
                "META-INF/licenses/**",
                "META-INF/NOTICE*",
                "META-INF/notice/**",
                "META-INF/README*",
                "META-INF/DISCLAIMER*",
                "META-INF/*.txt",
                "META-INF/*.md",
                "META-INF/*.kotlin_module",
                "META-INF/*.version",
                // Additional exclusions to reduce size
                "META-INF/*.properties",
                "META-INF/INDEX.LIST",
                "META-INF/io.netty.versions.properties",
                "META-INF/native-image/**",
                "META-INF/native/**",
                "META-INF/AL2.0",
                "META-INF/LGPL2.1",
                "**/*.proto",
                "okhttp3/internal/publicsuffix/*",
                "kotlin/**",
                "DebugProbesKt.bin"
            )
        )
        // Use JNI libraries compression
        jniLibs {
            useLegacyPackaging = false
        }
    }
    buildFeatures {
        // Disable some unused things
        aidl = false
        shaders = false
        buildConfig = true
        compose = true
    }
    splits {
        abi {
            // Only split APKs for release/preview builds (or when -PenableAbiSplits=true)
            // Avoids building 4 separate APKs on every local debug build
            isEnable = enableAbiSplits
            reset()
            include(*SUPPORTED_ABIS.toTypedArray())
            // Set to false to reduce universal APK size
            // Users should download architecture-specific APKs
            isUniversalApk = false
        }
    }
    
    bundle {
        language {
            // Enable language splits to reduce bundle size
            enableSplit = true
        }
        density {
            // Enable density splits for different screen densities
            enableSplit = true
        }
        abi {
            // Enable ABI splits in bundle
            enableSplit = true
        }
    }
    lint {
        disable.addAll(listOf("MissingTranslation", "ExtraTranslation"))
        abortOnError = false
        checkReleaseBuilds = false
    }


    defaultConfig {
        // Only include dynamic values for release builds to enable caching for debug builds
        if (isReleaseBuild) {
            buildConfigField("String", "COMMIT_COUNT", "\"${gitCommitCount.get()}\"")
            buildConfigField("String", "COMMIT_SHA", "\"${gitCommitSha.get()}\"")
            buildConfigField("String", "BUILD_TIME", "\"${currentBuildTime}\"")
        } else {
            // Use static values for debug builds to enable caching
            buildConfigField("String", "COMMIT_COUNT", "\"dev\"")
            buildConfigField("String", "COMMIT_SHA", "\"dev\"")
            buildConfigField("String", "BUILD_TIME", "\"dev-build\"")
        }
        buildConfigField("boolean", "INCLUDE_UPDATER", "false")
        buildConfigField("boolean", "PREVIEW", "false")
        buildConfigField("String", "VERSION_NAME", "\"${ProjectConfig.versionName}\"")
        buildConfigField("int", "VERSION_CODE", "${ProjectConfig.versionCode}")
        
        // Supabase configuration with fallback chain: env vars -> local.properties -> gradle.properties
        buildConfigField("String", "SUPABASE_URL", "\"${getConfigProperty("SUPABASE_URL", "supabase.url")}\"")
        buildConfigField("String", "SUPABASE_ANON_KEY", "\"${getConfigProperty("SUPABASE_ANON_KEY", "supabase.anon.key")}\"")
        buildConfigField("String", "SUPABASE_BOOKS_URL", "\"${getConfigProperty("SUPABASE_BOOKS_URL", "supabase.books.url")}\"")
        buildConfigField("String", "SUPABASE_BOOKS_KEY", "\"${getConfigProperty("SUPABASE_BOOKS_KEY", "supabase.books.key")}\"")
        buildConfigField("String", "SUPABASE_PROGRESS_URL", "\"${getConfigProperty("SUPABASE_PROGRESS_URL", "supabase.progress.url")}\"")
        buildConfigField("String", "SUPABASE_PROGRESS_KEY", "\"${getConfigProperty("SUPABASE_PROGRESS_KEY", "supabase.progress.key")}\"")
        buildConfigField("String", "SUPABASE_REVIEWS_URL", "\"${getConfigProperty("SUPABASE_REVIEWS_URL", "supabase.reviews.url")}\"")
        buildConfigField("String", "SUPABASE_REVIEWS_KEY", "\"${getConfigProperty("SUPABASE_REVIEWS_KEY", "supabase.reviews.key")}\"")
        buildConfigField("String", "SUPABASE_COMMUNITY_URL", "\"${getConfigProperty("SUPABASE_COMMUNITY_URL", "supabase.community.url")}\"")
        buildConfigField("String", "SUPABASE_COMMUNITY_KEY", "\"${getConfigProperty("SUPABASE_COMMUNITY_KEY", "supabase.community.key")}\"")
        
        // Google Drive backup configuration
        buildConfigField("String", "GOOGLE_DRIVE_CLIENT_ID", "\"${getConfigProperty("GOOGLE_DRIVE_CLIENT_ID", "google.drive.client.id")}\"")
    }
    dependenciesInfo {
        includeInApk = false
    }

    // Signing configuration for release builds
    signingConfigs {
        create("release") {
            // For local development: use local.properties
            // For CI: use environment variables
            val keystorePath = getConfigProperty("KEYSTORE_FILE", "keystore.file")
            val keystorePass = getConfigProperty("KEYSTORE_PASSWORD", "keystore.password")
            val keyAliasName = getConfigProperty("KEY_ALIAS", "key.alias")
            val keyPass = getConfigProperty("KEY_PASSWORD", "key.password")
            
            if (keystorePath.isNotEmpty() && File(keystorePath).exists()) {
                storeFile = File(keystorePath)
                storePassword = keystorePass
                keyAlias = keyAliasName
                keyPassword = keyPass
            } else if (keystorePath.isNotEmpty()) {
                // Try relative to project root
                val relativeFile = isolated.rootProject.projectDirectory.file(keystorePath).asFile
                if (relativeFile.exists()) {
                    storeFile = relativeFile
                    storePassword = keystorePass
                    keyAlias = keyAliasName
                    keyPassword = keyPass
                }
            }
        }
    }

    buildTypes {
        named("debug") {
            // Keep static suffix for debug builds to preserve Gradle build & configuration cache
            versionNameSuffix = if (isReleaseBuild) "-${gitCommitCount.get()}" else "-dev"
            applicationIdSuffix = ".debug"
            extra["enableCrashlytics"] = false
            extra["alwaysUpdateBuildId"] = false
            isCrunchPngs = false
            
            // Disable resource optimization for faster debug builds
            isMinifyEnabled = false
            isShrinkResources = false
        }
        named("release") {
            isShrinkResources = true
            isMinifyEnabled = true
            proguardFiles("proguard-android-optimize.txt", "proguard-rules.pro")
            
            // Use release signing config if available, otherwise fall back to debug for local testing
            signingConfig = if (signingConfigs.getByName("release").storeFile != null) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
            
            // Additional optimizations for size reduction
            ndk {
                debugSymbolLevel = "NONE"
            }
        }
        create("preview") {
            initWith(getByName("release"))
            buildConfigField("boolean", "PREVIEW", "true")

            val debugType = getByName("debug")
            signingConfig = debugType.signingConfig
            versionNameSuffix = debugType.versionNameSuffix
            applicationIdSuffix = ".preview"
            matchingFallbacks.add("release")
        }
    }
    flavorDimensions.add("default")

    productFlavors {
        create("standard") {
            buildConfigField("boolean", "INCLUDE_UPDATER", "true")
            dimension = "default"
            // Use default variant from library modules that don't have flavors
            matchingFallbacks += listOf("release")
        }
        create("fdroid") {
            buildConfigField("boolean", "INCLUDE_UPDATER", "false")
            if (eInkEdition) {
                applicationIdSuffix = ".eink"
                manifestPlaceholders["appLabel"] = "IReader E-Ink"
                buildConfigField("boolean", "E_INK", "true")
            }
            dimension = "default"
            // Use default variant from library modules that don't have flavors
            matchingFallbacks += listOf("release")
        }
        create("dev") {
            androidResources {
                localeFilters += listOf("en")
            }
            dimension = "default"
            // Use default variant from library modules that don't have flavors
            matchingFallbacks += listOf("release")
        }
    }
    sourceSets {
        getByName("preview").res.directories.add("src/debug/res")
        for (flavor in googleFlavors) {
            getByName(flavor).kotlin.directories.add("src/google/kotlin")
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility(ProjectConfig.androidJvmTarget)
        targetCompatibility(ProjectConfig.androidJvmTarget)
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget(ProjectConfig.androidJvmTarget.toString()))
            freeCompilerArgs.addAll(
                "-Xexpect-actual-classes"
            )
        }
    }
}


// Force consistent androidx.test versions to avoid resolution conflicts
// between runtime and androidTest classpaths (needed for API 35+ espresso fix)
configurations.configureEach {
    resolutionStrategy {
        force("androidx.test:runner:1.7.0")
        force("androidx.test:core:1.7.0")
        force("androidx.test.espresso:espresso-core:3.7.0")
        force("androidx.test.ext:junit:1.3.0")
    }
}

dependencies {
    implementation(libs.androidx.ui.text)
    add("coreLibraryDesugaring", libs.desugarJdkLibs)
    implementation(androidx.emoji)
    implementation(androidx.appCompat)
    implementation(androidx.core)

    implementation(androidx.media)

    implementation(libs.core.splashscreen)
    implementation(libs.profileinstaller)
    implementation(composeLib.material3)
    implementation(project(Modules.coreIcons))

    implementation(libs.coil.core)
    implementation(composeLib.compose.googlFonts)
    implementation(composeLib.material3.windowsizeclass)
    implementation(libs.navigation.compose)
    implementation(project(Modules.coreApi))
    implementation(project(Modules.sourceApi))
    implementation(project(Modules.data))

    implementation(project(Modules.domain))

    implementation(project(Modules.presentation))
    implementation(project(Modules.commonResources))


    /** Firebase - Excluded from F-Droid builds (fdroid flavor) **/
    "standardImplementation"(platform(libs.firebase.bom))
    "standardImplementation"(libs.firebase.analytic)
    "standardImplementation"(libs.firebase.crashlytics)
    "devImplementation"(platform(libs.firebase.bom))
    "devImplementation"(libs.firebase.analytic)
    "devImplementation"(libs.firebase.crashlytics)
    
    /** Google ML Kit - Excluded from F-Droid builds (fdroid flavor) **/
    "standardImplementation"(libs.googleTranslator)
    "devImplementation"(libs.googleTranslator)

    // Keep Google Drive sign-in and its Play Services dependencies out of F-Droid.
    for (flavor in googleFlavors) {
        "${flavor}Implementation"(libs.play.services.auth)
        "${flavor}Implementation"(libs.google.api.client.android.get().toString()) {
            exclude(group = "org.apache.httpcomponents")
        }
        "${flavor}Implementation"(libs.google.api.services.drive.get().toString()) {
            exclude(group = "org.apache.httpcomponents")
        }
    }
    
    // SimpleStorage and DocumentFile removed - using Okio for file operations
    implementation(libs.permissions)

    /** Coroutine **/
    implementation(kotlinx.coroutines.core)
    implementation(kotlinx.coroutines.android)
    // REMOVED: Duplicate firebase.analytic declarations (already included above)

    implementation(libs.ksoup)
    testImplementation(libs.ktor.core.cio)

    implementation(libs.koin.androidCompose)
    implementation(libs.koin.android)
    implementation(libs.koin.workManager)
    // REMOVED: napier - not used, using custom Log implementation
    implementation(libs.kermit)
    androidTestImplementation(kotlinx.test)
    androidTestImplementation(libs.test.extJunit)
    androidTestImplementation(libs.test.espresso)
    androidTestImplementation(libs.test.testRunner)
    androidTestImplementation(libs.uiautomator)
    androidTestImplementation(libs.test.truth)
    androidTestImplementation(libs.androidx.work.testing)
    androidTestImplementation("androidx.compose.ui:ui-test-junit4:${composeLib.versions.ui.get()}")
    debugImplementation("androidx.compose.ui:ui-test-manifest:${composeLib.versions.ui.get()}")
}
composeCompiler {
    // Use stability configuration file for marking external classes as stable
    stabilityConfigurationFiles.add(isolated.rootProject.projectDirectory.file("compose_stability_config.conf"))
    
    // Generate reports only when explicitly requested
    if (project.findProperty("composeCompilerReports") == "true") {
        reportsDestination.set(layout.buildDirectory.dir("compose_compiler"))
        metricsDestination.set(layout.buildDirectory.dir("compose_compiler"))
    }
}

// Apply Google Services and Firebase Crashlytics plugins conditionally
// Only for standard and dev flavors, excluded for fdroid flavor
// F-Droid policy prohibits proprietary services
val taskRequests = gradle.startParameter.taskRequests.toString()
if (!taskRequests.contains("Fdroid", ignoreCase = true)) {
    apply(plugin = "com.google.gms.google-services")
    apply(plugin = "com.google.firebase.crashlytics")
}
