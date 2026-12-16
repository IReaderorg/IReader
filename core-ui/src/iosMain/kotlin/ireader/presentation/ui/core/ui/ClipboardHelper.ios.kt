package ireader.presentation.ui.core.ui

import androidx.compose.ui.platform.ClipEntry

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
actual fun createPlainTextClipEntry(text: String): ClipEntry =
    ClipEntry.withPlainText(text)

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
actual fun ClipEntry.readPlainText(): String? = getPlainText()
