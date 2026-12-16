package ireader.data.discord

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DiscordWebhookServiceTest {

    @Test
    fun `routes art, message, and crash report through Worker proxy with zero client webhook secrets`() = runTest {
        val captured = mutableListOf<Pair<String, String>>()
        val capturedAuth = mutableListOf<String?>()

        val engine = MockEngine { request: HttpRequestData ->
            val bodyText = (request.body as? TextContent)?.text.orEmpty()
            captured += request.url.toString() to bodyText
            capturedAuth += request.headers[HttpHeaders.Authorization]
            respond(
                content = """{"ok":true}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val service = DiscordWebhookService(
            httpClient = HttpClient(engine),
            webhookUrl = "",
            supabaseUrl = "",
            supabaseKey = "",
            proxyUrl = "https://proxy.ireader.example/",
        )

        assertTrue(service.isConfigured)

        val artRes = service.postCharacterArt(
            imageBytes = byteArrayOf(10, 20, 30),
            characterName = "Klein Moretti",
            bookTitle = "Lord of the Mysteries",
        )
        assertTrue(artRes.isSuccess)

        val msgRes = service.postMessage("Achievement unlocked!")
        assertTrue(msgRes.isSuccess)

        val crashRes = service.postCrashReport(
            exceptionType = "IllegalStateException",
            exceptionMessage = "Boom",
            stackTrace = "at Foo.bar(Foo.kt:1)",
            deviceModel = "Pixel",
            appVersion = "1.0",
            androidVersion = "15",
        )
        assertTrue(crashRes.isSuccess)

        assertEquals(3, captured.size)
        captured.forEach { (url, _) ->
            assertEquals("https://proxy.ireader.example/v1/webhooks/discord", url)
        }
        assertTrue(captured[0].second.contains("\"type\":\"character_art\""))
        assertTrue(captured[0].second.contains("\"fileBase64\""))
        assertTrue(captured[1].second.contains("\"type\":\"share\""))
        assertTrue(captured[2].second.contains("\"type\":\"crash_report\""))
        capturedAuth.forEach { assertNull(it, "Worker proxy requests must not send client secrets") }
    }
}
