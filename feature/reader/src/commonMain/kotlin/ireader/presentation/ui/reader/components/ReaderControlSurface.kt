package ireader.presentation.ui.reader.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.component.animations.AnimatedVisibility
import ireader.presentation.ui.component.animations.fadeIn
import ireader.presentation.ui.component.animations.fadeOut
import ireader.presentation.ui.component.animations.tween
import ireader.presentation.ui.component.components.ReaderSurface
import ireader.presentation.ui.reader.viewmodel.ReaderState

/** Loading or replacing a chapter is never an implicit request to show the controls. */
internal val ReaderState.controlsVisible: Boolean
    get() = when (this) {
        ReaderState.Loading -> false
        is ReaderState.Error -> true
        is ReaderState.Success -> !isReaderModeEnabled && !showSettingsBottomSheet && !showFindInChapter
    }

@Composable
fun ReaderBarVisibility(
    state: ReaderState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = state.controlsVisible,
        modifier = modifier,
        enter = fadeIn(tween(120)),
        exit = fadeOut(tween(90)),
    ) { content() }
}

/** Full-width opaque Material 3 surface for the reader top and bottom control bars. */
@Composable
internal fun ReaderControlSurface(
    top: Boolean,
    modifier: Modifier = Modifier,
    pageColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit
) {
    val side = if (top) WindowInsetsSides.Top else WindowInsetsSides.Bottom
    val inset = WindowInsets.safeDrawing.only(side + WindowInsetsSides.Horizontal)
    val shape = if (top) {
        RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    }
    ReaderSurface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        elevated = true,
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().windowInsetsPadding(inset),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                content()
            }
        }
    }
}

/** Keep body text from competing with controls over the center of a page. */
@Composable
fun readerOverlayColor() = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f)
