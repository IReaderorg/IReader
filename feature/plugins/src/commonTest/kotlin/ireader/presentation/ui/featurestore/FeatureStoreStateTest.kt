package ireader.presentation.ui.featurestore

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FeatureStoreStateTest {

    @Test
    fun `default FeatureStoreState starts clean`() {
        val state = FeatureStoreState()
        assertTrue(state.plugins.isEmpty())
        assertTrue(state.filteredPlugins.isEmpty())
        assertTrue(state.availableUpdates.isEmpty())
        assertNull(state.selectedCategory)
        assertEquals("", state.searchQuery)
        assertEquals(0f, state.minRating)
    }

    @Test
    fun `DownloadProgress tracks status transitions cleanly`() {
        val initial = DownloadProgress(pluginId = "p1", pluginName = "Piper TTS")
        assertEquals(DownloadStatus.PENDING, initial.status)
        assertEquals(0f, initial.progress)

        val active = initial.copy(progress = 0.5f, bytesDownloaded = 512, totalBytes = 1024, status = DownloadStatus.DOWNLOADING)
        assertEquals(DownloadStatus.DOWNLOADING, active.status)
        assertEquals(0.5f, active.progress)
    }
}
