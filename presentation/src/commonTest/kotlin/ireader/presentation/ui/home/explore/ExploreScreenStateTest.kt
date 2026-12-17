package ireader.presentation.ui.home.explore

import ireader.core.source.model.Filter
import ireader.domain.models.entities.Book
import ireader.i18n.UiText
import ireader.presentation.ui.home.explore.viewmodel.ExploreScreenState
import ireader.presentation.ui.home.explore.viewmodel.catalogLoadError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout

class ExploreScreenStateTest {

    @Test
    fun applyKeepsCustomGroupsAndCountsChangedChoicesInsideNestedFilters() {
        val genre = Filter.Genre("Adventure", allowsExclusion = true)
        val language = Filter.Select("Language", arrayOf("Any", "French"))
        val genres = object : Filter.Group("Genres", listOf(genre, Filter.Genre("Drama"))) {}
        val section = object : Filter.Group("More", listOf(genres, language)) {}
        val state = ExploreScreenState(modifiedFilters = listOf(Filter.Title(), section))
        assertTrue(state.applySourceFilters().appliedFilters.orEmpty().isEmpty())

        genre.value = false
        language.value = 1
        val applied = state.applySourceFilters()
        assertSame(section, applied.appliedFilters?.single())
        assertEquals(2, applied.activeFilterCount)
        assertNull(applied.searchQuery)
    }

    @Test
    fun aTimedOutRequestOffersRetryButNavigatingAwayDoesNot() = runTest {
        val timeout = assertFailsWith<TimeoutCancellationException> {
            withTimeout(10) { delay(11) }
        }
        assertIs<UiText.MStringResource>(timeout.catalogLoadError())
        assertNull(CancellationException("Left the screen").catalogLoadError())
    }

    @Test
    fun aNetworkErrorOffersRetryAndOnlyParsingFailuresShowBrokenSource() {
        val offline = ExploreScreenState(error = UiText.DynamicString("Network failed"))
        assertTrue(offline.isErrorWithNoContent)
        assertFalse(offline.isBrokenSourceError)
        val broken = offline.copy(isSourceBroken = true)
        assertTrue(broken.isBrokenSourceError)
        assertFalse(broken.isErrorWithNoContent)
        val existing = broken.copy(books = listOf(Book(sourceId = 1, key = "one", title = "First")))
        assertFalse(existing.isBrokenSourceError)
        assertFalse(existing.isErrorWithNoContent)
        assertFalse(offline.enterSearch().copy(isSourceBroken = true).restoreCatalog().isBrokenSourceError)
        assertEquals(offline, offline.enterSearch().copy(error = null).restoreCatalog())
    }

    @Test
    fun addingASearchResultUpdatesTheRestoredBadgeWithoutReplacingTheCatalogEntry() {
        val original = Book(sourceId = 7, key = "/harbour", title = "Harbour", author = "R. Bell")
        val before = ExploreScreenState(books = listOf(original), savedScrollOffset = 16)
        val result = original.copy(author = "", title = "The Harbour")
        val search = before.enterSearch().copy(books = listOf(result))
        val added = result.copy(id = 42, favorite = true)
        val changed = search.withBookStatus(added)
        assertEquals(added, changed.books.single())
        assertEquals(
            before.copy(books = listOf(original.copy(id = 42, favorite = true))),
            changed.restoreCatalog()
        )
        assertTrue(changed === changed.withBookStatus(added))
        assertTrue(changed === changed.withBookStatus(result.copy(sourceId = 9)))
        val removed = changed.withBookStatus(added.copy(favorite = false))
        assertFalse(removed.restoreCatalog().books.single().favorite)
    }

    @Test
    fun closingSearchRestoresTheCatalogAndItsScrollPosition() {
        val before = ExploreScreenState(
            books = List(32) { Book(sourceId = 1, key = "$it", title = "Before $it") },
            page = 3,
            savedScrollIndex = 21,
            savedScrollOffset = 17,
        )
        val searching = before.enterSearch().copy(
            books = listOf(Book(sourceId = 1, key = "query", title = "Result")),
            page = 2,
            isLoading = true,
            searchQuery = "query",
            savedScrollIndex = 0,
            savedScrollOffset = 0,
        )
        assertEquals(before, searching.restoreCatalog())
    }

