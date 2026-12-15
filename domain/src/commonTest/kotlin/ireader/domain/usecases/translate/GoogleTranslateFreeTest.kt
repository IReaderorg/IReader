package ireader.domain.usecases.translate

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class GoogleTranslateFreeTest {
    @Test
    fun mergedResponseFallsBackToSingleParagraphsAndKeepsEmbeddedNewlines() = runTest {
        val engine = MockEngine { request ->
            val text = request.url.parameters["q"]!!
            val translated = if (text == "One\nTwo") "Merged" else text.uppercase()
            respond("[[[" + kotlinx.serialization.json.JsonPrimitive(translated) + "]]]")
        }
        HttpClient(engine).use { client ->
            val input = listOf("One", "Two", "A\nB", "End")
            assertEquals(input.map { it.uppercase() }, translateGoogleParagraphs(client, input, "en", "es") {})
            assertEquals(5, engine.requestHistory.size)
        }
    }

    @Test
    fun shortChapterUsesOneRequestPerEightParagraphs() = runTest {
        val engine = MockEngine { request ->
            val text = request.url.parameters["q"]!!
            respond("[[[" + kotlinx.serialization.json.JsonPrimitive(text.uppercase()) + "]]]")
        }
        HttpClient(engine).use { client ->
            val input = List(80) { "Chapter line $it" }
            assertEquals(input.map { it.uppercase() }, translateGoogleParagraphs(client, input, "en", "es") {})
            assertEquals(10, engine.requestHistory.size)
        }
    }

    @Test
    fun shortParagraphsShareRequestsWithoutLosingTheirPosition() = runTest {
        val input = listOf("One", "", "Two", "Three", "Four")
        val progress = mutableListOf<Int>()
        val engine = MockEngine { request ->
            val query = request.url.parameters["q"]!!
            val json = kotlinx.serialization.json.JsonPrimitive(query.uppercase())
            respond("[[[$json]]]")
        }
        HttpClient(engine).use { client ->
            val output = translateGoogleParagraphs(client, input, "en", "es", progress::add)
            assertEquals(input.map { it.uppercase() }, output)
            assertEquals(1, engine.requestHistory.size)
            assertEquals(100, progress.last())
        }
    }

    @Test
    fun persistentRateLimitFailsInsteadOfReturningAnUntranslatedParagraph() = runTest {
        var attempts = 0
        val engine = MockEngine {
            attempts++
            respond("", HttpStatusCode.TooManyRequests)
        }

        HttpClient(engine).use { client ->
            val failure = assertFailsWith<IllegalStateException> {
                translateGoogleParagraph(client, "Hello", "en", "es")
            }
            assertTrue(failure.message.orEmpty().contains("429"))
        }
        assertEquals(4, attempts)
    }

    @Test
    fun incompleteResponseRetriesAndPreservesAllTranslatedSegments() = runTest {
        var attempts = 0
        val engine = MockEngine { request ->
            assertEquals("Hello & goodbye", request.url.parameters["q"])
            attempts++
            if (attempts == 1) respond("""[[["Hola "],[null]]]""")
            else respond("""[[["Hola "],["y adiós"]]]""")
        }

        HttpClient(engine).use { client ->
            val result = translateGoogleParagraph(client, "Hello & goodbye", "en", "es")
            assertEquals("Hola y adiós", result)
        }
        assertEquals(2, attempts)
    }

    @Test
    fun emptySuccessResponseCannotRetryForever() = runTest {
        var attempts = 0
        val engine = MockEngine {
            attempts++
            assertTrue(attempts <= 4, "An empty result must consume a retry")
            respond("[[]]")
        }

        HttpClient(engine).use { client ->
            assertFailsWith<IllegalStateException> {
                translateGoogleParagraph(client, "Hello", "en", "es")
            }
        }
        assertEquals(4, attempts)
    }

    @Test
    fun cancellationStopsRequestsImmediately() = runTest {
        var attempts = 0
        val engine = MockEngine {
            attempts++
            throw CancellationException("Reader closed")
        }

        HttpClient(engine).use { client ->
            assertFailsWith<CancellationException> {
                translateGoogleParagraph(client, "Hello", "en", "es")
            }
        }
        assertEquals(1, attempts)
    }
}
