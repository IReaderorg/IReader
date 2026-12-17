package ireader.presentation.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.Check
import ireader.presentation.ui.component.components.ReaderGlassSurface

@Composable
internal fun HomeTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
internal fun HomeToolbarActions(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    ReaderGlassSurface(modifier.padding(end = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, content = content)
    }
}

@Composable
internal fun HomeToolbarAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean? = null
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { if (active != null) selected = active },
        contentAlignment = Alignment.Center
    ) {
        val highlight = if (active == true) {
            Modifier.background(colors.primaryContainer, CircleShape)
        } else {
            Modifier
        }
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(40.dp).then(highlight).padding(9.dp),
            tint = if (active == true) colors.onPrimaryContainer else colors.onSurface
        )
    }
}

@Composable
internal fun HomeToolbarMenu(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    active: Boolean? = null,
    content: @Composable (dismiss: () -> Unit) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        HomeToolbarAction(icon, contentDescription, onClick = { expanded = true }, active = active)
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = RoundedCornerShape(20.dp)
        ) {
            content { expanded = false }
        }
    }
}

@Composable
internal fun HomeMenuItem(
    label: String,
    onDismiss: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    checked: Boolean? = null
) {
    DropdownMenuItem(
        text = { Text(label) },
        modifier = modifier.semantics { if (checked != null) selected = checked },
        onClick = {
            onDismiss()
            onClick()
        },
        leadingIcon = icon?.let { { Icon(it, contentDescription = null) } },
        trailingIcon = if (checked == true) {
            { Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
        } else {
            null
        }
    )
}
