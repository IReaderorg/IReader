package ireader.presentation.ui.book.viewmodel

import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import ireader.domain.usecases.remote.ChapterPageResult
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailPaginationDelegateTest {

    @Test
    fun `checkPaginationSupport enables pagination and loads saved page when empty`() = runTest {
        var state = BookDetailState.Success(
            book = Book(id = 1L, sourceId = 1L, title = "Book", key = "b", chapterPage = 2),
            chapters = persistentListOf(),
            source = null,
            catalogSource = null,
        )
        val inserted = mutableListOf<Chapter>()
        var updatedPage = -1

        val delegate = BookDetailPaginationDelegate(
            scope = this,
            successStateProvider = { state },
            updateSuccessState = { state = it(state) },
            supportsPaginatedChaptersAction = { true },
            getChapterPageCountAction = { _, _ -> 4 },
            getChapterPageAction = { _, _, page ->
                ChapterPageResult.Success(
                    chapters = listOf(Chapter(id = 0L, bookId = 1L, key = "ch-$page", name = "Ch $page")),
                    currentPage = page,
                    totalPages = 4,
                    hasNextPage = page < 4,
                    hasPreviousPage = page > 1,
                )
            },
            insertChaptersAction = { inserted.addAll(it) },
            updateChapterPageAction = { _, page -> updatedPage = page },
            onSnackBar = {},
        )

        delegate.checkPaginationSupport()
        advanceUntilIdle()

        assertTrue(state.supportsPaginatedChapters)
        assertEquals(4, state.chapterTotalPages)
        assertEquals(2, state.chapterCurrentPage)
        assertFalse(state.isLoadingChapterPage)
        assertEquals(1, inserted.size)
        assertEquals(2, updatedPage)
    }

    @Test
    fun `mergeWithStoredChapters preserves stored chapter id and deduplicates`() = runTest {
        val stored = listOf(
            Chapter(id = 42L, bookId = 1L, key = "k1", name = "Chapter 1", read = true, number = 1f),
        )
        val incoming = listOf(
            Chapter(id = 0L, bookId = 1L, key = "k1", name = "Chapter 1 Updated", number = 1f),
            Chapter(id = 0L, bookId = 1L, key = "k1", name = "Chapter 1 Duplicate", number = 1f),
        )

        val delegate = BookDetailPaginationDelegate(
            scope = this,
            successStateProvider = { null },
            updateSuccessState = {},
            supportsPaginatedChaptersAction = { false },
            getChapterPageCountAction = { _, _ -> 1 },
            getChapterPageAction = { _, _, _ -> ChapterPageResult.Error(null) },
            insertChaptersAction = {},
            updateChapterPageAction = { _, _ -> },
            onSnackBar = {},
        )

        val merged = delegate.mergeWithStoredChapters(incoming, stored)
        assertEquals(1, merged.size)
        assertEquals(42L, merged.first().id)
        assertTrue(merged.first().read)
        assertEquals("Chapter 1 Updated", merged.first().name)
    }
}
