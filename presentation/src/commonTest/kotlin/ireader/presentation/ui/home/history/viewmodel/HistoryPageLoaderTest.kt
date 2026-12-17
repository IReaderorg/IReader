package ireader.presentation.ui.home.history.viewmodel

import ireader.domain.models.BookCover
import ireader.domain.models.entities.HistoryWithRelations
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryPageLoaderTest {
    @Test
    fun rapidInputFetchesOnlyTheLatestQueryAndClearingIsImmediate() = runTest {
        val state = MutableStateFlow(HistoryScreenState())
        val queries = mutableListOf<String>()
        val pages = HistoryPageLoader(this, state) { query, _, _ ->
            queries.add(query)
            emptyMap<Long, List<HistoryWithRelations>>() to 0
        }
        for (query in listOf("b", "bo", "book")) {
            pages.search(query)
            assertEquals(query, state.value.searchQuery)
            advanceTimeBy(40)
        }
        assertTrue(queries.isEmpty())
        advanceUntilIdle()
        pages.search("book")
        advanceUntilIdle()
        assertEquals(listOf("book"), queries)
        pages.search("books")
        pages.search("")
        runCurrent()
        assertEquals(listOf("book", ""), queries)
        assertFalse(state.value.isLoading)
    }

    @Test
    fun aLatePageCannotAppendToNewSearchResults() = runTest {
        val state = MutableStateFlow(HistoryScreenState())
        val requests = mutableListOf<Pair<String, Int>>()
        val pages = HistoryPageLoader(this, state) { query, _, offset ->
            requests.add(query to offset)
            if (offset > 0) withContext(NonCancellable) { delay(800) }
            mapOf(1L to listOf(entry(query, offset.toLong()))) to if (query.isEmpty()) 2 else 1
        }
        pages.refresh()
        advanceUntilIdle()
        pages.loadMore()
        runCurrent()
        pages.search("latest")
        pages.loadMore()
        advanceUntilIdle()
        assertEquals(listOf("" to 0, "" to 1, "latest" to 0), requests)
        assertEquals("latest", state.value.histories.values.single().single().title)
        assertFalse(state.value.paginationState.isLoadingMore)
        assertFalse(state.value.paginationState.hasMoreItems)
    }

    @Test
    fun revisitingHistoryKeepsLoadedPagesUntilReadingInvalidatesTheCache() = runTest {
        val state = MutableStateFlow(HistoryScreenState())
        var reads = 0
        val pages = HistoryPageLoader(this, state) { _, _, offset ->
            reads++
            mapOf(1L to listOf(entry("Read $reads", offset.toLong()))) to 2
        }
        pages.onVisible(cacheValid = true)
        advanceUntilIdle()
        pages.loadMore()
        pages.loadMore()
        advanceUntilIdle()
        pages.onVisible(cacheValid = true)
        advanceUntilIdle()
        assertEquals(2, reads)
        assertEquals(2, state.value.histories[1L]?.size)
        assertFalse(state.value.paginationState.canLoadMore)
        pages.onVisible(cacheValid = false)
        pages.onVisible(cacheValid = false)
        advanceUntilIdle()
        assertEquals(3, reads)
        assertEquals("Read 3", state.value.histories[1L]?.single()?.title)
        assertTrue(state.value.paginationState.canLoadMore)
    }

    private fun entry(query: String, id: Long) = HistoryWithRelations(
        id = id, chapterId = id, bookId = id, title = query,
        chapterName = "Chapter", chapterNumber = 1f, readDuration = 0L,
        coverData = BookCover(id, 0L, null, false)
    )
}
