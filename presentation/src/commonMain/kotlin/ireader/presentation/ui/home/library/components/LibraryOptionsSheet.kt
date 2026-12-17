package ireader.presentation.ui.home.library.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.KeyboardArrowDown
import ireader.core.icons.filled.KeyboardArrowUp
import ireader.domain.models.DisplayMode
import ireader.domain.models.library.LibraryFilter
import ireader.domain.models.library.LibrarySort
import ireader.i18n.asString
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.ascending
import ireader.i18n.resources.auto
import ireader.i18n.resources.columns
import ireader.i18n.resources.completed
import ireader.i18n.resources.descending
import ireader.i18n.resources.display
import ireader.i18n.resources.display_mode
import ireader.i18n.resources.downloaded
import ireader.i18n.resources.filter
import ireader.i18n.resources.in_progress
import ireader.i18n.resources.sort
import ireader.i18n.resources.unread
import ireader.presentation.ui.component.animations.scrollToPageRespectingPolicy
import ireader.presentation.ui.component.components.IrisSegmentedTabs
import ireader.presentation.ui.component.components.ReaderFilterRow
import ireader.presentation.ui.component.components.SegmentOption
import ireader.presentation.ui.component.components.SliderPreference
import ireader.presentation.ui.component.components.SwitchPreference
import ireader.presentation.ui.component.list.BookLayoutPicker
import ireader.presentation.ui.component.list.bookGridColumns
import ireader.presentation.ui.component.text_related.RadioButton
import ireader.presentation.ui.component.text_related.TextSection
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.core.ui.PreferenceMutableState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

@Composable
fun LibraryOptionsSheet(
    filters: ImmutableList<LibraryFilter>,
    sorting: LibrarySort,
    onToggleFilter: (LibraryFilter.Type) -> Unit,
    onToggleSort: (LibrarySort.Type) -> Unit,
    modifier: Modifier = Modifier,
    displaySettings: LazyListScope.() -> Unit,
) {
    val options = persistentListOf(
        SegmentOption(localize(Res.string.filter)),
        SegmentOption(localize(Res.string.sort)),
        SegmentOption(localize(Res.string.display)),
    )
    val pager = rememberPagerState { options.size }
    val scope = rememberCoroutineScope()
    Column(modifier.fillMaxSize()) {
        IrisSegmentedTabs(
            options = options,
            selectedIndex = pager.currentPage,
            onSelectedChange = { index -> scope.launch { pager.scrollToPageRespectingPolicy(index) } },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { page ->
            val selection = if (page == 1) Modifier.selectableGroup() else Modifier
            LazyColumn(
                modifier = Modifier.fillMaxSize().then(selection),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                when (page) {
                    0 -> filterOptions(filters, onToggleFilter)
                    1 -> sortOptions(sorting, onToggleSort)
                    2 -> displaySettings()
                }
            }
        }
    }
}

private fun LazyListScope.filterOptions(
    filters: ImmutableList<LibraryFilter>,
    onToggle: (LibraryFilter.Type) -> Unit
) {
    items(filters, key = { it.type.name }) { (type, value) ->
        ReaderFilterRow(
            title = getFilterLabel(type),
            state = value.asToggleableState(),
            onClick = { onToggle(type) },
        )
    }
}

@Composable
internal fun getFilterLabel(type: LibraryFilter.Type): String {
    return when (type) {
        LibraryFilter.Type.Unread -> localize(Res.string.unread)
        LibraryFilter.Type.Completed -> localize(Res.string.completed)
        LibraryFilter.Type.Downloaded -> localize(Res.string.downloaded)
        LibraryFilter.Type.InProgress -> localize(Res.string.in_progress)
    }
}

private fun LibraryFilter.Value.asToggleableState(): ToggleableState {
    return when (this) {
        LibraryFilter.Value.Included -> ToggleableState.On
        LibraryFilter.Value.Excluded -> ToggleableState.Indeterminate
        LibraryFilter.Value.Missing -> ToggleableState.Off
    }
}

private fun LazyListScope.sortOptions(
    sorting: LibrarySort,
    onToggle: (LibrarySort.Type) -> Unit
) {
    items(LibrarySort.types, key = { it.name }) { type ->
        val selected = sorting.type == type
        val direction = if (sorting.isAscending) Res.string.ascending else Res.string.descending
        RadioButton(
            text = LibrarySort.Type.name(type).asString(requireNotNull(LocalLocalizeHelper.current)),
            selected = selected,
            description = if (selected) localize(direction) else null,
            icon = when {
                !selected -> null
                sorting.isAscending -> Icons.Default.KeyboardArrowUp
                else -> Icons.Default.KeyboardArrowDown
            },
            onClick = { onToggle(type) }
        )
    }
}

internal fun LazyListScope.section(label: StringResource) {
    item {
        TextSection(
            text = localize(label),
            padding = PaddingValues(vertical = 12.dp, horizontal = 20.dp),
            style = MaterialTheme.typography.bodyMedium,
            toUpper = false
        )
    }
}

internal fun LazyListScope.setting(label: StringResource, preference: PreferenceMutableState<Boolean>) {
    item { SwitchPreference(preference = preference, title = localize(label)) }
}

internal fun LazyListScope.libraryDisplayMode(
    layouts: PreferenceMutableState<Long>,
    columns: PreferenceMutableState<Int>,
    onLayoutSelected: (DisplayMode) -> Unit
) {
    section(Res.string.display_mode)
    item {
        val selected = DisplayMode.getFlag(layouts.value) ?: DisplayMode.CompactGrid
        BookLayoutPicker(selected, onLayoutSelected)
    }
    item {
        val automatic = localize(Res.string.auto)
        val defaultColumns = bookGridColumns()
        val autoLabel = if (defaultColumns > 0) "$automatic ($defaultColumns)" else automatic
        SliderPreference(
            title = localize(Res.string.columns),
            preferenceAsInt = columns,
            valueRange = 0f..10f,
            steps = 9,
            trailingFormatter = { if (it == 0f) autoLabel else it.toInt().toString() },
        )
    }
}
