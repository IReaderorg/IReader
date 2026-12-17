package ireader.desktop.ui

import ireader.presentation.ui.reader.viewmodel.ReaderScrollManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ReaderScrollPersistenceTest {
    @Test
    fun aCheckpointCompletesWhenTheScreenIsDisposedImmediately() = runTest {
        val scope = CoroutineScope(coroutineContext + Job())
        val writes = mutableListOf<Pair<Long, Long>>()
        val manager = ReaderScrollManager(scope) { id, position ->
            if (position == 12L) delay(50)
            writes += id to position
        }
        manager.saveScrollPosition(45, 12)
        manager.saveScrollPosition(45, 0)
        scope.cancel()
        testScheduler.advanceUntilIdle()
        assertEquals(listOf(45L to 12L, 45L to 0L), writes)
    }
}
