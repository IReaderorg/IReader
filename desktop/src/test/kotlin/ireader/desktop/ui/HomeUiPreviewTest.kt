package ireader.desktop.ui

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.domain.models.DisplayMode
import ireader.i18n.LocalizeHelper
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.apply
import ireader.i18n.resources.browse_sources
import ireader.i18n.resources.clear_search
import ireader.i18n.resources.descending
import ireader.i18n.resources.in_progress
import ireader.i18n.resources.installed
import ireader.i18n.resources.mark_as_read
import ireader.i18n.resources.settings
import ireader.i18n.resources.sort
import ireader.i18n.resources.support_development
import ireader.presentation.core.ui.AppTab
import ireader.presentation.ui.home.explore.BrowseTopAppBar
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, ExperimentalMaterial3Api::class)
class HomeUiPreviewTest {
    private val strings = LocalizeHelper()

    @Test
    fun moreWithStatusBar() = runComposeUiTest {
        showPage(AppTab.More) { MorePreview() }
        val frame = snapshot("more").toPixelMap()
        val settings = onNodeWithText(strings.localize(Res.string.settings))
        val top = settings.getUnclippedBoundsInRoot().top.value.roundToInt()
        assertNotEquals(frame[40, top - 1], frame[180, top - 1], "Expected the inset rule above Settings")
        assertEquals(frame[40, top - 1], frame[40, top - 2], "The rule must clear the icon")
        val preferences = onAllNodes(hasScrollToIndexAction()).onFirst()
        assertEquals(760.dp, preferences.getUnclippedBoundsInRoot().bottom, "Scroll behind the navigation bar")
        preferences.performScrollToIndex(4)
        val last = onNodeWithText(strings.localize(Res.string.support_development))
        val bottom = last.getUnclippedBoundsInRoot().bottom
        assertTrue(bottom < 684.dp, "The end of More should clear the bar")
    }

    @Test
    fun moreWithLargeTextAndRtl() = runComposeUiTest {
        showPage(AppTab.More, dark = true, rtl = true, fontScale = 1.3f) { MorePreview() }
        snapshot("more-dark-rtl")
    }

    @Test
    fun desktopSettingsHaveAReadableWidthBesideTheRail() = runDesktopComposeUiTest(960, 600) {
        showPage(AppTab.More, desktop = true) { MorePreview(statusBarHeight = 0) }
        snapshot("more-desktop", 960, 600)
        val row = onNodeWithText(strings.localize(Res.string.settings)).getUnclippedBoundsInRoot()
        val width = row.right - row.left
        assertTrue(width <= 720.dp, "Desktop preferences span $width")
        assertEquals(524.dp, (row.left + row.right) / 2)
    }

    @Test
    fun startingLibrary() = runComposeUiTest {
        showPage(AppTab.Library) { LibraryPreview(empty = true) }
        onNodeWithText(strings.localize(Res.string.browse_sources)).assertIsDisplayed()
        snapshot("library-empty")
    }

    @Test
    fun libraryWithoutCoverImages() = runComposeUiTest {
        showPage(AppTab.Library, dark = true) { LibraryPreview(empty = false) }
        val first = onNodeWithText("Winter Atlas").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertEquals(first.top, onNodeWithText("Night Train").getUnclippedBoundsInRoot().top)
        assertTrue(onNodeWithText("The Blue Hour").getUnclippedBoundsInRoot().top > first.top,
            "The phone shelf should wrap after two books")
        snapshot("library-dark")
        val grid = onAllNodes(hasScrollToIndexAction()).onLast()
        assertEquals(760.dp, grid.getUnclippedBoundsInRoot().bottom)
        grid.performScrollToIndex(11)
        val last = onNodeWithText("After Rain").assertIsDisplayed()
        assertTrue(last.getUnclippedBoundsInRoot().bottom <= 684.dp, "The last book must clear the navigation bar")
    }

