package ireader.presentation.ui.home.library.ui

import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import ireader.core.icons.Icons
import ireader.core.icons.filled.SearchOff
import ireader.presentation.ui.core.ui.EmptyScreen
import ireader.domain.models.DisplayMode
import ireader.domain.models.entities.BookItem
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.no_results_found
import ireader.presentation.ui.component.isLandscape
import ireader.presentation.ui.component.list.LayoutComposable

/**
 * Displays search results in a grid layout.
 * Used when the user is searching in the library.
 */
@Composable
internal fun LibrarySearchResults(
    books: List<BookItem>,
    layout: DisplayMode,
    selection: List<Long>,
    onClick: (BookItem) -> Unit,
    onLongClick: (BookItem) -> Unit,
    goToLatestChapter: (BookItem) -> Unit,
    display: LibraryDisplayOptions,
    columnsInPortrait: Int,
    columnsInLandscape: Int
) {
    val gridState = rememberLazyGridState()
    val listState = rememberLazyListState()
    
    if (books.isEmpty()) {
        EmptyScreen(text = localize(Res.string.no_results_found), icon = Icons.Default.SearchOff)
        return
    }
    
    LayoutComposable(
        books = books,
        layout = layout,
        gridState = gridState,
        scrollState = listState,
        selection = selection,
        onClick = onClick,
        onLongClick = onLongClick,
        isLocal = true,
        goToLatestChapter = goToLatestChapter,
        showUnreadBadge = display.showUnreadBadge,
        showReadBadge = display.showReadBadge,
        showGoToLastChapterBadge = display.showGoToLastChapterBadge,
        showDownloadedChaptersBadge = display.showDownloadedChaptersBadge,
        showUnreadChaptersBadge = display.showUnreadChaptersBadge,
        showLocalMangaBadge = display.showLocalMangaBadge,
        showLanguageBadge = display.showLanguageBadge,
        columns = if (isLandscape()) columnsInLandscape else columnsInPortrait
    )
}
