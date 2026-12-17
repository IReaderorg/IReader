package ireader.presentation.ui.reader

import ireader.core.source.model.Text
import ireader.domain.models.entities.Chapter
import ireader.presentation.ui.reader.viewmodel.ReaderChapterStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReaderChapterStreamTest {
    private val chapters = (1L..10L).map { Chapter(it, 1, "part-$it", "Untitled") }
    private val pages = listOf(Text("Sea"), Text("Sea"))

    @Test
    fun successiveBatchesAreContiguousAndPositionsBelongToTheVisibleChapter() = runTest {
        val stream = ReaderChapterStream(chapters[2], 2, pages)
        val requests = mutableListOf<Long>()
        repeat(3) { batch ->
            stream.append(chapters, if (batch == 0) 2 else 3) {
                requests += it.id
                pages
            }
        }
        assertEquals((4L..10L).toList(), requests)
        assertFalse(stream.hasMore)
        assertFalse(stream.loading)
        assertEquals(8, stream.sections.size)
        val fourth = stream.sectionAt(3)
        assertEquals(4L, fourth.chapter.id)
        assertEquals(3, fourth.chapterIndex)
        assertEquals(3, fourth.start)
        assertEquals(0, fourth.relativePosition(3))
        assertEquals(1, fourth.relativePosition(4))
        assertEquals(fourth, stream.sectionAt(fourth.footer))
        assertEquals(5L, stream.sectionAt(fourth.footer + 1).chapter.id)
        assertEquals(10L, stream.sectionAt(200).chapter.id)
    }

    @Test
    fun cancellationAndAnUnavailableChapterDoNotSkipAheadOrLeaveALoader() = runTest {
        val stream = ReaderChapterStream(chapters[0], 0, pages)
        assertFailsWith<CancellationException> {
            stream.append(chapters, 3) { throw CancellationException() }
        }
        assertFalse(stream.loading)
        assertTrue(stream.hasMore)
        stream.append(chapters, 3) { if (it.id == 3L) emptyList() else pages }
        assertEquals(listOf(1L, 2L), stream.sections.map { it.chapter.id })
        assertFalse(stream.loading)
        assertFalse(stream.hasMore)
    }

    @Test
    fun visibleBookmarksStayWithTheChapterAndDoNotReplaceItsSourceText() = runTest {
        val source = chapters.first().copy(content = listOf(Text("Original")))
        val stream = ReaderChapterStream(source, 0, pages)
        stream.append(chapters, 1) { pages }
        val visible = stream.sectionAt(3)
        visible.updateBookmark(chapters[1].copy(bookmark = true))
        assertTrue(visible.chapter.bookmark)
        assertFalse(stream.sectionAt(0).chapter.bookmark)
        assertEquals(source.content, stream.sectionAt(0).chapter.content)
        assertEquals(listOf(3, 4), findInPages(visible.pages, "sea", visible.start).map { it.paragraph })
        visible.updateBookmark(source)
        assertTrue(visible.chapter.bookmark)
    }
}
