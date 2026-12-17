package ireader.presentation.ui.book.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import ireader.domain.services.chapter.ChapterCommand
import ireader.domain.services.common.ServiceResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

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

        val delegate = actions(selection, commands = commands, messages = messages, queued = queued)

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
        assertEquals(ChapterCommand.ReplaceSelection(setOf(2L, 3L, 4L)), commands.first())
    }

    @Test
    fun `downloadNextChapters slices from 1-based start index with count`() = runTest {
        val selection = mutableStateListOf<Long>()
        val queued = mutableListOf<List<Long>>()

        val delegate = actions(selection, queued = queued)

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

        val delegate = actions(selection, commands = commands)

        delegate.invertSelection()

        assertEquals(ChapterCommand.ReplaceSelection(setOf(2L, 4L)), commands.single())
    }

    @Test
    fun `batch edits use a snapshot and previous means source order rather than database id`() = runTest {
        val selection = mutableStateListOf(4L, 2L)
        val saved = mutableListOf<List<Chapter>>()
        val commands = mutableListOf<ChapterCommand>()
        val contents = chapters.map { it.copy(sourceOrder = 5 - it.id) }
        val delegate = actions(selection, contents, commands, saved = saved)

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
        val delegate = actions(selection, commands = commands)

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

    @Test
    fun `select between uses chapter positions and ignores unrelated ids`() = runTest {
        val visible = listOf(1L, 9L, 7L, 4L, 2L).map { chapters.first().copy(id = it) }
        val commands = mutableListOf<ChapterCommand>()
        val delegate = actions(mutableStateListOf(4L, 9L), commands = commands)
        delegate.selectBetween(visible)

        assertEquals(ChapterCommand.ReplaceSelection(setOf(9L, 7L, 4L)), commands.single())
    }

    @Test
    fun `bulk selection sends one update even for a long filtered list`() = runTest {
        val visible = (1L..1000L).map { chapters.first().copy(id = it * 2) }
        val commands = mutableListOf<ChapterCommand>()
        val delegate = actions(mutableStateListOf(1L, 10L), commands = commands)
        val expected = visible.map { it.id }.toSet()

        delegate.selectAllChapters(visible)
        assertEquals(ChapterCommand.ReplaceSelection(expected), commands.single())
        commands.clear()
        delegate.invertSelection(visible)
        assertEquals(ChapterCommand.ReplaceSelection(expected - 10L), commands.single())
    }

    private fun TestScope.actions(
        selection: SnapshotStateList<Long>,
        contents: List<Chapter> = chapters,
        commands: MutableList<ChapterCommand> = mutableListOf(),
        messages: MutableList<String> = mutableListOf(),
        queued: MutableList<List<Long>> = mutableListOf(),
        saved: MutableList<List<Chapter>> = mutableListOf(),
    ) = BookDetailChapterActionsDelegate(
        scope = this,
        selection = selection,
        bookProvider = { book },
        chaptersProvider = { contents },
        dispatchChapterCommand = { commands += it },
        updateChaptersAction = { saved += it },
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
        ioDispatcher = StandardTestDispatcher(testScheduler),
    )
}
