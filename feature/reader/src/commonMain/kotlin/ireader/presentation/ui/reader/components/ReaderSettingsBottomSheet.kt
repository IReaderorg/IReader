package ireader.presentation.ui.reader.components

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.domain.models.prefs.PreferenceValues
import ireader.presentation.core.ModalBottomSheet
import ireader.presentation.ui.component.IBackHandler
import ireader.presentation.ui.reader.viewmodel.ReaderScreenViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderSettingsBottomSheet(
    modifier: Modifier = Modifier,
    vm: ReaderScreenViewModel,
    onDismiss: () -> Unit,
    onFontSelected: (Int) -> Unit,
    onToggleAutoBrightness: () -> Unit,
    onChangeBrightness: (Float) -> Unit,
    onBackgroundChange: (themeId: Long) -> Unit,
    onTextAlign: (PreferenceValues.PreferenceTextAlignment) -> Unit,
    onNavigate: ((String) -> Unit) = {}
) {
    IBackHandler(enabled = true, onBack = onDismiss)
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        dragHandle = null,
        containerColor = colors.surface.copy(alpha = 0.68f),
        contentColor = colors.onSurface,
        scrimColor = colors.scrim.copy(alpha = 0.28f)
    ) {
        ReaderSettingMainLayout(
            modifier = Modifier.heightIn(min = 300.dp).fillMaxHeight(0.6f),
            vm = vm,
            onFontSelected = onFontSelected,
            onToggleAutoBrightness = onToggleAutoBrightness,
            onChangeBrightness = onChangeBrightness,
            onBackgroundChange = onBackgroundChange,
            onTextAlign = onTextAlign,
            onNavigate = onNavigate
        )
    }
}
