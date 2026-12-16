package ireader.domain.usecases.translate

import ireader.domain.http.DomainHttpResponse
import ireader.domain.http.FakeDomainHttpClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class GoogleTranslateFreeTest {
    @Test
    fun mergedResponseFallsBackToSingleParagraphsAndKeepsEmbeddedNewlines() = runTest {
        val client = FakeDomainHttpClient { request ->
            val text = request.queryParams["q"]!!
            val translated = if (text == "One\nTwo") "Merged" else text.uppercase()
            DomainHttpResponse(200, bodyText = "[[[${JsonPrimitive(translated)}]]]")
        }
        val input = listOf("One", "Two", "A\nB", "End")
        assertEquals(input.map { it.uppercase() }, translateGoogleParagraphs(client, input, "en", "es") {})
        assertEquals(5, client.requests.size)
    }

    @Test
    fun shortChapterUsesOneRequestPerEightParagraphs() = runTest {
        val client = FakeDomainHttpClient { request ->
            val text = request.queryParams["q"]!!
            DomainHttpResponse(200, bodyText = "[[[${JsonPrimitive(text.uppercase())}]]]")
        }
        val input = List(80) { "Chapter line $it" }
        assertEquals(input.map { it.uppercase() }, translateGoogleParagraphs(client, input, "en", "es") {})
        assertEquals(10, client.requests.size)
    }

    @Test
    fun shortParagraphsShareRequestsWithoutLosingTheirPosition() = runTest {
        val input = listOf("One", "", "Two", "Three", "Four")
        val progress = mutableListOf<Int>()
        val client = FakeDomainHttpClient { request ->
            val query = request.queryParams["q"]!!
            val json = JsonPrimitive(query.uppercase())
            DomainHttpResponse(200, bodyText = "[[[$json]]]")
        }
        val output = translateGoogleParagraphs(client, input, "en", "es", progress::add)
        assertEquals(input.map { it.uppercase() }, output)
        assertEquals(1, client.requests.size)
        assertEquals(100, progress.last())
    }

    @Test
    fun persistentRateLimitFailsInsteadOfReturningAnUntranslatedParagraph() = runTest {
        var attempts = 0
        val client = FakeDomainHttpClient {
            attempts++
            DomainHttpResponse(429)
        }

        val failure = assertFailsWith<IllegalStateException> {
            translateGoogleParagraph(client, "Hello", "en", "es")
        }
        assertTrue(failure.message.orEmpty().contains("429"))
        assertEquals(4, attempts)
    }

    @Test
    fun incompleteResponseRetriesAndPreservesAllTranslatedSegments() = runTest {
        var attempts = 0
        val client = FakeDomainHttpClient { request ->
            assertEquals("Hello & goodbye", request.queryParams["q"])
            attempts++
            if (attempts == 1) DomainHttpResponse(200, bodyText = """[[["Hola "],[null]]]""")
            else DomainHttpResponse(200, bodyText = """[[["Hola "],["y adiós"]]]""")
        }

        val result = translateGoogleParagraph(client, "Hello & goodbye", "en", "es")
        assertEquals("Hola y adiós", result)
        assertEquals(2, attempts)
    }

    @Test
    fun emptySuccessResponseCannotRetryForever() = runTest {
        var attempts = 0
        val client = FakeDomainHttpClient {
            attempts++
            assertTrue(attempts <= 4, "An empty result must consume a retry")
            DomainHttpResponse(200, bodyText = "[[]]")
        }

        assertFailsWith<IllegalStateException> {
            translateGoogleParagraph(client, "Hello", "en", "es")
        }
        assertEquals(4, attempts)
    }

    @Test
    fun cancellationStopsRequestsImmediately() = runTest {
        var attempts = 0
        val client = FakeDomainHttpClient {
            attempts++
            throw CancellationException("Reader closed")
        }

        assertFailsWith<CancellationException> {
            translateGoogleParagraph(client, "Hello", "en", "es")
        }
        assertEquals(1, attempts)
    }
}
