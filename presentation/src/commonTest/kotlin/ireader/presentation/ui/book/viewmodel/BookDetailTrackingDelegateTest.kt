package ireader.presentation.ui.book.viewmodel

import ireader.domain.data.repository.TrackingRepository
import ireader.domain.data.repository.TrackingStatistics
import ireader.domain.models.entities.BatchTrackingOperation
import ireader.domain.models.entities.Track
import ireader.domain.models.entities.TrackSearchResult
import ireader.domain.models.entities.TrackStatus
import ireader.domain.models.entities.TrackUpdate
import ireader.domain.models.entities.TrackerCredentials
import ireader.domain.models.entities.TrackerService
import ireader.domain.models.entities.TrackingSyncStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailTrackingDelegateTest {

    private class FakeTrackingRepository : TrackingRepository {
        val authenticatedServices = mutableSetOf(TrackerService.ANILIST, TrackerService.MANGABAKA)
        val tracks = mutableListOf<Track>()
        val searchResults = mutableListOf<TrackSearchResult>()
        val syncedServices = mutableListOf<Int>()

        override suspend fun isAuthenticated(serviceId: Int): Boolean = serviceId in authenticatedServices
        override suspend fun getTracksByBook(bookId: Long): List<Track> = tracks.filter { it.mangaId == bookId }
        override suspend fun syncTrack(bookId: Long, serviceId: Int): Boolean {
            syncedServices += serviceId
            return true
        }
        override suspend fun searchTracker(serviceId: Int, query: String): List<TrackSearchResult> = searchResults
        override suspend fun linkBook(bookId: Long, serviceId: Int, searchResult: TrackSearchResult): Boolean {
            tracks.removeAll { it.mangaId == bookId && it.siteId == serviceId }
            tracks += Track(
                id = (tracks.size + 1).toLong(),
                mangaId = bookId,
                siteId = serviceId,
                entryId = searchResult.mediaId,
                mediaId = searchResult.mediaId,
                title = searchResult.title,
                lastRead = 0f,
                score = 0f,
                status = TrackStatus.Reading,
            )
            return true
        }
        override suspend fun removeTrack(bookId: Long, serviceId: Int): Boolean {
            return tracks.removeAll { it.mangaId == bookId && it.siteId == serviceId }
        }
        override suspend fun updateTrack(update: TrackUpdate): Boolean {
            val idx = tracks.indexOfFirst { it.id == update.id }
            if (idx < 0) return false
            val current = tracks[idx]
            tracks[idx] = current.copy(
                status = update.status ?: current.status,
                lastRead = update.lastRead ?: current.lastRead,
                score = update.score ?: current.score,
            )
            return true
        }

        // Unused interface methods
        override suspend fun getAvailableServices(): List<TrackerService> = emptyList()
        override suspend fun getEnabledServices(): List<TrackerService> = emptyList()
        override suspend fun enableService(serviceId: Int): Boolean = false
        override suspend fun disableService(serviceId: Int): Boolean = false
        override suspend fun authenticate(serviceId: Int, credentials: TrackerCredentials): Boolean = false
        override suspend fun refreshToken(serviceId: Int): Boolean = false
        override suspend fun logout(serviceId: Int): Boolean = false
        override suspend fun getCredentials(serviceId: Int): TrackerCredentials? = null
        override suspend fun getTracksByService(serviceId: Int): List<Track> = emptyList()
        override fun getTracksByBookAsFlow(bookId: Long): Flow<List<Track>> = emptyFlow()
        override suspend fun addTrack(track: Track): Boolean = false
        override suspend fun unlinkBook(bookId: Long, serviceId: Int): Boolean = false
        override suspend fun syncAllTracks(bookId: Long): Boolean = false
        override suspend fun batchSync(bookIds: List<Long>): Map<Long, Boolean> = emptyMap()
        override fun getSyncStatus(bookId: Long): Flow<List<TrackingSyncStatus>> = emptyFlow()
        override suspend fun batchOperation(operation: BatchTrackingOperation): Map<Long, Boolean> = emptyMap()
        override suspend fun updateReadingProgress(bookId: Long, chaptersRead: Int): Boolean = false
        override suspend fun updateStatus(bookId: Long, status: TrackStatus): Boolean = false
        override suspend fun updateScore(bookId: Long, score: Float): Boolean = false
        override suspend fun getTrackingStatistics(): TrackingStatistics = TrackingStatistics()
        override fun getMyNovelListBaseUrl(): String = ""
        override fun setMyNovelListBaseUrl(url: String) {}
        override suspend fun getMalAuthUrl(): String = ""
        override suspend fun loginToMal(authCode: String): Boolean = false
    }

    @Test
    fun `loads initial auth and track state across services`() = runTest {
        val repo = FakeTrackingRepository().apply {
            tracks += Track(
                id = 10L,
                mangaId = 42L,
                siteId = TrackerService.ANILIST,
                entryId = 99L,
                lastRead = 15f,
                score = 8.5f,
                status = TrackStatus.Reading,
            )
        }
        val messages = mutableListOf<String>()
        val delegate = BookDetailTrackingDelegate(
            scope = this,
            bookIdProvider = { 42L },
            trackingRepository = repo,
            onMessage = { messages += it },
        )

        delegate.loadInitialTrackingStatus()
        advanceUntilIdle()

        assertTrue(delegate.isAniListLoggedIn)
        assertTrue(delegate.isMangaBakaLoggedIn)
        assertFalse(delegate.isMalLoggedIn)
        assertTrue(delegate.isAniListTracked)
        assertTrue(delegate.isTracked)
        assertEquals("Reading", delegate.aniListStatus)
        assertEquals(15, delegate.aniListProgress)
        assertEquals(8.5f, delegate.aniListScore)
    }

    @Test
    fun `link, update, and remove track updates state and emits messages`() = runTest {
        val repo = FakeTrackingRepository()
        val messages = mutableListOf<String>()
        val delegate = BookDetailTrackingDelegate(
            scope = this,
            bookIdProvider = { 7L },
            trackingRepository = repo,
            onMessage = { messages += it },
        )

        val result = TrackSearchResult(
            mediaId = 123L,
            mediaUrl = "https://anilist.co/manga/123",
            title = "Lord of the Mysteries",
            totalChapters = 1432,
            coverUrl = "",
            summary = "",
            publishingStatus = "Finished",
            publishingType = "Novel",
            startDate = "2018",
        )

        delegate.linkToService(TrackerService.ANILIST, result)
        advanceUntilIdle()
        assertTrue(delegate.isAniListTracked)
        assertEquals("Reading", delegate.aniListStatus)

        delegate.updateServiceStatus(TrackerService.ANILIST, "Completed")
        delegate.updateServiceProgress(TrackerService.ANILIST, 100)
        delegate.updateServiceScore(TrackerService.ANILIST, 9.5f)
        advanceUntilIdle()
        assertEquals("Completed", delegate.aniListStatus)
        assertEquals(100, delegate.aniListProgress)
        assertEquals(9.5f, delegate.aniListScore)

        delegate.removeTrackingFromService(TrackerService.ANILIST)
        advanceUntilIdle()
        assertFalse(delegate.isAniListTracked)
        assertNull(delegate.aniListStatus)
        assertNull(delegate.aniListProgress)
        assertNull(delegate.aniListScore)
        assertTrue(messages.any { it.contains("Added to AniList") })
        assertTrue(messages.any { it == "Tracking removed" })
    }

    @Test
    fun `showTrackingDialog refreshes and syncs tracked services`() = runTest {
        val repo = FakeTrackingRepository().apply {
            tracks += Track(id = 1L, mangaId = 5L, siteId = TrackerService.MANGABAKA, entryId = 88L)
        }
        val delegate = BookDetailTrackingDelegate(
            scope = this,
            bookIdProvider = { 5L },
            trackingRepository = repo,
            onMessage = {},
        )

        delegate.loadInitialTrackingStatus()
        advanceUntilIdle()
        assertTrue(delegate.isMangaBakaTracked)
        assertTrue(delegate.isTracked)

        delegate.showTrackingDialog()
        advanceUntilIdle()
        assertTrue(delegate.showTrackingBottomSheet)
        assertTrue(TrackerService.MANGABAKA in repo.syncedServices)

        delegate.hideTrackingDialog()
        assertFalse(delegate.showTrackingBottomSheet)
    }
}
