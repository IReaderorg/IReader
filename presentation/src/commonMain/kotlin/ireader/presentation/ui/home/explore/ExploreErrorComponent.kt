package ireader.presentation.ui.home.explore

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.Public
import ireader.core.icons.filled.Refresh
import ireader.core.icons.filled.Search
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.no_results_found
import ireader.i18n.resources.open_in_webView
import ireader.i18n.resources.retry
import ireader.i18n.resources.something_went_wrong
import ireader.presentation.core.ui.OutlinedActionButton
import ireader.presentation.ui.core.ui.EmptyScreen
import ireader.presentation.ui.core.ui.EmptyScreenButton

@Composable
fun ExploreScreenError(
    error: String?,
    onRefresh: () -> Unit,
    onWebView: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val empty = error.isNullOrBlank()
    EmptyScreen(
        text = localize(if (empty) Res.string.no_results_found else Res.string.something_went_wrong),
        description = error,
        icon = if (empty) Icons.Default.Search else Icons.Default.Refresh,
        modifier = modifier
    ) {
        EmptyScreenButton(localize(Res.string.retry), Icons.Default.Refresh, onRefresh)
        if (onWebView != null) {
            OutlinedActionButton(
                title = localize(Res.string.open_in_webView),
                icon = Icons.Default.Public,
                onClick = onWebView,
                modifier = Modifier.padding(top = 8.dp).heightIn(min = 48.dp)
            )
        }
    }
}
