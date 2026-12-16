import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class GenerateBackupSettingsTaskTest {
    @get:Rule val project = TemporaryFolder()

    @Test
    fun `unrelated edits skip registry scans and changing or removing a constant updates other files`() {
        project.newFile("settings.gradle").writeText("rootProject.name = 'test-settings'")
        project.newFile("build.gradle").writeText(
            """
            plugins { id 'ireader.base' apply false }
            tasks.register('generate', GenerateBackupSettingsTask) {
                sourceFiles.from(fileTree('src') { include '**/*.kt' })
                outputDir.set(layout.buildDirectory.dir('generated'))
            }
            """.trimIndent(),
        )
        val keys = project.newFolder("src", "commonMain").resolve("Keys.kt")
        val other = project.newFolder("src", "desktopMain").resolve("Keys.kt")
        keys.writeText("""object Keys { const val MODE = "dark_mode" }""")
        other.writeText("fun unrelated() = 1")
        project.newFile("src/Preferences.kt").writeText("val mode = prefs.getBoolean(Keys.MODE, false)")
        val runner = GradleRunner.create().withProjectDir(project.root).withPluginClasspath()
            .withArguments("generate", "--offline", "--configuration-cache", "--info")
        fun output() = project.root.resolve("build/generated/ireader/domain/usecases/backup/v2/GeneratedBackupSettings.kt").readText()

        runner.build()
        assertTrue(output().contains("dark_mode"))
        other.writeText("fun unrelated() = 2")
        val edit = runner.build()
        assertTrue(edit.output.contains("Reusing configuration cache"))
        assertTrue(edit.output.contains("[backup-settings] no settings sources changed"))
        keys.writeText("""object Keys { const val MODE = "night_mode" }""")
        runner.build()
        assertTrue(output().contains("night_mode"))
        assertFalse(output().contains("dark_mode"))
        keys.delete()
        runner.build()
        assertFalse(output().contains("night_mode"))
        assertEquals(TaskOutcome.UP_TO_DATE, runner.build().task(":generate")?.outcome)
    }
}
