package ireader.data.sync.providers

import ireader.core.log.Log
import ireader.data.backup.GoogleDriveAuthenticator
import ireader.data.backup.GoogleDriveClient
import ireader.domain.models.sync.SyncProviderType
import ireader.domain.models.sync.UnifiedSyncManifest
import ireader.domain.services.sync.SyncProvider
import kotlinx.serialization.json.Json

/**
 * Google Drive implementation of SyncProvider.
 * Synchronizes lightweight delta manifests (sync_manifest.json) via Google Drive API.
 */
class GoogleDriveSyncProvider(
    private val authenticator: GoogleDriveAuthenticator
) : SyncProvider {

    companion object {
        private const val TAG = "GoogleDriveSyncProvider"
        private const val SYNC_MANIFEST_FILE_NAME = "sync_manifest.json"
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private var driveClient: GoogleDriveClient? = null
    private data class Revision(val id: String?, val modified: String?)
    private var readRevision: Revision? = null

    private fun getClient(): GoogleDriveClient {
        return driveClient ?: GoogleDriveClient(
            getAccessToken = { authenticator.getAccessToken() }
        ).also { driveClient = it }
    }

    override val type: SyncProviderType = SyncProviderType.GOOGLE_DRIVE
    override val name: String = "Google Drive"

    override suspend fun isAuthenticated(): Boolean {
        return authenticator.isAuthenticated()
    }

    override suspend fun fetchRemoteManifest(): Result<UnifiedSyncManifest?> {
        readRevision = null
        return try {
            if (!isAuthenticated()) {
                return Result.failure(IllegalStateException("Google Drive not authenticated"))
            }

            val client = getClient()
            val manifestFile = client.listFiles(SYNC_MANIFEST_FILE_NAME).getOrThrow().firstOrNull()

            val manifest = if (manifestFile != null) {
                val bytes = client.downloadFile(manifestFile.id).getOrThrow()
                json.decodeFromString<UnifiedSyncManifest>(bytes.decodeToString())
            } else null
            readRevision = Revision(manifestFile?.id, manifestFile?.modifiedTime)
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
                return Result.failure(IllegalStateException("Google Drive not authenticated"))
            }

            val client = getClient()
            val jsonString = json.encodeToString(UnifiedSyncManifest.serializer(), manifest)
            val jsonBytes = jsonString.encodeToByteArray()

            // Check if file already exists to overwrite or create new
            val existingFile = client.listFiles(SYNC_MANIFEST_FILE_NAME).getOrThrow().firstOrNull()

            check(readRevision == Revision(existingFile?.id, existingFile?.modifiedTime)) {
                "Google Drive changed during sync. Sync again."
            }
            readRevision = null
            if (existingFile != null) {
                client.updateFile(existingFile.id, jsonBytes).getOrThrow()
            } else {
                client.uploadFile(
                    fileName = SYNC_MANIFEST_FILE_NAME,
                    mimeType = "application/json",
                    content = jsonBytes
                ).getOrThrow()
            }
            Result.success(Unit)

        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "$TAG: Failed to upload manifest: ${e.message}" }
            Result.failure(e)
        }
    }
}
