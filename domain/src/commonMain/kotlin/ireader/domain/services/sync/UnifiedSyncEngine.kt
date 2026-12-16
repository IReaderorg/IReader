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

                if (isCancelled) throw CancellationException("Sync cancelled")

                _syncState.update { it.copy(progress = 0.2f, currentStep = "Fetching remote manifest...") }

                // 1. Fetch remote manifest
                val remoteManifest = provider.fetchRemoteManifest().getOrThrow()
                require(remoteManifest == null || remoteManifest.version == 1) { "Unsupported sync manifest version" }

                if (isCancelled) throw CancellationException("Sync cancelled")

                _syncState.update { it.copy(progress = 0.4f, currentStep = "Reading local library...") }

                // 2. Read local data
                val syncBooks = syncPreferences.syncBooksEnabled().get()
                val syncChapters = syncPreferences.syncChaptersEnabled().get()
                val syncProgress = syncPreferences.syncProgressEnabled().get()
                val syncChapterContent = syncChapters && syncPreferences.syncChapterContentEnabled().get()
                val localBooks = localRepository.getBooks()
                val cachedBooks = localBooks.filterNot { it.favorite }.mapTo(mutableSetOf()) { it.globalId }
                val localChapters = if (syncChapters || syncProgress) {
                    localRepository.getChapters(includeDownloadedContent = syncChapterContent)
                } else emptyList()
                val localHistory = if (syncProgress) localRepository.getHistory() else emptyList()
                val now = currentTimeMillis()

                // 3. Process Remote Tombstones (Deletions from other devices)
                _syncState.update { it.copy(progress = 0.5f, currentStep = "Processing deletions...") }
                val activeRemoteTombstones = remoteManifest?.tombstones?.filter {
                    (now - it.deletedAt) < TOMBSTONE_MAX_AGE_MS
                } ?: emptyList()

                val tombstonedBookIds = activeRemoteTombstones
                    .filter { it.itemType == UniversalSyncItemType.BOOK }
                    .map { it.globalId }
                    .toSet()

                if (syncBooks && tombstonedBookIds.isNotEmpty()) {
                    val booksToDeleteLocally = localBooks.filter { it.globalId in tombstonedBookIds }
                        .map { it.globalId }
                    if (booksToDeleteLocally.isNotEmpty()) {
                        localRepository.deleteBooksByGlobalIds(booksToDeleteLocally)
                        Log.info { "$TAG: Deleted ${booksToDeleteLocally.size} tombstoned books locally" }
                    }
                }

                if (isCancelled) throw CancellationException("Sync cancelled")

                // 4. Merge Books (Last-Write-Wins)
                val booksToApplyLocally = mutableListOf<BookSyncData>()
                if (syncBooks) {
                    _syncState.update { it.copy(progress = 0.65f, currentStep = "Merging books...") }
                    val remoteBooksMap = (remoteManifest?.books ?: emptyList()).associateBy { it.globalId }
                    val localBooksMap = localBooks.associateBy { it.globalId }

                    remoteBooksMap.forEach { (globalId, remoteBook) ->
                        if (remoteBook.favorite && !tombstonedBookIds.contains(globalId)) {
                            val localBook = localBooksMap[globalId]
                            cachedBooks.remove(globalId)
                            if (localBook == null || !localBook.favorite || remoteBook.lastModified > localBook.updatedAt) {
                                booksToApplyLocally.add(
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
                                )
                            }
                        }
                    }

                    if (booksToApplyLocally.isNotEmpty()) {
                        localRepository.applyBooks(booksToApplyLocally)
                        libraryController?.dispatch(LibraryCommand.RefreshLibrary)
                        Log.info { "$TAG: Applied ${booksToApplyLocally.size} remote books locally" }
                    }
                }

                // 4b. Merge Chapters (Last-Write-Wins + Progress preservation + Optional Content)
                val chaptersToApplyLocally = mutableListOf<ChapterSyncData>()
                if (syncChapters) {
                    _syncState.update { it.copy(progress = 0.72f, currentStep = "Merging chapters...") }
                    val remoteChapters = remoteManifest?.chapters ?: emptyList()
                    val localChaptersMap = localChapters.associateBy { it.bookGlobalId to it.globalId }

                    remoteChapters.forEach { remoteChapter ->
                        if (!tombstonedBookIds.contains(remoteChapter.bookGlobalId)) {
                            val localChapter = localChaptersMap[remoteChapter.bookGlobalId to remoteChapter.globalId]
                            if (localChapter == null) {
                                // New chapter from remote
                                chaptersToApplyLocally.add(
                                    if (syncChapterContent) remoteChapter else remoteChapter.copy(content = "")
                                )
                            } else {
                                val isRemoteNewer = remoteChapter.dateFetch > localChapter.dateFetch
                                val hasProgressChange = (!localChapter.read && remoteChapter.read) ||
                                    (remoteChapter.lastPageRead > localChapter.lastPageRead) ||
                                    (remoteChapter.bookmark != localChapter.bookmark)
                                val hasContentUpdate = syncChapterContent && remoteChapter.content.isNotBlank() && localChapter.content.isBlank()

                                if (isRemoteNewer || hasProgressChange || hasContentUpdate) {
                                    val mergedContent = if (syncChapterContent) {
                                        if (isRemoteNewer && remoteChapter.content.isNotBlank()) remoteChapter.content
                                        else localChapter.content.ifBlank { remoteChapter.content }
                                    } else {
                                        ""
                                    }
                                    val merged = localChapter.copy(
                                        name = if (isRemoteNewer && remoteChapter.name.isNotBlank()) remoteChapter.name else localChapter.name,
                                        translator = if (isRemoteNewer && remoteChapter.translator.isNotBlank()) remoteChapter.translator else localChapter.translator,
                                        read = localChapter.read || remoteChapter.read,
                                        bookmark = if (isRemoteNewer) remoteChapter.bookmark else (localChapter.bookmark || remoteChapter.bookmark),
                                        lastPageRead = maxOf(localChapter.lastPageRead, remoteChapter.lastPageRead),
                                        number = if (isRemoteNewer) remoteChapter.number else localChapter.number,
                                        sourceOrder = if (isRemoteNewer) remoteChapter.sourceOrder else localChapter.sourceOrder,
                                        dateFetch = maxOf(localChapter.dateFetch, remoteChapter.dateFetch),
                                        dateUpload = maxOf(localChapter.dateUpload, remoteChapter.dateUpload),
                                        content = mergedContent
                                    )
                                    if (merged != localChapter) {
                                        chaptersToApplyLocally.add(merged)
                                    }
                                }
                            }
                        }
                    }

                    if (chaptersToApplyLocally.isNotEmpty()) {
                        localRepository.applyChapters(chaptersToApplyLocally)
                        Log.info { "$TAG: Applied ${chaptersToApplyLocally.size} remote chapters locally" }
                    }
                }

                // 5. Merge History / Reading Progress (Last-Write-Wins)
                val historyToApplyLocally = mutableListOf<HistorySyncData>()
                val chapterBooks = if (syncProgress) localChapters.associate { it.globalId to it.bookGlobalId } else emptyMap()
                val remoteProgress = remoteManifest?.progress.orEmpty().map { item ->
                    if (item.chapterGlobalId.isNotBlank()) item else item.copy(
                        chapterGlobalId = item.bookGlobalId.substringBefore('|') + "|" + item.chapterKey
                    )
                }
                if (syncProgress) {
                    _syncState.update { it.copy(progress = 0.8f, currentStep = "Merging reading progress...") }
                    val localHistoryMap = localHistory.associateBy {
                        (it.bookGlobalId.ifEmpty { chapterBooks[it.chapterGlobalId].orEmpty() }) to it.chapterGlobalId
                    }
                    remoteProgress.forEach { remoteProg ->
                        if (remoteProg.bookGlobalId in tombstonedBookIds) return@forEach
                        val localHist = localHistoryMap[remoteProg.bookGlobalId to remoteProg.chapterGlobalId]
                        val newer = localHist == null || remoteProg.lastRead > localHist.lastRead
                        if (newer || remoteProg.timeRead > localHist.timeRead) {
                            historyToApplyLocally.add(
                                HistorySyncData(
                                    chapterGlobalId = remoteProg.chapterGlobalId,
                                    bookGlobalId = remoteProg.bookGlobalId,
                                    lastRead = maxOf(remoteProg.lastRead, localHist?.lastRead ?: 0L),
                                    readingProgress = if (newer) remoteProg.progress.toDouble() else checkNotNull(localHist).readingProgress,
                                    timeRead = maxOf(remoteProg.timeRead, localHist?.timeRead ?: 0L)
                                )
                            )
                        }
                    }

                    if (historyToApplyLocally.isNotEmpty()) {
                        localRepository.applyHistory(historyToApplyLocally)
                        Log.info { "$TAG: Applied ${historyToApplyLocally.size} progress entries locally" }
                    }
                }

                if (isCancelled) throw CancellationException("Sync cancelled")

                // 6. Build and Upload Merged UnifiedSyncManifest
                _syncState.update { it.copy(progress = 0.9f, currentStep = "Uploading unified manifest...") }

                val unifiedBooks = if (syncBooks) {
                    val updatedLocalBooks = localRepository.getBooks()
                    val remoteBooks = remoteManifest?.books.orEmpty().associateBy { it.globalId }
                    updatedLocalBooks.filter { it.favorite && it.globalId !in tombstonedBookIds }.map {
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
                } else {
                    remoteManifest?.books ?: emptyList()
                }

                val unifiedChapters = if (syncChapters) {
                    // Keep chapters whose parent book is absent on this device. A partial
                    // library must not replace the full remote copy on the next upload.
                    val chapters = remoteManifest?.chapters.orEmpty()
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
                    chapters.values.toList()
                } else {
                    remoteManifest?.chapters.orEmpty()
                }

                val unifiedProgress = if (syncProgress) {
                    val progress = remoteProgress.filterNot { it.bookGlobalId in tombstonedBookIds }
                        .associateByTo(linkedMapOf()) { it.bookGlobalId to it.chapterGlobalId }
                    for (row in localHistory.asSequence() + historyToApplyLocally.asSequence()) {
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
                    progress.values.toList()
                } else {
                    remoteManifest?.progress.orEmpty()
                }

                // Merge active tombstones
                val combinedTombstones = (activeRemoteTombstones + synchronized(localTombstones) { localTombstones.toList() })
                    .distinctBy { it.globalId }
                    .filter { (now - it.deletedAt) < TOMBSTONE_MAX_AGE_MS }

                val localSettings = if (syncPreferences.syncReaderSettingsEnabled().get()) {
                    syncPreferences.readerSettings()
                } else null
                val mergedSettings = localSettings?.let {
                    syncPreferences.mergeReaderSettings(it, remoteManifest?.readerSettings)
                }
                val mergedManifest = (remoteManifest ?: UnifiedSyncManifest()).copy(
                    version = 1,
                    deviceId = deviceId,
                    timestamp = now,
                    books = unifiedBooks,
                    chapters = unifiedChapters,
                    progress = unifiedProgress,
                    readingStats = if (syncProgress) {
                        localRepository.mergeReadingStats(remoteManifest?.readingStats)
                    } else remoteManifest?.readingStats,
                    readerSettings = mergedSettings ?: remoteManifest?.readerSettings,
                    tracking = mergeTracking(remoteManifest?.tracking.orEmpty(), cachedBooks + tombstonedBookIds),
                    tombstones = combinedTombstones
                )


                if (isCancelled || getActiveProvider() != selected) throw CancellationException("Sync cancelled")
                check(canUseNetwork(wifiOnly)) { "Connect to Wi-Fi to synchronize" }
                provider.uploadManifest(mergedManifest).getOrThrow()
                if (mergedSettings != null && getActiveProvider() == selected &&
                    syncPreferences.syncReaderSettingsEnabled().get() && syncPreferences.readerSettings() == localSettings
                ) {
                    syncPreferences.applyReaderSettings(mergedSettings)
                }

                // Cleanup expired local tombstones
                synchronized(localTombstones) {
                    localTombstones.removeAll { (now - it.deletedAt) >= TOMBSTONE_MAX_AGE_MS }
                }

                val finishState = UnifiedSyncState(
                    provider = provider.type,
                    isSyncing = false,
                    progress = 1.0f,
                    currentStep = "Sync Complete",
                    lastSyncTimestamp = now,
                    booksSyncedCount = booksToApplyLocally.size,
                    chaptersSyncedCount = chaptersToApplyLocally.size,
                    progressSyncedCount = historyToApplyLocally.size,
                    errorMessage = null
                )

                if (provider == selected && getActiveProvider() == selected) {
                    syncPreferences.lastSyncTimestamp().set(now)
                    _syncState.value = finishState
                }
                Log.info { "$TAG: Sync finished successfully. Synced ${booksToApplyLocally.size} books, ${chaptersToApplyLocally.size} chapters, ${historyToApplyLocally.size} progress entries" }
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
}
