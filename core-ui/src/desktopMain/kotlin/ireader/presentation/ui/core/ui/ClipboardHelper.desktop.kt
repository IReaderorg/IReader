package ireader.presentation.ui.core.ui

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.StringSelection
import java.awt.datatransfer.Transferable

@OptIn(ExperimentalComposeUiApi::class)
actual fun createPlainTextClipEntry(text: String): ClipEntry =
    ClipEntry(StringSelection(text))

@OptIn(ExperimentalComposeUiApi::class)
actual fun ClipEntry.readPlainText(): String? {
    val transferable = nativeClipEntry as? Transferable ?: return null
    return if (transferable.isDataFlavorSupported(DataFlavor.stringFlavor)) {
        runCatching { transferable.getTransferData(DataFlavor.stringFlavor) as? String }.getOrNull()
    } else {
        null
    }
}
