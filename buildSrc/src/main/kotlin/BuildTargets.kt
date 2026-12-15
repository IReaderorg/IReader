import org.gradle.api.Project

/**
 * Centralized target-gating flags for faster local KMP configuration and compilation.
 *
 * - iOS targets: enabled automatically on macOS, during publishing, or with `-PenableIos=true`.
 *   Disabled on Windows/Linux local dev builds where Apple targets cannot compile.
 * - JS target (`:source-api`): enabled automatically in CI, during publishing, or with `-PenableJs=true`.
 *   Disabled on local Android/Desktop dev builds to avoid Node.js/Yarn/JS task overhead.
 */
object BuildTargets {
    private val isMacOs: Boolean
        get() = System.getProperty("os.name").lowercase().contains("mac")

    private fun isPublishTask(project: Project): Boolean =
        project.gradle.startParameter.taskNames.any { it.contains("publish", ignoreCase = true) }

    fun isIosEnabled(project: Project): Boolean {
        val explicit = project.providers.gradleProperty("enableIos").orNull
        if (explicit != null) return explicit.equals("true", ignoreCase = true)
        return isMacOs || isPublishTask(project)
    }

    fun isJsEnabled(project: Project): Boolean {
        val explicit = project.providers.gradleProperty("enableJs").orNull
        if (explicit != null) return explicit.equals("true", ignoreCase = true)
        val isCi = project.providers.environmentVariable("CI").orNull.equals("true", ignoreCase = true)
        return isCi || isPublishTask(project)
    }
}
