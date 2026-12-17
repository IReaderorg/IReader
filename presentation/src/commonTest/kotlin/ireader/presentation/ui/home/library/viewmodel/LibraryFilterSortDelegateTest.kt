package ireader.presentation.ui.home.library.viewmodel

import ireader.domain.models.library.LibraryFilter
import ireader.domain.models.library.LibrarySort
import ireader.domain.services.library.LibraryCommand
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryFilterSortDelegateTest {

    @Test
    fun `toggleFilter cycles Missing to Included to Excluded and dispatches command`() = runTest {
        val uiState = MutableStateFlow(LibraryUiState())
        val queryFlow = MutableStateFlow("")
        val results = MutableStateFlow(emptyList<ireader.domain.models.entities.LibraryBook>())
        val total = MutableStateFlow(0)
        var currentFilters = listOf(
            LibraryFilter(LibraryFilter.Type.Unread, LibraryFilter.Value.Missing),
            LibraryFilter(LibraryFilter.Type.Downloaded, LibraryFilter.Value.Missing),
        )
        var currentSort = LibrarySort(LibrarySort.Type.Title, isAscending = true)
        val commands = mutableListOf<LibraryCommand>()

        val delegate = LibraryFilterSortDelegate(
            scope = this,
            uiState = uiState,
            searchQueryFlow = queryFlow,
            searchResults = results,
            searchTotalCount = total,
            currentFiltersProvider = { currentFilters },
            currentSortProvider = { currentSort },
            showArchivedProvider = { false },
            persistFilters = { currentFilters = it },
            persistSort = { currentSort = it },
            dispatchLibraryCommand = { commands.add(it) },
            searchPaginatedAction = { _, _, _, _, _, _ -> emptyList<ireader.domain.models.entities.LibraryBook>() to 0 },
            onResetAllPagination = { _, _ -> },
        )

        delegate.toggleFilter(LibraryFilter.Type.Unread)
        assertEquals(LibraryFilter.Value.Included, currentFilters.first().value)
        assertTrue(commands.last() is LibraryCommand.SetFilter)

        delegate.toggleFilter(LibraryFilter.Type.Unread)
        assertEquals(LibraryFilter.Value.Excluded, currentFilters.first().value)

        delegate.toggleSort(LibrarySort.Type.Title)
        assertFalse(currentSort.isAscending)

        delegate.toggleSort(LibrarySort.Type.LastRead)
        assertEquals(LibrarySort.Type.LastRead, currentSort.type)
        assertTrue(currentSort.isAscending)

        delegate.searchInLibrary("dragon")
        advanceUntilIdle()
        assertTrue(uiState.value.inSearchMode)
        delegate.searchInLibrary("")
        assertTrue(uiState.value.inSearchMode, "Erasing a query should keep the search field open")
        assertEquals("", queryFlow.value)
        assertTrue(results.value.isEmpty())
        assertEquals(0, total.value)

        delegate.clearSearch()
        assertFalse(uiState.value.inSearchMode)
        assertEquals("", queryFlow.value)
    }
}
