package ireader.data

import ireader.data.repository.NoOpLeaderboardRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertTrue

class NoOpLeaderboardRepositoryTest {
    @Test
    fun `an unavailable leaderboard cannot confirm a reader has no remote history`() = runTest {
        assertTrue(NoOpLeaderboardRepository.getUserLeaderboardEntry("reader").isFailure)
    }
}
