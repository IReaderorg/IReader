package ireader.presentation.ui.book.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import ireader.presentation.ui.component.components.ReaderGlassSurface
import ireader.presentation.ui.component.components.ReaderSearchField
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController

@Composable
fun ChapterBar(
    vm: BookDetailViewModel,
    chapters: List<Chapter>,
    onMap: () -> Unit,
    onSortClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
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
            onDownloadRange = { vm.showChapterRangeDownloadDialog() }
        ) { close ->
            // Load all chapters option (only for paginated sources)
            if (vm.isPaginated) {
                DropdownMenuItem(
                    text = { Text(localize(Res.string.load_all_chapters)) },
                    onClick = {
                        close()
                        vm.loadAllChapters()
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.SelectAll,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )
                HorizontalDivider()
            }

            DropdownMenuItem(
                text = { Text(localize(Res.string.download_all_unread)) },
                onClick = {
                    close()
                    vm.downloadUnreadChapters()
                }
            )
            DropdownMenuItem(
                text = { Text(localize(Res.string.download_all_un_downloaded)) },
                onClick = {
                    close()
                    vm.downloadUndownloadedChapters()
                }
            )
            DropdownMenuItem(
                text = { Text(localize(Res.string.download_chapter_range)) },
                onClick = {
                    close()
                    vm.showChapterRangeDownloadDialog()
                }
            )
            DropdownMenuItem(
                text = { Text(localize(Res.string.download_next_chapters)) },
                onClick = {
                    close()
                    vm.showDownloadNextChaptersDialog()
                }
            )
            DropdownMenuItem(
                text = { Text(localize(Res.string.download_all)) },
                onClick = {
                    close()
                    vm.book?.let { book ->
                        vm.startDownloadService(book)
                    }
                }
            )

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
    downloadMenu: @Composable ColumnScope.(close: () -> Unit) -> Unit
) {
    var showDownloads by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(localize(Res.string.chapters), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    count.toString(),
                    modifier = Modifier.background(colors.primaryContainer, CircleShape).padding(horizontal = 8.dp, vertical = 3.dp),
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
        ReaderGlassSurface {
            Row {
                Box {
                    ChapterAction(
                        Icons.Default.Download, localize(Res.string.download_chapters),
                        onClick = { showDownloads = true }, onLongClick = onDownloadRange
                    )
                    DropdownMenu(expanded = showDownloads, onDismissRequest = { showDownloads = false }) {
                        downloadMenu { showDownloads = false }
                    }
                }
                ChapterAction(Icons.Default.Search, localize(Res.string.search), onToggleSearch, active = searching)
                ChapterAction(Icons.Filled.Place, localize(Res.string.find_current_chapter), onLocate)
                ChapterAction(Icons.Default.Sort, localize(Res.string.filter_and_sort), onSort)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChapterAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    active: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.size(48.dp).clip(CircleShape)
            .combinedClickable(
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
                onLongClickLabel = if (onLongClick != null) localize(Res.string.download_chapter_range) else null
            )
            .padding(4.dp)
            .then(if (active) Modifier.background(colors.primary, CircleShape) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, label, Modifier.size(20.dp), if (active) colors.onPrimary else colors.onSurface)
    }
}

@Composable
fun ChapterSearchField(query: String, onQueryChange: (String) -> Unit, onClose: () -> Unit) {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    ReaderSearchField(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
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
