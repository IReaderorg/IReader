package ireader.presentation.ui.book.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.Close
import ireader.core.icons.filled.FilterList
import ireader.i18n.localize
import ireader.i18n.resources.*
import ireader.presentation.core.DropdownMenu
import ireader.presentation.ui.book.viewmodel.ChaptersFilters
import ireader.presentation.ui.component.components.ReaderGlassSurface

@Composable
fun ChapterListFilterBar(
    filters: List<ChaptersFilters>,
    onToggleFilter: (ChaptersFilters.Type) -> Unit,
    onRemoveFilter: (ChaptersFilters.Type) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val active = remember(filters) { filters.filter { it.value != ChaptersFilters.Value.Missing } }
    if (active.isEmpty() && !expanded) return
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            active.forEach { filter ->
                val label = filterLabel(filter.type)
                val remove = localize(Res.string.chapter_filter_remove, label)
                val excluded = filter.value == ChaptersFilters.Value.Excluded
                val colors = MaterialTheme.colorScheme
                ReaderGlassSurface(
                    containerColor = if (excluded) colors.surfaceContainerHighest else colors.primaryContainer,
                    contentColor = if (excluded) colors.onSurface else colors.onPrimaryContainer
                ) {
                    Row(
                        Modifier.heightIn(min = 48.dp).clickable(role = Role.Button) { onRemoveFilter(filter.type) }
                            .semantics { contentDescription = remove }
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (excluded) localize(Res.string.chapter_filter_hide_item, label) else label,
                            modifier = Modifier.weight(1f, fill = false),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Icon(Icons.Default.Close, null, Modifier.size(16.dp))
                    }
                }
            }
        }
        Box {
            ReaderGlassSurface(contentColor = MaterialTheme.colorScheme.primary) {
                Row(
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .clickable(role = Role.Button) { expanded = true }
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.FilterList, localize(Res.string.more_filters), Modifier.size(20.dp))
                    if (active.isNotEmpty()) Text(active.size.toString(), style = MaterialTheme.typography.labelLarge)
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                Text(
                    localize(Res.string.chapter_filters),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.titleSmall
                )
                HorizontalDivider()
                filters.forEach { filter ->
                    DropdownMenuItem(
                        text = { Text(filterLabel(filter.type)) },
                        trailingIcon = {
                            val colors = MaterialTheme.colorScheme
                            val (label, color) = when (filter.value) {
                                ChaptersFilters.Value.Included -> Res.string.chapter_filter_only to colors.primary
                                ChaptersFilters.Value.Excluded -> Res.string.hide to colors.error
                                ChaptersFilters.Value.Missing ->
                                    Res.string.chapter_filter_show_all to colors.onSurfaceVariant
                            }
                            Text(localize(label), color = color, style = MaterialTheme.typography.labelMedium)
                        },
                        onClick = { onToggleFilter(filter.type) }
                    )
                }
            }
        }
    }
}

@Composable
private fun filterLabel(type: ChaptersFilters.Type) = localize(
    when (type) {
        ChaptersFilters.Type.Unread -> Res.string.unread
        ChaptersFilters.Type.Read -> Res.string.read
        ChaptersFilters.Type.Bookmarked -> Res.string.bookmarked
        ChaptersFilters.Type.Downloaded -> Res.string.downloaded
        ChaptersFilters.Type.Duplicate -> Res.string.chapter_filter_duplicates
        ChaptersFilters.Type.Locked -> Res.string.chapter_filter_locked
    }
)
