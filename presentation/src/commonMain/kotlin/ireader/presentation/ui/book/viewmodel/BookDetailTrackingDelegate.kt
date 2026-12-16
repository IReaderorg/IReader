package ireader.presentation.ui.book.viewmodel

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ireader.core.log.Log
import ireader.domain.data.repository.TrackingRepository
import ireader.domain.models.entities.Track
import ireader.domain.models.entities.TrackSearchResult
import ireader.domain.models.entities.TrackStatus
import ireader.domain.models.entities.TrackUpdate
import ireader.domain.models.entities.TrackerService
import ireader.domain.utils.formatDecimal
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Delegate encapsulating all external tracker state and operations for [BookDetailViewModel].
 * Manages AniList, MyAnimeList, Kitsu, MangaUpdates, MyNovelList, and MangaBaka tracking state.
 */
@Stable
class BookDetailTrackingDelegate(
    private val scope: CoroutineScope,
    private val bookIdProvider: () -> Long?,
    private val trackingRepository: TrackingRepository?,
    private val onMessage: (String) -> Unit,
) {
    private class ServiceTrackState(initialLoggedIn: Boolean = false) {
        var isLoggedIn by mutableStateOf(initialLoggedIn)
        var isTracked by mutableStateOf(false)
        var status by mutableStateOf<String?>(null)
        var progress by mutableStateOf<Int?>(null)
        var score by mutableStateOf<Float?>(null)
        var track: Track? = null

        fun applyTrack(track: Track) {
            this.track = track
            isTracked = true
            status = track.status.name
            progress = track.lastRead.toInt()
            score = track.score
        }

        fun clear() {
            track = null
            isTracked = false
            status = null
            progress = null
            score = null
        }
    }

    private val aniList = ServiceTrackState()
    private val mal = ServiceTrackState()
    private val kitsu = ServiceTrackState()
    private val mangaUpdates = ServiceTrackState()
    private val myNovelList = ServiceTrackState()
    private val mangaBaka = ServiceTrackState(initialLoggedIn = true)

    private val services: Map<Int, ServiceTrackState> = mapOf(
        TrackerService.ANILIST to aniList,
        TrackerService.MYANIMELIST to mal,
        TrackerService.KITSU to kitsu,
        TrackerService.MANGAUPDATES to mangaUpdates,
        TrackerService.MYNOVELLIST to myNovelList,
        TrackerService.MANGABAKA to mangaBaka,
    )

    // Sheet & search dialog state
    var showTrackingBottomSheet by mutableStateOf(false)
    var trackingSearchResults by mutableStateOf<List<TrackSearchResult>>(emptyList())
    var showTrackingSearchDialog by mutableStateOf(false)
    var isSearchingTracking by mutableStateOf(false)
    var currentSearchServiceId by mutableStateOf(TrackerService.ANILIST)

    // AniList
    var isAniListLoggedIn: Boolean
        get() = aniList.isLoggedIn
        set(value) { aniList.isLoggedIn = value }
    var isAniListTracked: Boolean
        get() = aniList.isTracked
        set(value) { aniList.isTracked = value }
    var aniListStatus: String?
        get() = aniList.status
        set(value) { aniList.status = value }
    var aniListProgress: Int?
        get() = aniList.progress
        set(value) { aniList.progress = value }
    var aniListScore: Float?
        get() = aniList.score
        set(value) { aniList.score = value }

    // MAL
    var isMalLoggedIn: Boolean
        get() = mal.isLoggedIn
        set(value) { mal.isLoggedIn = value }
    var isMalTracked: Boolean
        get() = mal.isTracked
        set(value) { mal.isTracked = value }
    var malStatus: String?
        get() = mal.status
        set(value) { mal.status = value }
    var malProgress: Int?
        get() = mal.progress
        set(value) { mal.progress = value }
    var malScore: Float?
        get() = mal.score
        set(value) { mal.score = value }

    // Kitsu
    var isKitsuLoggedIn: Boolean
        get() = kitsu.isLoggedIn
        set(value) { kitsu.isLoggedIn = value }
    var isKitsuTracked: Boolean
        get() = kitsu.isTracked
        set(value) { kitsu.isTracked = value }
    var kitsuStatus: String?
        get() = kitsu.status
        set(value) { kitsu.status = value }
    var kitsuProgress: Int?
        get() = kitsu.progress
        set(value) { kitsu.progress = value }
    var kitsuScore: Float?
        get() = kitsu.score
        set(value) { kitsu.score = value }

    // MangaUpdates
    var isMangaUpdatesLoggedIn: Boolean
        get() = mangaUpdates.isLoggedIn
        set(value) { mangaUpdates.isLoggedIn = value }
    var isMangaUpdatesTracked: Boolean
        get() = mangaUpdates.isTracked
        set(value) { mangaUpdates.isTracked = value }
    var mangaUpdatesStatus: String?
        get() = mangaUpdates.status
        set(value) { mangaUpdates.status = value }
    var mangaUpdatesProgress: Int?
        get() = mangaUpdates.progress
        set(value) { mangaUpdates.progress = value }
    var mangaUpdatesScore: Float?
        get() = mangaUpdates.score
        set(value) { mangaUpdates.score = value }

    // MyNovelList
    var isMyNovelListLoggedIn: Boolean
        get() = myNovelList.isLoggedIn
        set(value) { myNovelList.isLoggedIn = value }
    var isMyNovelListTracked: Boolean
        get() = myNovelList.isTracked
        set(value) { myNovelList.isTracked = value }
    var myNovelListStatus: String?
        get() = myNovelList.status
        set(value) { myNovelList.status = value }
    var myNovelListProgress: Int?
        get() = myNovelList.progress
        set(value) { myNovelList.progress = value }
    var myNovelListScore: Float?
        get() = myNovelList.score
        set(value) { myNovelList.score = value }

    // MangaBaka (public API — no login required)
    var isMangaBakaLoggedIn: Boolean
        get() = mangaBaka.isLoggedIn
        set(value) { mangaBaka.isLoggedIn = value }
    var isMangaBakaTracked: Boolean
        get() = mangaBaka.isTracked
        set(value) { mangaBaka.isTracked = value }
    var mangaBakaStatus: String?
        get() = mangaBaka.status
        set(value) { mangaBaka.status = value }
    var mangaBakaProgress: Int?
        get() = mangaBaka.progress
        set(value) { mangaBaka.progress = value }
    var mangaBakaScore: Float?
        get() = mangaBaka.score
        set(value) { mangaBaka.score = value }

    // Legacy compatibility properties
    var isTracked: Boolean
        get() = services.values.any { it.isTracked }
        set(value) { aniList.isTracked = value }
    var trackingStatus: String?
        get() = services.values.firstNotNullOfOrNull { it.status }
        set(value) { aniList.status = value }
    var trackingProgress: Int?
        get() = services.values.firstNotNullOfOrNull { it.progress }
        set(value) { aniList.progress = value }
    var trackingScore: Float?
        get() = services.values.firstNotNullOfOrNull { it.score }
        set(value) { aniList.score = value }

    fun loadInitialTrackingStatus() {
        refreshTrackingStatus(syncExisting = false)
    }

    fun showTrackingDialog() {
        showTrackingBottomSheet = true
        refreshTrackingStatus(syncExisting = true)
    }

    fun hideTrackingDialog() {
        showTrackingBottomSheet = false
    }

    private fun refreshTrackingStatus(syncExisting: Boolean) {
        val bookId = bookIdProvider() ?: return
        val repo = trackingRepository ?: return

        scope.launch {
            try {
                for ((serviceId, state) in services) {
                    state.isLoggedIn = repo.isAuthenticated(serviceId)
                }

                if (syncExisting) {
                    for ((serviceId, state) in services) {
                        if (state.isTracked && state.track != null) {
                            repo.syncTrack(bookId, serviceId)
                        }
                    }
                }

                val tracks = repo.getTracksByBook(bookId)
                for ((serviceId, state) in services) {
                    tracks.find { it.siteId == serviceId }?.let { state.applyTrack(it) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error(e, "Failed to load tracking status")
            }
        }
    }

    fun searchOnService(serviceId: Int, query: String) {
        val repo = trackingRepository
        if (repo == null) {
            onMessage("Tracking not available")
            return
        }

        scope.launch {
            try {
                isSearchingTracking = true
                showTrackingSearchDialog = true
                currentSearchServiceId = serviceId

                val results = repo.searchTracker(serviceId, query)
                trackingSearchResults = results
                isSearchingTracking = false

                if (results.isEmpty()) {
                    onMessage("No results found for '$query'")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error(e, "Failed to search on service $serviceId")
                isSearchingTracking = false
                onMessage("Search failed: ${e.message}")
            }
        }
    }

    fun searchOnAniList(query: String) {
        searchOnService(TrackerService.ANILIST, query)
    }

    fun linkToService(serviceId: Int, searchResult: TrackSearchResult) {
        val bookId = bookIdProvider() ?: return
        val repo = trackingRepository ?: return

        scope.launch {
            try {
                val success = repo.linkBook(bookId, serviceId, searchResult)
                if (success) {
                    val track = repo.getTracksByBook(bookId).find { it.siteId == serviceId }
                    if (track != null) {
                        services[serviceId]?.applyTrack(track)
                    }
                    showTrackingSearchDialog = false
                    onMessage("Added to ${getServiceName(serviceId)}: ${searchResult.title}")
                } else {
                    onMessage("Failed to add tracking")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error(e, "Failed to link to service $serviceId")
                onMessage("Failed to add: ${e.message}")
            }
        }
    }

    fun linkToAniList(searchResult: TrackSearchResult) {
        linkToService(TrackerService.ANILIST, searchResult)
    }

    fun removeTrackingFromService(serviceId: Int) {
        val bookId = bookIdProvider() ?: return
        val repo = trackingRepository ?: return

        scope.launch {
            try {
                val success = repo.removeTrack(bookId, serviceId)
                if (success) {
                    services[serviceId]?.clear()
                    onMessage("Tracking removed")
                } else {
                    onMessage("Failed to remove tracking")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error(e, "Failed to remove tracking")
                onMessage("Failed to remove tracking: ${e.message}")
            }
        }
    }

    fun removeTracking() {
        removeTrackingFromService(TrackerService.ANILIST)
    }

    fun updateServiceStatus(serviceId: Int, status: String) {
        val bookId = bookIdProvider() ?: return
        val repo = trackingRepository ?: return

        val trackStatus = try {
            TrackStatus.valueOf(status)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error(e, "Invalid track status: $status")
            return
        }

        scope.launch {
            try {
                val track = repo.getTracksByBook(bookId).find { it.siteId == serviceId } ?: return@launch
                val success = repo.updateTrack(TrackUpdate(id = track.id, status = trackStatus))
                if (success) {
                    services[serviceId]?.status = status
                    onMessage("Status updated to $status")
                } else {
                    onMessage("Failed to update status")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error(e, "Failed to update tracking status")
                onMessage("Failed to update status: ${e.message}")
            }
        }
    }

    fun updateServiceProgress(serviceId: Int, progress: Int) {
        val bookId = bookIdProvider() ?: return
        val repo = trackingRepository ?: return

        scope.launch {
            try {
                val track = repo.getTracksByBook(bookId).find { it.siteId == serviceId } ?: return@launch
                val success = repo.updateTrack(TrackUpdate(id = track.id, lastRead = progress.toFloat()))
                if (success) {
                    services[serviceId]?.progress = progress
                    onMessage("Progress updated to $progress")
                } else {
                    onMessage("Failed to update progress")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error(e, "Failed to update tracking progress")
                onMessage("Failed to update progress: ${e.message}")
            }
        }
    }

    fun updateServiceScore(serviceId: Int, score: Float) {
        val bookId = bookIdProvider() ?: return
        val repo = trackingRepository ?: return

        scope.launch {
            try {
                val track = repo.getTracksByBook(bookId).find { it.siteId == serviceId } ?: return@launch
                val success = repo.updateTrack(TrackUpdate(id = track.id, score = score))
                if (success) {
                    services[serviceId]?.score = score
                    onMessage("Score updated to ${score.formatDecimal(1)}")
                } else {
                    onMessage("Failed to update score")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error(e, "Failed to update tracking score")
                onMessage("Failed to update score: ${e.message}")
            }
        }
    }

    fun updateTrackingStatusValue(status: String) {
        updateServiceStatus(TrackerService.ANILIST, status)
    }

    fun updateTrackingProgress(progress: Int) {
        updateServiceProgress(TrackerService.ANILIST, progress)
    }

    fun updateTrackingScore(score: Float) {
        updateServiceScore(TrackerService.ANILIST, score)
    }

    fun updateTrackingStatus(tracked: Boolean, status: String?) {
        isTracked = tracked
        trackingStatus = status
    }

    private fun getServiceName(serviceId: Int): String = when (serviceId) {
        TrackerService.ANILIST -> "AniList"
        TrackerService.MYANIMELIST -> "MyAnimeList"
        TrackerService.KITSU -> "Kitsu"
        TrackerService.MANGAUPDATES -> "MangaUpdates"
        TrackerService.MYNOVELLIST -> "MyNovelList"
        TrackerService.MANGABAKA -> "MangaBaka"
        else -> "Unknown"
    }
}
