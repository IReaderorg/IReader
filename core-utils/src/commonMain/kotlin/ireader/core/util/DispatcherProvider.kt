package ireader.core.util

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

/**
 * Injectable coroutine dispatcher abstraction for deterministic unit testing
 * (allows substituting `StandardTestDispatcher` / `UnconfinedTestDispatcher` instead of
 * hardcoding `Dispatchers.IO`, `Dispatchers.Default`, or `Dispatchers.Main`).
 */
interface DispatcherProvider {
    val main: CoroutineDispatcher
    val io: CoroutineDispatcher
    val default: CoroutineDispatcher
    val unconfined: CoroutineDispatcher
}

/**
 * Production [DispatcherProvider] backed by standard `kotlinx.coroutines.Dispatchers`.
 */
object DefaultDispatcherProvider : DispatcherProvider {
    override val main: CoroutineDispatcher
        get() = Dispatchers.Main

    override val io: CoroutineDispatcher
        get() = Dispatchers.IO

    override val default: CoroutineDispatcher
        get() = Dispatchers.Default

    override val unconfined: CoroutineDispatcher
        get() = Dispatchers.Unconfined
}
