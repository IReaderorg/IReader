package ireader.presentation.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.component.components.glassEnabled

/** Only the home tabs can draw beneath the floating bar. Dialogs and other routes default to zero. */
val LocalNavigationOverlayHeight = compositionLocalOf { 0.dp }

@Composable
fun navigationContentPadding(
    horizontal: Dp = 0.dp,
    top: Dp = 0.dp,
    bottom: Dp = 0.dp
): PaddingValues {
    val overlay = LocalNavigationOverlayHeight.current
    return remember(horizontal, top, bottom, overlay) {
        PaddingValues(start = horizontal, top = top, end = horizontal, bottom = bottom + overlay)
    }
}

@Composable
fun HomeTabViewport(
    insets: PaddingValues,
    floating: Boolean = true,
    content: @Composable () -> Unit
) {
    val direction = LocalLayoutDirection.current
    val overlay = if (floating && glassEnabled()) insets.calculateBottomPadding() else 0.dp
    Box(
        Modifier.padding(
            start = insets.calculateStartPadding(direction),
            end = insets.calculateEndPadding(direction),
            top = insets.calculateTopPadding(),
            bottom = insets.calculateBottomPadding() - overlay
        ).consumeWindowInsets(insets).fillMaxSize()
    ) {
        CompositionLocalProvider(LocalNavigationOverlayHeight provides overlay, content = content)
        if (overlay > 0.dp) {
            val surface = MaterialTheme.colorScheme.surface
            // Keep the labels legible over both pale covers and dark text. No bitmap capture per frame.
            Spacer(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(overlay + 22.dp).drawWithCache {
                    val fade = Brush.verticalGradient(
                        0f to surface.copy(alpha = 0f),
                        0.36f to surface.copy(alpha = 0.52f),
                        1f to surface.copy(alpha = 0.85f)
                    )
                    onDrawBehind { drawRect(fade) }
                }
            )
        }
    }
}
