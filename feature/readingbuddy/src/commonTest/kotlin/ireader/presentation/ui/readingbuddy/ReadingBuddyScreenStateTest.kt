package ireader.presentation.ui.readingbuddy

import ireader.domain.models.quote.QuoteCardStyle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class ReadingBuddyScreenStateTest {

    @Test
    fun `default reading buddy state has gradient sunset style and zero progress`() {
        val state = ReadingBuddyScreenState()

        assertEquals(QuoteCardStyle.GRADIENT_SUNSET, state.selectedCardStyle)
        assertEquals(0f, state.levelProgress)
        assertFalse(state.isLoading)
        assertFalse(state.showAchievementDialog)
        assertFalse(state.isAdmin)
        assertNull(state.error)
    }
}
