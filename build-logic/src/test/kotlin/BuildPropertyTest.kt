import org.gradle.testkit.runner.GradleRunner
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class BuildPropertyTest {
    @get:Rule val project = TemporaryFolder()

    @Test
    fun `only changes to the selected property invalidate the configuration cache`() {
        project.newFile("settings.gradle").writeText("rootProject.name = 'test-property'")
        project.newFile("build.gradle").writeText(
            """
            plugins { id 'ireader.base' apply false }
            def theme = BuildPropertyKt.rootFileProperty(project, 'fixture.properties', 'theme') ?: 'missing'
            tasks.register('readTheme') {
                inputs.property('theme', theme)
                doLast { println("selected=" + theme) }
            }
            """.trimIndent(),
        )
        val config = project.newFile("fixture.properties")
        val runner = GradleRunner.create().withProjectDir(project.root).withPluginClasspath()
            .withArguments("readTheme", "--offline", "--configuration-cache")

        config.writeText("theme=blue\nother=1")
        assertTrue(runner.build().output.contains("selected=blue"))
        config.writeText("theme=blue\nother=2")
        assertTrue(runner.build().output.contains("Reusing configuration cache"))
        config.writeText("theme=green\nother=2")
        assertTrue(runner.build().output.contains("selected=green"))
        config.delete()
        assertTrue(runner.build().output.contains("selected=missing"))
        config.writeText("theme=gold")
        assertTrue(runner.build().output.contains("selected=gold"))
    }
}
