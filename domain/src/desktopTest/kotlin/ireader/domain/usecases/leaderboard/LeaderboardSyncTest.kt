package ireader.domain.usecases.leaderboard

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import ireader.domain.data.repository.LeaderboardRepository
import ireader.domain.data.repository.ReadingStatisticsRepository
import ireader.domain.data.repository.RemoteRepository
import ireader.domain.models.entities.ReaderLevel
import ireader.domain.models.entities.ReadingStatisticsType1
import ireader.domain.models.entities.UserLeaderboardStats
import ireader.domain.models.remote.User
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class LeaderboardSyncTest {
    private val leaderboard = mockk<LeaderboardRepository>()
    private val statistics = mockk<ReadingStatisticsRepository>()
    private val remote = mockk<RemoteRepository>()
    private val useCases = LeaderboardUseCases(leaderboard, statistics, remote, mockk())
    private val user = User("user", "reader@example.org", "reader", null, 1, false)

    @Test
    fun `a failed remote read never uploads a fresh device's empty totals`() = runTest {
        val failure = IllegalStateException("offline")
        coEvery { remote.getCurrentUser() } returns Result.success(user)
        coEvery { statistics.getStatistics() } returns ReadingStatisticsType1()
        coEvery { leaderboard.getUserLeaderboardEntry(user.id) } returns Result.failure(failure)
        coEvery { leaderboard.syncUserStats(any()) } returns Result.success(Unit)

        val result = useCases.syncCurrentUserStats()

        coVerify(exactly = 0) { leaderboard.syncUserStats(any()) }
        assertEquals(failure, result.exceptionOrNull())
    }

    @Test
    fun `a large remote history merges once before uploading current totals`() = runTest {
        val entry = UserLeaderboardStats(user.id, "reader", 150_000, 90_000, 24, 30, hasBadge = true)
        coEvery { remote.getCurrentUser() } returns Result.success(user)
        coEvery { leaderboard.getUserLeaderboardEntry(user.id) } returns Result.success(entry)
        var local = ReadingStatisticsType1(booksCompleted = 29)
        coEvery { statistics.getStatistics() } answers { local }
        coEvery { statistics.mergeRemoteStatistics(150_000, 90_000, 24, 30) } answers {
            local = local.copy(totalReadingTimeMinutes = 150_000, totalChaptersRead = 90_000, readingStreak = 30)
        }
        coEvery { leaderboard.syncUserStats(any()) } returns Result.success(Unit)

        useCases.syncCurrentUserStats().getOrThrow()

        coVerify(exactly = 1) { statistics.mergeRemoteStatistics(150_000, 90_000, 24, 30) }
        coVerify(exactly = 1) {
            leaderboard.syncUserStats(match {
                it.totalReadingTimeMinutes == 150_000L && it.totalChaptersRead == 90_000 &&
                    it.readingStreak == 30 && it.booksCompleted == 29 && it.hasBadge &&
                    it.level == ReaderLevel.fromMinutes(150_000).level
            })
        }
    }
}
