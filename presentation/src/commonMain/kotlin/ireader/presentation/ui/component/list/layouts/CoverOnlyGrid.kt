package ireader.presentation.ui.component.list.layouts

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.BookItem
import ireader.i18n.UiText
import ireader.i18n.resources.Res
import ireader.i18n.resources.*
import ireader.presentation.ui.component.LocalPerformanceConfig

/**
 * NATIVE-LIKE COVER-ONLY GRID
 * Optimized for 60fps scroll with 800+ books - shows only book covers without titles
 * 
 * PERFORMANCE OPTIMIZATIONS:
 * - Cached selection set with remember to avoid O(n) recreation
 * - Stable cells and padding references
 * - contentType for efficient recycling
 * - PAGINATION: Footer for loading more items
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CoverOnlyGrid(
    modifier: Modifier = Modifier,
    books: List<BookItem>,
    selection: List<Long> = emptyList(),
    onClick: (book: BookItem) -> Unit,
    onLongClick: (book: BookItem) -> Unit = {},
    scrollState: LazyGridState = rememberLazyGridState(),
    isLocal: Boolean,
    goToLatestChapter: (book: BookItem) -> Unit,
    isLoading: Boolean = false,
    showGoToLastChapterBadge: Boolean = false,
    showUnreadBadge: Boolean = false,
    showReadBadge: Boolean = false,
    showInLibraryBadge: Boolean = false,
    columns: Int = 3,
    header: ((url: String) -> Map<String, String>?)? = null,
    keys: ((item: BookItem) -> Any),
    footer: (@Composable () -> Unit)? = null
) {
    val performanceConfig = LocalPerformanceConfig.current
    
    // CRITICAL: Cache selection set with remember to avoid O(n) recreation on every recomposition
    // This is essential for 800+ books where selection changes are frequent
    val selectionSet = remember(selection) { 
        if (selection.isEmpty()) emptySet() else selection.toHashSet() 
    }
    
    // Pre-compute badge visibility
    val showAnyBadge = remember(showUnreadBadge, showReadBadge) {
        showUnreadBadge || showReadBadge
    }
    
    // Stable cells reference
    val cells = remember(columns) {
        if (columns > 1) GridCells.Fixed(columns) else GridCells.Adaptive(160.dp)
    }
    
    // Stable content padding
    val contentPadding = remember { PaddingValues(horizontal = 14.dp, vertical = 10.dp) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            state = scrollState,
            modifier = modifier.fillMaxSize(),
            columns = cells,
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                items(
                    items = books,
                    key = keys,
                    contentType = { "book_cover" }
                ) { book ->
                    // Use derivedStateOf for selection check to minimize recomposition
                    val isSelected = remember(book.id, selectionSet) { 
                        book.id in selectionSet 
                    }
                    
                    BookImage(
                        modifier = Modifier,
                        onClick = { onClick(book) },
                        book = book,
                        ratio = 2f / 3f,
                        selected = isSelected,
                        header = header,
                        onlyCover = true,
                        onLongClick = { onLongClick(book) },
                        performanceConfig = performanceConfig,
                    ) {
                        if (showGoToLastChapterBadge) {
                            GoToLastReadComposable(
                                onClick = { goToLatestChapter(book) }
                            )
                        }
                        if (showAnyBadge || book.isArchived) {
                            LibraryBadges(
                                reserveShortcutSpace = showGoToLastChapterBadge,
                                unread = if (showUnreadBadge) book.unread else null,
                                downloaded = if (showReadBadge) book.downloaded else null,
                                isPinned = false,
                                isArchived = book.isArchived
                            )
                        }
                        if (showInLibraryBadge && book.favorite) {
                            TextBadge(text = UiText.MStringResource(Res.string.in_library))
                        }
                    }
                }
                
                // Pagination footer - spans full width
                if (footer != null) {
                    item(
                        span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) },
                        contentType = "footer"
                    ) {
                        footer()
                    }
                }
            }
        )
    }
}
