package ireader.presentation.ui.component.list.layouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.PushPin
import ireader.i18n.resources.*
import ireader.i18n.resources.Res
import ireader.presentation.ui.core.theme.LocalLocalizeHelper

@Composable
fun LibraryBadges(
    unread: Int?,
    downloaded: Int?,
    modifier: Modifier = Modifier,
    read: Int? = null,
    inline: Boolean = false,
    isLocal: Boolean = false,
    sourceId: Long? = null,
    showLanguage: Boolean = false,
    isPinned: Boolean = false,
    isArchived: Boolean = false,
    reserveShortcutSpace: Boolean = false,
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    // Get language from catalog if needed
    val language = if (showLanguage && sourceId != null) {
        val catalogStore = org.koin.compose.koinInject<ireader.domain.catalogs.CatalogStore>()
        catalogStore.get(sourceId)?.source?.lang
    } else null

    val hasCount = (unread ?: 0) > 0 || (read ?: 0) > 0 || (downloaded ?: 0) > 0
    val hasStatus = isLocal || !language.isNullOrBlank() || isPinned || isArchived
    if (!hasCount && !hasStatus) return

    val colors = MaterialTheme.colorScheme
    FlowRow(
        modifier = if (inline) modifier else modifier.padding(
            start = 6.dp, top = 6.dp, end = if (reserveShortcutSpace) 44.dp else 6.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (isPinned) {
            Icon(
                imageVector = Icons.Default.PushPin,
                contentDescription = localizeHelper.localize(Res.string.pinned_sources),
                tint = colors.onPrimaryContainer,
                modifier = Modifier.background(colors.primaryContainer, CircleShape).padding(3.dp).size(14.dp),
            )
        }
        if (unread != null && unread > 0) {
            ChapterCountBadge(
                unread, localizeHelper.localize(Res.string.unread), colors.primary, colors.onPrimary, inline,
            )
        }
        if (read != null && read > 0) {
            ChapterCountBadge(
                read, localizeHelper.localize(Res.string.read_chapters), colors.secondary, colors.onSecondary, inline,
            )
        }
        if (downloaded != null && downloaded > 0) {
            ChapterCountBadge(
                downloaded, localizeHelper.localize(Res.string.downloaded), colors.tertiary, colors.onTertiary, inline,
            )
        }
        if (isLocal) {
            BookCoverBadge(
                text = localizeHelper.localize(Res.string.local),
                backgroundColor = MaterialTheme.colorScheme.secondary,
                textColor = MaterialTheme.colorScheme.onSecondary
            )
        }
        if (isArchived) {
            BookCoverBadge(
                text = localizeHelper.localize(Res.string.archived_1),
                backgroundColor = MaterialTheme.colorScheme.error,
                textColor = MaterialTheme.colorScheme.onError
            )
        }
        if (language != null && language.isNotEmpty()) {
            BookCoverBadge(
                text = language.take(2).uppercase(),
                backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                textColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ChapterCountBadge(count: Int, label: String, background: Color, content: Color, inline: Boolean) {
    val description = "$label $count"
    BookCoverBadge(
        text = if (inline) description else count.toString(),
        backgroundColor = if (inline) background.copy(alpha = 0.1f) else background,
        textColor = if (inline) background else content,
        modifier = if (inline) Modifier else Modifier.semantics { contentDescription = description },
    )
}

@Composable
fun BookCoverBadge(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(7.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        color = textColor
    )
}
