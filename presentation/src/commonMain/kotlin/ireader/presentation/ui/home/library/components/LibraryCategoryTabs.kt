package ireader.presentation.ui.home.library.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import ireader.domain.models.entities.CategoryWithCount
import ireader.i18n.resources.*
import ireader.presentation.ui.component.animations.scrollToPageRespectingPolicy
import ireader.presentation.ui.component.components.ReaderScrollableTabs
import ireader.presentation.ui.component.components.SegmentOption
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.launch

@Composable
fun ScrollableTabs(
    libraryTabs: ImmutableList<CategoryWithCount>,
    pagerState: androidx.compose.foundation.pager.PagerState,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    showCounts: Boolean = false,
) {
    if (!visible || libraryTabs.isEmpty()) return
    val scope = rememberCoroutineScope()
    val current = pagerState.currentPage.coerceIn(libraryTabs.indices)
    ReaderScrollableTabs(
        modifier = modifier,
        itemCount = libraryTabs.size,
        selectedIndex = current,
        key = { libraryTabs[it].id },
        onSelectedChange = { index -> scope.launch { pagerState.scrollToPageRespectingPolicy(index) } },
    ) { index ->
        val tab = libraryTabs[index]
        SegmentOption(tab.visibleName, tab.bookCount.takeIf { showCounts })
    }
}
