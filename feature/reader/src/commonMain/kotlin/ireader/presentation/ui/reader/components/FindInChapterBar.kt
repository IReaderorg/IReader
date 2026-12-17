package ireader.presentation.ui.reader.components

import androidx.compose.foundation.layout.*
import ireader.core.icons.Icons
import ireader.core.icons.filled.ArrowDownward
import ireader.core.icons.filled.ArrowUpward
import ireader.core.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import ireader.presentation.ui.component.components.ReaderSearchInput
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.i18n.resources.*
import ireader.i18n.resources.Res

/**
 * State for find in chapter functionality
 */
@Stable
data class FindInChapterState(
    val query: String = "",
    val matches: List<IntRange> = emptyList(),
    val currentMatchIndex: Int = 0
) {
    val totalMatches: Int get() = matches.size
    val hasMatches: Boolean get() = matches.isNotEmpty()
    val currentMatch: IntRange? get() = matches.getOrNull(currentMatchIndex)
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
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, strings.localize(Res.string.close_search))
                    }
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
    modifier: Modifier
) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = if (state.hasMatches) "${state.currentMatchIndex + 1}/${state.totalMatches}"
                else strings.localize(Res.string.no_matches_found),
            modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.labelLarge,
            color = if (state.hasMatches) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        IconButton(onClick = onPrevious, enabled = state.hasMatches, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Default.ArrowUpward, strings.localize(Res.string.previous_match))
        }
        IconButton(onClick = onNext, enabled = state.hasMatches, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Default.ArrowDownward, strings.localize(Res.string.next_match))
        }
    }
}
