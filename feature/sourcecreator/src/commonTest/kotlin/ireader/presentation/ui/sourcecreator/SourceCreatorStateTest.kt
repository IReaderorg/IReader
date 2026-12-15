package ireader.presentation.ui.sourcecreator

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SourceCreatorStateTest {

    @Test
    fun `toUserSource trims whitespace across fields and rules`() {
        val state = SourceCreatorState(
            sourceName = "  Novel Hub  ",
            sourceUrl = "  https://example.com  ",
            lang = " en ",
            searchUrl = " https://example.com/search?q={{key}} ",
            searchBookList = " .book-item ",
            tocChapterList = " .chapter-list li ",
            tocIsReverse = true,
            contentSelector = " #chapter-content ",
        )

        val source = state.toUserSource()
        assertEquals("Novel Hub", source.sourceName)
        assertEquals("https://example.com", source.sourceUrl)
        assertEquals("en", source.lang)
        assertEquals(".book-item", source.ruleSearch.bookList)
        assertEquals(".chapter-list li", source.ruleToc.chapterList)
        assertTrue(source.ruleToc.isReverse)
        assertEquals("#chapter-content", source.ruleContent.content)
    }

    @Test
    fun `fromUserSource round-trips state and marks isEditing true`() {
        val original = SourceCreatorState(
            sourceName = "Test Source",
            sourceUrl = "https://novels.example",
            searchBookList = ".item",
            contentSelector = ".body",
        )

        val reconstructed = SourceCreatorState.fromUserSource(original.toUserSource())
        assertEquals("Test Source", reconstructed.sourceName)
        assertEquals("https://novels.example", reconstructed.sourceUrl)
        assertEquals(".item", reconstructed.searchBookList)
        assertEquals(".body", reconstructed.contentSelector)
        assertTrue(reconstructed.isEditing)
    }
}
