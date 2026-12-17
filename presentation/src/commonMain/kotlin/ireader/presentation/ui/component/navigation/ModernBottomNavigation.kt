package ireader.presentation.ui.component.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.component.animations.animateFloatAsState
import ireader.presentation.ui.component.animations.tween
import kotlin.time.TimeMark
import kotlin.time.TimeSource

@Composable
fun ModernBottomNavigationBar(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    content: @Composable RowScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = containerColor,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().selectableGroup().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun RowScope.ModernNavigationItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: Painter,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    alwaysShowLabel: Boolean = true,
    onDoubleClick: (() -> Unit)? = null
) {
    DestinationItem(
        selected, onClick, icon, label, enabled, alwaysShowLabel, onDoubleClick,
        modifier = modifier.weight(1f)
    )
}

@Composable
fun ModernNavigationRailItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: Painter,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    alwaysShowLabel: Boolean = true,
    onDoubleClick: (() -> Unit)? = null
) {
    DestinationItem(
        selected, onClick, icon, label, enabled, alwaysShowLabel, onDoubleClick,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun DestinationItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: Painter,
    label: String,
    enabled: Boolean,
    alwaysShowLabel: Boolean,
    onDoubleClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val showLabel = alwaysShowLabel || selected
    val timeout = LocalViewConfiguration.current.doubleTapTimeoutMillis
    var lastTap by remember { mutableStateOf<TimeMark?>(null) }
    val indicator by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(if (selected) 200 else 120),
        label = "Destination indicator"
    )

    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .selectable(selected = selected, enabled = enabled, role = Role.Tab) {
                // The first tap navigates immediately. A second tap opens the tab's shortcut.
                val elapsed = lastTap?.elapsedNow()?.inWholeMilliseconds
                if (selected && onDoubleClick != null && elapsed != null && elapsed < timeout) {
                    lastTap = null
                    onDoubleClick()
                } else {
                    lastTap = TimeSource.Monotonic.markNow()
                    onClick()
                }
            }
            .heightIn(min = 72.dp)
            .padding(vertical = 8.dp)
            .graphicsLayer { alpha = if (enabled) 1f else 0.38f },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Only the highlight changes size. Neither the hit area nor the label moves.
            Box(
                Modifier.size(width = 60.dp, height = 32.dp)
                    .graphicsLayer {
                        alpha = indicator
                        scaleX = 0.58f + 0.42f * indicator
                    }
                    .background(colors.primaryContainer, CircleShape)
            )
            Icon(
                painter = icon,
                contentDescription = if (showLabel) null else label,
                modifier = Modifier.size(24.dp),
                tint = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant
            )
        }
        if (showLabel) {
            Text(
                text = label,
                color = if (selected) colors.primary else colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
