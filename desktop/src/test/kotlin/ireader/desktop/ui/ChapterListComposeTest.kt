package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import ireader.core.source.model.Text
import ireader.domain.models.entities.Chapter
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.bookmarked
import ireader.i18n.resources.cached
import ireader.i18n.resources.chapter_filter_duplicates
import ireader.i18n.resources.chapter_filter_locked
import ireader.i18n.resources.chapter_filter_remove
import ireader.i18n.resources.clear_search
import ireader.i18n.resources.close
import ireader.i18n.resources.delete_chapter
import ireader.i18n.resources.delete_content
import ireader.i18n.resources.download_chapters
import ireader.i18n.resources.downloaded
import ireader.i18n.resources.filter_and_sort
import ireader.i18n.resources.find_current_chapter
import ireader.i18n.resources.more_filters
import ireader.i18n.resources.more_options
import ireader.i18n.resources.read
import ireader.i18n.resources.search
import ireader.i18n.resources.translate_action
import ireader.i18n.resources.translated
import ireader.i18n.resources.unread
import ireader.presentation.ui.book.components.ChapterActions
import ireader.presentation.ui.book.components.ChapterDetailBottomBar
import ireader.presentation.ui.book.components.ChapterListFilterBar
import ireader.presentation.ui.book.components.ChapterSearchField
import ireader.presentation.ui.book.viewmodel.ChaptersFilters
import ireader.presentation.ui.component.components.ChapterRow
import ireader.presentation.ui.component.components.IDropdownMenuItem
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ChapterListComposeTest {
    @Test
    fun chapterMetadataAndSelectionAreAccessibleAtLargeFontSizes() = runComposeUiTest {
        val strings = LocalizeHelper()
        val selected = mutableStateOf(false)
        val chapter = Chapter(
            2, 1, "two", "A long crossing through the fog and into the harbour",
            translator = "Fern", bookmark = true, content = listOf(Text("A page"))
        )
        var opens = 0
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings, LocalDensity provides Density(1f, 1.5f)) {
                MaterialTheme {
                    Box(Modifier.width(320.dp)) {
                        ChapterRow(
                            chapter = chapter,
                            onItemClick = { opens++ },
                            onLongClick = { selected.value = true },
                            isLastRead = true,
                            isSelected = selected.value,
                            hasTranslation = true
                        )
                    }
                }
            }
        }
        val row = onNodeWithText(chapter.name)
        row.assertHeightIsAtLeast(96.dp).assertIsNotSelected()
        onNodeWithText("Fern", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithContentDescription(strings.localize(Res.string.bookmarked), useUnmergedTree = true)
            .assertIsDisplayed()
        onNodeWithContentDescription(strings.localize(Res.string.cached), useUnmergedTree = true)
            .assertIsDisplayed()
        onNodeWithContentDescription(strings.localize(Res.string.translated), useUnmergedTree = true)
            .assertIsDisplayed()
        row.performClick().performSemanticsAction(SemanticsActions.OnLongClick)
        row.assertIsSelected()
        runOnIdle { assertEquals(1, opens) }
    }

    @Test
    fun chapterActionsWrapAndKeepTheDownloadShortcut() = runComposeUiTest {
        val strings = LocalizeHelper()
        val invoked = mutableListOf<String>()
        val searching = mutableStateOf(false)
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings, LocalDensity provides Density(1f, 1.4f)) {
                MaterialTheme {
                    Box(Modifier.width(320.dp)) {
                        ChapterActions(
                            modifier = Modifier.testTag("chapter-actions"),
                            count = 1234, currentPage = 3, totalPages = 10, searching = searching.value,
                            onToggleSearch = {
                                searching.value = !searching.value
                                invoked += "search"
                            },
                            onLocate = { invoked += "locate" },
                            onSort = { invoked += "sort" },
                            onDownloadRange = { invoked += "range" },
                            downloadMenu = { dismiss ->
                                IDropdownMenuItem(
                                    label = "Unread",
                                    onDismiss = dismiss,
                                    onClick = { invoked += "unread" }
                                )
                            }
                        )
                    }
                }
            }
        }
        onNodeWithTag("chapter-actions").assertIsDisplayed()
        onNodeWithText("1234").assertIsDisplayed()
        onNodeWithText("3 / 10", substring = true).assertIsDisplayed()
        val search = onNodeWithContentDescription(strings.localize(Res.string.search))
        search.assertIsNotSelected()
        listOf(Res.string.search, Res.string.find_current_chapter, Res.string.filter_and_sort).forEach { label ->
            onNodeWithContentDescription(strings.localize(label))
                .assertIsDisplayed().assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
        }
        search.assertIsSelected()
        val download = onNodeWithContentDescription(strings.localize(Res.string.download_chapters))
        download.performClick()
        onNodeWithText("Unread").assertIsDisplayed().performClick()
        onNodeWithText("Unread").assertDoesNotExist()
        download
            .assertIsDisplayed().assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
            .performSemanticsAction(SemanticsActions.OnLongClick)
        runOnIdle { assertEquals(listOf("search", "locate", "sort", "unread", "range"), invoked) }
    }

    @Test
    fun selectionKeepsTranslationAndBothDeleteActionsAcrossWidths() = runComposeUiTest {
        val strings = LocalizeHelper()
        val invoked = mutableListOf<String>()
        val narrow = mutableStateOf(true)
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    Box(Modifier.width(if (narrow.value) 320.dp else 540.dp)) {
                        ChapterDetailBottomBar(
                            visible = true,
                            allRead = false,
                            onDownload = {},
                            onTranslate = { invoked += "translate" },
                            onTranslateLongPress = { invoked += "options" },
                            onBookmark = {},
                            onMarkAsRead = {},
                            onMarkPrevious = {},
                            onDeleteContent = { invoked += "content" },
                            onDeleteChapters = { invoked += "chapters" }
                        )
                    }
                }
            }
        }
        val translate = onNodeWithContentDescription(strings.localize(Res.string.translate_action))
        translate.assertHeightIsAtLeast(48.dp).performTouchInput { longClick() }
        translate.performClick()
        val more = onNodeWithContentDescription(strings.localize(Res.string.more_options))
        more.assertWidthIsAtLeast(48.dp).performClick()
        onNodeWithText(strings.localize(Res.string.delete_chapter)).assertIsDisplayed()
        onNodeWithText(strings.localize(Res.string.delete_content)).performClick()
        narrow.value = false
        more.assertDoesNotExist()
        onNodeWithContentDescription(strings.localize(Res.string.delete_content)).assertIsDisplayed()
        onNodeWithContentDescription(strings.localize(Res.string.delete_chapter))
            .assertWidthIsAtLeast(48.dp).performClick()
        assertEquals(listOf("options", "translate", "content", "chapters"), invoked)
    }

    @Test
    fun activeFiltersWrapWithoutDroppingAnyStateAndEachChipClearsItsOwnFilter() = runComposeUiTest {
        val strings = LocalizeHelper()
        val removed = mutableListOf<ChaptersFilters.Type>()
        val filters = ChaptersFilters.Type.entries.map {
            val locked = it == ChaptersFilters.Type.Locked
            ChaptersFilters(it, if (locked) ChaptersFilters.Value.Excluded else ChaptersFilters.Value.Included)
        }
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings, LocalDensity provides Density(1f, 1.3f)) {
                MaterialTheme {
                    Box(Modifier.width(320.dp)) {
                        ChapterListFilterBar(
                            filters, onToggleFilter = { error("Wrong action") }, onRemoveFilter = { removed += it }
                        )
                    }
                }
            }
        }
        val labels = listOf(
            Res.string.unread, Res.string.downloaded, Res.string.bookmarked, Res.string.read,
            Res.string.chapter_filter_duplicates, Res.string.chapter_filter_locked
        )
        for (label in labels) {
            val description = strings.localize(Res.string.chapter_filter_remove, strings.localize(label))
            onNodeWithContentDescription(description).assertIsDisplayed().assertHeightIsAtLeast(48.dp).performClick()
        }
        val more = strings.localize(Res.string.more_filters)
        onNodeWithContentDescription(more).assertWidthIsAtLeast(48.dp)
        val icon = onNodeWithContentDescription(more, useUnmergedTree = true).getUnclippedBoundsInRoot()
        val count = onNodeWithText(filters.size.toString(), useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(count.left >= icon.right + 4.dp, "The count must sit beside the filter icon at large text sizes")
        runOnIdle { assertEquals(ChaptersFilters.Type.entries.toList(), removed) }
    }

    @Test
    fun confirmingAChapterSearchKeepsTheMatchingRowsAndClearAndCloseAreDistinct() = runComposeUiTest {
        val strings = LocalizeHelper()
        val query = mutableStateOf("")
        var closed = false
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    Box(Modifier.width(320.dp)) {
                        ChapterSearchField(
                            modifier = Modifier.testTag("chapter-search"),
                            query = query.value, onQueryChange = { query.value = it }, onClose = { closed = true }
                        )
                    }
                }
            }
        }
        onNodeWithTag("chapter-search").assertIsDisplayed()
        val field = onNode(hasSetTextAction())
        field.assertIsFocused().performTextInput("Harbour")
        field.performImeAction()
        runOnIdle {
            assertEquals("Harbour", query.value)
            assertEquals(false, closed)
        }
        onNodeWithContentDescription(strings.localize(Res.string.clear_search)).performClick()
        field.assertIsFocused()
        onNodeWithContentDescription(strings.localize(Res.string.close)).performClick()
        runOnIdle {
            assertEquals("", query.value)
            assertEquals(true, closed)
        }
    }
}
