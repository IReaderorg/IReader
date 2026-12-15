plugins {
    id("ireader.base")
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.serialization")
}

kotlin {
    jvmToolchain(ProjectConfig.toolChain)
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget(ProjectConfig.desktopJvmTarget.toString()))
    }
}

tasks.withType<JavaCompile>().configureEach {
    sourceCompatibility = ProjectConfig.desktopJvmTarget.toString()
    targetCompatibility = ProjectConfig.desktopJvmTarget.toString()
}

// Disable the default compileJava — the massive AOSP stubs can't compile under javac.
// We use a separate "stubs" sourceSet that only compiles the critical minimal types.
tasks.named("compileJava") {
    enabled = false
}

// The stubs sourceSet produces .class files for the types downstream modules need.
// Kotlinc reads ALL Java sources via kotlin.srcDir for type resolution.
sourceSets {
    create("stubs") {
        java {
            srcDir("src/main/java")
            include("android/app/Application.java")
            include("android/content/Context.java")
            include("android/content/ContextWrapper.java")
            include("android/content/SharedPreferences.java")
            include("android/content/NoOpSharedPreferences.java")
            include("android/content/ContentResolver.java")
            include("android/os/Parcelable.java")
            include("android/os/Parcel.java")
            include("android/os/IBinder.java")
            include("android/os/UserHandle.java")
            include("android/net/Uri.java")
            include("android/annotation/*.java")
            include("android/util/Log.java")
            include("androidx/preference/*.java")
        }
    }
}

tasks.named<JavaCompile>("compileStubsJava") {
    sourceCompatibility = ProjectConfig.desktopJvmTarget.toString()
    targetCompatibility = ProjectConfig.desktopJvmTarget.toString()
}

// Include all Java sources for kotlinc type resolution
sourceSets.named("main") {
    kotlin.srcDir("src/main/java")
}

// Make the stubs .class files available to downstream via the main output
tasks.named("classes") {
    dependsOn("compileStubsJava")
}

// Add stubs output to the main jar
tasks.named<Jar>("jar") {
    from(sourceSets["stubs"].output)
}

dependencies {
    // Kotlin stdlib + coroutines
    implementation(kotlinx.stdlib)
    implementation(kotlinx.coroutines.core)
    implementation(kotlinx.serialization.json)

    // XML pull parser
    compileOnly(libs.xmlpull)

    // APK parser
    compileOnly(libs.apk.parser)

    // AndroidX annotations
    compileOnly(libs.androidx.annotation)

    // ICU4J for SimpleDateFormat (Android-compatible)
    implementation(libs.icu4j)

    // Jsoup (for HTML parsing in extensions)
    implementation(libs.jsoup)

    // Koin (DI framework - used by Suwayomi compat code)
    implementation(libs.koin.core)

    // RxJava 1 (required by Tachiyomi/Tsundoku extensions)
    implementation(libs.rxjava)

    // KotlinLogging
    implementation(libs.kotlin.logging.jvm)

    // dex2jar (APK to JAR conversion)
    implementation(libs.dex2jar.translator)
    implementation(libs.dex2jar.tools)

    // multiplatform-settings (SharedPreferences impl for Desktop)
    implementation(libs.multiplatform.settings)

    // typesafe-config + config4k (Configuration system)
    implementation(libs.typesafe.config)
    implementation(libs.config4k)

    // kotlin-reflect (used by KcefWebViewProvider)
    implementation(kotlin("reflect"))
}

// Skip detekt/ktlint for compat module
tasks.matching { it.name.startsWith("detekt") || it.name.startsWith("ktlint") }.configureEach { enabled = false }
