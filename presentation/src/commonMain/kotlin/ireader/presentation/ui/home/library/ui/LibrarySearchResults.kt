package ireader.presentation.ui.home.library.ui

import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import ireader.core.icons.Icons
import ireader.core.icons.filled.SearchOff
import ireader.domain.models.DisplayMode
import ireader.domain.models.entities.BookItem
import ireader.domain.models.entities.LibraryBook
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.no_results_found
import ireader.presentation.ui.core.ui.EmptyScreen
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet

/**
 * Displays search results in a grid layout.
 * Used when the user is searching in the library.
 */
@Composable
internal fun LibrarySearchResults(
    books: ImmutableList<LibraryBook>,
    layout: DisplayMode,
    selection: ImmutableSet<Long>,
    onClick: (BookItem) -> Unit,
    onLongClick: (BookItem) -> Unit,
    goToLatestChapter: (BookItem) -> Unit,
    display: LibraryDisplayOptions,
    columns: Int
) {
    val gridState = rememberLazyGridState()
    val listState = rememberLazyListState()
    
    if (books.isEmpty()) {
        EmptyScreen(text = localize(Res.string.no_results_found), icon = Icons.Default.SearchOff)
        return
    }
    
    LibraryBooks(
        itemCount = books.size,
        key = { books[it].id },
        bookAt = { books[it].toBookItem() },
        layout = layout,
        gridState = gridState,
        scrollState = listState,
        selection = selection,
        onClick = onClick,
        onLongClick = onLongClick,
        goToLatestChapter = goToLatestChapter,
        display = display,
        columns = columns
    )
}
