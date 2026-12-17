package ireader.presentation.ui.home.updates

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.Refresh
import ireader.domain.models.entities.UpdatesWithRelations
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.check_for_updates
import ireader.i18n.resources.refresh
import ireader.presentation.core.ui.ReaderFloatingActionButton
import ireader.presentation.ui.component.LocalNavigationOverlayHeight
import ireader.presentation.ui.home.updates.component.UpdateEditBar
import ireader.presentation.ui.home.updates.component.UpdateProgressIndicator
import ireader.presentation.ui.home.updates.component.UpdatesContent
import ireader.presentation.ui.home.updates.component.UpdatesEmptyState
import ireader.presentation.ui.home.updates.viewmodel.UpdatesScreenState

@Composable
fun UpdateScreen(
    state: UpdatesScreenState,
    onUpdate: (UpdatesWithRelations) -> Unit,
    onLongUpdate: (UpdatesWithRelations) -> Unit,
    onCoverUpdate: (UpdatesWithRelations) -> Unit,
    onDownloadUpdate: (UpdatesWithRelations) -> Unit,
    onBottomBarDownload: () -> Unit,
    onBottomBarMarkAsRead: () -> Unit,
    onBottomBookMark: () -> Unit,
    onRefresh: () -> Unit,
    onCheckForMore: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isLoading = state.isLoading
    val isEmpty = state.isEmpty
    val hasSelection = state.hasSelection
    val isRefreshing = state.isRefreshing
    val updateProgress = state.updateProgress

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        when {
            isEmpty && isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        strokeWidth = 2.5.dp
                    )
                }
            }
            isEmpty -> UpdatesEmptyState()
            else -> UpdatesContent(
                state = state,
                onCheckForMore = onCheckForMore,
                onClickItem = onUpdate,
                onLongClickItem = onLongUpdate,
                onClickCover = onCoverUpdate,
                onClickDownload = onDownloadUpdate
            )
        }

        if (hasSelection) {
            UpdateEditBar(
                state = state,
                onBottomBarDownload = onBottomBarDownload,
                onBottomBarMarkAsRead = onBottomBarMarkAsRead,
                onBottomBookMark = onBottomBookMark
            )
        }

        // Subtle top progress line when loading in background - zero layout shift
        if (isLoading && !isEmpty) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.TopCenter)
            )
        }

        // Progress indicator when refreshing
        if (isRefreshing || updateProgress != null) {
            UpdateProgressIndicator(
                progress = updateProgress,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // FAB for refresh action
        if (isEmpty && !isLoading && !isRefreshing) {
            ReaderFloatingActionButton(
                title = localize(Res.string.check_for_updates),
                icon = Icons.Default.Refresh,
                onClick = onRefresh,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = LocalNavigationOverlayHeight.current).padding(16.dp)
            )
        }
    }
}
