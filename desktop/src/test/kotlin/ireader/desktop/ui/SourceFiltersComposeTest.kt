package ireader.desktop.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.core.source.model.Command
import ireader.core.source.model.Filter
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.apply
import ireader.i18n.resources.reset
import ireader.presentation.ui.component.reusable_composable.TextField
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.explore.FilterBottomSheet
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SourceFiltersComposeTest {
    @Test
    fun sourceCommandsKeepTheirOwnLabelsAndUpdateOnlyTheEditedValue() = runComposeUiTest {
        val chapter = Command.Chapter.Text("Chapter name", "Intro")
        val text = Command.Text("Range", "1-20", "From and to")
        val generic: Command<String> = Command.Text("Prefix", "Part")
        setContent {
            MaterialTheme {
                Column(Modifier.width(300.dp)) {
                    TextField(chapter) { chapter.value = it }
                    TextField(text) { text.value = it }
                    TextField(generic, onUpdate = { generic.value = it }, hint = "Text")
                }
            }
        }
        onNodeWithText("Chapter name").assertIsDisplayed()
        onNodeWithText("Range").assertIsDisplayed()
        onNodeWithText("Prefix").assertIsDisplayed()
        onAllNodes(hasSetTextAction())[1].performTextReplacement("3-6")
        assertEquals("3-6", text.value)
        assertEquals("Intro", chapter.value)
        assertEquals("Part", generic.value)
    }

    @Test
    fun textFilterKeepsItsLabelAndEditWhenRecycledBeforeApply() = runComposeUiTest {
        val author = Filter.Author()
        val strings = LocalizeHelper()
        val filters = listOf(author) + List(60) { Filter.Check("Genre $it") }
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    FilterBottomSheet(
                        modifier = Modifier.width(320.dp).height(440.dp),
                        filters = filters,
                        onApply = {},
                        onReset = {}
                    )
                }
            }
        }
        val field = onNode(hasSetTextAction())
        field.performTextInput("Clara")
        onNodeWithText("Author").assertIsDisplayed()
        val list = onNode(hasScrollToIndexAction())
        list.performScrollToIndex(60)
        onNodeWithText("Genre 59").assertIsDisplayed()
        list.performScrollToIndex(0)
        field.assertTextContains("Clara")
        assertEquals("", author.value)
        onNodeWithText(strings.localize(Res.string.apply)).performClick()
        assertEquals("Clara", author.value)
    }

    @Test
    fun groupedEditsSurviveCollapseAndLeaveTheCurrentRequestAloneUntilApply() = runComposeUiTest {
        val genre = Filter.Genre("Adventure", allowsExclusion = true)
        val group = object : Filter.Group("Genres", listOf(genre)) {}
        val source = listOf(Filter.Group("More", listOf(group)))
        val strings = LocalizeHelper()
        var applied: Boolean? = null
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    FilterBottomSheet(
                        modifier = Modifier.width(320.dp).height(500.dp),
                        filters = source,
                        onApply = { applied = genre.value },
                        onReset = {}
                    )
                }
            }
        }
        onNodeWithText("More").performClick()
        onNodeWithText("Genres").performClick()
        onNodeWithText("Adventure").performClick()
        onNodeWithText("Genres").performClick()
        onNodeWithText("Adventure").assertDoesNotExist()
        assertNull(genre.value)
        onNodeWithText("Genres").performClick()
        onNodeWithText("Adventure").assertIsOn()
        onNodeWithText(strings.localize(Res.string.apply)).performClick()
        assertEquals(true, applied)
    }

    @Test
    fun largeSourceSheetsRenderImmediatelyAndKeepActionsWhileScrolling() = runComposeUiTest {
        val strings = LocalizeHelper()
        val options = List(250) { Filter.Check("Genre $it", allowsExclusion = true) }
        var applies = 0
        var resets = 0
        mainClock.autoAdvance = false
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    FilterBottomSheet(
                        modifier = Modifier.width(320.dp).height(480.dp),
                        filters = options,
                        onApply = { applies++ },
                        onReset = { resets++ },
                    )
                }
            }
        }
        mainClock.advanceTimeByFrame()
        onNodeWithText("Genre 0").assertIsDisplayed()
        val rows = onAllNodes(isToggleable()).fetchSemanticsNodes()
        assertTrue(rows.size in 1..15, "Only visible options should compose, found " + rows.size)
        mainClock.autoAdvance = true
        onNode(hasScrollToIndexAction()).performScrollToIndex(249)
        onNodeWithText("Genre 249").assertIsDisplayed().performClick()
        onNodeWithText(strings.localize(Res.string.apply)).assertIsDisplayed().performClick()
        onNodeWithText(strings.localize(Res.string.reset)).assertIsDisplayed().performClick()
        assertEquals(true, options.last().value)
        assertEquals(1, applies)
        assertEquals(1, resets)
    }

    @Test
    fun emptyOptionsAreDisabledAndAnInvalidIndexCanBeRecoveredFromTheRowLabel() = runComposeUiTest {
        val source = listOf(
            Filter.Select("Format", emptyArray()),
            Filter.Sort("Rating", emptyArray()),
            Filter.Select("Language", arrayOf("English", "French"), value = 7)
        )
        var changes = 0
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides LocalizeHelper()) {
                MaterialTheme {
                    FilterBottomSheet(
                        modifier = Modifier.width(300.dp),
                        filters = source,
                        onApply = { changes++ },
                        onReset = {}
                    )
                }
            }
        }
        onNodeWithText("Format").assertIsNotEnabled()
        onNodeWithText("Rating").assertIsNotEnabled()
        onNodeWithText("English").assertIsDisplayed()
        onNodeWithText("Language").assertHeightIsAtLeast(48.dp).performClick()
        onNodeWithText("French").assertIsDisplayed().performClick()
        onNodeWithText("French").assertIsDisplayed()
        assertEquals(0, changes)
        onNodeWithText(LocalizeHelper().localize(Res.string.apply)).performClick()
        assertEquals(1, changes)
        assertEquals(1, source.last().value)
    }
}
