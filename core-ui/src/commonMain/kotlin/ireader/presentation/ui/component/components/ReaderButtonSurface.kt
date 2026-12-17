package ireader.presentation.ui.component.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.compositeOver

/** Opaque so buttons stay legible over book covers, profile art and reader pages. */
@Composable
fun ReaderButtonSurface(
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val ink = if (emphasized) colors.primary else colors.onSurface
    val fill = ink.copy(alpha = if (emphasized) 0.13f else 0.07f).compositeOver(colors.surface)
    CompositionLocalProvider(
        LocalContentColor provides ink,
        LocalIndication provides PillIndication(ink),
    ) {
        Box(
            modifier = modifier.clip(MaterialTheme.shapes.medium).background(fill),
            propagateMinConstraints = true,
        ) {
            content()
        }
    }
}
