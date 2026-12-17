package ireader.presentation.ui.reader.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import ireader.i18n.resources.Res
import ireader.i18n.resources.colors
import ireader.i18n.resources.fonts
import ireader.i18n.resources.general
import ireader.i18n.resources.reader
import ireader.presentation.ui.component.animations.scrollToPageRespectingPolicy
import ireader.presentation.ui.component.animations.tween
import ireader.presentation.ui.component.components.IrisSegmentedTabs
import ireader.presentation.ui.component.components.ReaderGlassSurface
import ireader.presentation.ui.component.components.SegmentOption
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch

/** Limit page text behind the sheet while leaving the outer rim translucent. */
@Composable
fun readerSettingsSurfaceColor() = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f)

@Composable
fun ReaderSettingsPanel(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    pageContent: @Composable (Int) -> Unit
) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    val tabs = remember(strings) {
        persistentListOf(
            SegmentOption(strings.localize(Res.string.reader)),
            SegmentOption(strings.localize(Res.string.general)),
            SegmentOption(strings.localize(Res.string.colors)),
            SegmentOption(strings.localize(Res.string.fonts))
        )
    }
    val pager = rememberPagerState { tabs.size }
    val scope = rememberCoroutineScope()
    ReaderGlassSurface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(
                Modifier.padding(vertical = 10.dp).size(36.dp, 4.dp)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.36f), CircleShape)
            )
            BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                val compact = maxWidth < 74.dp * tabs.size * LocalDensity.current.fontScale
                val perRow = if (compact) 2 else tabs.size
                val rows = remember(tabs, perRow) { tabs.chunked(perRow).map { it.toImmutableList() } }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    rows.forEachIndexed { row, options ->
                        val start = row * perRow
                        IrisSegmentedTabs(
                            options = options,
                            selectedIndex = pager.currentPage - start,
                            onSelectedChange = { index ->
                                scope.launch {
                                    val page = start + index
                                    if (reducedMotion) pager.scrollToPage(page)
                                    else pager.scrollToPageRespectingPolicy(page, animationSpec = tween(140))
                                }
                            },
                            reducedMotion = reducedMotion
                        )
                    }
                }
            }
            HorizontalPager(
                state = pager,
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = !reducedMotion,
                beyondViewportPageCount = 0
            ) { page -> pageContent(page) }
        }
    }
}
