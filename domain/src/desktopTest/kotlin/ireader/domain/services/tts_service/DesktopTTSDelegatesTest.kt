package ireader.domain.services.tts_service

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DesktopTTSDelegatesTest {

    @Test
    fun gradioCacheEvictsHighestParagraphIndicesWhenExceedingLimit() {
        val cache = DesktopTTSGradioCache(maxCacheSizeBytes = 100L)

        cache.put(1, ByteArray(40) { 1 })
        cache.put(2, ByteArray(40) { 2 })
        // Total = 80 <= 100
        assertEquals(80L, cache.getSizeBytes())
        assertTrue(cache.isCached(1))
        assertTrue(cache.isCached(2))

        // Adding paragraph 0 pushes size to 120 > 100 -> evicts newest (index 2) first,
        // keeping earlier paragraph 1 and newly inserted paragraph 0.
        cache.put(0, ByteArray(40) { 0 })
        assertTrue(cache.isCached(0))
        assertTrue(cache.isCached(1))
        assertFalse(cache.isCached(2))
        assertEquals(80L, cache.getSizeBytes())
    }

    @Test
    fun gradioCacheEnsureParagraphCachedFetchesAndStoresOnMiss() = runTest {
        val cache = DesktopTTSGradioCache()
        val content = listOf("First paragraph", "Second paragraph")
        val payload = byteArrayOf(10, 20, 30)

        val cached = cache.ensureParagraphCached(
            paragraph = 1,
            content = content,
            generateAudio = { text ->
                assertEquals("Second paragraph", text)
                payload
            },
        )

        assertTrue(cached)
        assertContentEquals(payload, cache.get(1))
        assertEquals(3L, cache.getSizeBytes())

        cache.clear()
        assertEquals(0, cache.count())
        assertNull(cache.get(1))
    }

    @Test
    fun gradioCacheSkipsBlankOrOutOfRangeParagraphs() = runTest {
        val cache = DesktopTTSGradioCache()
        var called = false

        assertTrue(cache.ensureParagraphCached(0, listOf("   "), generateAudio = { called = true; byteArrayOf() }))
        assertTrue(cache.ensureParagraphCached(5, listOf("Hi"), generateAudio = { called = true; byteArrayOf() }))
        assertFalse(called)
    }

    @Test
    fun processMonitorAggregatesKokoroAndTrackerCounts() {
        val tracker = ProcessTracker()
        val monitor = DesktopTTSProcessMonitor(
            processTracker = tracker,
            isKokoroAvailable = { true },
            kokoroProcessCount = { 3 },
            maxConcurrentProcesses = { 2 },
        )

        assertEquals(3, monitor.getTotalActiveProcessCount())
        assertEquals(3, monitor.getProcessStatistics()["Kokoro"])
        assertFalse(monitor.enforceProcessLimits())
    }

    @Test
    fun processMonitorIgnoresKokoroWhenUnavailable() {
        val tracker = ProcessTracker()
        val monitor = DesktopTTSProcessMonitor(
            processTracker = tracker,
            isKokoroAvailable = { false },
            kokoroProcessCount = { 5 },
            maxConcurrentProcesses = { 2 },
        )

        assertEquals(0, monitor.getTotalActiveProcessCount())
        assertNull(monitor.getProcessStatistics()["Kokoro"])
        assertTrue(monitor.enforceProcessLimits())
    }
}
