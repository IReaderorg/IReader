package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.Chapter
import ireader.i18n.LocalizeHelper
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.reader.components.ChaptersSliderComposable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ChapterSliderComposeTest {
    private val chapters = (1L..5L).map { Chapter(it, 1, "chapter-$it", "Chapter $it") }

    @Test
    fun previewsDuringDragAndOpensTheSelectedChapterOnlyOnRelease() = runComposeUiTest {
        val selected = mutableListOf<Long>()
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides LocalizeHelper()) {
                MaterialTheme {
                    Box(Modifier.width(320.dp)) {
                        ChaptersSliderComposable(
                            currentChapter = chapters.first(),
                            currentChapterIndex = 0,
                            chapters = chapters,
                            onPrev = {},
                            onNext = {},
                            onChapterSelected = { selected += it.id }
                        )
                    }
                }
            }
        }
        val slider = onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress))
        slider.performTouchInput {
            down(centerLeft + Offset(24f, 0f))
            moveTo(center)
        }
        waitForIdle()
        slider.performTouchInput { moveTo(centerRight) }
        onNodeWithText("Chapter 5").assertIsDisplayed()
        assertTrue(selected.isEmpty())
        slider.performTouchInput { up() }
        runOnIdle { assertEquals(listOf(5L), selected) }
    }

    @Test
    fun accessibleSeekingInALongBookLoadsTheNearestChapterOnce() = runComposeUiTest {
        val novel = (1L..10_000L).map { Chapter(it, 1, "$it", "Chapter $it") }
        val selected = mutableListOf<Long>()
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides LocalizeHelper()) {
                MaterialTheme {
                    ChaptersSliderComposable(novel.first(), 0, novel, {}, {}, { selected += it.id })
                }
            }
        }
        val slider = onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress))
        slider.performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(0.1f)) }
        slider.performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(8250.8f)) }
        runOnIdle { assertEquals(listOf(8252L), selected) }
    }

    @Test
    fun staleIndexAndSingleChapterStayReadableAndCannotReload() = runComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides LocalizeHelper()) {
                MaterialTheme {
                    ChaptersSliderComposable(
                        currentChapter = chapters.last(),
                        currentChapterIndex = 4,
                        chapters = listOf(chapters.last()),
                        onPrev = {},
                        onNext = {},
                        onChapterSelected = { error("No other chapter to load") }
                    )
                }
            }
        }
        onNodeWithText("Chapter 5").assertIsDisplayed()
        onNodeWithText("1 / 1").assertIsDisplayed()
        onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress)).assertIsNotEnabled()
    }
}
