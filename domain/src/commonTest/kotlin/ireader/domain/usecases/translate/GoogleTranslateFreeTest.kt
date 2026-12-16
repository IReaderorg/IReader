package ireader.domain.usecases.translate

import ireader.domain.http.DomainHttpResponse
import ireader.domain.http.FakeDomainHttpClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class GoogleTranslateFreeTest {
    @Test
    fun blankSegmentForNonemptyTextIsRetriedInsteadOfDroppingASentence() = runTest {
        var attempts = 0
        val client = FakeDomainHttpClient {
            val reply = if (++attempts == 1) """[[["Hola. ","Hello. "],["","Goodbye."]]]"""
            else """[[["Hola. ","Hello. "],["Adiós.","Goodbye."]]]"""
            DomainHttpResponse(200, bodyText = reply)
        }

        assertEquals("Hola. Adiós.", translateGoogleParagraph(client, "Hello. Goodbye.", "en", "es"))
        assertEquals(2, attempts)
    }

    @Test
    fun oversizedParagraphStaysInPlaceAndPreservesUnicodeAcrossRequests() = runTest {
        val input = listOf("Before", "书".repeat(366) + "📚 next\n" + "章".repeat(490), "", "After")
        val client = FakeDomainHttpClient { request ->
            val text = request.queryParams.getValue("q")
            if (text.encodeToByteArray().size > 1100) DomainHttpResponse(414)
            else DomainHttpResponse(200, bodyText = "[[[${JsonPrimitive(text.uppercase())}]]]")
        }

        val result = translateGoogleParagraphs(client, input, "en", "es") {}

        assertEquals(input.map { it.uppercase() }, result)
        assertTrue(client.requests.all { it.queryParams.getValue("q").encodeToByteArray().size <= 1100 })
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    @Test
    fun collapsedBatchRetriesInParallelWithinTheRequestLimit() = runTest {
        val input = List(8) { "Line $it" }
        var active = 0
        var peak = 0
        val client = FakeDomainHttpClient { request ->
            active++
            peak = maxOf(peak, active)
            delay(100)
            active--
            val query = request.queryParams.getValue("q")
            val text = if ('\n' in query) "Collapsed" else query.uppercase()
            DomainHttpResponse(200, bodyText = "[[[${JsonPrimitive(text)}]]]")
        }

        val result = translateGoogleParagraphs(client, input, "en", "es") {}

        assertEquals(input.map { it.uppercase() }, result)
        assertEquals(300L, testScheduler.currentTime)
        assertEquals(4, peak)
    }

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
