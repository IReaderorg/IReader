package ireader.data.tts

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import ireader.domain.services.tts_service.PiperVoicesJsonFetcher

/**
 * Ktor-backed implementation of [PiperVoicesJsonFetcher] living in `:data`.
 */
class KtorPiperVoicesJsonFetcher(
    private val httpClient: HttpClient,
) : PiperVoicesJsonFetcher {
    override suspend fun fetchVoicesJson(url: String): String {
        return httpClient.get(url).bodyAsText()
    }
}
