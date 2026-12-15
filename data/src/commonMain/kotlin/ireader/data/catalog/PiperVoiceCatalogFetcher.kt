package ireader.data.catalog

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import ireader.core.log.Log
import ireader.domain.catalogs.PiperVoiceCatalog
import ireader.domain.models.tts.VoiceModel
import ireader.domain.utils.extensions.currentTimeToLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Data-layer Ktor fetcher that refreshes [PiperVoiceCatalog] from the remote Piper samples index.
 */
class PiperVoiceCatalogFetcher(
    private val httpClient: HttpClient
) {
    private val mutex = Mutex()

    suspend fun fetchVoices(): Result<List<VoiceModel>> {
        return mutex.withLock {
            val now = currentTimeToLong()
            if (PiperVoiceCatalog.isCacheValid(now)) {
                return@withLock Result.success(PiperVoiceCatalog.getAllVoices())
            }

            try {
                Log.info { "[PiperVoiceCatalogFetcher] Fetching voices from ${PiperVoiceCatalog.VOICES_JSON_URL}" }
                val response = httpClient.get(PiperVoiceCatalog.VOICES_JSON_URL)
                val voices = PiperVoiceCatalog.parseVoicesJson(response.bodyAsText())
                PiperVoiceCatalog.updateCache(voices, now)
                Log.info { "[PiperVoiceCatalogFetcher] Loaded ${voices.size} voices" }
                Result.success(voices)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error { "[PiperVoiceCatalogFetcher] Failed to fetch voices: ${e.message}" }
                PiperVoiceCatalog.ensureFallbackCached()
                Result.failure(e)
            }
        }
    }

    suspend fun refreshVoices(): Result<List<VoiceModel>> {
        PiperVoiceCatalog.invalidateCache()
        return fetchVoices()
    }
}
