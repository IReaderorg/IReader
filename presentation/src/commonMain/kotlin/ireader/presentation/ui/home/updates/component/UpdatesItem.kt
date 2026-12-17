package ireader.presentation.ui.home.updates.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.outlined.CheckCircleOutline
import ireader.core.icons.outlined.Download
import ireader.domain.models.entities.UpdatesWithRelations
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.download
import ireader.i18n.resources.downloaded
import ireader.i18n.resources.read
import ireader.i18n.resources.select
import ireader.i18n.resources.unread
import ireader.i18n.resources.view_novel_details
import ireader.presentation.ui.component.components.IBookImageComposable
import ireader.presentation.ui.component.components.ReaderCheckbox
import ireader.presentation.ui.component.reusable_composable.AppIconButton

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun UpdatesItem(
    book: UpdatesWithRelations,
    isSelected: Boolean,
    onClickItem: (UpdatesWithRelations) -> Unit,
    onLongClickItem: (UpdatesWithRelations) -> Unit,
    onClickCover: (UpdatesWithRelations) -> Unit,
    onClickDownload: (UpdatesWithRelations) -> Unit,
    modifier: Modifier = Modifier,
    isDownloadable: Boolean = !book.downloaded
) {
    val colors = MaterialTheme.colorScheme
    val status = localize(if (book.read) Res.string.read else Res.string.unread)
    val details = localize(Res.string.view_novel_details)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                role = Role.Button,
                onClick = { onClickItem(book) },
                onLongClick = { onLongClickItem(book) }
            )
            .semantics {
                selected = isSelected
                stateDescription = status
            }
            .then(if (isSelected) Modifier.background(colors.primaryContainer) else Modifier)
            .padding(start = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(48.dp, 64.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(role = Role.Button) { onClickCover(book) }
                .semantics { contentDescription = details }
        ) {
            IBookImageComposable(image = book.coverData, modifier = Modifier.fillMaxSize())
        }
        UpdateTitle(book, isSelected, Modifier.weight(1f).padding(start = 12.dp))
        ReaderCheckbox(isSelected, localize(Res.string.select), { onLongClickItem(book) })
        if (isDownloadable) {
            AppIconButton(
                imageVector = Icons.Outlined.Download,
                contentDescription = localize(Res.string.download),
                onClick = { onClickDownload(book) }
            )
        } else {
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.CheckCircleOutline, localize(Res.string.downloaded), tint = colors.primary)
            }
        }
    }
}

@Composable
private fun UpdateTitle(book: UpdatesWithRelations, isSelected: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier) {
        Text(
            text = book.bookTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (book.read) FontWeight.Normal else FontWeight.SemiBold,
            color = when {
                isSelected -> colors.onPrimaryContainer
                book.read -> colors.onSurfaceVariant
                else -> colors.onSurface
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = book.chapterName,
            style = MaterialTheme.typography.bodySmall,
            color = if (isSelected) colors.onPrimaryContainer else colors.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
