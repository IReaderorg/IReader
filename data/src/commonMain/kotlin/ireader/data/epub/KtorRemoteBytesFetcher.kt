package ireader.data.epub

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.readRawBytes
import ireader.domain.epub.RemoteBytesFetcher

/**
 * Ktor-backed implementation of [RemoteBytesFetcher] living in `:data`.
 */
class KtorRemoteBytesFetcher(
    private val httpClient: HttpClient,
) : RemoteBytesFetcher {
    override suspend fun fetchBytes(url: String): ByteArray {
        return httpClient.get(url).readRawBytes()
    }
}
