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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.domain.models.DisplayMode
import ireader.domain.models.entities.BookItem
import ireader.domain.models.entities.CategoryWithCount
import ireader.domain.usecases.prefetch.BookPrefetchService
import ireader.presentation.ui.component.isLandscape
import ireader.presentation.ui.component.list.LayoutComposable
import ireader.presentation.ui.component.list.scrollbars.ILazyColumnScrollbar
import ireader.presentation.ui.home.library.viewmodel.PaginationState
import kotlinx.coroutines.flow.first
import org.koin.compose.koinInject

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
    onPageChange: @Composable (page: Int) -> State<List<BookItem>>,
    showGoToLastChapterBadge: Boolean = false,
    showUnreadBadge: Boolean = false,
    showReadBadge: Boolean = false,
    showDownloadedChaptersBadge: Boolean = false,
    showUnreadChaptersBadge: Boolean = false,
    showLocalMangaBadge: Boolean = false,
    showLanguageBadge: Boolean = false,
    columnsInPortrait: Int = 3,
    columnsInLandscape: Int = 5,
    onSaveScrollPosition: (categoryId: Long, index: Int, offset: Int) -> Unit = { _, _, _ -> },
    getScrollPosition: (categoryId: Long) -> Pair<Int, Int> = { 0 to 0 },
    // Pagination callbacks
    onLoadMore: (categoryId: Long) -> Unit = {},
    getPaginationState: (categoryId: Long) -> PaginationState = { PaginationState() },
) {
    val prefetch = koinInject<BookPrefetchService>()
    val isList = layout == DisplayMode.List
    val columns = if (isLandscape()) columnsInLandscape else columnsInPortrait

    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 0,
        key = { page -> categories[page].id },
    ) { page ->
        val books by onPageChange(page)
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

            val currentBooks by rememberUpdatedState(books)
            LaunchedEffect(categoryId, page == currentPage) {
                if (page != currentPage) return@LaunchedEffect
                snapshotFlow {
                    when {
                        isList && !listState.isScrollInProgress ->
                            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
                        !isList && !gridState.isScrollInProgress ->
                            gridState.firstVisibleItemIndex to gridState.firstVisibleItemScrollOffset
                        else -> null
                    }
                }.collect { position ->
                    if (position != null) {
                        val (index, offset) = position
                        onSaveScrollPosition(categoryId, index, offset)
                        val range = index until minOf(index + 3, currentBooks.size)
                        prefetch.prefetchMultiple(range.map { currentBooks[it].id })
                    }
                }
            }

            if (page == currentPage && pagination.canLoadMore) {
                LaunchedEffect(categoryId, books.size) {
                    snapshotFlow {
                        if (isList) listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
                        else gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
                    }.first { it != null && it >= books.size - LOAD_AHEAD }
                    onLoadMore(categoryId)
                }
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
                    showGoToLastChapterBadge = showGoToLastChapterBadge,
                    showReadBadge = showReadBadge,
                    showUnreadBadge = showUnreadBadge,
                    showDownloadedChaptersBadge = showDownloadedChaptersBadge,
                    showUnreadChaptersBadge = showUnreadChaptersBadge,
                    showLocalMangaBadge = showLocalMangaBadge,
                    showLanguageBadge = showLanguageBadge,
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
