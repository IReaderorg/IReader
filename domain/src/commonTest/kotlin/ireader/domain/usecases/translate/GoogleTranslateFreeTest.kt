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
