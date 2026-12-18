package ireader.presentation.ui.component.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import ireader.presentation.core.theme.LocalEInkMode
import ireader.presentation.ui.component.LocalPerformanceConfig

/** Shared Material 3 surface for cards, panels, toolbars and floating controls. */
@Composable
fun ReaderSurface(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = contentColorFor(containerColor),
    elevated: Boolean = false,
    content: @Composable () -> Unit,
) {
    val config = LocalPerformanceConfig.current
    val eInk = LocalEInkMode.current
    Surface(
        modifier = modifier,
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = if (elevated && !eInk) 3.dp else 0.dp,
        shadowElevation = if (elevated && !eInk && config.enableShadows) 3.dp else 0.dp,
        border = if (eInk) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
        content = content,
    )
}
