package ireader.presentation.ui.component.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import ireader.presentation.core.theme.LocalEInkMode

/** Opaque rounded Material 3 tonal surface so buttons stay legible over book covers, profile art and reader pages. */
@Composable
fun ReaderButtonSurface(
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    shape: Shape = CircleShape,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val eInk = LocalEInkMode.current
    Surface(
        modifier = modifier,
        shape = shape,
        color = if (emphasized) colors.secondaryContainer else colors.surfaceContainerHigh,
        contentColor = if (emphasized) colors.onSecondaryContainer else colors.onSurface,
        border = if (eInk) BorderStroke(1.dp, colors.outlineVariant) else null,
    ) {
        Box(propagateMinConstraints = true) {
            content()
        }
    }
}
