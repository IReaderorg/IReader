package ireader.presentation.ui.home.library.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.domain.models.DisplayMode
import ireader.domain.models.entities.BookItem
import ireader.domain.models.entities.CategoryWithCount
import ireader.presentation.ui.component.isLandscape
import ireader.presentation.ui.component.list.BookViewportEffects
import ireader.presentation.ui.component.list.LayoutComposable
import ireader.presentation.ui.component.list.scrollbars.ILazyColumnScrollbar
import ireader.presentation.ui.home.library.viewmodel.PaginationState

private const val LOAD_AHEAD = 24

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LibraryPager(
    pagerState: androidx.compose.foundation.pager.PagerState,
    onClick: (book: BookItem) -> Unit,
    onLongClick: (BookItem) -> Unit = {},
    goToLatestChapter: (book: BookItem) -> Unit = {},
    categories: List<CategoryWithCount>,
    emptyContent: @Composable () -> Unit,
    layout: DisplayMode,
    selection: List<Long> = emptyList<Long>(),
    currentPage: Int,
    booksForPage: @Composable (page: Int) -> State<List<BookItem>>,
    display: LibraryDisplayOptions,
    columnsInPortrait: Int = 3,
    columnsInLandscape: Int = 5,
    onSaveScrollPosition: (categoryId: Long, index: Int, offset: Int) -> Unit = { _, _, _ -> },
    getScrollPosition: (categoryId: Long) -> Pair<Int, Int> = { 0 to 0 },
    onPrefetch: (List<Long>) -> Unit,
    onLoadMore: (categoryId: Long) -> Unit = {},
    getPaginationState: (categoryId: Long) -> PaginationState = { PaginationState() },
) {
    val isList = layout == DisplayMode.List
    val columns = if (isLandscape()) columnsInLandscape else columnsInPortrait

    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 0,
        key = { page -> categories[page].id },
    ) { page ->
        val books by booksForPage(page)
        val categoryId = categories[page].id
        val pagination = getPaginationState(categoryId)
        if (books.isEmpty()) {
            if (!pagination.isLoadingMore) emptyContent()
            return@HorizontalPager
        }

        // Restore before the first layout, after the category has data. The inactive
        // layout is never measured, so scrolling it to an index would suspend indefinitely.
        key(isList) {
            val saved = remember(categoryId) {
                getScrollPosition(categoryId).takeIf { it.first in books.indices } ?: (0 to 0)
            }
            val gridState = rememberLazyGridState(saved.first, saved.second)
            val listState = rememberLazyListState(saved.first, saved.second)

            if (page == currentPage) {
                BookViewportEffects(
                    list = listState,
                    grid = gridState,
                    isList = isList,
                    itemCount = books.size,
                    loadAhead = LOAD_AHEAD,
                    onPosition = { index, offset ->
                        onSaveScrollPosition(categoryId, index, offset)
                        val range = index until minOf(index + 3, books.size)
                        onPrefetch(range.map { books[it].id })
                    },
                    onLoadMore = if (pagination.canLoadMore) { { onLoadMore(categoryId) } } else null,
                )
            }

            ILazyColumnScrollbar(listState = listState, enable = isList) {
                LayoutComposable(
                    books = books,
                    layout = layout,
                    isLocal = true,
                    gridState = gridState,
                    scrollState = listState,
                    selection = selection,
                    goToLatestChapter = goToLatestChapter,
                    onClick = onClick,
                    onLongClick = onLongClick,
                    showGoToLastChapterBadge = display.showGoToLastChapterBadge,
                    showReadBadge = display.showReadBadge,
                    showUnreadBadge = display.showUnreadBadge,
                    showDownloadedChaptersBadge = display.showDownloadedChaptersBadge,
                    showUnreadChaptersBadge = display.showUnreadChaptersBadge,
                    showLocalMangaBadge = display.showLocalMangaBadge,
                    showLanguageBadge = display.showLanguageBadge,
                    columns = columns,
                    footer = if (pagination.isLoadingMore) { { PaginationFooter() } } else null
                )
            }
        }
    }
}

@Composable
private fun PaginationFooter() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(strokeWidth = 2.dp)
    }
}
