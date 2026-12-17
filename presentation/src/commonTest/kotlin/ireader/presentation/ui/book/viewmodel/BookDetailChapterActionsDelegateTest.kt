package ireader.presentation.ui.book.viewmodel

import androidx.compose.runtime.mutableStateListOf
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import ireader.domain.services.chapter.ChapterCommand
import ireader.domain.services.common.ServiceResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailChapterActionsDelegateTest {

    private val book = Book(id = 1L, sourceId = 1L, title = "Book", key = "b1")
    private val chapters = (1L..5L).map { id ->
        Chapter(id = id, bookId = 1L, key = "c$id", name = "Chapter $id")
    }

    @Test
    fun `downloadChapterRange validates bounds and queues inclusive slice`() = runTest {
        val selection = mutableStateListOf<Long>()
        val queued = mutableListOf<List<Long>>()
        val commands = mutableListOf<ChapterCommand>()
        val messages = mutableListOf<String>()
        val dispatcher = StandardTestDispatcher(testScheduler)

        val delegate = BookDetailChapterActionsDelegate(
            scope = this,
            selection = selection,
            bookProvider = { book },
            chaptersProvider = { chapters },
            dispatchChapterCommand = { commands += it },
            updateChaptersAction = {},
            deleteChaptersAction = {},
            clearChapterContentAction = {},
            queueChaptersDownload = { ids ->
                queued += ids
                ServiceResult.Success(Unit)
            },
            queueBooksDownload = { ServiceResult.Success(Unit) },
            findHistoriesByBookId = { emptyList() },
            onMessage = { messages += it },
            onSnackBar = {},
            ioDispatcher = dispatcher,
        )

        // Invalid range (start > end)
        delegate.showChapterRangeDownloadDialog()
        delegate.updateChapterRangeStart("4")
        delegate.updateChapterRangeEnd("2")
        delegate.downloadChapterRange()
        assertTrue(messages.last().contains("less than or equal"))
        assertTrue(queued.isEmpty())

        // Valid range 2..4 -> chapter IDs 2, 3, 4
        delegate.updateChapterRangeStart("2")
        delegate.updateChapterRangeEnd("4")
        delegate.downloadChapterRange()
        advanceUntilIdle()

        assertFalse(delegate.showChapterRangeDownloadDialog)
        assertEquals(listOf(listOf(2L, 3L, 4L)), queued)
        assertTrue(selection.isEmpty(), "Selection should clear after successful queue")
        assertEquals(ChapterCommand.ClearSelection, commands.last())
        assertTrue(commands.any { it is ChapterCommand.SelectChapter && it.chapterId == 3L })
    }

    @Test
    fun `downloadNextChapters slices from 1-based start index with count`() = runTest {
        val selection = mutableStateListOf<Long>()
        val queued = mutableListOf<List<Long>>()
        val dispatcher = StandardTestDispatcher(testScheduler)

        val delegate = BookDetailChapterActionsDelegate(
            scope = this,
            selection = selection,
            bookProvider = { book },
            chaptersProvider = { chapters },
            dispatchChapterCommand = {},
            updateChaptersAction = {},
            deleteChaptersAction = {},
            clearChapterContentAction = {},
            queueChaptersDownload = { ids ->
                queued += ids
                ServiceResult.Success(Unit)
            },
            queueBooksDownload = { ServiceResult.Success(Unit) },
            findHistoriesByBookId = { emptyList() },
            onMessage = {},
            onSnackBar = {},
            ioDispatcher = dispatcher,
        )

        delegate.showDownloadNextChaptersDialog()
        delegate.updateDownloadNextStartChapter("3")
        delegate.updateDownloadNextChapterCount("2")
        delegate.downloadNextChapters()
        advanceUntilIdle()

        assertEquals(listOf(listOf(3L, 4L)), queued)
    }

    @Test
    fun `invertSelection dispatches complement of currently selected chapters`() = runTest {
        val selection = mutableStateListOf(1L, 3L, 5L)
        val commands = mutableListOf<ChapterCommand>()
        val dispatcher = StandardTestDispatcher(testScheduler)

        val delegate = BookDetailChapterActionsDelegate(
            scope = this,
            selection = selection,
            bookProvider = { book },
            chaptersProvider = { chapters },
            dispatchChapterCommand = { commands += it },
            updateChaptersAction = {},
            deleteChaptersAction = {},
            clearChapterContentAction = {},
            queueChaptersDownload = { ServiceResult.Success(Unit) },
            queueBooksDownload = { ServiceResult.Success(Unit) },
            findHistoriesByBookId = { emptyList() },
            onMessage = {},
            onSnackBar = {},
            ioDispatcher = dispatcher,
        )

        delegate.invertSelection()

        val selectedAfterInvert = commands
            .filterIsInstance<ChapterCommand.SelectChapter>()
            .map { it.chapterId }
            .toSet()
        assertEquals(setOf(2L, 4L), selectedAfterInvert)
    }

    @Test
    fun `batch edits use a snapshot and previous means source order rather than database id`() = runTest {
        val selection = mutableStateListOf(4L, 2L)
        val saved = mutableListOf<List<Chapter>>()
        val commands = mutableListOf<ChapterCommand>()
        val dispatcher = StandardTestDispatcher(testScheduler)
        val contents = chapters.map { it.copy(sourceOrder = 5 - it.id) }
        val delegate = BookDetailChapterActionsDelegate(
            scope = this,
            selection = selection,
            bookProvider = { book },
            chaptersProvider = { contents },
            updateChaptersAction = { saved += it },
            dispatchChapterCommand = { commands += it },
            deleteChaptersAction = {},
            clearChapterContentAction = {},
            queueChaptersDownload = { ServiceResult.Success(Unit) },
            queueBooksDownload = { ServiceResult.Success(Unit) },
            findHistoriesByBookId = { emptyList() },
            onMessage = {},
            onSnackBar = {},
            ioDispatcher = dispatcher,
        )

        delegate.updateSelectedChapters { copy(bookmark = !bookmark) }
        advanceUntilIdle()
        assertEquals(setOf(2L, 4L), saved.single().map { it.id }.toSet())
        assertTrue(saved.single().all { it.bookmark })
        assertEquals(ChapterCommand.ClearSelection, commands.last())
        assertTrue(selection.isEmpty())

        selection += 3L
        delegate.updateSelectedChapters(includePrevious = true) { copy(read = true) }
        advanceUntilIdle()
        assertEquals(listOf(5L, 4L, 3L), saved.last().map { it.id })
        assertTrue(saved.last().all { it.read })

        selection += 5L
        delegate.updateSelectedChapters { copy(read = true) }
        selection.clear()
        selection += 1L
        advanceUntilIdle()
        assertEquals(listOf(5L), saved.last().map { it.id })
        assertEquals(listOf(1L), selection.toList())
    }

    @Test
    fun `deleting an earlier selection leaves newly selected chapters intact`() = runTest {
        val selection = mutableStateListOf(1L)
        val commands = mutableListOf<ChapterCommand>()
        val delegate = BookDetailChapterActionsDelegate(
            scope = this,
            selection = selection,
            bookProvider = { book },
            chaptersProvider = { chapters },
            dispatchChapterCommand = { commands += it },
            updateChaptersAction = {},
            deleteChaptersAction = {},
            clearChapterContentAction = {},
            queueChaptersDownload = { ServiceResult.Success(Unit) },
            queueBooksDownload = { ServiceResult.Success(Unit) },
            findHistoriesByBookId = { emptyList() },
            onMessage = {},
            onSnackBar = {},
            ioDispatcher = StandardTestDispatcher(testScheduler),
        )

        delegate.deleteChapters(chapters.take(1))
        delegate.deleteChapterContent(chapters.take(1))
        selection[0] = 2L
        advanceUntilIdle()
        assertEquals(listOf(2L), selection.toList())
        assertTrue(commands.isEmpty())

        delegate.deleteChapterContent(listOf(chapters[1]))
        advanceUntilIdle()
        assertTrue(selection.isEmpty())
        assertEquals(listOf<ChapterCommand>(ChapterCommand.ClearSelection), commands)
    }
}
