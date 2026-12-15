package ireader.domain.usecases.leaderboard

import ireader.domain.data.repository.LeaderboardRepository
import ireader.domain.data.repository.ReadingStatisticsRepository
import ireader.domain.data.repository.RemoteRepository
import ireader.domain.models.entities.LeaderboardEntry
import ireader.domain.models.entities.ReaderLevel
import ireader.domain.models.entities.UserLeaderboardStats
import ireader.domain.preferences.prefs.UiPreferences
import kotlinx.coroutines.flow.Flow
import ireader.domain.utils.extensions.currentTimeToLong

class LeaderboardUseCases(
    private val leaderboardRepository: LeaderboardRepository,
    private val statisticsRepository: ReadingStatisticsRepository,
    private val remoteRepository: RemoteRepository,
    private val uiPreferences: UiPreferences
) {
    
    suspend fun getLeaderboard(limit: Int = 100): Result<List<LeaderboardEntry>> {
        return leaderboardRepository.getLeaderboard(limit = limit)
    }
    
    suspend fun getUserRank(): Result<LeaderboardEntry?> {
        val user = remoteRepository.getCurrentUser().getOrNull() ?: return Result.success(null)
        return leaderboardRepository.getUserRank(user.id)
    }
    
    suspend fun syncCurrentUserStats(): Result<Unit> {
        val user = remoteRepository.getCurrentUser().getOrNull()
            ?: return Result.failure(Exception("User not logged in"))

        val remoteEntry = leaderboardRepository.getUserLeaderboardEntry(user.id)
            .getOrElse { return Result.failure(it) }
        if (remoteEntry != null) statisticsRepository.mergeLeaderboardEntry(remoteEntry)

        val stats = statisticsRepository.getStatistics()
        val readerLevel = ReaderLevel.fromMinutes(stats.totalReadingTimeMinutes)
        return leaderboardRepository.syncUserStats(
            UserLeaderboardStats(
                userId = user.id,
                username = user.username ?: user.email.substringBefore("@"),
                totalReadingTimeMinutes = stats.totalReadingTimeMinutes,
                totalChaptersRead = stats.totalChaptersRead,
                booksCompleted = stats.booksCompleted,
                readingStreak = stats.readingStreak,
                hasBadge = remoteEntry?.hasBadge == true || user.isSupporter,
                badgeType = remoteEntry?.badgeType ?: if (user.isSupporter) "supporter" else null,
                lastSyncedAt = currentTimeToLong(),
                level = readerLevel.level,
                levelTitle = readerLevel.title,
                xp = readerLevel.currentXp,
                xpToNextLevel = readerLevel.xpToNextLevel
            )
        )
    }
    
    fun observeLeaderboard(limit: Int = 100): Flow<List<LeaderboardEntry>> {
        return leaderboardRepository.observeLeaderboard(limit)
    }
    
    suspend fun getTopUsers(limit: Int = 10): Result<List<LeaderboardEntry>> {
        return leaderboardRepository.getTopUsers(limit)
    }
    
    fun isRealtimeEnabled(): Boolean {
        return uiPreferences.leaderboardRealtimeEnabled().get()
    }
    
    fun setRealtimeEnabled(enabled: Boolean) {
        uiPreferences.leaderboardRealtimeEnabled().set(enabled)
    }

    /**
     * Calculate the reader's current level from their total reading time.
     */
    fun getReaderLevel(totalMinutes: Long): ReaderLevel {
        return ReaderLevel.fromMinutes(totalMinutes)
    }
}

suspend fun ReadingStatisticsRepository.mergeLeaderboardEntry(entry: UserLeaderboardStats) {
    mergeRemoteStatistics(
        minutes = entry.totalReadingTimeMinutes,
        chapters = entry.totalChaptersRead,
        books = entry.booksCompleted,
        streak = entry.readingStreak
    )
}
