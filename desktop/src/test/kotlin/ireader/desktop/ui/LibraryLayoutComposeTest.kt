package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.domain.models.DisplayMode
import ireader.domain.models.entities.BookItem
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.an_image
import ireader.i18n.resources.open_last_chapter
import ireader.presentation.ui.component.list.layouts.BookImage
import ireader.presentation.ui.component.list.layouts.GoToLastReadComposable
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.library.ui.LibraryBooks
import ireader.presentation.ui.home.library.ui.LibraryDisplayOptions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentSetOf

@OptIn(ExperimentalTestApi::class)
class LibraryLayoutComposeTest {
    private val book = BookItem(id = 5, sourceId = 1, title = "A Map of Quiet Places", unread = 7)
    private val helper = LocalizeHelper()

    @Test
    fun coverOnlyGridAnnouncesTheBookAndItsSelection() = runComposeUiTest {
        var opened = 0
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides helper) {
                MaterialTheme {
                    Box(Modifier.width(108.dp)) {
                        BookImage(
                            book = book,
                            onlyCover = true,
                            selected = true,
                            onClick = { opened++ }
                        ) {}
                    }
                }
            }
        }

        // Even in cover-only mode a missing cover must identify the book visually.
        onNodeWithText(book.title).assertIsDisplayed()
        onNodeWithContentDescription(book.title).assertIsSelected().performClick()
        onNodeWithContentDescription(helper.localize(Res.string.an_image)).assertDoesNotExist()
        assertEquals(1, opened)
    }

    @Test
    fun gridShortcutHasAFullTouchTargetAndDoesNotOpenTheDetailPage() = runComposeUiTest {
        var opened = 0
        var resumed = 0
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides helper) {
                MaterialTheme {
                    Box(Modifier.width(108.dp)) {
                        BookImage(book = book, onClick = { opened++ }) {
                            GoToLastReadComposable { resumed++ }
                        }
                    }
                }
            }
        }

        onNodeWithContentDescription(helper.localize(Res.string.open_last_chapter))
            .assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp).performClick()
        assertEquals(1, resumed)
        assertEquals(0, opened)
        onNodeWithText(book.title).assertIsDisplayed().performClick()
        assertEquals(1, opened)
        assertEquals(1, resumed)
    }

    @Test
    fun listModeShowsSelectionAndUsesTheSameReadingShortcutAsTheGrid() = runComposeUiTest {
        var resumed: Long? = null
        var opened: Long? = null
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides helper) {
                MaterialTheme {
                    Box(Modifier.width(320.dp)) {
                        LibraryBooks(
                            itemCount = 1,
                            key = { book.id },
                            bookAt = { book },
                            layout = DisplayMode.List,
                            scrollState = rememberLazyListState(),
                            gridState = rememberLazyGridState(),
                            columns = 2,
                            selection = persistentSetOf(book.id),
                            onClick = { opened = it.id },
                            onLongClick = {},
                            goToLatestChapter = { resumed = it.id },
                            display = LibraryDisplayOptions(
                                showGoToLastChapterBadge = true,
                                showUnreadChaptersBadge = true,
                            )
                        )
                    }
                }
            }
        }

        onNodeWithContentDescription(helper.localize(Res.string.open_last_chapter))
            .assertHeightIsAtLeast(48.dp).performClick()
        assertEquals(book.id, resumed)
        assertEquals(null, opened)
        onNodeWithText(book.title).assertIsSelected().performClick()
        assertEquals(book.id, opened)
    }
}
