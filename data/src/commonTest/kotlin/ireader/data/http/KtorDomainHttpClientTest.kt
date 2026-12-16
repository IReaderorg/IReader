package ireader.data.http

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KtorDomainHttpClientTest {

    @Test
    fun `getText forwards headers query params and returns body`() = runTest {
        var capturedAuth: String? = null
        var capturedQuery: String? = null
        val engine = MockEngine { request ->
            capturedAuth = request.headers["Authorization"]
            capturedQuery = request.url.parameters["q"]
            respond(
                content = """{"ok":true}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }

        val client = KtorDomainHttpClient(HttpClient(engine))
        val res = client.getText(
            url = "https://example.test/api",
            headers = mapOf("Authorization" to "Bearer secret"),
            queryParams = mapOf("q" to "hello"),
        )

        assertTrue(res.isSuccess)
        assertEquals(200, res.statusCode)
        assertEquals("""{"ok":true}""", res.bodyText)
        assertEquals("Bearer secret", capturedAuth)
        assertEquals("hello", capturedQuery)
        assertTrue(res.contentType?.contains("application/json") == true)
    }

    @Test
    fun `postBytes returns binary payload`() = runTest {
        val expected = byteArrayOf(1, 2, 3, 4, 5)
        val engine = MockEngine {
            respond(
                content = expected,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "audio/wav"),
            )
        }

        val client = KtorDomainHttpClient(HttpClient(engine))
        val res = client.postBytes("https://example.test/tts", """{"text":"hi"}""")

        assertTrue(res.isSuccess)
        assertContentEquals(expected, res.bodyBytes)
        assertEquals("audio/wav", res.contentType)
    }

    @Test
    fun `downloadStream delivers chunks and returns status`() = runTest {
        val payload = "hello streaming world".encodeToByteArray()
        val engine = MockEngine {
            respond(
                content = payload,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentLength, payload.size.toString()),
            )
        }

        val client = KtorDomainHttpClient(HttpClient(engine))
        val received = mutableListOf<Byte>()
        val status = client.downloadStream("https://example.test/app.apk") { buf, len, _ ->
            for (i in 0 until len) received.add(buf[i])
        }

        assertEquals(200, status)
        assertContentEquals(payload, received.toByteArray())
    }
}
