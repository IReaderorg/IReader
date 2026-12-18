package ireader.presentation.ui.book.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.Archive
import ireader.core.icons.filled.DoneAll
import ireader.core.icons.filled.Info
import ireader.core.icons.filled.Schedule
import ireader.core.source.Source
import ireader.core.source.model.MangaInfo
import ireader.presentation.ui.core.coil.rememberBookCover
import ireader.domain.models.entities.Book
import ireader.i18n.resources.*
import ireader.presentation.ui.component.components.IBookImageComposable
import ireader.presentation.ui.component.components.ReaderSurface
import ireader.presentation.ui.core.modifier.clickableNoIndication
import ireader.presentation.ui.core.theme.LocalLocalizeHelper

@Composable
fun ModernBookHeader(
    book: Book,
    source: Source?,
    onTitle: (String) -> Unit,
    onCopyTitle: (String) -> Unit,
    onCoverClick: (() -> Unit)? = null,
    chapterCount: Int,
    readCount: Int,
    onTracking: (() -> Unit)? = null,
    isTracked: Boolean = false,
    modifier: Modifier = Modifier
) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    val coverLabel = strings.localize(Res.string.book_cover)
    val cover = rememberBookCover(book)
    val colors = MaterialTheme.colorScheme
    ReaderSurface(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        containerColor = colors.surfaceContainerLow,
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val largeType = LocalDensity.current.fontScale >= 1.3f
                IBookImageComposable(
                    image = cover,
                    modifier = Modifier
                        .width(if (largeType) 88.dp else 104.dp)
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(14.dp))
                        .semantics { contentDescription = coverLabel }
                        .then(
                            if (onCoverClick == null) Modifier
                            else Modifier.clickable(role = Role.Button, onClick = onCoverClick)
                        )
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!source?.name.isNullOrBlank()) {
                        Text(
                            text = source.name,
                            color = colors.primary,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = book.title,
                        modifier = Modifier.semantics { heading() }.clickableNoIndication(
                            onClick = { if (book.title.isNotBlank()) onTitle(book.title) },
                            onLongClick = { if (book.title.isNotBlank()) onCopyTitle(book.title) }
                        ),
                        style = if (largeType) MaterialTheme.typography.titleMedium
                            else MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (book.author.isNotBlank()) {
                        Text(
                            text = book.author,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BookStatus(book.status, book.isArchived)
                }
            }
            BookStatsCard(
                chapterCount = chapterCount,
                readCount = readCount,
                onTracking = onTracking,
                isTracked = isTracked
            )
        }
    }
}

@Composable
private fun BookStatus(status: Long, archived: Boolean) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    val colors = MaterialTheme.colorScheme
    val label = when (status) {
        MangaInfo.ONGOING -> Res.string.book_status_ongoing
        MangaInfo.COMPLETED -> Res.string.completed
        MangaInfo.LICENSED -> Res.string.book_status_licensed
        MangaInfo.PUBLISHING_FINISHED -> Res.string.book_status_finished
        MangaInfo.CANCELLED -> Res.string.book_status_cancelled
        MangaInfo.ON_HIATUS -> Res.string.book_status_hiatus
        else -> Res.string.unknown
    }
    FlowRow(
        modifier = Modifier.padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.background(colors.primaryContainer.copy(alpha = 0.68f), MaterialTheme.shapes.small)
                .padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            val icon = when (status) {
                MangaInfo.ONGOING -> Icons.Default.Schedule
                MangaInfo.COMPLETED, MangaInfo.PUBLISHING_FINISHED -> Icons.Default.DoneAll
                else -> Icons.Default.Info
            }
            Icon(icon, contentDescription = null, tint = colors.onPrimaryContainer, modifier = Modifier.size(14.dp))
            Text(
                strings.localize(label), style = MaterialTheme.typography.labelMedium, color = colors.onPrimaryContainer
            )
        }
        if (archived) {
            Row(
                modifier = Modifier.background(colors.tertiaryContainer, MaterialTheme.shapes.small)
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    Icons.Default.Archive, contentDescription = null,
                    tint = colors.onTertiaryContainer, modifier = Modifier.size(14.dp)
                )
                Text(
                    strings.localize(Res.string.archived),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onTertiaryContainer
                )
            }
        }
    }
}
