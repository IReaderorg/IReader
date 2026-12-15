package ireader.presentation.ui.component.components

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ColorPickerShadesTest {
    @Test
    fun lighteningWhiteAndDarkeningBlackProduceOnlyOneSwatchOfEachShade() {
        for (base in listOf(Color.White, Color.Black)) {
            val shades = getColorShades(base)
            assertEquals(1, shades.count { it == base })
            assertTrue(shades.size > 1)
            assertEquals(shades.distinct(), shades)
        }
    }

    @Test
    fun shadesThatRoundToTheSameColorAreCollapsedInOrder() {
        val shades = getColorShades(Color(0xFFFEFEFE))
        assertEquals(Color.White, shades.first())
        assertEquals(shades.distinct(), shades)
    }
}
