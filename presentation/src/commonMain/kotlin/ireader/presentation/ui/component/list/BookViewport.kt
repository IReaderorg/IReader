package ireader.presentation.ui.component.list

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.first

/** Observe only the displayed layout, outside composition. A page is requested once per batch of books. */
@Composable
internal fun BookViewportEffects(
    list: LazyListState,
    grid: LazyGridState,
    isList: Boolean,
    itemCount: Int,
    onPosition: (index: Int, offset: Int) -> Unit,
    onLoadMore: (() -> Unit)?,
    loadAhead: Int = 1,
) {
    if (itemCount == 0) return
    val save by rememberUpdatedState(onPosition)
    val load by rememberUpdatedState(onLoadMore)
    val active = if (isList) list else grid
    LaunchedEffect(active) {
        snapshotFlow {
            when {
                active.isScrollInProgress -> null
                isList -> list.firstVisibleItemIndex to list.firstVisibleItemScrollOffset
                else -> grid.firstVisibleItemIndex to grid.firstVisibleItemScrollOffset
            }
        }.collect { position -> position?.let { save(it.first, it.second) } }
    }
    DisposableEffect(active) {
        onDispose {
            if (active.isScrollInProgress) {
                if (isList) save(list.firstVisibleItemIndex, list.firstVisibleItemScrollOffset)
                else save(grid.firstVisibleItemIndex, grid.firstVisibleItemScrollOffset)
            }
        }
    }
    if (onLoadMore != null) {
        LaunchedEffect(active, itemCount, loadAhead) {
            snapshotFlow {
                if (isList) list.isScrolledToTheEnd(itemCount, loadAhead)
                else grid.isScrolledToTheEnd(itemCount, loadAhead)
            }.first { it }
            load?.invoke()
        }
    }
}
