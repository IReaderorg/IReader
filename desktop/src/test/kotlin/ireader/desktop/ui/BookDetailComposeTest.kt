package ireader.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.Book
import ireader.i18n.LocalizeHelper
import ireader.presentation.ui.book.components.BookStatsCard
import ireader.presentation.ui.book.components.ModernActionButtons
import ireader.presentation.ui.book.components.ModernBookBackdrop
import ireader.presentation.ui.book.components.ModernBookHeader
import ireader.presentation.ui.book.components.ModernBookSummary
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class BookDetailComposeTest {
    private val book = Book(
        id = 4, sourceId = 1, key = "book",
        title = "The Long Way Home Through the Mountains of the Moon",
        author = "Helen de la Fontaine", status = 2, isArchived = true
    )

    @Test
    fun longMetadataHasRoomAtLargeTextSizesAndTheCoverCanBeOpened() = runComposeUiTest {
        val events = mutableListOf<String>()
        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f, 1.4f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalLocalizeHelper provides LocalizeHelper()
            ) {
                MaterialTheme {
                    Box(Modifier.width(320.dp)) {
                        ModernBookHeader(
                            book = book,
                            chapterCount = 120,
                            readCount = 5,
                            source = null,
                            onTitle = { events += it },
                            onCopyTitle = { events += "copied $it" },
                            onCoverClick = { events += "cover" }
                        )
                    }
                }
            }
        }
        onNodeWithText("Archived").assertIsDisplayed().assertHeightIsAtLeast(20.dp)
        onNodeWithText("Completed").assertIsDisplayed()
        onNodeWithText(book.author).assertIsDisplayed()
        onNodeWithContentDescription("Book Cover").assertWidthIsAtLeast(80.dp).performClick()
        onNodeWithText(book.title).performClick().performTouchInput { longClick() }
        assertEquals(listOf("cover", book.title, "copied ${book.title}"), events)
    }

    @Test
    fun progressTrackingAndLibraryActionsRemainReachableOnCompactScreens() = runComposeUiTest {
        val events = mutableListOf<String>()
        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f, 1.3f),
                LocalLocalizeHelper provides LocalizeHelper()
            ) {
                MaterialTheme {
                    Column(Modifier.width(320.dp)) {
                        BookStatsCard(
                            chapterCount = 120, readCount = 30, isTracked = false,
                            onTracking = { events += "tracking" }
                        )
                        ModernActionButtons(
                            favorite = true, source = null,
                            onFavorite = { events += "library" },
                            onWebView = { events += "web" },
                            onMigrate = { events += "migrate" }
                        )
                    }
                }
            }
        }
        onNodeWithText("120").assertIsDisplayed()
        onNodeWithText("30").assertIsDisplayed()
        val progress = ProgressBarRangeInfo(0.25f, 0f..1f)
        onNode(hasProgressBarRangeInfo(progress)).assertRangeInfoEquals(progress)
        onNodeWithText("Not tracked").assertHeightIsAtLeast(48.dp).performClick()
        onNodeWithText("In Library").assertHeightIsAtLeast(48.dp).performClick()
        onNodeWithContentDescription("Migrate").assertWidthIsAtLeast(48.dp).performClick()
        onNodeWithContentDescription("WebView").assertDoesNotExist()
        assertEquals(listOf("tracking", "library", "migrate"), events)
    }

    @Test
    fun synopsisSupportsLargeTargetsCopyingAndWrappingLongGenres() = runComposeUiTest {
        val expanded = mutableStateOf(false)
        val novel = book.copy(
            description = "Clouds gathered over the western ridge. ".repeat(12),
            genres = listOf("Alternate History", "Science Fiction", "Magical Realism", "Drama", "Mystery")
        )
        var copy = ""
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides LocalizeHelper()) {
                MaterialTheme {
                    Box(Modifier.width(300.dp)) {
                        ModernBookSummary(novel, expanded.value, { expanded.value = !expanded.value }, { copy = it })
                    }
                }
            }
        }
        onNodeWithContentDescription("Expand synopsis").assertHeightIsAtLeast(48.dp)
        onNodeWithText("Magical Realism").assertIsDisplayed()
        onNodeWithText("+2").assertIsDisplayed().performClick()
        onNodeWithText("Mystery").assertIsDisplayed()
        onNodeWithText(novel.description.trimEnd()).performTouchInput { longClick() }
        assertEquals(novel.description, copy)
        onNodeWithContentDescription("Collapse synopsis").performClick()
        onNodeWithText("Mystery").assertDoesNotExist()
    }

    @Test
    fun missingCoversUseTheThemeAndHiddenBackdropsLeaveThePageUntouched() = runComposeUiTest {
        val hidden = mutableStateOf(false)
        setContent {
            MaterialTheme {
                Box(Modifier.width(320.dp).height(380.dp).background(Color.White).testTag("backdrop")) {
                    ModernBookBackdrop(book, hideBackdrop = hidden.value)
                }
            }
        }
        val page = onNodeWithTag("backdrop")
        val tinted = page.captureToImage().toPixelMap()
        val top = tinted[150, 14]
        assertTrue(top.red > 0.68f && top.blue > top.red, "Use a light theme tint in place of an empty image")
        assertEquals(Color.White, tinted[150, 379])
        hidden.value = true
        assertEquals(Color.White, page.captureToImage().toPixelMap()[150, 14])
    }
}
