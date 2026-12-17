package ireader.desktop.ui

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.reader.ChapterMatch
import ireader.presentation.ui.reader.ReaderMatchEffect
import ireader.presentation.ui.reader.components.SelectableTranslatableText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ReaderMatchComposeTest {
    @Test
    fun nextMatchMovesOffscreenTextIntoViewAndOnlyHighlightsTheActiveOccurrence() = runComposeUiTest {
        val active = mutableStateOf<ChapterMatch?>(null)
        lateinit var list: LazyListState
        setContent {
            MaterialTheme {
                list = rememberLazyListState()
                val match = active.value
                ReaderMatchEffect(list, match)
                LazyColumn(Modifier.height(180.dp), state = list) {
                    items(100) { index ->
                        val paragraph = "Sea and sea $index"
                        SelectableTranslatableText(
                            text = paragraph,
                            modifier = Modifier.height(40.dp),
                            highlight = match?.inFragment(index, 0, paragraph.length)
                        )
                    }
                }
            }
        }
        active.value = ChapterMatch(77, 8..10)
        val hit = onNodeWithText("Sea and sea 77")
        fun spans() = hit.assertIsDisplayed().fetchSemanticsNode().config[SemanticsProperties.Text].single().spanStyles
        assertEquals(8, spans().single().start)
        assertEquals(11, spans().single().end)
        active.value = ChapterMatch(77, 0..2)
        assertEquals(0, spans().single().start)
        active.value = null
        assertTrue(spans().isEmpty())
        active.value = ChapterMatch(0, 0..2)
        onNodeWithText("Sea and sea 0").assertIsDisplayed()
    }

    @Test
    fun aHitNearTheEndOfATallParagraphScrollsTheLineIntoView() = runComposeUiTest {
        val active = mutableStateOf<ChapterMatch?>(null)
        val text = "A long line\n".repeat(60) + "Ferry"
        lateinit var list: LazyListState
        setContent {
            MaterialTheme {
                list = rememberLazyListState()
                val match = active.value
                ReaderMatchEffect(list, match)
                LazyColumn(Modifier.height(180.dp), state = list) {
                    item { SelectableTranslatableText(text = text, highlight = match?.range) }
                }
            }
        }
        runOnIdle { active.value = ChapterMatch(0, text.length - 5 until text.length) }
        waitForIdle()
        mainClock.advanceTimeBy(1000)
        runOnIdle { assertTrue(list.firstVisibleItemScrollOffset > 500) }
    }
}
