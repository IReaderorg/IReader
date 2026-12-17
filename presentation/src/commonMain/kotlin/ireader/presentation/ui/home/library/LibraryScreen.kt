package ireader.presentation.ui.home.library

import ireader.presentation.ui.component.LocalNavigationOverlayHeight
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import ireader.domain.models.entities.BookItem
import ireader.domain.models.entities.Category
import ireader.presentation.ui.home.library.components.EditCategoriesDialog
import ireader.presentation.ui.home.library.components.ResumeReadingCard
import ireader.presentation.ui.home.library.ui.LibrarySelectionBar
import ireader.presentation.ui.home.library.viewmodel.LibraryScreenState
import androidx.compose.ui.state.ToggleableState

@Composable
fun LibraryScreen(
    state: LibraryScreenState,
    goToLatestChapter: (BookItem) -> Unit,
    onDismissResume: () -> Unit,
    categorySelection: (Category) -> ToggleableState,
    onUpdateCategory: (Long) -> Unit,
    onDismissUpdate: () -> Unit,
    onDownload: () -> Unit,
    onDownloadUnread: () -> Unit,
    onMarkAsRead: () -> Unit,
    onMarkAsNotRead: () -> Unit,
    onDelete: () -> Unit,
    scaffoldPadding: PaddingValues,
    onSaveCategories: (List<Category>, List<Category>) -> Unit,
    onDismissCategories: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val showResumeCard = state.isResumeCardVisible && !state.selectionMode
    Surface(modifier = modifier.fillMaxSize()) {
        val overlay = LocalNavigationOverlayHeight.current
        val hasDock = state.selectionMode || (showResumeCard && state.lastReadInfo != null)
        val reserved = if (hasDock) overlay else 0.dp
        Column(Modifier.padding(scaffoldPadding).padding(bottom = reserved).fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                CompositionLocalProvider(LocalNavigationOverlayHeight provides overlay - reserved, content = content)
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
                onDismiss = onDismissResume,
                isVisible = showResumeCard
            )

            val nonSystemCategories = remember(state.categories) {
                state.categories.filter { !it.category.isSystemCategory }
            }

            var editingCategories by remember { mutableStateOf(false) }
            if (editingCategories && state.selectionMode) {
                EditCategoriesDialog(
                    categories = nonSystemCategories,
                    categorySelection = categorySelection,
                    onConfirm = { added, removed ->
                        editingCategories = false
                        onSaveCategories(added, removed)
                    },
                    onDismiss = {
                        editingCategories = false
                        onDismissCategories()
                    }
                )
            }

            if (state.showUpdateCategoryDialog) {
                ireader.presentation.ui.home.library.components.UpdateCategoryDialog(
                    categories = nonSystemCategories.map { it.category },
                    onCategorySelected = { category -> onUpdateCategory(category.id) },
                    onDismiss = onDismissUpdate
                )
            }

            LibrarySelectionBar(
                visible = state.selectionMode,
                onClickChangeCategory = { editingCategories = true },
                onClickDeleteDownload = onDelete,
                onClickDownload = onDownload,
                onClickDownloadUnread = onDownloadUnread,
                onClickMarkAsRead = onMarkAsRead,
                onClickMarkAsUnread = onMarkAsNotRead
            )
        }
    }
}
