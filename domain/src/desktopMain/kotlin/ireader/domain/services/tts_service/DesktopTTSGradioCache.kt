package ireader.domain.services.tts_service

import ireader.core.log.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

/**
 * Thread-safe bounded cache and background prefetcher for Gradio TTS paragraph audio.
 *
 * Evicts highest-index (newest) entries first when exceeding [maxCacheSizeBytes] so earlier
 * paragraphs remain available for instant rewind.
 */
internal class DesktopTTSGradioCache(
    private val maxCacheSizeBytes: Long = DEFAULT_MAX_CACHE_BYTES,
    private val prefetchCount: Int = DEFAULT_PREFETCH_COUNT,
) {
    private val audioCache = ConcurrentHashMap<Int, ByteArray>()
    private val prefetchingParagraphs = ConcurrentHashMap.newKeySet<Int>()

    fun getSizeBytes(): Long = audioCache.values.sumOf { it.size.toLong() }

    fun get(paragraph: Int): ByteArray? = audioCache[paragraph]

    fun remove(paragraph: Int): ByteArray? = audioCache.remove(paragraph)

    fun put(paragraph: Int, audioData: ByteArray, onStateChanged: () -> Unit = {}) {
        audioCache[paragraph] = audioData

        var currentSize = getSizeBytes()
        if (currentSize > maxCacheSizeBytes) {
            val targetSize = (maxCacheSizeBytes * EVICTION_TARGET_RATIO).toLong()
            val sortedKeys = audioCache.keys().toList().sortedDescending()
            for (key in sortedKeys) {
                if (key == paragraph) continue
                if (currentSize <= targetSize) break
                val removed = audioCache.remove(key)
                if (removed != null) {
                    currentSize -= removed.size
                    Log.debug { "Evicted paragraph $key from Gradio cache (${removed.size} bytes)" }
                }
            }
        }
        onStateChanged()
    }

    fun clear() {
        audioCache.clear()
        prefetchingParagraphs.clear()
    }

    fun count(): Int = audioCache.size

    fun cachedIndices(): Set<Int> = audioCache.keys().toList().toSet()

    fun prefetchingIndices(): Set<Int> = prefetchingParagraphs.toSet()

    fun isCached(paragraph: Int): Boolean = audioCache.containsKey(paragraph)

    fun isPrefetching(paragraph: Int): Boolean = prefetchingParagraphs.contains(paragraph)

    fun syncToState(state: DesktopTTSState) {
        state.setCachedParagraphs(cachedIndices())
        state.setLoadingParagraphs(prefetchingIndices())
        state.setCacheSizeBytes(getSizeBytes())
    }

    fun startPrefetching(
        currentParagraph: Int,
        content: List<String>,
        scope: CoroutineScope,
        isPlaying: () -> Boolean,
        generateAudio: suspend (String) -> ByteArray?,
        onStateChanged: () -> Unit,
    ) {
        Log.info {
            "Starting prefetch from paragraph ${currentParagraph + 1}, " +
                "cache size: ${audioCache.size}, cache bytes: ${getSizeBytes() / 1024}KB"
        }
        onStateChanged()

        for (i in 1..prefetchCount) {
            val nextParagraph = currentParagraph + i
            if (nextParagraph >= content.size) continue
            if (audioCache.containsKey(nextParagraph)) continue
            if (!prefetchingParagraphs.add(nextParagraph)) continue

            onStateChanged()
            val text = content.getOrNull(nextParagraph)
            if (text.isNullOrBlank()) {
                prefetchingParagraphs.remove(nextParagraph)
                onStateChanged()
                continue
            }

            scope.launch {
                try {
                    if (!isPlaying()) return@launch
                    Log.info { "PREFETCH START: paragraph $nextParagraph" }
                    val audioData = generateAudio(text)
                    if (audioData != null) {
                        put(nextParagraph, audioData, onStateChanged)
                        Log.info { "PREFETCH DONE: paragraph $nextParagraph (${audioData.size} bytes)" }
                    } else {
                        Log.warn { "PREFETCH FAILED: paragraph $nextParagraph returned null" }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.warn { "PREFETCH ERROR: paragraph $nextParagraph - ${e.message}" }
                } finally {
                    prefetchingParagraphs.remove(nextParagraph)
                    onStateChanged()
                }
            }
        }
    }

    suspend fun ensureParagraphCached(
        paragraph: Int,
        content: List<String>,
        generateAudio: (suspend (String) -> ByteArray?)?,
        onStateChanged: () -> Unit = {},
    ): Boolean {
        if (paragraph >= content.size) return true
        val text = content.getOrNull(paragraph) ?: return true
        if (text.isBlank()) return true
        if (audioCache.containsKey(paragraph)) return true

        var attempts = 0
        while (attempts < MAX_WAIT_ATTEMPTS) {
            if (audioCache.containsKey(paragraph)) return true
            if (!prefetchingParagraphs.contains(paragraph)) break
            delay(WAIT_POLL_MS)
            attempts++
        }

        if (!audioCache.containsKey(paragraph)) {
            val generator = generateAudio ?: return false
            try {
                Log.info { "Urgently fetching paragraph $paragraph" }
                val audioData = generator(text)
                if (audioData != null) {
                    put(paragraph, audioData, onStateChanged)
                    return true
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error { "Failed to fetch paragraph $paragraph: ${e.message}" }
            }
        }

        return audioCache.containsKey(paragraph)
    }

    companion object {
        const val DEFAULT_MAX_CACHE_BYTES: Long = 50 * 1024 * 1024L
        const val DEFAULT_PREFETCH_COUNT: Int = 3
        private const val EVICTION_TARGET_RATIO: Double = 0.8
        private const val MAX_WAIT_ATTEMPTS: Int = 50
        private const val WAIT_POLL_MS: Long = 100L
    }
}
