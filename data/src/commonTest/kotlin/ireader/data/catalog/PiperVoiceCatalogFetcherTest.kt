package ireader.data.catalog

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import ireader.domain.catalogs.PiperVoiceCatalog
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PiperVoiceCatalogFetcherTest {

    @Test
    fun `fetches and caches voices from remote index into pure domain PiperVoiceCatalog`() = runTest {
        val sampleJson = """
            {
              "en_US-amy-medium": {
                "name": "amy",
                "quality": "medium",
                "num_speakers": 1,
                "language": {
                  "code": "en_US",
                  "family": "en",
                  "name_english": "English",
                  "country_english": "United States"
                },
                "files": {
                  "en/en_US/amy/medium/en_US-amy-medium.onnx": { "size_bytes": 123456 }
                }
              }
            }
        """.trimIndent()

        val engine = MockEngine {
            respond(
                content = sampleJson,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val fetcher = PiperVoiceCatalogFetcher(HttpClient(engine))
        val voices = fetcher.refreshVoices().getOrThrow()

        assertEquals(1, voices.size)
        assertEquals("en_US-amy-medium", voices.first().id)
        assertEquals(123456L, voices.first().modelSize)
        assertTrue(PiperVoiceCatalog.getVoiceById("en_US-amy-medium") != null)
    }
}
