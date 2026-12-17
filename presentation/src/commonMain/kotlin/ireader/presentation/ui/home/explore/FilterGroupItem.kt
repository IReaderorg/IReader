package ireader.presentation.ui.home.explore

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.KeyboardArrowDown
import ireader.core.icons.filled.KeyboardArrowUp
import ireader.core.source.model.Filter
import ireader.presentation.ui.component.components.ReaderSettingsRow
import ireader.presentation.ui.component.reusable_composable.DropDownMenu
import ireader.presentation.ui.component.reusable_composable.MidSizeTextComposable
import ireader.presentation.ui.component.reusable_composable.TextField

// Only visited rows need an editor. Apply values to the original extension types, including
// custom filter subclasses. Closing the sheet discards drafts without altering active requests.
internal class SourceFilterDraft {
    private class Field<V>(val original: Filter<V>, val editor: Filter<V>) {
        init {
            editor.value = original.value
        }

        fun commit() {
            original.value = editor.value
        }
    }

    private val fields = mutableMapOf<Filter<*>, Field<*>>()

    fun field(filter: Filter<*>): Filter<*> = fields.getOrPut(filter) {
        when (filter) {
            is Filter.Check -> Field(filter, Filter.Check(filter.name, filter.allowsExclusion, filter.initialValue))
            is Filter.Sort -> Field(filter, Filter.Sort(filter.name, filter.options))
            is Filter.Select -> Field(filter, Filter.Select(filter.name, filter.options))
            is Filter.Text -> Field(filter, Filter.Text(filter.name))
            is Filter.Group, is Filter.Note -> return filter
        }
    }.editor

    fun commit() {
        fields.values.forEach { it.commit() }
    }
}

@Composable
internal fun SourceFilterItem(
    filter: Filter<*>,
    expanded: Boolean,
    onToggleGroup: (Filter.Group) -> Unit,
) {
    when (filter) {
        is Filter.Check -> FilterCheckItem(filter) {
            filter.value = it
        }
        is Filter.Note -> MidSizeTextComposable(
            text = filter.name,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        is Filter.Sort -> ChoiceFilter(filter.name, filter.options, filter.value?.index) {
            filter.value = Filter.Sort.Selection(it, false)
        }
        is Filter.Select -> ChoiceFilter(filter.name, filter.options, filter.value) {
            filter.value = it
        }
        is Filter.Text -> TextField(filter) {
            filter.value = it
        }
        is Filter.Group -> ReaderSettingsRow(
            title = filter.name,
            description = null,
            icon = null,
            enabled = true,
            modifier = Modifier.clickable(role = Role.Button) { onToggleGroup(filter) }
        ) {
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null
            )
        }
    }
}

@Composable
private fun ChoiceFilter(name: String, options: Array<String>, index: Int?, onSelect: (Int) -> Unit) {
    var selected by remember(options, index) { mutableStateOf(index) }
    DropDownMenu(
        text = name,
        currentValue = selected?.let { options.getOrNull(it) },
        items = options,
        onSelected = {
            selected = it
            onSelect(it)
        }
    )
}
