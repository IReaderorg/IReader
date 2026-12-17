package ireader.presentation.ui.home.library.ui

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import ireader.core.source.LocalSource
import ireader.domain.models.DisplayMode
import ireader.domain.models.entities.BookItem
import ireader.presentation.ui.component.components.BookImageCover
import ireader.presentation.ui.component.list.LayoutComposable
import ireader.presentation.ui.component.list.layouts.BookImage
import ireader.presentation.ui.component.list.layouts.GoToLastReadComposable
import ireader.presentation.ui.component.list.layouts.LibraryBadges
import ireader.presentation.ui.component.list.layouts.LinearBookItem
import kotlinx.collections.immutable.ImmutableSet

@Composable
fun LibraryBooks(
    itemCount: Int,
    key: (Int) -> Long,
    bookAt: (Int) -> BookItem,
    layout: DisplayMode,
    scrollState: LazyListState,
    gridState: LazyGridState,
    selection: ImmutableSet<Long>,
    display: LibraryDisplayOptions,
    columns: Int,
    onClick: (BookItem) -> Unit,
    onLongClick: (BookItem) -> Unit,
    goToLatestChapter: (BookItem) -> Unit,
    modifier: Modifier = Modifier,
    footer: (@Composable () -> Unit)? = null,
) {
    LayoutComposable(itemCount, layout, scrollState, gridState, columns, key, modifier, footer = footer) { index ->
        val book = bookAt(index)
        val selected = book.id in selection
        val resume = if (display.showGoToLastChapterBadge) { { goToLatestChapter(book) } } else null
        if (layout == DisplayMode.List) {
            LinearBookItem(
                book = book,
                author = book.author,
                selected = selected,
                modifier = Modifier.combinedClickable(
                    role = Role.Button,
                    onClick = { onClick(book) },
                    onLongClick = { onLongClick(book) },
                ),
                onResume = resume,
            ) {
                LibraryBookBadges(book, display, inline = true)
            }
        } else {
            BookImage(
                book = book,
                ratio = BookImageCover.Book.ratio,
                selected = selected,
                onlyCover = layout == DisplayMode.OnlyCover,
                comfortableMode = layout == DisplayMode.ComfortableGrid,
                onClick = { onClick(book) },
                onLongClick = { onLongClick(book) },
            ) {
                LibraryBookBadges(book, display, inline = false)
                if (resume != null) GoToLastReadComposable(onClick = resume)
            }
        }
    }
}

@Composable
private fun LibraryBookBadges(book: BookItem, display: LibraryDisplayOptions, inline: Boolean) {
    LibraryBadges(
        unread = if (display.showUnreadChaptersBadge) book.unread else null,
        read = if (display.showReadBadge) book.totalChapters - (book.unread ?: 0) else null,
        downloaded = if (display.showDownloadedChaptersBadge) {
            display.downloadCounts[book.id] ?: book.downloaded
        } else null,
        isLocal = display.showLocalMangaBadge && book.sourceId == LocalSource.SOURCE_ID,
        sourceId = book.sourceId,
        showLanguage = display.showLanguageBadge,
        isPinned = book.isPinned,
        isArchived = book.isArchived,
        inline = inline,
        reserveShortcutSpace = !inline && display.showGoToLastChapterBadge,
    )
}
