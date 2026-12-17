package ireader.presentation.ui.reader.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.Close
import ireader.core.icons.filled.Translate
import ireader.i18n.localize
import ireader.i18n.resources.*
import ireader.i18n.resources.Res
import ireader.presentation.ui.component.animations.AnimatedVisibility
import ireader.presentation.ui.component.animations.animateFloatAsState
import ireader.presentation.ui.component.animations.fadeIn
import ireader.presentation.ui.component.animations.fadeOut
import ireader.presentation.ui.component.components.ReaderGlassSurface
import ireader.presentation.ui.component.reusable_composable.AppIconButton

@Composable
fun TranslationProgressIndicator(
    isVisible: Boolean,
    progress: () -> Float,
    engineName: () -> String,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        // Keep the engine that started this translation for the life of the visible panel.
        val engine = remember { engineName() }
        val fraction = progress().coerceIn(0f, 1f)
        val animatedProgress by animateFloatAsState(
            targetValue = fraction,
            animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        )
        val shape = MaterialTheme.shapes.extraLarge
        ReaderGlassSurface(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth().background(readerOverlayColor(), shape),
            shape = shape,
            elevated = true,
        ) {
            Column(Modifier.padding(16.dp)) {
                TranslationHeader(engine, onCancel)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.weight(1f).height(6.dp),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        color = MaterialTheme.colorScheme.primary,
                        strokeCap = StrokeCap.Round,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "${(fraction * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun TranslationHeader(engine: String, onCancel: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.Translate,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(localize(Res.string.translating), style = MaterialTheme.typography.titleMedium)
            Text(
                text = engine,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        AppIconButton(
            imageVector = Icons.Default.Close,
            contentDescription = localize(Res.string.cancel),
            onClick = onCancel,
        )
    }
}
