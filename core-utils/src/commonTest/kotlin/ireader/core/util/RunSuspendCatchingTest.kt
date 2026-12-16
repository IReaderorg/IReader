package ireader.core.util

import kotlinx.coroutines.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class RunSuspendCatchingTest {

    @Test
    fun `returns success value when block succeeds`() {
        val result = runSuspendCatching { 42 }
        assertEquals(42, result.getOrNull())
    }

    @Test
    fun `wraps non-cancellation throwable into failure`() {
        val result = runSuspendCatching { error("boom") }
        assertTrue(result.isFailure)
        assertEquals("boom", result.exceptionOrNull()?.message)
    }

    @Test
    fun `rethrows CancellationException without swallowing it`() {
        assertFailsWith<CancellationException> {
            runSuspendCatching { throw CancellationException("cancelled") }
        }
    }
}
