package ireader.presentation.ui.component.reusable_composable

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.core.source.model.Command
import ireader.core.source.model.Filter

@Composable
fun TextField(
    filter: Filter.Text,
    onUpdate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    SourceTextInput(
        label = filter.name,
        value = filter.value,
        onUpdate = onUpdate,
        modifier = modifier.padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

@Composable
fun TextField(command: Command.Chapter.Text, onUpdate: (String) -> Unit) {
    SourceTextInput(command.name, command.value, onUpdate, hint = command.hint)
}

@Composable
fun TextField(command: Command<String>, onUpdate: (String) -> Unit, hint: String = "") {
    SourceTextInput(command.name, command.value, onUpdate, hint = hint)
}

@Composable
fun TextField(command: Command.Text, onUpdate: (String) -> Unit) {
    SourceTextInput(command.name, command.value, onUpdate, hint = command.hint)
}

@Composable
private fun SourceTextInput(
    label: String,
    value: String,
    onUpdate: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String = "",
) {
    // Extension filters and commands expose ordinary mutable properties, not Compose state.
    var text by remember(value) { mutableStateOf(value) }
    OutlinedTextField(
        value = text,
        onValueChange = {
            text = it
            onUpdate(it)
        },
        label = { Text(label) },
        placeholder = if (hint.isBlank()) null else ({ Text(hint) }),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    )
}
