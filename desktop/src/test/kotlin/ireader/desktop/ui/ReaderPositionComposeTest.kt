package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.reader.ReaderListPositionEffect
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalTestApi::class)
class ReaderPositionComposeTest {
    @Test
    fun deferredRestoreUsesTheLatestCallbackOnce() = runComposeUiTest {
        val count = mutableIntStateOf(0)
        val restores = mutableListOf<String>()
        val restore = mutableStateOf<() -> Unit>({ restores += "old" })
        setContent {
            val list = rememberLazyListState()
            ReaderListPositionEffect(
                list = list, chapterId = 9, initialIndex = 3, initialOffset = 7,
                onRestore = restore.value,
                onSave = { _, _, _ -> }
            )
            LazyColumn(Modifier.height(160.dp), state = list) {
                items(count.intValue) { Box(Modifier.height(40.dp)) }
            }
        }
        restore.value = { restores += "current" }
        waitForIdle()
        count.intValue = 20
        mainClock.advanceTimeBy(64)
        runOnIdle { assertEquals(listOf("current"), restores) }
    }

    @Test
    fun waitsForContentThenRestoresPromptlyAndSavesOnlySettledScrolls() = runComposeUiTest {
        val count = mutableIntStateOf(0)
        val visible = mutableStateOf(true)
        val saves = mutableListOf<Triple<Long, Int, Int>>()
        lateinit var list: LazyListState
        lateinit var scope: CoroutineScope
        var renders = 0
        setContent {
            if (visible.value) {
                scope = rememberCoroutineScope()
                list = rememberLazyListState()
                ReaderListPositionEffect(
                    list = list, chapterId = 9, initialIndex = 3, initialOffset = 7,
                    onSave = { id, index, offset -> saves += Triple(id, index, offset) }
                )
                SideEffect { renders++ }
                LazyColumn(Modifier.height(160.dp), state = list) {
                    items(count.intValue) { Box(Modifier.height(40.dp)) }
                }
            }
        }
        runOnIdle { assertTrue(saves.isEmpty()) }
        count.intValue = 1000
        mainClock.advanceTimeBy(64)
        runOnIdle {
            assertEquals(3, list.firstVisibleItemIndex)
            assertEquals(7, list.firstVisibleItemScrollOffset)
            saves.clear()
        }
        val baseline = renders
        val resume = CompletableDeferred<Unit>()
        runOnIdle {
            scope.launch {
                list.scroll {
                    scrollBy(85f)
                    resume.await()
                    scrollBy(42f)
                }
            }
        }
        mainClock.advanceTimeBy(600)
        runOnIdle {
            assertTrue(list.isScrollInProgress)
            assertTrue(saves.isEmpty())
            resume.complete(Unit)
        }
        waitForIdle()
        mainClock.advanceTimeBy(600)
        runOnIdle {
            assertEquals(6, list.firstVisibleItemIndex)
            assertEquals(14, list.firstVisibleItemScrollOffset)
            assertEquals(listOf(Triple(9L, 6, 14)), saves)
            assertEquals(baseline, renders, "Scrolling should not recompose the reader route")
            scope.launch { list.scrollToItem(0, 0) }
        }
        waitForIdle()
        visible.value = false
        runOnIdle { assertEquals(listOf(Triple(9L, 6, 14), Triple(9L, 0, 0)), saves) }
    }

    @Test
    fun changingChaptersFlushesTheOldPositionWithoutApplyingItToTheNextChapter() = runComposeUiTest {
        val chapter = mutableLongStateOf(1L)
        val saves = mutableListOf<Triple<Long, Int, Int>>()
        lateinit var list: LazyListState
        lateinit var scope: CoroutineScope
        setContent {
            scope = rememberCoroutineScope()
            list = rememberLazyListState()
            val id = chapter.longValue
            ReaderListPositionEffect(
                list, id, initialIndex = 0, initialOffset = 0, startAtEnd = id == 3L,
                onSave = { savedId, index, offset ->
                    assertEquals(id, savedId)
                    saves += Triple(savedId, index, offset)
                }
            )
            LazyColumn(Modifier.height(160.dp), state = list) {
                items(if (id == 3L) 75 else 50, key = { "$id-$it" }) { Box(Modifier.height(40.dp)) }
            }
        }
        runOnIdle { scope.launch { list.scrollToItem(17, 13) } }
        runOnIdle { chapter.longValue = 2L }
        mainClock.advanceTimeBy(64)
        runOnIdle {
            assertTrue(Triple(1L, 17, 13) in saves, saves.toString())
            assertEquals(0, list.firstVisibleItemIndex)
            assertEquals(0, list.firstVisibleItemScrollOffset)
            chapter.longValue = 3L
        }
        mainClock.advanceTimeBy(64)
        runOnIdle {
            assertTrue(Triple(2L, 0, 0) in saves, saves.toString())
            assertEquals(71, list.firstVisibleItemIndex)
        }
    }

    @Test
    fun leavingMidDragFlushesExactlyOnce() = runComposeUiTest {
        val visible = mutableStateOf(true)
        val saved = mutableListOf<Pair<Int, Int>>()
        lateinit var scope: CoroutineScope
        lateinit var list: LazyListState
        setContent {
            if (visible.value) {
                scope = rememberCoroutineScope()
                list = rememberLazyListState()
                ReaderListPositionEffect(list, 1, 0, 0) { _, index, offset -> saved += index to offset }
                LazyColumn(Modifier.height(160.dp), state = list) {
                    items(100) { Box(Modifier.height(40.dp)) }
                }
            }
        }
        runOnIdle {
            saved.clear()
            scope.launch {
                list.scroll {
                    scrollBy(217f)
                    kotlinx.coroutines.awaitCancellation()
                }
            }
        }
        runOnIdle {
            assertTrue(list.isScrollInProgress)
            visible.value = false
        }
        runOnIdle { assertEquals(listOf(5 to 17), saved) }
    }
}
