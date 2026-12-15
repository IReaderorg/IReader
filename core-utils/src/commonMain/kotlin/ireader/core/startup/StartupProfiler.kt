package ireader.core.startup

import ireader.core.log.Log
import ireader.core.time.currentTimeMillis

/**
 * Startup profiler to measure and identify slow initialization phases.
 * 
 * Usage:
 * ```kotlin
 * StartupProfiler.start()
 * StartupProfiler.mark("koin_init")
 * // ... koin initialization
 * StartupProfiler.mark("database_init")
 * // ... database initialization
 * StartupProfiler.finish()
 * StartupProfiler.printReport()
 * ```
 */
object StartupProfiler {
    private const val TAG = "StartupProfiler"
    
    private var startTime: Long = 0
    private var lastMarkTime: Long = 0
    private val marks = mutableListOf<Mark>()
    private var isEnabled = false // Opt-in for debug profiling only
    
    data class Mark(
        val name: String,
        val timestamp: Long,
        val durationFromStart: Long,
        val durationFromLastMark: Long
    )
    
    /**
     * Start profiling. Call this at the very beginning of Application.onCreate()
     */
    fun start() {
        if (!isEnabled) return
        startTime = currentTimeMillis()
        lastMarkTime = startTime
        marks.clear()
        Log.debug { "$TAG: === Startup Profiling Started ===" }
    }
    
    /**
     * Mark a checkpoint in the startup process.
     */
    fun mark(name: String) {
        if (!isEnabled || startTime == 0L) return
        
        val now = currentTimeMillis()
        val fromStart = now - startTime
        val fromLast = now - lastMarkTime
        
        marks.add(Mark(name, now, fromStart, fromLast))
        lastMarkTime = now
        
        Log.debug { "$TAG: [$name] +${fromLast}ms (total: ${fromStart}ms)" }
    }
    
    /**
     * Mark the end of startup.
     */
    fun finish() {
        mark("startup_complete")
    }
    
    /**
     * Get total startup time in milliseconds.
     */
    fun getTotalStartupTime(): Long {
        return if (marks.isNotEmpty()) {
            marks.last().durationFromStart
        } else {
            0
        }
    }
    
    /**
     * Get the slowest phase.
     */
    fun getSlowestPhase(): Mark? {
        return marks.maxByOrNull { it.durationFromLastMark }
    }
    
    /**
     * Print a detailed report of startup timing.
     */
    fun printReport() {
        if (!isEnabled || marks.isEmpty()) return
        
        val totalTime = getTotalStartupTime()
        val slowest = getSlowestPhase()
        
        val report = buildString {
            appendLine("$TAG: ===========================================")
            appendLine("$TAG: === STARTUP PROFILE REPORT ===")
            appendLine("$TAG: Total startup time: ${totalTime}ms")
            appendLine("$TAG: ===========================================")
            appendLine("$TAG: Phase breakdown:")
            marks.forEach { mark ->
                val percentage = if (totalTime > 0) {
                    (mark.durationFromLastMark * 100 / totalTime).toInt()
                } else 0
                val bar = "█".repeat((percentage / 5).coerceIn(0, 20))
                appendLine("$TAG:   ${mark.name.padEnd(25)} ${mark.durationFromLastMark.toString().padStart(5)}ms ($percentage%) $bar")
            }
            appendLine("$TAG: ===========================================")
            slowest?.let {
                appendLine("$TAG: SLOWEST PHASE: ${it.name} (${it.durationFromLastMark}ms)")
            }
            when {
                totalTime > 5000 -> appendLine("$TAG: WARNING: Startup time exceeds 5 seconds!")
                totalTime > 3000 -> appendLine("$TAG: WARNING: Startup time exceeds 3 seconds target")
                else -> appendLine("$TAG: Startup time within acceptable range")
            }
            append("$TAG: ===========================================")
        }
        Log.debug { report }
    }
    
    /**
     * Get marks for programmatic analysis.
     */
    fun getMarks(): List<Mark> = marks.toList()
    
    /**
     * Enable or disable profiling.
     */
    fun setEnabled(enabled: Boolean) {
        isEnabled = enabled
    }
    
    /**
     * Reset the profiler.
     */
    fun reset() {
        startTime = 0
        lastMarkTime = 0
        marks.clear()
    }
}
