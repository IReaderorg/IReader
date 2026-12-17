package ireader.desktop.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.LastReadInfo
import ireader.domain.models.entities.Category
import ireader.domain.models.entities.CategoryWithCount
import kotlinx.collections.immutable.persistentListOf
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.hide
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.component.components.ReaderSearchField
import ireader.presentation.ui.settings.components.SettingsSwitchItem
import ireader.presentation.ui.home.library.components.ResumeReadingCard
import ireader.presentation.ui.home.library.components.ScrollableTabs
import ireader.core.icons.Icons
import ireader.core.icons.filled.Refresh
import ireader.presentation.core.ui.EmptyScreenAction
import ireader.presentation.core.ui.IReaderEmptyScreen
import ireader.presentation.ui.component.RatingStars
import ireader.presentation.ui.component.navigation.Material3NavigationRail
import ireader.presentation.ui.component.navigation.ModernNavigationRailItem
import ireader.presentation.ui.component.navigation.ModernBottomNavigationBar
import ireader.presentation.ui.component.navigation.ModernNavigationItem
import ireader.presentation.ui.core.ui.EmptyScreen
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Headless Compose Multiplatform UI regression tests running on Desktop Skiko.
 */
@OptIn(ExperimentalTestApi::class)
class CoreUiComponentsComposeTest {

    @Test
    fun navigationExposesSelectionAndSwitchesOnTheFirstTap() = runComposeUiTest {
        val librarySelected = mutableStateOf(true)
        setContent {
            MaterialTheme {
                ModernBottomNavigationBar {
                    val icon = rememberVectorPainter(Icons.Default.Refresh)
                    ModernNavigationItem(librarySelected.value, { librarySelected.value = true }, icon, "Library")
                    ModernNavigationItem(!librarySelected.value, { librarySelected.value = false }, icon, "History")
                }
            }
        }

        onNodeWithText("Library").assertIsSelected()
        onNodeWithText("History").assertIsNotSelected().performClick()
        onNodeWithText("History").assertIsSelected()
        onNodeWithText("Library").assertIsNotSelected()
    }

    @Test
    fun shortNavigationRailKeepsAllDestinationsReachable() = runComposeUiTest {
        var opened = -1
        setContent {
            MaterialTheme {
                Material3NavigationRail(modifier = Modifier.height(215.dp)) {
                    val icon = rememberVectorPainter(Icons.Default.Refresh)
                    repeat(5) { index ->
                        ModernNavigationRailItem(index == 0, { opened = index }, icon, "Tab $index")
                    }
                }
            }
        }

        onNodeWithText("Tab 4").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(4, opened)
    }

    @Test
    fun searchIsReadyForInputWithoutAnotherTap() = runComposeUiTest {
        val query = mutableStateOf("")
        setContent {
            MaterialTheme {
                ReaderSearchField(query = query.value, onValueChange = { query.value = it }, onConfirm = {})
            }
        }

        onNode(hasSetTextAction()).assertIsFocused().assertHeightIsAtLeast(48.dp).performTextInput("Lake")
        waitForIdle()
        assertEquals("Lake", query.value)
    }

    @Test
    fun settingsSwitchIsOneLabelledToggle() = runComposeUiTest {
        val incognito = mutableStateOf(false)
        setContent {
            MaterialTheme {
                SettingsSwitchItem(
                    title = "Incognito mode",
                    description = "Pause reading history",
                    checked = incognito.value,
                    onCheckedChange = { incognito.value = it }
                )
            }
        }

        onAllNodes(hasClickAction()).assertCountEquals(1)
        onNodeWithText("Incognito mode").assertIsOff().performClick()
        onNodeWithText("Incognito mode").assertIsOn()
        assertEquals(true, incognito.value)
    }

    @Test
    fun emptyHistoryHasNoInertSourceButton() = runComposeUiTest {
        setContent { MaterialTheme { EmptyScreen(text = "No recent books", description = "Read a book first") } }

        onNodeWithText("No recent books").assertIsDisplayed()
        onAllNodes(hasClickAction()).assertCountEquals(0)
    }

    @Test
    fun categoryLabelsStayDiscoverableWithCountsAndSwitchPages() = runComposeUiTest {
        setContent {
            MaterialTheme {
                val pager = rememberPagerState { 2 }
                Column {
                    ScrollableTabs(
                        libraryTabs = persistentListOf(
                            CategoryWithCount(Category(id = 5, name = "All"), 15),
                            CategoryWithCount(Category(id = 6, name = "Favourites"), 3)
                        ),
                        showCounts = true,
                        pagerState = pager
                    )
                    HorizontalPager(state = pager) { Text("Page $it") }
                }
            }
        }

        onNodeWithText("All").assertIsSelected().assertHeightIsAtLeast(48.dp)
        onNodeWithText("15").assertIsDisplayed()
        onNodeWithText("Favourites").performClick()
        onNodeWithText("Favourites").assertIsSelected()
        onNodeWithText("Page 1").assertIsDisplayed()
    }

    @Test
    fun resumeCardHasTwoDistinctComfortableTouchTargets() = runComposeUiTest {
        val helper = LocalizeHelper()
        val book = LastReadInfo(1, "A Quiet Place", "", 8, 8f, "The Return", 0.5f, 3, 123)
        var resumed = 0
        var dismissed = 0
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides helper) {
                MaterialTheme {
                    ResumeReadingCard(book, { resumed++ }, { dismissed++ }, isVisible = true)
                }
            }
        }

        onAllNodes(hasClickAction()).assertCountEquals(2)
        onNodeWithText(book.novelTitle).assertHeightIsAtLeast(48.dp).performClick()
        assertEquals(1, resumed)
        assertEquals(0, dismissed)
        onNodeWithContentDescription(helper.localize(Res.string.hide))
            .assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp).performClick()
        assertEquals(1, dismissed)
        assertEquals(1, resumed)
    }

    @Test
    fun ratingStarsExposesAccessibilityDescriptionsForEveryStar() = runComposeUiTest {
        setContent {
            MaterialTheme {
                RatingStars(rating = 3, maxRating = 5)
            }
        }

        for (i in 1..5) {
            onNodeWithContentDescription("Star $i").assertIsDisplayed()
        }
    }

    @Test
    fun emptyScreenDisplaysMessageAndInvokesActionCallback() = runComposeUiTest {
        var clickCount = 0

        setContent {
            MaterialTheme {
                IReaderEmptyScreen(
                    message = "No books in library",
                    actions = listOf(
                        EmptyScreenAction(
                            title = "Refresh",
                            icon = Icons.Default.Refresh,
                            onClick = { clickCount++ },
                        ),
                    ),
                )
            }
        }

        onNodeWithText("No books in library").assertIsDisplayed()
        onNodeWithText("Refresh").assertIsDisplayed().performClick()
        assertEquals(1, clickCount)
    }
}
