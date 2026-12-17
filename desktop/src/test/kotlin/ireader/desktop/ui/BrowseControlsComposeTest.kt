package ireader.desktop.ui

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ireader.core.icons.Icons
import ireader.core.icons.filled.FilterList
import ireader.core.source.model.Filter
import ireader.core.source.model.Listing
import ireader.domain.models.DisplayMode
import ireader.domain.models.entities.Category
import ireader.domain.models.entities.CategoryWithCount
import ireader.domain.models.getLayoutName
import ireader.domain.models.library.LibraryFilter
import ireader.domain.models.library.LibrarySort
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.ascending
import ireader.i18n.resources.descending
import ireader.i18n.resources.display
import ireader.i18n.resources.excluded
import ireader.i18n.resources.in_progress
import ireader.i18n.resources.layout
import ireader.i18n.resources.open_in_webView
import ireader.i18n.resources.retry
import ireader.i18n.resources.sort
import ireader.i18n.resources.title
import ireader.i18n.resources.unread
import ireader.presentation.core.ui.ReaderFloatingActionButton
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.explore.BrowseTopAppBar
import ireader.presentation.ui.home.explore.ExploreListings
import ireader.presentation.ui.home.explore.ExploreScreenError
import ireader.presentation.ui.home.explore.FilterCheckItem
import ireader.presentation.ui.home.explore.FilterOption
import ireader.presentation.ui.home.explore.UnifiedFilterChips
import ireader.presentation.ui.home.explore.viewmodel.ExploreScreenState
import ireader.presentation.ui.home.library.components.LibraryOptionsSheet
import ireader.presentation.ui.home.library.components.ScrollableTabs
import ireader.presentation.ui.home.sources.extension.LanguageChoice
import ireader.presentation.ui.home.sources.extension.composables.EnhancedLanguageFilter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

@OptIn(ExperimentalTestApi::class)
class BrowseControlsComposeTest {
    private fun listing(name: String) = FilterOption.FromListing(object : Listing(name) {})

