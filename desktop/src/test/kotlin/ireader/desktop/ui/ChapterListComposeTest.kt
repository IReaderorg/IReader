package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import ireader.core.source.model.Text
import ireader.domain.models.entities.Chapter
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.*
import ireader.presentation.ui.book.components.ChapterActions
import ireader.presentation.ui.component.components.ChapterRow
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import kotlin.test.Test
import kotlin.test.assertEquals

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
        onNodeWithContentDescription(strings.localize(Res.string.bookmarked), useUnmergedTree = true).assertIsDisplayed()
        onNodeWithContentDescription(strings.localize(Res.string.cached), useUnmergedTree = true).assertIsDisplayed()
        onNodeWithContentDescription(strings.localize(Res.string.translated), useUnmergedTree = true).assertIsDisplayed()
        row.performClick().performSemanticsAction(SemanticsActions.OnLongClick)
        row.assertIsSelected()
        runOnIdle { assertEquals(1, opens) }
    }

    @Test
    fun chapterActionsWrapAndKeepTheDownloadShortcut() = runComposeUiTest {
        val strings = LocalizeHelper()
        val invoked = mutableListOf<String>()
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings, LocalDensity provides Density(1f, 1.4f)) {
                MaterialTheme {
                    Box(Modifier.width(320.dp)) {
                        ChapterActions(
                            count = 1234, currentPage = 3, totalPages = 10, searching = false,
                            onToggleSearch = { invoked += "search" },
                            onLocate = { invoked += "locate" },
                            onSort = { invoked += "sort" },
                            onDownloadRange = { invoked += "range" },
                            downloadMenu = { }
                        )
                    }
                }
            }
        }
        onNodeWithText("1234").assertIsDisplayed()
        onNodeWithText("3 / 10", substring = true).assertIsDisplayed()
        listOf(Res.string.search, Res.string.find_current_chapter, Res.string.filter_and_sort).forEach { label ->
            onNodeWithContentDescription(strings.localize(label))
                .assertIsDisplayed().assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
        }
        onNodeWithContentDescription(strings.localize(Res.string.download_chapters))
            .assertIsDisplayed().assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
            .performSemanticsAction(SemanticsActions.OnLongClick)
        runOnIdle { assertEquals(listOf("search", "locate", "sort", "range"), invoked) }
    }
}
