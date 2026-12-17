package ireader.presentation.ui.component.list.layouts

import ireader.presentation.ui.component.navigationContentPadding
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.unread
import ireader.i18n.resources.downloaded
import ireader.i18n.resources.in_library
import ireader.i18n.resources.archived_1
import androidx.compose.ui.unit.dp
import ireader.domain.models.BookCover
import ireader.domain.models.entities.BookItem
import ireader.presentation.ui.component.LocalPerformanceConfig
import ireader.presentation.ui.component.PerformanceConfig
import ireader.presentation.ui.component.components.IBookImageComposable

@Composable
fun LinearBookItem(
    modifier: Modifier = Modifier,
    title: String,
    selected: Boolean = false,
    book: BookItem,
    headers: ((url: String) -> Map<String, String>?)? = null,
    performanceConfig: PerformanceConfig = LocalPerformanceConfig.current,
    showUnreadBadge: Boolean = true,
    showReadBadge: Boolean = false,
    showInLibraryBadge: Boolean = false,
    onResume: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    val cover = remember(book) { BookCover.from(book) }
    Row(
        modifier = modifier.fillMaxWidth()
            .semantics { this.selected = selected }
            .background(if (selected) colors.secondaryContainer else colors.surface)
            .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        IBookImageComposable(
            image = cover,
            modifier = Modifier.size(52.dp, 76.dp)
                .clip(shape)
                .background(colors.surfaceContainerHigh)
                .then(if (selected) Modifier.border(2.dp, colors.primary, shape) else Modifier),
            headers = headers,
            crossfadeDurationMs = performanceConfig.crossfadeDurationMs
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) colors.onSecondaryContainer else colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (book.author.isNotBlank()) {
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            val unread = if (showUnreadBadge) book.unread ?: 0 else 0
            val downloaded = if (showReadBadge) book.downloaded ?: 0 else 0
            BookStatus(book, unread, downloaded, showInLibraryBadge)
        }
        if (onResume != null) {
            GoToLastReadComposable(modifier = Modifier.width(48.dp), onClick = onResume)
        }
    }
}

@Composable
private fun BookStatus(book: BookItem, unread: Int, downloaded: Int, showInLibraryBadge: Boolean) {
    val status = listOfNotNull(
        if (unread > 0) localize(Res.string.unread) + " " + unread else null,
        if (downloaded > 0) localize(Res.string.downloaded) + " " + downloaded else null,
        if (showInLibraryBadge && book.favorite) localize(Res.string.in_library) else null,
        if (book.isArchived) localize(Res.string.archived_1) else null
    )
    if (status.isNotEmpty()) {
        Text(
            text = status.joinToString("  ·  "),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LinearListDisplay(
    books: List<BookItem>,
    selection: List<Long> = emptyList(),
    onClick: (book: BookItem) -> Unit,
    onLongClick: (book: BookItem) -> Unit = {},
    scrollState: LazyListState = rememberLazyListState(),
    isLocal: Boolean,
    goToLatestChapter: (book: BookItem) -> Unit,
    isLoading: Boolean = false,
    showGoToLastChapterBadge: Boolean = false,
    showUnreadBadge: Boolean = false,
    showReadBadge: Boolean = false,
    showInLibraryBadge: Boolean = false,
    headers: ((url: String) -> Map<String, String>?)? = null,
    keys: ((item: BookItem) -> Any),
    footer: (@Composable () -> Unit)? = null
) {
    val performanceConfig = LocalPerformanceConfig.current
    
    // This is essential for 800+ books where selection changes are frequent
    val selectionSet = remember(selection) { 
        if (selection.isEmpty()) emptySet() else selection.toHashSet() 
    }
    
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = scrollState,
        contentPadding = navigationContentPadding(bottom = 8.dp)
    ) {
        items(
            items = books,
            key = keys,
            contentType = { "book_list" }
        ) { book ->
            val isSelected = book.id in selectionSet
            
            LinearBookItem(
                title = book.title,
                book = book,
                modifier = Modifier.combinedClickable(
                    role = Role.Button,
                    onClick = { onClick(book) },
                    onLongClick = { onLongClick(book) },
                ),
                selected = isSelected,
                headers = headers,
                performanceConfig = performanceConfig,
                showUnreadBadge = showUnreadBadge,
                showReadBadge = showReadBadge,
                showInLibraryBadge = showInLibraryBadge,
                onResume = if (showGoToLastChapterBadge) { { goToLatestChapter(book) } } else null
            )
        }
        
        // Pagination footer
        if (footer != null) {
            item(contentType = "footer") {
                footer()
            }
        }
        
        // Bottom spacer for navigation bar
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
