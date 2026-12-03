package ireader.domain.services.download

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import ireader.core.source.model.Text
import ireader.domain.data.repository.ChapterRepository
import ireader.domain.models.download.Download
import ireader.domain.models.entities.Chapter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DownloadManagerRestoreTest {
    @Test
    fun `restores downloads when a chapter lookup fails and only prunes confirmed stale items`() = runTest {
        val saved = (1L..4L).map { DownloadQueueItem(chapterId = it, bookId = 10L, sourceId = 20L) }
        val store = mockk<DownloadStore>(relaxed = true)
        val chapters = mockk<ChapterRepository>()
        val cache = mockk<DownloadCache>()
        val downloader = mockk<Downloader>()
        coEvery { store.restoreQueue() } returns saved
        coEvery { chapters.findChapterById(1L) } throws IllegalStateException("Database temporarily locked")
        coEvery { chapters.findChapterById(2L) } returns null
        coEvery { chapters.findChapterById(3L) } returns Chapter(
            id = 3L,
            bookId = 10L,
            key = "downloaded",
            name = "Downloaded chapter",
            content = listOf(Text("A previously downloaded chapter with valid content. ".repeat(4))),
        )
        coEvery { chapters.findChapterById(4L) } returns Chapter(
            id = 4L,
            bookId = 10L,
            key = "pending",
            name = "Pending chapter",
        )
        every { cache.isInitialized() } returns true
        every { downloader.isRunning } returns MutableStateFlow(false)
        every { downloader.isPaused } returns MutableStateFlow(false)
        every { downloader.isPausedDueToNetwork } returns MutableStateFlow(false)
        every { downloader.isPausedDueToDiskSpace } returns MutableStateFlow(false)
        every { downloader.currentDownload } returns MutableStateFlow<Download?>(null)
        val manager = DownloadManager(downloader, store, cache, mockk(), mockk(), chapters)

        manager.init()

        assertEquals(listOf(1L, 4L), manager.queue.value.map { it.download.chapterId })
        coVerify(exactly = 1) { store.saveQueue(listOf(saved[0], saved[3])) }
    }
}
