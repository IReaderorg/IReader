package ireader.presentation.ui.reader.viewmodel

import ireader.core.log.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Serializes the reader's short checkpoint writes, including the one on exit. */
class ReaderScrollManager(
    private val scope: CoroutineScope,
    private val writePosition: suspend (chapterId: Long, position: Long) -> Unit
) {
    private val writes = Mutex()

    fun saveScrollPosition(chapterId: Long, position: Long) {
        // Enter the protected write before disposal can cancel the screen's scope.
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                withContext(NonCancellable) {
                    writes.withLock { writePosition(chapterId, position) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("Failed to save scroll position for chapter $chapterId", e)
            }
        }
    }
}
