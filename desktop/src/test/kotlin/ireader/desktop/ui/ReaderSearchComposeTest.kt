package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.clear_search
import ireader.i18n.resources.close
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.component.components.ReaderSearchField
import ireader.presentation.ui.home.history.HistoryTopAppBar
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ReaderSearchComposeTest {
    @Test
    fun clearKeepsFocusAndDoesNotEchoAnExternalQuery() = runComposeUiTest {
        val strings = LocalizeHelper()
        val query = mutableStateOf("")
        val changes = mutableListOf<String>()
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    Box(Modifier.width(216.dp)) {
                        ReaderSearchField(
                            query = query.value,
                            onValueChange = {
                                changes.add(it)
                                query.value = it
                            },
                            onConfirm = {}
                        )
                    }
                }
            }
        }
        val search = onNode(hasSetTextAction())
        search.assertIsFocused().performTextInput("Night")
        val clear = onNodeWithContentDescription(strings.localize(Res.string.clear_search))
        clear.assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
        search.assertIsFocused().performTextInput("星")
        waitForIdle()
        assertEquals(listOf("Night", "", "星"), changes)
        query.value = "Atlas"
        assertEquals("Atlas", search.fetchSemanticsNode().config[SemanticsProperties.EditableText].text)
        search.performTextInput(" 2")
        waitForIdle()
        assertEquals(listOf("Night", "", "星", "Atlas 2"), changes)
    }

    @Test
    fun keyboardAndImeSearchSubmitOnceWithTheLatestText() = runComposeUiTest {
        val query = mutableStateOf("")
        val submissions = mutableListOf<String>()
        setContent {
            MaterialTheme {
                ReaderSearchField(
                    query = query.value,
                    onValueChange = { query.value = it },
                    onConfirm = { submissions.add(query.value) },
                    hint = "Book title"
                )
            }
        }
        val search = onNode(hasSetTextAction())
        search.performTextInput("Sky")
        search.performImeAction()
        search.performTextInput("line")
        search.performKeyInput { pressKey(Key.Enter) }
        assertEquals(listOf("Sky", "Skyline"), submissions)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun historyOpensFocusedAndKeepsClearSeparateFromBack() = runComposeUiTest {
        val strings = LocalizeHelper()
        val query = mutableStateOf("Atlas")
        var cleared = 0
        var closed = 0
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    Box(Modifier.width(320.dp)) {
                        HistoryTopAppBar(
                            searchMode = true,
                            searchQuery = query.value,
                            onSearchModeChange = { closed++ },
                            onSearchQueryChange = { query.value = it },
                            focusRequester = remember { FocusRequester() },
                            onClearClick = {
                                cleared++
                                query.value = ""
                            },
                            groupByNovel = false, onToggleGroupByNovel = {},
                            dateFilter = null, onDateFilterChange = {},
                            onClearAll = {}, hasHistory = true
                        )
                    }
                }
            }
        }
        val search = onNode(hasSetTextAction()).assertIsFocused()
        onNodeWithContentDescription(strings.localize(Res.string.clear_search)).performClick()
        search.assertIsFocused()
        assertEquals("", query.value)
        assertEquals(1, cleared)
        assertEquals(0, closed)
        onNodeWithContentDescription(strings.localize(Res.string.close)).performClick()
        assertEquals(1, closed)
    }
}
