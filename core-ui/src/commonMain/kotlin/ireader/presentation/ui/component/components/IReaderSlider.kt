package ireader.presentation.ui.component.components

import androidx.annotation.IntRange
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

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
    )
}
