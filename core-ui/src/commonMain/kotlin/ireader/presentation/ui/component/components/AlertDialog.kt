package ireader.presentation.ui.component.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.core.theme.Shapes

@Composable
fun IAlertDialog(
    onDismissRequest: () -> Unit = {},
    confirmButton: @Composable () -> Unit = {},
    modifier: Modifier = Modifier,
    dismissButton: @Composable() (() -> Unit)? = null,
    icon: @Composable() (() -> Unit)? = null,
    title: @Composable() (() -> Unit)? = {},
    text: @Composable() (() -> Unit)? = {},
    shape: Shape = Shapes.medium,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    iconContentColor: Color = contentColorFor(MaterialTheme.colorScheme.surface),
    titleContentColor: Color = contentColorFor(MaterialTheme.colorScheme.surface),
    textContentColor: Color = contentColorFor(MaterialTheme.colorScheme.surface),
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        modifier = modifier,
        dismissButton = dismissButton,
        icon = icon,
        title = title,
        text = text,
        shape = shape,
        containerColor = containerColor,
        iconContentColor = iconContentColor,

    )
}

/** The caller owns the selection and decides whether choosing a row also dismisses the dialog. */
@Composable
fun SingleChoiceDialog(
    title: String,
    optionCount: Int,
    selectedIndex: Int,
    optionLabel: (Int) -> String,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    confirmButton: @Composable () -> Unit = {}
) {
    IAlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(Modifier.heightIn(max = 360.dp).selectableGroup()) {
                items(optionCount) { index ->
                    val selected = index == selectedIndex
                    ReaderSettingsRow(
                        title = optionLabel(index),
                        description = null,
                        icon = null,
                        enabled = true,
                        compact = true,
                        modifier = Modifier.fillMaxWidth().selectable(
                            selected = selected,
                            role = Role.RadioButton,
                            onClick = { onSelect(index) }
                        )
                    ) {
                        RadioButton(selected = selected, onClick = null)
                    }
                }
            }
        },
        confirmButton = confirmButton
    )
}
