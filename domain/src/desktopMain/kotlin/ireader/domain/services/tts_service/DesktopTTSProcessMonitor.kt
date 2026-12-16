package ireader.domain.services.tts_service

import ireader.core.log.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/**
 * Monitors child TTS processes (Kokoro & directly tracked processes), enforces concurrency limits,
 * and runs periodic zombie-process cleanup.
 */
internal class DesktopTTSProcessMonitor(
    private val processTracker: ProcessTracker,
    private val isKokoroAvailable: () -> Boolean,
    private val kokoroProcessCount: () -> Int,
    private val maxConcurrentProcesses: () -> Int,
) {
    private var cleanupJob: Job? = null

    fun startPeriodicCleanup(
        scope: CoroutineScope,
        interval: Duration = 5.minutes,
    ) {
        cleanupJob?.cancel()
        cleanupJob = scope.launch {
            Log.info { "Starting process cleanup task (runs every $interval)" }
            while (true) {
                try {
                    delay(interval)
                    logEngineProcessStatus()
                    processTracker.logStatus()
                    val zombieCount = processTracker.cleanupZombieProcesses()
                    if (zombieCount > 0) {
                        Log.warn { "Cleaned up $zombieCount zombie processes during periodic cleanup" }
                    }
                    enforceProcessLimits()
                } catch (e: CancellationException) {
                    Log.info { "Process cleanup task cancelled" }
                    throw e
                } catch (e: Exception) {
                    Log.error { "Error during process cleanup: ${e.message}" }
                }
            }
        }
    }

    fun stop() {
        cleanupJob?.cancel()
        cleanupJob = null
    }

    fun logEngineProcessStatus() {
        try {
            val kokoroCount = if (isKokoroAvailable()) kokoroProcessCount() else 0
            if (kokoroCount > 0) {
                Log.info { "TTS Engine processes: Kokoro=$kokoroCount" }
            }
        } catch (e: Exception) {
            Log.error { "Error logging engine process status: ${e.message}" }
        }
    }

    fun enforceProcessLimits(): Boolean {
        return try {
            if (isKokoroAvailable()) {
                val maxProcesses = maxConcurrentProcesses()
                val currentCount = kokoroProcessCount()
                if (currentCount > maxProcesses) {
                    Log.warn { "Kokoro process count ($currentCount) exceeds limit ($maxProcesses)" }
                    return false
                }
            }
            true
        } catch (e: Exception) {
            Log.error { "Error enforcing process limits: ${e.message}" }
            true
        }
    }

    fun getTotalActiveProcessCount(): Int {
        var total = 0
        try {
            if (isKokoroAvailable()) {
                total += kokoroProcessCount()
            }
            total += processTracker.getActiveProcessCount()
        } catch (e: Exception) {
            Log.error { "Error getting total process count: ${e.message}" }
        }
        return total
    }

    fun getProcessStatistics(): Map<String, Int> {
        val stats = mutableMapOf<String, Int>()
        try {
            if (isKokoroAvailable()) {
                stats["Kokoro"] = kokoroProcessCount()
            }
            processTracker.getProcessStatistics().forEach { (engine, count) ->
                stats[engine] = stats.getOrDefault(engine, 0) + count
            }
        } catch (e: Exception) {
            Log.error { "Error getting process statistics: ${e.message}" }
        }
        return stats
    }
}
