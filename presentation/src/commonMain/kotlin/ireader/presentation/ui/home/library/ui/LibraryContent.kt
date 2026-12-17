package ireader.presentation.ui.home.library.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.BookItem
import ireader.presentation.ui.component.components.BookShimmerLoading
import ireader.presentation.ui.component.isLandscape
import ireader.presentation.ui.component.list.bookGridColumns
import ireader.presentation.ui.home.library.components.ScrollableTabs
import ireader.presentation.ui.home.library.viewmodel.LibraryScreenState
import ireader.presentation.ui.home.library.viewmodel.PaginationState


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryContent(
    state: LibraryScreenState,
    display: LibraryDisplayOptions,
    booksForPage: @Composable (Int) -> State<List<BookItem>>,
    onBook: (book: BookItem) -> Unit,
    onLongBook: (book: BookItem) -> Unit,
    goToLatestChapter: (book: BookItem) -> Unit,
    onPageChange: (Int) -> Unit,
    onNavigateToSources: () -> Unit,
    onShowFilterSheet: () -> Unit,
    onImportEpub: () -> Unit,
    onImportPdf: () -> Unit,
    onSaveScrollPosition: (Long, Int, Int) -> Unit,
    getScrollPosition: (Long) -> Pair<Int, Int>,
    onLoadMore: (Long) -> Unit,
    onPrefetch: (List<Long>) -> Unit,
    modifier: Modifier = Modifier
) {
    val columns = bookGridColumns(if (isLandscape()) state.columnsInLandscape else state.columnsInPortrait)
    Box(modifier.fillMaxSize()) {
        if (state.inSearchMode && !state.searchQuery.isNullOrBlank()) {
            LibrarySearchResults(
                books = state.books,
                layout = state.layout,
                selection = state.selectedBookIds,
                onClick = onBook,
                onLongClick = onLongBook,
                goToLatestChapter = goToLatestChapter,
                display = display,
                columns = columns
            )
            return@Box
        }

        val emptyContent: @Composable () -> Unit = {
            if (state.isLoading) {
                BookShimmerLoading(columns = columns, layout = state.layout)
            } else {
                LibraryEmptyState(
                    filtered = state.activeFilters.isNotEmpty(),
                    otherCategoriesHaveBooks = state.categories.any { it.bookCount > 0 },
                    onFilter = onShowFilterSheet,
                    onBrowse = onNavigateToSources,
                    onImportEpub = onImportEpub,
                    onImportPdf = onImportPdf,
                )
            }
        }

        CategoryPages(state, display, onPageChange, emptyContent) { pager ->
            LibraryPager(
                pagerState = pager,
                onClick = onBook,
                onLongClick = onLongBook,
                goToLatestChapter = goToLatestChapter,
                categories = state.categories,
                emptyContent = emptyContent,
                layout = state.layout,
                booksForPage = booksForPage,
                selection = state.selectedBookIds,
                currentPage = state.selectedCategoryIndex,
                display = display,
                columns = columns,
                onSaveScrollPosition = onSaveScrollPosition,
                getScrollPosition = getScrollPosition,
                onLoadMore = onLoadMore,
                onPrefetch = onPrefetch,
                getPaginationState = { state.categoryPaginationState[it] ?: PaginationState() }
            )
        }
        if (state.isLoading && state.categories.isNotEmpty()) {
            LinearProgressIndicator(Modifier.fillMaxWidth().height(2.dp))
        }
    }
}

@Composable
private fun CategoryPages(
    state: LibraryScreenState,
    display: LibraryDisplayOptions,
    onPageChange: (Int) -> Unit,
    emptyContent: @Composable () -> Unit,
    content: @Composable (PagerState) -> Unit
) {
    if (state.categories.isEmpty()) {
        emptyContent()
        return
    }

    val pager = rememberPagerState(initialPage = state.selectedCategoryIndex.coerceIn(state.categories.indices)) {
        state.categories.size
    }
    val reportPage by rememberUpdatedState(onPageChange)
    LaunchedEffect(pager) {
        snapshotFlow { pager.currentPage }.collect { reportPage(it) }
    }
    Column(Modifier.fillMaxSize()) {
        ScrollableTabs(
            modifier = Modifier.fillMaxWidth(),
            libraryTabs = state.categories,
            showCounts = display.showCountInCategory,
            pagerState = pager,
            visible = display.showCategoryTabs
        )
        content(pager)
    }
}
