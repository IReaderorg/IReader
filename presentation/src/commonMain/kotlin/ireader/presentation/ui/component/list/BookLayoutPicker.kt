package ireader.presentation.ui.component.list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.FormatListBulleted
import ireader.core.icons.filled.GridView
import ireader.core.icons.filled.Image
import ireader.core.icons.filled.ViewAgenda
import ireader.domain.models.DisplayMode
import ireader.domain.models.getLayoutName
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.comfortable_grid_layout_description
import ireader.i18n.resources.compact_grid_layout_description
import ireader.i18n.resources.cover_only_layout_description
import ireader.i18n.resources.list_layout_description
import ireader.presentation.ui.component.text_related.RadioButton
import ireader.presentation.ui.core.theme.LocalLocalizeHelper

internal val DisplayMode.icon: ImageVector
    get() = when (this) {
        DisplayMode.CompactGrid -> Icons.Default.GridView
        DisplayMode.ComfortableGrid -> Icons.Default.ViewAgenda
        DisplayMode.List -> Icons.Default.FormatListBulleted
        DisplayMode.OnlyCover -> Icons.Default.Image
    }

private val layoutChoices = listOf(
    DisplayMode.CompactGrid, DisplayMode.ComfortableGrid, DisplayMode.List, DisplayMode.OnlyCover
)

@Composable
fun BookLayoutPicker(
    selected: DisplayMode,
    onSelect: (DisplayMode) -> Unit,
    modifier: Modifier = Modifier,
    showDescriptions: Boolean = false
) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    Column(modifier.selectableGroup().padding(horizontal = 8.dp)) {
        layoutChoices.forEach { layout ->
            RadioButton(
                text = layout.getLayoutName(strings),
                icon = layout.icon,
                selected = selected == layout,
                description = if (showDescriptions) layout.description() else null,
                onClick = { onSelect(layout) }
            )
        }
    }
}

@Composable
private fun DisplayMode.description() = when (this) {
    DisplayMode.CompactGrid -> localize(Res.string.compact_grid_layout_description)
    DisplayMode.ComfortableGrid -> localize(Res.string.comfortable_grid_layout_description)
    DisplayMode.List -> localize(Res.string.list_layout_description)
    DisplayMode.OnlyCover -> localize(Res.string.cover_only_layout_description)
}
