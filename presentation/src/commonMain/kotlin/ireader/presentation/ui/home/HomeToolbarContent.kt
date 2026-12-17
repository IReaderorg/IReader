package ireader.presentation.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.Close
import ireader.core.icons.filled.Search
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.clear_search
import ireader.i18n.resources.close
import ireader.i18n.resources.search_hint
import ireader.presentation.ui.component.components.ReaderGlassSurface

@Composable
internal fun HomeTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

/**
 * IrisSearchBar adapted for IReader's toolbar actions, keyboard and Material themes.
 * Iris UI Kit, Copyright 2026 Markus-Q, Apache-2.0.
 */
@Composable
fun HomeSearchField(
    query: String,
    onValueChange: (String) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    hint: String = localize(Res.string.search_hint),
    onClose: (() -> Unit)? = null,
    onClear: () -> Unit = { onValueChange("") },
    focusRequester: FocusRequester = remember { FocusRequester() }
) {
    val colors = MaterialTheme.colorScheme
    val keyboard = LocalSoftwareKeyboardController.current
    val field = rememberSearchState(query, onValueChange)
    val empty by remember(field) { derivedStateOf { field.text.isEmpty() } }
    ReaderGlassSurface(modifier.fillMaxWidth(), containerColor = colors.surfaceContainerHigh) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                state = field,
                modifier = Modifier.weight(1f).focusRequester(focusRequester),
                lineLimits = TextFieldLineLimits.SingleLine,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                onKeyboardAction = { onConfirm() },
                decorator = { input -> SearchInput(hint, empty, input) }
            )
            if (!empty || onClose != null) {
                IconButton(
                    onClick = {
                        if (empty) {
                            onClose?.invoke()
                        } else {
                            onClear()
                            focusRequester.requestFocus()
                            keyboard?.show()
                        }
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = localize(if (empty) Res.string.close else Res.string.clear_search),
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
    LaunchedEffect(focusRequester) { focusRequester.requestFocus() }
}

@Composable
private fun SearchInput(hint: String, empty: Boolean, input: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(start = 14.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(20.dp), tint = colors.primary)
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (empty) {
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            input()
        }
    }
}

@Composable
private fun rememberSearchState(query: String, onValueChange: (String) -> Unit): TextFieldState {
    val field = remember { TextFieldState(query) }
    val currentQuery by rememberUpdatedState(query)
    val onChange by rememberUpdatedState(onValueChange)

    // Leave the cursor, selection and composing range alone on the normal typing round trip.
    LaunchedEffect(query) {
        if (field.text.toString() != query) field.setTextAndPlaceCursorAtEnd(query)
    }
    LaunchedEffect(field) {
        snapshotFlow { field.text.toString() }.collect { text ->
            if (text != currentQuery) onChange(text)
        }
    }
    return field
}
