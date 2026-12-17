package ireader.presentation.ui.home.updates.component

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.BookmarkBorder
import ireader.core.icons.filled.Done
import ireader.core.icons.filled.GetApp
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.bookmark
import ireader.i18n.resources.checking_for_updates_1
import ireader.i18n.resources.download
import ireader.i18n.resources.mark_as_read
import ireader.i18n.resources.no_new_update_available
import ireader.i18n.resources.no_updates_hint
import ireader.presentation.ui.component.LocalNavigationOverlayHeight
import ireader.presentation.ui.component.components.ReaderGlassSurface
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.core.ui.EmptyScreen
import ireader.presentation.ui.home.updates.viewmodel.UpdateProgress
import ireader.presentation.ui.home.updates.viewmodel.UpdatesScreenState

@Composable
fun UpdatesEmptyState() {
    EmptyScreen(
        text = localize(Res.string.no_new_update_available),
        description = localize(Res.string.no_updates_hint),
        icon = Icons.Default.Done,
        modifier = Modifier.padding(bottom = 80.dp)
    )
}

@Composable
fun UpdateProgressIndicator(
    progress: UpdateProgress?,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    Surface(
        modifier = modifier.padding(32.dp),
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp)
            )
            
            if (progress != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = localizeHelper.localize(Res.string.checking_for_updates_1),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = progress.currentBook,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${progress.currentIndex} / ${progress.totalBooks}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                if (progress.estimatedTimeRemaining != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Est. ${progress.estimatedTimeRemaining}s remaining",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = localizeHelper.localize(Res.string.checking_for_updates_1),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
fun BoxScope.UpdateEditBar(
    state: UpdatesScreenState,
    onBottomBarDownload: () -> Unit,
    onBottomBarMarkAsRead: () -> Unit,
    onBottomBookMark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selected = state.selectedChapterIds
    val canDownload = remember(state.updates, selected) {
        state.updates.values.any { chapters ->
            chapters.any { !it.downloaded && it.chapterId in selected }
        }
    }
    ReaderGlassSurface(
        modifier = modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = LocalNavigationOverlayHeight.current + 12.dp),
        elevated = true
    ) {
        Row(Modifier.padding(4.dp)) {
            if (canDownload) {
                AppIconButton(
                    imageVector = Icons.Default.GetApp,
                    contentDescription = localize(Res.string.download),
                    onClick = onBottomBarDownload
                )
            }
            AppIconButton(
                imageVector = Icons.Default.BookmarkBorder,
                contentDescription = localize(Res.string.bookmark),
                onClick = onBottomBookMark
            )
            AppIconButton(
                imageVector = Icons.Default.Done,
                contentDescription = localize(Res.string.mark_as_read),
                onClick = onBottomBarMarkAsRead
            )
        }
    }
}
