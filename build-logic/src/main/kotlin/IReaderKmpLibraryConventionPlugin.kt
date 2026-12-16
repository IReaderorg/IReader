import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Shared Kotlin Multiplatform library convention plugin (Android + Desktop JVM + optional iOS).
 * Eliminates repeated compileSdk / minSdk / jvmTarget boilerplate across all KMP library modules.
 */
class IReaderKmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("ireader.base")
        pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        pluginManager.apply("com.android.kotlin.multiplatform.library")
        pluginManager.apply("org.jetbrains.kotlinx.kover")

        extensions.configure<KotlinMultiplatformExtension> {
            extensions.configure<KotlinMultiplatformAndroidLibraryTarget>("android") {
                compileSdk {
                    version = release(ProjectConfig.compileSdk) {
                        minorApiLevel = ProjectConfig.compileSdkMinor
                    }
                }
                minSdk = ProjectConfig.minSdk
                withHostTest {}
                compilerOptions {
                    jvmTarget.set(JvmTarget.fromTarget(ProjectConfig.androidJvmTarget.toString()))
                }
            }

            jvm("desktop") {
                compilations.all {
                    compileTaskProvider.configure {
                        compilerOptions {
                            jvmTarget.convention(JvmTarget.fromTarget(ProjectConfig.desktopJvmTarget.toString()))
                        }
                    }
                }
            }
        }
    }
}
