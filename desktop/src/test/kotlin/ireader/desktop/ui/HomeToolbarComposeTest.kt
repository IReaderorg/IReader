package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.Category
import ireader.domain.models.theme.ExtraColors
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.add_repository
import ireader.i18n.resources.all_categories
import ireader.i18n.resources.all_time
import ireader.i18n.resources.browse_settings
import ireader.i18n.resources.close
import ireader.i18n.resources.delete
import ireader.i18n.resources.delete_all_histories
import ireader.i18n.resources.filter
import ireader.i18n.resources.filter_by_category
import ireader.i18n.resources.global_search
import ireader.i18n.resources.group_by_novel
import ireader.i18n.resources.import_epub
import ireader.i18n.resources.invert_selection
import ireader.i18n.resources.migrate_from_source
import ireader.i18n.resources.more_options
import ireader.i18n.resources.more_options_1
import ireader.i18n.resources.past_7_days
import ireader.i18n.resources.refresh
import ireader.i18n.resources.search
import ireader.i18n.resources.select_all
import ireader.i18n.resources.update_all
import ireader.i18n.resources.update_selected
import ireader.presentation.core.toDomainColor
import ireader.presentation.ui.core.theme.AppColors
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.history.HistoryTopAppBar
import ireader.presentation.ui.home.history.viewmodel.DateFilter
import ireader.presentation.ui.home.library.LibraryScreenTopBar
import ireader.presentation.ui.home.library.viewmodel.LibraryScreenState
import ireader.presentation.ui.home.sources.extension.UnifiedSourceTopAppBar
import ireader.presentation.ui.home.updates.component.UpdatesRegularToolbar
import ireader.presentation.ui.home.updates.component.UpdatesToolbar
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, ExperimentalMaterial3Api::class)
class HomeToolbarComposeTest {
    private val strings = LocalizeHelper()

    @Composable
    private fun ToolbarTheme(content: @Composable () -> Unit) {
        val colors = MaterialTheme.colorScheme
        AppColors(
            materialColors = colors,
            extraColors = ExtraColors(colors.surface.toDomainColor(), colors.onSurface.toDomainColor()),
            typography = MaterialTheme.typography,
            shape = MaterialTheme.shapes,
            content = content
        )
    }

