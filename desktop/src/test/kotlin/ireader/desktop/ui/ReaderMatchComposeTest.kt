package ireader.desktop.ui

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.translate_action
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.reader.ChapterMatch
import ireader.presentation.ui.reader.ReaderMatchEffect
import ireader.presentation.ui.reader.components.SelectableTranslatableText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ReaderMatchComposeTest {
    @Test
    fun scrollingCancelsTranslationButHoldingTheParagraphOpensItsMenu() = runComposeUiTest {
        val strings = LocalizeHelper()
        val paragraph = "The last ferry"
        var translated: String? = null
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    LazyColumn(Modifier.height(160.dp)) {
                        items(30) { index ->
                            SelectableTranslatableText(
                                text = if (index == 0) paragraph else "Another ferry $index",
                                modifier = Modifier.height(48.dp),
                                selectable = false,
                                paragraphTranslationEnabled = true,
                                onTranslateRequest = { translated = it }
                            )
                        }
                    }
                }
            }
        }
        val text = onNodeWithText(paragraph)
        val action = onNodeWithText(strings.localize(Res.string.translate_action))
        text.performTouchInput {
            down(Offset(16f, 8f))
            moveBy(Offset(0f, 40f))
            up()
        }
        action.assertDoesNotExist()
        mainClock.advanceTimeBy(1000)
        text.performTouchInput { down(Offset(16f, 8f)) }
        mainClock.advanceTimeBy(1000)
        text.performTouchInput { up() }
        action.assertIsDisplayed().performClick()
        runOnIdle { assertEquals(paragraph, translated) }
        action.assertDoesNotExist()
    }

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
