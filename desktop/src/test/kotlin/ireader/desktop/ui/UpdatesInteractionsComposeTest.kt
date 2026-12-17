package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.domain.models.BookCover
import ireader.domain.models.entities.UpdatesWithRelations
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.bookmark
import ireader.i18n.resources.download
import ireader.i18n.resources.downloaded
import ireader.i18n.resources.mark_as_read
import ireader.i18n.resources.select
import ireader.i18n.resources.view_novel_details
import ireader.presentation.ui.component.LocalNavigationOverlayHeight
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.updates.component.UpdateEditBar
import ireader.presentation.ui.home.updates.component.UpdatesContent
import ireader.presentation.ui.home.updates.component.UpdatesItem
import ireader.presentation.ui.home.updates.viewmodel.UpdatesScreenState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDateTime

internal fun sampleUpdate(
    id: Long,
    title: String,
    chapter: String,
    downloaded: Boolean = false
) = UpdatesWithRelations(
    bookId = id, bookTitle = title,
    chapterId = id, chapterName = chapter,
    scanlator = null, read = false, bookmark = false, sourceId = 1L, dateFetch = 0L,
    coverData = BookCover(id, 1L, null, true), downloaded = downloaded
)

@OptIn(ExperimentalTestApi::class)
class UpdatesInteractionsComposeTest {
    private val strings = LocalizeHelper()

    @Test
    fun invertingASelectionUsesOnlyLoadedChaptersAndKeepsTheirReadingOrder() {
        val rows = (1L..1000L).map { sampleUpdate(it, "Book $it", "Chapter") }
        val state = UpdatesScreenState(
            updates = persistentMapOf(
                LocalDateTime(2026, 1, 2, 12, 0) to rows.take(500).toImmutableList(),
                LocalDateTime(2026, 1, 1, 12, 0) to rows.drop(500).toImmutableList()
            ),
            selectedChapterIds = persistentSetOf(1L, 600L, 5000L)
        )
        val inverted = state.selectLoaded(invert = true)
        assertEquals(998, inverted.selectedCount)
        assertEquals(listOf(1L, 600L), inverted.selectLoaded(invert = true).selectedChapterIds.toList())
        val all = state.selectLoaded()
        assertEquals(1000, all.selectedCount)
        assertTrue(all.selectLoaded(invert = true).selectedChapterIds.isEmpty())
        assertEquals(3, state.selectedCount)
    }

    @Test
    fun selectionDockOffersDownloadOnlyForSelectedMissingChaptersAndClearsNavigation() = runComposeUiTest {
        val saved = sampleUpdate(1, "The Glass Harbour", "The last crossing", downloaded = true)
        val missing = sampleUpdate(2, "Winter Atlas", "Night train")
        val state = mutableStateOf(UpdatesScreenState(
            isLoading = false,
            updates = persistentMapOf(
                LocalDateTime(2026, 12, 16, 12, 0) to persistentListOf(saved),
                LocalDateTime(2026, 12, 15, 12, 0) to persistentListOf(missing)
            ),
            selectedChapterIds = persistentSetOf(1L, 999L)
        ))
        val actions = mutableListOf<String>()
        setContent {
            MaterialTheme {
                CompositionLocalProvider(
                    LocalLocalizeHelper provides strings,
                    LocalNavigationOverlayHeight provides 86.dp
                ) {
                    Box(Modifier.size(320.dp, 520.dp)) {
                        UpdateEditBar(
                            state = state.value,
                            onBottomBarDownload = { actions += "download" },
                            onBottomBarMarkAsRead = { actions += "read" },
                            onBottomBookMark = { actions += "bookmark" }
                        )
                    }
                }
            }
        }
        val download = onNodeWithContentDescription(strings.localize(Res.string.download))
        download.assertDoesNotExist()
        state.value = state.value.copy(selectedChapterIds = persistentSetOf(1L, 2L))
        assertTrue(download.assertIsDisplayed().getUnclippedBoundsInRoot().bottom <= 434.dp)
        download.performTouchInput { click() }
        onNodeWithContentDescription(strings.localize(Res.string.bookmark)).performTouchInput { click() }
        onNodeWithContentDescription(strings.localize(Res.string.mark_as_read)).performTouchInput { click() }
        assertEquals(listOf("download", "bookmark", "read"), actions)
        state.value = state.value.copy(updates = persistentMapOf(
            LocalDateTime(2026, 12, 16, 12, 0) to persistentListOf(saved, missing.copy(downloaded = true))
        ))
        download.assertDoesNotExist()
    }

    @Test
    fun updateRowSeparatesDetailsSelectionAndDownloadAndReflectsCompletion() = runComposeUiTest {
        val book = mutableStateOf(sampleUpdate(3, "The Blue Hour", "A door in the garden"))
        val selected = mutableStateOf(false)
        val actions = mutableListOf<String>()
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                    Box(Modifier.size(320.dp, 240.dp)) {
                        UpdatesItem(
                            book.value,
                            isSelected = selected.value,
                            onClickItem = { actions += "open" },
                            onLongClickItem = { selected.value = !selected.value },
                            onClickCover = { actions += "details" },
                            onClickDownload = { book.value = it.copy(downloaded = true) },
                            isDownloadable = !book.value.downloaded
                        )
                    }
                }
            }
        }
        val check = onNodeWithContentDescription(strings.localize(Res.string.select))
        check.assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).assertIsOff()
        check.performTouchInput { click() }
        check.assertIsOn()
        val title = onNodeWithText("The Blue Hour")
        title.assertIsSelected().performTouchInput { longClick() }
        check.assertIsOff()
        onNodeWithContentDescription(strings.localize(Res.string.view_novel_details)).performClick()
        title.performClick()
        val download = onNodeWithContentDescription(strings.localize(Res.string.download))
        download.assertWidthIsAtLeast(48.dp).performTouchInput { click() }
        download.assertDoesNotExist()
        onNodeWithContentDescription(strings.localize(Res.string.downloaded)).assertIsDisplayed()
        assertEquals(listOf("details", "open"), actions)
    }

    @Test
    fun scrollingAfterAnAppendUsesTheCurrentPageSize() = runComposeUiTest {
        fun page(size: Int) = UpdatesScreenState(
            isLoading = false,
            updates = persistentMapOf(
                LocalDateTime(2026, 1, 1, 12, 0) to (1..size).map { i ->
                    sampleUpdate(i.toLong(), "Book $i", "A new chapter")
                }.toImmutableList()
            )
        )
        val state = mutableStateOf(page(10))
        val counts = mutableListOf<Int>()
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                    Box(Modifier.size(320.dp, 320.dp)) {
                        UpdatesContent(
                            state = state.value,
                            onClickItem = {}, onLongClickItem = {}, onClickCover = {}, onClickDownload = {},
                            onCheckForMore = { _, count -> counts += count }
                        )
                    }
                }
            }
        }
        val list = onNode(hasScrollToIndexAction())
        list.performScrollToIndex(10)
        onNodeWithText("Book 10").assertIsDisplayed()
        assertEquals(11, counts.last())
        state.value = page(20)
        list.performScrollToIndex(20)
        onNodeWithText("Book 20").assertIsDisplayed()
        assertEquals(21, counts.last())
    }
}
