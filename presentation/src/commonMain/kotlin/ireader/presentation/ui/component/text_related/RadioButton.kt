package ireader.presentation.ui.component.text_related

import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import ireader.presentation.ui.component.components.ReaderSettingsRow

@Composable
fun RadioButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: ImageVector? = null
) {
    val colors = MaterialTheme.colorScheme
    ReaderSettingsRow(
        title = text,
        description = description,
        icon = icon,
        enabled = true,
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(if (selected) colors.primary.copy(alpha = 0.09f) else Color.Transparent)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
    ) {
        androidx.compose.material3.RadioButton(selected = selected, onClick = null)
    }
}
