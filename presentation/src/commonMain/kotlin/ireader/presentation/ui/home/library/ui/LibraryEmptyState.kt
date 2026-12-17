package ireader.presentation.ui.home.library.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.Explore
import ireader.core.icons.filled.FilterList
import ireader.core.icons.filled.FolderOpen
import ireader.core.icons.filled.SearchOff
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.browse_sources
import ireader.i18n.resources.empty_category_title
import ireader.i18n.resources.empty_filtered_library_hint
import ireader.i18n.resources.empty_library
import ireader.i18n.resources.filter
import ireader.i18n.resources.import_epub
import ireader.i18n.resources.import_from_device
import ireader.i18n.resources.import_pdf
import ireader.i18n.resources.no_books_in_library
import ireader.i18n.resources.no_matches_found
import ireader.presentation.ui.core.ui.EmptyScreen
import ireader.presentation.ui.core.ui.EmptyScreenButton

@Composable
internal fun LibraryEmptyState(
    filtered: Boolean,
    otherCategoriesHaveBooks: Boolean,
    onFilter: () -> Unit,
    onBrowse: () -> Unit,
    onImportEpub: () -> Unit,
    onImportPdf: () -> Unit,
) {
    if (filtered) {
        EmptyScreen(
            text = localize(Res.string.no_matches_found),
            description = localize(Res.string.empty_filtered_library_hint),
            icon = Icons.Default.SearchOff
        ) {
            EmptyScreenButton(localize(Res.string.filter), Icons.Default.FilterList, onClick = onFilter)
        }
        return
    }

    EmptyScreen(
        text = localize(
            if (otherCategoriesHaveBooks) Res.string.empty_category_title else Res.string.no_books_in_library
        ),
        description = localize(Res.string.empty_library)
    ) {
        EmptyScreenButton(localize(Res.string.browse_sources), Icons.Default.Explore, onClick = onBrowse)
        Box(Modifier.padding(top = 4.dp)) {
            var expanded by remember { mutableStateOf(false) }
            TextButton(onClick = { expanded = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(20.dp))
                Text(localize(Res.string.import_from_device), modifier = Modifier.padding(start = 8.dp))
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(
                    text = { Text(localize(Res.string.import_epub)) },
                    onClick = { expanded = false; onImportEpub() }
                )
                DropdownMenuItem(
                    text = { Text(localize(Res.string.import_pdf)) },
                    onClick = { expanded = false; onImportPdf() }
                )
            }
        }
    }
}
