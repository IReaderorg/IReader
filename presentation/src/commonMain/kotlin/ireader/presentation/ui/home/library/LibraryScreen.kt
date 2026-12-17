package ireader.presentation.ui.home.library

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import ireader.domain.models.entities.BookItem
import ireader.domain.models.entities.Category
import ireader.presentation.ui.home.library.components.EditCategoriesDialog
import ireader.presentation.ui.home.library.components.ResumeReadingCard
import ireader.presentation.ui.home.library.ui.LibraryContent
import ireader.presentation.ui.home.library.ui.LibrarySelectionBar
import ireader.presentation.ui.home.library.viewmodel.LibraryViewModel

@ExperimentalAnimationApi
@Composable
fun LibraryScreen(
    modifier: Modifier = Modifier,
    vm: LibraryViewModel,
    goToLatestChapter: (book: BookItem) -> Unit = {},
    onBook: (book: BookItem) -> Unit,
    onLongBook: (book: BookItem) -> Unit,
    onDownload: () -> Unit,
    onDownloadUnread: () -> Unit,
    onMarkAsRead: () -> Unit,
    onMarkAsNotRead: () -> Unit,
    onDelete: () -> Unit,
    refreshUpdate: () -> Unit,
    onClickChangeCategory: () -> Unit,
    scaffoldPadding: PaddingValues,
    requestHideBottomNav: (Boolean) -> Unit,
    onPagerPageChange: (page: Int) -> Unit,
    showCategoryDialog: Boolean = false,
    editCategoryOnConfirm: () -> Unit,
    editCategoryDismissDialog: () -> Unit,
    editCategoryOnAddToInsertQueue: (Category) -> Unit,
    editCategoryOnRemoteInInsertQueue: (Category) -> Unit,
    editCategoryOnRemoteInDeleteQueue: (Category) -> Unit,
    editCategoryOnAddDeleteQueue: (Category) -> Unit,
    showFilterSheet: Boolean = false,
    onShowFilterSheet: () -> Unit = {},
    onHideFilterSheet: () -> Unit = {},
    onNavigateToSources: () -> Unit = {}
) {
    // Collect state from ViewModel
    val state by vm.state.collectAsState()

    val showResumeCard = state.isResumeCardVisible && !state.selectionMode

    LaunchedEffect(state.selectionMode) {
        requestHideBottomNav(state.selectionMode)
    }

    LaunchedEffect(Unit) { vm.loadLastReadInfo() }

    Surface(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(scaffoldPadding).fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                LibraryContent(
                    vm = vm,
                    onBook = onBook,
                    onLongBook = onLongBook,
                    goToLatestChapter = goToLatestChapter,
                    onPageChanged = onPagerPageChange,
                    onNavigateToSources = onNavigateToSources,
                    onShowFilterSheet = onShowFilterSheet
                )
            }

            ResumeReadingCard(
                lastRead = state.lastReadInfo,
                onResume = {
                    state.lastReadInfo?.let { info ->
                        val bookItem = BookItem(
                            id = info.novelId,
                            sourceId = 0,
                            title = info.novelTitle,
                            cover = info.coverUrl,
                            customCover = info.coverUrl
                        )
                        goToLatestChapter(bookItem)
                    }
                },
                onDismiss = { vm.dismissResumeCard() },
                isVisible = showResumeCard
            )

            // Pre-compute filtered categories to avoid recalculation on each recomposition
            val nonSystemCategories = remember(state.categories) {
                state.categories.filter { !it.category.isSystemCategory }
            }


            EditCategoriesDialog(
                vm = vm,
                showDialog = showCategoryDialog,
                onConfirm = editCategoryOnConfirm,
                dismissDialog = editCategoryDismissDialog,
                onAddDeleteQueue = editCategoryOnAddDeleteQueue,
                onRemoteInInsertQueue = editCategoryOnRemoteInInsertQueue,
                onAddToInsertQueue = editCategoryOnAddToInsertQueue,
                onRemoteInDeleteQueue = editCategoryOnRemoteInDeleteQueue,
                categories = nonSystemCategories
            )

            // Update Category Dialog
            if (state.showUpdateCategoryDialog) {
                ireader.presentation.ui.home.library.components.UpdateCategoryDialog(
                    categories = nonSystemCategories.map { it.category },
                    onCategorySelected = { category -> vm.updateCategory(category.id) },
                    onDismiss = { vm.hideUpdateCategoryDialog() }
                )
            }

            LibrarySelectionBar(
                visible = state.selectionMode,
                onClickChangeCategory = onClickChangeCategory,
                onClickDeleteDownload = onDelete,
                onClickDownload = onDownload,
                onClickDownloadUnread = onDownloadUnread,
                onClickMarkAsRead = onMarkAsRead,
                onClickMarkAsUnread = onMarkAsNotRead
            )
        }
    }
}
