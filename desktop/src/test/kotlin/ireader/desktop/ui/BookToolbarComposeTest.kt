package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.i18n.LocalizeHelper
import ireader.presentation.ui.book.BookDetailTopAppBar
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class, ExperimentalMaterial3Api::class)
class BookToolbarComposeTest {
    @Test
    fun compactToolbarKeepsMenuAndChapterSelectionActionsAccessible() = runComposeUiTest {
        val selecting = mutableStateOf(false)
        val actions = mutableListOf<String>()
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides LocalizeHelper()) {
                MaterialTheme {
                    Box(Modifier.width(320.dp)) {
                        BookDetailTopAppBar(
                            title = "The Glass Harbour",
                            source = null, scrollBehavior = null, paddingValues = PaddingValues(0.dp),
                            onDownload = { actions += "download" }, onRefresh = { actions += "refresh" },
                            onPopBackStack = { actions += "back" }, onCommand = {}, onInfo = {},
                            hasSelection = selecting.value, selectionSize = 42,
                            onClickCancelSelection = { selecting.value = false },
                            onClickSelectAll = { actions += "all" },
                            onClickInvertSelection = { actions += "invert" },
                            onSelectBetween = { actions += "between" },
                            isArchived = true, onUnarchive = { actions += "unarchive" }
                        )
                    }
                }
            }
        }
        onNodeWithText("The Glass Harbour").assertIsDisplayed()
        listOf("Go Back", "Refresh", "More Options").forEach {
            onNodeWithContentDescription(it).assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
        }
        listOf("Share", "Export as ePub", "Info", "Download").forEach {
            onNodeWithText(it).assertIsDisplayed()
        }
        onNodeWithText("Unarchive").performClick()
        selecting.value = true
        onNodeWithText("42").assertIsDisplayed()
        listOf("Select All", "Select Inverted", "Select Between", "Close").forEach {
            onNodeWithContentDescription(it).assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
        }
        onNodeWithContentDescription("Go Back").assertIsDisplayed()
        assertEquals(listOf("back", "refresh", "unarchive", "all", "invert", "between"), actions)
    }
}
