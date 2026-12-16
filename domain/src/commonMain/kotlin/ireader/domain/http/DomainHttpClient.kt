package ireader.domain.http

/**
 * Pure-Kotlin HTTP response returned by [DomainHttpClient], keeping `:domain`
 * free of Ktor or platform HTTP client dependencies.
 */
data class DomainHttpResponse(
    val statusCode: Int,
    val statusDescription: String = "",
    val bodyText: String = "",
    val bodyBytes: ByteArray = ByteArray(0),
    val headers: Map<String, String> = emptyMap(),
) {
    val isSuccess: Boolean get() = statusCode in 200..299

    fun header(name: String): String? =
        headers.entries.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value

    val contentType: String? get() = header("Content-Type")

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DomainHttpResponse) return false
        return statusCode == other.statusCode &&
            statusDescription == other.statusDescription &&
            bodyText == other.bodyText &&
            bodyBytes.contentEquals(other.bodyBytes) &&
            headers == other.headers
    }

    override fun hashCode(): Int {
        var result = statusCode
        result = 31 * result + statusDescription.hashCode()
        result = 31 * result + bodyText.hashCode()
        result = 31 * result + bodyBytes.contentHashCode()
        result = 31 * result + headers.hashCode()
        return result
    }
}

/**
 * Thin HTTP port consumed by `:domain` services (TTS, translation, backup, app update)
 * and implemented by Ktor in `:data`.
 */
interface DomainHttpClient {
    suspend fun getText(
        url: String,
        headers: Map<String, String> = emptyMap(),
        queryParams: Map<String, String> = emptyMap(),
        timeoutMs: Long? = null,
    ): DomainHttpResponse

    suspend fun getBytes(
        url: String,
        headers: Map<String, String> = emptyMap(),
        queryParams: Map<String, String> = emptyMap(),
        timeoutMs: Long? = null,
    ): DomainHttpResponse

    suspend fun postText(
        url: String,
        body: String,
        contentType: String = "application/json",
        headers: Map<String, String> = emptyMap(),
        queryParams: Map<String, String> = emptyMap(),
        timeoutMs: Long? = null,
    ): DomainHttpResponse

    suspend fun postBytes(
        url: String,
        body: String,
        contentType: String = "application/json",
        headers: Map<String, String> = emptyMap(),
        timeoutMs: Long? = null,
    ): DomainHttpResponse

    suspend fun postForm(
        url: String,
        formParams: Map<String, String>,
        headers: Map<String, String> = emptyMap(),
        timeoutMs: Long? = null,
    ): DomainHttpResponse

    suspend fun patchText(
        url: String,
        body: String,
        contentType: String = "application/octet-stream",
        headers: Map<String, String> = emptyMap(),
        timeoutMs: Long? = null,
    ): DomainHttpResponse

    suspend fun patchBytes(
        url: String,
        body: ByteArray,
        contentType: String = "application/octet-stream",
        headers: Map<String, String> = emptyMap(),
        timeoutMs: Long? = null,
    ): DomainHttpResponse

    suspend fun postMultipart(
        url: String,
        metadataJson: String,
        fileBytes: ByteArray,
        fileName: String,
        fileContentType: String = "application/octet-stream",
        headers: Map<String, String> = emptyMap(),
        timeoutMs: Long? = null,
    ): DomainHttpResponse

    suspend fun delete(
        url: String,
        headers: Map<String, String> = emptyMap(),
        timeoutMs: Long? = null,
    ): DomainHttpResponse

    suspend fun downloadStream(
        url: String,
        headers: Map<String, String> = emptyMap(),
        onChunk: suspend (buffer: ByteArray, length: Int, totalBytes: Long) -> Unit,
    ): Int
}
