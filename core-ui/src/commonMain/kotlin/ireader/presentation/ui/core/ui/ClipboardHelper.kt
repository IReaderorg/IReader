package ireader.presentation.ui.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import kotlinx.coroutines.launch

/**
 * Multiplatform plain-text [ClipEntry] factory backed by each platform's native clipboard entry.
 */
expect fun createPlainTextClipEntry(text: String): ClipEntry

/**
 * Extracts plain text from a platform [ClipEntry], or `null` if unavailable.
 */
expect fun ClipEntry.readPlainText(): String?

/**
 * Non-deprecated replacement for `LocalClipboardManager.current.setText(...)` using
 * Compose 1.8+ [LocalClipboard].
 */
@Composable
fun rememberClipboardCopy(): (String) -> Unit {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    return remember(clipboard, scope) {
        { text ->
            scope.launch {
                clipboard.setClipEntry(createPlainTextClipEntry(text))
            }
        }
    }
}

/**
 * Non-deprecated replacement for `LocalClipboardManager.current.getText()` using
 * Compose 1.8+ [LocalClipboard].
 */
@Composable
fun rememberClipboardPaste(): ((String) -> Unit) -> Unit {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    return remember(clipboard, scope) {
        { onText ->
            scope.launch {
                clipboard.getClipEntry()?.readPlainText()?.let(onText)
            }
        }
    }
}
