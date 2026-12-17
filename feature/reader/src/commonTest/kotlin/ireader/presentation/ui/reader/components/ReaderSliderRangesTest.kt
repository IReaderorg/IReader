package ireader.presentation.ui.reader.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReaderSliderRangesTest {
    @Test
    fun `reader offset accepts the default and the full speed control range`() {
        assertEquals(1f..20f, ReaderSliderRanges.autoScrollOffset)
    }

    @Test
    fun automaticSpacingFitsBothSettingsSlidersEvenAtLargeTypeSizes() {
        assertTrue(12f in ReaderSliderRanges.lineHeight)
        assertTrue(279f in ReaderSliderRanges.lineHeight)
        assertTrue(24f in ReaderSliderRanges.paragraphDistance)
    }
}
