package ireader.presentation.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.component.components.PillIndication
import ireader.presentation.ui.component.components.ReaderCountBadge
import ireader.presentation.ui.component.components.ReaderGlassSurface

@Composable
fun ReaderFloatingActionButton(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int = 0
) {
    val colors = MaterialTheme.colorScheme
    ReaderGlassSurface(
        modifier = modifier,
        containerColor = if (count > 0) colors.primaryContainer else colors.secondaryContainer,
        contentColor = if (count > 0) colors.onPrimaryContainer else colors.onSecondaryContainer,
        elevated = true,
    ) {
        ActionButtonContent(
            title = title,
            icon = icon,
            count = count,
            modifier = Modifier.clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = 52.dp)
                .padding(horizontal = 18.dp, vertical = 10.dp)
        )
    }
}

/** Inline filters share the height of the listing tabs. Only a floating action needs elevation. */
@Composable
fun ReaderFilterButton(
    title: String,
    icon: ImageVector,
    floating: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int = 0,
) {
    if (floating) {
        ReaderFloatingActionButton(title, icon, onClick, modifier, count)
        return
    }
    val colors = MaterialTheme.colorScheme
    val ink = if (count > 0) colors.primary else colors.onSurface
    Box(
        modifier = modifier
            .clickable(
                role = Role.Button,
                interactionSource = null,
                indication = PillIndication(ink),
                onClick = onClick,
            )
            .heightIn(min = 48.dp)
            .padding(vertical = 6.dp),
        propagateMinConstraints = true,
    ) {
        CompositionLocalProvider(LocalContentColor provides ink) {
            ActionButtonContent(
                title = title,
                icon = icon,
                count = count,
                modifier = Modifier
                    .background(ink.copy(alpha = if (count > 0) 0.13f else 0.07f), MaterialTheme.shapes.medium)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

/** Use prominent for the main action on a screen. */
@Composable
fun ActionButton(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    prominent: Boolean = false,
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = if (prominent) ButtonDefaults.buttonColors() else ButtonDefaults.filledTonalButtonColors(),
    ) {
        ActionButtonContent(title, icon = icon)
    }
}

/**
 * Outlined ActionButton variant
 */
@Composable
fun OutlinedActionButton(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
    ) {
        ActionButtonContent(title, icon = icon)
    }
}

/**
 * Text-only ActionButton variant
 */
@Composable
fun TextActionButton(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
    ) {
        ActionButtonContent(title)
    }
}

@Composable
private fun ActionButtonContent(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    count: Int = 0
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (count > 0) {
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            ReaderCountBadge(count)
        }
    }
}