    @Test
    fun historyFilterReportsItsStateAndKeepsBothMenusAccessibleInRtl() = runComposeUiTest {
        val filter = mutableStateOf<DateFilter?>(null)
        val focus = FocusRequester()
        var grouped = false
        var searched = false
        setContent {
            ToolbarTheme {
                CompositionLocalProvider(
                    LocalLocalizeHelper provides strings,
                    LocalLayoutDirection provides LayoutDirection.Rtl
                ) {
                    Box(Modifier.width(320.dp)) {
                        HistoryTopAppBar(
                            searchMode = false,
                            searchQuery = "",
                            onSearchModeChange = { searched = true },
                            onSearchQueryChange = {},
                            focusRequester = focus,
                            onClearClick = {},
                            groupByNovel = false,
                            onToggleGroupByNovel = { grouped = true },
                            dateFilter = filter.value,
                            onDateFilterChange = { filter.value = it },
                            onClearAll = {},
                            hasHistory = true
                        )
                    }
                }
            }
        }
        val button = onNodeWithContentDescription(strings.localize(Res.string.filter))
        button.assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).assertIsNotSelected()
        button.performTouchInput { click() }
        onNodeWithText(strings.localize(Res.string.past_7_days)).assertIsDisplayed().performClick()
        button.assertIsSelected()
        assertEquals(DateFilter.PAST_7_DAYS, filter.value)
        button.performClick()
        onNodeWithText(strings.localize(Res.string.all_time)).performClick()
        button.assertIsNotSelected()
        onNodeWithContentDescription(strings.localize(Res.string.more_options_1)).performTouchInput { click() }
        onNodeWithText(strings.localize(Res.string.delete_all_histories)).assertIsDisplayed()
        onNodeWithText(strings.localize(Res.string.group_by_novel)).performClick()
        onNodeWithContentDescription(strings.localize(Res.string.search)).performTouchInput { click() }
        assertTrue(grouped && searched)
    }

    @Test
    fun narrowUpdatesToolbarExposesTheSelectedCategoryAndAllActions() = runComposeUiTest {
        val category = mutableStateOf<Long?>(null)
        val actions = mutableListOf<String>()
        val categories = listOf(Category(id = 5, name = "Favourites"))
        setContent {
            ToolbarTheme {
                CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                    Box(Modifier.width(320.dp)) {
                        UpdatesRegularToolbar(
                            onClickRefresh = { actions += "refresh" },
                            onClickDelete = { actions += "delete" },
                            onClickUpdateAll = { actions += "all" },
                            categories = categories,
                            selectedCategoryId = category.value,
                            onCategorySelected = { category.value = it }
                        )
                    }
                }
            }
        }
        val filter = onNodeWithContentDescription(strings.localize(Res.string.filter_by_category))
        filter.assertIsNotSelected().performTouchInput { click() }
        onNodeWithText("Favourites").performClick()
        filter.assertIsSelected()
        assertEquals(5L, category.value)
        filter.performClick()
        onNodeWithText(strings.localize(Res.string.all_categories)).performClick()
        filter.assertIsNotSelected()
        for (label in listOf(Res.string.update_all, Res.string.refresh, Res.string.delete)) {
            onNodeWithContentDescription(strings.localize(label))
                .assertWidthIsAtLeast(48.dp).assertIsDisplayed().performTouchInput { click() }
        }
        assertEquals(listOf("all", "refresh", "delete"), actions)
    }

    @Test
    fun libraryAnnouncesFiltersAndRetainsImportInTheOverflowMenu() = runComposeUiTest {
        val visible = mutableStateOf(false)
        var imported = false
        val state = LibraryScreenState()
        setContent {
            ToolbarTheme {
                CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                    Box(Modifier.width(320.dp)) {
                        LibraryScreenTopBar(
                            state = state,
                            onSearch = {}, onQueryChange = {}, onClearSearch = {},
                            onClickSelectAll = {}, onClickInvertSelection = {}, onClearSelection = {},
                            onToggleFilters = { visible.value = !visible.value },
                            isModalVisible = visible.value,
                            refreshUpdate = {},
                            onImportEpub = { imported = true }
                        )
                    }
                }
            }
        }
        val filter = onNodeWithContentDescription(strings.localize(Res.string.filter))
        filter.assertIsNotSelected().performTouchInput { click() }
        filter.assertIsSelected().performClick()
        onNodeWithContentDescription(strings.localize(Res.string.more_options))
            .assertWidthIsAtLeast(48.dp).performTouchInput { click() }
        onNodeWithText(strings.localize(Res.string.import_epub)).performClick()
        assertTrue(imported)
    }

    @Test
    fun sourcesKeepsGlobalSearchAndOptionalToolsInOneAnchoredMenu() = runComposeUiTest {
        val actions = mutableListOf<String>()
        setContent {
            ToolbarTheme {
                CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                    Box(Modifier.width(320.dp)) {
                        UnifiedSourceTopAppBar(
                            searchMode = false, query = "",
                            onValueChange = {}, onConfirm = {}, onSearchDisable = {},
                            onSearchEnable = { actions += "search" },
                            onRefresh = { actions += "refresh" },
                            onSearchNavigate = { actions += "global" },
                            onMigrate = { actions += "migrate" },
                            onAddRepository = { actions += "add" },
                            onBrowseSettings = { actions += "settings" }
                        )
                    }
                }
            }
        }
        onNodeWithContentDescription(strings.localize(Res.string.search)).performTouchInput { click() }
        onNodeWithContentDescription(strings.localize(Res.string.refresh)).performTouchInput { click() }
        val menu = onNodeWithContentDescription(strings.localize(Res.string.more_options_1))
        assertTrue(menu.getUnclippedBoundsInRoot().right <= 308.dp, "Keep the group 12 dp from the screen edge")
        for (label in listOf(
            Res.string.global_search, Res.string.add_repository,
            Res.string.browse_settings, Res.string.migrate_from_source
        )) {
            menu.assertWidthIsAtLeast(48.dp).performTouchInput { click() }
            onNodeWithText(strings.localize(label)).assertIsDisplayed().performClick()
        }
        assertEquals(listOf("search", "refresh", "global", "add", "settings", "migrate"), actions)
    }

    @Test
    fun bulkUpdateActionsStayReachableWithALargeSelection() = runComposeUiTest {
        val actions = mutableListOf<String>()
        setContent {
            ToolbarTheme {
                CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                    Box(Modifier.width(320.dp)) {
                        UpdatesToolbar(
                            selectionSize = 1000, selectedCategoryId = null,
                            onClickCancelSelection = { actions += "close" },
                            onClickSelectAll = { actions += "all" },
                            onClickFlipSelection = { actions += "invert" },
                            onClickUpdateSelected = { actions += "download" },
                            onClickRefresh = {}, onClickDelete = {}
                        )
                    }
                }
            }
        }
        onNodeWithText("1000").assertIsDisplayed()
        val buttons = listOf(
            Res.string.select_all, Res.string.invert_selection, Res.string.update_selected, Res.string.close
        )
        for (label in buttons) {
            onNodeWithContentDescription(strings.localize(label))
                .assertWidthIsAtLeast(48.dp).assertIsDisplayed().performTouchInput { click() }
        }
        assertEquals(listOf("all", "invert", "download", "close"), actions)
    }
}
