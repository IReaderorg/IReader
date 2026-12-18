package ireader.presentation.ui.component.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.component.reusable_composable.AppIconButtonSize

/** A floating group of selection actions. Callers can group secondary actions when space is tight. */
@Composable
fun SelectionActions(
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.(availableSlots: Int) -> Unit
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        val inset = 4.dp
        val slots = ((maxWidth - inset * 2) / AppIconButtonSize).toInt()
        ReaderSurface(
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            elevated = true,
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(inset),
                verticalAlignment = Alignment.CenterVertically
            ) {
                actions(slots)
            }
        }
    }
}
