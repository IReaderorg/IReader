package ireader.presentation.ui.book.viewmodel

import ireader.domain.models.entities.Book
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class BookDetailInitialLoadTest {
    @Test
    fun waitsForDetailsAndChaptersBeforeSearchingWithUpdatedKey() = runTest {
        val events = mutableListOf<String>()
        val book = Book(id = 1, sourceId = 1, title = "Book", key = "search", lastUpdate = 0)
        loadInitialBookContent(
            book = book,
            needsRemoteFetch = true,
            fetchDetails = {
                delay(10)
                events += "details"
                it.copy(key = "canonical")
            },
            fetchChapters = {
                delay(10)
                events += "chapters/${it.key}"
            },
            loadRecommendations = { events += "recommendations/${it.key}" },
        )
        assertEquals(listOf("details", "chapters/canonical", "recommendations/canonical"), events)
    }
}
