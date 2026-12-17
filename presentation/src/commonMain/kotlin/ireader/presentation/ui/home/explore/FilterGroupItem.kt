package ireader.presentation.ui.home.explore

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.ArrowDropDown
import ireader.core.source.model.Filter
import ireader.core.util.replace
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.component.reusable_composable.DropDownMenu
import ireader.presentation.ui.component.reusable_composable.MidSizeTextComposable
import ireader.presentation.ui.component.reusable_composable.TextField

@Composable
fun FilterGroupItem(
    name: String,
    filters: List<Filter<*>>,
    onUpdate: (List<Filter<*>>) -> Unit,
    isExpandable: Boolean = false,
) {
    var expanded by remember {
        mutableStateOf(!isExpandable)
    }

    if (isExpandable) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    expanded = !expanded
                },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MidSizeTextComposable(text = name)
            AppIconButton(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = name,
                onClick = { expanded = !expanded }
            )
        }
    }
    if (expanded) {
        filters.forEachIndexed { index, filter ->
            Spacer(modifier = Modifier.height(8.dp))
            when (filter) {
                is Filter.Check -> {
                    FilterCheckItem(
                        filter = filter,
                        onCheck = { value ->
                            onUpdate(
                                filters.replace(
                                    index,
                                    filter.apply {
                                        this.value = value
                                    }
                                )
                            )
                        }
                    )
                }
                is Filter.Note -> {
                    MidSizeTextComposable(text = filter.name)
                }
                is Filter.Sort -> {
                    ChoiceFilter(filter.name, filter.options, filter.value?.index) { selection ->
                        filter.value = Filter.Sort.Selection(selection, false)
                        onUpdate(filters.replace(index, filter))
                    }
                }
                is Filter.Text -> {
                    TextField(
                        filter = filter,
                        onUpdate = {
                            onUpdate(
                                filters.replace(
                                    index,
                                    filter.apply {
                                        this.value = it
                                    }
                                )
                            )
                        },
                    )
                }
                is Filter.Group -> {
                    FilterGroupItem(
                        name = filter.name,
                        filters = filter.filters,
                        onUpdate = {
                            onUpdate(filters.replace(index, Filter.Group(filter.name, it)))
                        },
                        isExpandable = true,
                    )
                }
                is Filter.Select -> {
                    ChoiceFilter(filter.name, filter.options, filter.value) { selection ->
                        filter.value = selection
                        onUpdate(filters.replace(index, filter))
                    }
                }
                else -> {}
            }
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