    @Test
    fun languageButtonsUseAFlatFillAndPreserveTheSelectedChoice() = runComposeUiTest {
        val others = LanguageChoice.Others(emptyList())
        val choice = mutableStateOf<LanguageChoice>(LanguageChoice.All)
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides LocalizeHelper()) {
                EnhancedLanguageFilter(
                    choices = listOf(LanguageChoice.All, others),
                    selected = choice.value,
                    onClick = { choice.value = it },
                    isVisible = true,
                    onToggleVisibility = {},
                )
            }
        }
        val button = onNodeWithText("Others", substring = true)
        val fill = button.captureToImage().toPixelMap()
        assertEquals(fill[fill.width / 3, 5], fill[fill.width * 2 / 3, 5])
        button.performClick().assertIsSelected()
        assertEquals(others, choice.value)
    }

    @Test
    fun librarySheetLabelsToggleFiltersChangeDirectionAndKeepDisplaySettings() = runComposeUiTest {
        val strings = LocalizeHelper()
        val filters = LibraryFilter.getDefault(includeAll = true).map {
            if (it.type == LibraryFilter.Type.Unread) it.copy(value = LibraryFilter.Value.Excluded) else it
        }
        val changes = mutableListOf<LibraryFilter.Type>()
        val sorting = mutableStateOf(LibrarySort.default)
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    LibraryOptionsSheet(
                        filters = filters.toImmutableList(),
                        sorting = sorting.value,
                        onToggleFilter = { changes.add(it) },
                        onToggleSort = { sorting.value = LibrarySort(it, !sorting.value.isAscending) },
                        modifier = Modifier.width(340.dp).height(460.dp)
                    ) { item { Text("Book display preferences") } }
                }
            }
        }
        onAllNodes(isToggleable(), useUnmergedTree = true).assertCountEquals(4)
        onNodeWithText(strings.localize(Res.string.unread))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.Indeterminate))
        onNodeWithText(strings.localize(Res.string.in_progress)).assertHeightIsAtLeast(48.dp).performClick()
        assertEquals(listOf(LibraryFilter.Type.InProgress), changes)
        onNodeWithText(strings.localize(Res.string.sort)).performClick().assertIsSelected()
        val title = onNodeWithText(strings.localize(Res.string.title)).assertIsSelected()
        onNodeWithText(strings.localize(Res.string.ascending)).assertIsDisplayed()
        title.performClick()
        onNodeWithText(strings.localize(Res.string.descending)).assertIsDisplayed()
        onNodeWithText(strings.localize(Res.string.unread)).assertIsNotSelected().performClick().assertIsSelected()
        assertEquals(LibrarySort.Type.Unread, sorting.value.type)
        onNodeWithText(strings.localize(Res.string.display)).performClick()
        onNodeWithText("Book display preferences").assertIsDisplayed()
    }

    @Test
    fun binaryCheckUsesTheSourceDefaultWithoutExposingAnExcludeStep() = runComposeUiTest {
        val values = mutableListOf<Boolean?>()
        val filter = mutableStateOf(Filter.Check("Finished"))
        setContent {
            MaterialTheme { FilterCheckItem(filter.value, onCheck = { values.add(it) }) }
        }
        val control = onNodeWithText("Finished")
        control.performClick().performClick()
        runOnIdle { filter.value = Filter.Check("Finished", value = false) }
        control.performClick().performClick()
        assertEquals(listOf(true, null, true, false), values)
    }

    @Test
    fun sourceFilterIsOneLabeledControlThatCyclesThroughAllThreeStates() = runComposeUiTest {
        val filter = Filter.Check("Translated", allowsExclusion = true)
        val strings = LocalizeHelper()
        val values = mutableListOf<Boolean?>()
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme { FilterCheckItem(filter, onCheck = { values.add(it) }) }
            }
        }
        onAllNodes(isToggleable(), useUnmergedTree = true).assertCountEquals(1)
        val row = onNodeWithText("Translated").assertHasClickAction().assertHeightIsAtLeast(48.dp)
        fun expectState(state: ToggleableState) {
            row.assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, state))
        }
        expectState(ToggleableState.Off)
        row.performClick()
        expectState(ToggleableState.On)
        row.performClick()
        expectState(ToggleableState.Indeterminate)
        row.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription,
                strings.localize(Res.string.excluded).trim()
            )
        )
        row.performClick()
        expectState(ToggleableState.Off)
        assertEquals(listOf(true, false, null), values)
    }

    @Test
    fun appliedSortSurvivesRebuildingBrowseWithoutDuplicatingSourceListings() = runComposeUiTest {
        val popular = listing("Popular").listing
        val ordering = Filter.Sort("Order", arrayOf("POPULAR", "Most liked", "Rating"))
        val source = ExploreScreenState(
            listings = listOf(popular),
            currentListing = popular,
            modifiedFilters = listOf(ordering)
        )
        val state = mutableStateOf(source)
        val strings = LocalizeHelper()
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    ExploreListings(state.value, onSelect = { listing, filters ->
                        state.value = source.copy(currentListing = listing ?: popular, appliedFilters = filters)
                    })
                }
            }
        }
        onNodeWithText("Popular").assertIsSelected()
        onNodeWithText("POPULAR").assertDoesNotExist()
        onNodeWithText("Rating").performClick()
        assertEquals(1, state.value.activeFilterCount)
        assertEquals(null, ordering.value)
        runOnIdle { state.value = state.value.copy(isSearchModeEnabled = true) }
        onNodeWithText("Rating").assertDoesNotExist()
        runOnIdle { state.value = state.value.copy(isSearchModeEnabled = false) }
        onNodeWithText("Rating").assertIsSelected()
        onNodeWithText("Popular").performClick()
        onNodeWithText("Popular").assertIsSelected()
        assertEquals(0, state.value.activeFilterCount)
    }

    @Test
    fun floatingActionHasOneAccessibleLabelAndOneCountOnlyWhenActive() = runComposeUiTest {
        val count = mutableIntStateOf(0)
        var taps = 0
        setContent {
            MaterialTheme {
                ReaderFloatingActionButton(
                    title = "Filter", icon = Icons.Default.FilterList,
                    onClick = { taps++ }, count = count.intValue
                )
            }
        }
        onNodeWithText("0").assertDoesNotExist()
        val button = onNodeWithText("Filter").assertHasClickAction().assertHeightIsAtLeast(48.dp)
        val fill = button.captureToImage().toPixelMap()
        assertEquals(fill[fill.width / 3, 6], fill[fill.width * 2 / 3, 6], "Use a flat fill across the action")
        assertEquals(fill[fill.width / 3, 6], fill[fill.width / 3, fill.height - 7], "Keep the action free of gloss")
        button.performClick()
        runOnIdle { count.intValue = 3 }
        onAllNodesWithText("3", useUnmergedTree = true).assertCountEquals(1)
        onNodeWithText("3").assertHasClickAction().performClick()
        assertEquals(2, taps)
    }

    @Test
    fun browseRetryAndWebViewStayReachableInANarrowWindow() = runComposeUiTest {
        val strings = LocalizeHelper()
        var retries = 0
        var webViews = 0
        val web = mutableStateOf(true)
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    ExploreScreenError(
                        error = "Network unavailable",
                        onRefresh = { retries++ },
                        onWebView = if (web.value) ({ webViews++ }) else null,
                        modifier = Modifier.width(260.dp)
                    )
                }
            }
        }
        onNodeWithText("Network unavailable").assertIsDisplayed()
        onNodeWithText(strings.localize(Res.string.retry))
            .assertHasClickAction().assertHeightIsAtLeast(48.dp).performClick()
        val browser = onNodeWithText(strings.localize(Res.string.open_in_webView))
        browser.assertHasClickAction().assertHeightIsAtLeast(48.dp).performClick()
        assertEquals(1, retries)
        assertEquals(1, webViews)
        runOnIdle { web.value = false }
        browser.assertDoesNotExist()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun layoutPickerAnnouncesTheChoiceAndSelectingTheLabelClosesTheMenu() = runComposeUiTest {
        val strings = LocalizeHelper()
        val layout = mutableStateOf(DisplayMode.CompactGrid)
        val changes = mutableListOf<DisplayMode>()
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                ToolbarTheme {
                    BrowseTopAppBar(
                        title = "Bookshop", canSearch = true,
                        onValueChange = {}, onSearch = {}, onSearchDisable = {}, onSearchEnable = {},
                        onWebView = {}, onPop = {},
                        onLayoutTypeSelect = {
                            changes += it
                            layout.value = it
                        },
                        currentLayout = layout.value, scrollBehavior = null,
                        searchQuery = "", isSearchMode = false,
                    )
                }
            }
        }
        val button = onNodeWithContentDescription(strings.localize(Res.string.layout))
        button.assertHeightIsAtLeast(48.dp).performClick()
        onNodeWithText(DisplayMode.CompactGrid.getLayoutName(strings)).assertIsSelected()
        val cover = onNodeWithText(DisplayMode.OnlyCover.getLayoutName(strings))
        cover.assertIsNotSelected().assertHeightIsAtLeast(48.dp).performClick()
        cover.assertDoesNotExist()
        assertEquals(listOf(DisplayMode.OnlyCover), changes)
        button.performClick()
        cover.assertIsSelected()
    }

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
