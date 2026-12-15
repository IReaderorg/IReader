package ireader.domain.usecases.translate

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive

private const val MAX_RETRIES = 3
private const val MAX_BATCH_BYTES = 1100 // Leave room for percent encoding in the GET URL.

internal suspend fun translateGoogleParagraphs(
    client: HttpClient,
    texts: List<String>,
    source: String,
    target: String,
    onProgress: (Int) -> Unit,
): List<String> = coroutineScope {
    val groups = mutableListOf<MutableList<Int>>()
    var bytes = 0
    texts.forEachIndexed { index, text ->
        if (text.isBlank()) return@forEachIndexed
        val length = text.encodeToByteArray().size + 1
        val multiLine = '\n' in text || '\r' in text
        if (groups.isEmpty() || groups.last().size >= 8 || bytes + length > MAX_BATCH_BYTES || multiLine) {
            groups.add(mutableListOf())
            bytes = 0
        }
        groups.last().add(index)
        bytes = if (multiLine) MAX_BATCH_BYTES else bytes + length
    }

    val limit = Semaphore(4)
    val results = texts.toMutableList()
    val requests = groups.map { indices ->
        async {
            limit.withPermit {
                val joined = indices.joinToString("\n") { texts[it] }
                val translated = translateGoogleParagraph(client, joined, source, target)
                val lines = if (indices.size == 1) listOf(translated) else translated.lines()
                // A translation service can collapse line breaks. Never guess which line belongs where.
                if (lines.size == indices.size && lines.none { it.isBlank() }) lines
                else indices.map { translateGoogleParagraph(client, texts[it], source, target) }
            }
        }
    }
    var done = texts.count { it.isBlank() }
    requests.forEachIndexed { group, request ->
        val lines = request.await()
        groups[group].forEachIndexed { line, index -> results[index] = lines[line] }
        done += lines.size
        onProgress(done * 100 / texts.size)
    }
    if (groups.isEmpty()) onProgress(100)
    results
}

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
