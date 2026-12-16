package ireader.domain.http

data class RecordedHttpRequest(
    val method: String,
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val queryParams: Map<String, String> = emptyMap(),
    val body: String? = null,
)

class FakeDomainHttpClient(
    private val handler: suspend (RecordedHttpRequest) -> DomainHttpResponse = {
        DomainHttpResponse(statusCode = 200)
    },
) : DomainHttpClient {

    val requests = mutableListOf<RecordedHttpRequest>()

    override suspend fun getText(
        url: String,
        headers: Map<String, String>,
        queryParams: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val req = RecordedHttpRequest("GET", url, headers, queryParams)
        requests.add(req)
        return handler(req)
    }

    override suspend fun getBytes(
        url: String,
        headers: Map<String, String>,
        queryParams: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val req = RecordedHttpRequest("GET_BYTES", url, headers, queryParams)
        requests.add(req)
        return handler(req)
    }

    override suspend fun postText(
        url: String,
        body: String,
        contentType: String,
        headers: Map<String, String>,
        queryParams: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val req = RecordedHttpRequest("POST", url, headers, queryParams, body)
        requests.add(req)
        return handler(req)
    }

    override suspend fun postBytes(
        url: String,
        body: String,
        contentType: String,
        headers: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val req = RecordedHttpRequest("POST_BYTES", url, headers, emptyMap(), body)
        requests.add(req)
        return handler(req)
    }

    override suspend fun postForm(
        url: String,
        formParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val req = RecordedHttpRequest("POST_FORM", url, headers, formParams)
        requests.add(req)
        return handler(req)
    }

    override suspend fun patchText(
        url: String,
        body: String,
        contentType: String,
        headers: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val req = RecordedHttpRequest("PATCH", url, headers, emptyMap(), body)
        requests.add(req)
        return handler(req)
    }

    override suspend fun patchBytes(
        url: String,
        body: ByteArray,
        contentType: String,
        headers: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val req = RecordedHttpRequest("PATCH_BYTES", url, headers)
        requests.add(req)
        return handler(req)
    }

    override suspend fun postMultipart(
        url: String,
        metadataJson: String,
        fileBytes: ByteArray,
        fileName: String,
        fileContentType: String,
        headers: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val req = RecordedHttpRequest("POST_MULTIPART", url, headers, emptyMap(), metadataJson)
        requests.add(req)
        return handler(req)
    }

    override suspend fun delete(
        url: String,
        headers: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val req = RecordedHttpRequest("DELETE", url, headers)
        requests.add(req)
        return handler(req)
    }

    override suspend fun downloadStream(
        url: String,
        headers: Map<String, String>,
        onChunk: suspend (buffer: ByteArray, length: Int, totalBytes: Long) -> Unit,
    ): Int {
        val req = RecordedHttpRequest("DOWNLOAD", url, headers)
        requests.add(req)
        val res = handler(req)
        if (res.isSuccess && res.bodyBytes.isNotEmpty()) {
            onChunk(res.bodyBytes, res.bodyBytes.size, res.bodyBytes.size.toLong())
        }
        return res.statusCode
    }
}
