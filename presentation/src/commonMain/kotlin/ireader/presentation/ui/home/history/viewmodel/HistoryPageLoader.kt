package ireader.presentation.ui.home.history.viewmodel

import ireader.domain.models.entities.HistoryWithRelations
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val SEARCH_DELAY_MS = 180L

/** The first page and pagination share one request so a new search also cancels pending appends. */
internal class HistoryPageLoader(
    private val scope: CoroutineScope,
    private val state: MutableStateFlow<HistoryScreenState>,
    private val fetch: suspend (String, Int, Int) -> Pair<Map<Long, List<HistoryWithRelations>>, Int>
) {
    private var request: Job? = null

    fun search(query: String) {
        if (query == state.value.searchQuery) return
        state.update { it.copy(searchQuery = query) }
        load(offset = 0, waitForTyping = query.isNotEmpty())
    }

    fun onVisible(cacheValid: Boolean) {
        val current = request
        if (current == null || (!cacheValid && current.isCompleted)) refresh()
    }

    fun refresh() = load(offset = 0)

    fun loadMore() {
        val page = state.value.paginationState
        if (request?.isActive == true || !page.canLoadMore) return
        load(offset = page.loadedCount)
    }

    private fun load(offset: Int, waitForTyping: Boolean = false) {
        request?.cancel()
        val initial = offset == 0
        val query = state.value.searchQuery
        val limit = if (initial) HistoryPaginationState.INITIAL_PAGE_SIZE else HistoryPaginationState.PAGE_SIZE
        request = scope.launch {
            if (waitForTyping) delay(SEARCH_DELAY_MS)
            state.update {
                it.copy(
                    isLoading = initial && it.histories.isEmpty(),
                    paginationState = it.paginationState.copy(isLoadingMore = !initial)
                )
            }
            try {
                val (rows, total) = fetch(query, limit, offset)
                // A database read can finish after cancellation, even if it cannot be interrupted.
                ensureActive()
                state.update { it.withPage(rows, offset, total) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ensureActive()
                state.update {
                    it.copy(isLoading = false, paginationState = it.paginationState.copy(isLoadingMore = false))
                }
            }
        }
    }

    private fun HistoryScreenState.withPage(
        rows: Map<Long, List<HistoryWithRelations>>,
        offset: Int,
        total: Int
    ): HistoryScreenState {
        val merged = if (offset == 0) mutableMapOf() else histories.toMutableMap()
        for ((day, entries) in rows) {
            merged[day] = (merged[day]?.plus(entries) ?: entries).toImmutableList()
        }
        val loaded = offset + rows.values.sumOf { it.size }
        return copy(
            histories = merged.toImmutableMap(),
            isLoading = false,
            paginationState = HistoryPaginationState(
                loadedCount = loaded,
                hasMoreItems = loaded < total,
                totalItems = total
            )
        )
    }
}
