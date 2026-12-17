package ireader.desktop.ui

import ireader.core.source.model.Text
import ireader.core.source.model.ImageUrl
import ireader.presentation.ui.reader.ChapterMatch
import ireader.presentation.ui.reader.findInPages
import kotlinx.coroutines.test.runTest
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import ireader.presentation.ui.reader.viewmodel.ReaderState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReaderMatchTest {
    @Test
    fun readingNormalContentDoesNotReallocateEveryParagraphList() {
        val pages = List(10_000) { Text("Part $it") }
        val state = ReaderState.Success(
            book = Book(id = 4, sourceId = 1, key = "book", title = "Harbour"),
            currentChapter = Chapter(3, 4, "3", "The last ferry"),
            chapters = emptyList(),
            catalog = null,
            content = pages
        )
        assertTrue(pages === state.currentContent)
        val translation = listOf(Text("Ferry"), Text("PLACEHOLDER_DO_NOT_DISPLAY_THIS_TEXT_TO_USER"))
        val translated = state.copy(
            translatedContent = translation,
            showTranslatedContent = true,
            hasTranslation = true
        )
        assertEquals(translation.take(1), translated.currentContent)
        assertTrue(translated.currentContent === translated.currentContent)
        assertTrue(pages === translated.copy(showTranslatedContent = false).currentContent)
    }

    @Test
    fun literalMatchesTargetTheRightParagraphAndPageFragment() = runTest {
        val pages = listOf(Text("a+b, A+b."), ImageUrl("cover"), Text("aaab xx A+B"))
        val hits = findInPages(pages, "a+b")
        assertEquals(
            listOf(ChapterMatch(0, 0..2), ChapterMatch(0, 5..7), ChapterMatch(2, 8..10)),
            hits
        )
        val last = hits.last()
        assertEquals(null, last.inFragment(1, 0, 120))
        assertEquals(null, last.inFragment(2, 0, 7))
        assertEquals(0..2, last.inFragment(2, 8, 3))
        assertEquals(9..11, last.inFragment(2, -1, 12))
        assertEquals(8..9, last.inFragment(2, 0, 10))
        assertEquals(0..0, last.inFragment(2, 10, 1))
        assertTrue(findInPages(pages, "").isEmpty())
    }
}
