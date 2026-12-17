package ireader.presentation.ui.reader.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.ArrowBack
import ireader.core.icons.filled.ArrowDownward
import ireader.core.icons.filled.ArrowUpward
import ireader.i18n.resources.*
import ireader.i18n.resources.Res
import ireader.presentation.ui.component.components.ReaderSearchInput
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.core.theme.LocalLocalizeHelper

/**
 * State for find in chapter functionality
 */
@Stable
data class FindInChapterState(
    val query: String = "",
    val totalMatches: Int = 0,
    val currentMatchIndex: Int = 0
) {
    val hasMatches: Boolean get() = totalMatches > 0
}

@Composable
fun FindInChapterBar(
    state: FindInChapterState,
    onQueryChange: (String) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    pageColor: Color = MaterialTheme.colorScheme.surface
) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    ReaderControlSurface(top = true, modifier = modifier, pageColor = pageColor) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(4.dp)) {
            val inline = maxWidth >= 480.dp && LocalDensity.current.fontScale <= 1.2f
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIconButton(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.localize(Res.string.close_search),
                        onClick = onClose
                    )
                    Box(Modifier.weight(1f)) {
                        ReaderSearchInput(
                            query = state.query,
                            onValueChange = onQueryChange,
                            onConfirm = { if (state.hasMatches) onNext() },
                            hint = strings.localize(Res.string.find_in_chapter),
                            showIcon = false
                        )
                    }
                    if (inline && state.query.isNotEmpty()) {
                        MatchControls(state, onNext, onPrevious, Modifier.width(194.dp))
                    }
                }
                if (!inline && state.query.isNotEmpty()) {
                    MatchControls(state, onNext, onPrevious, Modifier.fillMaxWidth().padding(start = 16.dp))
                }
            }
        }
    }
}

@Composable
private fun MatchControls(
    state: FindInChapterState,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = if (state.hasMatches) "${state.currentMatchIndex + 1}/${state.totalMatches}"
                else strings.localize(Res.string.no_matches_found),
            modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.labelLarge,
            color = if (state.hasMatches) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        AppIconButton(
            imageVector = Icons.Default.ArrowUpward,
            contentDescription = strings.localize(Res.string.previous_match),
            enabled = state.hasMatches,
            onClick = onPrevious
        )
        AppIconButton(
            imageVector = Icons.Default.ArrowDownward,
            contentDescription = strings.localize(Res.string.next_match),
            enabled = state.hasMatches,
            onClick = onNext
        )
    }
}
