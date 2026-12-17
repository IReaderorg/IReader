package ireader.presentation.ui.component.list

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState

fun LazyListState.isScrolledToTheEnd(
    itemCount: Int = layoutInfo.totalItemsCount,
    loadAhead: Int = 1,
): Boolean = reachedLastItems(layoutInfo.visibleItemsInfo.lastOrNull()?.index, itemCount, loadAhead)

fun LazyGridState.isScrolledToTheEnd(
    itemCount: Int = layoutInfo.totalItemsCount,
    loadAhead: Int = 1,
): Boolean = reachedLastItems(layoutInfo.visibleItemsInfo.lastOrNull()?.index, itemCount, loadAhead)

// A fully visible row can occur anywhere. Use the data count so footers never trigger a page on their own.
private fun reachedLastItems(lastIndex: Int?, count: Int, loadAhead: Int): Boolean =
    count > 0 && lastIndex != null && lastIndex >= count - loadAhead.coerceAtLeast(1)