    @Test
    fun desktopLibraryKeepsCoversCompactBesideTheRail() = runDesktopComposeUiTest(1066, 817) {
        showPage(AppTab.Library, dark = true, desktop = true) { LibraryPreview(empty = false, largeScreen = true) }
        val first = onNodeWithText("Winter Atlas").getUnclippedBoundsInRoot()
        assertTrue(first.left >= 88.dp)
        assertEquals(first.top, onNodeWithText("The Blue Hour").getUnclippedBoundsInRoot().top)
        val next = onNodeWithText("Night Train").getUnclippedBoundsInRoot()
        assertTrue(next.left - first.left <= 212.dp, "A desktop cover should stay under 200 dp")
        assertEquals(first.top, onNodeWithText("On the Coast").getUnclippedBoundsInRoot().top)
        assertTrue(onNodeWithText("Still Life").getUnclippedBoundsInRoot().top > first.top)
        snapshot("library-desktop", 1066, 817)
        assertLegibleTab("All")
    }

    @Test
    fun librarySearchWithResults() = runComposeUiTest {
        showPage(AppTab.Library) { LibraryPreview(empty = false, query = "The") }
        onNode(hasSetTextAction()).assertIsFocused()
        onNodeWithContentDescription(strings.localize(Res.string.clear_search)).assertIsDisplayed()
        snapshot("library-search")
    }

    @Test
    fun libraryOptionsStayReadableWithLargerPhoneText() = runComposeUiTest {
        showPage(null, dark = true, fontScale = 1.2f) { LibraryOptionsPreview() }
        onNodeWithText(strings.localize(Res.string.in_progress)).assertIsDisplayed()
        snapshot("library-filters")
        onNodeWithText(strings.localize(Res.string.sort)).performClick()
        onNodeWithText(strings.localize(Res.string.descending)).assertIsDisplayed()
        snapshot("library-sort")
    }

    @Test
    fun sourceFilterSheetShowsCurrentValuesAndExpandedGenres() = runComposeUiTest {
        showPage(null) { SourceFilterPreview() }
        onNodeWithText("Genres").performClick()
        onNodeWithText("Fantasy").assertIsDisplayed().assertIsOn()
        onNodeWithText("Author").assertIsDisplayed()
        onNodeWithText("Clara North").assertIsDisplayed()
        onNodeWithText(strings.localize(Res.string.apply)).assertIsDisplayed()
        snapshot("browse-filters")
    }

    @Test
    fun browsePhoneWrapsAfterTwoBooksAndClearsTheFilterAction() = runComposeUiTest {
        showPage(null) { BrowsePreview(DisplayMode.CompactGrid) }
        val first = onNodeWithText("Night Tide").getUnclippedBoundsInRoot()
        assertEquals(first.top, onNodeWithText("Orchard of Glass").getUnclippedBoundsInRoot().top)
        assertTrue(onNodeWithText("Letters from the Lost Coast").getUnclippedBoundsInRoot().top > first.top)
        onNodeWithText("Rating").assertIsSelected()
        snapshot("browse")
        onAllNodes(hasScrollToIndexAction()).onLast().performScrollToIndex(9)
        val last = onNodeWithText("After the Rain").assertIsDisplayed().getUnclippedBoundsInRoot()
        val filter = onNodeWithTag("filter_button").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue(last.bottom <= filter.top)
    }

    @Test
    fun desktopBrowseUsesTheAvailableWidthForSmallerCovers() = runDesktopComposeUiTest(1050, 818) {
        var opens = 0
        showPage(null, dark = true, desktop = true) {
            BrowsePreview(DisplayMode.ComfortableGrid, largeScreen = true) { opens++ }
        }
        val first = onNodeWithText("Night Tide").getUnclippedBoundsInRoot()
        assertEquals(first.top, onNodeWithText("Letters from the Lost Coast").getUnclippedBoundsInRoot().top)
        val next = onNodeWithText("Orchard of Glass").getUnclippedBoundsInRoot()
        assertTrue(next.left - first.left <= 212.dp, "A desktop cover should stay under 200 dp")
        assertEquals(first.top, onNodeWithText("An Atlas of Winter").getUnclippedBoundsInRoot().top)
        assertEquals(first.top, onNodeWithText("Midsummer").getUnclippedBoundsInRoot().top)
        assertTrue(onNodeWithText("A Stranger at Dawn").getUnclippedBoundsInRoot().top > first.top)
        val action = onNodeWithTag("filter_button").assertIsDisplayed()
        val filter = action.getUnclippedBoundsInRoot()
        val grid = onAllNodes(hasScrollToIndexAction()).onLast().getUnclippedBoundsInRoot()
        assertTrue(filter.bottom <= grid.top, "Keep the filter above desktop book covers")
        assertTrue(filter.left > onNodeWithText("Rating").getUnclippedBoundsInRoot().right)
        val frame = snapshot("browse-desktop", 1050, 818).toPixelMap()
        val top = filter.top.value.roundToInt() + 3
        val center = ((filter.left + filter.right) / 2).value.roundToInt()
        val outside = frame[filter.left.value.roundToInt() - 1, top]
        assertEquals(outside, frame[center, top], "Leave space between the toolbar and filter")
        assertLegibleTab("Rating")
        assertEquals(48.dp, filter.bottom - filter.top, "The inline filter should fit the tab row")
        action.performClick()
        assertEquals(1, opens)
    }

