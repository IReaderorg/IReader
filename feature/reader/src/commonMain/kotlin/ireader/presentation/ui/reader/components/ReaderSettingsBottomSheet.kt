package ireader.presentation.ui.reader.components

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.presentation.core.ModalBottomSheet
import ireader.presentation.ui.component.IBackHandler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderSettingsBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    IBackHandler(enabled = true, onBack = onDismiss)
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        dragHandle = null,
        containerColor = readerSettingsSurfaceColor(),
        contentColor = colors.onSurface,
        scrimColor = colors.scrim.copy(alpha = 0.28f)
    ) {
        content(Modifier.heightIn(min = 300.dp).fillMaxHeight(0.6f))
    }
}
