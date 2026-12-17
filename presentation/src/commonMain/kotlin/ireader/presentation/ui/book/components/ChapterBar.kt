package ireader.presentation.ui.book.components

import androidx.compose.foundation.layout.*
import ireader.core.icons.Icons
import ireader.core.icons.filled.Download
import ireader.core.icons.filled.Place
import ireader.core.icons.filled.Search
import ireader.core.icons.filled.Sort
import ireader.core.icons.filled.SelectAll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.Chapter
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.*
import ireader.presentation.ui.book.viewmodel.BookDetailViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import ireader.presentation.ui.component.components.AppIconMenu
import ireader.presentation.ui.component.components.IDropdownMenuItem
import ireader.presentation.ui.component.components.ToolbarActions
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.component.components.ReaderSearchField
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController

@Composable
fun ChapterBar(
    vm: BookDetailViewModel,
    chapters: List<Chapter>,
    onMap: () -> Unit,
    onSortClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        ChapterActions(
            count = chapters.size,
            currentPage = vm.chapterCurrentPage,
            totalPages = if (vm.isPaginated) vm.chapterTotalPages else 0,
            searching = vm.searchMode,
            onToggleSearch = {
                vm.searchMode = !vm.searchMode
                if (!vm.searchMode) vm.query = null
            },
            onLocate = onMap,
            onSort = onSortClick,
            onDownloadRange = vm::showChapterRangeDownloadDialog
        ) { close ->
            if (vm.isPaginated) {
                IDropdownMenuItem(
                    localize(Res.string.load_all_chapters), close, vm::loadAllChapters, icon = Icons.Default.SelectAll
                )
                HorizontalDivider()
            }
            IDropdownMenuItem(localize(Res.string.download_all_unread), close, vm::downloadUnreadChapters)
            IDropdownMenuItem(localize(Res.string.download_all_un_downloaded), close, vm::downloadUndownloadedChapters)
            IDropdownMenuItem(localize(Res.string.download_chapter_range), close, vm::showChapterRangeDownloadDialog)
            IDropdownMenuItem(localize(Res.string.download_next_chapters), close, vm::showDownloadNextChaptersDialog)
            IDropdownMenuItem(localize(Res.string.download_all), close, { vm.book?.let(vm::startDownloadService) })
        }
        AnimatedChapterPaginationBar(
            visible = vm.isPaginated,
            currentPage = vm.chapterCurrentPage,
            totalPages = vm.chapterTotalPages,
            isLoading = vm.isLoadingChapterPage,
            onPageSelected = { vm.loadChapterPage(it) },
            onPreviousPage = { vm.previousChapterPage() },
            onNextPage = { vm.nextChapterPage() },
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun ChapterActions(
    count: Int,
    currentPage: Int,
    totalPages: Int,
    searching: Boolean,
    onToggleSearch: () -> Unit,
    onLocate: () -> Unit,
    onSort: () -> Unit,
    onDownloadRange: () -> Unit,
    modifier: Modifier = Modifier,
    downloadMenu: @Composable ColumnScope.(close: () -> Unit) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    localize(Res.string.chapters),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    count.toString(),
                    modifier = Modifier.background(colors.primaryContainer, CircleShape)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onPrimaryContainer
                )
            }
            if (totalPages > 0) {
                Text(
                    "${localize(Res.string.page)} $currentPage / $totalPages",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
        ToolbarActions {
            AppIconMenu(
                icon = Icons.Default.Download,
                contentDescription = localize(Res.string.download_chapters),
                onLongClick = onDownloadRange,
                onLongClickLabel = localize(Res.string.download_chapter_range),
                content = downloadMenu
            )
            AppIconButton(
                imageVector = Icons.Default.Search,
                contentDescription = localize(Res.string.search),
                onClick = onToggleSearch,
                active = searching
            )
            AppIconButton(
                imageVector = Icons.Filled.Place,
                contentDescription = localize(Res.string.find_current_chapter),
                onClick = onLocate
            )
            AppIconButton(
                imageVector = Icons.Default.Sort,
                contentDescription = localize(Res.string.filter_and_sort),
                onClick = onSort
            )
        }
    }
}

@Composable
fun ChapterSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    ReaderSearchField(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        query = query,
        hint = localize(Res.string.chapter_search_hint),
        onValueChange = onQueryChange,
        onConfirm = {
            keyboard?.hide()
            focus.clearFocus()
        },
        onClose = onClose
    )
}
