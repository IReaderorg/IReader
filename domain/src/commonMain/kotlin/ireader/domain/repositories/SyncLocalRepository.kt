package ireader.domain.repositories

import ireader.domain.models.sync.BookSyncData
import ireader.domain.models.sync.ChapterSyncData
import ireader.domain.models.sync.HistorySyncData
import ireader.domain.models.sync.SyncReadingStats
import ireader.domain.models.sync.SyncTrackItem
import kotlinx.coroutines.flow.Flow

enum class SyncChange { BOOKS, CHAPTERS, HISTORY, TRACKING }

/**
 * Domain repository interface for local database sync operations.
 */
interface SyncLocalRepository {
    fun observeSyncChanges(): Flow<SyncChange>

    /**
     * Get all books for synchronization.
     */
    suspend fun getBooks(): List<BookSyncData>

    /**
     * Get all chapters for synchronization.
     *
     * @param includeDownloadedContent Whether to serialize and include full chapter page content
     */
    suspend fun getChapters(includeDownloadedContent: Boolean = false): List<ChapterSyncData>

    /**
     * Get all history records for synchronization.
     */
    suspend fun getHistory(): List<HistorySyncData>

    /** Read the local totals, optionally merging a remote snapshot in the same transaction. */
    suspend fun mergeReadingStats(remote: SyncReadingStats?): SyncReadingStats

    /**
     * Apply synced books to local database.
     */
    suspend fun applyBooks(books: List<BookSyncData>)

    /**
     * Apply synced chapters to local database.
     */
    suspend fun applyChapters(chapters: List<ChapterSyncData>)

    /**
     * Apply synced history to local database.
     */
    suspend fun applyHistory(history: List<HistorySyncData>)

    suspend fun getTracking(): List<SyncTrackItem>

    suspend fun applyTracking(tracking: List<SyncTrackItem>)

    /**
     * Remove books from the library while preserving offline chapters and reading history.
     */
    suspend fun deleteBooksByGlobalIds(globalIds: List<String>)
}
