package ireader.presentation.ui.component.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ireader.domain.models.DisplayMode
import ireader.domain.preferences.prefs.LibraryPreferences
import ireader.presentation.ui.component.isTableUi
import ireader.presentation.ui.component.navigationContentPadding

/** Leave automatic wide grids to LazyVerticalGrid so resizing and side rails use the actual shelf width. */
@Composable
fun bookGridColumns(preference: Int = LibraryPreferences.AUTO_COLUMNS): Int =
    LibraryPreferences.resolveColumns(preference, largeScreen = isTableUi())

/** Keep the original books in the lazy layout. Screens supply their actions and visible item content. */
@Composable
fun LayoutComposable(
    itemCount: Int,
    layout: DisplayMode,
    scrollState: LazyListState,
    gridState: LazyGridState,
    columns: Int,
    key: (Int) -> Any,
    modifier: Modifier = Modifier,
    bottomInset: Dp = 0.dp,
    userScrollEnabled: Boolean = true,
    footer: (@Composable () -> Unit)? = null,
    itemContent: @Composable (Int) -> Unit,
) {
    if (layout == DisplayMode.List) {
        LazyColumn(
            state = scrollState,
            userScrollEnabled = userScrollEnabled,
            modifier = modifier.fillMaxSize(),
            contentPadding = navigationContentPadding(top = 4.dp, bottom = 12.dp + bottomInset),
        ) {
            items(itemCount, key = key, contentType = { layout }) { index ->
                itemContent(index)
            }
            if (footer != null) item(contentType = "footer") { footer() }
        }
    } else {
        BookGrid(
            itemCount, layout, gridState, columns, key, modifier, bottomInset, userScrollEnabled, footer, itemContent
        )
    }
}

@Composable
private fun BookGrid(
    itemCount: Int,
    layout: DisplayMode,
    gridState: LazyGridState,
    columns: Int,
    key: (Int) -> Any,
    modifier: Modifier = Modifier,
    bottomInset: Dp = 0.dp,
    userScrollEnabled: Boolean = true,
    footer: (@Composable () -> Unit)? = null,
    itemContent: @Composable (Int) -> Unit,
) {
    val cells = remember(columns) {
        when (columns) {
            LibraryPreferences.AUTO_COLUMNS -> GridCells.Adaptive(152.dp)
            1 -> GridCells.Adaptive(160.dp)
            else -> GridCells.Fixed(columns.coerceAtLeast(1))
        }
    }
    LazyVerticalGrid(
        state = gridState,
        userScrollEnabled = userScrollEnabled,
        columns = cells,
        modifier = modifier.fillMaxSize(),
        contentPadding = navigationContentPadding(horizontal = 14.dp, top = 10.dp, bottom = 12.dp + bottomInset),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items(itemCount, key = key, contentType = { layout }) { index ->
            itemContent(index)
        }
        if (footer != null) {
            item(span = { GridItemSpan(maxLineSpan) }, contentType = "footer") { footer() }
        }
    }
}

@Composable
internal fun PaginationFooter() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(strokeWidth = 2.dp)
    }
}
