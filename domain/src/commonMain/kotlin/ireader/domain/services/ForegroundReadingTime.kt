package ireader.domain.services

import kotlin.time.TimeSource

/** Owned by the screen on Main. Only resumed intervals advance this clock. */
class ForegroundReadingTime(private val now: () -> Long) {
    constructor() : this(TimeSource.Monotonic.markNow().let { start ->
        { start.elapsedNow().inWholeMilliseconds }
    })

    private var started: Long? = null
    private var accumulated = 0L
    private var creditedMinutes = 0L

    val elapsedMillis: Long
        get() = accumulated + (started?.let { now() - it } ?: 0L)

    fun resume() {
        if (started == null) started = now()
    }

    fun pause() {
        accumulated = elapsedMillis
        started = null
    }

    // The database stores whole minutes. Round a partial minute only on pause,
    // keeping the five-second minimum and carrying the credit across resumes.
    fun takeMinutes(flush: Boolean = false): Long {
        val elapsed = elapsedMillis
        val total = elapsed / 60_000 + if (flush && elapsed % 60_000 >= 5_000) 1 else 0
        val delta = (total - creditedMinutes).coerceAtLeast(0)
        creditedMinutes += delta
        return delta
    }
}
