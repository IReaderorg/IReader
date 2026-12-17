package ireader.desktop.ui

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ireader.core.source.model.Listing
import ireader.domain.models.entities.Category
import ireader.domain.models.entities.CategoryWithCount
import ireader.i18n.LocalizeHelper
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.explore.FilterOption
import ireader.presentation.ui.home.explore.UnifiedFilterChips
import ireader.presentation.ui.home.library.components.ScrollableTabs
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class BrowseControlsComposeTest {
    private fun listing(name: String) = FilterOption.FromListing(object : Listing(name) {})

    @Test
    fun tappingTheSelectedListingDoesNotRestartTheRequest() = runComposeUiTest {
        val options = listOf(listing("Popular"), listing("Latest"))
        val selected = mutableStateOf<FilterOption>(listing("Popular"))
        val requests = mutableListOf<String>()
        val strings = LocalizeHelper()
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    UnifiedFilterChips(options, selected.value, {
                        requests += it.displayName
                        selected.value = it
                    })
                }
            }
        }
        onNodeWithText("Popular").performClick()
        assertEquals(emptyList(), requests)
        onNodeWithText("Latest").assertIsNotSelected().assertHeightIsAtLeast(48.dp).performClick()
        onNodeWithText("Latest").assertIsSelected().performClick()
        assertEquals(listOf("Latest"), requests)
    }

    @Test
    fun aRestoredFilterScrollsIntoViewInRtlWithoutComposingTheWholeCatalog() = runComposeUiTest {
        val options = List(100) { listing("Collection $it") }
        val selected = mutableIntStateOf(0)
        val strings = LocalizeHelper()
        setContent {
            CompositionLocalProvider(
                LocalLocalizeHelper provides strings,
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                MaterialTheme {
                    UnifiedFilterChips(options, options[selected.intValue], {}, Modifier.width(250.dp))
                }
            }
        }
        onNodeWithText("Collection 0").assertIsDisplayed().assertIsSelected()
        onNodeWithText("Collection 99").assertDoesNotExist()
        runOnIdle { selected.intValue = 99 }
        onNodeWithText("Collection 99").assertIsDisplayed().assertIsSelected()
        onNodeWithText("Collection 0").assertDoesNotExist()
    }

    @Test
    fun categoriesKeepZeroCountsAndCanHideCountsWithoutLosingSelection() = runComposeUiTest {
        val categories = persistentListOf(
            CategoryWithCount(Category(id = 8, name = "Saved"), 20),
            CategoryWithCount(Category(id = 9, name = "Finished"), 0),
        )
        val counts = mutableStateOf(true)
        setContent {
            MaterialTheme {
                val pager = rememberPagerState(initialPage = 1) { categories.size }
                ScrollableTabs(categories, pager, showCounts = counts.value)
            }
        }
        onNodeWithText("Finished").assertIsSelected().assertHeightIsAtLeast(48.dp)
        onNodeWithText("0").assertIsDisplayed()
        runOnIdle { counts.value = false }
        onNodeWithText("0").assertDoesNotExist()
        onNodeWithText("Finished").assertIsSelected()
    }
}
