package ireader.presentation.ui.component.list.layouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import ireader.core.icons.Icons
import ireader.core.icons.filled.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.i18n.resources.*
import ireader.i18n.resources.Res

@Composable
fun LibraryBadges(
    unread: Int?,
    downloaded: Int?,
    modifier: Modifier = Modifier,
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

    if (unread == null && downloaded == null && !isLocal && language == null && !isPinned && !isArchived) return

    Column(
        modifier = modifier.padding(start = 6.dp, top = 6.dp, end = if (reserveShortcutSpace) 42.dp else 6.dp)
    ) {
        // Pin indicator at the top
        if (isPinned) {
            Row {
                Icon(
                    imageVector = Icons.Default.PushPin,
                    contentDescription = localizeHelper.localize(Res.string.pinned_sources),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(2.dp)
                )
            }
        }
        
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (unread != null && unread > 0) {
                BookCoverBadge(
                    text = "$unread",
                    backgroundColor = MaterialTheme.colorScheme.primary,
                    textColor = MaterialTheme.colorScheme.onPrimary
                )
            }
            if (downloaded != null && downloaded > 0) {
                BookCoverBadge(
                    text = "$downloaded",
                    backgroundColor = MaterialTheme.colorScheme.tertiary,
                    textColor = MaterialTheme.colorScheme.onTertiary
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
}

@Composable
fun BookCoverBadge(
    text: String,
    backgroundColor: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        color = textColor
    )
}
