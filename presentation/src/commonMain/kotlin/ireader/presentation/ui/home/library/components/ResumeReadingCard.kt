package ireader.presentation.ui.home.library.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ireader.core.icons.Icons
import ireader.core.icons.filled.Close
import ireader.core.icons.filled.MenuBook
import ireader.core.icons.filled.PlayArrow
import ireader.domain.models.entities.LastReadInfo
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.hide
import ireader.i18n.resources.resume
import ireader.presentation.ui.component.animations.AnimatedVisibility
import ireader.presentation.ui.component.animations.fadeIn
import ireader.presentation.ui.component.animations.fadeOut
import ireader.presentation.ui.component.animations.slideInVertically
import ireader.presentation.ui.component.animations.slideOutVertically
import ireader.presentation.ui.component.animations.tween

@Composable
fun ResumeReadingCard(
    lastRead: LastReadInfo?,
    onResume: () -> Unit,
    onDismiss: () -> Unit,
    isVisible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = lastRead != null && isVisible,
        enter = fadeIn(tween(160)) + slideInVertically(tween(190)) { it / 3 },
        exit = fadeOut(tween(120)) + slideOutVertically(tween(140)) { it / 3 },
        modifier = modifier
    ) {
        if (lastRead == null) return@AnimatedVisibility
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(role = Role.Button, onClickLabel = localize(Res.string.resume), onClick = onResume)
                        .padding(start = 10.dp, top = 10.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ResumeCover(lastRead.coverUrl)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = lastRead.novelTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = lastRead.chapterTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (lastRead.progressPercent > 0f) {
                            LinearProgressIndicator(
                                progress = { lastRead.progressPercent.coerceIn(0f, 1f) },
                                modifier = Modifier.padding(top = 4.dp).fillMaxWidth().height(3.dp),
                                drawStopIndicator = {}
                            )
                        }
                    }
                    Box(
                        modifier = Modifier.size(36.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = localize(Res.string.hide),
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ResumeCover(url: String) {
    Box(
        modifier = Modifier.size(40.dp, 56.dp)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
        if (url.isNotBlank()) {
            AsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}
