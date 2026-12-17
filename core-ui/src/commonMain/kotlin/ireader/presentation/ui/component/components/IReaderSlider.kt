/*
 * Adapted from Iris UI Kit, Copyright 2026 Markus-Q. Apache-2.0.
 * https://github.com/Markus-Q/ColorOS-17-Jetpack-Compose/tree/6eecaf8bdd7280ece47381d2567bba535feff734
 * IrisSlider styling adapted to Material's state, semantics, gestures and keyboard controls.
 */
package ireader.presentation.ui.component.components

import androidx.annotation.IntRange
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ireader.presentation.core.theme.LocalEInkMode
import ireader.presentation.ui.component.AnimationPolicy
import ireader.presentation.ui.component.LocalPerformanceConfig
import ireader.presentation.ui.component.animations.animateFloatAsState
import ireader.presentation.ui.component.animations.tween

/**
 * Reusable stateless wrapper around Material 3's non-deprecated [SliderState]-based [Slider].
 *
 * Keeps external `value` synchronized with the internal [SliderState] while preserving
 * a clean unidirectional `value` / `onValueChange` call-site API across all screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IReaderSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    colors: SliderColors = SliderDefaults.colors(),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val clampedValue = value.coerceIn(valueRange.start, valueRange.endInclusive)
    val sliderState = remember(valueRange, steps) {
        SliderState(clampedValue, steps, valueRange)
    }
    if (sliderState.value != clampedValue) {
        sliderState.value = clampedValue
    }
    Slider(
        state = sliderState,
        onValueChange = { newValue ->
            sliderState.value = newValue
            onValueChange(newValue)
        },
        modifier = modifier,
        enabled = enabled,
        onValueChangeFinished = onValueChangeFinished,
        colors = colors,
        interactionSource = interactionSource,
        thumb = { ReaderSliderThumb(interactionSource, colors, enabled) },
        track = { ReaderSliderTrack(it, colors, enabled) },
    )
}

@Composable
private fun ReaderSliderThumb(
    interactionSource: MutableInteractionSource,
    colors: SliderColors,
    enabled: Boolean
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val dragging by interactionSource.collectIsDraggedAsState()
    val active = enabled && (pressed || dragging)
    val instant = LocalEInkMode.current || AnimationPolicy.animationsDisabled ||
        LocalPerformanceConfig.current.animationDurationMs == 0
    val radius = if (instant) null else animateFloatAsState(
        targetValue = if (active) 8f else 6f,
        animationSpec = tween(100),
        label = "Slider thumb"
    )
    val color = if (enabled) colors.thumbColor else colors.disabledThumbColor
    val dot = if (color.luminance() < 0.4f) Color.White else Color.Black.copy(alpha = 0.72f)
    // Only the center dot changes size. Keep the travel distance and touch area fixed.
    Canvas(Modifier.size(20.dp, 48.dp)) {
        drawCircle(color, radius = size.width / 2)
        drawCircle(dot.copy(alpha = if (enabled) dot.alpha else 0.38f), radius = (radius?.value ?: 6f).dp.toPx())
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderSliderTrack(state: SliderState, colors: SliderColors, enabled: Boolean) {
    val active = if (enabled) colors.activeTrackColor else colors.disabledActiveTrackColor
    val inactive = if (enabled) colors.inactiveTrackColor else colors.disabledInactiveTrackColor
    val activeTick = if (enabled) colors.activeTickColor else colors.disabledActiveTickColor
    val inactiveTick = if (enabled) colors.inactiveTickColor else colors.disabledInactiveTickColor
    Canvas(Modifier.fillMaxWidth().height(20.dp)) {
        // Material positions the ends of this slot at the two thumb centers.
        val rtl = layoutDirection == LayoutDirection.Rtl
        val radius = size.height / 2
        val corner = CornerRadius(radius)
        val filled = state.coercedValueAsFraction * size.width
        val start = if (rtl) size.width - filled else 0f
        drawRoundRect(inactive, Offset(-radius, 0f), Size(size.width + size.height, size.height), corner)
        drawRoundRect(active, Offset(start - radius, 0f), Size(filled + size.height, size.height), corner)

        // Dense ranges keep their snapping without drawing a solid line of overlapping marks.
        val gaps = state.steps + 1
        if (state.steps > 0 && size.width / gaps >= 8.dp.toPx()) {
            for (i in 0..gaps) {
                val distance = size.width * i / gaps
                val x = if (rtl) size.width - distance else distance
                drawCircle(if (distance <= filled) activeTick else inactiveTick, 2.dp.toPx(), Offset(x, radius))
            }
        }
    }
}
