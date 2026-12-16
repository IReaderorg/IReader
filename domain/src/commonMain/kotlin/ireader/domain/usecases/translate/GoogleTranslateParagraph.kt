package ireader.domain.usecases.translate

import ireader.domain.http.DomainHttpClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive

private const val MAX_RETRIES = 3
private const val MAX_BATCH_BYTES = 1100 // Leave room for percent encoding in the GET URL.

internal suspend fun translateGoogleParagraphs(
    client: DomainHttpClient,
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
    suspend fun translate(text: String) = limit.withPermit {
        translateGoogleParagraph(client, text, source, target)
    }

    val results = texts.toMutableList()
    val requests = groups.map { indices ->
        async {
            val translated = translate(indices.joinToString("\n") { texts[it] })
            val lines = if (indices.size == 1) listOf(translated) else translated.lines()
            // If the service collapses line breaks, retry separately using the same request limit.
            if (lines.size == indices.size && lines.none { it.isBlank() }) lines
            else indices.map { async { translate(texts[it]) } }.awaitAll()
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
    client: DomainHttpClient,
    text: String,
    source: String,
    target: String,
): String {
    if (text.isBlank()) return text
    val bytes = text.encodeToByteArray()
    if (bytes.size <= MAX_BATCH_BYTES) return translateChunk(client, text, source, target)

    // A single paragraph can exceed the URL budget. Prefer word or sentence boundaries,
    // keeping whitespace locally because the service may trim the ends of each request.
    return buildString {
        var start = 0
        while (start < bytes.size) {
            var end = minOf(start + MAX_BATCH_BYTES, bytes.size)
            while (end < bytes.size && bytes[end].toInt() and 0xc0 == 0x80) end--
            val chunk = bytes.decodeToString(start, end)
            val boundary = chunk.indexOfLast { it.isWhitespace() || it in ".!?。！？" } + 1
            val part = if (end < bytes.size && boundary > chunk.length / 2) chunk.take(boundary) else chunk
            val content = part.trim()
            append(part.takeWhile { it.isWhitespace() })
            if (content.isNotEmpty()) {
                append(translateChunk(client, content, source, target))
                append(part.takeLastWhile { it.isWhitespace() })
            }
            start += part.encodeToByteArray().size
        }
    }
}

private suspend fun translateChunk(
    client: DomainHttpClient,
    text: String,
    source: String,
    target: String,
): String {
    suspend fun request(): String {
        val response = client.getText(
            url = "https://translate.googleapis.com/translate_a/single",
            queryParams = mapOf(
                "client" to "gtx",
                "sl" to source,
                "tl" to target,
                "dt" to "t",
                "q" to text,
            ),
        )
        check(response.isSuccess) { "Google Translate HTTP ${response.statusCode}" }

        val segments = Json.parseToJsonElement(response.bodyText).jsonArray.firstOrNull()?.jsonArray
        val translation = segments.orEmpty().joinToString("") { segment ->
            val fields = segment.jsonArray
            val value = fields.first().jsonPrimitive
            val original = fields.getOrNull(1)?.jsonPrimitive?.contentOrNull
            check(value.isString && (value.content.isNotBlank() || original.isNullOrBlank())) {
                "Google Translate returned an incomplete translation"
            }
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
