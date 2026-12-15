package ireader.domain.models.quote

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/**
 * Tests for QuoteCardStyleColors to ensure consistent ARGB color definitions
 * across all platforms and UI components.
 */
class QuoteCardStyleColorsTest {

    @Test
    fun `getGradientColors should return sunset colors for GRADIENT_SUNSET`() {
        val (startColor, endColor) = QuoteCardStyleColors.getGradientColors(QuoteCardStyle.GRADIENT_SUNSET)
        assertEquals(0xFFFF6B6BL, startColor)
        assertEquals(0xFFFFE66DL, endColor)
    }

    @Test
    fun `getGradientColors should return ocean colors for GRADIENT_OCEAN`() {
        val (startColor, endColor) = QuoteCardStyleColors.getGradientColors(QuoteCardStyle.GRADIENT_OCEAN)
        assertEquals(0xFF4ECDC4L, startColor)
        assertEquals(0xFF556270L, endColor)
    }

    @Test
    fun `getGradientColors should return forest colors for GRADIENT_FOREST`() {
        val (startColor, endColor) = QuoteCardStyleColors.getGradientColors(QuoteCardStyle.GRADIENT_FOREST)
        assertEquals(0xFF134E5EL, startColor)
        assertEquals(0xFF71B280L, endColor)
    }

    @Test
    fun `getGradientColors should return lavender colors for GRADIENT_LAVENDER`() {
        val (startColor, endColor) = QuoteCardStyleColors.getGradientColors(QuoteCardStyle.GRADIENT_LAVENDER)
        assertEquals(0xFFDA22FFL, startColor)
        assertEquals(0xFF9733EEL, endColor)
    }

    @Test
    fun `getGradientColors should return midnight colors for GRADIENT_MIDNIGHT`() {
        val (startColor, endColor) = QuoteCardStyleColors.getGradientColors(QuoteCardStyle.GRADIENT_MIDNIGHT)
        assertEquals(0xFF232526L, startColor)
        assertEquals(0xFF414345L, endColor)
    }

    @Test
    fun `getGradientColors should return light colors for MINIMAL_LIGHT`() {
        val (startColor, endColor) = QuoteCardStyleColors.getGradientColors(QuoteCardStyle.MINIMAL_LIGHT)
        assertEquals(0xFFF5F5F5L, startColor)
        assertEquals(0xFFFFFFFFL, endColor)
    }

    @Test
    fun `getGradientColors should return dark colors for MINIMAL_DARK`() {
        val (startColor, endColor) = QuoteCardStyleColors.getGradientColors(QuoteCardStyle.MINIMAL_DARK)
        assertEquals(0xFF1A1A1AL, startColor)
        assertEquals(0xFF2D2D2DL, endColor)
    }

    @Test
    fun `getGradientColors should return paper colors for PAPER_TEXTURE`() {
        val (startColor, endColor) = QuoteCardStyleColors.getGradientColors(QuoteCardStyle.PAPER_TEXTURE)
        assertEquals(0xFFFFF8DCL, startColor)
        assertEquals(0xFFFAF0E6L, endColor)
    }

    @Test
    fun `getGradientColors should return book cover colors for BOOK_COVER`() {
        val (startColor, endColor) = QuoteCardStyleColors.getGradientColors(QuoteCardStyle.BOOK_COVER)
        assertEquals(0xFF8B4513L, startColor)
        assertEquals(0xFFD2691EL, endColor)
    }

    @Test
    fun `getTextColor should return white for dark backgrounds`() {
        val darkStyles = listOf(
            QuoteCardStyle.GRADIENT_SUNSET,
            QuoteCardStyle.GRADIENT_OCEAN,
            QuoteCardStyle.GRADIENT_FOREST,
            QuoteCardStyle.GRADIENT_LAVENDER,
            QuoteCardStyle.GRADIENT_MIDNIGHT,
            QuoteCardStyle.MINIMAL_DARK,
            QuoteCardStyle.BOOK_COVER
        )
        darkStyles.forEach { style ->
            val textColor = QuoteCardStyleColors.getTextColor(style)
            assertEquals(QuoteCardStyleColors.WHITE, textColor, "Expected white text for $style")
        }
    }

    @Test
    fun `getTextColor should return black for light backgrounds`() {
        val lightStyles = listOf(
            QuoteCardStyle.MINIMAL_LIGHT,
            QuoteCardStyle.PAPER_TEXTURE,
            QuoteCardStyle.AURORA_BOREALIS,
            QuoteCardStyle.ROSE_GOLD
        )
        lightStyles.forEach { style ->
            val textColor = QuoteCardStyleColors.getTextColor(style)
            assertEquals(QuoteCardStyleColors.BLACK, textColor, "Expected black text for $style")
        }
    }

    @Test
    fun `all QuoteCardStyle values should have gradient colors defined`() {
        QuoteCardStyle.entries.forEach { style ->
            val (startColor, endColor) = QuoteCardStyleColors.getGradientColors(style)
            assertNotNull(startColor, "Start color should not be null for $style")
            assertNotNull(endColor, "End color should not be null for $style")
        }
    }

    @Test
    fun `all QuoteCardStyle values should have text color defined`() {
        QuoteCardStyle.entries.forEach { style ->
            val textColor = QuoteCardStyleColors.getTextColor(style)
            assertNotNull(textColor, "Text color should not be null for $style")
        }
    }
}
