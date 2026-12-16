package ireader.domain.services.sync

import ireader.core.log.Log
import ireader.core.util.currentTimeMillis
import ireader.core.util.synchronized
import ireader.domain.repositories.SyncLocalRepository
import ireader.domain.repositories.SyncChange
import ireader.domain.services.download.NetworkStateProvider
import ireader.domain.models.sync.*
import ireader.domain.preferences.prefs.SyncPreferences
import ireader.domain.services.library.LibraryCommand
import ireader.domain.services.library.LibraryController
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Central engine coordinating multi-provider synchronization (Google Drive, Supabase, Local Wi-Fi).
 * Handles differential manifest generation, 3-way conflict resolution, 30-day tombstone tracking,
 * and debounced auto-sync triggers.
 */
class UnifiedSyncEngine(
    private val syncPreferences: SyncPreferences,
    private val providers: List<SyncProvider>,
    private val localRepository: SyncLocalRepository,
    private val deviceId: String = "ireader-device",
    private val libraryController: LibraryController? = null,
    private val coroutineScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    private val network: NetworkStateProvider? = null
) {


    companion object {
        private const val TAG = "UnifiedSyncEngine"
        private const val TOMBSTONE_MAX_AGE_MS = 30L * 24 * 60 * 60 * 1000 // 30 days
        private const val PROGRESS_DEBOUNCE_MS = 2000L
    }

    private val mutex = Mutex()
    @kotlin.concurrent.Volatile private var isCancelled = false
    private var progressDebounceJob: Job? = null
    private val localTombstones = mutableListOf<SyncTombstone>()

    private val _syncState = MutableStateFlow(
        UnifiedSyncState(
            provider = syncPreferences.getSelectedProviderType(),
            lastSyncTimestamp = syncPreferences.lastSyncTimestamp().get()
        )
    )
    val syncState: StateFlow<UnifiedSyncState> = _syncState.asStateFlow()

    /**
     * Get the currently active sync provider
     */
    fun getActiveProvider(): SyncProvider? {
        val selectedType = syncPreferences.getSelectedProviderType()
        if (selectedType == SyncProviderType.NONE) return null
        return providers.firstOrNull { it.type == selectedType }
    }

    /**
     * Change active sync provider
     */
    fun setProvider(providerType: SyncProviderType) {
        if (providerType != syncPreferences.getSelectedProviderType()) {
            progressDebounceJob?.cancel()
            if (_syncState.value.isSyncing) cancelSync()
        }
        syncPreferences.setSelectedProviderType(providerType)
        _syncState.update { it.copy(provider = providerType, errorMessage = null) }
        Log.info { "$TAG: Switched sync provider to $providerType" }
    }

    /**
     * Record a deletion tombstone to ensure the item is deleted across other devices.
     */
    fun recordTombstone(itemType: UniversalSyncItemType, globalId: String) {
        synchronized(localTombstones) {
            localTombstones.add(
                SyncTombstone(
                    itemType = itemType,
                    globalId = globalId,
                    deletedAt = currentTimeMillis()
                )
            )
        }
    }

    /**
     * Record reading progress with debouncing and push to active provider.
     */
    fun syncReadingProgressDebounced(bookGlobalId: String, chapterKey: String, progress: Float) {
        val activeProvider = getActiveProvider() ?: return
        if (!syncPreferences.autoSyncOnChapterFinish().get() || !syncPreferences.syncProgressEnabled().get()) return

        progressDebounceJob?.cancel()
        progressDebounceJob = coroutineScope.launch {
            delay(PROGRESS_DEBOUNCE_MS)
            if (activeProvider != getActiveProvider() || !syncPreferences.autoSyncOnChapterFinish().get() ||
                !syncPreferences.syncProgressEnabled().get() || !canUseNetwork()
            ) return@launch
            try {
                val now = currentTimeMillis()
                val progressItem = SyncProgressItem(
                    bookGlobalId = bookGlobalId,
                    chapterKey = chapterKey,
                    progress = progress,
                    lastRead = now,
                    lastModified = now
                )
                activeProvider.pushProgress(progressItem)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.warn { "$TAG: Failed to push realtime progress: ${e.message}" }
            }
        }
    }

    /**
     * Cancel an in-progress synchronization.
     */
    fun cancelSync() {
        isCancelled = true
        _syncState.update { it.copy(isSyncing = false, currentStep = "Cancelled") }
    }

    private fun canUseNetwork(wifiOnly: Boolean = false) =
        (!wifiOnly && !syncPreferences.syncOnWifiOnly().get()) || network?.isWifi == true

    private fun cloudSelected() = when (syncPreferences.getSelectedProviderType()) {
        SyncProviderType.NONE, SyncProviderType.LOCAL_WIFI -> false
        else -> true
    }

    suspend fun syncOnLaunch() {
        if (cloudSelected() && syncPreferences.autoSyncOnLaunch().get() && canUseNetwork()) syncNow()
    }

    @OptIn(FlowPreview::class)
    suspend fun syncOnChanges() {
        if (!cloudSelected() || !syncPreferences.autoSyncOnChapterFinish().get()) return
        localRepository.observeSyncChanges()
            .filter { change ->
                !syncState.value.isSyncing && when (change) {
                    SyncChange.BOOKS -> syncPreferences.syncBooksEnabled().get()
                    SyncChange.CHAPTERS -> syncPreferences.syncChaptersEnabled().get()
                    SyncChange.HISTORY -> syncPreferences.syncProgressEnabled().get()
                    SyncChange.TRACKING -> syncPreferences.syncTrackingEnabled().get()
                }
            }
            .debounce(15_000L)
            .collect {
                if (syncPreferences.autoSyncOnChapterFinish().get() && cloudSelected() && canUseNetwork()) syncNow()
            }
    }

    private suspend fun mergeTracking(remote: List<SyncTrackItem>, excludedBooks: Set<String>): List<SyncTrackItem> {
        if (!syncPreferences.syncTrackingEnabled().get()) return remote
        val merged = remote.associateByTo(linkedMapOf()) { it.bookGlobalId to it.siteId }
        val toApply = merged.toMutableMap()
        for (local in localRepository.getTracking()) {
            val key = local.bookGlobalId to local.siteId
            val previous = merged[key]
            // Do not rebind a service to a different novel on either device.
            if (previous != null && previous.mediaId != local.mediaId) {
                toApply.remove(key)
                continue
            }
            if (previous == null || local.lastRead > previous.lastRead ||
                (local.lastRead == previous.lastRead && local.endReadTime > previous.endReadTime)
            ) {
                if (local.bookGlobalId !in excludedBooks) merged[key] = local
                toApply.remove(key)
            } else if (local == previous) {
                toApply.remove(key)
            }
        }
        val updates = toApply.values.filterNot { it.bookGlobalId in excludedBooks }
        if (updates.isNotEmpty()) localRepository.applyTracking(updates)
        return merged.values.toList()
    }

    /**
     * An explicit provider runs once without changing the user's automatic sync destination.
     */
    suspend fun syncNow(
        force: Boolean = false,
        providerType: SyncProviderType? = null,
        wifiOnly: Boolean = false
    ): Result<UnifiedSyncState> = withContext(Dispatchers.Default) {
        mutex.withLock {
            val selected = getActiveProvider()
            val previousState = _syncState.value
            val provider = if (providerType == null) selected else providers.firstOrNull { it.type == providerType }
            if (provider == null) {
                val errorMsg = "No sync provider selected"
                _syncState.update { it.copy(errorMessage = errorMsg, isSyncing = false) }
                return@withContext Result.failure(IllegalStateException(errorMsg))
            }

            isCancelled = false
            _syncState.update {
                it.copy(
                    isSyncing = true,
                    progress = 0.05f,
                    currentStep = "Authenticating with ${provider.name}...",
                    errorMessage = null
                )
            }

            try {
                check(canUseNetwork(wifiOnly)) { "Connect to Wi-Fi to synchronize" }
                check(provider.type != SyncProviderType.LOCAL_WIFI) { "Open local device sync to choose a peer" }
                if (!provider.isAuthenticated()) {
                    val err = "${provider.name} is not authenticated"
                    _syncState.update { it.copy(isSyncing = false, errorMessage = err) }
                    return@withContext Result.failure(IllegalStateException(err))
                }
                val finishState = synchronize(provider, selected, wifiOnly)
                if (provider == selected && getActiveProvider() == selected) {
                    syncPreferences.lastSyncTimestamp().set(finishState.lastSyncTimestamp)
                    _syncState.value = finishState
                }
                Result.success(finishState)
            } catch (e: kotlinx.coroutines.CancellationException) {
                _syncState.update { it.copy(isSyncing = false, currentStep = "Cancelled") }
                throw e
            } catch (e: Exception) {
                Log.error { "$TAG: Sync failed: ${e.message}" }
                _syncState.update {
                    it.copy(isSyncing = false, progress = 0f, currentStep = "Failed", errorMessage = e.message)
                }
                Result.failure(e)
            } finally {
                if (provider != selected && getActiveProvider() == selected) {
                    _syncState.value = previousState
                }
            }
        }
    }

    private suspend fun synchronize(
        provider: SyncProvider,
        selected: SyncProvider?,
        wifiOnly: Boolean
    ): UnifiedSyncState {
        checkNotCancelled()
        _syncState.update { it.copy(progress = 0.2f, currentStep = "Fetching remote manifest...") }
        val remote = provider.fetchRemoteManifest().getOrThrow() ?: UnifiedSyncManifest()
        require(remote.version == 1) { "Unsupported sync manifest version" }
        checkNotCancelled()

        _syncState.update { it.copy(progress = 0.4f, currentStep = "Reading local library...") }
        return ManifestMerge(remote).run(provider, selected, wifiOnly)
    }

    private fun checkNotCancelled() {
        if (isCancelled) throw CancellationException("Sync cancelled")
    }

    /** Scope the transfer options, deletions and cached book IDs to a single manifest. */
    private inner class ManifestMerge(private val remote: UnifiedSyncManifest) {
        private val syncBooks = syncPreferences.syncBooksEnabled().get()
        private val syncChapters = syncPreferences.syncChaptersEnabled().get()
        private val syncProgress = syncPreferences.syncProgressEnabled().get()
        private val syncChapterContent = syncChapters && syncPreferences.syncChapterContentEnabled().get()
        private val now = currentTimeMillis()
        private val activeRemoteTombstones = remote.tombstones.filter { now - it.deletedAt < TOMBSTONE_MAX_AGE_MS }
        private val tombstonedBookIds = activeRemoteTombstones
            .filter { it.itemType == UniversalSyncItemType.BOOK }
            .mapTo(mutableSetOf()) { it.globalId }
        private val cachedBooks = mutableSetOf<String>()

        suspend fun run(provider: SyncProvider, selected: SyncProvider?, wifiOnly: Boolean): UnifiedSyncState {
            val localBooks = localRepository.getBooks()
            localBooks.filterNot { it.favorite }.mapTo(cachedBooks) { it.globalId }
            val localChapters = if (syncChapters || syncProgress) {
                localRepository.getChapters(includeDownloadedContent = syncChapterContent)
            } else emptyList()
            val localHistory = if (syncProgress) localRepository.getHistory() else emptyList()

            applyDeletions(localBooks)
            checkNotCancelled()
            val bookCount = mergeBooks(localBooks)
            val chapterUpdates = mergeChapters(localChapters)
            val history = mergeHistory(localChapters, localHistory)
            checkNotCancelled()

            _syncState.update { it.copy(progress = 0.9f, currentStep = "Uploading unified manifest...") }
            val books = booksForUpload()
            val chapters = chaptersForUpload(localChapters, chapterUpdates)
            val combinedTombstones = mergedTombstones()
            val localSettings = if (syncPreferences.syncReaderSettingsEnabled().get()) {
                syncPreferences.readerSettings()
            } else null
            val mergedSettings = localSettings?.let {
                syncPreferences.mergeReaderSettings(it, remote.readerSettings)
            }
            val mergedManifest = remote.copy(
                version = 1,
                deviceId = deviceId,
                timestamp = now,
                books = books,
                chapters = chapters,
                progress = history.progress,
                readingStats = if (syncProgress) {
                    localRepository.mergeReadingStats(remote.readingStats)
                } else remote.readingStats,
                readerSettings = mergedSettings ?: remote.readerSettings,
                tracking = mergeTracking(remote.tracking, cachedBooks + tombstonedBookIds),
                tombstones = combinedTombstones
            )

            if (isCancelled || getActiveProvider() != selected) throw CancellationException("Sync cancelled")
            check(canUseNetwork(wifiOnly)) { "Connect to Wi-Fi to synchronize" }
            provider.uploadManifest(mergedManifest).getOrThrow()
            if (mergedSettings != null && getActiveProvider() == selected) {
                applySettingsIfUnchanged(localSettings, mergedSettings)
            }
            synchronized(localTombstones) {
                localTombstones.removeAll { (now - it.deletedAt) >= TOMBSTONE_MAX_AGE_MS }
            }

            return UnifiedSyncState(
                provider = provider.type,
                isSyncing = false,
                progress = 1.0f,
                currentStep = "Sync Complete",
                lastSyncTimestamp = now,
                booksSyncedCount = bookCount,
                chaptersSyncedCount = chapterUpdates.size,
                progressSyncedCount = history.applied,
                errorMessage = null
            )
        }

        private fun mergedTombstones(): List<SyncTombstone> {
            val changes = synchronized(localTombstones) { localTombstones.toList() }
            return (activeRemoteTombstones + changes)
                .distinctBy { it.globalId }
                .filter { now - it.deletedAt < TOMBSTONE_MAX_AGE_MS }
        }

        private fun applySettingsIfUnchanged(before: SyncReaderSettings?, merged: SyncReaderSettings) {
            if (syncPreferences.syncReaderSettingsEnabled().get() && syncPreferences.readerSettings() == before) {
                syncPreferences.applyReaderSettings(merged)
            }
        }

        private suspend fun applyDeletions(localBooks: List<BookSyncData>) {
            _syncState.update { it.copy(progress = 0.5f, currentStep = "Processing deletions...") }
            if (syncBooks && tombstonedBookIds.isNotEmpty()) {
                val booksToDeleteLocally = localBooks.filter { it.globalId in tombstonedBookIds }
                    .map { it.globalId }
                if (booksToDeleteLocally.isNotEmpty()) {
                    localRepository.deleteBooksByGlobalIds(booksToDeleteLocally)
                    Log.info { "$TAG: Deleted ${booksToDeleteLocally.size} tombstoned books locally" }
                }
            }
        }

        private suspend fun mergeBooks(localBooks: List<BookSyncData>): Int {
            if (!syncBooks) return 0
            _syncState.update { it.copy(progress = 0.65f, currentStep = "Merging books...") }
            val byId = localBooks.associateBy { it.globalId }
            val updates = remote.books.associateBy { it.globalId }.mapNotNull { (id, remoteBook) ->
                if (!remoteBook.favorite || id in tombstonedBookIds) return@mapNotNull null
                cachedBooks.remove(id)
                val local = byId[id]
                if (local?.favorite == true && local.updatedAt >= remoteBook.lastModified) return@mapNotNull null
                BookSyncData(
                    globalId = remoteBook.globalId,
                    sourceId = remoteBook.sourceId.toString(),
                    key = remoteBook.key,
                    title = remoteBook.title,
                    author = remoteBook.author,
                    description = remoteBook.description,
                    genres = remoteBook.genres,
                    status = remoteBook.status,
                    coverUrl = remoteBook.coverUrl,
                    favorite = remoteBook.favorite,
                    updatedAt = remoteBook.lastModified,
                    addedAt = remoteBook.lastModified
                )
            }
            if (updates.isNotEmpty()) {
                localRepository.applyBooks(updates)
                libraryController?.dispatch(LibraryCommand.RefreshLibrary)
            }
            return updates.size
        }

        private suspend fun mergeChapters(local: List<ChapterSyncData>): List<ChapterSyncData> {
            if (!syncChapters) return emptyList()
            _syncState.update { it.copy(progress = 0.72f, currentStep = "Merging chapters...") }
            val byId = local.associateBy { it.bookGlobalId to it.globalId }
            val updates = remote.chapters.mapNotNull { chapter ->
                if (chapter.bookGlobalId in tombstonedBookIds) return@mapNotNull null
                val existing = byId[chapter.bookGlobalId to chapter.globalId]
                if (existing == null) {
                    if (syncChapterContent) chapter else chapter.copy(content = "")
                } else {
                    mergeChapter(existing, chapter)
                }
            }
            if (updates.isNotEmpty()) localRepository.applyChapters(updates)
            return updates
        }

        private fun mergeChapter(local: ChapterSyncData, incoming: ChapterSyncData): ChapterSyncData? {
            val newer = incoming.dateFetch > local.dateFetch
            if (!newer && !hasChapterChanges(local, incoming)) return null
            return local.copy(
                name = if (newer) incoming.name.ifBlank { local.name } else local.name,
                translator = if (newer) incoming.translator.ifBlank { local.translator } else local.translator,
                read = local.read || incoming.read,
                bookmark = if (newer) incoming.bookmark else local.bookmark || incoming.bookmark,
                lastPageRead = maxOf(local.lastPageRead, incoming.lastPageRead),
                number = if (newer) incoming.number else local.number,
                sourceOrder = if (newer) incoming.sourceOrder else local.sourceOrder,
                dateFetch = maxOf(local.dateFetch, incoming.dateFetch),
                dateUpload = maxOf(local.dateUpload, incoming.dateUpload),
                content = when {
                    !syncChapterContent -> ""
                    newer && incoming.content.isNotBlank() -> incoming.content
                    else -> local.content.ifBlank { incoming.content }
                }
            ).takeIf { it != local }
        }

        private fun hasChapterChanges(local: ChapterSyncData, incoming: ChapterSyncData): Boolean {
            val progressChanged = (!local.read && incoming.read) ||
                incoming.lastPageRead > local.lastPageRead || incoming.bookmark != local.bookmark
            val newContent = syncChapterContent && incoming.content.isNotBlank() && local.content.isBlank()
            return progressChanged || newContent
        }

        private suspend fun mergeHistory(
            localChapters: List<ChapterSyncData>,
            localHistory: List<HistorySyncData>
        ): HistoryMerge {
            if (!syncProgress) return HistoryMerge(remote.progress, 0)
            _syncState.update { it.copy(progress = 0.8f, currentStep = "Merging reading progress...") }
            val chapterBooks = localChapters.associate { it.globalId to it.bookGlobalId }
            val remoteProgress = remote.progress.map { item ->
                if (item.chapterGlobalId.isNotBlank()) item else item.copy(
                    chapterGlobalId = item.bookGlobalId.substringBefore('|') + "|" + item.chapterKey
                )
            }
            val historyToApplyLocally = mutableListOf<HistorySyncData>()
            val localHistoryMap = localHistory.associateBy {
                (it.bookGlobalId.ifEmpty { chapterBooks[it.chapterGlobalId].orEmpty() }) to it.chapterGlobalId
            }
            remoteProgress.forEach { remoteProg ->
                if (remoteProg.bookGlobalId in tombstonedBookIds) return@forEach
                val localHist = localHistoryMap[remoteProg.bookGlobalId to remoteProg.chapterGlobalId]
                val newer = localHist == null || remoteProg.lastRead > localHist.lastRead
                if (newer || remoteProg.timeRead > localHist.timeRead) {
                    val position = if (newer) {
                        remoteProg.progress.toDouble()
                    } else {
                        checkNotNull(localHist).readingProgress
                    }
                    historyToApplyLocally.add(
                        HistorySyncData(
                            chapterGlobalId = remoteProg.chapterGlobalId,
                            bookGlobalId = remoteProg.bookGlobalId,
                            lastRead = maxOf(remoteProg.lastRead, localHist?.lastRead ?: 0L),
                            readingProgress = position,
                            timeRead = maxOf(remoteProg.timeRead, localHist?.timeRead ?: 0L)
                        )
                    )
                }
            }
            if (historyToApplyLocally.isNotEmpty()) localRepository.applyHistory(historyToApplyLocally)
            val rows = localHistory.asSequence() + historyToApplyLocally.asSequence()
            return HistoryMerge(progressForUpload(remoteProgress, chapterBooks, rows), historyToApplyLocally.size)
        }

        private suspend fun booksForUpload(): List<SyncBookItem> {
            if (!syncBooks) return remote.books
            val remoteBooks = remote.books.associateBy { it.globalId }
            return localRepository.getBooks().filter { it.favorite && it.globalId !in tombstonedBookIds }.map {
                SyncBookItem(
                    globalId = it.globalId,
                    sourceId = it.sourceId.toLongOrNull() ?: 0L,
                    key = it.key,
                    title = it.title,
                    author = it.author,
                    description = it.description,
                    genres = it.genres,
                    status = it.status,
                    coverUrl = it.coverUrl ?: "",
                    favorite = it.favorite,
                    lastModified = it.updatedAt,
                    categories = remoteBooks[it.globalId]?.categories.orEmpty()
                )
            }
        }

        private fun chaptersForUpload(
            localChapters: List<ChapterSyncData>,
            chaptersToApplyLocally: List<ChapterSyncData>
        ): List<ChapterSyncData> {
            if (!syncChapters) return remote.chapters
            // Keep chapter bodies already in the cloud when this device only syncs metadata.
            val chapters = remote.chapters
                .filterNot { it.bookGlobalId in tombstonedBookIds }
                .associateByTo(linkedMapOf()) { it.bookGlobalId to it.globalId }
            for (chapter in localChapters.asSequence() + chaptersToApplyLocally.asSequence()) {
                if (chapter.bookGlobalId in tombstonedBookIds || chapter.bookGlobalId in cachedBooks) continue
                val id = chapter.bookGlobalId to chapter.globalId
                val previous = chapters[id]
                chapters[id] = if (chapter.content.isEmpty() && !previous?.content.isNullOrEmpty()) {
                    chapter.copy(content = previous.content)
                } else chapter
            }
            return chapters.values.toList()
        }

        private fun progressForUpload(
            remoteProgress: List<SyncProgressItem>,
            chapterBooks: Map<String, String>,
            rows: Sequence<HistorySyncData>
        ): List<SyncProgressItem> {
            val progress = remoteProgress.filterNot { it.bookGlobalId in tombstonedBookIds }
                .associateByTo(linkedMapOf()) { it.bookGlobalId to it.chapterGlobalId }
            for (row in rows) {
                val bookId = row.bookGlobalId.ifEmpty { chapterBooks[row.chapterGlobalId].orEmpty() }
                if (bookId.isEmpty() || bookId in tombstonedBookIds || bookId in cachedBooks) continue
                progress[bookId to row.chapterGlobalId] = SyncProgressItem(
                    bookGlobalId = bookId,
                    chapterKey = row.chapterGlobalId.substringAfter('|'),
                    chapterGlobalId = row.chapterGlobalId,
                    progress = row.readingProgress.toFloat(),
                    lastRead = row.lastRead,
                    lastModified = row.lastRead,
                    timeRead = row.timeRead
                )
            }
            return progress.values.toList()
        }
    }

    private data class HistoryMerge(val progress: List<SyncProgressItem>, val applied: Int)
}
