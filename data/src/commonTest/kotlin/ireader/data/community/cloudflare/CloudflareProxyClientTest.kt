package ireader.data.community.cloudflare

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import ireader.domain.community.cloudflare.CloudflareConfig
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CloudflareProxyClientTest {

    @Test
    fun `proxy config is valid with zero client Cloudflare secrets`() {
        val config = CloudflareConfig(
            accountId = "",
            apiToken = "",
            d1DatabaseId = "",
            r2BucketName = "",
            proxyUrl = "https://proxy.ireader.example/",
        )

        assertTrue(config.useProxy)
        assertTrue(config.isValid())
        assertTrue(config.isR2Configured())
        assertEquals("https://proxy.ireader.example", config.normalizedProxyUrl)
    }

    @Test
    fun `D1 and R2 clients route requests through Worker proxy without Authorization header`() = runTest {
        val seenRequests = mutableListOf<Pair<HttpMethod, String>>()
        val seenAuthHeaders = mutableListOf<String?>()

        val engine = MockEngine { request ->
            seenRequests += request.method to request.url.toString()
            seenAuthHeaders += request.headers[HttpHeaders.Authorization]
            when {
                request.url.encodedPath == "/v1/translations/hash" -> respond(
                    content = """{"result":{"id":"t1","content_hash":"abc","book_hash":"b1","book_title":"Book","book_author":"Author","chapter_name":"Ch 1","chapter_number":1,"source_language":"zh","target_language":"en","engine_id":"gemini","r2_object_key":"b1/ch1.gz","original_size":100,"compressed_size":50,"compression_ratio":0.5,"contributor_id":"u1","contributor_name":"User","rating":4.5,"rating_count":2,"download_count":10,"created_at":1,"updated_at":2}}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
                request.url.encodedPath.startsWith("/v1/translations/object/") && request.method == HttpMethod.Put -> respond(
                    content = """{"ok":true}""",
                    status = HttpStatusCode.Created,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
                request.url.encodedPath.startsWith("/v1/translations/object/") && request.method == HttpMethod.Get -> respond(
                    content = byteArrayOf(1, 2, 3, 4),
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/octet-stream"),
                )
                else -> respond(content = "Not Found", status = HttpStatusCode.NotFound)
            }
        }

        val httpClient = HttpClient(engine)
        val config = CloudflareConfig(
            accountId = "",
            apiToken = "",
            d1DatabaseId = "",
            r2BucketName = "",
            proxyUrl = "https://proxy.ireader.example",
        )

        val d1 = CloudflareD1Client(httpClient, config)
        val r2 = CloudflareR2Client(httpClient, config)

        val metadata = d1.findByContentHash("abc", "en", "gemini")
        assertNotNull(metadata)
        assertEquals("t1", metadata.id)
        assertEquals("b1/ch1.gz", metadata.r2ObjectKey)

        val uploadKey = r2.uploadTranslation(byteArrayOf(1, 2, 3, 4), "b1", 1f, "en", "gemini").getOrThrow()
        assertTrue(uploadKey.startsWith("translations/"))

        val downloaded = r2.downloadTranslation("b1/ch1.gz").getOrThrow()
        assertContentEquals(byteArrayOf(1, 2, 3, 4), downloaded)

        assertEquals(3, seenRequests.size)
        seenAuthHeaders.forEach { assertNull(it, "Proxy requests must not leak client Cloudflare tokens") }
    }
}
