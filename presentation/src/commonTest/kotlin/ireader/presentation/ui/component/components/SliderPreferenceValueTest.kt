package ireader.presentation.ui.component.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SliderPreferenceValueTest {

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
