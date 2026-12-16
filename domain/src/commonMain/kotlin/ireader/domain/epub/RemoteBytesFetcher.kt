package ireader.domain.epub

/**
 * Pure domain contract for fetching raw bytes from an HTTP/HTTPS URL (covers, chapter images).
 * Ktor implementation lives in `:data` (`ireader.data.epub.KtorRemoteBytesFetcher`).
 */
fun interface RemoteBytesFetcher {
    suspend fun fetchBytes(url: String): ByteArray
}
