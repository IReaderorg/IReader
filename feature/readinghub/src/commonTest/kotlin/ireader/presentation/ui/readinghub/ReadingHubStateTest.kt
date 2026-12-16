package ireader.presentation.ui.readinghub

import ireader.domain.models.quote.QuoteCardStyle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReadingHubStateTest {

    @Test
    fun `default reading hub state loads all achievements catalog and clean flags`() {
        val state = ReadingHubState()

        assertTrue(state.allAchievements.isNotEmpty())
        assertTrue(state.unlockedAchievements.isEmpty())
        assertEquals(QuoteCardStyle.GRADIENT_SUNSET, state.selectedCardStyle)
        assertFalse(state.showMilestoneCelebration)
        assertFalse(state.showResetConfirmDialog)
        assertNull(state.currentMilestone)
        assertNull(state.error)
    }
}
