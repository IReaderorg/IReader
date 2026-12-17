package ireader.presentation.ui.home.explore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.Check
import ireader.core.icons.filled.Refresh
import ireader.core.source.model.Filter
import ireader.i18n.localize
import ireader.i18n.resources.*
import ireader.i18n.resources.Res
import ireader.presentation.core.ui.ActionButton
import ireader.presentation.core.ui.OutlinedActionButton
import ireader.presentation.ui.component.IBackHandler
import ireader.presentation.ui.component.components.ReaderGlassSurface

@Composable
fun FilterBottomSheet(
    modifier: Modifier,
    onApply: () -> Unit,
    onReset: () -> Unit,
    filters: List<Filter<*>>,
    onDismiss: (() -> Unit)? = null,
) {
    if (onDismiss != null) IBackHandler(enabled = true, onBack = onDismiss)

    val draft = remember(filters) { SourceFilterDraft() }
    val expanded = remember(filters) { mutableStateMapOf<Filter.Group, Boolean>() }
    val rows by remember(filters) {
        derivedStateOf { filters.visibleFilters(expanded) }
    }
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = localize(Res.string.filter),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        // The platform sheet can be half open. Keep both actions above the scrollable options.
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedActionButton(
                title = localize(Res.string.reset),
                icon = Icons.Default.Refresh,
                modifier = Modifier.weight(1f),
                onClick = onReset
            )
            ActionButton(
                title = localize(Res.string.apply),
                icon = Icons.Default.Check,
                modifier = Modifier.weight(1f),
                prominent = true,
                onClick = {
                    draft.commit()
                    onApply()
                }
            )
        }
        ReaderGlassSurface(
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false).padding(bottom = 12.dp),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ) {
            LazyColumn(contentPadding = PaddingValues(vertical = 4.dp)) {
                items(rows, contentType = { it::class }) { filter ->
                    key(filter) {
                        SourceFilterItem(
                            filter = draft.field(filter),
                            expanded = filter is Filter.Group && expanded[filter] == true,
                            onToggleGroup = { expanded[it] = expanded[it] != true },
                        )
                    }
                }
            }
        }
    }
}

// Flatten expanded groups into the same lazy list, including sources with hundreds of genres.
private fun List<Filter<*>>.visibleFilters(expanded: Map<Filter.Group, Boolean>): List<Filter<*>> {
    if (expanded.isEmpty()) return this
    return buildList {
        for (filter in this@visibleFilters) {
            add(filter)
            if (filter is Filter.Group && expanded[filter] == true) {
                addAll(filter.filters.visibleFilters(expanded))
            }
        }
    }
}
