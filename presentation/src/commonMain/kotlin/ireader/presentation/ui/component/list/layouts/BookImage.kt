package ireader.presentation.ui.component.list.layouts

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import ireader.core.icons.Icons
import ireader.core.icons.filled.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.domain.models.BookCover
import ireader.domain.models.entities.BaseBook
import ireader.presentation.ui.component.LocalPerformanceConfig
import ireader.presentation.ui.component.PerformanceConfig
import ireader.presentation.ui.component.components.IBookImageComposable

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BookImage(
    modifier: Modifier = Modifier,
    onClick: (BaseBook) -> Unit = {},
    onLongClick: (BaseBook) -> Unit = {},
    book: BaseBook,
    ratio: Float = 0.70f,
    selected: Boolean = false,
    header: ((url: String) -> Map<String, String>?)? = null,
    onlyCover: Boolean = false,
    comfortableMode: Boolean = false,
    author: String = "",
    performanceConfig: PerformanceConfig = LocalPerformanceConfig.current,
    badge: @Composable BoxScope.() -> Unit,
) {
    val cover = remember(book) { BookCover.from(book) }
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium

    Column(
        modifier = modifier
            .semantics {
                this.selected = selected
                if (onlyCover && !comfortableMode) contentDescription = book.title
            }
            .combinedClickable(
                role = Role.Button,
                onClick = { onClick(book) },
                onLongClick = { onLongClick(book) }
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ratio)
                .clip(shape)
                .background(colors.surfaceContainerHigh)
                .then(if (selected) Modifier.border(3.dp, colors.primary, shape) else Modifier)
        ) {
            IBookImageComposable(
                image = cover,
                modifier = Modifier.matchParentSize(),
                headers = header,
                crossfadeDurationMs = performanceConfig.crossfadeDurationMs,
                missingCoverLabel = if (onlyCover && !comfortableMode) {
                    { CompactBookTitle(book.title, Modifier.align(Alignment.BottomStart)) }
                } else null
            )
            if (!onlyCover && !comfortableMode) {
                CompactBookTitle(book.title, Modifier.align(Alignment.BottomStart), author)
            }
            if (selected) {
                Box(
                    modifier = Modifier.matchParentSize().background(colors.primary.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.background(colors.primary, CircleShape).padding(6.dp).size(22.dp),
                        tint = colors.onPrimary
                    )
                }
            }
            badge()
        }

        if (comfortableMode) {
            BookCaption(
                title = book.title,
                author = author,
                color = if (selected) colors.primary else colors.onSurface,
                modifier = Modifier.padding(top = 7.dp, start = 2.dp, end = 2.dp),
            )
        }
    }
}

@Composable
private fun CompactBookTitle(title: String, modifier: Modifier = Modifier, author: String = "") {
    val scrim = remember {
        Brush.verticalGradient(
            0f to Color.Transparent,
            0.45f to Color.Black.copy(alpha = 0.68f),
            1f to Color.Black.copy(alpha = 0.94f),
        )
    }
    BookCaption(
        title = title,
        author = author,
        color = Color.White,
        modifier = modifier.fillMaxWidth().background(scrim)
            .padding(start = 10.dp, end = 10.dp, top = 32.dp, bottom = 10.dp),
    )
}

@Composable
private fun BookCaption(title: String, author: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (author.isNotBlank()) {
            Text(
                text = author,
                style = MaterialTheme.typography.bodySmall,
                color = color.copy(alpha = 0.84f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
