package ireader.presentation.ui.reader.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.Check
import ireader.core.icons.filled.Delete
import ireader.domain.models.fonts.CustomFont
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.action_cannot_be_undone
import ireader.i18n.resources.all_google_fonts
import ireader.i18n.resources.cancel
import ireader.i18n.resources.custom_fonts
import ireader.i18n.resources.delete
import ireader.i18n.resources.delete_font
import ireader.i18n.resources.delete_font_1
import ireader.i18n.resources.enter_font_name
import ireader.i18n.resources.font_name
import ireader.i18n.resources.import_action
import ireader.i18n.resources.import_font
import ireader.i18n.resources.loading_fonts
import ireader.i18n.resources.no_results_found
import ireader.i18n.resources.popular_fonts
import ireader.i18n.resources.search_fonts
import ireader.i18n.resources.the_quick_brown_fox_jumps_over_the_lazy_dog
import ireader.presentation.ui.component.components.PillIndication
import ireader.presentation.ui.component.components.ReaderSearchField
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import kotlinx.collections.immutable.ImmutableList

private val popularNames = listOf(
    "Lora", "Merriweather", "Roboto", "Open Sans", "Lato", "Montserrat", "Playfair Display", "PT Serif"
).mapIndexed { index, name -> name.lowercase() to index }.toMap()

@Composable
fun FontPicker(
    selectedFontId: String,
    customFonts: ImmutableList<CustomFont>,
    systemFonts: ImmutableList<CustomFont>,
    onChoose: (CustomFont) -> Unit,
    onDeleteFont: (String) -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    var toDelete by remember { mutableStateOf<CustomFont?>(null) }
    var query by remember { mutableStateOf("") }
    val focus = LocalFocusManager.current
    val list = rememberLazyListState()
    val (popular, other) = remember(systemFonts) {
        val (first, rest) = systemFonts.partition { it.name.lowercase() in popularNames }
        first.sortedBy { popularNames[it.name.lowercase()] } to rest
    }
    val matches = remember(customFonts, popular, other, query) {
        val term = query.trim()
        fun List<CustomFont>.matching() = if (term.isEmpty()) this else filter {
            it.name.contains(term, ignoreCase = true)
        }
        listOf(customFonts.matching(), popular.matching(), other.matching())
    }
    val labels = listOf(
        localize(Res.string.custom_fonts), localize(Res.string.popular_fonts), localize(Res.string.all_google_fonts)
    )
    LaunchedEffect(query) { list.scrollToItem(0) }
    Column(modifier.fillMaxWidth()) {
        ReaderSearchField(
            query = query,
            onValueChange = { query = it },
            hint = localize(Res.string.search_fonts),
            onConfirm = { focus.clearFocus() },
            requestInitialFocus = false,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
        LazyColumn(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            state = list,
            contentPadding = PaddingValues(start = 10.dp, end = 10.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            matches.forEachIndexed { index, fonts ->
                fontSection(labels[index], fonts, selectedFontId, onChoose, onDelete = { toDelete = it })
            }
            if (isLoading || matches.all { it.isEmpty() }) {
                item { FontListStatus(isLoading) }
            }
        }
    }
    toDelete?.let { font ->
        ConfirmFontDeletion(font, onDismiss = { toDelete = null }, onConfirm = {
            toDelete = null
            onDeleteFont(font.id)
        })
    }
}

private fun LazyListScope.fontSection(
    title: String,
    fonts: List<CustomFont>,
    selectedId: String,
    onChoose: (CustomFont) -> Unit,
    onDelete: (CustomFont) -> Unit
) {
    if (fonts.isEmpty()) return
    item(contentType = "heading") {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Text(
                fonts.size.toString(), style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
    items(fonts, key = { it.id }, contentType = { "font" }) { font ->
        FontItem(
            font, font.id == selectedId, onClick = { onChoose(font) },
            onDelete = if (font.isSystemFont) null else ({ onDelete(font) })
        )
    }
}

@Composable
private fun FontItem(font: CustomFont, selected: Boolean, onClick: () -> Unit, onDelete: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape).background(if (selected) colors.primaryContainer else Color.Transparent),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier.weight(1f).heightIn(min = 56.dp)
                .selectable(
                    selected = selected, onClick = onClick, role = Role.RadioButton,
                    interactionSource = null, indication = PillIndication(colors.primary)
                ).padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    font.name, style = MaterialTheme.typography.titleSmall,
                    color = if (selected) colors.onPrimaryContainer else colors.onSurface
                )
                Text(
                    localize(Res.string.the_quick_brown_fox_jumps_over_the_lazy_dog),
                    style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant
                )
            }
            if (selected) Icon(Icons.Default.Check, null, Modifier.size(20.dp), tint = colors.onPrimaryContainer)
        }
        if (onDelete != null) {
            IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Default.Delete, localize(Res.string.delete_font_1), tint = colors.error)
            }
        }
    }
}

@Composable
private fun FontListStatus(loading: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
        Text(
            localize(if (loading) Res.string.loading_fonts else Res.string.no_results_found),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ConfirmFontDeletion(font: CustomFont, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(localize(Res.string.delete_font)) },
        text = { Text(font.name + "\n\n" + localize(Res.string.action_cannot_be_undone)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(localize(Res.string.delete), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(localize(Res.string.cancel)) } }
    )
}

/**
 * Dialog for importing a font
 */
@Composable
fun ImportFontDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    var fontName by remember { mutableStateOf("") }

    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(localizeHelper.localize(Res.string.import_font))
        },
        text = {
            Column {
                Text(localizeHelper.localize(Res.string.enter_font_name))
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = fontName,
                    onValueChange = { fontName = it },
                    label = { Text(localizeHelper.localize(Res.string.font_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(fontName) },
                enabled = fontName.isNotBlank()
            ) {
                Text(localizeHelper.localize(Res.string.import_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(localizeHelper.localize(Res.string.cancel))
            }
        },
        modifier = modifier
    )
}
