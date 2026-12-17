package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.clear_search
import ireader.i18n.resources.close_search
import ireader.i18n.resources.next_match
import ireader.i18n.resources.no_matches_found
import ireader.i18n.resources.previous_match
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.reader.components.FindInChapterBar
import ireader.presentation.ui.reader.components.FindInChapterState
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ChapterSearchComposeTest {
    @Test
    fun narrowSearchKeepsTheFieldUsableAndExposesResultActions() = runComposeUiTest {
        val strings = LocalizeHelper()
        val state = mutableStateOf(FindInChapterState())
        var next = 0
        var previous = 0
        var closed = 0
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    Box(Modifier.width(320.dp)) {
                        FindInChapterBar(
                            state = state.value,
                            pageColor = MaterialTheme.colorScheme.background,
                            onQueryChange = {
                                val matches = if (it == "sea") 2 else 0
                                state.value = FindInChapterState(it, matches)
                            },
                            onNext = { next++ },
                            onPrevious = { previous++ },
                            onClose = { closed++ }
                        )
                    }
                }
            }
        }
        val field = onNode(hasSetTextAction())
        field.assertIsFocused().assertWidthIsAtLeast(180.dp).performTextInput("sea")
        onNodeWithText("1/2").assertIsDisplayed()
        field.assertWidthIsAtLeast(180.dp).performImeAction()
        val down = onNodeWithContentDescription(strings.localize(Res.string.next_match))
        val up = onNodeWithContentDescription(strings.localize(Res.string.previous_match))
        down.assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
        up.assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
        field.performTextInput("z")
        onNodeWithText(strings.localize(Res.string.no_matches_found)).assertIsDisplayed()
        up.assertIsNotEnabled()
        down.assertIsNotEnabled()
        onNodeWithContentDescription(strings.localize(Res.string.clear_search)).performClick()
        field.assertIsFocused()
        onNodeWithContentDescription(strings.localize(Res.string.close_search)).performClick()
        runOnIdle {
            assertEquals("", state.value.query)
            assertEquals(2, next)
            assertEquals(1, previous)
            assertEquals(1, closed)
        }
    }
}
