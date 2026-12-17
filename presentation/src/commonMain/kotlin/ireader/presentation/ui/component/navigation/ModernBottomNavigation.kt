package ireader.presentation.ui.component.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.presentation.core.NAVIGATION_FADE_MILLIS
import ireader.presentation.ui.component.animations.animateFloatAsState
import ireader.presentation.ui.component.animations.tween
import ireader.presentation.ui.component.components.PillIndication
import ireader.presentation.ui.component.components.ReaderGlassSurface
import kotlin.time.TimeMark
import kotlin.time.TimeSource

@Composable
fun ModernBottomNavigationBar(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    content: @Composable RowScope.() -> Unit
) {
    // Adapted from IrisBottomNavPill (Iris UI Kit, Copyright 2026 Markus-Q, Apache-2.0).
    // Keep selectable children so shortcuts, keyboard activation and screen readers work.
    Box(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        ReaderGlassSurface(
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
            containerColor = containerColor,
            contentColor = contentColor,
            elevated = true
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().selectableGroup().padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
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
    val indicator = animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(NAVIGATION_FADE_MILLIS),
        label = "Destination indicator"
    )

    DestinationLabel(
        icon = icon,
        label = label,
        selected = selected,
        showLabel = showLabel,
        modifier = modifier
            .drawBehind {
                val alpha = indicator.value
                if (alpha > 0f) {
                    drawRoundRect(
                        color = colors.primaryContainer,
                        alpha = alpha,
                        cornerRadius = CornerRadius(size.minDimension / 2)
                    )
                }
            }
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.Tab,
                interactionSource = null,
                indication = PillIndication(colors.primary)
            ) {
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
            .heightIn(min = 56.dp)
            .padding(vertical = 5.dp)
            .then(if (enabled) Modifier else Modifier.graphicsLayer { alpha = 0.38f }),
    )
}

@Composable
private fun DestinationLabel(
    icon: Painter,
    label: String,
    selected: Boolean,
    showLabel: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
    ) {
        Icon(
            painter = icon,
            contentDescription = if (showLabel) null else label,
            modifier = Modifier.size(24.dp),
            tint = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant
        )
        if (showLabel) {
            Text(
                text = label,
                color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