    @Test
    fun browseListKeepsAuthorsAndSelectionWithLargeRtlText() = runComposeUiTest {
        showPage(null, dark = true, rtl = true, fontScale = 1.3f) { BrowsePreview(DisplayMode.List) }
        onNodeWithText("Rating").assertIsSelected()
        onNodeWithText("Clara North").assertIsDisplayed()
        onNodeWithTag("filter_button").assertIsDisplayed()
        snapshot("browse-list")
    }

    @Test
    fun browsingSearchFadesInPlaceAndKeepsTheSourceResetAction() = runComposeUiTest {
        val query = mutableStateOf("Winter")
        val searching = mutableStateOf(false)
        var resets = 0
        showPage(AppTab.Extensions) {
            BrowseTopAppBar(
                title = "Bookshop", canSearch = true,
                onValueChange = { query.value = it },
                onSearch = {},
                onSearchDisable = { searching.value = false },
                onSearchEnable = { searching.value = true },
                onWebView = {}, onPop = {}, onLayoutTypeSelect = {},
                currentLayout = DisplayMode.List, scrollBehavior = null,
                searchQuery = query.value, isSearchMode = searching.value,
                onClearSearch = { resets++ }
            )
        }
        waitForIdle()
        mainClock.autoAdvance = false
        searching.value = true
        mainClock.advanceTimeBy(64)
        val search = onNode(hasSetTextAction())
        val openingX = search.getUnclippedBoundsInRoot().left
        mainClock.advanceTimeBy(128)
        assertEquals(openingX, search.getUnclippedBoundsInRoot().left)
        mainClock.autoAdvance = true
        onNodeWithContentDescription(strings.localize(Res.string.clear_search)).performClick()
        search.assertIsFocused()
        assertEquals("", query.value)
        assertEquals(1, resets)
        onNodeWithTag("close_search").performClick()
        search.assertDoesNotExist()
    }

    @Test
    fun newChaptersInUpdates() = runComposeUiTest {
        showPage(AppTab.Updates) { UpdatesPreview(selecting = false) }
        val first = onNodeWithText("The Glass Harbour").assertIsDisplayed()
        assertTrue(first.getUnclippedBoundsInRoot().top < 150.dp, "Show chapters below one date heading")
        onNodeWithText("4", useUnmergedTree = true).assertIsDisplayed()
        snapshot("updates")
    }

    @Test
    fun selectingUpdatesInDarkMode() = runComposeUiTest {
        showPage(AppTab.Updates, dark = true) { UpdatesPreview(selecting = true) }
        val read = onNodeWithContentDescription(strings.localize(Res.string.mark_as_read)).assertIsDisplayed()
        assertTrue(read.getUnclippedBoundsInRoot().bottom <= 684.dp)
        snapshot("updates-selection")
    }

    @Test
    fun sourceControls() = runComposeUiTest {
        showPage(AppTab.Extensions) { SourcesPreview() }
        onNodeWithText(strings.localize(Res.string.installed)).assertIsSelected()
        onNodeWithText("125").assertIsDisplayed()
        snapshot("sources")
    }

    private fun ComposeUiTest.assertLegibleTab(title: String) {
        val label = onNodeWithText(title, useUnmergedTree = true).captureToImage().toPixelMap()
        var lightest = 0f
        var darkest = 1f
        for (x in 0 until label.width) for (y in 0 until label.height) {
            val value = label[x, y].luminance()
            lightest = maxOf(lightest, value)
            darkest = minOf(darkest, value)
        }
        val contrast = (lightest + 0.05f) / (darkest + 0.05f)
        assertTrue(contrast >= 4.5f, "Selected tab $title has only $contrast:1 contrast")
    }
}
