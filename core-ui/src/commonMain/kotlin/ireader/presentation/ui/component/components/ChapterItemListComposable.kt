package ireader.presentation.ui.component.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.AutoStories
import ireader.core.icons.filled.Bookmark
import ireader.core.icons.filled.Check
import ireader.core.icons.filled.CheckCircle
import ireader.core.icons.filled.Translate
import ireader.domain.models.entities.Chapter
import ireader.domain.models.prefs.PreferenceValues
import ireader.domain.utils.extensions.asRelativeTimeString
import ireader.domain.utils.extensions.toLocalDate
import ireader.i18n.resources.*
import ireader.presentation.ui.core.theme.LocalLocalizeHelper

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChapterRow(
        modifier: Modifier = Modifier,
        chapter: Chapter,
        onItemClick: () -> Unit,
        onLongClick: () -> Unit = {},
        isLastRead: Boolean = false,
        isSelected: Boolean = false,
        isLoading: Boolean = false,
        showNumber: Boolean = true,
        hasTranslation: Boolean = false,
) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    val colors = MaterialTheme.colorScheme
    val background = when {
        isSelected -> colors.primaryContainer.copy(alpha = 0.8f)
        isLastRead -> colors.primary.copy(alpha = 0.1f)
        else -> Color.Transparent
    }
    val progress = when {
        isLastRead -> strings.localize(Res.string.last_read)
        chapter.read -> strings.localize(Res.string.read)
        else -> strings.localize(Res.string.unread)
    }
    val subtitle = remember(chapter.dateUpload, chapter.translator) {
        buildString {
            if (chapter.dateUpload > 0) {
                val date = chapter.dateUpload.toLocalDate().date
                append(date.asRelativeTimeString(PreferenceValues.RelativeTime.Seconds))
            }
            if (chapter.translator.isNotBlank()) {
                if (isNotEmpty()) append("  \u2022  ")
                append(chapter.translator)
            }
        }
    }
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp)
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .combinedClickable(
                interactionSource = null,
                indication = PillIndication(colors.primary),
                role = Role.Button,
                onClick = onItemClick,
                onLongClick = onLongClick
            )
            .semantics {
                selected = isSelected
                stateDescription = progress
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val numbered = showNumber && chapter.isRecognizedNumber
        if (isSelected || isLastRead || numbered) {
            Box(
                modifier = Modifier.defaultMinSize(36.dp, 36.dp)
                    .background(
                        if (isSelected || isLastRead) colors.primary else colors.surfaceContainerHigh,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected || isLastRead) {
                    Icon(
                        imageVector = if (isSelected) Icons.Default.Check else Icons.Default.AutoStories,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = colors.onPrimary
                    )
                } else {
                    Text(
                        chapter.number.toString().removeSuffix(".0"),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val title = if (numbered && (isSelected || isLastRead)) {
                "${chapter.number.toString().removeSuffix(".0")}.  ${chapter.name}"
            } else chapter.name
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isLastRead || isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = when {
                    isSelected -> colors.onPrimaryContainer
                    isLastRead -> colors.primary
                    chapter.read -> colors.onSurfaceVariant.copy(alpha = 0.82f)
                    else -> colors.onSurface
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val cached = chapter.content.isNotEmpty()
            val hasIndicator = chapter.bookmark || cached || hasTranslation || isLoading
            if (subtitle.isNotEmpty() || hasIndicator) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (subtitle.isNotEmpty()) {
                        Text(
                            text = subtitle,
                            modifier = Modifier.weight(1f, fill = false),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    val icon = Modifier.size(16.dp)
                    if (chapter.bookmark) {
                        Icon(Icons.Default.Bookmark, strings.localize(Res.string.bookmarked), icon, colors.primary)
                    }
                    if (cached) {
                        Icon(Icons.Default.CheckCircle, strings.localize(Res.string.cached), icon, colors.primary)
                    }
                    if (hasTranslation) {
                        Icon(Icons.Default.Translate, strings.localize(Res.string.translated), icon, colors.tertiary)
                    }
                    if (isLoading) CircularProgressIndicator(icon, strokeWidth = 2.dp)
                }
            }
        }
    }
}
