package ireader.presentation.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ireader.presentation.core.theme.LocalEInkMode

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
    modifier: Modifier = Modifier,
    floating: Boolean = true,
    content: @Composable () -> Unit
) {
    val direction = LocalLayoutDirection.current
    val overlay = if (floating && !LocalEInkMode.current) insets.calculateBottomPadding() else 0.dp
    Box(
        modifier.padding(
            start = insets.calculateStartPadding(direction),
            end = insets.calculateEndPadding(direction),
            top = insets.calculateTopPadding(),
            bottom = insets.calculateBottomPadding() - overlay
        ).consumeWindowInsets(insets).fillMaxSize()
    ) {
        CompositionLocalProvider(LocalNavigationOverlayHeight provides overlay, content = content)
    }
}
