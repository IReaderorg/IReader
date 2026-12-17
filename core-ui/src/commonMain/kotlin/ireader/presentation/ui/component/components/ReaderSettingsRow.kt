package ireader.presentation.ui.component.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
fun ReaderSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: ImageVector? = null,
    painter: Painter? = null,
    enabled: Boolean = true,
    compact: Boolean = false
) {
    val interactive = enabled && onCheckedChange != null
    ReaderSettingsRow(
        title = title,
        description = description,
        icon = icon,
        painter = painter,
        compact = compact,
        enabled = interactive,
        modifier = modifier.toggleable(
            value = checked,
            enabled = interactive,
            role = Role.Switch,
            onValueChange = { onCheckedChange?.invoke(it) }
        )
    ) {
        ReaderSwitchTrack(checked, onCheckedChange, interactive)
    }
}

@Composable
fun ReaderSettingsRow(
    title: String,
    description: String?,
    icon: ImageVector?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    painter: Painter? = null,
    compact: Boolean = false,
    trailingContent: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val disabled = colors.onSurface.copy(alpha = 0.38f)
    val padding = if (compact) Modifier else Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = if (compact) 48.dp else 56.dp).then(padding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val leading = painter ?: icon?.let { rememberVectorPainter(it) }
        if (leading != null) {
            // IrisIconTile adapted for Material themes (Iris UI Kit, Copyright 2026 Markus-Q, Apache-2.0).
            Box(
                modifier = Modifier.size(36.dp).background(
                    if (enabled) colors.primaryContainer else colors.surfaceContainerHigh,
                    RoundedCornerShape(11.dp)
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = leading,
                    contentDescription = null,
                    tint = if (enabled) colors.onPrimaryContainer else disabled,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = if (compact) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleMedium,
                color = if (enabled) colors.onSurface else disabled
            )
            if (!description.isNullOrEmpty()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (enabled) colors.onSurfaceVariant else disabled
                )
            }
        }
        trailingContent()
    }
}
