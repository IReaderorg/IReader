package ireader.data.sync

import app.cash.sqldelight.coroutines.asFlow
import data.Reading_statistics
import ireader.domain.repositories.SyncChange
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.merge

import ireader.core.log.Log
import ireader.core.source.model.Page
import ireader.core.source.model.decode
import ireader.core.source.model.encode
import ireader.data.core.DatabaseHandler
import ireader.data.sync.datasource.SyncLocalDataSource
import ireader.data.sync.datasource.SyncLogEntity
import ireader.data.sync.datasource.SyncMetadataEntity
import ireader.domain.models.sync.BookSyncData
import ireader.domain.models.sync.ChapterSyncData
import ireader.domain.models.sync.HistorySyncData
import ireader.domain.models.sync.SyncReadingStats
import ireader.domain.models.sync.SyncTrackItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.map

/**
 * SQLDelight implementation of SyncLocalDataSource.
 * 
 * This class provides access to sync-related database operations using SQLDelight queries.
 * It wraps the DatabaseHandler to execute queries and map results to entity objects.
 * 
 * @param handler DatabaseHandler for executing queries
 */
class SyncLocalDataSourceImpl(
    private val handler: DatabaseHandler
) : SyncLocalDataSource {

    // Only the single statistics row needs to be read. Other lists use invalidations.
    override fun observeSyncChanges(): Flow<SyncChange> = flow {
        val changes = handler.await {
            merge(
                bookQueries.findInLibraryBooks().asFlow().drop(1).map { SyncChange.BOOKS },
                chapterQueries.findAllLight().asFlow().drop(1).map { SyncChange.CHAPTERS },
                historyQueries.findHistories().asFlow().drop(1).map { SyncChange.HISTORY },
                handler.subscribeToOneOrNull { readingStatisticsQueries.getStatistics() }
                    .map { it?.toSyncReadingStats() }
                    .distinctUntilChanged()
                    .drop(1)
                    .map { SyncChange.HISTORY },
                trackQueries.getAllTracks().asFlow().drop(1).map { SyncChange.TRACKING }
            )
        }
        emitAll(changes)
    }

    // ========== Sync Metadata Operations ==========

    override suspend fun getSyncMetadata(deviceId: String): SyncMetadataEntity? {
        return handler.await {
            sync_metadataQueries.getSyncMetadata(deviceId).executeAsOneOrNull()?.let {
                SyncMetadataEntity(
                    deviceId = it.device_id,
                    deviceName = it.device_name,
                    deviceType = it.device_type,
                    lastSyncTime = it.last_sync_time,
                    createdAt = it.created_at,
                    updatedAt = it.updated_at
                )
            }
        }
    }

    override suspend fun upsertSyncMetadata(metadata: SyncMetadataEntity) {
        handler.await {
            sync_metadataQueries.upsertSyncMetadata(
                device_id = metadata.deviceId,
                device_name = metadata.deviceName,
                device_type = metadata.deviceType,
                last_sync_time = metadata.lastSyncTime,
                created_at = metadata.createdAt,
                updated_at = metadata.updatedAt
            )
        }
    }

    override suspend fun deleteSyncMetadata(deviceId: String) {
        handler.await {
            sync_metadataQueries.deleteSyncMetadata(deviceId)
        }
    }

    // ========== Sync Log Operations ==========

    override suspend fun insertSyncLog(log: SyncLogEntity) {
        handler.await {
            sync_logQueries.insertSyncLog(
                sync_id = log.syncId,
                device_id = log.deviceId,
                status = log.status,
                items_synced = log.itemsSynced.toLong(),
                duration = log.duration,
                error_message = log.errorMessage,
                timestamp = log.timestamp
            )
        }
    }

    override suspend fun getSyncLogById(id: Long): SyncLogEntity? {
        return handler.await {
            sync_logQueries.getSyncLogById(id).executeAsOneOrNull()?.let {
                SyncLogEntity(
                    id = it.id,
                    syncId = it.sync_id,
                    deviceId = it.device_id,
                    status = it.status,
                    itemsSynced = it.items_synced.toInt(),
                    duration = it.duration,
                    errorMessage = it.error_message,
                    timestamp = it.timestamp
                )
            }
        }
    }

    override fun getSyncLogsByDevice(deviceId: String): Flow<List<SyncLogEntity>> {
        return handler.subscribeToList {
            sync_logQueries.getSyncLogsByDevice(deviceId)
        }.map { list ->
            list.map {
                SyncLogEntity(
                    id = it.id,
                    syncId = it.sync_id,
                    deviceId = it.device_id,
                    status = it.status,
                    itemsSynced = it.items_synced.toInt(),
                    duration = it.duration,
                    errorMessage = it.error_message,
                    timestamp = it.timestamp
                )
            }
        }.conflate() // Drop intermediate values if collector is slow (Task 10.1.3)
    }

    // ========== Sync Data Operations ==========

    override suspend fun getBooks(): List<BookSyncData> {
        return handler.await {
            // Get ALL books (not just favorites)
            bookQueries.findAllBooks().executeAsList().map { book ->
                val globalId = "${book.source}|${book.url}"
                BookSyncData(
                    globalId = globalId,
                    title = book.title,
                    author = book.author ?: "",
                    coverUrl = book.thumbnail_url,
                    sourceId = book.source.toString(),
                    key = book.url,
                    favorite = book.favorite,
                    addedAt = book.date_added,
                    updatedAt = book.last_update ?: book.date_added,
                    description = book.description ?: "",
                    genres = book.genre ?: emptyList(),
                    status = book.status
                )
            }
        }
    }

    override suspend fun getChapters(includeDownloadedContent: Boolean): List<ChapterSyncData> {
        return handler.await {
            val books = bookQueries.findAllBooks().executeAsList().associateBy { it._id }
            chapterQueries.findAllLight().executeAsList().mapNotNull { chapter ->
                val book = books[chapter.book_id] ?: return@mapNotNull null
                val bookGlobalId = "${book.source}|${book.url}"
                val chapterGlobalId = "${book.source}|${chapter.url}"
                if (bookGlobalId.isBlank() || chapterGlobalId.isBlank() || chapter.url.isBlank()) return@mapNotNull null
                
                // Encode content to JSON string using extension function only when requested
                val contentJson = if (includeDownloadedContent && chapter.is_downloaded != 0L) {
                    chapterQueries.getChapterById(chapter._id).executeAsOne().content.encode()
                } else {
                    ""
                }
                
                ChapterSyncData(
                    globalId = chapterGlobalId,
                    bookGlobalId = bookGlobalId,
                    key = chapter.url,
                    name = chapter.name.ifBlank { "Chapter ${chapter.chapter_number}" },
                    read = chapter.read,
                    bookmark = chapter.bookmark,
                    lastPageRead = chapter.last_page_read,
                    sourceOrder = chapter.source_order,
                    number = chapter.chapter_number,
                    dateUpload = chapter.date_upload,
                    dateFetch = chapter.date_fetch,
                    translator = chapter.scanlator ?: "",
                    content = contentJson
                )
            }
        }
    }

    override suspend fun getHistory(): List<HistorySyncData> {
        return handler.await {
            val books = bookQueries.findAllBooks().executeAsList().associateBy { it._id }
            historyQueries.getProgressWithChapters().executeAsList().mapNotNull { row ->
                // Get chapter to construct global ID
                val chapter = chapterQueries.getChapterById(row.chapter_id).executeAsOneOrNull()
                val book = books[row.book_id]
                
                if (chapter != null && book != null) {
                    val chapterGlobalId = "${book.source}|${chapter.url}"
                    HistorySyncData(
                        chapterGlobalId = chapterGlobalId,
                        bookGlobalId = "${book.source}|${book.url}",
                        lastRead = row.last_read ?: 0L,
                        timeRead = row.time_read,
                        readingProgress = row.progress ?: 0.0
                    )
                } else {
                    null // Skip if chapter or book not found
                }
            }
        }
    }
    
    override suspend fun mergeReadingStats(remote: SyncReadingStats?): SyncReadingStats =
        handler.await(inTransaction = true) {
            readingStatisticsQueries.initializeIfNeeded()
            if (remote != null) {
                readingStatisticsQueries.mergeRemoteStatistics(
                    remote.minutes, remote.chapters.toLong(), remote.booksCompleted.toLong(),
                    lastReadDate = remote.lastReadDate,
                    streak = remote.streak.toLong(),
                    longestStreak = remote.longestStreak.toLong()
                )
            }
            readingStatisticsQueries.getStatistics().executeAsOne().toSyncReadingStats()
        }

    private fun Reading_statistics.toSyncReadingStats() = SyncReadingStats(
        minutes = total_reading_time_minutes,
        chapters = total_chapters_read.toInt(),
        booksCompleted = books_completed.toInt(),
        streak = reading_streak.toInt(),
        longestStreak = longest_streak.toInt(),
        lastReadDate = last_read_date ?: 0L
    )

    override suspend fun applyBooks(books: List<BookSyncData>) {
        handler.await(inTransaction = true) {
            Log.debug { "[SyncLocalDataSource] applyBooks: Received ${books.size} books to apply" }
            books.forEachIndexed { index, book ->
                try {
                    Log.debug { "[SyncLocalDataSource] Processing book ${index + 1}/${books.size}: ${book.title} (${book.globalId})" }
                    
                    // Find book by sourceId + key (global ID)
                    val sourceId = book.sourceId.toLong()
                    Log.debug { "[SyncLocalDataSource]   Looking for existing book: sourceId=$sourceId, key=${book.key}" }
                    
                    val existingBook = bookQueries.findBookBySourceAndUrl(
                        source = sourceId,
                        url = book.key
                    ).executeAsOneOrNull()
                    
                    if (existingBook == null) {
                        // Book doesn't exist - insert it
                        Log.info { "[SyncLocalDataSource] Inserting new book: ${book.title} (${book.globalId})" }
                        Log.debug { "[SyncLocalDataSource]   sourceId=$sourceId, key=${book.key}, favorite=${book.favorite}" }
                        
                        // Use insertForSync which doesn't include _id parameter
                        // This allows SQLite to auto-generate the ID properly
                        // INSERT OR IGNORE means if (url, source) already exists, it does nothing
                        bookQueries.insertForSync(
                            source = sourceId,
                            url = book.key,
                            artist = null,
                            author = book.author.ifEmpty { null },
                            description = book.description.ifEmpty { null },
                            genre = book.genres,
                            title = book.title,
                            status = book.status,
                            thumbnailUrl = book.coverUrl ?: "",
                            customCover = "",
                            favorite = book.favorite,
                            lastUpdate = book.updatedAt,
                            nextUpdate = 0L,
                            initialized = true,
                            viewerFlags = 0L,
                            chapterFlags = 0L,
                            coverLastModified = 0L,
                            dateAdded = book.addedAt,
                            isPinned = false,
                            pinnedOrder = 0L,
                            isArchived = false
                        )
                        
                        // Verify insertion - book might already exist due to race condition
                        val inserted = bookQueries.findBookBySourceAndUrl(sourceId, book.key).executeAsOneOrNull()
                        if (inserted != null) {
                            Log.info { "[SyncLocalDataSource] ✓ Book inserted/found successfully with ID: ${inserted._id}" }
                        } else {
                            error("Could not restore a synced book")
                        }
                    } else {
                        // Book exists - update only if remote is newer
                        val remoteUpdatedAt = book.updatedAt
                        val localUpdatedAt = existingBook.last_update ?: existingBook.date_added
                        
                        Log.debug { "[SyncLocalDataSource]   Book exists with ID: ${existingBook._id}" }
                        Log.debug { "[SyncLocalDataSource]   Remote updatedAt: $remoteUpdatedAt, Local updatedAt: $localUpdatedAt" }
                        
                        if (remoteUpdatedAt > localUpdatedAt || (book.favorite && !existingBook.favorite)) {
                            val newer = remoteUpdatedAt > localUpdatedAt
                            Log.debug { "[SyncLocalDataSource] Updating book: ${book.title} (${book.globalId}) - remote is newer" }
                            bookQueries.update(
                                id = existingBook._id,
                                source = sourceId,
                                url = book.key,
                                author = book.author.takeIf { newer && it.isNotBlank() },
                                description = book.description.takeIf { newer && it.isNotBlank() },
                                genre = null, // Keep existing genre
                                title = book.title.takeIf { newer },
                                status = book.status.takeIf { newer },
                                thumbnailUrl = book.coverUrl?.takeIf { newer && it.isNotBlank() },
                                customCover = null,
                                favorite = existingBook.favorite || book.favorite,
                                lastUpdate = maxOf(localUpdatedAt, remoteUpdatedAt),
                                initialized = true,
                                viewer = null,
                                chapterFlags = null,
                                coverLastModified = null,
                                dateAdded = null,
                                isPinned = null,
                                pinnedOrder = null,
                                isArchived = null
                            )
                            Log.info { "[SyncLocalDataSource] ✓ Book updated successfully" }
                        } else {
                            Log.debug { "[SyncLocalDataSource] Skipping book: ${book.title} (${book.globalId}) - local is newer or same" }
                        }
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.error(e, "[SyncLocalDataSource] ERROR processing book: ${book.title} (${book.globalId}): ${e.message}")
                    throw e
                }
            }
            Log.info { "[SyncLocalDataSource] ✓ Finished applying ${books.size} books" }
        }
    }
    
    override suspend fun applyChapters(chapters: List<ChapterSyncData>) {
        handler.await(inTransaction = true) {
            Log.debug { "[SyncLocalDataSource] applyChapters: Received ${chapters.size} chapters to apply" }
            
            var successCount = 0
            var skippedCount = 0
            val missingBooks = mutableMapOf<String, MutableList<String>>() // bookGlobalId -> list of chapter names
            
            chapters.forEach { chapter ->
                // Extract sourceId from bookGlobalId
                val sourceId = chapter.bookGlobalId.substringBefore("|").toLong()
                val bookKey = chapter.bookGlobalId.substringAfter("|")
                
                // Find the local book by sourceId + key
                val book = bookQueries.findBookBySourceAndUrl(
                    source = sourceId,
                    url = bookKey
                ).executeAsOneOrNull()
                
                if (book == null) {
                    // Track missing book and its chapters
                    missingBooks.getOrPut(chapter.bookGlobalId) { mutableListOf() }.add(chapter.name)
                    return@forEach
                }
                
                // Find existing chapter by bookId + key
                val existingChapter = chapterQueries.findChapterByBookAndUrl(
                    bookId = book._id,
                    url = chapter.key
                ).executeAsOneOrNull()
                
                // Use upsertForSync to handle both insert and update cases
                val shouldUpdate = existingChapter == null ||
                    (existingChapter.content.isEmpty() && chapter.content.isNotBlank()) ||
                    chapter.dateFetch > existingChapter.date_fetch ||
                    chapter.read != existingChapter.read ||
                    chapter.bookmark != existingChapter.bookmark ||
                    chapter.lastPageRead != existingChapter.last_page_read
                
                if (shouldUpdate) {
                    try {
                        // Decode content from JSON string to List<Page> using extension function
                        val contentPages: List<Page> = try {
                            chapter.content.decode()
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            emptyList() // Empty content if decoding fails
                        }

                        val mergedRead = if (existingChapter != null) (existingChapter.read || chapter.read) else chapter.read
                        val mergedLastPageRead = if (existingChapter != null) maxOf(existingChapter.last_page_read, chapter.lastPageRead) else chapter.lastPageRead
                        val mergedBookmark = if (existingChapter != null) {
                            if (chapter.dateFetch > existingChapter.date_fetch) chapter.bookmark else (existingChapter.bookmark || chapter.bookmark)
                        } else chapter.bookmark
                        
                        chapterQueries.upsertForSync(
                            bookId = book._id,
                            key = chapter.key,
                            name = chapter.name,
                            translator = chapter.translator.ifEmpty { null },
                            read = mergedRead,
                            bookmark = mergedBookmark,
                            last_page_read = mergedLastPageRead,
                            chapter_number = chapter.number,
                            source_order = chapter.sourceOrder,
                            date_fetch = if (existingChapter != null) maxOf(existingChapter.date_fetch, chapter.dateFetch) else chapter.dateFetch,
                            date_upload = chapter.dateUpload,
                            content = contentPages,
                            type = existingChapter?.type ?: 0L
                        )
                        successCount++
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.error(e, "[SyncLocalDataSource] ERROR inserting/updating chapter: ${chapter.name}")
                        throw e
                    }
                } else {
                    skippedCount++
                }
            }
            
            // Log summary instead of individual warnings
            if (missingBooks.isNotEmpty()) {
                val totalMissingChapters = missingBooks.values.sumOf { it.size }
                Log.warn { "[SyncLocalDataSource] WARNING: ${missingBooks.size} book(s) not found for $totalMissingChapters chapter(s)" }
                
                // Log details for each missing book (consolidated)
                missingBooks.forEach { (bookGlobalId, chapterNames) ->
                    Log.warn { "[SyncLocalDataSource]   Book not found: $bookGlobalId (${chapterNames.size} chapters skipped)" }
                    // Only log first few chapter names to avoid spam
                    if (chapterNames.size <= 3) {
                        chapterNames.forEach { name ->
                            Log.debug { "[SyncLocalDataSource]     - $name" }
                        }
                    } else {
                        Log.debug { "[SyncLocalDataSource]     - ${chapterNames[0]}" }
                        Log.debug { "[SyncLocalDataSource]     - ${chapterNames[1]}" }
                        Log.debug { "[SyncLocalDataSource]     - ... and ${chapterNames.size - 2} more" }
                    }
                }
            }
            
            Log.info { "[SyncLocalDataSource] ✓ Chapters applied: $successCount inserted/updated, $skippedCount skipped, ${missingBooks.values.sumOf { it.size }} failed (missing books)" }
        }
    }
    
    override suspend fun applyHistory(history: List<HistorySyncData>) {
        handler.await(inTransaction = true) {
            history.forEach { row ->
                val source = row.chapterGlobalId.substringBefore('|').toLong()
                val key = row.chapterGlobalId.substringAfter('|')
                val chapter = if (row.bookGlobalId.isNotBlank()) {
                    require(row.bookGlobalId.substringBefore('|').toLong() == source)
                    val book = bookQueries.findBookBySourceAndUrl(source, row.bookGlobalId.substringAfter('|'))
                        .executeAsOneOrNull() ?: return@forEach
                    chapterQueries.findChapterByBookAndUrl(book._id, key).executeAsOneOrNull()
                } else {
                    // Legacy history omits the parent. Never guess between duplicate chapter URLs.
                    chapterQueries.findChapterByUrl(key).executeAsList().singleOrNull {
                        bookQueries.findBookById(it.book_id).executeAsOneOrNull()?.source == source
                    }
                } ?: return@forEach
                val old = historyQueries.findHistoryByChapterId(chapter._id).executeAsOneOrNull()
                val newer = old == null || row.lastRead > (old.last_read ?: 0L)
                if (newer || row.timeRead > old.time_read) {
                    historyQueries.upsert(
                        chapterId = chapter._id,
                        readAt = maxOf(row.lastRead, old?.last_read ?: 0L),
                        time_read = maxOf(row.timeRead, old?.time_read ?: 0L),
                        reading_progress = if (newer) row.readingProgress else old.progress ?: 0.0
                    )
                }
            }
        }
    }

    override suspend fun getTracking(): List<SyncTrackItem> = handler.await {
        val books = bookQueries.findInLibraryBooks().executeAsList().associateBy { it._id }
        trackQueries.getAllTracks().executeAsList().mapNotNull { track ->
            val book = books[track.manga_id] ?: return@mapNotNull null
            SyncTrackItem(
                bookGlobalId = "${book.source}|${book.url}",
                siteId = track.site_id, mediaId = track.media_id, title = track.title,
                lastRead = track.last_read, totalChapters = track.total_chapters, score = track.score,
                status = track.status, startReadTime = track.start_read_time, endReadTime = track.end_read_time
            )
        }
    }

    override suspend fun applyTracking(tracking: List<SyncTrackItem>) {
        handler.await(inTransaction = true) {
            tracking.forEach { track ->
                val source = track.bookGlobalId.substringBefore('|').toLong()
                val book = bookQueries.findBookBySourceAndUrl(source, track.bookGlobalId.substringAfter('|'))
                    .executeAsOneOrNull() ?: return@forEach
                if (!book.favorite || track.status !in 1..6 || track.lastRead < 0f) return@forEach
                val old = trackQueries.getTrack(book._id, track.siteId).executeAsOneOrNull()
                if (old == null) {
                    // Account-specific entry IDs and URLs never cross device boundaries.
                    trackQueries.upsertTrack(
                        mangaId = book._id, siteId = track.siteId, entryId = 0,
                        mediaId = track.mediaId, mediaUrl = "", title = track.title,
                        lastRead = track.lastRead, totalChapters = track.totalChapters, score = track.score,
                        status = track.status, startReadTime = track.startReadTime, endReadTime = track.endReadTime
                    )
                } else if (old.media_id == track.mediaId && old.last_read <= track.lastRead) {
                    trackQueries.updateTrack(
                        id = old.id, entryId = old.entry_id, mediaId = old.media_id, mediaUrl = old.media_url,
                        title = track.title, lastRead = track.lastRead, totalChapters = track.totalChapters,
                        score = track.score, status = track.status,
                        startReadTime = track.startReadTime, endReadTime = track.endReadTime
                    )
                }
            }
        }
    }

    override suspend fun deleteBooksByGlobalIds(globalIds: List<String>) {
        if (globalIds.isEmpty()) return
        handler.await(inTransaction = true) {
            globalIds.forEach { globalId ->
                val sourceId = globalId.substringBefore('|').toLongOrNull() ?: return@forEach
                val book = bookQueries.findBookBySourceAndUrl(sourceId, globalId.substringAfter('|'))
                    .executeAsOneOrNull() ?: return@forEach
                if (!book.favorite) return@forEach
                // A cloud library removal is not a request to erase this device's offline data.
                bookQueries.update(
                    id = book._id, favorite = false, source = null, url = null, author = null,
                    description = null, genre = null, title = null, status = null, thumbnailUrl = null,
                    customCover = null, lastUpdate = null, initialized = null, viewer = null,
                    chapterFlags = null, coverLastModified = null, dateAdded = null, isPinned = null,
                    pinnedOrder = null, isArchived = null
                )
            }
        }
    }
}
