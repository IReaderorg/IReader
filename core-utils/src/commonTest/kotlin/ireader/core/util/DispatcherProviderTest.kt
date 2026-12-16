package ireader.core.util

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

private class TestDispatcherProvider(
    private val testDispatcher: CoroutineDispatcher,
) : DispatcherProvider {
    override val main: CoroutineDispatcher = testDispatcher
    override val io: CoroutineDispatcher = testDispatcher
    override val default: CoroutineDispatcher = testDispatcher
    override val unconfined: CoroutineDispatcher = testDispatcher
}

class DispatcherProviderTest {

    @Test
    fun defaultDispatcherProviderExposesNonNullDispatchers() {
        assertNotNull(DefaultDispatcherProvider.io)
        assertNotNull(DefaultDispatcherProvider.default)
        assertNotNull(DefaultDispatcherProvider.unconfined)
    }

    @Test
    fun customDispatcherProviderSupportsDeterministicTesting() = runTest {
        val provider: DispatcherProvider = TestDispatcherProvider(StandardTestDispatcher(testScheduler))
        val value = withContext(provider.io) { "deterministic" }
        assertEquals("deterministic", value)
    }
}
