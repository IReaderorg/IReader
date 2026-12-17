package ireader.presentation.ui.component.reusable_composable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import ireader.core.icons.Icons
import ireader.core.icons.filled.ArrowDropDown
import ireader.presentation.ui.component.components.IDropdownMenu
import ireader.presentation.ui.component.components.IDropdownMenuItem
import ireader.presentation.ui.component.components.ReaderSettingsRow

@Composable
fun DropDownMenu(
    text: String,
    onSelected: (key: Int) -> Unit,
    currentValue: String? = null,
    items: Array<String>,
) {
    val enabled = items.isNotEmpty()
    val value = currentValue?.takeIf { it.isNotEmpty() } ?: items.firstOrNull()
    var opened by remember(enabled) { mutableStateOf(false) }
    Box {
        ReaderSettingsRow(
            title = text,
            description = value,
            enabled = enabled,
            icon = null,
            modifier = Modifier.clickable(enabled = enabled, role = Role.DropdownList) { opened = true }
        ) {
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        IDropdownMenu(
            expanded = opened,
            onDismissRequest = { opened = false }
        ) {
            items.forEachIndexed { index, label ->
                IDropdownMenuItem(
                    label = label,
                    checked = label == value,
                    onDismiss = { opened = false },
                    onClick = { onSelected(index) }
                )
            }
        }
    }
}
