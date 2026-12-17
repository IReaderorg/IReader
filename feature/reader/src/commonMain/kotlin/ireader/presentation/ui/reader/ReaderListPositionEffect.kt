package ireader.presentation.ui.reader

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first

/** Read live offsets outside composition and flush the last position when the page leaves. */
@Composable
fun ReaderListPositionEffect(
    list: LazyListState,
    chapterId: Long,
    initialIndex: Int,
    initialOffset: Int,
    startAtEnd: Boolean = false,
    onRestore: () -> Unit = {},
    onSave: (chapterId: Long, index: Int, offset: Int) -> Unit
) = key(list, chapterId) {
    val restore by rememberUpdatedState(onRestore)
    val save by rememberUpdatedState(onSave)
    val position = remember { ChapterPosition() }
    fun checkpoint() {
        if (!position.restored || list.layoutInfo.totalItemsCount == 0) return
        val index = list.firstVisibleItemIndex
        val offset = list.firstVisibleItemScrollOffset
        if (index == position.index && offset == position.offset) return
        position.index = index
        position.offset = offset
        save(chapterId, index, offset)
    }
    DisposableEffect(Unit) {
        // Flush before the incoming chapter reuses this list and moves the viewport.
        onDispose { checkpoint() }
    }
    LaunchedEffect(Unit) {
        val count = snapshotFlow { list.layoutInfo.totalItemsCount }.first { it > 0 }
        if (startAtEnd) {
            list.scrollToItem(count - 1)
        } else {
            list.scrollToItem(initialIndex.coerceIn(0, count - 1), initialOffset.coerceAtLeast(0))
        }
        position.restored = true
        restore()
        snapshotFlow {
            if (list.isScrollInProgress || list.layoutInfo.totalItemsCount == 0) null
            else list.firstVisibleItemIndex to list.firstVisibleItemScrollOffset
        }.collectLatest { settled ->
            if (settled != null) {
                delay(300)
                checkpoint()
            }
        }
    }
}

private class ChapterPosition {
    var restored = false
    var index = -1
    var offset = -1
}
