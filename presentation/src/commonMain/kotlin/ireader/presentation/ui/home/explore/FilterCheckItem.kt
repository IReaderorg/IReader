package ireader.presentation.ui.home.explore

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.state.ToggleableState
import ireader.core.source.model.Filter
import ireader.presentation.ui.component.components.ReaderFilterRow

@Composable
fun FilterCheckItem(
    filter: Filter.Check,
    onCheck: (Boolean?) -> Unit,
) {
    var value by remember(filter, filter.value) { mutableStateOf(filter.value) }
    val state = when {
        value == true -> ToggleableState.On
        value == false && filter.allowsExclusion -> ToggleableState.Indeterminate
        else -> ToggleableState.Off
    }
    ReaderFilterRow(
        title = filter.name,
        state = state,
        onClick = {
            val next = when {
                state == ToggleableState.Off -> true
                state == ToggleableState.Indeterminate -> null
                filter.allowsExclusion || filter.initialValue != null -> false
                else -> null
            }
            value = next
            onCheck(next)
        }
    )
}
