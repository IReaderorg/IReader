package ireader.desktop.ui

import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.component.components.IReaderSlider
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ReaderSliderComposeTest {
    @Test
    fun trackIsContinuousWithACenteredThumbAndMirrorsWithTheLayout() = runComposeUiTest {
        val direction = mutableStateOf(LayoutDirection.Ltr)
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction.value) {
                    IReaderSlider(
                        value = 0.25f,
                        onValueChange = {},
                        modifier = Modifier.width(220.dp).testTag("control"),
                        colors = SliderDefaults.colors(
                            activeTrackColor = Color.Blue,
                            inactiveTrackColor = Color.Red,
                            thumbColor = Color.Blue
                        )
                    )
                }
            }
        }
        val slider = onNodeWithTag("control").assertHeightIsAtLeast(48.dp)
        val left = slider.captureToImage().toPixelMap()
        val y = left.height / 2
        val inset = (left.width - 220) / 2
        assertEquals(Color.Blue, left[30, y - 8])
        assertEquals(Color.Red, left[174, y])
        assertTrue(left[inset + 60, y].green > 0.8f)
        direction.value = LayoutDirection.Rtl
        val right = slider.captureToImage().toPixelMap()
        assertEquals(Color.Blue, right[190, y - 8])
        assertEquals(Color.Red, right[46, y])
        assertTrue(right[inset + 160, y].green > 0.8f)
    }

    @Test
    fun accessibilityChangesSnapAndFinishOnceAndExternalUpdatesStillWin() = runComposeUiTest {
        val value = mutableFloatStateOf(1f)
        var finishes = 0
        setContent {
            MaterialTheme {
                IReaderSlider(
                    value = value.floatValue,
                    onValueChange = { value.floatValue = it },
                    modifier = Modifier.testTag("control"),
                    valueRange = 0f..4f,
                    steps = 3,
                    onValueChangeFinished = { finishes++ }
                )
            }
        }
        val slider = onNodeWithTag("control")
        slider.assertRangeInfoEquals(ProgressBarRangeInfo(1f, 0f..4f, 3))
        slider.performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(2.8f)) }
        slider.assertRangeInfoEquals(ProgressBarRangeInfo(3f, 0f..4f, 3))
        assertEquals(3f, value.floatValue)
        assertEquals(1, finishes)
        value.floatValue = 12f
        slider.assertRangeInfoEquals(ProgressBarRangeInfo(4f, 0f..4f, 3))
    }

    @Test
    fun denseRangesKeepKeyboardStepsWithoutOverlappingTicks() = runComposeUiTest {
        val value = mutableFloatStateOf(50f)
        setContent {
            MaterialTheme {
                IReaderSlider(
                    value = value.floatValue,
                    onValueChange = { value.floatValue = it },
                    valueRange = 0f..100f,
                    steps = 99,
                    modifier = Modifier.width(220.dp).testTag("control"),
                    colors = SliderDefaults.colors(
                        activeTickColor = Color.Red,
                        activeTrackColor = Color.Blue
                    )
                )
            }
        }

        val slider = onNodeWithTag("control")
        val pixels = slider.captureToImage().toPixelMap()
        assertEquals(Color.Blue, pixels[pixels.width / 2 - 50, pixels.height / 2])
        slider.performSemanticsAction(SemanticsActions.RequestFocus)
        slider.performKeyInput { pressKey(Key.DirectionRight) }
        assertEquals(51f, value.floatValue, 0.0001f)
        slider.performKeyInput { pressKey(Key.DirectionLeft) }
        assertEquals(50f, value.floatValue, 0.0001f)
    }

    @Test
    fun rtlTapReachesTheLogicalStartAndDisabledSliderIgnoresTouches() = runComposeUiTest {
        val value = mutableFloatStateOf(0.5f)
        val enabled = mutableStateOf(true)
        var finishes = 0
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    IReaderSlider(
                        value = value.floatValue,
                        onValueChange = { value.floatValue = it },
                        modifier = Modifier.width(220.dp).testTag("control"),
                        enabled = enabled.value,
                        onValueChangeFinished = { finishes++ }
                    )
                }
            }
        }
        val slider = onNodeWithTag("control")
        slider.performTouchInput { click(Offset(centerX + 104f, centerY)) }
        assertEquals(0f, value.floatValue)
        assertEquals(1, finishes)
        enabled.value = false
        slider.assertIsNotEnabled().performTouchInput { click(Offset(centerX - 104f, centerY)) }
        assertEquals(0f, value.floatValue)
        assertEquals(1, finishes)
    }
}
