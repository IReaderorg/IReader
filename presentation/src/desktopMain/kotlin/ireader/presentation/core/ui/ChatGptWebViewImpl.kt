package ireader.presentation.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.domain.usecases.translate.WebscrapingTranslateEngine
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.i18n.resources.*
import ireader.i18n.resources.Res
import ireader.i18n.localize

/**
 * Desktop placeholder implementation
 * WebView is not available on desktop, so we show a placeholder
 */
@Composable
actual fun ChatGptWebViewImpl(
    engine: WebscrapingTranslateEngine,
    onTranslationDone: () -> Unit,
    onClose: () -> Unit
) {
    val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                localize(Res.string.chatgpt_webview_is_only_available_on_android),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                localize(Res.string.this_feature_uses_a_webview_to_log_into_chatgpt),
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Button(onClick = onClose) {
                Text(localizeHelper.localize(Res.string.go_back))
            }
        }
    }
} 
