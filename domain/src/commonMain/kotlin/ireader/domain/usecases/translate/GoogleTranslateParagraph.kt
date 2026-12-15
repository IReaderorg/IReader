package ireader.domain.usecases.translate

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive

private const val MAX_RETRIES = 3

internal suspend fun translateGoogleParagraph(
    client: HttpClient,
    text: String,
    source: String,
    target: String,
): String {
    if (text.isBlank()) return text

    suspend fun request(): String {
        val response = client.get("https://translate.googleapis.com/translate_a/single") {
            parameter("client", "gtx")
            parameter("sl", source)
            parameter("tl", target)
            parameter("dt", "t")
            parameter("q", text)
        }
        check(response.status.isSuccess()) { "Google Translate HTTP ${response.status.value}" }

        val segments = Json.parseToJsonElement(response.bodyAsText()).jsonArray.firstOrNull()?.jsonArray
        val translation = segments.orEmpty().joinToString("") { segment ->
            val value = segment.jsonArray.first().jsonPrimitive
            check(value.isString) { "Google Translate returned an incomplete translation" }
            value.content
        }
        check(translation.isNotBlank()) { "Google Translate returned an empty translation" }
        return translation
    }

    repeat(MAX_RETRIES) { retry ->
        try {
            return request()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val backoff = if (e.message?.contains("429") == true) 600L else 300L
            delay(backoff * (retry + 1))
        }
    }
    // Let the final failure reach the engine's error callback instead of saving the original text.
    return request()
}
