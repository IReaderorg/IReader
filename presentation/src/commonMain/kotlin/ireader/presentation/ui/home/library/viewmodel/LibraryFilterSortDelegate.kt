package ireader.presentation.ui.home.library.viewmodel

import ireader.domain.models.entities.LibraryBook
import ireader.domain.models.library.LibraryFilter
import ireader.domain.models.library.LibrarySort
import ireader.domain.services.library.LibraryCommand
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Delegate encapsulating filter cycling, sort toggling, and paginated library search
 * for [LibraryViewModel].
 */
class LibraryFilterSortDelegate(
    private val scope: CoroutineScope,
    private val uiState: MutableStateFlow<LibraryUiState>,
    private val searchQueryFlow: MutableStateFlow<String>,
    private val searchResults: MutableStateFlow<List<LibraryBook>>,
    private val searchTotalCount: MutableStateFlow<Int>,
    private val currentFiltersProvider: () -> List<LibraryFilter>,
    private val currentSortProvider: () -> LibrarySort,
    private val showArchivedProvider: () -> Boolean,
    private val persistFilters: (List<LibraryFilter>) -> Unit,
    private val persistSort: (LibrarySort) -> Unit,
    private val dispatchLibraryCommand: (LibraryCommand) -> Unit,
    private val searchPaginatedAction: suspend (
        query: String,
        sort: LibrarySort,
        filters: List<LibraryFilter>,
        limit: Int,
        offset: Int,
        includeArchived: Boolean,
    ) -> Pair<List<LibraryBook>, Int>,
    private val onResetAllPagination: (newSort: LibrarySort?, newFilters: List<LibraryFilter>?) -> Unit,
) {
    private var searchJob: Job? = null

    fun searchInLibrary(query: String) {
        searchQueryFlow.value = query
        uiState.update { it.copy(inSearchMode = query.isNotBlank()) }

        searchJob?.cancel()

        if (query.isBlank()) {
            searchResults.value = emptyList()
            searchTotalCount.value = 0
            return
        }

        searchJob = scope.launch {
            try {
                val (results, totalCount) = searchPaginatedAction(
                    query,
                    currentSortProvider(),
                    currentFiltersProvider(),
                    100,
                    0,
                    showArchivedProvider(),
                )
                searchResults.value = results
                searchTotalCount.value = totalCount
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                searchResults.value = emptyList()
                searchTotalCount.value = 0
            }
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        searchQueryFlow.value = ""
        searchResults.value = emptyList()
        searchTotalCount.value = 0
        uiState.update { it.copy(inSearchMode = false, searchQuery = null) }
    }

    fun setSearchMode(enabled: Boolean) {
        uiState.update { it.copy(inSearchMode = enabled) }
        if (!enabled) {
            clearSearch()
        }
    }

    fun toggleFilter(type: LibraryFilter.Type) {
        val currentFilters = currentFiltersProvider().toMutableList()
        val index = currentFilters.indexOfFirst { it.type == type }

        if (index >= 0) {
            val current = currentFilters[index]
            val newValue = when (current.value) {
                LibraryFilter.Value.Missing -> LibraryFilter.Value.Included
                LibraryFilter.Value.Included -> LibraryFilter.Value.Excluded
                LibraryFilter.Value.Excluded -> LibraryFilter.Value.Missing
            }
            currentFilters[index] = LibraryFilter(type, newValue)
        }

        persistFilters(currentFilters)

        val activeFilter = currentFilters.firstOrNull { it.value == LibraryFilter.Value.Included }
        val controllerFilter = when (activeFilter?.type) {
            LibraryFilter.Type.Unread -> ireader.domain.services.library.LibraryFilter.Unread
            LibraryFilter.Type.Completed -> ireader.domain.services.library.LibraryFilter.Completed
            LibraryFilter.Type.Downloaded -> ireader.domain.services.library.LibraryFilter.Downloaded
            LibraryFilter.Type.InProgress -> ireader.domain.services.library.LibraryFilter.Started
            null -> ireader.domain.services.library.LibraryFilter.None
        }
        dispatchLibraryCommand(LibraryCommand.SetFilter(controllerFilter))

        onResetAllPagination(null, currentFilters)
    }

    fun toggleSort(type: LibrarySort.Type) {
        val currentSort = currentSortProvider()
        val newSort = if (currentSort.type == type) {
            LibrarySort(type, !currentSort.isAscending)
        } else {
            LibrarySort(type, true)
        }
        applySort(newSort, passSortToReset = true)
    }

    fun toggleSortDirection() {
        val currentSort = currentSortProvider()
        val newSort = LibrarySort(currentSort.type, !currentSort.isAscending)
        applySort(newSort, passSortToReset = false)
    }

    private fun applySort(newSort: LibrarySort, passSortToReset: Boolean) {
        persistSort(newSort)
        dispatchLibraryCommand(
            LibraryCommand.SetSort(
                ireader.domain.services.library.LibrarySort(
                    type = mapToControllerSortType(newSort.type),
                    ascending = newSort.isAscending,
                ),
            ),
        )
        uiState.update { it.copy(sort = newSort) }
        onResetAllPagination(if (passSortToReset) newSort else null, null)
    }

    internal fun mapToControllerSortType(
        type: LibrarySort.Type,
    ): ireader.domain.services.library.LibrarySort.Type = when (type) {
        LibrarySort.Type.Title -> ireader.domain.services.library.LibrarySort.Type.Title
        LibrarySort.Type.LastRead -> ireader.domain.services.library.LibrarySort.Type.LastRead
        LibrarySort.Type.DateAdded -> ireader.domain.services.library.LibrarySort.Type.DateAdded
        LibrarySort.Type.TotalChapters -> ireader.domain.services.library.LibrarySort.Type.TotalChapters
        LibrarySort.Type.LastUpdated -> ireader.domain.services.library.LibrarySort.Type.DateAdded
        LibrarySort.Type.Unread -> ireader.domain.services.library.LibrarySort.Type.UnreadCount
        LibrarySort.Type.DateFetched -> ireader.domain.services.library.LibrarySort.Type.DateAdded
        LibrarySort.Type.Source -> ireader.domain.services.library.LibrarySort.Type.Title
    }
}
