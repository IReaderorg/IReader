package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.home.history.rememberHistoryListState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class HistoryScrollComposeTest {
    @Test
    fun savesOnlyAtRestOrOnExitAndRestoresTheExactPosition() = runComposeUiTest {
        val visible = mutableStateOf(true)
        val saves = mutableListOf<Pair<Int, Int>>()
        lateinit var list: LazyListState
        lateinit var scope: CoroutineScope
        setContent {
            if (visible.value) {
                scope = rememberCoroutineScope()
                val position = saves.lastOrNull() ?: (0 to 0)
                list = rememberHistoryListState(position.first, position.second) { index, offset ->
                    saves.add(index to offset)
                }
                LazyColumn(Modifier.height(160.dp), state = list) {
                    items(100) { Box(Modifier.height(40.dp)) }
                }
            }
        }

        val release = CompletableDeferred<Unit>()
        runOnIdle {
            saves.clear()
            scope.launch {
                list.scroll {
                    scrollBy(85f)
                    release.await()
                    scrollBy(42f)
                }
            }
        }
        runOnIdle {
            assertTrue(list.isScrollInProgress)
            assertTrue(saves.isEmpty())
            release.complete(Unit)
        }
        runOnIdle {
            assertEquals(listOf(3 to 7), saves)
            scope.launch {
                list.scroll {
                    scrollBy(62f)
                    awaitCancellation()
                }
            }
        }
        runOnIdle { visible.value = false }
        runOnIdle {
            assertEquals(4 to 29, saves.last())
            visible.value = true
        }
        runOnIdle {
            assertEquals(4, list.firstVisibleItemIndex)
            assertEquals(29, list.firstVisibleItemScrollOffset)
        }
    }
}
