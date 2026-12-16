package ireader.data.http

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.delete
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.prepareGet
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.content.ByteArrayContent
import io.ktor.http.content.TextContent
import io.ktor.http.contentLength
import io.ktor.http.parameters
import io.ktor.utils.io.readAvailable
import ireader.domain.http.DomainHttpClient
import ireader.domain.http.DomainHttpResponse

/**
 * Ktor-backed implementation of [DomainHttpClient].
 */
class KtorDomainHttpClient(
    private val httpClient: HttpClient,
) : DomainHttpClient {

    override suspend fun getText(
        url: String,
        headers: Map<String, String>,
        queryParams: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val response = httpClient.get(url) {
            applyRequestOptions(headers, queryParams, timeoutMs)
        }
        return response.toTextResponse()
    }

    override suspend fun getBytes(
        url: String,
        headers: Map<String, String>,
        queryParams: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val response = httpClient.get(url) {
            applyRequestOptions(headers, queryParams, timeoutMs)
        }
        return response.toBytesResponse()
    }

    override suspend fun postText(
        url: String,
        body: String,
        contentType: String,
        headers: Map<String, String>,
        queryParams: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val response = httpClient.post(url) {
            applyRequestOptions(headers, queryParams, timeoutMs)
            setBody(TextContent(body, ContentType.parse(contentType)))
        }
        return response.toTextResponse()
    }

    override suspend fun postBytes(
        url: String,
        body: String,
        contentType: String,
        headers: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val response = httpClient.post(url) {
            applyRequestOptions(headers, emptyMap(), timeoutMs)
            setBody(TextContent(body, ContentType.parse(contentType)))
        }
        return response.toBytesResponse()
    }

    override suspend fun postForm(
        url: String,
        formParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val response = httpClient.submitForm(
            url = url,
            formParameters = parameters {
                formParams.forEach { (k, v) -> append(k, v) }
            },
        ) {
            applyRequestOptions(headers, emptyMap(), timeoutMs)
        }
        return response.toTextResponse()
    }

    override suspend fun patchText(
        url: String,
        body: String,
        contentType: String,
        headers: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val response = httpClient.patch(url) {
            applyRequestOptions(headers, emptyMap(), timeoutMs)
            setBody(TextContent(body, ContentType.parse(contentType)))
        }
        return response.toTextResponse()
    }

    override suspend fun patchBytes(
        url: String,
        body: ByteArray,
        contentType: String,
        headers: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val response = httpClient.patch(url) {
            applyRequestOptions(headers, emptyMap(), timeoutMs)
            setBody(ByteArrayContent(body, ContentType.parse(contentType)))
        }
        return response.toTextResponse()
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
        val response = httpClient.post(url) {
            applyRequestOptions(headers, emptyMap(), timeoutMs)
            setBody(
                MultiPartFormDataContent(
                    formData {
                        append(
                            "metadata",
                            metadataJson,
                            Headers.build { append(HttpHeaders.ContentType, "application/json") },
                        )
                        append(
                            "file",
                            fileBytes,
                            Headers.build {
                                append(HttpHeaders.ContentType, fileContentType)
                                append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                            },
                        )
                    },
                ),
            )
        }
        return response.toTextResponse()
    }

    override suspend fun delete(
        url: String,
        headers: Map<String, String>,
        timeoutMs: Long?,
    ): DomainHttpResponse {
        val response = httpClient.delete(url) {
            applyRequestOptions(headers, emptyMap(), timeoutMs)
        }
        return response.toTextResponse()
    }

    override suspend fun downloadStream(
        url: String,
        headers: Map<String, String>,
        onChunk: suspend (buffer: ByteArray, length: Int, totalBytes: Long) -> Unit,
    ): Int {
        var statusCode = 0
        httpClient.prepareGet(url) {
            headers.forEach { (k, v) -> header(k, v) }
        }.execute { response ->
            statusCode = response.status.value
            if (statusCode in 200..299) {
                val totalBytes = response.contentLength() ?: -1L
                val channel = response.bodyAsChannel()
                val buffer = ByteArray(8192)
                while (!channel.isClosedForRead) {
                    val bytesRead = channel.readAvailable(buffer, 0, buffer.size)
                    if (bytesRead <= 0) break
                    onChunk(buffer, bytesRead, totalBytes)
                }
            }
        }
        return statusCode
    }

    private fun HttpRequestBuilder.applyRequestOptions(
        headers: Map<String, String>,
        queryParams: Map<String, String>,
        timeoutMs: Long?,
    ) {
        headers.forEach { (k, v) -> header(k, v) }
        queryParams.forEach { (k, v) -> parameter(k, v) }
        if (timeoutMs != null) {
            timeout {
                requestTimeoutMillis = timeoutMs
                connectTimeoutMillis = minOf(timeoutMs, 30_000L)
                socketTimeoutMillis = timeoutMs
            }
        }
    }

    private suspend fun HttpResponse.toTextResponse(): DomainHttpResponse = DomainHttpResponse(
        statusCode = status.value,
        statusDescription = status.description,
        bodyText = bodyAsText(),
        headers = extractHeaders(),
    )

    private suspend fun HttpResponse.toBytesResponse(): DomainHttpResponse = DomainHttpResponse(
        statusCode = status.value,
        statusDescription = status.description,
        bodyBytes = body<ByteArray>(),
        headers = extractHeaders(),
    )

    private fun HttpResponse.extractHeaders(): Map<String, String> =
        headers.entries().associate { (k, v) -> k to v.joinToString(", ") }
}
