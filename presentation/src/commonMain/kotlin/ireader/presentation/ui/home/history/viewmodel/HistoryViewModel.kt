package ireader.presentation.ui.home.history.viewmodel

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ireader.domain.data.cache.HistoryDataCache
import ireader.domain.models.entities.HistoryWithRelations
import ireader.domain.preferences.prefs.UiPreferences
import ireader.domain.usecases.history.HistoryUseCase
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.*
import ireader.presentation.ui.component.reusable_composable.WarningAlertData
import ireader.presentation.ui.core.viewmodel.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the History screen following Mihon's StateScreenModel pattern.
 * Uses true database pagination for optimal performance with large history.
 */
@Stable
class HistoryViewModel(
    val historyUseCase: HistoryUseCase,
    val uiPreferences: UiPreferences,
    private val historyUseCases: ireader.domain.usecases.history.HistoryUseCases,
) : BaseViewModel() {

    // Mihon-style immutable state
    private val _state = MutableStateFlow(HistoryScreenState())
    val state: StateFlow<HistoryScreenState> = _state.asStateFlow()
    
    // Convenience accessors for backward compatibility
    val isLoading get() = _state.value.isLoading
    val isEmpty get() = _state.value.isEmpty
    val histories get() = _state.value.histories
    val searchMode get() = _state.value.isSearchMode
    val searchQuery get() = _state.value.searchQuery
    val groupByNovel get() = _state.value.groupByNovel
    val dateFilter get() = _state.value.dateFilter
    
    // Refresh trigger for UI updates (kept for backward compatibility)
    var refreshTrigger: Int = 0
        private set

    val relative by uiPreferences.relativeTime().asState()
    val relativeFormat by uiPreferences.relativeTime().asState()
    var warningAlert by mutableStateOf(WarningAlertData())

    private val pages = HistoryPageLoader(scope, _state, historyUseCase::findHistoriesPaginated)
    
    init {
        // Load preferences
        scope.launch {
            val groupByNovel = uiPreferences.groupHistoryByNovel().get()
            _state.update { it.copy(groupByNovel = groupByNovel) }
        }
        
        // Instant display from in-memory cache if available on cold boot
        if (HistoryDataCache.hasCache()) {
            val cached = HistoryDataCache.getCachedHistories()
            val cachedCount = cached.values.sumOf { it.size }
            _state.update { current ->
                current.copy(
                    histories = cached,
                    isLoading = false,
                    paginationState = HistoryPaginationState(
                        loadedCount = cachedCount,
                        isLoadingMore = false,
                        hasMoreItems = true,
                        totalItems = cachedCount
                    )
                )
            }
        }
    }

    fun onVisible() = pages.onVisible(HistoryDataCache.hasCache())

    fun onSearchQueryChange(query: String) = pages.search(query)

    fun toggleSearchMode() {
        val newMode = !_state.value.isSearchMode
        _state.update { it.copy(isSearchMode = newMode) }
        
        if (!newMode) pages.search("")
    }
    
    fun toggleGroupByNovel() {
        val newValue = !_state.value.groupByNovel
        _state.update { it.copy(groupByNovel = newValue) }
        scope.launch { uiPreferences.groupHistoryByNovel().set(newValue) }
    }
    
    fun setDateFilterHistory(filter: DateFilter?) {
        _state.update { it.copy(dateFilter = filter) }
    }
    
    fun deleteHistory(history: HistoryWithRelations, localizeHelper: LocalizeHelper) {
        _state.update { it.copy(dialog = HistoryDialog.DeleteHistory(history)) }
        
        val newAlert = WarningAlertData()
        newAlert.enable = true
        newAlert.title.value = localizeHelper.localize(Res.string.remove)
        newAlert.text.value = localizeHelper.localize(Res.string.dialog_remove_chapter_history_description)
        newAlert.onDismiss.value = {
            warningAlert.enable = false
            _state.update { it.copy(dialog = null) }
        }
        newAlert.onConfirm.value = {
            val chapterIdToDelete = history.chapterId
            scope.launch {
                try {
                    historyUseCase.deleteHistory(chapterIdToDelete)
                    // Reload to reflect deletion
                    pages.refresh()
                } finally {
                    warningAlert.enable = false
                    _state.update { it.copy(dialog = null) }
                }
            }
        }
        warningAlert = newAlert
    }

    fun deleteAllHistories(localizeHelper: LocalizeHelper) {
        _state.update { it.copy(dialog = HistoryDialog.DeleteAllHistory) }
        
        val warningMessage = localizeHelper.localize(Res.string.dialog_remove_chapter_books_description) + 
            " " + localizeHelper.localize(Res.string.action_cannot_be_undone)
        
        val newAlert = WarningAlertData()
        newAlert.enable = true
        newAlert.title.value = localizeHelper.localize(Res.string.delete_all_histories)
        newAlert.text.value = warningMessage
        newAlert.onDismiss.value = {
            warningAlert.enable = false
            _state.update { it.copy(dialog = null) }
        }
        newAlert.onConfirm.value = {
            scope.launch {
                try {
                    historyUseCase.deleteAllHistories()
                    // Reload to reflect deletion
                    pages.refresh()
                } finally {
                    warningAlert.enable = false
                    _state.update { it.copy(dialog = null) }
                }
            }
        }
        warningAlert = newAlert
    }
    
    fun saveScrollPosition(index: Int, offset: Int) {
        _state.update { it.copy(savedScrollIndex = index, savedScrollOffset = offset) }
    }
    
    fun forceRefresh() {
        scope.launch {
            _state.update { it.copy(isRefreshing = true) }
            pages.refresh()
            _state.update { it.copy(isRefreshing = false) }
        }
    }
    
    // ==================== Pagination ====================
    
    /**
     * Get pagination state.
     */
    fun getPaginationState(): HistoryPaginationState {
        return _state.value.paginationState
    }
    
    /**
     * Load more history items from database when user scrolls near the end.
     */
    fun loadMoreHistory() = pages.loadMore()

    /**
     * Check if we should load more items based on scroll position.
     * Call this when user scrolls near the end of the list.
     */
    fun checkAndLoadMore(lastVisibleIndex: Int, totalVisibleItems: Int) {
        val paginationState = getPaginationState()
        val threshold = 10 // Load more when within 10 items of the end
        
        if (lastVisibleIndex >= paginationState.loadedCount - threshold && 
            paginationState.canLoadMore) {
            loadMoreHistory()
        }
    }
}
