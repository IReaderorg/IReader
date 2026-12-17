/*
 * Adapted from Iris UI Kit, Copyright 2026 Markus-Q. Apache-2.0.
 * https://github.com/Markus-Q/ColorOS-17-Jetpack-Compose/tree/6eecaf8bdd7280ece47381d2567bba535feff734
 * IReader uses a cached translucent gradient and rim in place of Android's backdrop renderer.
 */
package ireader.presentation.ui.component.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import ireader.presentation.core.theme.LocalEInkMode
import ireader.presentation.ui.component.AnimationPolicy
import ireader.presentation.ui.component.LocalPerformanceConfig

@Composable
internal fun glassEnabled(): Boolean =
    !LocalEInkMode.current && !AnimationPolicy.animationsDisabled &&
        LocalPerformanceConfig.current.animationDurationMs > 0

/** A translucent surface for small controls. No backdrop snapshots or live blur while scrolling. */
@Composable
fun ReaderGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    elevated: Boolean = false,
    content: @Composable () -> Unit
) {
    val config = LocalPerformanceConfig.current
    val accent = MaterialTheme.colorScheme.primary
    val layer = if (!glassEnabled()) {
        Modifier.clip(shape).background(containerColor)
    } else {
        val shadow = if (elevated && config.enableShadows) Modifier.shadow(4.dp, shape, clip = false) else Modifier
        shadow.clip(shape).glassTint(shape, containerColor, accent)
    }
    CompositionLocalProvider(
        LocalContentColor provides contentColor,
        LocalIndication provides PillIndication(accent)
    ) {
        Box(modifier.then(layer)) { content() }
    }
}

private fun Modifier.glassTint(shape: Shape, surface: Color, accent: Color) = drawWithCache {
    val dark = surface.luminance() < 0.4f
    // A darker lens needs more tint to protect light text when it floats over a white page.
    val tint = lerp(surface, accent, if (dark) 0.19f else 0.13f)
    val sheen = Brush.linearGradient(
        0f to lerp(tint, Color.White, if (dark) 0.08f else 0.5f).copy(alpha = 0.89f),
        0.42f to surface.copy(alpha = if (dark) 0.81f else 0.7f),
        0.78f to tint.copy(alpha = if (dark) 0.84f else 0.73f),
        1f to surface.copy(alpha = 0.8f)
    )
    val rim = Brush.verticalGradient(
        0f to Color.White.copy(alpha = if (dark) 0.38f else 1f),
        0.4f to Color.White.copy(alpha = if (dark) 0.13f else 0.54f),
        0.8f to accent.copy(alpha = if (dark) 0.21f else 0.11f),
        1f to accent.copy(alpha = if (dark) 0.32f else 0.23f)
    )
    val outline = shape.createOutline(size, layoutDirection, this)
    val stroke = Stroke(width = 2.dp.toPx())
    onDrawWithContent {
        drawRect(sheen)
        drawContent()
        drawOutline(outline, rim, style = stroke)
    }
}
