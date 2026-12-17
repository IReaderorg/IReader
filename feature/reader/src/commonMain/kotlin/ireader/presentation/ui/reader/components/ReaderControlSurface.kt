package ireader.presentation.ui.reader.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.component.animations.AnimatedVisibility
import ireader.presentation.ui.component.animations.fadeIn
import ireader.presentation.ui.component.animations.fadeOut
import ireader.presentation.ui.component.animations.tween
import ireader.presentation.ui.component.components.ReaderGlassSurface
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

/** Feather only the text behind the open controls. The reading column is never copied or blurred. */
@Composable
internal fun ReaderControlSurface(
    top: Boolean,
    modifier: Modifier = Modifier,
    pageColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit
) {
    val side = if (top) WindowInsetsSides.Top else WindowInsetsSides.Bottom
    val inset = WindowInsets.safeDrawing.only(side + WindowInsetsSides.Horizontal)
    val fade = 28.dp
    Box(
        modifier = modifier.fillMaxWidth().drawWithCache {
            val tint = pageColor.copy(alpha = 0.83f)
            val clear = pageColor.copy(alpha = 0f)
            val brush = Brush.verticalGradient(
                colors = if (top) listOf(tint, clear) else listOf(clear, tint),
                startY = if (top) size.height - fade.toPx() else 0f,
                endY = if (top) size.height else fade.toPx()
            )
            onDrawBehind { drawRect(brush) }
        }.windowInsetsPadding(inset).padding(
            start = 12.dp, end = 12.dp,
            top = if (top) 8.dp else fade,
            bottom = if (top) fade else 10.dp
        ),
        contentAlignment = Alignment.Center
    ) {
        ReaderGlassSurface(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            elevated = true,
            content = content
        )
    }
}

/** Keep body text from competing with controls over the center of a page. */
@Composable
fun readerOverlayColor() = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f)
