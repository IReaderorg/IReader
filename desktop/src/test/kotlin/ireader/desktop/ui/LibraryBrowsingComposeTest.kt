package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.core.source.LocalSource
import ireader.domain.models.DisplayMode
import ireader.domain.models.entities.BookItem
import ireader.domain.models.entities.Category
import ireader.domain.models.entities.CategoryWithCount
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.local
import ireader.i18n.resources.no_results_found
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.library.ui.LibraryContent
import ireader.presentation.ui.home.library.ui.LibraryDisplayOptions
import ireader.presentation.ui.home.library.viewmodel.LibraryScreenState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf

@OptIn(ExperimentalTestApi::class)
class LibraryBrowsingComposeTest {
    @Test
    fun badgePreferencesAndSelectionFollowTheBookAcrossAllFourLayouts() = runComposeUiTest {
        val strings = LocalizeHelper()
        val local = BookItem(id = 9, sourceId = LocalSource.SOURCE_ID, title = "Wind", unread = 7, downloaded = 5)
        val books = mutableStateOf(listOf(local))
        val layout = mutableStateOf(DisplayMode.CompactGrid)
        val badges = mutableStateOf(true)
        val page = LibraryScreenState(
            categories = persistentListOf(CategoryWithCount(Category(id = 5, name = "All"), 1)),
            isLoading = false,
            selectedBookIds = persistentSetOf(local.id),
            columnsInLandscape = 2,
        )
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    Box(Modifier.size(360.dp, 480.dp)) {
                        LibraryContent(
                            state = page.copy(layout = layout.value),
                            display = LibraryDisplayOptions(
                                showCategoryTabs = false,
                                showUnreadChaptersBadge = badges.value,
                                showDownloadedChaptersBadge = badges.value,
                                showLocalMangaBadge = badges.value,
                            ),
                            booksForPage = { books },
                            onBook = {}, onLongBook = {}, goToLatestChapter = {}, onPageChange = {},
                            onNavigateToSources = {}, onShowFilterSheet = {}, onImportEpub = {}, onImportPdf = {},
                            onSaveScrollPosition = { _, _, _ -> }, getScrollPosition = { 0 to 0 },
                            onLoadMore = {}, onPrefetch = {},
                        )
                    }
                }
            }
        }
        for (mode in DisplayMode.entries) {
            runOnIdle { layout.value = mode }
            onNodeWithText(local.title).assertIsSelected()
            onNodeWithText(strings.localize(Res.string.local), substring = true).assertIsDisplayed()
            onNodeWithText("7", substring = true).assertIsDisplayed()
            onNodeWithText("5", substring = true).assertIsDisplayed()
            runOnIdle { badges.value = false }
            onNodeWithText("7", substring = true).assertDoesNotExist()
            onNodeWithText("5", substring = true).assertDoesNotExist()
            onNodeWithText(strings.localize(Res.string.local), substring = true).assertDoesNotExist()
            runOnIdle { badges.value = true }
        }
    }

    @Test
    fun listPositionSurvivesSearch() = verifySearchReturn(DisplayMode.List)

    @Test
    fun gridPositionSurvivesSearch() = verifySearchReturn(DisplayMode.CompactGrid)

    @Test
    fun manualThreeColumnGridSurvivesSearch() = verifySearchReturn(DisplayMode.CompactGrid, columns = 3)

    private fun verifySearchReturn(layout: DisplayMode, columns: Int = 0) = runComposeUiTest {
        val helper = LocalizeHelper()
        val books = mutableStateOf(List(60) { BookItem(id = it.toLong(), sourceId = 1, title = "Book $it") })
        val library = LibraryScreenState(
            categories = persistentListOf(CategoryWithCount(Category(id = 5, name = "All"), 60)),
            isLoading = false,
            layout = layout,
            columnsInLandscape = columns,
            columnsInPortrait = columns,
        )
        val page = mutableStateOf(library)
        val positions = mutableMapOf<Long, Pair<Int, Int>>()
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides helper) {
                MaterialTheme {
                    Box(Modifier.size(360.dp, 540.dp)) {
                        LibraryContent(
                            state = page.value,
                            display = LibraryDisplayOptions(showCategoryTabs = false),
                            booksForPage = { books },
                            onBook = {},
                            onLongBook = {},
                            goToLatestChapter = {},
                            onPageChange = {},
                            onNavigateToSources = {},
                            onShowFilterSheet = {},
                            onImportEpub = {},
                            onImportPdf = {},
                            onSaveScrollPosition = { id, index, offset -> positions[id] = index to offset },
                            getScrollPosition = { positions[it] ?: (0 to 0) },
                            onLoadMore = {},
                            onPrefetch = {}
                        )
                    }
                }
            }
        }
        if (layout == DisplayMode.CompactGrid) {
            val first = onNodeWithText("Book 0").getUnclippedBoundsInRoot()
            val perRow = if (columns == 0) 2 else columns
            assertEquals(first.top, onNodeWithText("Book ${perRow - 1}").getUnclippedBoundsInRoot().top)
            assertTrue(onNodeWithText("Book $perRow").getUnclippedBoundsInRoot().top > first.top)
        }
        onAllNodes(hasScrollToIndexAction()).onLast().performScrollToIndex(24)
        onNodeWithText("Book 24").assertIsDisplayed()
        val saved = positions.getValue(5L)
        assertTrue(saved.first > 0)
        page.value = library.copy(inSearchMode = true, searchQuery = "Missing")
        onNodeWithText(helper.localize(Res.string.no_results_found)).assertIsDisplayed()
        page.value = library.copy(inSearchMode = true, searchQuery = "")
        onNodeWithText("Book 24").assertIsDisplayed()
        assertEquals(saved, positions[5L])
    }
}
