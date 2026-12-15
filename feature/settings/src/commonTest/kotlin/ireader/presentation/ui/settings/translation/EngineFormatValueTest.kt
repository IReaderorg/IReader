package ireader.presentation.ui.settings.translation

import kotlin.test.Test
import kotlin.test.assertEquals

class EngineFormatValueTest {

    @Test
    fun `formatValue formats decimal percentage and integer patterns accurately`() {
        assertEquals("0.70", formatValue("%.2f", 0.7f))
        assertEquals("1.5", formatValue("%.1f", 1.5f))
        assertEquals("75%", formatValue("%d%%", 75.4f))
        assertEquals("42", formatValue("%d", 42.2f))
    }

    @Test
    fun `pow computes non-negative integer powers accurately`() {
        assertEquals(1.0, pow(10.0, 0))
        assertEquals(100.0, pow(10.0, 2))
        assertEquals(8.0, pow(2.0, 3))
    }
}
