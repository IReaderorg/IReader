package ireader.presentation.ui.component.list.layouts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.BaseBook
import ireader.presentation.ui.component.LocalPerformanceConfig
import ireader.presentation.ui.component.PerformanceConfig
import ireader.presentation.ui.component.components.IBookImageComposable

@Composable
fun LinearBookItem(
    book: BaseBook,
    author: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    headers: ((url: String) -> Map<String, String>?)? = null,
    performanceConfig: PerformanceConfig = LocalPerformanceConfig.current,
    onResume: (() -> Unit)? = null,
    details: @Composable () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    BookListRow(
        modifier = modifier
            .semantics { this.selected = selected }
            .background(if (selected) colors.secondaryContainer.copy(alpha = 0.68f) else Color.Transparent),
        cover = { bounds ->
            IBookImageComposable(
                book = book,
                modifier = bounds.background(colors.surfaceContainerHigh)
                    .then(if (selected) Modifier.border(2.dp, colors.primary, shape) else Modifier),
                headers = headers,
                crossfadeDurationMs = performanceConfig.crossfadeDurationMs
            )
        }
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) colors.onSecondaryContainer else colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (author.isNotBlank()) {
                Text(
                    text = author,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            details()
        }
        if (onResume != null) {
            GoToLastReadComposable(modifier = Modifier.width(48.dp), onClick = onResume)
        }
    }
}

@Composable
internal fun BookListRow(
    cover: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        cover(Modifier.size(56.dp, 84.dp).clip(MaterialTheme.shapes.small))
        content()
    }
}
