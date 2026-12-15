package ireader.presentation.ui.component.components

import ireader.presentation.ui.reader.components.ReaderSliderRanges
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SliderPreferenceValueTest {

    @Test
    fun `reader offset accepts the default and the full speed control range`() {
        val range = ReaderSliderRanges.autoScrollOffset
        assertEquals(1f, parseSliderPreferenceValue("1", range))
        assertEquals(20f, parseSliderPreferenceValue("20", range))
        assertEquals(20f, parseSliderPreferenceValue("500", range))
    }

    @Test
    fun `the slider label preserves exact milliseconds and fractional values`() {
        assertEquals("1234 ms", formatSliderValue(1234f, "ms"))
        assertEquals("1.25", formatSliderValue(1.25f))
        assertEquals("8", formatSliderValue(8f))
    }

    @Test
    fun `accepts a decimal comma from the keyboard but rejects mixed separators`() {
        assertEquals(1.25f, parseSliderPreferenceValue("1,25", 0f..8f))
        assertNull(parseSliderPreferenceValue("1,2.5", 0f..8f))
    }

    @Test
    fun `parses numeric input and clamps it to slider range`() {
        assertEquals(500f, parseSliderPreferenceValue("500", 0f..1000f))
        assertEquals(1000f, parseSliderPreferenceValue("1", 1000f..10000f))
        assertEquals(10000f, parseSliderPreferenceValue("20000", 1000f..10000f))
        assertEquals(1234f, parseSliderPreferenceValue("1234", 1000f..10000f))
    }

    @Test
    fun `rejects invalid or non finite numeric input`() {
        assertNull(parseSliderPreferenceValue("", 0f..100f))
        assertNull(parseSliderPreferenceValue("abc", 0f..100f))
        assertNull(parseSliderPreferenceValue("NaN", 0f..100f))
        assertNull(parseSliderPreferenceValue("Infinity", 0f..100f))
    }
}
