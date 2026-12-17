package ireader.domain.models.reading

import kotlin.math.roundToInt

/** Spacing for a fresh reader and any field still following the selected text size. */
object ReaderTextDefaults {
    const val FONT_NAME = "Lora"
    const val FONT_SIZE = 20
    const val PARAGRAPH_INDENT = 0
    const val TEXT_WEIGHT = 400
    const val LETTER_SPACING = 0

    fun lineHeight(size: Int) = (size * 1.55f).roundToInt()
    fun sideMargin(size: Int) = size.coerceIn(12, 32)
    fun verticalMargin(size: Int) = (size * 0.8f).roundToInt().coerceIn(8, 24)
    fun paragraphDistance(size: Int) = (size / 2).coerceIn(4, 24)
}