    @Test
    fun test_initial_state_defaults() {
        val state = ExploreScreenState()
        assertFalse(state.isLoading, "Default isLoading should be false")
        assertEquals(1, state.page, "Default page should be 1")
        assertTrue(state.books.isEmpty(), "Default books should be empty")
        assertFalse(state.isInitialLoading, "isInitialLoading should be false when isLoading is false")
        assertFalse(state.hasContent, "hasContent should be false when books are empty")
        assertFalse(state.isLikelyBrokenSource, "Default state without error should not be marked as broken")
    }

    @Test
    fun test_isInitialLoading_true_only_when_loading_first_page_with_no_books() {
        val loadingFirstPage = ExploreScreenState(
            isLoading = true,
            page = 1,
            books = emptyList()
        )
        assertTrue(loadingFirstPage.isInitialLoading, "Should be initial loading on page 1 with no books")

        val loadingSubsequentPage = ExploreScreenState(
            isLoading = true,
            page = 2,
            books = emptyList()
        )
        assertFalse(loadingSubsequentPage.isInitialLoading, "Should not be initial loading on page 2")

        val loadingWithBooks = ExploreScreenState(
            isLoading = true,
            page = 1,
            books = listOf(ireader.domain.models.entities.Book(
                id = 1L,
                sourceId = 1L,
                title = "Test",
                key = "key",
                author = "",
                description = "",
                genres = emptyList(),
                status = 0,
                cover = "",
                customCover = "",
                favorite = false,
                lastUpdate = 0L,
                initialized = true,
                dateAdded = 0L,
                viewer = 0,
                flags = 0
            ))
        )
        assertFalse(loadingWithBooks.isInitialLoading, "Should not be initial loading when books are present")
    }

    @Test
    fun test_recovery_from_stuck_loading_state() {
        // Simulates state when loadJob was cancelled mid-flight
        val stuckState = ExploreScreenState(
            isLoading = true,
            page = 1,
            books = emptyList()
        )
        assertTrue(stuckState.isInitialLoading)

        // After resetting stuck loading
        val recoveredState = stuckState.copy(isLoading = false)
        assertFalse(recoveredState.isInitialLoading)
        assertFalse(recoveredState.isLoading)
    }

    @Test
    fun test_isErrorWithNoContent() {
        val errorState = ExploreScreenState(
            error = UiText.DynamicString("Network failed"),
            books = emptyList(),
            isLoading = false,
            isSourceBroken = false,
            isSearchModeEnabled = true // in search mode, empty results is a normal network error
        )
        assertTrue(errorState.isErrorWithNoContent)

        val loadingErrorState = errorState.copy(isLoading = true)
        assertFalse(loadingErrorState.isErrorWithNoContent)
    }

    @Test
    fun test_onScreenResumed_conditions() {
        // Condition: No books, no error, not end reached -> needs load
        val emptyState = ExploreScreenState(
            books = emptyList(),
            error = null,
            endReached = false
        )
        val needsLoad = emptyState.books.isEmpty() && !emptyState.endReached && emptyState.error == null
        assertTrue(needsLoad, "Empty state without errors should trigger load on resume")

        // Condition: Already has books -> does NOT need load on resume
        val populatedState = ExploreScreenState(
            books = listOf(ireader.domain.models.entities.Book(
                id = 1L,
                sourceId = 1L,
                title = "Test",
                key = "key",
                author = "",
                description = "",
                genres = emptyList(),
                status = 0,
                cover = "",
                customCover = "",
                favorite = false,
                lastUpdate = 0L,
                initialized = true,
                dateAdded = 0L,
                viewer = 0,
                flags = 0
            ))
        )
        val populatedNeedsLoad = populatedState.books.isEmpty() && !populatedState.endReached && populatedState.error == null
        assertFalse(populatedNeedsLoad, "Populated state should retain loaded books without reload")
    }
}
