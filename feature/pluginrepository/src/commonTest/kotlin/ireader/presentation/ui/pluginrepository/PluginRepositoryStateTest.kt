package ireader.presentation.ui.pluginrepository

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PluginRepositoryStateTest {

    @Test
    fun `plugin repository defaults and update flags behave consistently`() {
        val repo = PluginRepository(
            id = 1L,
            url = "https://plugins.ireader.example/index.json",
            name = "Official",
            isOfficial = true,
            pluginCount = 12,
        )
        val entry = PluginEntry(
            id = "com.example.tts",
            name = "Voice Pack",
            version = "2.0.0",
            versionCode = 200,
            description = "TTS plugin",
            author = "IReader",
            type = "TTS",
            downloadUrl = "https://plugins.ireader.example/voice.jar",
            isInstalled = true,
            installedVersion = "1.0.0",
            hasUpdate = true,
        )
        val state = PluginRepositoryState(repositories = listOf(repo))

        assertEquals(1, state.repositories.size)
        assertTrue(state.repositories.single().enabled)
        assertTrue(state.repositories.single().isOfficial)
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertTrue(entry.hasUpdate)
        assertEquals("1.0.0", entry.installedVersion)
    }
}
