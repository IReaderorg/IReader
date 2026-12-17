package ireader.presentation.ui.reader.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DrawerState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.Forum
import ireader.core.icons.filled.Headphones
import ireader.core.icons.filled.Menu
import ireader.core.icons.filled.Pause
import ireader.core.icons.filled.Speed
import ireader.core.icons.filled.Tune
import ireader.domain.models.entities.Chapter
import ireader.i18n.resources.Res
import ireader.i18n.resources.auto_scroll
import ireader.i18n.resources.chapters
import ireader.i18n.resources.page
import ireader.i18n.resources.pause
import ireader.i18n.resources.play
import ireader.i18n.resources.reviews
import ireader.i18n.resources.settings
import ireader.presentation.ui.component.animations.openRespectingPolicy
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun MainBottomSettingComposable(
    scope: CoroutineScope,
    drawerState: DrawerState,
    chapters: List<Chapter>,
    chapter: Chapter?,
    currentChapterIndex: Int,
    onSetting: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onPlay: () -> Unit,
    onChapterSelected: (Chapter) -> Unit,
    modifier: Modifier = Modifier,
    onAutoScrollToggle: (() -> Unit)? = null,
    autoScrolling: Boolean = false,
    pageColor: Color = MaterialTheme.colorScheme.surface,
    onReviews: (() -> Unit)? = null,
    currentPage: Int = 0,
    totalPages: Int = 0
) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    ReaderControlSurface(top = false, modifier = modifier, pageColor = pageColor) {
        Column(
            modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 14.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ChaptersSliderComposable(
                onNext = onNext,
                onPrev = onPrev,
                onChapterSelected = onChapterSelected,
                chapters = chapters,
                currentChapter = chapter,
                currentChapterIndex = currentChapterIndex
            )
            if (currentPage in 1..totalPages) {
                Text(
                    text = "${strings.localize(Res.string.page)} $currentPage / $totalPages",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                ReaderTool(Icons.Default.Menu, strings.localize(Res.string.chapters)) {
                    scope.launch { drawerState.openRespectingPolicy() }
                }
                ReaderTool(Icons.Default.Headphones, strings.localize(Res.string.play), onClick = onPlay)
                if (onAutoScrollToggle != null) {
                    ReaderTool(
                        icon = if (autoScrolling) Icons.Default.Pause else Icons.Default.Speed,
                        label = strings.localize(if (autoScrolling) Res.string.pause else Res.string.auto_scroll),
                        active = autoScrolling,
                        onClick = onAutoScrollToggle
                    )
                } else if (onReviews != null) {
                    ReaderTool(Icons.Default.Forum, strings.localize(Res.string.reviews), onClick = onReviews)
                }
                ReaderTool(Icons.Default.Tune, strings.localize(Res.string.settings), onClick = onSetting)
            }
        }
    }
}

@Composable
private fun RowScope.ReaderTool(
    icon: ImageVector,
    label: String,
    active: Boolean = false,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val tint = if (active) colors.onPrimaryContainer else colors.onSurface
    Column(
        modifier = Modifier.weight(1f).heightIn(min = 52.dp)
            .background(if (active) colors.primaryContainer else Color.Transparent, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            maxLines = 2,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis
        )
    }
}
