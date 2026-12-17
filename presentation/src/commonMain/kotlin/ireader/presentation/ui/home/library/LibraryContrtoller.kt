package ireader.presentation.ui.home.library

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import ireader.domain.models.entities.BookItem
import ireader.domain.models.entities.toBookCategory
import ireader.domain.usecases.prefetch.BookPrefetchService
import ireader.domain.utils.extensions.ioDispatcher
import ireader.presentation.ui.home.library.ui.LibraryContent
import ireader.presentation.ui.home.library.ui.LibraryDisplayOptions
import ireader.presentation.ui.home.library.viewmodel.LibraryScreenState
import ireader.presentation.ui.home.library.viewmodel.LibraryViewModel
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun LibraryController(
    vm: LibraryViewModel,
    state: LibraryScreenState,
    goToReader: (BookItem) -> Unit,
    goToDetail: (BookItem) -> Unit,
    scaffoldPadding: PaddingValues,
    requestHideNavigator: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onShowFilterSheet: () -> Unit = {},
    onNavigateToSources: () -> Unit = {}
) {
    val hideNavigation by rememberUpdatedState(requestHideNavigator)
    LaunchedEffect(vm) { vm.loadLastReadInfo() }
    LaunchedEffect(state.selectionMode) { hideNavigation(state.selectionMode) }

    LibraryScreen(
        state = state,
        modifier = modifier,
        goToLatestChapter = goToReader,
        onDismissResume = vm::dismissResumeCard,
        categorySelection = vm::getDefaultValue,
        onUpdateCategory = vm::updateCategory,
        onDismissUpdate = vm::hideUpdateCategoryDialog,
        onMarkAsRead = { vm.withSelection(state) { vm.markAsReadWithUndo(it) } },
        onMarkAsNotRead = { vm.withSelection(state) { vm.markAsUnreadWithUndo(it) } },
        onDownload = {
            vm.downloadChapters(state.selectedBookIds.toList())
            vm.unselectAll()
        },
        onDownloadUnread = { vm.withSelection(state) { vm.downloadUnreadChapters(it) } },
        onDelete = { vm.withSelection(state) { ids -> runCatching { vm.deleteUseCase.unFavoriteBook(ids) } } },
        scaffoldPadding = scaffoldPadding,
        onDismissCategories = vm::unselectAll,
        onSaveCategories = { added, removed ->
            vm.withSelection(state) { ids ->
                vm.getCategory.insertBookCategory(added.flatMap { it.toBookCategory(ids) })
                vm.getCategory.deleteBookCategory(removed.flatMap { it.toBookCategory(ids) })
                vm.resetAllPagination()
            }
        }
    ) {
        val prefetch = koinInject<BookPrefetchService>()
        LibraryContent(
            state = state,
            display = vm.displayOptions(),
            booksForPage = { vm.getLibraryForCategoryIndexAsState(it) },
            onBook = { book ->
                if (state.selectionMode) vm.toggleSelection(book.id) else goToDetail(book)
            },
            onLongBook = { vm.toggleSelection(it.id) },
            goToLatestChapter = goToReader,
            onPageChange = vm::setSelectedPage,
            onNavigateToSources = onNavigateToSources,
            onShowFilterSheet = onShowFilterSheet,
            onImportEpub = { vm.setShowImportEpubDialog(true) },
            onImportPdf = { vm.setShowImportPdfDialog(true) },
            onSaveScrollPosition = vm::saveScrollPosition,
            getScrollPosition = vm::getScrollPosition,
            onLoadMore = vm::loadMoreBooks,
            onPrefetch = prefetch::prefetchMultiple,
        )
    }
}

@Composable
private fun LibraryViewModel.displayOptions() = LibraryDisplayOptions(
    downloadCounts = if (showDownloadedChaptersBadge.value) {
        downloadedChapterCounts.collectAsState(persistentMapOf()).value
    } else persistentMapOf(),
    showCountInCategory = this.showCountInCategory.value,
    showCategoryTabs = this.showCategoryTabs.value,
    showUnreadBadge = this.unreadBadge.value,
    showReadBadge = this.readBadge.value,
    showGoToLastChapterBadge = this.goToLastChapterBadge.value,
    showDownloadedChaptersBadge = this.showDownloadedChaptersBadge.value,
    showUnreadChaptersBadge = this.showUnreadChaptersBadge.value,
    showLocalMangaBadge = this.showLocalMangaBadge.value,
    showLanguageBadge = this.showLanguageBadge.value,
)

private fun LibraryViewModel.withSelection(state: LibraryScreenState, action: suspend (List<Long>) -> Unit) {
    val ids = state.selectedBookIds.toList()
    scope.launch(ioDispatcher) {
        action(ids)
        unselectAll()
    }
}
