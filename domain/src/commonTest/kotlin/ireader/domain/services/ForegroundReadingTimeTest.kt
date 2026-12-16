package ireader.domain.services

import kotlin.test.Test
import kotlin.test.assertEquals

class ForegroundReadingTimeTest {
    @Test
    fun excludesBackgroundAndCreditsOnlyNewMinutesAcrossPauses() {
        var now = 0L
        val time = ForegroundReadingTime { now }
        now += 30_000
        time.resume()
        now += 30_000
        assertEquals(0L, time.takeMinutes())
        time.pause()
        assertEquals(1L, time.takeMinutes(flush = true))
        now += 900_000
        time.pause()
        assertEquals(30_000L, time.elapsedMillis)
        assertEquals(0L, time.takeMinutes(flush = true))
        time.resume()
        now += 20_000
        time.resume()
        now += 10_000
        assertEquals(60_000L, time.elapsedMillis)
        assertEquals(0L, time.takeMinutes())
        now += 60_050
        assertEquals(1L, time.takeMinutes())
        time.pause()
        assertEquals(0L, time.takeMinutes(flush = true))
    }
}
