package ireader.presentation.ui.component.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.unit.dp
import ireader.domain.models.DisplayMode
import ireader.presentation.core.theme.LocalEInkMode
import ireader.presentation.ui.component.AnimationPolicy
import ireader.presentation.ui.component.LocalPerformanceConfig
import ireader.presentation.ui.component.animations.animateFloat
import ireader.presentation.ui.component.animations.infiniteRepeatable
import ireader.presentation.ui.component.animations.tween
import ireader.presentation.ui.component.list.LayoutComposable
import ireader.presentation.ui.component.list.bookGridColumns
import ireader.presentation.ui.component.list.layouts.BookListRow

@Composable
fun BookShimmerLoading(
    modifier: Modifier = Modifier,
    columns: Int = bookGridColumns(),
    layout: DisplayMode = DisplayMode.CompactGrid,
    itemCount: Int = 12
) {
    val animate = !LocalEInkMode.current && !AnimationPolicy.animationsDisabled &&
        LocalPerformanceConfig.current.animationDurationMs > 0
    // Share one pulse, read only while drawing. No per-cover transitions or layout changes.
    val pulse = if (animate) {
        rememberInfiniteTransition(label = "Loading books").animateFloat(
            initialValue = 0.07f,
            targetValue = 0.14f,
            animationSpec = infiniteRepeatable(tween(850), RepeatMode.Reverse),
            label = "Cover tint"
        )
    } else null
    val ink = MaterialTheme.colorScheme.onSurface
    val tint = Modifier.drawBehind { drawRect(ink, alpha = pulse?.value ?: 0.1f) }

    @Composable
    fun PlaceholderCaption() {
        val line = Modifier.clip(MaterialTheme.shapes.extraSmall).then(tint)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Spacer(Modifier.fillMaxWidth(0.78f).height(14.dp).then(line))
            Spacer(Modifier.fillMaxWidth(0.48f).height(11.dp).then(line))
        }
    }

    LayoutComposable(
        itemCount = itemCount,
        layout = layout,
        scrollState = rememberLazyListState(),
        gridState = rememberLazyGridState(),
        columns = columns,
        key = { it },
        modifier = modifier.progressSemantics(),
        userScrollEnabled = false
    ) {
        if (layout == DisplayMode.List) {
            BookListRow(cover = { Spacer(it.then(tint)) }) {
                PlaceholderCaption()
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Spacer(
                    Modifier.fillMaxWidth().aspectRatio(BookImageCover.Book.ratio)
                        .clip(MaterialTheme.shapes.medium).then(tint)
                )
                if (layout == DisplayMode.ComfortableGrid) PlaceholderCaption()
            }
        }
    }
}
