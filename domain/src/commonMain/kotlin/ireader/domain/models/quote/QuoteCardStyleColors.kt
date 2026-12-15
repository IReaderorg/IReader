package ireader.domain.models.quote

/**
 * Centralized ARGB color definitions (0xAARRGGBB) for quote card styles.
 * Single source of truth in pure Kotlin (no Compose UI dependency in domain/data).
 */
object QuoteCardStyleColors {

    const val BLACK: Long = 0xFF000000L
    const val WHITE: Long = 0xFFFFFFFFL

    /**
     * Get gradient ARGB colors for a quote card style.
     * Returns a pair of (startColorArgb, endColorArgb) for vertical gradients.
     */
    fun getGradientColors(style: QuoteCardStyle): Pair<Long, Long> {
        return when (style) {
            QuoteCardStyle.GRADIENT_SUNSET -> Pair(0xFFFF6B6BL, 0xFFFFE66DL)
            QuoteCardStyle.GRADIENT_OCEAN -> Pair(0xFF4ECDC4L, 0xFF556270L)
            QuoteCardStyle.GRADIENT_FOREST -> Pair(0xFF134E5EL, 0xFF71B280L)
            QuoteCardStyle.GRADIENT_LAVENDER -> Pair(0xFFDA22FFL, 0xFF9733EEL)
            QuoteCardStyle.GRADIENT_MIDNIGHT -> Pair(0xFF232526L, 0xFF414345L)
            QuoteCardStyle.MINIMAL_LIGHT -> Pair(0xFFF5F5F5L, 0xFFFFFFFFL)
            QuoteCardStyle.MINIMAL_DARK -> Pair(0xFF1A1A1AL, 0xFF2D2D2DL)
            QuoteCardStyle.PAPER_TEXTURE -> Pair(0xFFFFF8DCL, 0xFFFAF0E6L)
            QuoteCardStyle.BOOK_COVER -> Pair(0xFF8B4513L, 0xFFD2691EL)
            QuoteCardStyle.AURORA_BOREALIS -> Pair(0xFF00C9FFL, 0xFF92FE9DL)
            QuoteCardStyle.CYBERPUNK -> Pair(0xFFFF007FL, 0xFF00F0FFL)
            QuoteCardStyle.ROSE_GOLD -> Pair(0xFFF4C4F3L, 0xFFFC67FAL)
            QuoteCardStyle.COSMIC_PURPLE -> Pair(0xFF4A00E0L, 0xFF8E2DE2L)
        }
    }

    /**
     * Get text ARGB color for a quote card style.
     * Returns white for dark backgrounds, black for light backgrounds.
     */
    fun getTextColor(style: QuoteCardStyle): Long {
        return when (style) {
            QuoteCardStyle.MINIMAL_LIGHT,
            QuoteCardStyle.PAPER_TEXTURE,
            QuoteCardStyle.AURORA_BOREALIS,
            QuoteCardStyle.ROSE_GOLD -> BLACK
            else -> WHITE
        }
    }
}
