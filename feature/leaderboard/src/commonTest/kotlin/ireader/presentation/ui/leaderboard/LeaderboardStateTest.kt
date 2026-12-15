package ireader.presentation.ui.leaderboard

import ireader.domain.models.entities.LeaderboardEntry
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LeaderboardStateTest {

    @Test
    fun `default state is empty and not loading`() {
        val state = LeaderboardScreenState()
        assertTrue(state.isEmpty)
        assertFalse(state.isInitialLoading)
        assertFalse(state.hasContent)
        assertFalse(state.hasUserRank)
    }

    @Test
    fun `initial loading flag is true only when loading with empty list`() {
        val loading = LeaderboardScreenState(isLoading = true)
        assertTrue(loading.isInitialLoading)
        assertFalse(loading.isEmpty)

        val entry = LeaderboardEntry(
            userId = "u1",
            username = "ReaderOne",
            totalReadingTimeMinutes = 120L,
            rank = 1,
        )
        val refreshing = LeaderboardScreenState(
            leaderboard = listOf(entry),
            userRank = entry,
            isLoading = true,
        )
        assertFalse(refreshing.isInitialLoading)
        assertTrue(refreshing.hasContent)
        assertTrue(refreshing.hasUserRank)
    }
}
