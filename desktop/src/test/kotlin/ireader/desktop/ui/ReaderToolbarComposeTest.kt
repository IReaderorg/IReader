package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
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
import ireader.i18n.LocalizeHelper
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.reader.ReaderToolbar
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ReaderToolbarComposeTest {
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
