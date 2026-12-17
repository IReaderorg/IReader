package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import ireader.i18n.LocalizeHelper
import ireader.i18n.UiText
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.reader.ReaderToolbar
import ireader.presentation.ui.reader.components.ReaderBarVisibility
import ireader.presentation.ui.reader.viewmodel.ReaderState
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ReaderToolbarComposeTest {
    @Test
    fun openingAChapterNeverComposesReaderBarsBeforeATapEvenForOneFrame() = runComposeUiTest {
        val chapter = Chapter(1, 2, "chapter", "Nightfall")
        val waiting = ReaderState.Success(
            book = Book(id = 2, sourceId = 3, key = "book", title = "Winter Atlas"),
            currentChapter = chapter,
            chapters = listOf(chapter),
            catalog = null,
            isLoadingContent = true,
        )
        val loaded = waiting.copy(
            isLoadingContent = false,
            content = listOf(ireader.core.source.model.Text("Quiet morning")),
        )
        val state = mutableStateOf<ReaderState>(ReaderState.Loading)
        var framesWithBars = 0
        setContent {
            ReaderBarVisibility(state.value) {
                SideEffect { framesWithBars++ }
                Text("Reader controls")
            }
        }
        waitForIdle()
        for (step in listOf(waiting, waiting.copy(isLoadingContent = false), loaded)) {
            state.value = step
            waitForIdle()
        }
        assertEquals(0, framesWithBars)
        state.value = loaded.onChapterLoadFailed()
        onNodeWithText("Reader controls").assertDoesNotExist()
        state.value = waiting.onChapterLoadFailed()
        onNodeWithText("Reader controls").assertIsDisplayed()
        val opened = loaded.copy(isReaderModeEnabled = false)
        state.value = opened
        onNodeWithText("Reader controls").assertIsDisplayed()
        state.value = opened.copy(showSettingsBottomSheet = true)
        onNodeWithText("Reader controls").assertDoesNotExist()
        state.value = opened.copy(showFindInChapter = true)
        onNodeWithText("Reader controls").assertDoesNotExist()
        state.value = ReaderState.Error(UiText.DynamicString("Unable to load"))
        onNodeWithText("Reader controls").assertIsDisplayed()
    }

    @Test
    fun expandingAllReaderActionsKeepsTitleAndFullTouchTargetsOnASmallPhone() = runComposeUiTest {
        val expanded = mutableStateOf(false)
        val events = mutableListOf<String>()
        val title = "The Long Way Across the Sea"
        setContent {
            CompositionLocalProvider(
                LocalLocalizeHelper provides LocalizeHelper(),
                LocalDensity provides Density(1f, 1.35f)
            ) {
                MaterialTheme {
                    Box(Modifier.width(320.dp)) {
                        ReaderToolbar(
                            title = title,
                            expanded = expanded.value,
                            bookmarked = false,
                            translating = false,
                            onExpand = { expanded.value = !expanded.value },
                            onBack = { events += "back" },
                            onRefresh = { events += "refresh" },
                            onRefreshFromRemote = { events += "remote" },
                            onBookmark = { events += "bookmark" },
                            onFind = { events += "find" },
                            onTranslate = { events += "translate" },
                            onReport = { events += "report" },
                            onArt = { events += "art" },
                            onPlugins = { events += "plugins" },
                            onWebView = { events += "web" }
                        )
                    }
                }
            }
        }
        onNodeWithContentDescription("Find in chapter").assertDoesNotExist()
        onNodeWithContentDescription("Expand Menu").performClick()
        onNodeWithText(title).assertIsDisplayed().assertWidthIsAtLeast(80.dp)
        listOf(
            "Bookmark", "Find in chapter", "Translate", "Report broken chapter",
            "Generate Chapter Art", "Plugins", "WebView"
        ).forEach {
            onNodeWithContentDescription(it).assertIsDisplayed()
                .assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
        }
        onNodeWithContentDescription("Refresh").performTouchInput { longClick() }
        onNodeWithContentDescription("Close").performClick()
        onNodeWithContentDescription("Plugins").assertDoesNotExist()
        onNodeWithContentDescription("Return to previous screen").performClick()
        assertEquals(
            listOf("bookmark", "find", "translate", "report", "art", "plugins", "web", "remote", "back"), events
        )
    }
}
