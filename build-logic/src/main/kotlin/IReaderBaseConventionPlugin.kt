import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import org.jetbrains.kotlin.gradle.tasks.KotlinNativeCompile

/**
 * Base convention plugin applied to every IReader module.
 * Replaces the previous root `allprojects {}` and `subprojects {}` blocks so the build
 * is compatible with Gradle Project Isolation.
 */
class IReaderBaseConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        val requestedTaskNames = gradle.startParameter.taskNames

        val explicitlyRunningDetekt = requestedTaskNames.any { it.contains("detekt", ignoreCase = true) }
        val skipDetekt = !explicitlyRunningDetekt && (
            providers.environmentVariable("SKIP_DETEKT").orNull
                ?: providers.gradleProperty("SKIP_DETEKT").orNull
            )?.equals("true", ignoreCase = true) == true
        if (skipDetekt) {
            tasks.matching { it.name.contains("detekt", ignoreCase = true) }.configureEach {
                enabled = false
            }
        }

        val explicitlyRunningTests = requestedTaskNames.any { it.contains("test", ignoreCase = true) }
        val skipTests = !explicitlyRunningTests && (
            providers.environmentVariable("SKIP_TESTS").orNull
                ?: providers.gradleProperty("SKIP_TESTS").orNull
            )?.equals("true", ignoreCase = true) == true
        if (skipTests) {
            tasks.matching { it.name.startsWith("test") && !it.name.contains("compile", ignoreCase = true) }.configureEach {
                enabled = false
            }
        }

        tasks.withType<KotlinCompile>().configureEach {
            compilerOptions {
                jvmTarget.convention(JvmTarget.fromTarget(ProjectConfig.desktopJvmTarget.toString()))
                freeCompilerArgs.addAll(
                    "-Xexpect-actual-classes",
                    "-opt-in=kotlin.RequiresOptIn",
                )
            }
        }

        tasks.withType<KotlinNativeCompile>().configureEach {
            compilerOptions {
                freeCompilerArgs.addAll("-Xexpect-actual-classes")
            }
        }

        tasks.withType<KotlinCompilationTask<*>>().configureEach {
            compilerOptions {
                progressiveMode.set(false)
                allWarningsAsErrors.set(false)
            }
        }
    }
}
