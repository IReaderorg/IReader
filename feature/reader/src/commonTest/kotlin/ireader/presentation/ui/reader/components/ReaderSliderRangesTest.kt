package ireader.presentation.ui.reader.components

import kotlin.test.Test
import kotlin.test.assertEquals

class ReaderSliderRangesTest {
    @Test
    fun `reader offset accepts the default and the full speed control range`() {
        assertEquals(1f..20f, ReaderSliderRanges.autoScrollOffset)
    }
}
