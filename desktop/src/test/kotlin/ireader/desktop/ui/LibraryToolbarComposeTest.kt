package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.clear_search
import ireader.i18n.resources.close
import ireader.i18n.resources.invert_selection
import ireader.i18n.resources.library_screen_label
import ireader.i18n.resources.more_options
import ireader.i18n.resources.search
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.library.LibraryScreenTopBar
import ireader.presentation.ui.home.library.viewmodel.LibraryScreenState
import kotlinx.collections.immutable.persistentSetOf
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class, ExperimentalMaterial3Api::class)
class LibraryToolbarComposeTest {
    @Test
    fun toolbarSearchCanBeClearedAndSelectionSettlesWithoutASlide() = runComposeUiTest {
        val helper = LocalizeHelper()
        val state = mutableStateOf(LibraryScreenState())
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLocalizeHelper provides helper) {
                    Box(Modifier.width(320.dp)) {
                        LibraryScreenTopBar(
                            state = state.value,
                            onSearch = { state.value = state.value.copy(inSearchMode = true) },
                            onQueryChange = { state.value = state.value.copy(searchQuery = it) },
                            onClearSearch = { state.value = LibraryScreenState() },
                            onClickSelectAll = {},
                            onClickInvertSelection = {},
                            onClearSelection = { state.value = LibraryScreenState() },
                            onToggleFilters = {},
                            isModalVisible = false,
                            refreshUpdate = {}
                        )
                    }
                }
            }
        }
        onNodeWithContentDescription(helper.localize(Res.string.search)).performClick()
        onNode(hasSetTextAction()).assertIsFocused().performTextInput("forest")
        waitForIdle()
        assertEquals("forest", state.value.searchQuery)
        onNodeWithContentDescription(helper.localize(Res.string.clear_search)).performClick()
        onNode(hasSetTextAction()).assertIsDisplayed()
        assertEquals("", state.value.searchQuery)
        onNodeWithContentDescription(helper.localize(Res.string.close)).performClick()
        onNode(hasSetTextAction()).assertDoesNotExist()
        mainClock.autoAdvance = false
        state.value = state.value.copy(selectedBookIds = persistentSetOf(2L, 4L))
        mainClock.advanceTimeBy(176)
        onNodeWithText(helper.localize(Res.string.library_screen_label)).assertDoesNotExist()
        onNodeWithText("2").assertIsDisplayed()
        mainClock.autoAdvance = true
        onNodeWithContentDescription(helper.localize(Res.string.invert_selection)).assertIsDisplayed()
        onNodeWithContentDescription(helper.localize(Res.string.close)).performClick()
        onNodeWithContentDescription(helper.localize(Res.string.more_options)).assertIsDisplayed()
    }
}
