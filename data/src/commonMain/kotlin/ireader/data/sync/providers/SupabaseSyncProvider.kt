package ireader.data.sync.providers

import ireader.core.log.Log
import ireader.domain.data.repository.RemoteRepository
import ireader.domain.models.remote.ReadingProgress
import ireader.domain.models.sync.SyncBookItem
import ireader.domain.models.sync.SyncProgressItem
import ireader.domain.models.sync.SyncProviderType
import ireader.domain.models.sync.UnifiedSyncManifest
import ireader.domain.preferences.prefs.SupabasePreferences
import ireader.domain.preferences.prefs.SyncPreferences
import ireader.domain.services.sync.SyncProvider
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Supabase implementation of SyncProvider.
 * Synchronizes books, reading progress, and manifests with user-owned Supabase instances.
 */
class SupabaseSyncProvider(
    private val remoteRepository: RemoteRepository,
    private val supabasePreferences: SupabasePreferences,
    private val syncPreferences: SyncPreferences? = null
) : SyncProvider {

    companion object {
        private const val TAG = "SupabaseSyncProvider"
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    override val type: SyncProviderType = SyncProviderType.SUPABASE
    override val name: String = "Supabase Cloud"
    private var readDestination: Pair<String, String>? = null

    override suspend fun isAuthenticated(): Boolean {
        return supabasePreferences.isPersonalSupabaseConfigured()
    }

    private suspend fun getEffectiveUserId(): String {
        return remoteRepository.getCurrentUser().getOrThrow()?.id
            ?: ("user_" + supabasePreferences.getEffectiveSyncUrl().hashCode().toUInt().toString(16))
    }

    override suspend fun fetchRemoteManifest(): Result<UnifiedSyncManifest?> {
        readDestination = null
        return try {
            if (!isAuthenticated()) {
                return Result.failure(IllegalStateException("Personal Supabase not configured"))
            }

            val userId = getEffectiveUserId()
            val destination = supabasePreferences.getEffectiveSyncUrl() to userId

            // 1. Primary: Fetch full manifest from sync_manifest table (full fidelity)
            val rawManifest = remoteRepository.getSyncManifest(userId).getOrThrow()
            if (rawManifest != null) {
                val parsed = json.decodeFromString<UnifiedSyncManifest>(rawManifest)
                readDestination = destination
                return Result.success(parsed)
            }

            // 2. Fallback: Query relational synced_books table
            val syncedBooks = remoteRepository.getSyncedBooks(userId).getOrThrow()
            if (syncedBooks.isEmpty()) {
                readDestination = destination
                return Result.success(null)
            }

            val bookItems = syncedBooks.map {
                SyncBookItem(
                    globalId = "${it.sourceId}|${it.bookUrl}",
                    sourceId = it.sourceId,
                    key = it.bookUrl,
                    title = it.title,
                    author = it.author,
                    description = it.description,
                    genres = if (it.genres.isNotBlank()) it.genres.split(",") else emptyList(),
                    status = it.status,
                    coverUrl = it.coverUrl,
                    favorite = it.favorite,
                    lastModified = it.lastRead
                )
            }

            val manifest = UnifiedSyncManifest(
                version = 1,
                deviceId = "supabase-remote",
                timestamp = ireader.core.util.currentTimeMillis(),
                books = bookItems,
                progress = emptyList(),
                tombstones = emptyList()
            )

            readDestination = destination
            Result.success(manifest)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.warn { "$TAG: Failed to fetch remote manifest: ${e.message}" }
            Result.failure(e)
        }
    }

    override suspend fun uploadManifest(manifest: UnifiedSyncManifest): Result<Unit> {
        return try {
            if (!isAuthenticated()) {
                return Result.failure(IllegalStateException("Personal Supabase not configured"))
            }

            val userId = getEffectiveUserId()

            check(readDestination == (supabasePreferences.getEffectiveSyncUrl() to userId)) {
                "The sync destination changed. Sync again."
            }
            readDestination = null
            // The complete manifest lives in the configured personal library database.
            // Per-row mirrors can target a separate project and overwrite newer progress.
            remoteRepository.saveSyncManifest(userId, json.encodeToString(manifest))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "$TAG: Failed to upload manifest: ${e.message}" }
            Result.failure(e)
        }
    }

    override suspend fun pushProgress(progress: SyncProgressItem): Result<Unit> {
        return try {
            if (!isAuthenticated()) return Result.success(Unit)
            if (syncPreferences != null && !syncPreferences.syncProgressEnabled().get()) return Result.success(Unit)
            val userId = getEffectiveUserId()
            val readingProgress = ReadingProgress(
                userId = userId,
                bookId = progress.bookGlobalId,
                lastChapterSlug = progress.chapterKey,
                lastScrollPosition = progress.progress,
                updatedAt = progress.lastModified
            )
            remoteRepository.syncReadingProgress(readingProgress)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.warn { "$TAG: Failed to push realtime progress: ${e.message}" }
            Result.failure(e)
        }
    }
}
