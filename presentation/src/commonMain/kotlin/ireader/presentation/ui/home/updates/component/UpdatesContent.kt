package ireader.presentation.ui.home.updates.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import ireader.core.util.asRelativeTimeString
import ireader.domain.models.entities.UpdatesWithRelations
import ireader.domain.utils.extensions.toLocalDateOnly
import ireader.domain.utils.extensions.todayStartMillis
import ireader.domain.utils.extensions.yesterdayStartMillis
import ireader.i18n.localize
import ireader.i18n.resources.*
import ireader.i18n.resources.Res
import ireader.presentation.ui.component.animations.spring
import ireader.presentation.ui.component.animations.tween
import ireader.presentation.ui.component.navigationContentPadding
import ireader.presentation.ui.component.text_related.TextSection
import ireader.presentation.ui.home.HomeSectionHeader
import ireader.presentation.ui.home.updates.viewmodel.UpdatesPaginationState
import ireader.presentation.ui.home.updates.viewmodel.UpdatesScreenState

private val ItemPlacementSpec = spring<IntOffset>(
    stiffness = Spring.StiffnessMedium,
    dampingRatio = Spring.DampingRatioNoBouncy
)
private val ItemFadeOutSpec = tween<Float>(durationMillis = 180, easing = FastOutSlowInEasing)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun UpdatesContent(
    state: UpdatesScreenState,
    onClickItem: (UpdatesWithRelations) -> Unit,
    onLongClickItem: (UpdatesWithRelations) -> Unit,
    onClickCover: (UpdatesWithRelations) -> Unit,
    onClickDownload: (UpdatesWithRelations) -> Unit,
    onCheckForMore: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val updates = state.updates
    val selection = state.selectedChapterIds
    val updateHistory = state.updateHistory
    val paginationState = state.paginationState

    val listState = rememberLazyListState()

    val showSectionTitle = updates.isNotEmpty() && updateHistory.isNotEmpty()
    val totalItemsCount = remember(updates, showSectionTitle) {
        updates.size + state.totalCount + if (showSectionTitle) 1 else 0
    }
    val currentCheck by rememberUpdatedState(onCheckForMore)
    LaunchedEffect(listState, totalItemsCount) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }.collect { index ->
            if (index != null) currentCheck(index, totalItemsCount)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = navigationContentPadding(
            top = 8.dp,
            bottom = if (selection.isEmpty()) 16.dp else 88.dp
        )
    ) {
        // New Updates Section
        if (showSectionTitle) {
            item(key = "updates_header") {
                TextSection(text = localize(Res.string.new_updates))
            }
        }

        updates.forEach { (date, updatesList) ->
            item(key = "date_$date") {
                val title = when (date.date) {
                    todayStartMillis().toLocalDateOnly() -> localize(Res.string.relative_time_today)
                    yesterdayStartMillis().toLocalDateOnly() -> localize(Res.string.yesterday)
                    else -> date.date.asRelativeTimeString()
                }
                HomeSectionHeader(title, updatesList.size)
            }
            items(
                count = updatesList.size,
                key = { index -> "update_${updatesList[index].chapterId}" },
                contentType = { "update_item" }
            ) { index ->
                val update = updatesList[index]
                UpdatesItem(
                    update,
                    modifier = Modifier.animateItem(
                        fadeInSpec = null,
                        placementSpec = ItemPlacementSpec,
                        fadeOutSpec = ItemFadeOutSpec
                    ),
                    isSelected = update.chapterId in selection,
                    onClickItem = onClickItem,
                    onLongClickItem = onLongClickItem,
                    onClickCover = onClickCover,
                    onClickDownload = onClickDownload,
                    isDownloadable = !update.downloaded
                )
            }
        }

        // Update History Section
        if (updateHistory.isNotEmpty()) {
            item(key = "history_header") {
                TextSection(text = localize(Res.string.update_history))
            }
            items(
                count = updateHistory.size,
                key = { index -> "history_${updateHistory[index].id}" },
                contentType = { "history_item" }
            ) { index ->
                UpdateHistoryItem(
                    modifier = Modifier.animateItem(
                        fadeInSpec = null,
                        placementSpec = ItemPlacementSpec,
                        fadeOutSpec = ItemFadeOutSpec
                    ),
                    history = updateHistory[index]
                )
            }
        }

        // Pagination footer
        item(key = "pagination_footer") {
            UpdatesPaginationFooter(
                paginationState = paginationState
            )
        }
    }
}

@Composable
private fun UpdatesPaginationFooter(
    paginationState: UpdatesPaginationState
) {
    // Only show loading indicator when actively loading more items
    if (paginationState.isLoadingMore) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        }
    }
}
