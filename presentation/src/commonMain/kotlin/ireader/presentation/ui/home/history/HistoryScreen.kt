package ireader.presentation.ui.home.history

import ireader.presentation.ui.component.LocalNavigationOverlayHeight
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import ireader.core.icons.filled.DeleteForever
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.HistoryWithRelations
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.delete_all_histories
import ireader.core.icons.Icons
import ireader.core.icons.filled.History
import ireader.core.icons.filled.MenuBook
import ireader.core.icons.filled.SearchOff
import ireader.core.icons.filled.Clear
import ireader.i18n.resources.clear_search
import ireader.i18n.resources.clear_filters
import ireader.i18n.resources.no_matches_found
import ireader.i18n.resources.try_different_search
import ireader.i18n.resources.empty_history_hint
import ireader.i18n.resources.open_library
import ireader.presentation.ui.core.ui.EmptyScreenButton
import ireader.i18n.resources.nothing_read_recently
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.core.ui.EmptyScreen
import ireader.presentation.ui.home.history.components.WarningAlertDialog
import ireader.presentation.core.LocalVisibleTabIndex
import ireader.presentation.core.ui.AppTab
import ireader.presentation.ui.home.history.viewmodel.HistoryViewModel
import kotlinx.coroutines.flow.filterNotNull

private enum class HistoryScreenState {
    NoSearchResults,
    Empty,
    Content
}

@Composable
fun HistoryScreen(
    modifier: Modifier = Modifier,
    vm: HistoryViewModel,
    onOpenLibrary: () -> Unit,
    onHistory: (HistoryWithRelations) -> Unit,
    onHistoryDelete: (HistoryWithRelations) -> Unit,
    onHistoryPlay: (HistoryWithRelations) -> Unit,
    onBookCover: (HistoryWithRelations) -> Unit,
    onLongClickDelete: (HistoryWithRelations) -> Unit,
) {
    val tab = LocalVisibleTabIndex.current
    val visible = tab < 0 || tab == AppTab.History.index
    LaunchedEffect(vm, visible) {
        if (visible) vm.onVisible()
    }
    val state by vm.state.collectAsState()
    val items = state.histories
    val searchQuery = state.searchQuery
    val dateFilter = state.dateFilter
    
    val listState = rememberHistoryListState(
        state.savedScrollIndex, state.savedScrollOffset, vm::saveScrollPosition
    )
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    
    val screenState = when {
        items.values.any { it.isNotEmpty() } -> HistoryScreenState.Content
        searchQuery.isNotEmpty() || dateFilter != null -> HistoryScreenState.NoSearchResults
        else -> HistoryScreenState.Empty
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        when (screenState) {
            HistoryScreenState.NoSearchResults -> EmptyScreen(
                text = localize(Res.string.no_matches_found),
                description = if (searchQuery.isNotEmpty()) localize(Res.string.try_different_search) else null,
                icon = Icons.Default.SearchOff
            ) {
                if (searchQuery.isNotEmpty()) {
                    EmptyScreenButton(
                        label = localize(Res.string.clear_search),
                        icon = Icons.Default.Clear,
                        onClick = { vm.onSearchQueryChange("") }
                    )
                } else {
                    EmptyScreenButton(
                        label = localize(Res.string.clear_filters),
                        icon = Icons.Default.Clear,
                        onClick = { vm.setDateFilterHistory(null) }
                    )
                }
            }
            HistoryScreenState.Empty -> EmptyScreen(
                text = localize(Res.string.nothing_read_recently),
                description = localize(Res.string.empty_history_hint),
                icon = Icons.Default.History
            ) {
                EmptyScreenButton(localize(Res.string.open_library), Icons.Default.MenuBook, onClick = onOpenLibrary)
            }
            HistoryScreenState.Content -> HistoryContent(
                items = items,
                listState = listState,
                onClickItem = onHistory,
                onClickDelete = onHistoryDelete,
                onClickPlay = onHistoryPlay,
                onBookCover = onBookCover,
                onLongClickDelete = onLongClickDelete,
                vm = vm,
                dateFilter = dateFilter,
                searchQuery = searchQuery
            )
        }
        
        if (screenState == HistoryScreenState.Content) {
            FloatingActionButton(
                onClick = { vm.deleteAllHistories(localizeHelper) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = LocalNavigationOverlayHeight.current).padding(16.dp),
                containerColor = MaterialTheme.colorScheme.errorContainer,
                shape = CircleShape,
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteForever,
                    contentDescription = localize(Res.string.delete_all_histories),
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
        
        // Subtle top progress line when loading in background - zero layout shift
        if (state.isLoading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.TopCenter)
            )
        }
        
        if (vm.warningAlert.enable) {
            WarningAlertDialog(data = vm.warningAlert)
        }
    }
}

@Composable
fun rememberHistoryListState(
    initialIndex: Int,
    initialOffset: Int,
    onSave: (Int, Int) -> Unit
): LazyListState {
    val list = rememberLazyListState(initialIndex, initialOffset)
    val save by rememberUpdatedState(onSave)
    LaunchedEffect(list) {
        snapshotFlow {
            if (list.isScrollInProgress) null else list.firstVisibleItemIndex to list.firstVisibleItemScrollOffset
        }.filterNotNull().collect { (index, offset) -> save(index, offset) }
    }
    DisposableEffect(list) {
        onDispose { save(list.firstVisibleItemIndex, list.firstVisibleItemScrollOffset) }
    }
    return list
}
