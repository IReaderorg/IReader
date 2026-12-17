package ireader.presentation.ui.home.library.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.Category
import ireader.domain.models.entities.CategoryWithCount
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.apply
import ireader.i18n.resources.cancel
import ireader.i18n.resources.edit_category
import ireader.presentation.ui.component.components.IAlertDialog

@Composable
fun EditCategoriesDialog(
    categories: List<CategoryWithCount>,
    categorySelection: (Category) -> ToggleableState,
    onConfirm: (added: List<Category>, removed: List<Category>) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val changes = remember { mutableStateMapOf<Long, ToggleableState>() }
    IAlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text(localize(Res.string.edit_category)) },
        text = {
            LazyColumn {
                items(items = categories, key = { it.id }) { entry ->
                    val initial = remember(entry.category, categorySelection) { categorySelection(entry.category) }
                    val checked = changes[entry.id] ?: initial
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .triStateToggleable(state = checked, role = Role.Checkbox) {
                                val next = nextSelection(initial, checked)
                                if (next == initial) changes.remove(entry.id) else changes[entry.id] = next
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TriStateCheckbox(state = checked, onClick = null)
                        Text(text = entry.name, modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp))
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(localize(Res.string.cancel)) }
        },
        confirmButton = {
            Button(onClick = {
                val added = categories.filter { changes[it.id] == ToggleableState.On }.map { it.category }
                val removed = categories.filter { changes[it.id] == ToggleableState.Off }.map { it.category }
                onConfirm(added, removed)
            }) { Text(localize(Res.string.apply)) }
        }
    )
}

// A mixed selection cycles through all, none, and the original memberships.
private fun nextSelection(initial: ToggleableState, current: ToggleableState) = when (current) {
    ToggleableState.Indeterminate -> ToggleableState.On
    ToggleableState.On -> ToggleableState.Off
    ToggleableState.Off -> if (initial == ToggleableState.Indeterminate) initial else ToggleableState.On
}
