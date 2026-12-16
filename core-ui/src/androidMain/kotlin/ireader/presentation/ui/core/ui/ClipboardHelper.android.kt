package ireader.presentation.ui.core.ui

import android.content.ClipData
import androidx.compose.ui.platform.ClipEntry

actual fun createPlainTextClipEntry(text: String): ClipEntry =
    ClipEntry(ClipData.newPlainText("text", text))

actual fun ClipEntry.readPlainText(): String? =
    clipData.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()
