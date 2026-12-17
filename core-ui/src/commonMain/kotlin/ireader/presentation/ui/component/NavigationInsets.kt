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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.component.components.glassEnabled
import kotlin.math.ceil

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
    val overlay = if (floating && glassEnabled()) insets.calculateBottomPadding() else 0.dp
    val blur = if (overlay > 0.dp) rememberNavigationBlur() else null
    Box(
        modifier.padding(
            start = insets.calculateStartPadding(direction),
            end = insets.calculateEndPadding(direction),
            top = insets.calculateTopPadding(),
            bottom = insets.calculateBottomPadding() - overlay
        ).consumeWindowInsets(insets).fillMaxSize().navigationBackdrop(overlay, blur)
    ) {
        CompositionLocalProvider(LocalNavigationOverlayHeight provides overlay, content = content)
        if (overlay > 0.dp) {
            val surface = MaterialTheme.colorScheme.surface
            // Keep the labels legible over both pale covers and dark text. No bitmap capture per frame.
            Spacer(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(overlay + 22.dp).drawWithCache {
                    val fade = Brush.verticalGradient(
                        0f to surface.copy(alpha = 0f),
                        0.36f to surface.copy(alpha = if (blur == null) 0.72f else 0.14f),
                        1f to surface.copy(alpha = if (blur == null) 0.93f else 0.44f)
                    )
                    onDrawBehind { drawRect(fade) }
                }
            )
        }
    }
}

@Composable
private fun rememberNavigationBlur(): RenderEffect? {
    val config = LocalPerformanceConfig.current
    if (!config.enableLayerPromotion || !config.enableHardwareAcceleration) return null
    return remember { BlurEffect(3f, 3f, TileMode.Clamp).takeIf { it.isSupported() } }
}

// Record the page once as drawing commands. The only blurred layer is the small strip under the bar.
@Composable
private fun Modifier.navigationBackdrop(height: Dp, blur: RenderEffect?): Modifier {
    if (blur == null) return this
    val page = rememberGraphicsLayer()
    val strip = rememberGraphicsLayer()
    return drawWithCache {
        // One texel per 3 dp, including a little space to feather the edge above the controls.
        val factor = 3.dp.toPx().coerceAtLeast(2f)
        val top = (size.height - height.toPx() - 20.dp.toPx()).coerceAtLeast(0f)
        val extent = IntSize(
            ceil(size.width / factor).toInt().coerceAtLeast(1),
            ceil((size.height - top) / factor).toInt().coerceAtLeast(1)
        )
        val edge = Brush.verticalGradient(
            listOf(Color.Transparent, Color.Black),
            endY = 24.dp.toPx() / factor
        )
        strip.renderEffect = blur
        onDrawWithContent {
            page.record { this@onDrawWithContent.drawContent() }
            drawLayer(page)
            strip.record(extent) {
                scale(1f / factor, pivot = Offset.Zero) {
                    translate(top = -top) { drawLayer(page) }
                }
                drawRect(edge, blendMode = BlendMode.DstIn)
            }
            clipRect(top = top) {
                translate(top = top) {
                    scale(factor, pivot = Offset.Zero) { drawLayer(strip) }
                }
            }
        }
    }
}
