package ireader.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.domain.models.DisplayMode
import ireader.domain.models.entities.BaseBook
import ireader.domain.models.entities.Book
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.in_library
import ireader.presentation.ui.component.LocalPerformanceConfig
import ireader.presentation.ui.component.PerformanceConfig
import ireader.presentation.ui.component.components.BookShimmerLoading
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.explore.ExploreBooks
import ireader.presentation.ui.home.explore.viewmodel.ExploreScreenState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ExploreBooksComposeTest {
    private val tide = Book(
        sourceId = 13,
        key = "/books/tide",
        title = "Night Tide",
        author = "C. North",
        description = "A lost ship returns.",
        genres = listOf("Mystery"),
        status = Book.COMPLETED.toLong(),
        favorite = true,
    )

    @Test
    fun loadingFollowsTheTwoColumnOrListGeometryWithoutMotionInPerformanceMode() = runComposeUiTest {
        val layout = mutableStateOf(DisplayMode.CompactGrid)
        setContent {
            CompositionLocalProvider(LocalPerformanceConfig provides PerformanceConfig.MaxPerformance) {
                MaterialTheme {
                    Box(Modifier.size(360.dp, 460.dp).background(Color.White).testTag("loading")) {
                        BookShimmerLoading(columns = 2, layout = layout.value)
                    }
                }
            }
        }
        fun frame() = onNodeWithTag("loading").captureToImage().toPixelMap()
        val grid = frame()
        assertNotEquals(Color.White, grid[40, 50])
        assertEquals(Color.White, grid[180, 50])
        assertEquals(grid[40, 50], grid[220, 50])
        assertEquals(Color.White, grid[40, 256])
        mainClock.advanceTimeBy(330)
        assertEquals(grid[40, 50], frame()[40, 50])
        runOnIdle { layout.value = DisplayMode.List }
        val list = frame()
        assertNotEquals(Color.White, list[40, 50])
        assertEquals(Color.White, list[40, 110])
        assertNotEquals(Color.White, list[40, 150])
    }

    @Test
    fun remoteBooksWithoutLocalIdsKeepDistinctArtAcrossReordering() = runComposeUiTest {
        val first = tide.copy(id = 0, favorite = false)
        val second = first.copy(key = "/books/dawn", title = "Dawn")
        val books = mutableStateOf(listOf(first, second))
        val strings = LocalizeHelper()
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    Box(Modifier.size(360.dp, 450.dp)) {
                        ExploreBooks(ExploreScreenState(books = books.value), 2, {}, {}, { _, _ -> }, {})
                    }
                }
            }
        }
        fun sky(book: Book) = onNodeWithText(book.title).captureToImage().toPixelMap()[40, 32]
        val night = sky(first)
        val morning = sky(second)
        assertNotEquals(night, morning)
        runOnIdle { books.value = listOf(second, first) }
        assertEquals(night, sky(first))
        assertEquals(morning, sky(second))
    }

    @Test
    fun catalogOnlyReadsBooksNearTheViewport() = runComposeUiTest {
        val accessed = mutableSetOf<Int>()
        val books = object : AbstractList<Book>() {
            override val size = 600
            override fun get(index: Int): Book {
                accessed += index
                return tide.copy(key = "/$index", title = "Title $index")
            }
        }
        val page = ExploreScreenState(books = books)
        val strings = LocalizeHelper()
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    Box(Modifier.size(360.dp, 450.dp)) {
                        ExploreBooks(page, 2, {}, {}, { _, _ -> }, {})
                    }
                }
            }
        }
        onNodeWithText("Title 0").assertIsDisplayed()
        assertTrue(accessed.size < books.size / 2, "Opening the shelf read ${accessed.size} of ${books.size} books")
    }

    @Test
    fun everyLayoutUsesTheOriginalBookForBothActionsAfterReordering() = runComposeUiTest {
        val other = tide.copy(key = "second", title = "Harbor", author = "", description = "", favorite = false)
        val page = mutableStateOf(ExploreScreenState(books = listOf(other, tide)))
        val strings = LocalizeHelper()
        var opened: BaseBook? = null
        var added: Book? = null
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    Box(Modifier.size(360.dp, 540.dp)) {
                        ExploreBooks(page.value, 2, { opened = it }, { added = it }, { _, _ -> }, {})
                    }
                }
            }
        }

        for (mode in DisplayMode.entries) {
            runOnIdle {
                page.value = page.value.copy(layout = mode, books = page.value.books.reversed())
                opened = null
                added = null
            }
            val book = onNodeWithText(tide.title)
            book.assertIsDisplayed().performClick()
            runOnIdle { assertSame(tide, opened) }
            book.performTouchInput { longClick() }
            runOnIdle { assertSame(tide, added) }
            onNodeWithText(strings.localize(Res.string.in_library)).assertIsDisplayed()
            if (mode != DisplayMode.OnlyCover) onNodeWithText(tide.author).assertIsDisplayed()
            if (mode == DisplayMode.List) onNodeWithText(tide.description).assertIsDisplayed()
        }
    }
}
