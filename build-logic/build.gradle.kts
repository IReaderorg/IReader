plugins {
    `kotlin-dsl`
    kotlin("plugin.serialization") version embeddedKotlinVersion
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-gradle-plugin:${kotlinx.versions.kotlin.get()}")
    implementation("org.jetbrains.kotlin:compose-compiler-gradle-plugin:${kotlinx.versions.kotlin.get()}")
    implementation("org.jetbrains.compose:compose-gradle-plugin:${libs.versions.composeGradle.get()}")
    implementation("org.jetbrains.kotlinx:kover-gradle-plugin:${libs.versions.kover.get()}")
    implementation(libs.gradle.tools)
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")

    testImplementation(libs.test.junit4)
}

gradlePlugin {
    plugins {
        register("ireaderBase") {
            id = "ireader.base"
            implementationClass = "IReaderBaseConventionPlugin"
        }
        register("ireaderKmpLibrary") {
            id = "ireader.kmp.library"
            implementationClass = "IReaderKmpLibraryConventionPlugin"
        }
        register("ireaderKmpCompose") {
            id = "ireader.kmp.compose"
            implementationClass = "IReaderKmpComposeConventionPlugin"
        }
        register("ireaderDesktopPackaging") {
            id = "ireader.desktop.packaging"
            implementationClass = "IReaderDesktopPackagingConventionPlugin"
        }
    }
}
