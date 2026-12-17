package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.domain.models.BookCover
import ireader.domain.models.entities.UpdatesWithRelations
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.bookmark
import ireader.i18n.resources.download
import ireader.i18n.resources.mark_as_read
import ireader.presentation.ui.component.LocalNavigationOverlayHeight
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.updates.component.UpdateEditBar
import ireader.presentation.ui.home.updates.viewmodel.UpdatesScreenState
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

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
}
